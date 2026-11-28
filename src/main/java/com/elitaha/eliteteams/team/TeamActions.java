package com.elitaha.eliteteams.team;

import com.elitaha.eliteteams.EliteTeams;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.network.TeamChatPayload;
import com.elitaha.eliteteams.network.TeamDataPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * All team logic executed on the server: GUI actions, snapshot building
 * and broadcasting, chat distribution and the classic chat commands.
 */
public class TeamActions {
    public static final int MAX_MESSAGE_LENGTH = 256;

    private TeamActions() {
    }

    private static Component prefix(String text) {
        return Component.literal("[EliteTeams] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    // ------------------------------------------------------------------
    // GUI action routing
    // ------------------------------------------------------------------

    public static void handleAction(ServerPlayer player, TeamActionPayload payload) {
        if (player == null) {
            return;
        }
        switch (payload.action()) {
            case TeamActionPayload.ACTION_MENU -> openMenu(player);
            case TeamActionPayload.ACTION_JOIN_LIST -> openJoinList(player);
            case TeamActionPayload.ACTION_CREATE -> createTeam(player, payload.s1(), payload.i1(), payload.b1());
            case TeamActionPayload.ACTION_JOIN_PUBLIC -> joinPublicTeam(player, payload.s1());
            case TeamActionPayload.ACTION_REQUEST -> requestJoin(player, payload.s1());
            case TeamActionPayload.ACTION_CHAT -> chat(player, payload.s1());
            case TeamActionPayload.ACTION_ACCEPT -> acceptRequest(player, payload.s1());
            case TeamActionPayload.ACTION_REJECT -> rejectRequest(player, payload.s1());
            case TeamActionPayload.ACTION_LEAVE -> leave(player);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------
    // Snapshots
    // ------------------------------------------------------------------

    public static TeamDataPayload buildSnapshot(ServerPlayer player, String status, int openScreen) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            List<TeamDataPayload.TeamEntry> entries = new ArrayList<>();
            if (manager != null) {
                for (Team candidate : manager.getTeams()) {
                    entries.add(new TeamDataPayload.TeamEntry(
                            candidate.getId(),
                            candidate.getName(),
                            TeamColors.color(candidate.getColorIndex()),
                            candidate.isOpen(),
                            candidate.getMembers().size()));
                }
            }
            return new TeamDataPayload(openScreen, status == null ? "" : status, false,
                    "", 0, false, false, List.of(), List.of(), List.of(), entries);
        }
        boolean isOwner = team.isOwner(player.getUUID());
        List<TeamDataPayload.MemberEntry> members = new ArrayList<>();
        for (UUID memberId : team.getMembers()) {
            members.add(new TeamDataPayload.MemberEntry(
                    team.getMemberName(memberId),
                    memberId,
                    team.isOwner(memberId),
                    player.getServer().getPlayerList().getPlayer(memberId) != null));
        }
        List<TeamDataPayload.ChatEntry> messages = new ArrayList<>();
        for (Team.ChatMessage message : team.getMessages()) {
            messages.add(new TeamDataPayload.ChatEntry(
                    message.senderName(),
                    message.senderId(),
                    team.isOwner(message.senderId()),
                    message.text()));
        }
        List<TeamDataPayload.RequestEntry> requests = new ArrayList<>();
        if (isOwner) {
            for (Team.JoinRequest request : team.getRequests()) {
                requests.add(new TeamDataPayload.RequestEntry(request.name(), request.id()));
            }
        }
        return new TeamDataPayload(openScreen, status == null ? "" : status, true,
                team.getName(),
                TeamColors.color(team.getColorIndex()),
                team.isOpen(),
                isOwner,
                members, messages, requests, List.of());
    }

    public static void sendSnapshot(ServerPlayer player, String status, int openScreen) {
        PacketDistributor.sendToPlayer(player, buildSnapshot(player, status, openScreen));
    }

    /**
     * Refreshes the team data of every online member of the team.
     * Optional individual fields (status/open screen) apply to one member only.
     */
    public static void broadcastTeamSnapshot(Team team, UUID focusId, String focusStatus, int focusOpenScreen) {
        for (UUID memberId : team.getMembers()) {
            ServerPlayer member = findPlayer(memberId);
            if (member == null) {
                continue;
            }
            if (memberId.equals(focusId)) {
                sendSnapshot(member, focusStatus, focusOpenScreen);
            } else {
                sendSnapshot(member, "", TeamDataPayload.OPEN_NONE);
            }
        }
    }

    private static ServerPlayer findPlayer(UUID playerId) {
        var server = EliteTeams.getServer();
        if (server == null) {
            return null;
        }
        return server.getPlayerList().getPlayer(playerId);
    }

    // ------------------------------------------------------------------
    // GUI actions
    // ------------------------------------------------------------------

    public static void openMenu(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            sendSnapshot(player, "", TeamDataPayload.OPEN_MAIN);
        } else {
            sendSnapshot(player, "", TeamDataPayload.OPEN_CHAT);
        }
    }

    public static void openJoinList(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            sendSnapshot(player, "", TeamDataPayload.OPEN_JOIN);
        } else {
            sendSnapshot(player, "", TeamDataPayload.OPEN_CHAT);
        }
    }

    public static void createTeam(ServerPlayer player, String rawName, int colorIndex, boolean open) {
        createTeam(player, rawName, colorIndex, open, true);
    }

    private static void createTeam(ServerPlayer player, String rawName, int colorIndex, boolean open,
                                    boolean fromGui) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        String name = rawName == null ? "" : rawName.trim();
        if (!TeamManager.isValidName(name)) {
            if (fromGui) {
                sendSnapshot(player, "Invalid name. Use 3-24 letters, numbers, spaces, - or _.",
                        TeamDataPayload.OPEN_CREATE);
            } else {
                player.sendSystemMessage(prefix("Invalid team name. Use 3-24 letters, numbers, spaces, hyphens or underscores."));
            }
            return;
        }
        if (manager.getTeamOf(player.getUUID()) != null) {
            if (fromGui) {
                sendSnapshot(player, "You are already in a team.", TeamDataPayload.OPEN_CHAT);
            } else {
                player.sendSystemMessage(prefix("You are already in a team. Use /EliteTeams leave first."));
            }
            return;
        }
        if (manager.isNameTaken(name)) {
            if (fromGui) {
                sendSnapshot(player, "That team name already exists.", TeamDataPayload.OPEN_CREATE);
            } else {
                player.sendSystemMessage(prefix("A team with the name \"" + name + "\" already exists."));
            }
            return;
        }
        manager.createTeam(player.getUUID(), player.getGameProfile().getName(), name, colorIndex, open);
        if (fromGui) {
            sendSnapshot(player, "Team \"" + name + "\" created!", TeamDataPayload.OPEN_CHAT);
        } else {
            player.sendSystemMessage(prefix("Team \"" + name + "\" created successfully!"));
        }
    }

    public static void joinPublicTeam(ServerPlayer player, String teamIdText) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = parseTeam(manager, teamIdText);
        if (team == null) {
            sendSnapshot(player, "This team no longer exists.", TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (manager.getTeamOf(player.getUUID()) != null) {
            sendSnapshot(player, "You are already in a team.", TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (!team.isOpen()) {
            sendSnapshot(player, "This team is private. Send a join request instead.",
                    TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (team.getMembers().size() >= TeamManager.MAX_MEMBERS) {
            sendSnapshot(player, "This team is full.", TeamDataPayload.OPEN_JOIN);
            return;
        }
        manager.addMember(team, player.getUUID(), player.getGameProfile().getName());
        broadcastTeamSnapshot(team, player.getUUID(),
                "You joined \"" + team.getName() + "\"!", TeamDataPayload.OPEN_CHAT);
    }

    public static void requestJoin(ServerPlayer player, String teamIdText) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = parseTeam(manager, teamIdText);
        if (team == null) {
            sendSnapshot(player, "This team no longer exists.", TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (manager.getTeamOf(player.getUUID()) != null) {
            sendSnapshot(player, "You are already in a team.", TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (team.isOpen()) {
            manager.addMember(team, player.getUUID(), player.getGameProfile().getName());
            broadcastTeamSnapshot(team, player.getUUID(),
                    "You joined \"" + team.getName() + "\"!", TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (team.hasRequest(player.getUUID())) {
            sendSnapshot(player, "You already sent a join request to this team.",
                    TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (team.getMembers().size() >= TeamManager.MAX_MEMBERS) {
            sendSnapshot(player, "This team is full.", TeamDataPayload.OPEN_JOIN);
            return;
        }
        team.addJoinRequest(player.getUUID(), player.getGameProfile().getName());
        manager.save();
        sendSnapshot(player, "Join request sent. Waiting for the owner's approval.",
                TeamDataPayload.OPEN_JOIN);
        ServerPlayer owner = findPlayer(team.getOwnerId());
        if (owner != null) {
            sendSnapshot(owner, player.getGameProfile().getName() + " requested to join your team.",
                    TeamDataPayload.OPEN_NONE);
        }
    }

    public static void acceptRequest(ServerPlayer player, String playerUuidText) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !team.isOwner(player.getUUID())) {
            return;
        }
        UUID requesterId = parseUuid(playerUuidText);
        if (requesterId == null || !team.hasRequest(requesterId)) {
            broadcastTeamSnapshot(team, player.getUUID(), "This request is no longer valid.",
                    TeamDataPayload.OPEN_NONE);
            return;
        }
        ServerPlayer requester = findPlayer(requesterId);
        if (requester == null) {
            team.removeJoinRequest(requesterId);
            manager.save();
            broadcastTeamSnapshot(team, player.getUUID(), "That player is offline now.",
                    TeamDataPayload.OPEN_NONE);
            return;
        }
        if (manager.getTeamOf(requesterId) != null) {
            team.removeJoinRequest(requesterId);
            manager.save();
            broadcastTeamSnapshot(team, player.getUUID(),
                    requester.getGameProfile().getName() + " joined another team.",
                    TeamDataPayload.OPEN_NONE);
            return;
        }
        team.removeJoinRequest(requesterId);
        manager.addMember(team, requesterId, requester.getGameProfile().getName());
        broadcastTeamSnapshot(team, player.getUUID(),
                requester.getGameProfile().getName() + " joined the team!",
                TeamDataPayload.OPEN_NONE);
    }

    public static void rejectRequest(ServerPlayer player, String playerUuidText) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !team.isOwner(player.getUUID())) {
            return;
        }
        UUID requesterId = parseUuid(playerUuidText);
        if (requesterId == null) {
            return;
        }
        team.removeJoinRequest(requesterId);
        manager.save();
        broadcastTeamSnapshot(team, player.getUUID(), "Request rejected.", TeamDataPayload.OPEN_NONE);
    }

    public static void chat(ServerPlayer player, String rawMessage) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            return;
        }
        String message = rawMessage == null ? "" : rawMessage.trim();
        if (message.isEmpty()) {
            return;
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            message = message.substring(0, MAX_MESSAGE_LENGTH);
        }
        team.addChatMessage(new Team.ChatMessage(
                player.getUUID(),
                player.getGameProfile().getName(),
                message,
                System.currentTimeMillis()));
        manager.save();
        TeamChatPayload broadcast = new TeamChatPayload(
                player.getGameProfile().getName(),
                player.getUUID(),
                team.isOwner(player.getUUID()),
                message);
        for (UUID memberId : team.getMembers()) {
            ServerPlayer member = findPlayer(memberId);
            if (member != null) {
                PacketDistributor.sendToPlayer(member, broadcast);
            }
        }
    }

    public static void leave(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(player.getUUID());
        if (team == null) {
            sendSnapshot(player, "You are not in a team.", TeamDataPayload.OPEN_MAIN);
            return;
        }
        if (team.isOwner(player.getUUID())) {
            String teamName = team.getName();
            manager.disbandTeam(team);
            for (UUID memberId : team.getMembers()) {
                if (memberId.equals(player.getUUID())) {
                    continue;
                }
                ServerPlayer member = findPlayer(memberId);
                if (member != null) {
                    sendSnapshot(member, "Team \"" + teamName + "\" was disbanded by its owner.",
                            TeamDataPayload.OPEN_MAIN);
                    member.sendSystemMessage(prefix("Team \"" + teamName + "\" was disbanded by its owner."));
                }
            }
            sendSnapshot(player, "You left your team. As the owner, team \"" + teamName + "\" was disbanded.",
                    TeamDataPayload.OPEN_MAIN);
        } else {
            String teamName = team.getName();
            manager.removeMember(team, player.getUUID());
            sendSnapshot(player, "You left team \"" + teamName + "\".", TeamDataPayload.OPEN_MAIN);
            for (UUID memberId : team.getMembers()) {
                ServerPlayer member = findPlayer(memberId);
                if (member != null) {
                    sendSnapshot(member, "", TeamDataPayload.OPEN_NONE);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Classic chat commands (invite flow)
    // ------------------------------------------------------------------

    public static void inviteByName(ServerPlayer sender, String targetName) {
        ServerPlayer target = sender.getServer().getPlayerList().getPlayerByName(targetName);
        if (target == null) {
            sender.sendSystemMessage(prefix("Player \"" + targetName + "\" is not online."));
            return;
        }
        invite(sender, target);
    }

    public static void invite(ServerPlayer sender, ServerPlayer target) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(sender.getUUID());
        if (team == null) {
            sender.sendSystemMessage(prefix("You must create a team before inviting players."));
            return;
        }
        if (!team.isOwner(sender.getUUID())) {
            sender.sendSystemMessage(prefix("Only the team owner can invite players."));
            return;
        }
        if (target.getUUID().equals(sender.getUUID())) {
            sender.sendSystemMessage(prefix("You cannot invite yourself."));
            return;
        }
        if (manager.getTeamOf(target.getUUID()) != null) {
            sender.sendSystemMessage(prefix(target.getGameProfile().getName() + " is already in a team."));
            return;
        }
        manager.setInvite(target.getUUID(), new TeamInvite(
                team.getId(),
                sender.getUUID(),
                sender.getGameProfile().getName(),
                team.getName(),
                System.currentTimeMillis()
        ));
        sender.sendSystemMessage(prefix("Join invitation sent to " + target.getGameProfile().getName() + "."));

        Component message = Component.literal("[EliteTeams] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(sender.getGameProfile().getName()).withStyle(ChatFormatting.AQUA))
                .append(Component.literal(" sent you a request to join team ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("\"" + team.getName() + "\"").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(" ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("(Click to join)").withStyle(Style.EMPTY
                        .withColor(ChatFormatting.GOLD)
                        .withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/EliteTeams join"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Join team " + team.getName())))));
        target.sendSystemMessage(message);
    }

    public static void join(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        TeamInvite invite = manager.getInvite(player.getUUID());
        if (invite == null) {
            player.sendSystemMessage(prefix("You have no pending invitation."));
            return;
        }
        manager.clearInvite(player.getUUID());
        if (manager.getTeamOf(player.getUUID()) != null) {
            player.sendSystemMessage(prefix("You are already in a team."));
            return;
        }
        Team team = manager.getTeamById(invite.teamId());
        if (team == null) {
            player.sendSystemMessage(prefix("This invitation is no longer valid."));
            return;
        }
        if (team.getMembers().size() >= TeamManager.MAX_MEMBERS) {
            player.sendSystemMessage(prefix("This team is full."));
            return;
        }
        String playerName = player.getGameProfile().getName();
        manager.addMember(team, player.getUUID(), playerName);
        player.sendSystemMessage(prefix("You joined team \"" + team.getName() + "\"!"));
        ServerPlayer inviter = player.getServer().getPlayerList().getPlayer(invite.inviterId());
        if (inviter != null) {
            inviter.sendSystemMessage(prefix(playerName + " joined your team."));
        }
        broadcastTeamSnapshot(team, player.getUUID(), "You joined \"" + team.getName() + "\"!",
                TeamDataPayload.OPEN_CHAT);
    }

    public static void showTeamInfo(ServerPlayer player) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(player.getUUID());
        if (team == null) {
            player.sendSystemMessage(prefix("You are not in a team yet. Create one first!"));
            return;
        }
        player.sendSystemMessage(prefix("=== Your Team ==="));
        player.sendSystemMessage(prefix("Name: " + team.getName()));
        player.sendSystemMessage(prefix("Type: " + (team.isOpen() ? "Public" : "Private")));
        player.sendSystemMessage(prefix("Owner: " + team.getMemberName(team.getOwnerId())));
        player.sendSystemMessage(prefix("Members (" + team.getMembers().size() + "): "
                + String.join(", ", team.getMemberNames())));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static Team parseTeam(TeamManager manager, String teamIdText) {
        UUID teamId = parseUuid(teamIdText);
        return teamId == null ? null : manager.getTeamById(teamId);
    }

    private static UUID parseUuid(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
