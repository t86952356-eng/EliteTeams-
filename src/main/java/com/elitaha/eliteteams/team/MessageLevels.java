package com.elitaha.eliteteams.team;

import net.minecraft.resources.ResourceLocation;

/**
 * The team-chat activity levels: when a member's total message count in
 * a team reaches one of these thresholds, the system announces the new
 * level in the team chat, and the level is shown on the member profile
 * with its color and item icon.
 *
 * Every level is paired with a classic vanilla item that matches its
 * tier, from a simple brick up to the nether star.
 */
public final class MessageLevels {
    private MessageLevels() {
    }

    /**
     * One activity level.
     */
    public record Level(int threshold, String name, int color, ResourceLocation icon) {
    }

    private static final ResourceLocation ICON_BRICK =
            ResourceLocation.withDefaultNamespace("textures/item/brick.png");
    private static final ResourceLocation ICON_IRON =
            ResourceLocation.withDefaultNamespace("textures/item/iron_ingot.png");
    private static final ResourceLocation ICON_GOLD =
            ResourceLocation.withDefaultNamespace("textures/item/gold_ingot.png");
    private static final ResourceLocation ICON_DIAMOND =
            ResourceLocation.withDefaultNamespace("textures/item/diamond.png");
    private static final ResourceLocation ICON_EMERALD =
            ResourceLocation.withDefaultNamespace("textures/item/emerald.png");
    private static final ResourceLocation ICON_NETHERITE =
            ResourceLocation.withDefaultNamespace("textures/item/netherite_ingot.png");
    private static final ResourceLocation ICON_STAR =
            ResourceLocation.withDefaultNamespace("textures/item/nether_star.png");

    public static final Level[] LEVELS = {
            new Level(10, "Beginner", 0xFFA6ADB5, ICON_BRICK),
            new Level(25, "Engaged", 0xFF4FD469, ICON_IRON),
            new Level(50, "Chat Master", 0xFFAC6BFF, ICON_GOLD),
            new Level(75, "Elite", 0xFF5BC8F5, ICON_DIAMOND),
            new Level(100, "Champion", 0xFFFFA23E, ICON_EMERALD),
            new Level(150, "Expert", 0xFFF2CE4E, ICON_NETHERITE),
            new Level(200, "King of Chat", 0xFFFF5252, ICON_STAR)
    };

    /**
     * The level whose threshold is exactly this count, or null: used to
     * detect a freshly reached milestone.
     */
    public static Level milestoneAt(int messageCount) {
        for (Level level : LEVELS) {
            if (level.threshold() == messageCount) {
                return level;
            }
        }
        return null;
    }

    /**
     * The member's current level: the highest level whose threshold they
     * have passed, or null when they have not reached any level yet.
     */
    public static Level levelFor(int messageCount) {
        Level current = null;
        for (Level level : LEVELS) {
            if (messageCount >= level.threshold()) {
                current = level;
            }
        }
        return current;
    }
}
