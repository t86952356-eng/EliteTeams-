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

    private static int maxMembers() {
        return EliteTeamsConfig.maxTeamMembers();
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
            case TeamActionPayload.ACTION_CREATE -> createTeam(player, payload.s1(), payload.i1(), payload.b1(),
                    payload.b2(), payload.b3(), true);
            case TeamActionPayload.ACTION_JOIN_PUBLIC -> joinPublicTeam(player, payload.s1());
            case TeamActionPayload.ACTION_REQUEST -> requestJoin(player, payload.s1());
            case TeamActionPayload.ACTION_CHAT -> chat(player, payload.s1(), payload.s2());
            case TeamActionPayload.ACTION_ACCEPT -> acceptRequest(player, payload.s1());
            case TeamActionPayload.ACTION_REJECT -> rejectRequest(player, payload.s1());
            case TeamActionPayload.ACTION_LEAVE -> leave(player);
            case TeamActionPayload.ACTION_UPDATE -> updateTeam(player, payload.s1(), payload.i1(), payload.b1(),
                    payload.b2(), payload.b3());
            case TeamActionPayload.ACTION_INVITE -> inviteByUuid(player, payload.s1());
            case TeamActionPayload.ACTION_KICK -> kickMember(player, payload.s1());
            case TeamActionPayload.ACTION_MUTE -> muteMember(player, payload.s1(), payload.b1());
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
        PlayerStatsManager stats = EliteTeams.getPlayerStats();
        long selfPlaytime = stats == null ? 0L : stats.getPlaytimeMillis(player.getUUID());
        long selfJumps = stats == null ? 0L : stats.getJumps(player.getUUID());
        if (team == null) {
            List<TeamDataPayload.TeamEntry> entries = new ArrayList<>();
            if (manager != null) {
                for (Team candidate : manager.getTeams()) {
                    entries.add(new TeamDataPayload.TeamEntry(
                            candidate.getId(),
                            candidate.getName(),
                            TeamColors.color(candidate.getColorIndex()),
                            candidate.isOpen(),
                            candidate.getMembers().size(),
                            candidate.isRequestsLocked()));
                }
            }
            return new TeamDataPayload(openScreen, status == null ? "" : status, maxMembers(),
                    EliteTeamsConfig.allowTeamCreation(), false,
                    selfPlaytime, selfJumps, "", 0, false, false, false, false,
                    List.of(), List.of(), List.of(), entries);
        }
        boolean isOwner = team.isOwner(player.getUUID());
        List<TeamDataPayload.MemberEntry> members = new ArrayList<>();
        // Owner first, then the other members in join order (rank-based
        // ordering will come with the future rank system).
        for (UUID memberId : team.getMembers()) {
            if (team.isOwner(memberId)) {
                members.add(toMemberEntry(team, memberId, stats));
            }
        }
        for (UUID memberId : team.getMembers()) {
            if (!team.isOwner(memberId)) {
                members.add(toMemberEntry(team, memberId, stats));
            }
        }
        List<TeamDataPayload.ChatEntry> messages = new ArrayList<>();
        TeamMessages messageStore = EliteTeams.getTeamMessages();
        if (messageStore != null) {
            for (TeamMessages.StoredMessage message : messageStore.getMessages(team.getId())) {
                messages.add(new TeamDataPayload.ChatEntry(
                        message.id(),
                        message.senderName(),
                        message.senderId(),
                        message.owner(),
                        message.text(),
                        message.system(),
                        message.levelIndex(),
                        message.replyToId(),
                        message.replyToName(),
                        message.replyPreview()));
            }
        }
        List<TeamDataPayload.RequestEntry> requests = new ArrayList<>();
        if (isOwner) {
            for (Team.JoinRequest request : team.getRequests()) {
                requests.add(new TeamDataPayload.RequestEntry(request.name(), request.id()));
            }
        }
        return new TeamDataPayload(openScreen, status == null ? "" : status, maxMembers(),
                EliteTeamsConfig.allowTeamCreation(), true,
                selfPlaytime, selfJumps,
                team.getName(),
                TeamColors.color(team.getColorIndex()),
                team.isOpen(),
                isOwner,
                team.isDisablePvp(),
                team.isRequestsLocked(),
                members, messages, requests, List.of());
    }

    private static TeamDataPayload.MemberEntry toMemberEntry(Team team, UUID memberId, PlayerStatsManager stats) {
        return new TeamDataPayload.MemberEntry(
                team.getMemberName(memberId),
                memberId,
                team.isOwner(memberId),
                findPlayer(memberId) != null,
                team.isMuted(memberId),
                stats == null ? 0L : stats.getPlaytimeMillis(memberId),
                stats == null ? 0L : stats.getJumps(memberId),
                team.getMessageCount(memberId));
    }

    public static void sendSnapshot(ServerPlayer player, String status, int openScreen) {
        PlayerStatsManager stats = EliteTeams.getPlayerStats();
        if (stats != null) {
            // Fold the live sessions into the stored totals and persist
            // them, so opening any menu always checkpoints everyone's
            // lifetime playtime and jumps to disk.
            stats.save();
        }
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
        createTeam(player, rawName, colorIndex, open, true, false, false);
    }

    public static void createTeam(ServerPlayer player, String rawName, int colorIndex, boolean open,
                                    boolean disablePvp, boolean lockRequests, boolean fromGui) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        if (!EliteTeamsConfig.allowTeamCreation()) {
            if (fromGui) {
                sendSnapshot(player, "Team creation is disabled on this server.",
                        TeamDataPayload.OPEN_MAIN);
            } else {
                player.sendSystemMessage(prefix("Team creation is disabled on this server."));
            }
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
        int safeColor = Math.max(0, Math.min(colorIndex, TeamColors.COLORS.length - 1));
        manager.createTeam(player.getUUID(), player.getGameProfile().getName(), name, safeColor,
                open, disablePvp, lockRequests);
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
        if (team.isRequestsLocked()) {
            sendSnapshot(player, "This team is not accepting join requests.",
                    TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (team.getMembers().size() >= maxMembers()) {
            sendSnapshot(player, "This team is full (" + team.getMembers().size() + "/"
                    + maxMembers() + ").", TeamDataPayload.OPEN_JOIN);
            return;
        }
        manager.addMember(team, player.getUUID(), player.getGameProfile().getName());
        addSystemMessage(team, player.getGameProfile().getName() + " joined the team!", -1, false);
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
            if (team.isRequestsLocked()) {
                sendSnapshot(player, "This team is not accepting join requests.",
                        TeamDataPayload.OPEN_JOIN);
                return;
            }
            manager.addMember(team, player.getUUID(), player.getGameProfile().getName());
            addSystemMessage(team, player.getGameProfile().getName() + " joined the team!", -1, false);
            broadcastTeamSnapshot(team, player.getUUID(),
                    "You joined \"" + team.getName() + "\"!", TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (team.getMembers().size() >= maxMembers()) {
            sendSnapshot(player, "This team is full (" + team.getMembers().size() + "/"
                    + maxMembers() + ").", TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (team.isRequestsLocked()) {
            sendSnapshot(player, "This team is not accepting join requests.",
                    TeamDataPayload.OPEN_JOIN);
            return;
        }
        if (team.hasRequest(player.getUUID())) {
            sendSnapshot(player, "You already sent a join request to this team.",
                    TeamDataPayload.OPEN_JOIN);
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
        if (team.getMembers().size() >= maxMembers()) {
            team.removeJoinRequest(requesterId);
            manager.save();
            broadcastTeamSnapshot(team, player.getUUID(), "Your team is full. Kick a member first.",
                    TeamDataPayload.OPEN_NONE);
            return;
        }
        team.removeJoinRequest(requesterId);
        manager.addMember(team, requesterId, requester.getGameProfile().getName());
        addSystemMessage(team, requester.getGameProfile().getName() + " joined the team!", -1, false);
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

    /**
     * Stores a system announcement (join / leave / kick / online / level
     * unlock) in the team history. The next snapshot every member
     * receives reloads the history from the store, so no separate live
     * broadcast is needed when a snapshot follows anyway. When
     * broadcastLive is true (no snapshot follows, like the level unlock
     * right after a chat message) the message is also pushed live to
     * every online member. Returns the new message id.
     */
    public static long addSystemMessage(Team team, String text, int levelIndex, boolean broadcastLive) {
        TeamMessages messageStore = EliteTeams.getTeamMessages();
        long id = 0L;
        if (messageStore != null) {
            id = messageStore.addSystem(team.getId(), text, levelIndex);
            messageStore.save();
        }
        if (broadcastLive) {
            TeamChatPayload announcement = new TeamChatPayload(
                    id, "System", team.getId(), false, text, true, levelIndex, 0L, "", "");
            broadcast(team, announcement);
        }
        return id;
    }

    private static void broadcast(Team team, TeamChatPayload payload) {
        for (UUID memberId : team.getMembers()) {
            ServerPlayer member = findPlayer(memberId);
            if (member != null) {
                PacketDistributor.sendToPlayer(member, payload);
            }
        }
    }

    /**
     * A member chat message. Muted members cannot write. The optional
     * reply target (its numeric id) is resolved against the stored
     * history, and the sender's milestone unlocks are announced by the
     * system in the same conversation.
     */
    public static void chat(ServerPlayer player, String rawMessage, String replyToIdText) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            return;
        }
        if (team.isMuted(player.getUUID())) {
            sendSnapshot(player, "You are muted in this team.", TeamDataPayload.OPEN_NONE);
            return;
        }
        String message = rawMessage == null ? "" : rawMessage.trim();
        if (message.isEmpty()) {
            return;
        }
        // In-chat command: writing "Top" or "/Top" (case-insensitive)
        // asks the system to publish the team's message leaderboard
        // instead of sending the text as a normal message
        String lowered = message.toLowerCase(java.util.Locale.ROOT);
        if (lowered.equals("top") || lowered.equals("/top")) {
            showTopRanking(team);
            return;
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            message = message.substring(0, MAX_MESSAGE_LENGTH);
        }
        // Resolve the reply target: the first one or two words of the
        // answered message become the little preview above the bubble.
        long replyToId = 0L;
        String replyToName = "";
        String replyPreview = "";
        TeamMessages messageStore = EliteTeams.getTeamMessages();
        if (replyToIdText != null && !replyToIdText.isEmpty() && messageStore != null) {
            long parsed = parseLong(replyToIdText);
            if (parsed > 0L) {
                TeamMessages.StoredMessage target = messageStore.find(team.getId(), parsed);
                if (target != null && !target.system()) {
                    replyToId = parsed;
                    replyToName = target.senderName();
                    replyPreview = TeamMessages.replyPreview(target.text());
                }
            }
        }
        boolean owner = team.isOwner(player.getUUID());
        long messageId = 0L;
        if (messageStore != null) {
            messageId = messageStore.add(team.getId(), player.getUUID(),
                    player.getGameProfile().getName(), owner, message,
                    replyToId, replyToName, replyPreview);
            messageStore.save();
        }
        // The player's message counter in this team is persisted with the
        // team itself and survives leaving the world, the server, and even
        // leaving and rejoining this team.
        team.incrementMessageCount(player.getUUID());
        manager.save();
        TeamChatPayload broadcast = new TeamChatPayload(
                messageId,
                player.getGameProfile().getName(),
                player.getUUID(),
                owner,
                message,
                false,
                -1,
                replyToId,
                replyToName,
                replyPreview);
        broadcast(team, broadcast);

        // Level unlock: the system congratulates the member inside the
        // conversation, and the member also gets a direct notification.
        MessageLevels.Level level = MessageLevels.milestoneAt(team.getMessageCount(player.getUUID()));
        if (level != null) {
            addSystemMessage(team, player.getGameProfile().getName() + " reached "
                    + level.threshold() + " messages", levelIndex(level), true);
            player.sendSystemMessage(prefix("You reached " + level.threshold()
                    + " messages and unlocked the " + level.name() + " level!"));
        }
    }

    private static int levelIndex(MessageLevels.Level level) {
        for (int i = 0; i < MessageLevels.LEVELS.length; i++) {
            if (MessageLevels.LEVELS[i] == level) {
                return i;
            }
        }
        return -1;
    }

    /**
     * The "Top" command: the system ranks every member of the team by
     * the number of messages they sent in this team (highest first) and
     * publishes the leaderboard into the team conversation as a system
     * announcement everyone sees. Every rank sits on its own line so the
     * list reads top to bottom.
     */
    private static void showTopRanking(Team team) {
        List<UUID> ranked = new ArrayList<>(team.getMembers());
        ranked.sort((a, b) -> Integer.compare(team.getMessageCount(b), team.getMessageCount(a)));
        StringBuilder text = new StringBuilder("Top Message Ranking:");
        for (int i = 0; i < ranked.size(); i++) {
            UUID memberId = ranked.get(i);
            text.append('\n').append(i + 1).append(". ").append(team.getMemberName(memberId))
                    .append(" (").append(team.getMessageCount(memberId)).append(" msgs)");
        }
        addSystemMessage(team, text.toString(), -1, true);
    }

    private static long parseLong(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException exception) {
            return 0L;
        }
    }

    /**
     * Kicks a member (owner only, never the owner themselves). The team
     * chat announces who was kicked and by whom, and the kicked player
     * returns to the main menu.
     */
    public static void kickMember(ServerPlayer player, String targetUuidText) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !team.isOwner(player.getUUID())) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId) || targetId.equals(player.getUUID())) {
            return;
        }
        String targetName = team.getMemberName(targetId);
        manager.removeMember(team, targetId);
        addSystemMessage(team, targetName + " was kicked from the team by "
                + player.getGameProfile().getName(), -1, false);
        ServerPlayer target = findPlayer(targetId);
        if (target != null) {
            target.sendSystemMessage(prefix("You were kicked from team \"" + team.getName()
                    + "\" by " + player.getGameProfile().getName() + "."));
            sendSnapshot(target, "You were kicked from \"" + team.getName() + "\".",
                    TeamDataPayload.OPEN_MAIN);
        }
        broadcastTeamSnapshot(team, player.getUUID(), targetName + " was kicked.",
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Mutes or unmutes a member (owner only, never the owner
     * themselves). Muted members cannot send team chat messages until
     * they are unmuted; the conversation announces the change.
     */
    public static void muteMember(ServerPlayer player, String targetUuidText, boolean mute) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !team.isOwner(player.getUUID())) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId) || targetId.equals(player.getUUID())) {
            return;
        }
        team.setMuted(targetId, mute);
        manager.save();
        String targetName = team.getMemberName(targetId);
        addSystemMessage(team, targetName + (mute ? " was muted by " : " was unmuted by ")
                + player.getGameProfile().getName(), -1, false);
        ServerPlayer target = findPlayer(targetId);
        if (target != null && mute) {
            target.sendSystemMessage(prefix("You were muted in team \"" + team.getName() + "\"."));
        }
        broadcastTeamSnapshot(team, player.getUUID(), targetName + (mute ? " is now muted." : " can talk again."),
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Leaves the team. When the owner leaves and other members remain,
     * ownership is transferred to the member with the most playtime. When
     * the owner is the last member the team (and its saved messages) is
     * deleted completely.
     */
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
        String teamName = team.getName();
        if (team.isOwner(player.getUUID()) && team.getMembers().size() > 1) {
            PlayerStatsManager stats = EliteTeams.getPlayerStats();
            UUID heirId = null;
            if (stats != null) {
                List<UUID> candidates = new ArrayList<>();
                for (UUID memberId : team.getMembers()) {
                    if (!memberId.equals(player.getUUID())) {
                        candidates.add(memberId);
                    }
                }
                heirId = stats.findMostActive(candidates);
            }
            String heirName = heirId == null ? "Unknown" : team.getMemberName(heirId);
            manager.removeMember(team, player.getUUID());
            if (heirId != null) {
                manager.transferOwnership(team, heirId);
            }
            addSystemMessage(team, player.getGameProfile().getName() + " left the team.", -1, false);
            sendSnapshot(player, "You left \"" + teamName + "\". Ownership was transferred to "
                    + heirName + ".", TeamDataPayload.OPEN_MAIN);
            for (UUID memberId : team.getMembers()) {
                ServerPlayer member = findPlayer(memberId);
                if (member == null) {
                    continue;
                }
                if (memberId.equals(heirId)) {
                    sendSnapshot(member, "You are now the owner of \"" + teamName
                            + "\"!", TeamDataPayload.OPEN_CHAT);
                    member.sendSystemMessage(prefix("You are now the owner of team \"" + teamName + "\"!"));
                } else {
                    sendSnapshot(member, "", TeamDataPayload.OPEN_NONE);
                    member.sendSystemMessage(prefix("The previous owner left. "
                            + heirName + " is the new owner of \"" + teamName + "\"."));
                }
            }
            return;
        }
        if (team.isOwner(player.getUUID())) {
            // Last member: the team is disbanded and fully deleted.
            TeamMessages messageStore = EliteTeams.getTeamMessages();
            manager.disbandTeam(team);
            if (messageStore != null) {
                messageStore.removeTeam(team.getId());
                messageStore.save();
            }
            sendSnapshot(player, "You left \"" + teamName + "\". You were the last member, "
                    + "so the team was deleted.", TeamDataPayload.OPEN_MAIN);
            return;
        }
        manager.removeMember(team, player.getUUID());
        addSystemMessage(team, player.getGameProfile().getName() + " left the team.", -1, false);
        sendSnapshot(player, "You left team \"" + teamName + "\".", TeamDataPayload.OPEN_MAIN);
        for (UUID memberId : team.getMembers()) {
            ServerPlayer member = findPlayer(memberId);
            if (member != null) {
                sendSnapshot(member, "", TeamDataPayload.OPEN_NONE);
            }
        }
    }

    /**
     * Team settings update from the owner screen: name, color, the
     * public/private switch, friendly-fire PVP protection and the join
     * requests lock. Owner-only.
     */
    public static void updateTeam(ServerPlayer player, String rawName, int colorIndex, boolean open,
                                    boolean disablePvp, boolean lockRequests) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !team.isOwner(player.getUUID())) {
            return;
        }
        String name = team.getName();
        String requested = rawName == null ? "" : rawName.trim();
        if (!requested.isEmpty() && !requested.equals(team.getName())) {
            if (!TeamManager.isValidName(requested)) {
                sendSnapshot(player, "Invalid name. Use 3-24 letters, numbers, spaces, - or _.",
                        TeamDataPayload.OPEN_NONE);
                return;
            }
            if (manager.isNameTaken(requested)) {
                sendSnapshot(player, "That team name already exists.", TeamDataPayload.OPEN_NONE);
                return;
            }
            name = requested;
        }
        if (!name.equals(team.getName())) {
            manager.renameTeam(team, name);
        }
        team.setColorIndex(Math.max(0, Math.min(colorIndex, TeamColors.COLORS.length - 1)));
        team.setOpen(open);
        team.setDisablePvp(disablePvp);
        team.setRequestsLocked(lockRequests);
        manager.save();
        broadcastTeamSnapshot(team, player.getUUID(), "Team settings saved.",
                TeamDataPayload.OPEN_CHAT);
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

    /**
     * GUI invite path: invites the given online player to the sender's
     * team. The server re-checks every permission (owner only, online,
     * not already in a team, member limit) and reports the result back
     * to the owner's screen.
     */
    public static void inviteByUuid(ServerPlayer sender, String targetUuidText) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(sender.getUUID());
        if (team == null || !team.isOwner(sender.getUUID())) {
            sendSnapshot(sender, "Only the team owner can invite players.", TeamDataPayload.OPEN_CHAT);
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        ServerPlayer target = targetId == null ? null : findPlayer(targetId);
        if (target == null) {
            sendSnapshot(sender, "That player is not online.", TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (target.getUUID().equals(sender.getUUID())) {
            sendSnapshot(sender, "You cannot invite yourself.", TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (team.isMember(target.getUUID()) || manager.getTeamOf(target.getUUID()) != null) {
            sendSnapshot(sender, target.getGameProfile().getName() + " is already in a team.",
                    TeamDataPayload.OPEN_CHAT);
            return;
        }
        if (team.getMembers().size() >= maxMembers()) {
            sendSnapshot(sender, "Your team is full (" + team.getMembers().size() + "/"
                    + maxMembers() + "). Kick a member first.", TeamDataPayload.OPEN_CHAT);
            return;
        }
        manager.setInvite(target.getUUID(), new TeamInvite(
                team.getId(),
                sender.getUUID(),
                sender.getGameProfile().getName(),
                team.getName(),
                System.currentTimeMillis()
        ));
        sendSnapshot(sender, "Invitation sent to " + target.getGameProfile().getName() + ".",
                TeamDataPayload.OPEN_CHAT);
        sendInviteMessage(sender, target, team);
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
        if (team.getMembers().size() >= maxMembers()) {
            sender.sendSystemMessage(prefix("Your team is full (" + team.getMembers().size() + "/"
                    + maxMembers() + "). Kick a member first."));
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
        sendInviteMessage(sender, target, team);
    }

    /**
     * The clickable chat message the invited player receives.
     */
    private static void sendInviteMessage(ServerPlayer sender, ServerPlayer target, Team team) {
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
        if (team.getMembers().size() >= maxMembers()) {
            player.sendSystemMessage(prefix("This team is full (" + team.getMembers().size() + "/"
                    + maxMembers() + ")."));
            return;
        }
        String playerName = player.getGameProfile().getName();
        manager.addMember(team, player.getUUID(), playerName);
        player.sendSystemMessage(prefix("You joined team \"" + team.getName() + "\"!"));
        ServerPlayer inviter = player.getServer().getPlayerList().getPlayer(invite.inviterId());
        if (inviter != null) {
            inviter.sendSystemMessage(prefix(playerName + " joined your team."));
        }
        addSystemMessage(team, playerName + " joined the team!", -1, false);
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
        player.sendSystemMessage(prefix("PVP between members: " + (team.isDisablePvp() ? "Disabled" : "Enabled")));
        player.sendSystemMessage(prefix("Join requests: " + (team.isRequestsLocked() ? "Locked" : "Open")));
        player.sendSystemMessage(prefix("Owner: " + team.getMemberName(team.getOwnerId())));
        player.sendSystemMessage(prefix("Members (" + team.getMembers().size() + "/" + maxMembers() + "): "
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
