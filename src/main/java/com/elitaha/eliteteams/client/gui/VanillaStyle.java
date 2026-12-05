package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.UUID;

/**
 * The palette and the pixel drawing helpers of the classic-Minecraft
 * chat design (the Vanilla theme picked in the personal profile).
 *
 * Everything here is flat pixel art: hard 1-2px borders and bevels, no
 * gradients, no smooth curves, no blur and no glow (the only corner
 * softening anywhere is the two-step pixel staircase cut of the message
 * plates, still pure hard squares). The shared
 * surfaces (the window panel, the lists, the input) are drawn as raised
 * or sunken stone rectangles with a 3D bevel - light edge on top/left
 * and dark edge on bottom/right for raised surfaces, the exact inverse
 * for sunken ones - exactly like the classic inventory and container
 * windows of the game. The header is a dark-wood bar with its own
 * darker border and plank lines.
 *
 * The palette (a deliberately narrow stone-and-wood set with gold, red
 * and green accents) is shared by VanillaChatScreen, PixelButton and
 * the miniature preview of the profile picker.
 */
public final class VanillaStyle {
    private VanillaStyle() {
    }

    // ------------------------------------------------------------------
    // Palette
    // ------------------------------------------------------------------

    // Stone surfaces
    public static final int BORDER = 0xFF1A1A1A;
    public static final int PANEL = 0xFF2E2E2E;
    public static final int INNER = 0xFF1E1E1E;
    public static final int INNER_2 = 0xFF262626;
    public static final int PLATE = 0xFF303030;
    public static final int BEVEL_LIGHT = 0xFF5A5A5A;
    public static final int BEVEL_DARK = 0xFF101010;
    public static final int CARD_BORDER = 0xFF0A0A0A;

    // Wood surfaces
    public static final int WOOD = 0xFF3B2A1A;
    public static final int WOOD_DARK = 0xFF1F150B;
    public static final int WOOD_LIGHT = 0xFF5D4426;
    public static final int WOOD_PLANK = 0xFF2A1C0F;

    // Accents
    public static final int GOLD = 0xFFF5B800;
    public static final int GOLD_BRIGHT = 0xFFFFAA00;
    public static final int GOLD_DARK = 0xFF8A6D1F;
    public static final int RED = 0xFFFF5555;
    public static final int GREEN = 0xFF55FF55;
    public static final int AQUA = 0xFF55FFFF;
    // The purple of the System speaker of the announcements (the same
    // tone the Vanilla chat theme entry carries)
    public static final int PURPLE = 0xFFAA55FF;

    /**
     * The light transparent team-color veil of the system message
     * backgrounds (v1.7.1): the announcements wear the team's own color
     * at a low alpha over the conversation ground, so they read at a
     * glance as the team's voice while staying clearly apart from the
     * member plates - and the tint follows the team color everywhere.
     */
    public static int systemVeil(int teamColor) {
        return (teamColor & 0x00FFFFFF) | 0x33000000;
    }

    // Text tones
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFFAAAAAA;
    public static final int GRAY_DIM = 0xFF8A8A8A;
    public static final int TEXT_ON_GREEN = 0xFF143A14;
    public static final int TEXT_ON_GOLD = 0xFF3A2B00;

    // The event keywords of the system announcements, in the vanilla
    // chat tones of this design
    public static final Map<String, Integer> SYSTEM_KEYWORD_COLORS = Map.of(
            "online", GREEN,
            "kicked", RED,
            "left", GRAY,
            "joined", AQUA);

    // ------------------------------------------------------------------
    // Rect helpers (integer pixel rectangles)
    // ------------------------------------------------------------------

    /**
     * A flat axis-aligned rectangle (GuiGraphics.fill with rounded
     * coordinates) - the single building block of the whole design.
     */
    public static void fill(GuiGraphics graphics, float x, float y, float w, float h, int color) {
        graphics.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), color);
    }

    /**
     * A one-pixel hard border around a rectangle.
     */
    public static void pixelBorder(GuiGraphics graphics, float x, float y, float w, float h, int color) {
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        int x1 = Math.round(x + w);
        int y1 = Math.round(y + h);
        graphics.fill(x0, y0, x1, y0 + 1, color);
        graphics.fill(x0, y1 - 1, x1, y1, color);
        graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, color);
        graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, color);
    }

    /**
     * One-pixel 3D bevel strips inside a rectangle: the top and left
     * edges in the first color, the bottom and right edges in the second.
     * Raised surfaces pass (light, dark), sunken surfaces pass (dark,
     * light) - the pressed state of a button swaps the two.
     */
    public static void bevel(GuiGraphics graphics, float x, float y, float w, float h,
                             int topLeft, int bottomRight) {
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        int x1 = Math.round(x + w);
        int y1 = Math.round(y + h);
        graphics.fill(x0, y0, x1, y0 + 1, topLeft);
        graphics.fill(x0, y1 - 1, x1, y1, bottomRight);
        graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, topLeft);
        graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, bottomRight);
    }

    /**
     * A raised stone surface: black border, flat body, raised bevel.
     */
    public static void raised(GuiGraphics graphics, float x, float y, float w, float h, int body) {
        pixelBorder(graphics, x, y, w, h, CARD_BORDER);
        fill(graphics, x + 1, y + 1, w - 2, h - 2, body);
        bevel(graphics, x + 1, y + 1, w - 2, h - 2, BEVEL_LIGHT, BEVEL_DARK);
    }

    /**
     * A sunken stone surface (lists and text fields): black border, flat
     * body, inverted bevel so the surface reads as carved into the panel.
     */
    public static void sunken(GuiGraphics graphics, float x, float y, float w, float h, int body) {
        pixelBorder(graphics, x, y, w, h, BORDER);
        fill(graphics, x + 1, y + 1, w - 2, h - 2, body);
        bevel(graphics, x + 1, y + 1, w - 2, h - 2, BEVEL_DARK, 0xFF3F3F3F);
    }

    /**
     * The dark-wood header bar: a darker border of its own, a raised
     * wood bevel and two subtle plank separation lines, all flat colors.
     */
    public static void woodBar(GuiGraphics graphics, float x, float y, float w, float h) {
        pixelBorder(graphics, x, y, w, h, WOOD_DARK);
        fill(graphics, x + 1, y + 1, w - 2, h - 2, WOOD);
        bevel(graphics, x + 1, y + 1, w - 2, h - 2, WOOD_LIGHT, WOOD_DARK);
        if (h >= 16.0F) {
            float line1 = y + h * 0.42F;
            float line2 = y + h * 0.74F;
            fill(graphics, x + 2, line1, w - 4, 1.0F, WOOD_PLANK);
            fill(graphics, x + 2, line2, w - 4, 1.0F, WOOD_PLANK);
        }
    }

    /**
     * The chunky square scrollbar of a scrolling list: a sunken dark
     * groove and a raised stone thumb with its own bevel.
     */
    public static void scrollbar(GuiGraphics graphics, float trackX, float trackY, float trackH,
                                 float thumbY, float thumbH) {
        fill(graphics, trackX, trackY, 5.0F, trackH, 0xFF141414);
        bevel(graphics, trackX, trackY, 5.0F, trackH, BEVEL_DARK, 0xFF3F3F3F);
        if (thumbH > 0.0F) {
            fill(graphics, trackX, thumbY, 5.0F, thumbH, BEVEL_LIGHT);
            bevel(graphics, trackX, thumbY, 5.0F, thumbH, 0xFF7A7A7A, BEVEL_DARK);
        }
    }

    // ------------------------------------------------------------------
    // Pixel-rounded corners (the message plates)
    // ------------------------------------------------------------------

    /**
     * A flat rectangle whose corners are cut as a two-step pixel
     * staircase (two pixels, then one): the way classic pixel
     * interfaces read as gently rounded while staying pure hard
     * squares - no smooth arcs, no anti-aliasing. Rows and columns snap
     * to integers so the staircase is always crisp.
     */
    public static void pixelRoundFill(GuiGraphics graphics, float x, float y, float w, float h,
                                      int color) {
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        int x1 = Math.round(x + w);
        int y1 = Math.round(y + h);
        if (x1 - x0 < 6 || y1 - y0 < 6) {
            graphics.fill(x0, y0, x1, y1, color);
            return;
        }
        graphics.fill(x0 + 2, y0, x1 - 2, y0 + 1, color);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, color);
        graphics.fill(x0, y0 + 2, x1, y1 - 2, color);
        graphics.fill(x0 + 1, y1 - 2, x1 - 1, y1 - 1, color);
        graphics.fill(x0 + 2, y1 - 1, x1 - 2, y1, color);
    }

    /**
     * The one-pixel hard frame of the pixel-round silhouette: a straight
     * top and bottom edge, straight one-pixel sides and the two-step
     * corner staircase connecting them (the border pixelRoundPlate
     * wraps around its body).
     */
    public static void pixelRoundRing(GuiGraphics graphics, float x, float y, float w, float h,
                                      int color) {
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        int x1 = Math.round(x + w);
        int y1 = Math.round(y + h);
        if (x1 - x0 < 7 || y1 - y0 < 7) {
            pixelBorder(graphics, x, y, w, h, color);
            return;
        }
        // Top edge and both of its staircase corners
        graphics.fill(x0 + 2, y0, x1 - 2, y0 + 1, color);
        graphics.fill(x0 + 1, y0 + 1, x0 + 3, y0 + 2, color);
        graphics.fill(x1 - 3, y0 + 1, x1 - 1, y0 + 2, color);
        graphics.fill(x0, y0 + 2, x0 + 2, y0 + 3, color);
        graphics.fill(x1 - 2, y0 + 2, x1, y0 + 3, color);
        // The straight side edges
        graphics.fill(x0, y0 + 3, x0 + 1, y1 - 3, color);
        graphics.fill(x1 - 1, y0 + 3, x1, y1 - 3, color);
        // Bottom edge and both of its staircase corners
        graphics.fill(x0, y1 - 3, x0 + 2, y1 - 2, color);
        graphics.fill(x1 - 2, y1 - 3, x1, y1 - 2, color);
        graphics.fill(x0 + 1, y1 - 2, x0 + 3, y1 - 1, color);
        graphics.fill(x1 - 3, y1 - 2, x1 - 1, y1 - 1, color);
        graphics.fill(x0 + 2, y1 - 1, x1 - 2, y1, color);
    }

    /**
     * A pixel-round plate: the staircase-corners fill wrapped in the
     * matching one-pixel hard frame - the message background of the
     * conversation, simple and tidy.
     */
    public static void pixelRoundPlate(GuiGraphics graphics, float x, float y, float w, float h,
                                       int body, int border) {
        pixelRoundRing(graphics, x, y, w, h, border);
        pixelRoundFill(graphics, x + 1.0F, y + 1.0F, w - 2.0F, h - 2.0F, body);
    }

    // ------------------------------------------------------------------
    // Faces and presence
    // ------------------------------------------------------------------

    /**
     * A square pixel skin face (the classic tab-list look): the face
     * region and the hat overlay of the 64x64 skin blitted edge to edge
     * with the skin's own crisp nearest filtering, framed by a hard
     * one-pixel border. The blit, the fallback square and the frame all
     * snap to the SAME integer square, so the face is always a precise
     * square (rounding the position and the size independently used to
     * leave a one-pixel rectangle drift on fractional layouts). Without
     * a skin it falls back to a dark square carrying the player's
     * initial.
     */
    public static void drawPixelFace(GuiGraphics graphics, UUID playerId, String name,
                                     float x, float y, float size, int fallbackColor) {
        PlayerInfo info = Minecraft.getInstance().getConnection() != null
                ? Minecraft.getInstance().getConnection().getPlayerInfo(playerId) : null;
        int px = Math.round(x);
        int py = Math.round(y);
        int ps = Math.max(1, Math.round(size));
        if (info != null) {
            ResourceLocation skin = info.getSkin().texture();
            graphics.blit(skin, px, py, ps, ps, 8.0F, 8.0F, 8, 8, 64, 64);
            graphics.blit(skin, px, py, ps, ps, 40.0F, 8.0F, 8, 8, 64, 64);
        } else {
            graphics.fill(px, py, px + ps, py + ps,
                    (fallbackColor & 0x33FFFFFF) | (fallbackColor & 0xFF000000));
            ModernFont font = ModernFont.get();
            float fontSize = ps * 0.55F;
            String initial = name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            font.draw(graphics, initial, px + (ps - font.width(initial, fontSize)) * 0.5F,
                    py + ps * 0.5F + font.ascent(fontSize) * 0.5F, fontSize, 0xFFF2F3F5);
        }
        // The hard one-pixel frame drawn on that exact integer square
        graphics.fill(px, py, px + ps, py + 1, 0xFF141414);
        graphics.fill(px, py + ps - 1, px + ps, py + ps, 0xFF141414);
        graphics.fill(px, py + 1, px + 1, py + ps - 1, 0xFF141414);
        graphics.fill(px + ps - 1, py + 1, px + ps, py + ps - 1, 0xFF141414);
    }

    /**
     * The square presence marker at the bottom-right corner of a face:
     * a black pixel square carrying a green (online) or gray (offline)
     * inner pixel.
     */
    public static void drawPresenceSquare(GuiGraphics graphics, float faceRight, float faceBottom,
                                          boolean online) {
        int x = Math.round(faceRight) - 4;
        int y = Math.round(faceBottom) - 4;
        graphics.fill(x, y, x + 4, y + 4, 0xFF141414);
        graphics.fill(x + 1, y + 1, x + 3, y + 3, online ? GREEN : GRAY_DIM);
    }

    // ------------------------------------------------------------------
    // Pixel glyphs (small icons built from 1px squares)
    // ------------------------------------------------------------------

    /**
     * Draws a boolean pixel grid as hard squares and returns the width
     * actually covered (for hit rectangles).
     */
    private static void drawGrid(GuiGraphics graphics, boolean[][] grid, float x, float y,
                                 float size, int color) {
        int rows = grid.length;
        int cols = grid[0].length;
        float cell = size / Math.max(rows, cols);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c]) {
                    fill(graphics, x + c * cell, y + r * cell, cell, cell, color);
                }
            }
        }
    }

    /**
     * The golden team crown of the wood header: three spikes over a
     * band, drawn twice so it carries the classic one-pixel shadow too.
     */
    public static void drawCrown(GuiGraphics graphics, float x, float y, float size) {
        boolean[][] grid = {
                {true, false, false, false, true, false, false, true},
                {true, false, false, false, true, false, false, true},
                {true, true, true, true, true, true, true, true},
                {true, true, true, true, true, true, true, true},
                {false, true, true, true, true, true, true, false}
        };
        drawGrid(graphics, grid, x + 1.0F, y + 1.0F, size, ModernFont.shadowColor(GOLD));
        drawGrid(graphics, grid, x, y, size, GOLD);
    }

    /**
     * The right-pointing send arrow of the green send button.
     */
    public static void drawSendArrow(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = new boolean[7][7];
        for (int r = 0; r < 7; r++) {
            int width = 4 - Math.abs(r - 3);
            for (int c = 0; c <= width; c++) {
                grid[r][c] = true;
            }
        }
        drawGrid(graphics, grid, x, y, size, color);
    }

    /**
     * The small cross used by the cancel square of the reply bar.
     */
    public static void drawCross(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = {
                {true, false, false, false, false, false, true},
                {false, true, false, false, false, true, false},
                {false, false, true, false, true, false, false},
                {false, false, false, true, false, false, false},
                {false, false, true, false, true, false, false},
                {false, true, false, false, false, true, false},
                {true, false, false, false, false, false, true}
        };
        drawGrid(graphics, grid, x, y, size, color);
    }

    /**
     * The reply arrow of a received message plate: a precise single-
     * stroke left-pointing arrow whose tail hooks down at its right end
     * - the classic reply glyph. The grid covers six of its eight rows
     * of cells, so the ink is slightly wider than tall; the caller
     * positions it by that real ink height.
     */
    public static void drawReplyArrow(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = {
                {false, true, false, false, false, false, false, false},
                {true, true, true, true, true, true, true, false},
                {false, true, false, false, false, false, true, false},
                {false, false, false, false, false, false, true, false},
                {false, false, false, false, false, false, true, false},
                {false, false, false, false, false, false, true, false}
        };
        drawGrid(graphics, grid, x, y, size, color);
    }

    /**
     * The muted marker of a member card: a small red cross.
     */
    public static void drawMutedMark(GuiGraphics graphics, float x, float y, float size) {
        drawCross(graphics, x, y, size, RED);
    }

    /**
     * The solid pixel chevron pointing down (the dropdown marker of a
     * selectable row, like the rank row of the permissions panel).
     */
    public static void drawChevronDown(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = {
                {true, true, true, true, true, true, true},
                {false, true, true, true, true, true, false},
                {false, false, true, true, true, false, false},
                {false, false, false, true, false, false, false}
        };
        drawGrid(graphics, grid, x, y, size, color);
    }

    /**
     * The pixel check mark (the confirm glyph of the save button).
     */
    public static void drawCheck(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = {
                {true, false, false, false, false, false, false},
                {false, true, false, false, false, false, true},
                {false, false, true, false, false, true, false},
                {false, false, false, true, true, false, false}
        };
        drawGrid(graphics, grid, x, y, size, color);
    }

    /**
     * The little equalizer of a sound preview cell: three hard bars.
     * The caller passes the bar heights in cell units (0..1 each) and
     * the color - the idle cells draw a static trio, the playing one
     * animates them.
     */
    public static void drawEqualizer(GuiGraphics graphics, float x, float y, float w, float h,
                                      float a, float b, float c, int color) {
        float barW = w * 0.22F;
        float gap = w * 0.17F;
        float heights[] = {a, b, c};
        for (int i = 0; i < 3; i++) {
            float barH = Math.max(h * 0.18F, h * heights[i]);
            fill(graphics, x + i * (barW + gap), y + h - barH, barW, barH, color);
        }
    }

    /**
     * The solid pixel plus (the invitation affordance of the invite rows
     * and the "create one" empty state of the team browser).
     */
    public static void drawPlus(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = {
                {false, false, true, false, false},
                {false, false, true, false, false},
                {true, true, true, true, true},
                {false, false, true, false, false},
                {false, false, true, false, false}
        };
        drawGrid(graphics, grid, x, y, size, color);
    }

    /**
     * The pixel magnifier of the "nothing matches" empty state of the
     * team browser: a square lens ring with a diagonal handle.
     */
    public static void drawMagnifier(GuiGraphics graphics, float x, float y, float size, int color) {
        boolean[][] grid = {
                {true, true, true, false, false, false, false},
                {true, false, true, false, false, false, false},
                {true, true, true, false, false, false, false},
                {false, false, false, true, true, false, false},
                {false, false, false, false, true, true, true}
        };
        drawGrid(graphics, grid, x, y, size, color);
    }
}
