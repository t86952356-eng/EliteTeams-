package com.elitaha.eliteteams.team;

/**
 * The team member ranks. Every member carries exactly one rank; the rank
 * paints the member's name tag and their avatar frame in its own color
 * and defines the default set of moderation permissions granted on top
 * of the standard Member rights.
 *
 * The hierarchy (power) decides who may act on whom: a member can only
 * be kicked, muted or edited by someone whose rank sits strictly above
 * their own. The Owner rank is bound to the team owner and can never be
 * granted to anyone. A Co-Owner shares every owner permission except
 * deleting the team and handing out the Co-Owner rank or higher.
 *
 * The cosmetic ranks (Mekanism, Energy Expert, Engineering Expert,
 * Master Builder, The Explorer, Combat Master) carry exactly the Member
 * permissions and exist purely for style. Master Builder is painted
 * with two alternating colors (blue and green).
 */
public enum TeamRank {
    MEMBER("Member", 1, 0xFF9AA0A6, 0xFF9AA0A6, false,
            false, false, false, false, false, false),
    ELITE("Elite", 2, 0xFFFDD835, 0xFFFDD835, false,
            false, true, false, false, false, false),
    ADMIN("Admin", 3, 0xFFFF6A3C, 0xFFFF6A3C, false,
            true, true, false, true, false, false),
    CO_OWNER("Co-Owner", 4, 0xFF38BDF8, 0xFF38BDF8, false,
            true, true, true, true, true, true),
    MEKANISM("Mekanism", 1, 0xFF38BDF8, 0xFF38BDF8, true,
            false, false, false, false, false, false),
    ENERGY_EXPERT("Energy Expert", 1, 0xFFF97316, 0xFFF97316, true,
            false, false, false, false, false, false),
    ENGINEERING_EXPERT("Engineering Expert", 1, 0xFFA872FF, 0xFFA872FF, true,
            false, false, false, false, false, false),
    MASTER_BUILDER("Master Builder", 1, 0xFF1E88E5, 0xFF43A047, true,
            false, false, false, false, false, false),
    EXPLORER("The Explorer", 1, 0xFFC62828, 0xFFC62828, true,
            false, false, false, false, false, false),
    COMBAT_MASTER("Combat Master", 1, 0xFFFF4141, 0xFFFF4141, true,
            false, false, false, false, false, false),
    OWNER("Owner", 5, 0xFFF0B429, 0xFFF0B429, false,
            true, true, true, true, true, true);

    private final String display;
    private final int power;
    private final int colorA;
    private final int colorB;
    private final boolean cosmetic;
    private final boolean defaultKick;
    private final boolean defaultMute;
    private final boolean defaultSettings;
    private final boolean defaultAccept;
    private final boolean defaultInvite;
    private final boolean defaultEditPerms;

    TeamRank(String display, int power, int colorA, int colorB, boolean cosmetic,
             boolean defaultKick, boolean defaultMute, boolean defaultSettings,
             boolean defaultAccept, boolean defaultInvite, boolean defaultEditPerms) {
        this.display = display;
        this.power = power;
        this.colorA = colorA;
        this.colorB = colorB;
        this.cosmetic = cosmetic;
        this.defaultKick = defaultKick;
        this.defaultMute = defaultMute;
        this.defaultSettings = defaultSettings;
        this.defaultAccept = defaultAccept;
        this.defaultInvite = defaultInvite;
        this.defaultEditPerms = defaultEditPerms;
    }

    public String display() {
        return display;
    }

    /**
     * The hierarchy level: members can only be moderated or edited by
     * strictly higher ranks.
     */
    public int power() {
        return power;
    }

    public int colorA() {
        return colorA;
    }

    public int colorB() {
        return colorB;
    }

    /**
     * Whether this rank uses two alternating colors (Master Builder).
     */
    public boolean dualColor() {
        return colorA != colorB;
    }

    /**
     * Cosmetic ranks carry exactly the Member permissions.
     */
    public boolean cosmetic() {
        return cosmetic;
    }

    public boolean defaultKick() {
        return defaultKick;
    }

    public boolean defaultMute() {
        return defaultMute;
    }

    public boolean defaultSettings() {
        return defaultSettings;
    }

    public boolean defaultAccept() {
        return defaultAccept;
    }

    public boolean defaultInvite() {
        return defaultInvite;
    }

    /**
     * Whether this rank may open the member permission editing menu of
     * members below it (the owner always can).
     */
    public boolean defaultEditPerms() {
        return defaultEditPerms;
    }

    /**
     * The rank with the given enum ordinal, or null when the id is out
     * of range (defensive parsing of network input).
     */
    public static TeamRank byId(int rankId) {
        TeamRank[] values = values();
        if (rankId >= 0 && rankId < values.length) {
            return values[rankId];
        }
        return null;
    }
}
