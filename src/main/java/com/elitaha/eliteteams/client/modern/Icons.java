package com.elitaha.eliteteams.client.modern;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Line icon set drawn with the modern capsule (rounded line) primitive,
 * so every icon is smooth at any scale, matching the EliteTeams theme.
 */
public final class Icons {
    private Icons() {
    }

    public enum Type {
        PLUS,
        ARROW_RIGHT,
        ARROW_LEFT,
        ARROW_DOWN,
        ARROW_UP,
        ENTER,
        SEND,
        CHECK,
        CROSS,
        PERSON,
        PERSON_PLUS,
        LOCK,
        GLOBE,
        EXIT,
        CHAT,
        CROWN,
        GEAR,
        PENCIL,
        PALETTE,
        SHIELD,
        CLOCK,
        REPLY,
        SPEAKER,
        MUTE,
        SEARCH
    }

    public static void draw(GuiGraphics graphics, Type type, float cx, float cy,
                           float size, int color, float thickness) {
        float half = size * 0.5F;
        switch (type) {
            case PLUS -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.55F, cy, cx + half * 0.55F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx, cy - half * 0.55F, cx, cy + half * 0.55F, thickness, color);
            }
            case ARROW_RIGHT -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.7F, cy, cx + half * 0.55F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.1F, cy - half * 0.45F, cx + half * 0.55F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.1F, cy + half * 0.45F, cx + half * 0.55F, cy, thickness, color);
            }
            case ARROW_DOWN -> {
                ModernGraphics.fillLine(graphics, cx, cy - half * 0.55F, cx, cy + half * 0.55F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.45F, cy + half * 0.1F, cx, cy + half * 0.55F, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.45F, cy + half * 0.1F, cx, cy + half * 0.55F, thickness, color);
            }
            case ARROW_UP -> {
                ModernGraphics.fillLine(graphics, cx, cy - half * 0.55F, cx, cy + half * 0.55F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.45F, cy - half * 0.1F, cx, cy - half * 0.55F, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.45F, cy - half * 0.1F, cx, cy - half * 0.55F, thickness, color);
            }
            case ARROW_LEFT -> {
                ModernGraphics.fillLine(graphics, cx + half * 0.7F, cy, cx - half * 0.55F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.1F, cy - half * 0.45F, cx - half * 0.55F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.1F, cy + half * 0.45F, cx - half * 0.55F, cy, thickness, color);
            }
            case ENTER -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.6F, cy - half * 0.6F,
                        cx - half * 0.6F, cy + half * 0.6F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.6F, cy, cx + half * 0.5F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.05F, cy - half * 0.4F, cx + half * 0.5F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.05F, cy + half * 0.4F, cx + half * 0.5F, cy, thickness, color);
            }
            case SEND -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.6F, cy - half * 0.55F,
                        cx + half * 0.7F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.6F, cy + half * 0.55F,
                        cx + half * 0.7F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.6F, cy - half * 0.55F,
                        cx - half * 0.6F, cy + half * 0.55F, thickness, color);
            }
            case CHECK -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.55F, cy,
                        cx - half * 0.15F, cy + half * 0.4F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.15F, cy + half * 0.4F,
                        cx + half * 0.6F, cy - half * 0.45F, thickness, color);
            }
            case CROSS -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.45F, cy - half * 0.45F,
                        cx + half * 0.45F, cy + half * 0.45F, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.45F, cy - half * 0.45F,
                        cx - half * 0.45F, cy + half * 0.45F, thickness, color);
            }
            case PERSON -> person(graphics, cx, cy, size * 0.95F, color, thickness);
            case PERSON_PLUS -> {
                person(graphics, cx - half * 0.2F, cy, size * 0.7F, color, thickness);
                ModernGraphics.fillLine(graphics, cx + half * 0.35F, cy - half * 0.25F,
                        cx + half * 0.35F, cy + half * 0.25F, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.1F, cy,
                        cx + half * 0.6F, cy, thickness, color);
            }
            case LOCK -> {
                ModernGraphics.fillRoundRect(graphics, cx - half * 0.5F, cy - half * 0.05F,
                        size * 0.5F, size * 0.55F, thickness * 1.4F, color);
                polyline(graphics, thickness, color,
                        cx - half * 0.3F, cy - half * 0.05F,
                        cx - half * 0.3F, cy - half * 0.35F,
                        cx - half * 0.12F, cy - half * 0.55F,
                        cx + half * 0.12F, cy - half * 0.55F,
                        cx + half * 0.3F, cy - half * 0.35F,
                        cx + half * 0.3F, cy - half * 0.05F);
            }
            case GLOBE -> {
                ModernGraphics.strokeRoundRect(graphics, cx - half * 0.7F, cy - half * 0.7F,
                        size * 0.7F, size * 0.7F, half * 0.7F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.55F, cy, cx + half * 0.55F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx, cy - half * 0.5F, cx, cy + half * 0.5F, thickness, color);
            }
            case EXIT -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.7F, cy - half * 0.6F,
                        cx - half * 0.7F, cy + half * 0.6F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.7F, cy - half * 0.6F,
                        cx - half * 0.2F, cy - half * 0.6F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.7F, cy + half * 0.6F,
                        cx - half * 0.2F, cy + half * 0.6F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.3F, cy, cx + half * 0.6F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.2F, cy - half * 0.35F,
                        cx + half * 0.6F, cy, thickness, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.2F, cy + half * 0.35F,
                        cx + half * 0.6F, cy, thickness, color);
            }
            case CHAT -> {
                ModernGraphics.strokeRoundRect(graphics, cx - half * 0.75F, cy - half * 0.65F,
                        size * 0.75F, size * 0.55F, half * 0.35F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.35F, cy + half * 0.45F,
                        cx - half * 0.2F, cy + half * 0.75F, thickness, color);
            }
            case CROWN -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.6F, cy + half * 0.45F,
                        cx + half * 0.6F, cy + half * 0.45F, thickness, color);
                polyline(graphics, thickness, color,
                        cx - half * 0.6F, cy + half * 0.45F,
                        cx - half * 0.6F, cy - half * 0.35F,
                        cx - half * 0.2F, cy + half * 0.05F,
                        cx, cy - half * 0.5F,
                        cx + half * 0.2F, cy + half * 0.05F,
                        cx + half * 0.6F, cy - half * 0.35F,
                        cx + half * 0.6F, cy + half * 0.45F);
            }
            case GEAR -> {
                ModernGraphics.strokeRoundRect(graphics, cx - half * 0.34F, cy - half * 0.34F,
                        size * 0.34F, size * 0.34F, half * 0.34F, thickness, color);
                float r1 = half * 0.55F;
                float r2 = half * 0.8F;
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI * 2.0 * i / 8.0 + Math.PI / 8.0;
                    ModernGraphics.fillLine(graphics,
                            cx + (float) Math.cos(angle) * r1, cy + (float) Math.sin(angle) * r1,
                            cx + (float) Math.cos(angle) * r2, cy + (float) Math.sin(angle) * r2,
                            thickness, color);
                }
            }
            case PENCIL -> {
                ModernGraphics.fillLine(graphics, cx - half * 0.45F, cy + half * 0.45F,
                        cx + half * 0.5F, cy - half * 0.5F, thickness * 1.5F, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.55F, cy + half * 0.3F,
                        cx - half * 0.3F, cy + half * 0.55F, thickness * 1.7F, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.55F, cy + half * 0.55F,
                        cx - half * 0.62F, cy + half * 0.38F, thickness * 1.2F, color);
            }
            case PALETTE -> {
                ModernGraphics.fillCircle(graphics, cx, cy - half * 0.15F, half * 0.38F, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.22F, cy + half * 0.15F,
                        cx, cy + half * 0.62F, thickness * 1.6F, color);
                ModernGraphics.fillLine(graphics, cx + half * 0.22F, cy + half * 0.15F,
                        cx, cy + half * 0.62F, thickness * 1.6F, color);
            }
            case SHIELD -> {
                polyline(graphics, thickness, color,
                        cx - half * 0.5F, cy - half * 0.45F,
                        cx + half * 0.5F, cy - half * 0.45F,
                        cx + half * 0.5F, cy + half * 0.05F,
                        cx, cy + half * 0.6F,
                        cx - half * 0.5F, cy + half * 0.05F,
                        cx - half * 0.5F, cy - half * 0.45F);
            }
            case CLOCK -> {
                ModernGraphics.strokeRoundRect(graphics, cx - half * 0.55F, cy - half * 0.55F,
                        size * 0.55F, size * 0.55F, half * 0.55F, thickness, color);
                ModernGraphics.fillLine(graphics, cx, cy, cx, cy - half * 0.32F, thickness, color);
                ModernGraphics.fillLine(graphics, cx, cy, cx + half * 0.26F, cy + half * 0.1F, thickness, color);
            }
            case REPLY -> {
                // A curved reply arrow: the tail arcs up and around, the
                // head points left
                polyline(graphics, thickness, color,
                        cx + half * 0.45F, cy + half * 0.35F,
                        cx + half * 0.45F, cy + half * 0.02F,
                        cx + half * 0.25F, cy - half * 0.28F,
                        cx - half * 0.05F, cy - half * 0.35F);
                ModernGraphics.fillLine(graphics, cx - half * 0.05F, cy - half * 0.35F,
                        cx - half * 0.4F, cy - half * 0.18F, thickness, color);
                ModernGraphics.fillLine(graphics, cx - half * 0.05F, cy - half * 0.35F,
                        cx - half * 0.28F, cy - half * 0.52F, thickness, color);
            }
            case SPEAKER -> speaker(graphics, cx, cy, size, color, thickness, false);
            case MUTE -> speaker(graphics, cx, cy, size, color, thickness, true);
            case SEARCH -> {
                // A magnifier: the lens on the upper left, the handle to
                // the lower right
                float lensR = half * 0.52F;
                float lensCx = cx - half * 0.14F;
                float lensCy = cy - half * 0.14F;
                ModernGraphics.strokeRoundRect(graphics, lensCx - lensR, lensCy - lensR,
                        lensR * 2.0F, lensR * 2.0F, lensR, thickness, color);
                ModernGraphics.fillLine(graphics, lensCx + lensR * 0.62F, lensCy + lensR * 0.62F,
                        cx + half * 0.55F, cy + half * 0.55F, thickness, color);
            }
        }
    }

    private static void speaker(GuiGraphics graphics, float cx, float cy, float size,
                                 int color, float thickness, boolean crossed) {
        float half = size * 0.5F;
        // Speaker body
        ModernGraphics.fillRoundRect(graphics, cx - half * 0.55F, cy - half * 0.16F,
                size * 0.16F, size * 0.32F, thickness * 0.55F, color);
        // Speaker cone
        ModernGraphics.fillLine(graphics, cx - half * 0.38F, cy - half * 0.16F,
                cx - half * 0.12F, cy - half * 0.4F, thickness, color);
        ModernGraphics.fillLine(graphics, cx - half * 0.38F, cy + half * 0.16F,
                cx - half * 0.12F, cy + half * 0.4F, thickness, color);
        ModernGraphics.fillLine(graphics, cx - half * 0.12F, cy - half * 0.4F,
                cx - half * 0.12F, cy + half * 0.4F, thickness, color);
        if (crossed) {
            ModernGraphics.fillLine(graphics, cx + half * 0.08F, cy - half * 0.22F,
                    cx + half * 0.48F, cy + half * 0.22F, thickness, color);
            ModernGraphics.fillLine(graphics, cx + half * 0.48F, cy - half * 0.22F,
                    cx + half * 0.08F, cy + half * 0.22F, thickness, color);
        } else {
            ModernGraphics.fillLine(graphics, cx + half * 0.1F, cy - half * 0.18F,
                    cx + half * 0.1F, cy + half * 0.18F, thickness, color);
            ModernGraphics.fillLine(graphics, cx + half * 0.34F, cy - half * 0.3F,
                    cx + half * 0.34F, cy + half * 0.3F, thickness, color);
        }
    }

    private static void person(GuiGraphics graphics, float cx, float cy, float size,
                               int color, float thickness) {
        float half = size * 0.5F;
        ModernGraphics.fillCircle(graphics, cx, cy - half * 0.4F, half * 0.32F, color);
        ModernGraphics.fillLine(graphics, cx - half * 0.5F, cy + half * 0.55F,
                cx + half * 0.5F, cy + half * 0.55F, half * 0.7F, color);
    }

    private static void polyline(GuiGraphics graphics, float thickness, int color, float... points) {
        for (int i = 0; i + 3 < points.length; i += 2) {
            ModernGraphics.fillLine(graphics, points[i], points[i + 1],
                    points[i + 2], points[i + 3], thickness, color);
        }
    }
}
