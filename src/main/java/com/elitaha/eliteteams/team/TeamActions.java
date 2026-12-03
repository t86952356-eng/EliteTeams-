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
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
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
        return Component.literal("\u2726Elite ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal("< ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    /**
     * The branded notification prefix with the player's own team name
     * painted in the team color (\u2726Elite <Team> message). Players
     * without a team keep the plain form.
     */
    private static Component prefix(ServerPlayer player, String text) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        return team != null ? prefix(team, text) : prefix(text);
    }

    /**
     * The branded notification prefix carrying the given team's name in
     * its own color: used for every notification concerning that team,
     * even when the receiver is no longer a member of it (a kick for
     * example).
     */
    private static Component prefix(Team team, String text) {
        return Component.literal("\u2726Elite ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal("<").withStyle(ChatFormatting.WHITE))
                .append(Component.literal(team.getName()).withStyle(Style.EMPTY
                        .withColor(TextColor.fromRgb(TeamColors.color(team.getColorIndex()) & 0xFFFFFF))))
                .append(Component.literal("> ").withStyle(ChatFormatting.WHITE))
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
            case TeamActionPayload.ACTION_SET_RANK -> setMemberRank(player, payload.s1(), payload.i1());
            case TeamActionPayload.ACTION_SET_PERMS -> setMemberPerms(player, payload.s1(), payload.i1());
            case TeamActionPayload.ACTION_SET_RANK_ICON -> setMemberRankIcon(player, payload.s1(), payload.b1());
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
        // The member list is ordered by rank power (the owner on top,
        // then Co-Owner, Admin, Elite and members) with a stable sort so
        // equal ranks keep their join order.
        List<UUID> orderedMembers = new ArrayList<>(team.getMembers());
        orderedMembers.sort(Comparator.comparingInt((UUID id) -> team.getRank(id).power()).reversed());
        List<TeamDataPayload.MemberEntry> members = new ArrayList<>();
        for (UUID memberId : orderedMembers) {
            members.add(toMemberEntry(team, memberId, stats));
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
                        message.rankId(),
                        message.text(),
                        message.system(),
                        message.levelIndex(),
                        message.replyToId(),
                        message.replyToName(),
                        message.replyPreview()));
            }
        }
        List<TeamDataPayload.RequestEntry> requests = new ArrayList<>();
        // Join requests are visible to the owner and to everyone the
        // owner allowed to accept them.
        if (isOwner || team.getRole(player.getUUID()).accept()) {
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
        MemberRole role = team.getRole(memberId);
        return new TeamDataPayload.MemberEntry(
                team.getMemberName(memberId),
                memberId,
                team.isOwner(memberId),
                findPlayer(memberId) != null,
                team.isMuted(memberId) || role.blockMessages(),
                stats == null ? 0L : stats.getPlaytimeMillis(memberId),
                stats == null ? 0L : stats.getJumps(memberId),
                stats == null ? 0L : stats.getDeaths(memberId),
                team.getMessageCount(memberId),
                role.rank().ordinal(),
                role.blockMessages(),
                role.kick(),
                role.mute(),
                role.settings(),
                role.accept(),
                role.invite(),
                role.showIcon());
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
                player.sendSystemMessage(prefix(player, "Team creation is disabled on this server."));
            }
            return;
        }
        String name = rawName == null ? "" : rawName.trim();
        if (!TeamManager.isValidName(name)) {
            if (fromGui) {
                sendSnapshot(player, "Invalid name. Use 3-24 letters, numbers, spaces, - or _.",
                        TeamDataPayload.OPEN_CREATE);
            } else {
                player.sendSystemMessage(prefix(player, "Invalid team name. Use 3-24 letters, numbers, spaces, hyphens or underscores."));
            }
            return;
        }
        if (manager.getTeamOf(player.getUUID()) != null) {
            if (fromGui) {
                sendSnapshot(player, "You are already in a team.", TeamDataPayload.OPEN_CHAT);
            } else {
                player.sendSystemMessage(prefix(player, "You are already in a team. Use /EliteTeams leave first."));
            }
            return;
        }
        if (manager.isNameTaken(name)) {
            if (fromGui) {
                sendSnapshot(player, "That team name already exists.", TeamDataPayload.OPEN_CREATE);
            } else {
                player.sendSystemMessage(prefix(player, "A team with the name \"" + name + "\" already exists."));
            }
            return;
        }
        int safeColor = Math.max(0, Math.min(colorIndex, TeamColors.COLORS.length - 1));
        Team team = manager.createTeam(player.getUUID(), player.getGameProfile().getName(), name, safeColor,
                open, disablePvp, lockRequests);
        if (fromGui) {
            sendSnapshot(player, "Team \"" + name + "\" created!", TeamDataPayload.OPEN_CHAT);
        } else {
            player.sendSystemMessage(prefix(team, "Team \"" + name + "\" created successfully!"));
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
        if (team == null || !team.getRole(player.getUUID()).accept()) {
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
        if (team == null || !team.getRole(player.getUUID()).accept()) {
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
                    id, "System", team.getId(), false, -1, text, true, levelIndex, 0L, "", "");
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
     * A member chat message. Muted or message-blocked members cannot
     * write. The optional reply target (its numeric id) is resolved
     * against the stored history, and the sender's milestone unlocks
     * are announced by the system in the same conversation.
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
        if (team.getRole(player.getUUID()).blockMessages()) {
            sendSnapshot(player, "You cannot send messages in this team.", TeamDataPayload.OPEN_NONE);
            return;
        }
        String message = rawMessage == null ? "" : rawMessage.trim();
        if (message.isEmpty()) {
            return;
        }
        // In-chat commands: writing "Top" or "States" (with or without
        // the leading slash, case-insensitive) asks the system to
        // publish the leaderboard or the team states instead of sending
        // the text as a normal message
        String lowered = message.toLowerCase(java.util.Locale.ROOT);
        if (lowered.equals("top") || lowered.equals("/top")) {
            showTopRanking(team);
            return;
        }
        if (lowered.equals("states") || lowered.equals("/states")) {
            showTeamStates(team);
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
        int rankId = team.getRank(player.getUUID()).ordinal();
        long messageId = 0L;
        if (messageStore != null) {
            messageId = messageStore.add(team.getId(), player.getUUID(),
                    player.getGameProfile().getName(), rankId, message,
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
                rankId,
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
            player.sendSystemMessage(prefix(player, "You reached " + level.threshold()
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

    /**
     * The "States" command: the system publishes the team states into
     * the team conversation - the team name first, then the type, the
     * member count and the PVP status. The client renders each line
     * with its matching item icon and colors.
     */
    private static void showTeamStates(Team team) {
        String text = "Team States:"
                + "\nName: " + team.getName()
                + "\nType: " + (team.isOpen() ? "Public" : "Private")
                + "\nMembers: " + team.getMembers().size() + "/" + maxMembers()
                + "\nPVP: " + (team.isDisablePvp() ? "Disabled" : "Enabled");
        addSystemMessage(team, text, -1, true);
    }

    private static long parseLong(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException exception) {
            return 0L;
        }
    }

    /**
     * Whether the actor may use a moderation action (kick or mute) on
     * the target: they need the matching permission (the owner always
     * carries every permission), they can never act on themselves or
     * on the team owner, and the target must sit strictly below the
     * actor's own rank.
     */
    private static boolean canModerate(Team team, UUID actorId, UUID targetId, boolean kickAction) {
        if (actorId.equals(targetId) || team.isOwner(targetId)) {
            return false;
        }
        MemberRole actorRole = team.getRole(actorId);
        if (kickAction ? !actorRole.kick() : !actorRole.mute()) {
            return false;
        }
        return team.getRank(targetId).power() < actorRole.rank().power();
    }

    /**
     * Kicks a member. The actor needs the kick permission (the owner
     * always has it) and must sit strictly above the target's rank. The
     * team chat announces who was kicked and by whom, and the kicked
     * player returns to the main menu.
     */
    public static void kickMember(ServerPlayer player, String targetUuidText) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId)) {
            return;
        }
        if (!canModerate(team, player.getUUID(), targetId, true)) {
            return;
        }
        String targetName = team.getMemberName(targetId);
        manager.removeMember(team, targetId);
        addSystemMessage(team, targetName + " was kicked from the team by "
                + player.getGameProfile().getName(), -1, false);
        ServerPlayer target = findPlayer(targetId);
        if (target != null) {
            target.sendSystemMessage(prefix(team, "You were kicked from team \"" + team.getName()
                    + "\" by " + player.getGameProfile().getName() + "."));
            sendSnapshot(target, "You were kicked from \"" + team.getName() + "\".",
                    TeamDataPayload.OPEN_MAIN);
        }
        broadcastTeamSnapshot(team, player.getUUID(), targetName + " was kicked.",
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Mutes or unmutes a member. The actor needs the mute permission
     * (the owner always has it) and must sit strictly above the target's
     * rank. Muted members cannot send team chat messages until they are
     * unmuted; the conversation announces the change.
     */
    public static void muteMember(ServerPlayer player, String targetUuidText, boolean mute) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId)) {
            return;
        }
        if (!canModerate(team, player.getUUID(), targetId, false)) {
            return;
        }
        team.setMuted(targetId, mute);
        manager.save();
        String targetName = team.getMemberName(targetId);
        addSystemMessage(team, targetName + (mute ? " was muted by " : " was unmuted by ")
                + player.getGameProfile().getName(), -1, false);
        ServerPlayer target = findPlayer(targetId);
        if (target != null && mute) {
            target.sendSystemMessage(prefix(team, "You were muted in team \"" + team.getName() + "\"."));
        }
        broadcastTeamSnapshot(team, player.getUUID(), targetName + (mute ? " is now muted." : " can talk again."),
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Sets a member's rank (owner or Co-Owner only, never on the team
     * owner themselves). Selecting a rank resets the member's individual
     * permission switches to the rank's defaults. Nobody can ever grant
     * the Owner rank, and a Co-Owner cannot hand out their own rank or
     * a higher one.
     */
    public static void setMemberRank(ServerPlayer player, String targetUuidText, int rankId) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !canManageRoles(team, player.getUUID())) {
            return;
        }
        TeamRank rank = TeamRank.byId(rankId);
        if (rank == null || rank == TeamRank.OWNER) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId) || team.isOwner(targetId)) {
            return;
        }
        if (!team.isOwner(player.getUUID())
                && (rank.power() >= TeamRank.CO_OWNER.power()
                || team.getRank(targetId).power() >= TeamRank.CO_OWNER.power())) {
            return;
        }
        team.setRole(targetId, MemberRole.of(rank));
        manager.save();
        broadcastTeamSnapshot(team, player.getUUID(),
                team.getMemberName(targetId) + " is now " + rank.display() + ".",
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Saves the individual permission switches of a member (owner or
     * Co-Owner only, and only for members strictly below their own
     * rank). The switches arrive as a bitmask, see MemberRole.
     */
    public static void setMemberPerms(ServerPlayer player, String targetUuidText, int mask) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !canManageRoles(team, player.getUUID())) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId) || team.isOwner(targetId)) {
            return;
        }
        if (!team.isOwner(player.getUUID())
                && team.getRank(targetId).power() >= team.getRank(player.getUUID()).power()) {
            return;
        }
        team.setRole(targetId, MemberRole.fromMask(team.getRank(targetId), mask));
        manager.save();
        broadcastTeamSnapshot(team, player.getUUID(), "Permissions saved.",
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Shows or hides the item icon drawn next to a member's rank name
     * everywhere it appears (owner or Co-Owner only, and only for
     * members strictly below their own rank).
     */
    public static void setMemberRankIcon(ServerPlayer player, String targetUuidText, boolean show) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !canManageRoles(team, player.getUUID())) {
            return;
        }
        UUID targetId = parseUuid(targetUuidText);
        if (targetId == null || !team.isMember(targetId) || team.isOwner(targetId)) {
            return;
        }
        if (!team.isOwner(player.getUUID())
                && team.getRank(targetId).power() >= team.getRank(player.getUUID()).power()) {
            return;
        }
        team.setRole(targetId, team.getRole(targetId).withIcon(show));
        manager.save();
        broadcastTeamSnapshot(team, player.getUUID(),
                team.getMemberName(targetId) + (show ? " shows the rank item." : " hides the rank item."),
                TeamDataPayload.OPEN_NONE);
    }

    /**
     * Whether the player may open the member permission editing menu:
     * the owner and every Co-Owner.
     */
    private static boolean canManageRoles(Team team, UUID playerId) {
        return team.isOwner(playerId) || team.getRank(playerId) == TeamRank.CO_OWNER;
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
                    member.sendSystemMessage(prefix(team, "You are now the owner of team \"" + teamName + "\"!"));
                } else {
                    sendSnapshot(member, "", TeamDataPayload.OPEN_NONE);
                    member.sendSystemMessage(prefix(team, "The previous owner left. "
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
     * Team settings update from the settings screen: name, color, the
     * public/private switch, friendly-fire PVP protection and the join
     * requests lock. Open to the owner and to every member allowed
     * into the team settings.
     */
    public static void updateTeam(ServerPlayer player, String rawName, int colorIndex, boolean open,
                                    boolean disablePvp, boolean lockRequests) {
        TeamManager manager = EliteTeams.getTeamManager();
        Team team = manager == null ? null : manager.getTeamOf(player.getUUID());
        if (team == null || !team.getRole(player.getUUID()).settings()) {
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
            sender.sendSystemMessage(prefix(sender, "Player \"" + targetName + "\" is not online."));
            return;
        }
        invite(sender, target);
    }

    /**
     * GUI invite path: invites the given online player to the sender's
     * team. The server re-checks every permission (the invite permission,
     * online, not already in a team, member limit) and reports the result
     * back to the sender's screen.
     */
    public static void inviteByUuid(ServerPlayer sender, String targetUuidText) {
        TeamManager manager = EliteTeams.getTeamManager();
        if (manager == null) {
            return;
        }
        Team team = manager.getTeamOf(sender.getUUID());
        if (team == null || !team.getRole(sender.getUUID()).invite()) {
            sendSnapshot(sender, "You are not allowed to invite players.", TeamDataPayload.OPEN_CHAT);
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
        if (!team.getRole(sender.getUUID()).invite()) {
            sender.sendSystemMessage(prefix(team, "You are not allowed to invite players."));
            return;
        }
        if (target.getUUID().equals(sender.getUUID())) {
            sender.sendSystemMessage(prefix(team, "You cannot invite yourself."));
            return;
        }
        if (manager.getTeamOf(target.getUUID()) != null) {
            sender.sendSystemMessage(prefix(team, target.getGameProfile().getName() + " is already in a team."));
            return;
        }
        if (team.getMembers().size() >= maxMembers()) {
            sender.sendSystemMessage(prefix(team, "Your team is full (" + team.getMembers().size() + "/"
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
        sender.sendSystemMessage(prefix(team, "Join invitation sent to " + target.getGameProfile().getName() + "."));
        sendInviteMessage(sender, target, team);
    }

    /**
     * The clickable chat message the invited player receives, carrying
     * the branded prefix with the inviting team's name in its color.
     */
    private static void sendInviteMessage(ServerPlayer sender, ServerPlayer target, Team team) {
        Component message = Component.literal("\u2726Elite ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal("<").withStyle(ChatFormatting.WHITE))
                .append(Component.literal(team.getName()).withStyle(Style.EMPTY
                        .withColor(TextColor.fromRgb(TeamColors.color(team.getColorIndex()) & 0xFFFFFF))))
                .append(Component.literal("> ").withStyle(ChatFormatting.WHITE))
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
            player.sendSystemMessage(prefix(player, "You are already in a team."));
            return;
        }
        Team team = manager.getTeamById(invite.teamId());
        if (team == null) {
            player.sendSystemMessage(prefix("This invitation is no longer valid."));
            return;
        }
        if (team.getMembers().size() >= maxMembers()) {
            player.sendSystemMessage(prefix(team, "This team is full (" + team.getMembers().size() + "/"
                    + maxMembers() + ")."));
            return;
        }
        String playerName = player.getGameProfile().getName();
        manager.addMember(team, player.getUUID(), playerName);
        player.sendSystemMessage(prefix(team, "You joined team \"" + team.getName() + "\"!"));
        ServerPlayer inviter = player.getServer().getPlayerList().getPlayer(invite.inviterId());
        if (inviter != null) {
            inviter.sendSystemMessage(prefix(team, playerName + " joined your team."));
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
        player.sendSystemMessage(prefix(team, "=== Your Team ==="));
        player.sendSystemMessage(prefix(team, "Name: " + team.getName()));
        player.sendSystemMessage(prefix(team, "Type: " + (team.isOpen() ? "Public" : "Private")));
        player.sendSystemMessage(prefix(team, "PVP between members: " + (team.isDisablePvp() ? "Disabled" : "Enabled")));
        player.sendSystemMessage(prefix(team, "Join requests: " + (team.isRequestsLocked() ? "Locked" : "Open")));
        player.sendSystemMessage(prefix(team, "Owner: " + team.getMemberName(team.getOwnerId())));
        player.sendSystemMessage(prefix(team, "Members (" + team.getMembers().size() + "/" + maxMembers() + "): "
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
