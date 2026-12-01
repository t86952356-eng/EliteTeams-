package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;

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
 *
 * drawFace draws the simple classic outline frame; drawFramedFace
 * wraps the face in the frame design selected in the personal profile
 * (see FrameStyles) painted in the given color - the member's rank
 * color in the team list.
 */
public final class FaceRenderer {
    private FaceRenderer() {
    }

    /**
     * Draws the framed rounded face with the standard neutral frame color.
     */
    public static void drawFace(GuiGraphics graphics, UUID playerId, String name,
                                float x, float y, float size, int fallbackColor) {
        drawFace(graphics, playerId, name, x, y, size, fallbackColor, ModernTheme.FACE_FRAME);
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
        drawSkinFace(graphics, playerId, name, x, y, size, fallbackColor);
        float scale = ModernTheme.scale();
        float radius = Math.min(size * 0.22F, ModernTheme.RADIUS_SMALL);
        float border = Math.max(0.75F, 1.0F * scale);
        ModernGraphics.strokeRoundRect(graphics, x, y, size, size, radius, border, frameColor);
    }

    /**
     * Draws a member profile picture inside the frame design selected
     * in the personal profile: the design's base layer (glow or mat)
     * sits under the skin face, the face fills the square edge to edge
     * clipped by the rounded shape, and the design's frame layer is
     * painted on top in the given color (the member's rank color).
     */
    public static void drawFramedFace(GuiGraphics graphics, UUID playerId, String name,
                                      float x, float y, float size, int fallbackColor,
                                      int frameColor) {
        int style = ClientFrameStore.style();
        FrameStyles.drawBase(graphics, style, x, y, size, frameColor);
        drawSkinFace(graphics, playerId, name, x, y, size, fallbackColor);
        FrameStyles.drawFrame(graphics, style, x, y, size, frameColor);
    }

    /**
     * The skin face itself (plus the hat overlay) filling the whole
     * square, or the tinted placeholder with the initial while the skin
     * texture is not available yet.
     */
    private static void drawSkinFace(GuiGraphics graphics, UUID playerId, String name,
                                     float x, float y, float size, int fallbackColor) {
        float radius = Math.min(size * 0.22F, ModernTheme.RADIUS_SMALL);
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
