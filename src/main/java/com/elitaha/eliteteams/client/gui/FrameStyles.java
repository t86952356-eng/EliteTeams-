package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Quaternionf;

/**
 * The ten avatar frame designs selectable in the personal profile. Every
 * design is drawn procedurally with the smooth SDF renderer and takes
 * the frame color of the member it wraps (their rank color), so a
 * design reads well in every color.
 *
 * Each design has up to two layers: drawBase runs before the skin face
 * (glows and mats that must sit behind it), drawFrame runs after it
 * (outlines, brackets, dots, pins). The face itself always fills the
 * square and is clipped by the rounded shape.
 */
public final class FrameStyles {
    private FrameStyles() {
    }

    public static final int COUNT = 10;

    public static final String[] NAMES = {
            "Classic",
            "Bold",
            "Double Line",
            "Corner Brackets",
            "Royal",
            "Soft Glow",
            "Side Ticks",
            "Framed Mat",
            "Dashed",
            "Diamond Pin"
    };

    /**
     * The layer below the skin face (glows and mats).
     */
    public static void drawBase(GuiGraphics graphics, int style, float x, float y,
                                float size, int color) {
        float scale = ModernTheme.scale();
        switch (clamp(style)) {
            case 5 -> ModernGraphics.fillShadow(graphics, x, y, size, size, radius(size),
                    withAlpha(color, 0.45F), 5.0F * scale, 1.5F * scale);
            case 7 -> ModernGraphics.fillRoundRect(graphics, x - 3.0F * scale, y - 3.0F * scale,
                    size + 6.0F * scale, size + 6.0F * scale, radius(size) + 3.0F * scale,
                    ModernButton.blend(0xFF171A20, color, 0.30F));
            default -> {
            }
        }
    }

    /**
     * The frame layer above the skin face.
     */
    public static void drawFrame(GuiGraphics graphics, int style, float x, float y,
                                 float size, int color) {
        float scale = ModernTheme.scale();
        float r = radius(size);
        switch (clamp(style)) {
            case 0 -> stroke(graphics, x, y, size, r, 1.0F * scale, color);
            case 1 -> stroke(graphics, x, y, size, r, 2.2F * scale, color);
            case 2 -> {
                stroke(graphics, x, y, size, r, 1.1F * scale, color);
                float inset = 2.8F * scale;
                stroke(graphics, x + inset, y + inset, size - inset * 2.0F,
                        Math.max(r - inset, 0.0F), 0.8F * scale, color);
            }
            case 3 -> {
                stroke(graphics, x, y, size, r, 0.7F * scale, color);
                float t = 1.8F * scale;
                float length = size * 0.26F;
                // Four L-shaped corner brackets on the thin outline
                ModernGraphics.fillLine(graphics, x, y, x + length, y, t, color);
                ModernGraphics.fillLine(graphics, x, y, x, y + length, t, color);
                ModernGraphics.fillLine(graphics, x + size, y, x + size - length, y, t, color);
                ModernGraphics.fillLine(graphics, x + size, y, x + size, y + length, t, color);
                ModernGraphics.fillLine(graphics, x, y + size, x + length, y + size, t, color);
                ModernGraphics.fillLine(graphics, x, y + size, x, y + size - length, t, color);
                ModernGraphics.fillLine(graphics, x + size, y + size, x + size - length, y + size, t, color);
                ModernGraphics.fillLine(graphics, x + size, y + size, x + size, y + size - length, t, color);
            }
            case 4 -> {
                stroke(graphics, x, y, size, r, 1.4F * scale, color);
                float inset = 2.5F * scale;
                stroke(graphics, x + inset, y + inset, size - inset * 2.0F,
                        Math.max(r - inset, 0.0F), 0.7F * scale, color);
                // A dot on every corner of the double royal frame
                float dot = 1.1F * scale;
                ModernGraphics.fillCircle(graphics, x, y, dot, color);
                ModernGraphics.fillCircle(graphics, x + size, y, dot, color);
                ModernGraphics.fillCircle(graphics, x, y + size, dot, color);
                ModernGraphics.fillCircle(graphics, x + size, y + size, dot, color);
            }
            case 5 -> stroke(graphics, x, y, size, r, 1.0F * scale, color);
            case 6 -> {
                stroke(graphics, x, y, size, r, 0.9F * scale, color);
                // Four ticks crossing the border at the side midpoints
                float t = 1.5F * scale;
                float half = 2.5F * scale;
                float cx = x + size * 0.5F;
                float cy = y + size * 0.5F;
                ModernGraphics.fillLine(graphics, cx, y - half, cx, y + half, t, color);
                ModernGraphics.fillLine(graphics, cx, y + size - half, cx, y + size + half, t, color);
                ModernGraphics.fillLine(graphics, x - half, cy, x + half, cy, t, color);
                ModernGraphics.fillLine(graphics, x + size - half, cy, x + size + half, cy, t, color);
            }
            case 7 -> stroke(graphics, x, y, size, r, 1.0F * scale, color);
            case 8 -> {
                // Dashed border: two dashes per side, the corners stay open
                float t = 1.6F * scale;
                float a = size * 0.18F;
                float b = size * 0.44F;
                float c = size * 0.56F;
                float d = size * 0.82F;
                ModernGraphics.fillLine(graphics, x + a, y, x + b, y, t, color);
                ModernGraphics.fillLine(graphics, x + c, y, x + d, y, t, color);
                ModernGraphics.fillLine(graphics, x + a, y + size, x + b, y + size, t, color);
                ModernGraphics.fillLine(graphics, x + c, y + size, x + d, y + size, t, color);
                ModernGraphics.fillLine(graphics, x, y + a, x, y + b, t, color);
                ModernGraphics.fillLine(graphics, x, y + c, x, y + d, t, color);
                ModernGraphics.fillLine(graphics, x + size, y + a, x + size, y + b, t, color);
                ModernGraphics.fillLine(graphics, x + size, y + c, x + size, y + d, t, color);
            }
            case 9 -> {
                stroke(graphics, x, y, size, r, 1.1F * scale, color);
                // A small diamond pin on the top-right corner
                float pin = 2.6F * scale;
                graphics.pose().pushPose();
                graphics.pose().translate(x + size, y, 0.0F);
                graphics.pose().mulPose(new Quaternionf().rotationZ((float) Math.toRadians(45.0)));
                ModernGraphics.fillRoundRect(graphics, -pin, -pin, pin * 2.0F, pin * 2.0F,
                        0.6F * scale, color);
                graphics.pose().popPose();
            }
            default -> {
            }
        }
    }

    private static void stroke(GuiGraphics graphics, float x, float y, float size,
                               float radius, float thickness, int color) {
        ModernGraphics.strokeRoundRect(graphics, x, y, size, size, radius, thickness, color);
    }

    private static float radius(float size) {
        return Math.min(size * 0.22F, ModernTheme.RADIUS_SMALL);
    }

    private static int withAlpha(int color, float alpha) {
        int target = Math.round(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }

    private static int clamp(int style) {
        return Math.clamp(style, 0, COUNT - 1);
    }
}
