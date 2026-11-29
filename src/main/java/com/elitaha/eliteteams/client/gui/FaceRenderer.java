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
 * Draws a player's skin face as a framed square.
 *
 * The face region (8,8)-(16,16) plus the hat overlay (40,8)-(48,16) of
 * the 64x64 skin texture is drawn with the vanilla texture blit - the
 * exact same way the vanilla player list renders heads - so the
 * orientation and pixels are always correct. A smooth rounded frame
 * border is drawn around the face on top.
 */
public final class FaceRenderer {
    private FaceRenderer() {
    }

    /**
     * Draws the framed square face of the given player, or a colored
     * placeholder with the initial when the skin is not available.
     */
    public static void drawFace(GuiGraphics graphics, UUID playerId, String name,
                                float x, float y, float size, int fallbackColor) {
        float radius = Math.min(size * 0.22F, ModernTheme.RADIUS_SMALL);
        PlayerInfo info = Minecraft.getInstance().getConnection() != null
                ? Minecraft.getInstance().getConnection().getPlayerInfo(playerId)
                : null;
        if (info != null) {
            ResourceLocation skin = info.getSkin().texture();
            int px = Math.round(x);
            int py = Math.round(y);
            int ps = Math.max(1, Math.round(size));
            // Face layer + hat overlay, drawn upright exactly like the
            // vanilla player-list heads.
            graphics.blit(skin, px, py, ps, ps, 8.0F, 8.0F, 8, 8, 64, 64);
            graphics.blit(skin, px, py, ps, ps, 40.0F, 8.0F, 8, 8, 64, 64);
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
        // Frame border around the face
        ModernGraphics.strokeRoundRect(graphics, x - 1.0F, y - 1.0F, size + 2.0F, size + 2.0F,
                radius + 1.0F, 1.2F, ModernTheme.FACE_FRAME);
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
