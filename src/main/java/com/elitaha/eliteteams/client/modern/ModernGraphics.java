package com.elitaha.eliteteams.client.modern;

import com.elitaha.eliteteams.EliteTeams;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Modern non-pixelated UI drawing system for EliteTeams screens.
 *
 * The technique is taken from Modern UI (BloCamLimb, LGPL-3.0): shapes are
 * evaluated per-fragment with signed distance fields and analytically
 * anti-aliased using screen-space derivatives (dFdx/dFdy), so rounded
 * corners stay perfectly smooth at any GUI scale, exactly like a native
 * desktop or web application.
 *
 * Every quad carries:
 *   - Position: transformed vertex (Matrix4f applied on the CPU)
 *   - UV0:      untransformed local position, used by the SDF math
 *   - Color:    ARGB vertex color
 */
public final class ModernGraphics {
    private ModernGraphics() {
    }

    private static ShaderInstance roundFillShader;
    private static ShaderInstance roundStrokeShader;
    private static ShaderInstance lineFillShader;
    private static ShaderInstance roundTexShader;
    private static ShaderInstance bubbleFillShader;
    private static boolean failed;

    private static synchronized void ensureShaders() {
        if (roundFillShader != null || failed) {
            return;
        }
        try {
            Minecraft minecraft = Minecraft.getInstance();
            roundFillShader = new ShaderInstance(
                    minecraft.getResourceManager(), "eliteteams:modern_round_fill", DefaultVertexFormat.POSITION_TEX_COLOR);
            roundStrokeShader = new ShaderInstance(
                    minecraft.getResourceManager(), "eliteteams:modern_round_stroke", DefaultVertexFormat.POSITION_TEX_COLOR);
            lineFillShader = new ShaderInstance(
                    minecraft.getResourceManager(), "eliteteams:modern_line_fill", DefaultVertexFormat.POSITION_TEX_COLOR);
            roundTexShader = new ShaderInstance(
                    minecraft.getResourceManager(), "eliteteams:modern_round_tex", DefaultVertexFormat.POSITION_TEX_COLOR);
            bubbleFillShader = new ShaderInstance(
                    minecraft.getResourceManager(), "eliteteams:modern_bubble_fill", DefaultVertexFormat.POSITION_TEX_COLOR);
        } catch (Exception exception) {
            failed = true;
            EliteTeams.LOGGER.error("Failed to load EliteTeams modern shaders", exception);
        }
    }

    /**
     * Fills a rounded rectangle. Radius is clamped to half the size;
     * a radius of half the min dimension produces a circle/pill.
     */
    public static void fillRoundRect(GuiGraphics graphics, float x, float y, float w, float h, float radius, int color) {
        ensureShaders();
        if (roundFillShader == null) {
            graphics.fill((int) x, (int) y, (int) (x + w), (int) (y + h), color);
            return;
        }
        float r = Math.min(Math.min(radius, w * 0.5F), h * 0.5F);
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> roundFillShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        quad(buffer, matrix, x - 1.5F, y - 1.5F, x + w + 1.5F, y + h + 1.5F, color);
        roundFillShader.apply();
        roundFillShader.safeGetUniform("InnerRect").set(x + r, y + r, x + w - r, y + h - r);
        roundFillShader.safeGetUniform("Radius").set(r);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    /**
     * Draws a rounded rectangular border of the given thickness.
     */
    public static void strokeRoundRect(GuiGraphics graphics, float x, float y, float w, float h,
                                       float radius, float thickness, int color) {
        ensureShaders();
        if (roundStrokeShader == null) {
            return;
        }
        float half = thickness * 0.5F;
        float r = Math.min(Math.min(radius, w * 0.5F), h * 0.5F);
        float innerR = Math.max(r - half, 0.0F);
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> roundStrokeShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        quad(buffer, matrix, x - half - 1.5F, y - half - 1.5F,
                x + w + half + 1.5F, y + h + half + 1.5F, color);
        roundStrokeShader.apply();
        roundStrokeShader.safeGetUniform("InnerRect")
                .set(x + half + innerR, y + half + innerR,
                        x + w - half - innerR, y + h - half - innerR);
        roundStrokeShader.safeGetUniform("Radius").set(innerR);
        roundStrokeShader.safeGetUniform("StrokeRadius").set(half);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    /**
     * Draws a capsule (rounded line) between two points. This is the
     * primitive used to render all modern line icons.
     */
    public static void fillLine(GuiGraphics graphics, float x1, float y1, float x2, float y2,
                                float thickness, int color) {
        ensureShaders();
        if (lineFillShader == null) {
            return;
        }
        float radius = Math.max(thickness * 0.5F, 0.5F);
        float minX = Math.min(x1, x2) - radius - 1.5F;
        float minY = Math.min(y1, y2) - radius - 1.5F;
        float maxX = Math.max(x1, x2) + radius + 1.5F;
        float maxY = Math.max(y1, y2) + radius + 1.5F;
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> lineFillShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        quad(buffer, matrix, minX, minY, maxX, maxY, color);
        lineFillShader.apply();
        lineFillShader.safeGetUniform("LinePoints").set(x1, y1, x2, y2);
        lineFillShader.safeGetUniform("Radius").set(radius);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    /**
     * Draws a texture clipped by a rounded rectangle (for example round
     * player faces). UVs map the full shape rect to the given texture area.
     */
    public static void drawTexRoundRect(GuiGraphics graphics, ResourceLocation texture,
                                        float x, float y, float w, float h, float radius,
                                        float u0, float v0, float u1, float v1,
                                        int color, boolean linearFilter) {
        ensureShaders();
        if (roundTexShader == null) {
            return;
        }
        float r = Math.min(Math.min(radius, w * 0.5F), h * 0.5F);
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, texture);
        if (linearFilter) {
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        } else {
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        }
        RenderSystem.setShader(() -> roundTexShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        quad(buffer, matrix, x - 1.5F, y - 1.5F, x + w + 1.5F, y + h + 1.5F, color);
        roundTexShader.apply();
        roundTexShader.safeGetUniform("InnerRect").set(x + r, y + r, x + w - r, y + h - r);
        roundTexShader.safeGetUniform("Radius").set(r);
        roundTexShader.safeGetUniform("UVMin").set(u0, v0, 0.0F, 0.0F);
        roundTexShader.safeGetUniform("UVMax").set(u1, v1, 0.0F, 0.0F);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    public static void fillCircle(GuiGraphics graphics, float cx, float cy, float radius, int color) {
        fillRoundRect(graphics, cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius, color);
    }

    /**
     * Restores the default crisp filtering on a texture after a linear
     * filtered draw, so every other UI (and the player model itself)
     * keeps rendering exactly like vanilla.
     */
    public static void resetTextureFilter(ResourceLocation texture) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
    }

    /**
     * Fills a chat bubble body with its tail as one continuous shape:
     * the union SDF of the rounded rectangle and the curved tail wedge
     * is evaluated in a single draw call, so the tail grows seamlessly
     * out of the bubble edge with the exact same translucency (no overlap
     * darkening, no hairline seam). The tail base (TailA/TailB) sits on
     * the bubble edge - asymmetric, with the top base point placed high
     * and the bottom base point near the vertical middle - and the tip
     * (TailC) drops below the middle toward the sender's face, while the
     * shader carves the lower edge into a concave curve: a classic
     * messenger tail instead of a straight arrowhead wedge.
     *
     * @param tailLeft true when the tail grows out of the left edge (tip
     *                 further left), false for the right edge
     */
    public static void fillBubbleTail(GuiGraphics graphics, float x, float y, float w, float h,
                                      float radius, int color, float tailTipX, float tailTipY,
                                      float tailBaseTopY, float tailBaseBottomY, boolean tailLeft) {
        ensureShaders();
        if (bubbleFillShader == null) {
            fillRoundRect(graphics, x, y, w, h, radius, color);
            return;
        }
        float r = Math.min(Math.min(radius, w * 0.5F), h * 0.5F);
        float baseX = tailLeft ? x : x + w;
        float minX = Math.min(x - 1.5F, tailTipX - 1.5F);
        float maxX = Math.max(x + w + 1.5F, tailTipX + 1.5F);
        Matrix4f matrix = graphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> bubbleFillShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        quad(buffer, matrix, minX, y - 1.5F, maxX, y + h + 1.5F, color);
        bubbleFillShader.apply();
        bubbleFillShader.safeGetUniform("InnerRect").set(x + r, y + r, x + w - r, y + h - r);
        bubbleFillShader.safeGetUniform("Radius").set(r);
        bubbleFillShader.safeGetUniform("TailA").set(baseX, tailBaseTopY);
        bubbleFillShader.safeGetUniform("TailB").set(baseX, tailBaseBottomY);
        bubbleFillShader.safeGetUniform("TailC").set(tailTipX, tailTipY);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    private static void quad(BufferBuilder buffer, Matrix4f matrix,
                             float x1, float y1, float x2, float y2, int color) {
        VertexConsumer consumer = buffer.addVertex(matrix, x1, y1, 0.0F);
        consumer.setUv(x1, y1).setColor(color);
        consumer = buffer.addVertex(matrix, x1, y2, 0.0F);
        consumer.setUv(x1, y2).setColor(color);
        consumer = buffer.addVertex(matrix, x2, y2, 0.0F);
        consumer.setUv(x2, y2).setColor(color);
        consumer = buffer.addVertex(matrix, x2, y1, 0.0F);
        consumer.setUv(x2, y1).setColor(color);
    }
}
