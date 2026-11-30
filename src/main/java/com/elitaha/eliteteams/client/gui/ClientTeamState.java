package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.network.TeamChatPayload;
import com.elitaha.eliteteams.network.TeamDataPayload;
import com.elitaha.eliteteams.team.TeamMessages;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Client-side cache of the latest team snapshot sent by the server.
 * Screens read from here on every frame, so network refreshes update all
 * open EliteTeams screens instantly.
 *
 * Lifetime playtime keeps ticking live on the client between snapshots:
 * the snapshot arrival time is remembered, and online members (plus the
 * local player's own stats) add the elapsed time to the snapshot value,
 * so the counters run smoothly for every player even without a team.
 */
public final class ClientTeamState {
    public record Member(String name, UUID id, boolean owner, boolean online, boolean muted,
                         long playtimeMillis, long jumps, int messages) {
    }

    public record Message(long messageId, String name, UUID senderId, boolean owner, String text,
                          boolean system, int levelIndex, long replyToId, String replyToName,
                          String replyPreview) {
    }

    public record Request(String name, UUID id) {
    }

    public record TeamInfo(UUID id, String name, int color, boolean open, int members, boolean locked) {
    }

    public static boolean hasTeam;
    public static String teamName = "";
    public static int teamColor;
    public static boolean teamOpen;
    public static boolean isOwner;
    public static boolean disablePvp;
    public static boolean requestsLocked;
    public static String status = "";
    public static int maxMembers = 4;
    public static boolean allowTeamCreation = true;

    // Own lifetime stats (work even without a team)
    public static long selfPlaytimeMillis;
    public static long selfJumps;

    public static final List<Member> MEMBERS = new ArrayList<>();
    public static final List<Message> MESSAGES = new ArrayList<>();
    public static final List<Request> REQUESTS = new ArrayList<>();
    public static final List<TeamInfo> TEAMS = new ArrayList<>();

    private static long snapshotTime = System.currentTimeMillis();

    private ClientTeamState() {
    }

    public static void apply(TeamDataPayload payload) {
        hasTeam = payload.hasTeam();
        status = payload.status();
        maxMembers = payload.maxMembers();
        allowTeamCreation = payload.allowTeamCreation();
        selfPlaytimeMillis = payload.selfPlaytimeMillis();
        selfJumps = payload.selfJumps();
        snapshotTime = System.currentTimeMillis();
        MEMBERS.clear();
        MESSAGES.clear();
        REQUESTS.clear();
        TEAMS.clear();
        if (hasTeam) {
            teamName = payload.teamName();
            teamColor = payload.teamColor();
            teamOpen = payload.teamOpen();
            isOwner = payload.isOwner();
            disablePvp = payload.disablePvp();
            requestsLocked = payload.requestsLocked();
            for (TeamDataPayload.MemberEntry entry : payload.members()) {
                MEMBERS.add(new Member(entry.name(), entry.id(), entry.owner(), entry.online(),
                        entry.muted(), entry.playtimeMillis(), entry.jumps(), entry.messages()));
            }
            for (TeamDataPayload.ChatEntry entry : payload.messages()) {
                MESSAGES.add(new Message(entry.messageId(), entry.name(), entry.senderId(),
                        entry.owner(), entry.text(), entry.system(), entry.levelIndex(),
                        entry.replyToId(), entry.replyToName(), entry.replyPreview()));
            }
            for (TeamDataPayload.RequestEntry entry : payload.requests()) {
                REQUESTS.add(new Request(entry.name(), entry.id()));
            }
        } else {
            teamName = "";
            teamColor = 0;
            teamOpen = false;
            isOwner = false;
            disablePvp = false;
            requestsLocked = false;
            for (TeamDataPayload.TeamEntry entry : payload.teams()) {
                TEAMS.add(new TeamInfo(entry.id(), entry.name(), entry.color(), entry.open(),
                        entry.members(), entry.locked()));
            }
        }
    }

    public static void addMessage(TeamChatPayload payload) {
        MESSAGES.add(new Message(payload.messageId(), payload.senderName(), payload.senderId(),
                payload.owner(), payload.text(), payload.system(), payload.levelIndex(),
                payload.replyToId(), payload.replyToName(), payload.replyPreview()));
        if (MESSAGES.size() > TeamMessages.MAX_MESSAGES_PER_TEAM) {
            MESSAGES.remove(0);
        }
        if (payload.system()) {
            return;
        }
        // The sender's live message counter grows instantly for everyone
        // watching (the next snapshot carries the saved value anyway).
        for (int i = 0; i < MEMBERS.size(); i++) {
            Member member = MEMBERS.get(i);
            if (member.id() != null && member.id().equals(payload.senderId())) {
                MEMBERS.set(i, new Member(member.name(), member.id(), member.owner(),
                        member.online(), member.muted(), member.playtimeMillis(), member.jumps(),
                        member.messages() + 1));
                break;
            }
        }
    }

    /**
     * The member's lifetime playtime, ticking live while they are online.
     */
    public static long livePlaytime(Member member) {
        if (member == null || !member.online()) {
            return member == null ? 0L : member.playtimeMillis();
        }
        return member.playtimeMillis() + elapsedSinceSnapshot();
    }

    /**
     * The local player's own lifetime playtime, ticking live.
     */
    public static long liveSelfPlaytime() {
        return selfPlaytimeMillis + elapsedSinceSnapshot();
    }

    private static long elapsedSinceSnapshot() {
        return Math.max(0L, System.currentTimeMillis() - snapshotTime);
    }

    /**
     * Compact human-readable playtime (like "4m", "2.5h", "13h").
     */
    public static String formatPlaytime(long millis) {
        if (millis < 60000L) {
            return "0m";
        }
        long hours = millis / 3600000L;
        if (hours >= 1L) {
            if (hours < 10L) {
                long minutes = (millis % 3600000L) / 60000L;
                return hours + "." + (minutes / 6L) + "h";
            }
            return hours + "h";
        }
        return (millis / 60000L) + "m";
    }
}
