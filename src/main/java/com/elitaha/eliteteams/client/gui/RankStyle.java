package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-side helpers that paint rank names in their rank colors. The
 * Master Builder rank uses two alternating colors (blue and green), so
 * its label is drawn letter by letter; every other rank is a single
 * flat color.
 *
 * Every rank also carries a rank item icon drawn right after the rank
 * name INSIDE the parentheses, tight against the closing one (so a
 * parenthesized label reads "(Elite<diamond>)" with no gap between
 * the item and the bracket) at the size of the rank label's font, and
 * dipped a touch below the baseline so its optical middle lines up
 * with the rank name instead of sitting high: the nether
 * star for the Owner, the netherite ingot for the Co-Owner, the wind
 * charge for the Admin, the diamond for the Elite, the iron ingot for
 * Mekanism, the redstone dust for the Energy Expert, the map for the
 * Engineering Expert, the oak planks face for the Master Builder and
 * the mace for the Combat Master. The Explorer and the plain Member
 * carry no item. Each member can individually turn their item off
 * through the permissions menu (the showIcon switch of their role),
 * which is why every label helper takes the flag along.
 */
public final class RankStyle {
    private RankStyle() {
    }

    private static final ResourceLocation NETHERITE_INGOT =
            ResourceLocation.withDefaultNamespace("textures/item/netherite_ingot.png");
    private static final ResourceLocation WIND_CHARGE =
            ResourceLocation.withDefaultNamespace("textures/item/wind_charge.png");
    private static final ResourceLocation DIAMOND =
            ResourceLocation.withDefaultNamespace("textures/item/diamond.png");
    private static final ResourceLocation IRON_INGOT =
            ResourceLocation.withDefaultNamespace("textures/item/iron_ingot.png");
    private static final ResourceLocation REDSTONE =
            ResourceLocation.withDefaultNamespace("textures/item/redstone.png");
    private static final ResourceLocation MAP =
            ResourceLocation.withDefaultNamespace("textures/item/map.png");
    private static final ResourceLocation OAK_PLANKS =
            ResourceLocation.withDefaultNamespace("textures/block/oak_planks.png");
    private static final ResourceLocation MACE =
            ResourceLocation.withDefaultNamespace("textures/item/mace.png");

    /**
     * The main display color of the rank.
     */
    public static int color(TeamRank rank) {
        return rank == null ? TeamRank.MEMBER.colorA() : rank.colorA();
    }

    /**
     * The rank item icon texture, or null for the ranks without one
     * (Member and The Explorer).
     */
    public static ResourceLocation icon(TeamRank rank) {
        if (rank == null) {
            return null;
        }
        return switch (rank) {
            case OWNER -> ItemIcons.NETHER_STAR;
            case CO_OWNER -> NETHERITE_INGOT;
            case ADMIN -> WIND_CHARGE;
            case ELITE -> DIAMOND;
            case MEKANISM -> IRON_INGOT;
            case ENERGY_EXPERT -> REDSTONE;
            case ENGINEERING_EXPERT -> MAP;
            case MASTER_BUILDER -> OAK_PLANKS;
            case COMBAT_MASTER -> MACE;
            default -> null;
        };
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }

    /**
     * The horizontal gap between the rank label and its item icon (a
     * fraction of the font size, so it scales with the label).
     */
    private static float iconGap(float size) {
        return size * 0.2F;
    }

    /**
     * The width the rank item occupies after a label (gap + icon), or
     * zero when the rank has no item.
     */
    public static float iconWidth(TeamRank rank, float size) {
        return icon(rank) == null ? 0.0F : iconGap(size) + size;
    }

    /**
     * Draws the rank item icon after a label, sized to the rank label's
     * font and nudged a touch below the text baseline so its optical
     * center matches the rank name's (a fully baseline-aligned square
     * reads as floating too high). Returns the x position after the
     * icon (unchanged when the rank carries no item or the icon is
     * dimmed out by the caller).
     */
    public static float drawIcon(GuiGraphics graphics, TeamRank rank,
                                 float x, float baseline, float size, boolean dimmed) {
        ResourceLocation texture = icon(rank);
        if (texture == null) {
            return x;
        }
        float dip = size * 0.15F;
        ItemIcons.draw(graphics, texture, x + iconGap(size), baseline - size + dip, size,
                dimmed, true);
        return x + iconGap(size) + size;
    }

    /**
     * Draws a rank label (with or without surrounding parentheses) in
     * the rank color. With parentheses the rank item icon sits inside
     * them, right after the rank name; without parentheses it trails
     * the name directly. Returns the x position after the label.
     */
    public static float drawLabel(ModernFont font, GuiGraphics graphics, TeamRank rank,
                                  boolean parentheses, float x, float baseline, float size) {
        return drawLabel(font, graphics, rank, parentheses, x, baseline, size, 1.0F, true);
    }

    /**
     * Same as drawLabel with a fade factor for dialogs that animate
     * their opacity.
     */
    public static float drawLabel(ModernFont font, GuiGraphics graphics, TeamRank rank,
                                  boolean parentheses, float x, float baseline, float size,
                                  float alpha) {
        return drawLabel(font, graphics, rank, parentheses, x, baseline, size, alpha, true);
    }

    /**
     * Same as drawLabel, with the member's individual rank item
     * visibility (the showIcon switch of their role).
     */
    public static float drawLabel(ModernFont font, GuiGraphics graphics, TeamRank rank,
                                  boolean parentheses, float x, float baseline, float size,
                                  float alpha, boolean showIcon) {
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
        // The item icon sits INSIDE the closing parenthesis, tight
        // against it - no gap between the item and the bracket
        if (showIcon) {
            cursor = drawIcon(graphics, rank, cursor, baseline, size, false);
        }
        if (parentheses) {
            cursor = font.draw(graphics, ")", cursor, baseline, size, fade(0xFFFFFFFF, alpha));
        }
        return cursor;
    }

    /**
     * The width a rank label occupies (matching drawLabel) including
     * the rank item icon.
     */
    public static float labelWidth(ModernFont font, TeamRank rank, boolean parentheses, float size) {
        return labelWidth(font, rank, parentheses, size, true);
    }

    /**
     * The width a rank label occupies (matching drawLabel): with
     * parentheses the item icon lives between the rank name and the
     * closing bracket, tight against it.
     */
    public static float labelWidth(ModernFont font, TeamRank rank, boolean parentheses,
                                   float size, boolean showIcon) {
        if (rank == null) {
            return 0.0F;
        }
        float width = font.width(rank.display(), size);
        if (showIcon && icon(rank) != null) {
            width += iconWidth(rank, size);
        }
        if (parentheses) {
            width += font.width("()", size);
        }
        return width;
    }

    /**
     * Same as drawLabel but every text pass carries the classic one-pixel
     * drop shadow (ModernFont.drawWithShadow), for the pixel-art chat
     * design. Item icons and the dual-color letter alternation behave
     * exactly like the smooth variant.
     */
    public static float drawLabelShadow(ModernFont font, GuiGraphics graphics, TeamRank rank,
                                        boolean parentheses, float x, float baseline, float size,
                                        float alpha, boolean showIcon) {
        if (rank == null) {
            return x;
        }
        float cursor = x;
        if (parentheses) {
            cursor = font.drawWithShadow(graphics, "(", cursor, baseline, size, fade(0xFFFFFFFF, alpha));
        }
        if (rank.dualColor()) {
            int colorA = fade(rank.colorA(), alpha);
            int colorB = fade(rank.colorB(), alpha);
            String name = rank.display();
            for (int i = 0; i < name.length(); i++) {
                String letter = name.substring(i, i + 1);
                cursor = font.drawWithShadow(graphics, letter, cursor, baseline, size,
                        (i & 1) == 0 ? colorA : colorB);
            }
        } else {
            cursor = font.drawWithShadow(graphics, rank.display(), cursor, baseline, size,
                    fade(rank.colorA(), alpha));
        }
        // The item icon sits INSIDE the closing parenthesis, tight
        // against it - no gap between the item and the bracket
        if (showIcon) {
            cursor = drawIcon(graphics, rank, cursor, baseline, size, false);
        }
        if (parentheses) {
            cursor = font.drawWithShadow(graphics, ")", cursor, baseline, size, fade(0xFFFFFFFF, alpha));
        }
        return cursor;
    }
}
