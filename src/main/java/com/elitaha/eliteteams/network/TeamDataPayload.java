package com.elitaha.eliteteams.network;

import com.elitaha.eliteteams.EliteTeams;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Server-to-client snapshot of everything an EliteTeams screen needs:
 * either the full data of the player's team (members with lifetime stats,
 * chat history, join requests for the owner) or the list of all existing
 * teams for players who are not in a team yet. Always carries the
 * player's own lifetime stats (playtime and jumps, even without a team),
 * a status message, the configured member limit and the screen to open.
 */
public record TeamDataPayload(
        int openScreen,
        String status,
        int maxMembers,
        boolean allowTeamCreation,
        boolean hasTeam,
        long selfPlaytimeMillis,
        long selfJumps,
        String teamName,
        int teamColor,
        boolean teamOpen,
        boolean isOwner,
        boolean disablePvp,
        boolean requestsLocked,
        List<MemberEntry> members,
        List<ChatEntry> messages,
        List<RequestEntry> requests,
        List<TeamEntry> teams
) implements CustomPacketPayload {

    public static final int OPEN_NONE = 0;
    public static final int OPEN_MAIN = 1;
    public static final int OPEN_CREATE = 2;
    public static final int OPEN_CHAT = 3;
    public static final int OPEN_JOIN = 4;

    public record MemberEntry(String name, UUID id, boolean owner, boolean online, boolean muted,
                              long playtimeMillis, long jumps, long deaths, int messages,
                              int rankId, boolean blockMessages, boolean canKick, boolean canMute,
                              boolean canSettings, boolean canAccept, boolean canInvite,
                              boolean showIcon) {
    }

    public record ChatEntry(long messageId, String name, UUID senderId, boolean owner, int rankId,
                            String text, boolean system, int levelIndex, long replyToId,
                            String replyToName, String replyPreview) {
    }

    public record RequestEntry(String name, UUID id) {
    }

    public record TeamEntry(UUID id, String name, int color, boolean open, int members, boolean locked) {
    }

    public static final Type<TeamDataPayload> TYPE =
            new Type<>(EliteTeams.id("team_data"));

    public static final StreamCodec<ByteBuf, TeamDataPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public TeamDataPayload decode(ByteBuf buffer) {
            int openScreen = TeamActionPayload.readVarInt(buffer);
            String status = TeamActionPayload.readSmallUtf(buffer);
            int maxMembers = TeamActionPayload.readVarInt(buffer);
            boolean allowTeamCreation = buffer.readBoolean();
            long selfPlaytimeMillis = buffer.readLong();
            long selfJumps = TeamActionPayload.readVarLong(buffer);
            boolean hasTeam = buffer.readBoolean();
            String teamName = "";
            int teamColor = 0;
            boolean teamOpen = false;
            boolean isOwner = false;
            boolean disablePvp = false;
            boolean requestsLocked = false;
            List<MemberEntry> members = List.of();
            List<ChatEntry> messages = List.of();
            List<RequestEntry> requests = List.of();
            List<TeamEntry> teams = List.of();
            if (hasTeam) {
                teamName = TeamActionPayload.readSmallUtf(buffer);
                teamColor = buffer.readInt();
                teamOpen = buffer.readBoolean();
                isOwner = buffer.readBoolean();
                disablePvp = buffer.readBoolean();
                requestsLocked = buffer.readBoolean();
                int memberCount = TeamActionPayload.readVarInt(buffer);
                List<MemberEntry> memberList = new ArrayList<>(memberCount);
                for (int i = 0; i < memberCount; i++) {
                    memberList.add(new MemberEntry(
                            TeamActionPayload.readSmallUtf(buffer),
                            TeamActionPayload.readUuid(buffer),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readLong(),
                            TeamActionPayload.readVarLong(buffer),
                            TeamActionPayload.readVarLong(buffer),
                            TeamActionPayload.readVarInt(buffer),
                            TeamActionPayload.readVarInt(buffer),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean()));
                }
                members = memberList;
                int messageCount = TeamActionPayload.readVarInt(buffer);
                List<ChatEntry> messageList = new ArrayList<>(messageCount);
                for (int i = 0; i < messageCount; i++) {
                    messageList.add(new ChatEntry(
                            TeamActionPayload.readVarLong(buffer),
                            TeamActionPayload.readSmallUtf(buffer),
                            TeamActionPayload.readUuid(buffer),
                            buffer.readBoolean(),
                            TeamActionPayload.readVarInt(buffer),
                            TeamActionPayload.readSmallUtf(buffer),
                            buffer.readBoolean(),
                            TeamActionPayload.readVarInt(buffer),
                            TeamActionPayload.readVarLong(buffer),
                            TeamActionPayload.readSmallUtf(buffer),
                            TeamActionPayload.readSmallUtf(buffer)));
                }
                messages = messageList;
                int requestCount = TeamActionPayload.readVarInt(buffer);
                List<RequestEntry> requestList = new ArrayList<>(requestCount);
                for (int i = 0; i < requestCount; i++) {
                    requestList.add(new RequestEntry(
                            TeamActionPayload.readSmallUtf(buffer),
                            TeamActionPayload.readUuid(buffer)));
                }
                requests = requestList;
            } else {
                int teamCount = TeamActionPayload.readVarInt(buffer);
                List<TeamEntry> teamList = new ArrayList<>(teamCount);
                for (int i = 0; i < teamCount; i++) {
                    teamList.add(new TeamEntry(
                            TeamActionPayload.readUuid(buffer),
                            TeamActionPayload.readSmallUtf(buffer),
                            buffer.readInt(),
                            buffer.readBoolean(),
                            TeamActionPayload.readVarInt(buffer),
                            buffer.readBoolean()));
                }
                teams = teamList;
            }
            return new TeamDataPayload(openScreen, status, maxMembers, allowTeamCreation, hasTeam,
                    selfPlaytimeMillis, selfJumps,
                    teamName, teamColor, teamOpen, isOwner, disablePvp, requestsLocked,
                    members, messages, requests, teams);
        }

        @Override
        public void encode(ByteBuf buffer, TeamDataPayload payload) {
            TeamActionPayload.writeVarInt(buffer, payload.openScreen);
            TeamActionPayload.writeSmallUtf(buffer, payload.status == null ? "" : payload.status);
            TeamActionPayload.writeVarInt(buffer, payload.maxMembers);
            buffer.writeBoolean(payload.allowTeamCreation);
            buffer.writeLong(payload.selfPlaytimeMillis);
            TeamActionPayload.writeVarLong(buffer, payload.selfJumps);
            buffer.writeBoolean(payload.hasTeam);
            if (payload.hasTeam) {
                TeamActionPayload.writeSmallUtf(buffer, payload.teamName);
                buffer.writeInt(payload.teamColor);
                buffer.writeBoolean(payload.teamOpen);
                buffer.writeBoolean(payload.isOwner);
                buffer.writeBoolean(payload.disablePvp);
                buffer.writeBoolean(payload.requestsLocked);
                TeamActionPayload.writeVarInt(buffer, payload.members.size());
                for (MemberEntry entry : payload.members) {
                    TeamActionPayload.writeSmallUtf(buffer, entry.name());
                    TeamActionPayload.writeUuid(buffer, entry.id());
                    buffer.writeBoolean(entry.owner());
                    buffer.writeBoolean(entry.online());
                    buffer.writeBoolean(entry.muted());
                    buffer.writeLong(entry.playtimeMillis());
                    TeamActionPayload.writeVarLong(buffer, entry.jumps());
                    TeamActionPayload.writeVarLong(buffer, Math.max(0L, entry.deaths()));
                    TeamActionPayload.writeVarInt(buffer, Math.max(0, entry.messages()));
                    TeamActionPayload.writeVarInt(buffer, entry.rankId());
                    buffer.writeBoolean(entry.blockMessages());
                    buffer.writeBoolean(entry.canKick());
                    buffer.writeBoolean(entry.canMute());
                    buffer.writeBoolean(entry.canSettings());
                    buffer.writeBoolean(entry.canAccept());
                    buffer.writeBoolean(entry.canInvite());
                    buffer.writeBoolean(entry.showIcon());
                }
                TeamActionPayload.writeVarInt(buffer, payload.messages.size());
                for (ChatEntry entry : payload.messages) {
                    TeamActionPayload.writeVarLong(buffer, entry.messageId());
                    TeamActionPayload.writeSmallUtf(buffer, entry.name());
                    TeamActionPayload.writeUuid(buffer, entry.senderId());
                    buffer.writeBoolean(entry.owner());
                    TeamActionPayload.writeVarInt(buffer, entry.rankId());
                    TeamActionPayload.writeSmallUtf(buffer, entry.text());
                    buffer.writeBoolean(entry.system());
                    TeamActionPayload.writeVarInt(buffer, entry.levelIndex());
                    TeamActionPayload.writeVarLong(buffer, entry.replyToId());
                    TeamActionPayload.writeSmallUtf(buffer, entry.replyToName());
                    TeamActionPayload.writeSmallUtf(buffer, entry.replyPreview());
                }
                TeamActionPayload.writeVarInt(buffer, payload.requests.size());
                for (RequestEntry entry : payload.requests) {
                    TeamActionPayload.writeSmallUtf(buffer, entry.name());
                    TeamActionPayload.writeUuid(buffer, entry.id());
                }
            } else {
                TeamActionPayload.writeVarInt(buffer, payload.teams.size());
                for (TeamEntry entry : payload.teams) {
                    TeamActionPayload.writeUuid(buffer, entry.id());
                    TeamActionPayload.writeSmallUtf(buffer, entry.name());
                    buffer.writeInt(entry.color());
                    buffer.writeBoolean(entry.open());
                    TeamActionPayload.writeVarInt(buffer, entry.members());
                    buffer.writeBoolean(entry.locked());
                }
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
