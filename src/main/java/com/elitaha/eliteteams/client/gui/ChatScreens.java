package com.elitaha.eliteteams.client.gui;

import java.util.UUID;

/**
 * The single place that decides which team chat screen the player
 * sees: the shared messenger layout, or the classic-Minecraft pixel
 * rebuild of the Vanilla design. Both are the same screen class
 * family, so every opener (the payload handler, the profile, the
 * requests, the settings and the invite screens) goes through here
 * and the player's local theme choice applies everywhere at once.
 *
 * The same gate routes the menus that follow the chat design: the
 * five menus of v1.7.0 (the personal profile, the team settings, the
 * leave-team warning, the member profile and the member permissions)
 * and the four menus of v1.7.1 (the invite picker, the join requests,
 * the team browser and the team creation form) each have a complete
 * Vanilla pixel rebuild, so picking the Vanilla design turns the
 * whole family classic while every other design keeps the modern
 * menus.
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

    /**
     * The personal profile matching the selected chat design.
     */
    public static ProfileScreen profile() {
        return ChatThemes.current().vanillaLayout
                ? new VanillaProfileScreen() : new ProfileScreen();
    }

    /**
     * The team settings matching the selected chat design.
     */
    public static TeamSettingsScreen settings() {
        return ChatThemes.current().vanillaLayout
                ? new VanillaTeamSettingsScreen() : new TeamSettingsScreen();
    }

    /**
     * The leave-team warning matching the selected chat design.
     */
    public static ConfirmLeaveScreen confirmLeave(TeamChatScreen parent) {
        return ChatThemes.current().vanillaLayout
                ? new VanillaConfirmLeaveScreen(parent) : new ConfirmLeaveScreen(parent);
    }

    /**
     * The member profile view matching the selected chat design.
     */
    public static MemberProfileScreen memberProfile(TeamChatScreen parent, UUID memberId) {
        return ChatThemes.current().vanillaLayout
                ? new VanillaMemberProfileScreen(parent, memberId)
                : new MemberProfileScreen(parent, memberId);
    }

    /**
     * The member permissions panel matching the selected chat design.
     */
    public static MemberPermissionsScreen memberPermissions(TeamChatScreen parent, UUID memberId) {
        return ChatThemes.current().vanillaLayout
                ? new VanillaMemberPermissionsScreen(parent, memberId)
                : new MemberPermissionsScreen(parent, memberId);
    }

    /**
     * The invite picker of the team owner matching the selected chat
     * design.
     */
    public static InviteScreen invite() {
        return ChatThemes.current().vanillaLayout
                ? new VanillaInviteScreen() : new InviteScreen();
    }

    /**
     * The join-requests list of the team owner matching the selected
     * chat design.
     */
    public static JoinRequestsScreen requests() {
        return ChatThemes.current().vanillaLayout
                ? new VanillaJoinRequestsScreen() : new JoinRequestsScreen();
    }

    /**
     * The team browser matching the selected chat design.
     */
    public static JoinTeamScreen joinTeam() {
        return ChatThemes.current().vanillaLayout
                ? new VanillaJoinTeamScreen() : new JoinTeamScreen();
    }

    /**
     * The team creation form matching the selected chat design.
     */
    public static CreateTeamScreen createTeam() {
        return ChatThemes.current().vanillaLayout
                ? new VanillaCreateTeamScreen() : new CreateTeamScreen();
    }
}
