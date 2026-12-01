package com.elitaha.eliteteams.client.modern;

import com.elitaha.eliteteams.team.TeamColors;

/**
 * Central theme of the modern EliteTeams UI.
 *
 * The rendering system is derived from Modern UI (BloCamLimb, LGPL-3.0):
 * SDF rounded-rectangle shaders with analytic anti-aliasing, plus the Inter
 * TrueType font rasterized at device resolution. All values here define the
 * visual style of every EliteTeams screen.
 */
public final class ModernTheme {
    private ModernTheme() {
    }

    // Panel and card backgrounds
    public static final int PANEL_BG = 0xF214161B;
    public static final int CARD_BG = 0x6622262E;
    public static final int CARD_BG_HOVER = 0x992A2F38;
    public static final int INPUT_BG = 0xCC1A1D24;

    // Button surfaces
    public static final int BUTTON_BG = 0xFF2A2D35;
    public static final int BUTTON_BG_HOVER = 0xFF3A3E4A;
    public static final int BUTTON_BG_PRESSED = 0xFF22252D;

    // Brand accents
    public static final int ACCENT = 0xFFF5A623;
    public static final int ACCENT_HOVER = 0xFFFFBB42;
    public static final int ACCENT_PRESSED = 0xFFD18E10;
    public static final int ACCENT_BLUE = 0xFF4F8DF7;
    public static final int ACCENT_BLUE_HOVER = 0xFF6BA1FF;
    public static final int ACCENT_BLUE_PRESSED = 0xFF3D77DB;

    // Semantic colors
    public static final int GREEN = 0xFF46B450;
    public static final int GREEN_HOVER = 0xFF5ACB64;
    public static final int RED = 0xFFE5484D;
    public static final int RED_HOVER = 0xFFF06166;

    // Text colors
    public static final int TEXT = 0xFFF2F3F5;
    public static final int TEXT_DIM = 0xFF9BA1AB;
    public static final int TEXT_HINT = 0xFF6E7480;
    public static final int TEXT_ON_ACCENT = 0xFF17130A;

    // Team ranks
    public static final int RANK_OWNER = 0xFFF0B429;
    public static final int RANK_MEMBER = 0xFF9AA0A6;

    // The system speaker of team announcements (purple label)
    public static final int SYSTEM_LABEL = 0xFFA872FF;

    // Presence and faces
    public static final int ONLINE = 0xFF46B450;
    public static final int OFFLINE = 0xFF6E7480;
    public static final int FACE_FRAME = 0xFF3A3E4A;

    // The two main-menu card accents on hover (orange / sky blue)
    public static final int ACCENT_ORANGE = 0xFFF97316;
    public static final int ACCENT_SKY = 0xFF38BDF8;

    // Section surfaces (the members sidebar sits lighter than the chat area)
    public static final int SIDEBAR_BG = 0xCC333B49;
    public static final int CHAT_AREA_BG = 0x33101319;
    // The bottom navigation strip of the members section: a visible
    // blue-gray footer, clearly distinct from its outline
    public static final int NAVBAR_BG = 0xCC2A3140;

    // The team chat message box: a light black surface (with a hint of
    // white) carrying an orange frame while writing and a gray one at rest
    public static final int MESSAGE_INPUT_BG = 0xE62A2D35;

    // Colors of the system announcements inside the team conversation:
    // the keyword of each event keeps its own color (online green, kick
    // red, leave gray, join sky) and the Top leaderboard paints its title
    // and the first three ranked names
    public static final int TOP_RANK_1 = 0xFFFF4141;
    public static final int TOP_RANK_2 = 0xFFFF6A3C;
    public static final int TOP_RANK_3 = 0xFFA872FF;

    // Strokes and effects
    public static final int STROKE = 0x38FFFFFF;
    public static final int STROKE_FOCUS = 0x80F5A623;
    public static final int DIM_OVERLAY = 0x66000000;
    public static final int SCROLL_TRACK = 0x2EFFFFFF;
    public static final int SCROLL_THUMB = 0x66FFFFFF;

    // Corner radii
    public static final float RADIUS_PANEL = 14.0F;
    public static final float RADIUS_CARD = 10.0F;
    public static final float RADIUS_BUTTON = 9.0F;
    public static final float RADIUS_FIELD = 8.0F;
    public static final float RADIUS_SMALL = 6.0F;

    // Font sizes (design units, multiplied by the dynamic UI scale)
    public static final int FONT_SMALL = 9;
    public static final int FONT_TEXT = 10;
    public static final int FONT_SUB = 12;
    public static final int FONT_TITLE = 15;
    public static final int FONT_BIG = 18;

    // Dynamic UI scale: adapted to the actual window size by every screen
    // (bigger windows get slightly bigger UI, small windows shrink it so
    // panels never get cut off). Widgets ask for font sizes through fs().
    private static volatile float scale = 1.0F;

    public static void setScale(float value) {
        scale = value;
    }

    public static float scale() {
        return scale;
    }

    /**
     * Scales a design font size to the current dynamic UI scale.
     */
    public static float fs(int designSize) {
        return designSize * scale;
    }

    // The 20 selectable team colors (ARGB), shared with the server side
    public static final int[] TEAM_COLORS = TeamColors.COLORS;

    public static int teamColor(int colorIndex) {
        return TeamColors.color(colorIndex);
    }
}
