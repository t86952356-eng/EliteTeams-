package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Client-side helpers that paint rank names in their rank colors. The
 * Master Builder rank uses two alternating colors (blue and green), so
 * its label is drawn letter by letter; every other rank is a single
 * flat color.
 */
public final class RankStyle {
    private RankStyle() {
    }

    /**
     * The main display color of the rank.
     */
    public static int color(TeamRank rank) {
        return rank == null ? TeamRank.MEMBER.colorA() : rank.colorA();
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }

    /**
     * Draws a rank label (with or without surrounding parentheses) in
     * the rank color, alternating letters for the dual-color rank.
     * Returns the x position after the label.
     */
    public static float drawLabel(ModernFont font, GuiGraphics graphics, TeamRank rank,
                                  boolean parentheses, float x, float baseline, float size) {
        return drawLabel(font, graphics, rank, parentheses, x, baseline, size, 1.0F);
    }

    /**
     * Same as drawLabel with a fade factor for dialogs that animate
     * their opacity.
     */
    public static float drawLabel(ModernFont font, GuiGraphics graphics, TeamRank rank,
                                  boolean parentheses, float x, float baseline, float size,
                                  float alpha) {
        if (rank == null) {
            return x;
        }
        float cursor = x;
        if (parentheses) {
            cursor = font.draw(graphics, "(", cursor, baseline, size, fade(0xFFFFFFFF, alpha));
        }
        if (rank.dualColor()) {
            // Alternate letters between the rank's two colors
            int colorA = fade(rank.colorA(), alpha);
            int colorB = fade(rank.colorB(), alpha);
            String name = rank.display();
            for (int i = 0; i < name.length(); i++) {
                String letter = name.substring(i, i + 1);
                cursor = font.draw(graphics, letter, cursor, baseline, size,
                        (i & 1) == 0 ? colorA : colorB);
            }
        } else {
            cursor = font.draw(graphics, rank.display(), cursor, baseline, size,
                    fade(rank.colorA(), alpha));
        }
        if (parentheses) {
            cursor = font.draw(graphics, ")", cursor, baseline, size, fade(0xFFFFFFFF, alpha));
        }
        return cursor;
    }

    /**
     * The width a rank label occupies (matching drawLabel).
     */
    public static float labelWidth(ModernFont font, TeamRank rank, boolean parentheses, float size) {
        if (rank == null) {
            return 0.0F;
        }
        float width = font.width(rank.display(), size);
        return parentheses ? width + font.width("()", size) : width;
    }
}
