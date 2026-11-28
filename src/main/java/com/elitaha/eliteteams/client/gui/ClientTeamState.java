package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.network.TeamDataPayload;
import com.elitaha.eliteteams.team.TeamMessages;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Client-side cache of the latest team snapshot sent by the server.
 * Screens read from here on every frame, so network refreshes update all
 * open EliteTeams screens instantly.
 */
public final class ClientTeamState {
    public record Member(String name, UUID id, boolean owner, boolean online,
                         long playtimeMillis, long jumps) {
    }

    public record Message(String name, UUID id, boolean owner, String text) {
    }

    public record Request(String name, UUID id) {
    }

    public record TeamInfo(UUID id, String name, int color, boolean open, int members) {
    }

    public static boolean hasTeam;
    public static String teamName = "";
    public static int teamColor;
    public static boolean teamOpen;
    public static boolean isOwner;
    public static String status = "";
    public static int maxMembers = 4;

    public static final List<Member> MEMBERS = new ArrayList<>();
    public static final List<Message> MESSAGES = new ArrayList<>();
    public static final List<Request> REQUESTS = new ArrayList<>();
    public static final List<TeamInfo> TEAMS = new ArrayList<>();

    private ClientTeamState() {
    }

    public static void apply(TeamDataPayload payload) {
        hasTeam = payload.hasTeam();
        status = payload.status();
        maxMembers = payload.maxMembers();
        MEMBERS.clear();
        MESSAGES.clear();
        REQUESTS.clear();
        TEAMS.clear();
        if (hasTeam) {
            teamName = payload.teamName();
            teamColor = payload.teamColor();
            teamOpen = payload.teamOpen();
            isOwner = payload.isOwner();
            for (TeamDataPayload.MemberEntry entry : payload.members()) {
                MEMBERS.add(new Member(entry.name(), entry.id(), entry.owner(), entry.online(),
                        entry.playtimeMillis(), entry.jumps()));
            }
            for (TeamDataPayload.ChatEntry entry : payload.messages()) {
                MESSAGES.add(new Message(entry.name(), entry.id(), entry.owner(), entry.text()));
            }
            for (TeamDataPayload.RequestEntry entry : payload.requests()) {
                REQUESTS.add(new Request(entry.name(), entry.id()));
            }
        } else {
            teamName = "";
            teamColor = 0;
            teamOpen = false;
            isOwner = false;
            for (TeamDataPayload.TeamEntry entry : payload.teams()) {
                TEAMS.add(new TeamInfo(entry.id(), entry.name(), entry.color(), entry.open(), entry.members()));
            }
        }
    }

    public static void addMessage(String name, UUID id, boolean owner, String text) {
        MESSAGES.add(new Message(name, id, owner, text));
        if (MESSAGES.size() > TeamMessages.MAX_MESSAGES_PER_TEAM) {
            MESSAGES.remove(0);
        }
    }
}
