package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.EliteTeams;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.UUID;

/**
 * Draws a player's skin face as a framed rounded square.
 *
 * The face region (8,8)-(16,16) plus the hat overlay (40,8)-(48,16) of
 * the 64x64 skin texture is drawn edge-to-edge through the round-tex
 * shader: the face covers the whole frame square with no gaps, the
 * smooth linear upscale keeps the modern look, and the shader discards
 * every pixel outside the rounded shape so no corner ever crosses the
 * frame border drawn on top. The shader maps the top of the frame to
 * UVMin and the bottom to UVMax, so the V range is passed in natural
 * order (top of the face region first) to keep the face upright.
 */
public final class FaceRenderer {
    private FaceRenderer() {
    }

    /**
     * The decorative member frame image (26x26): the player's face is
     * placed on top of it, shrunk to the image's inner square (18x18 at
     * the 26px grid) so the drawn borders of the picture stay visible
     * around the skin.
     */
    private static final ResourceLocation MEMBER_FRAME =
            EliteTeams.id("textures/gui/member_frame.png");
    private static final float FRAME_INSET = 4.0F / 26.0F;

    /**
     * Draws the framed rounded face with the standard neutral frame color.
     */
    public static void drawFace(GuiGraphics graphics, UUID playerId, String name,
                                float x, float y, float size, int fallbackColor) {
        drawFace(graphics, playerId, name, x, y, size, fallbackColor, ModernTheme.FACE_FRAME);
    }

    /**
     * Draws a member profile picture inside the decorative frame image:
     * the picture itself is stretched over the whole square and the
     * player's skin face is placed on top of it, shrunk to the inner
     * window of the frame so its own drawn borders stay visible around
     * the skin (replacing the old rounded frame entirely).
     */
    public static void drawFramedFace(GuiGraphics graphics, UUID playerId, String name,
                                      float x, float y, float size, int fallbackColor) {
        // 1. The frame picture fills the whole square
        int px = Math.round(x);
        int py = Math.round(y);
        int ps = Math.max(1, Math.round(size));
        RenderSystem.setShaderTexture(0, MEMBER_FRAME);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        graphics.blit(MEMBER_FRAME, px, py, ps, ps, 0.0F, 0.0F, 26, 26, 26, 26);
        RenderSystem.setShaderTexture(0, MEMBER_FRAME);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        // 2. The skin face sits on top, inset to the inner window of the
        // frame so the borders of the picture remain visible
        float inset = size * FRAME_INSET;
        float faceSize = size - inset * 2.0F;
        int fx = Math.round(x + inset);
        int fy = Math.round(y + inset);
        int fs = Math.max(1, Math.round(faceSize));
        PlayerInfo info = Minecraft.getInstance().getConnection() != null
                ? Minecraft.getInstance().getConnection().getPlayerInfo(playerId)
                : null;
        if (info != null) {
            ResourceLocation skin = info.getSkin().texture();
            RenderSystem.setShaderTexture(0, skin);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            // Face layer plus hat overlay, both stretched onto the inner
            // window square
            graphics.blit(skin, fx, fy, fs, fs, 8.0F, 8.0F, 8, 8, 64, 64);
            graphics.blit(skin, fx, fy, fs, fs, 40.0F, 8.0F, 8, 8, 64, 64);
            // Hand the skin texture back its default crisp filtering so
            // the rest of the game renders exactly like vanilla
            ModernGraphics.resetTextureFilter(skin);
        } else {
            // No skin yet: a tinted placeholder with the initial inside
            // the frame window
            ModernGraphics.fillRoundRect(graphics, x + inset, y + inset, faceSize, faceSize,
                    0.0F, (fallbackColor & 0x33FFFFFF) | (fallbackColor & 0xFF000000));
            ModernFont font = ModernFont.get();
            String initial = name == null || name.isEmpty() ? "?"
                    : name.substring(0, 1).toUpperCase();
            float fontSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
            float initialWidth = font.width(initial, fontSize);
            font.draw(graphics, initial, x + inset + (faceSize - initialWidth) * 0.5F,
                    y + inset + faceSize * 0.5F + font.ascent(fontSize) * 0.5F,
                    fontSize, 0xFFF2F3F5);
        }
    }

    /**
     * Draws the framed rounded face of the given player, or a colored
     * placeholder with the initial when the skin is not available. The
     * face is enlarged to fill the entire frame (no inset, no empty
     * gaps), the rounded-rect shader clip hides every corner that would
     * otherwise stick out of the rounded frame, and the frame border is
     * drawn in the given color (for example the member's rank color in
     * the team list) on top of the face edge.
     */
    public static void drawFace(GuiGraphics graphics, UUID playerId, String name,
                                float x, float y, float size, int fallbackColor, int frameColor) {
        float scale = ModernTheme.scale();
        float radius = Math.min(size * 0.22F, ModernTheme.RADIUS_SMALL);
        float border = Math.max(0.75F, 1.0F * scale);
        PlayerInfo info = Minecraft.getInstance().getConnection() != null
                ? Minecraft.getInstance().getConnection().getPlayerInfo(playerId)
                : null;
        if (info != null) {
            ResourceLocation skin = info.getSkin().texture();
            // Face layer + hat overlay, both mapped onto the full frame
            // square: the round-tex shader clips them to the rounded
            // shape, so the enlarged face never leaves the frame and its
            // corners are hidden completely under the rounded clip. The
            // shader samples UVMin at the top of the frame and UVMax at
            // the bottom, so V runs in natural order: the top of the
            // drawn face samples the top of the face region (V = 8/64)
            // and the bottom samples the chin (V = 16/64).
            ModernGraphics.drawTexRoundRect(graphics, skin, x, y, size, size, radius,
                    8.0F / 64.0F, 8.0F / 64.0F, 16.0F / 64.0F, 16.0F / 64.0F,
                    0xFFFFFFFF, true);
            ModernGraphics.drawTexRoundRect(graphics, skin, x, y, size, size, radius,
                    40.0F / 64.0F, 8.0F / 64.0F, 48.0F / 64.0F, 16.0F / 64.0F,
                    0xFFFFFFFF, true);
            // Hand the skin texture back its default crisp filtering so
            // the rest of the game (player list, player models) renders
            // exactly like vanilla.
            ModernGraphics.resetTextureFilter(skin);
        } else {
            ModernGraphics.fillRoundRect(graphics, x, y, size, size, radius,
                    (fallbackColor & 0x33FFFFFF) | (fallbackColor & 0xFF000000));
            ModernFont font = ModernFont.get();
            String initial = name == null || name.isEmpty() ? "?"
                    : name.substring(0, 1).toUpperCase();
            float initialWidth = font.width(initial, ModernTheme.fs(ModernTheme.FONT_SMALL));
            font.draw(graphics, initial, x + (size - initialWidth) * 0.5F,
                    y + size * 0.5F + font.ascent(ModernTheme.fs(ModernTheme.FONT_SMALL)) * 0.5F,
                    ModernTheme.fs(ModernTheme.FONT_SMALL), 0xFFF2F3F5);
        }
        // Frame border on top of the face edge, drawn with a thickness
        // tied to the dynamic UI scale
        ModernGraphics.strokeRoundRect(graphics, x, y, size, size, radius,
                border, frameColor);
    }

    /**
     * Draws a small presence dot (green online / gray offline) at the
     * bottom-right corner of a face.
     */
    public static void drawPresenceDot(GuiGraphics graphics, float faceRight, float faceBottom,
                                       boolean online) {
        ModernGraphics.fillCircle(graphics, faceRight - 1.5F, faceBottom - 1.5F, 3.2F,
                0xFF14161B);
        ModernGraphics.fillCircle(graphics, faceRight - 1.5F, faceBottom - 1.5F, 2.4F,
                online ? ModernTheme.ONLINE : ModernTheme.OFFLINE);
    }
}
