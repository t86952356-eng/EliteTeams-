package com.elitaha.eliteteams.client.gui;

/**
 * The five complete designs of the team chat screen. The active design
 * is a local preference of the player picked in the personal profile
 * (ChatThemes.current()); the definitions themselves are immutable.
 *
 * - Modern: the classic EliteTeams dark glass the mod shipped so far.
 * - Aurora: a deep indigo glass with soft blue-violet accents, wide
 *   rounded shapes, a glowing stroke around the own bubbles and an
 *   accent underline under the team name.
 * - Carbon: a sharp near-black terminal look with neon green accents,
 *   hairline strokes and a full-width accent line under the header.
 * - Royal: a warm espresso-and-gold design with cream text tones,
 *   medium rounded shapes and a golden glow around the own bubbles.
 * - Vanilla: the complete classic-Minecraft rebuild of the screen (see
 *   VanillaChatScreen): stone and dark-wood pixel panels, hard 1-2px
 *   borders, 3D bevels, square message plates, pixel faces and the
 *   classic one-pixel text shadow - no rounded corners, no gradients
 *   and no glow. Picking any other design switches the screen back to
 *   the familiar messenger layout.
 */
public final class ChatThemes {
    private ChatThemes() {
    }

    public static final ChatTheme MODERN = new ChatTheme(
            "Modern",
            0xF214161B, 0x38FFFFFF, 14.0F,
            0xCC333B49, 0x33101319, 0xCC2A3140,
            0x6622262E, 0x992A2F38, 10.0F,
            0x6622262E, 10.0F, 0,
            0xE62A2D35, 0xFF6E7480, 0xFFF5A623, 0.0F,
            0xCC1A1D24, 8.0F,
            0xFF2A2D35, 0xFF3A3E4A, 0xFF22252D, 9.0F, 0xFF20232B,
            0xFFF5A623, 0xFFFFBB42, 0xFFD18E10, 0xFF17130A,
            0xFFF2F3F5, 0xFF9BA1AB, 0xFF6E7480, 0xFFA872FF,
            0x38FFFFFF, 0x2EFFFFFF, 0x66FFFFFF, 0xE61A1D24,
            0, 0.0F, false);

    public static final ChatTheme AURORA = new ChatTheme(
            "Aurora",
            0xF215182E, 0x40A9B6FF, 20.0F,
            0xCC2B3352, 0x33141B32, 0xCC2A2E50,
            0x66323B5C, 0x993E4870, 14.0F,
            0x66374066, 14.0F, 0x50A9B6FF,
            0xE6293150, 0xFF7A86A8, 0xFF8FA3FF, 12.0F,
            0xCC1E2338, 12.0F,
            0xFF333A5C, 0xFF45507E, 0xFF2B3150, 12.0F, 0xFF232741,
            0xFF8FA3FF, 0xFFA9BAFF, 0xFF7183E8, 0xFF10132A,
            0xFFF1F3FA, 0xFF9BA5C4, 0xFF6E7898, 0xFFB48CFF,
            0x38A9B6FF, 0x2EA9B6FF, 0x66A9B6FF, 0xE61D2338,
            0xFF8FA3FF, 46.0F, false);

    public static final ChatTheme CARBON = new ChatTheme(
            "Carbon",
            0xF20D0E10, 0x354ADE80, 3.0F,
            0xCC17191C, 0x33090A0B, 0xCC14161A,
            0x661C1F23, 0x99242830, 3.0F,
            0x661E2226, 3.0F, 0,
            0xE61A1D21, 0xFF5B6660, 0xFF4ADE80, 2.0F,
            0xCC121417, 2.0F,
            0xFF20242A, 0xFF2B3138, 0xFF1A1E23, 3.0F, 0xFF1A1C20,
            0xFF4ADE80, 0xFF6BEB9C, 0xFF3BB567, 0xFF08120A,
            0xFFE8EDE6, 0xFF8B948C, 0xFF5F6962, 0xFF9D8CFF,
            0x30FFFFFF, 0x2E4ADE80, 0x594ADE80, 0xE6121417,
            0xFF4ADE80, -1.0F, false);

    public static final ChatTheme ROYAL = new ChatTheme(
            "Royal",
            0xF2241E16, 0x40E2C078, 12.0F,
            0xCC352C1E, 0x331C170F, 0xCC302919,
            0x66403726, 0x994C4029, 9.0F,
            0x66463A25, 9.0F, 0x48E9C46A,
            0xE63A3122, 0xFF9C8B6E, 0xFFE3B34E, 7.0F,
            0xCC2A2416, 7.0F,
            0xFF3E3524, 0xFF514431, 0xFF362E1F, 7.0F, 0xFF292318,
            0xFFE9C46A, 0xFFF4D68C, 0xFFC9A24B, 0xFF231905,
            0xFFF5F1E6, 0xFFB3A58C, 0xFF847659, 0xFFC9A0FF,
            0x38E2C078, 0x2EE2C078, 0x66E2C078, 0xE62A2416,
            0xFFE9C46A, 34.0F, false);

    // The classic-Minecraft rebuild: these values mirror the VanillaStyle
    // palette for every shared surface (the profile miniature and any
    // widget that still reads the theme); the screen itself draws through
    // VanillaStyle and its own layout
    public static final ChatTheme VANILLA = new ChatTheme(
            "Vanilla",
            0xFF2E2E2E, 0xFF1A1A1A, 0.0F,
            0xFF1E1E1E, 0xFF1E1E1E, 0xFF323232,
            0xFF262626, 0xFF333333, 0.0F,
            0xFF303030, 0.0F, 0,
            0xFF1E1E1E, 0xFF474747, 0xFFF5B800, 0.0F,
            0xFF262626, 0.0F,
            0xFF3A3A3A, 0xFF4A4A4A, 0xFF2B2B2B, 0.0F, 0xFF232323,
            0xFF55FF55, 0xFF6BFF6B, 0xFF3FD93F, 0xFF143A14,
            0xFFFFFFFF, 0xFFAAAAAA, 0xFF8A8A8A, 0xFFAA55FF,
            0xFF101010, 0xFF141414, 0xFF5A5A5A, 0xFF202020,
            0, 0.0F, true);

    public static final ChatTheme[] THEMES = {MODERN, AURORA, CARBON, ROYAL, VANILLA};

    /**
     * The order the picker of the personal profile shows the designs in:
     * the two newest rebuilds first, the recolor designs after them, and
     * the current classic design last.
     */
    public static final int[] PICKER_ORDER = {4, 1, 2, 3, 0};

    /**
     * The theme the local player selected (the classic Modern design
     * until they pick another one).
     */
    public static ChatTheme current() {
        int index = ClientThemeStore.theme();
        if (index < 0 || index >= THEMES.length) {
            return MODERN;
        }
        return THEMES[index];
    }
}
