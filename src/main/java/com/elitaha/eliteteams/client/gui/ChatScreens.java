package com.elitaha.eliteteams.client.gui;

/**
 * The single place that decides which team chat screen the player
 * sees: the shared messenger layout, or the classic-Minecraft pixel
 * rebuild of the Vanilla design. Both are the same screen class
 * family, so every opener (the payload handler, the profile, the
 * requests, the settings and the invite screens) goes through here
 * and the player's local theme choice applies everywhere at once.
 */
public final class ChatScreens {
    private ChatScreens() {
    }

    /**
     * The team chat screen matching the player's selected chat design.
     */
    public static TeamChatScreen chat() {
        return ChatThemes.current().vanillaLayout ? new VanillaChatScreen() : new TeamChatScreen();
    }
}
