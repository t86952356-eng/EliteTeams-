package com.elitaha.eliteteams.team;

/**
 * The 20 selectable team colors shared by the server (data storage) and
 * the client (color picking). Stored per team as a small index. NAMES
 * holds the display name of every color (used by the ColorName option).
 */
public final class TeamColors {
    private TeamColors() {
    }

    public static final int[] COLORS = {
            0xFFE53935, // Red
            0xFFC62828, // Crimson
            0xFFF57C00, // Orange
            0xFFFFB300, // Amber
            0xFFFDD835, // Yellow
            0xFF9E9D24, // Lime
            0xFF43A047, // Green
            0xFF2E7D32, // Emerald
            0xFF00897B, // Teal
            0xFF00ACC1, // Cyan
            0xFF29B6F6, // Sky
            0xFF1E88E5, // Blue
            0xFF3949AB, // Indigo
            0xFF5E35B1, // Deep Purple
            0xFF8E24AA, // Purple
            0xFFC2185B, // Magenta
            0xFFEC407A, // Pink
            0xFF6D4C41, // Brown
            0xFF546E7A, // Blue Gray
            0xFFB0BEC5  // Light Gray
    };

    public static final String[] NAMES = {
            "Red", "Crimson", "Orange", "Amber", "Yellow",
            "Lime", "Green", "Emerald", "Teal", "Cyan",
            "Sky", "Blue", "Indigo", "Deep Purple", "Purple",
            "Magenta", "Pink", "Brown", "Blue Gray", "Light Gray"
    };

    public static int color(int colorIndex) {
        if (colorIndex < 0 || colorIndex >= COLORS.length) {
            return COLORS[3];
        }
        return COLORS[colorIndex];
    }

    public static String name(int colorIndex) {
        if (colorIndex < 0 || colorIndex >= NAMES.length) {
            return NAMES[3];
        }
        return NAMES[colorIndex];
    }
}
