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
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern TrueType text renderer used only inside EliteTeams GUI screens.
 *
 * This is the same approach Modern UI uses: glyphs of the Inter font are
 * rasterized with Java2D at exact device resolution (font size multiplied
 * by the current GUI scale) and packed into a runtime texture atlas. Text
 * is then drawn 1:1 with device pixels and bilinear filtering, so glyphs
 * look as smooth as a native desktop or web application at every GUI
 * scale, with no pixellation. The vanilla game font is untouched and is
 * only used as a fallback for characters Inter cannot display.
 */
public final class ModernFont {
    private static final int ATLAS_SIZE = 1024;
    private static final int PAD = 4;
    private static final ResourceLocation ATLAS_ID = EliteTeams.id("font_atlas");

    private static ModernFont instance;

    private final Font baseFont;
    private final Map<Long, Glyph> glyphs = new HashMap<>();
    private final Map<Integer, Metrics> metrics = new HashMap<>();
    private net.minecraft.client.renderer.texture.DynamicTexture atlasTexture;
    private float deviceScale = 1.0F;
    private int atlasX;
    private int atlasY;
    private int rowHeight;

    private ModernFont(Font baseFont) {
        this.baseFont = baseFont;
    }

    public static ModernFont get() {
        ModernFont current = instance;
        if (current == null) {
            try (InputStream stream = Minecraft.getInstance().getResourceManager()
                    .open(EliteTeams.id("font/inter-medium.otf"))) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, stream);
                instance = new ModernFont(font);
                current = instance;
            } catch (Exception exception) {
                EliteTeams.LOGGER.error("Failed to load the Inter font, falling back", exception);
                instance = new ModernFont(null);
                current = instance;
            }
        }
        current.syncScale();
        return current;
    }

    public boolean isUsable() {
        return baseFont != null;
    }

    private void syncScale() {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        if (scale != deviceScale) {
            deviceScale = scale;
            glyphs.clear();
            metrics.clear();
            resetAtlas();
        }
    }

    private net.minecraft.client.renderer.texture.DynamicTexture atlas() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean registered = false;
        if (atlasTexture != null) {
            try {
                registered = minecraft.getTextureManager().getTexture(ATLAS_ID) != null;
            } catch (Exception exception) {
                registered = false;
            }
        }
        if (atlasTexture == null || !registered) {
            atlasTexture = new net.minecraft.client.renderer.texture.DynamicTexture(ATLAS_SIZE, ATLAS_SIZE, true);
            minecraft.getTextureManager().register(ATLAS_ID, atlasTexture);
            atlasX = 0;
            atlasY = 0;
            rowHeight = 0;
        }
        return atlasTexture;
    }

    private void resetAtlas() {
        if (atlasTexture != null) {
            com.mojang.blaze3d.platform.NativeImage pixels = atlasTexture.getPixels();
            if (pixels != null) {
                for (int y = 0; y < ATLAS_SIZE; y++) {
                    for (int x = 0; x < ATLAS_SIZE; x++) {
                        pixels.setPixelABGR(x, y, 0);
                    }
                }
                atlasTexture.upload();
            }
            atlasX = 0;
            atlasY = 0;
            rowHeight = 0;
        }
    }

    private static long key(int size, int codePoint) {
        return ((long) size << 21) | (codePoint & 0x1FFFFF);
    }

    private Font sized(int size) {
        return baseFont.deriveFont(Math.max(size * deviceScale, 4.0F));
    }

    private Metrics metrics(int size) {
        Metrics cached = metrics.get(size);
        if (cached != null) {
            return cached;
        }
        java.awt.Font font = sized(size);
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        java.awt.FontMetrics fm = graphics.getFontMetrics(font);
        graphics.dispose();
        Metrics result = new Metrics(
                fm.getAscent() / deviceScale,
                fm.getDescent() / deviceScale,
                (fm.getAscent() + fm.getDescent()) / deviceScale);
        metrics.put(size, result);
        return result;
    }

    public float ascent(int size) {
        if (baseFont == null) {
            return 7.0F;
        }
        return metrics(size).ascent();
    }

    public float descent(int size) {
        if (baseFont == null) {
            return 2.0F;
        }
        return metrics(size).descent();
    }

    public float lineHeight(int size) {
        if (baseFont == null) {
            return 9.0F;
        }
        return metrics(size).height();
    }

    public boolean supports(int codePoint) {
        return baseFont != null && baseFont.canDisplay(codePoint);
    }

    public float width(String text, int size) {
        syncScale();
        if (baseFont == null) {
            return Minecraft.getInstance().font.width(text);
        }
        float total = 0.0F;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (supports(codePoint)) {
                total += glyph(size, codePoint).advance();
            } else {
                total += Minecraft.getInstance().font.width(String.valueOf(Character.toChars(codePoint)));
            }
        }
        return total;
    }

    private Glyph glyph(int size, int codePoint) {
        Glyph cached = glyphs.get(key(size, codePoint));
        if (cached != null) {
            return cached;
        }
        Glyph created = rasterize(size, codePoint);
        glyphs.put(key(size, codePoint), created);
        return created;
    }

    private Glyph rasterize(int size, int codePoint) {
        java.awt.Font font = sized(size);
        java.awt.font.FontRenderContext frc = new java.awt.font.FontRenderContext(
                null, true, true);
        String text = new String(Character.toChars(codePoint));
        GlyphVectorData data = measure(font, frc, text);
        if (data == null) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, data == null ? spaceAdvance(font, frc, text) : 0.0F);
        }
        return bakeGlyph(font, frc, text, data, codePoint);
    }

    private float spaceAdvance(java.awt.Font font, java.awt.font.FontRenderContext frc, String text) {
        Rectangle2D bounds = font.getStringBounds(text, frc);
        return (float) (bounds.getWidth() / deviceScale);
    }

    private GlyphVectorData measure(java.awt.Font font, java.awt.font.FontRenderContext frc, String text) {
        Rectangle2D bounds = font.getStringBounds(text, frc);
        int width = (int) Math.ceil(bounds.getWidth()) + PAD * 2;
        int height = (int) Math.ceil(bounds.getHeight()) + PAD * 2;
        if (width <= PAD * 2 || height <= PAD * 2) {
            return null;
        }
        return new GlyphVectorData((float) bounds.getMinX(), (float) bounds.getMinY(), width, height);
    }

    private Glyph bakeGlyph(java.awt.Font font, java.awt.font.FontRenderContext frc, String text,
                            GlyphVectorData data, int codePoint) {
        BufferedImage image = new BufferedImage(data.width(), data.height(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        graphics.setFont(font);
        graphics.setColor(Color.WHITE);
        float originX = PAD - data.minX();
        float baselineY = PAD - data.minY();
        graphics.drawString(text, originX, baselineY);
        graphics.dispose();

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < data.height(); y++) {
            for (int x = 0; x < data.width(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    if (x < minX) {
                        minX = x;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }
        float advance = spaceAdvance(font, frc, text);
        if (maxX < 0) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        int cropWidth = maxX - minX + 1;
        int cropHeight = maxY - minY + 1;

        net.minecraft.client.renderer.texture.DynamicTexture atlas = atlas();
        com.mojang.blaze3d.platform.NativeImage pixels = atlas.getPixels();
        if (pixels == null) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        if (atlasX + cropWidth > ATLAS_SIZE) {
            atlasX = 0;
            atlasY += rowHeight + 1;
            rowHeight = 0;
        }
        if (atlasY + cropHeight > ATLAS_SIZE) {
            glyphs.clear();
            resetAtlas();
            return glyphFallback(advance);
        }
        for (int y = 0; y < cropHeight; y++) {
            for (int x = 0; x < cropWidth; x++) {
                int argb = image.getRGB(minX + x, minY + y);
                int abgr = (argb & 0xFF00FF00) | ((argb & 0x00FF0000) >>> 16) | ((argb & 0x000000FF) << 16);
                pixels.setPixelABGR(atlasX + x, atlasY + y, abgr);
            }
        }
        atlas.upload();
        if (cropHeight > rowHeight) {
            rowHeight = cropHeight;
        }

        float leftBearing = (minX - (PAD - data.minX())) / deviceScale;
        float topOffset = (minY - (PAD - data.minY())) / deviceScale;
        float u0 = (atlasX + 0.25F) / ATLAS_SIZE;
        float v0 = (atlasY + 0.25F) / ATLAS_SIZE;
        float u1 = (atlasX + cropWidth - 0.25F) / ATLAS_SIZE;
        float v1 = (atlasY + cropHeight - 0.25F) / ATLAS_SIZE;
        atlasX += cropWidth + 1;

        return new Glyph(u0, v0, u1, v1,
                cropWidth / deviceScale, cropHeight / deviceScale,
                leftBearing, topOffset, advance);
    }

    private Glyph glyphFallback(float advance) {
        return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
    }

    /**
     * Draws one line of text at the given baseline. Returns the final cursor X.
     */
    public float draw(GuiGraphics graphics, String text, float x, float baselineY, int size, int color) {
        syncScale();
        if (baseFont == null) {
            Minecraft minecraft = Minecraft.getInstance();
            graphics.drawString(minecraft.font, text,
                    Math.round(x), Math.round(baselineY - 7), color, false);
            return x + minecraft.font.width(text);
        }
        Matrix4f matrix = graphics.pose().last().pose();
        net.minecraft.client.renderer.texture.DynamicTexture atlas = atlas();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BufferBuilder buffer = null;
        float cursor = x;
        float lastX = x;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (!supports(codePoint)) {
                if (buffer != null) {
                    BufferUploader.drawWithShader(buffer.buildOrThrow());
                    buffer = null;
                }
                String piece = String.valueOf(Character.toChars(codePoint));
                net.minecraft.client.gui.Font vanilla = Minecraft.getInstance().font;
                graphics.drawString(vanilla, piece,
                        Math.round(cursor), Math.round(baselineY - 7), color, false);
                cursor += vanilla.width(piece);
                lastX = cursor;
                continue;
            }
            Glyph glyph = glyph(size, codePoint);
            float width = glyph.width();
            float height = glyph.height();
            if (width > 0.0F && height > 0.0F) {
                if (buffer == null) {
                    RenderSystem.setShaderTexture(0, ATLAS_ID);
                    RenderSystem.texParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                            org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
                    RenderSystem.texParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                            org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
                    RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
                    buffer = Tesselator.getInstance().begin(
                            VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                }
                float left = cursor + glyph.leftBearing();
                float top = baselineY + glyph.topOffset();
                quad(buffer, matrix, left, top, left + width, top + height,
                        glyph.u0(), glyph.v0(), glyph.u1(), glyph.v1(), color);
            }
            cursor += glyph.advance();
            lastX = cursor;
        }
        if (buffer != null) {
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }
        RenderSystem.disableBlend();
        return lastX;
    }

    /**
     * Draws text with the top of the line at the given Y.
     */
    public float drawTop(GuiGraphics graphics, String text, float x, float topY, int size, int color) {
        return draw(graphics, text, x, topY + ascent(size), size, color);
    }

    /**
     * Draws horizontally centered text.
     */
    public void drawCentered(GuiGraphics graphics, String text, float centerX, float baselineY, int size, int color) {
        draw(graphics, text, centerX - width(text, size) * 0.5F, baselineY, size, color);
    }

    /**
     * Splits text into lines that fit into maxWidth at the given size.
     */
    public List<String> splitLines(String text, float maxWidth, int size) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            float lineWidth = 0.0F;
            for (String word : paragraph.split(" ")) {
                float wordWidth = width(word, size);
                float spaceWidth = line.length() == 0 ? 0.0F : width(" ", size);
                if (line.length() > 0 && lineWidth + spaceWidth + wordWidth > maxWidth) {
                    lines.add(line.toString());
                    line = new StringBuilder();
                    lineWidth = 0.0F;
                    spaceWidth = 0.0F;
                }
                if (line.length() > 0) {
                    line.append(' ');
                    lineWidth += spaceWidth;
                }
                line.append(word);
                lineWidth += wordWidth;
            }
            lines.add(line.toString());
        }
        return lines;
    }

    private void quad(BufferBuilder buffer, Matrix4f matrix,
                      float x1, float y1, float x2, float y2,
                      float u0, float v0, float u1, float v1, int color) {
        VertexConsumer consumer = buffer.addVertex(matrix, x1, y1, 0.0F);
        consumer.setUv(u0, v0).setColor(color);
        consumer = buffer.addVertex(matrix, x1, y2, 0.0F);
        consumer.setUv(u0, v1).setColor(color);
        consumer = buffer.addVertex(matrix, x2, y2, 0.0F);
        consumer.setUv(u1, v1).setColor(color);
        consumer = buffer.addVertex(matrix, x2, y1, 0.0F);
        consumer.setUv(u1, v0).setColor(color);
    }

    private record GlyphVectorData(float minX, float minY, int width, int height) {
    }

    private record Metrics(float ascent, float descent, float height) {
    }

    private record Glyph(float u0, float v0, float u1, float v1,
                         float width, float height,
                         float leftBearing, float topOffset, float advance) {
    }
}
