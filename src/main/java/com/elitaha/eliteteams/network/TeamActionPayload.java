package com.elitaha.eliteteams.network;

import com.elitaha.eliteteams.EliteTeams;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/**
 * Client-to-server payload carrying a GUI action from an EliteTeams screen.
 * One generic envelope keeps the protocol small and easy to extend.
 */
public record TeamActionPayload(String action, String s1, String s2, int i1, boolean b1,
                                boolean b2, boolean b3)
        implements CustomPacketPayload {

    public static final String ACTION_MENU = "menu";
    public static final String ACTION_JOIN_LIST = "join_list";
    public static final String ACTION_CREATE = "create";
    public static final String ACTION_JOIN_PUBLIC = "join_public";
    public static final String ACTION_REQUEST = "request";
    public static final String ACTION_CHAT = "chat";
    public static final String ACTION_ACCEPT = "accept";
    public static final String ACTION_REJECT = "reject";
    public static final String ACTION_LEAVE = "leave";
    public static final String ACTION_UPDATE = "update";
    public static final String ACTION_INVITE = "invite";
    public static final String ACTION_KICK = "kick";
    public static final String ACTION_MUTE = "mute";
    public static final String ACTION_SET_RANK = "set_rank";
    public static final String ACTION_SET_PERMS = "set_perms";
    public static final String ACTION_SET_RANK_ICON = "set_rank_icon";

    public static final TeamActionPayload menu() {
        return new TeamActionPayload(ACTION_MENU, "", "", 0, false, false, false);
    }

    public static final TeamActionPayload joinList() {
        return new TeamActionPayload(ACTION_JOIN_LIST, "", "", 0, false, false, false);
    }

    public static final TeamActionPayload create(String name, int colorIndex, boolean open,
                                                   boolean disablePvp, boolean lockRequests) {
        return new TeamActionPayload(ACTION_CREATE, name, "", colorIndex, open, disablePvp, lockRequests);
    }

    public static final TeamActionPayload joinPublic(UUID teamId) {
        return new TeamActionPayload(ACTION_JOIN_PUBLIC, teamId.toString(), "", 0, false, false, false);
    }

    public static final TeamActionPayload request(UUID teamId) {
        return new TeamActionPayload(ACTION_REQUEST, teamId.toString(), "", 0, false, false, false);
    }

    public static final TeamActionPayload chat(String message, long replyToId) {
        return new TeamActionPayload(ACTION_CHAT, message,
                replyToId > 0L ? String.valueOf(replyToId) : "", 0, false, false, false);
    }

    public static final TeamActionPayload kick(UUID playerId) {
        return new TeamActionPayload(ACTION_KICK, playerId.toString(), "", 0, false, false, false);
    }

    public static final TeamActionPayload mute(UUID playerId, boolean mute) {
        return new TeamActionPayload(ACTION_MUTE, playerId.toString(), "", 0, mute, false, false);
    }

    public static final TeamActionPayload setRank(UUID playerId, int rankId) {
        return new TeamActionPayload(ACTION_SET_RANK, playerId.toString(), "", rankId, false, false, false);
    }

    /**
     * The full permission bitmask of a member (see MemberRole).
     */
    public static final TeamActionPayload setPerms(UUID playerId, int mask) {
        return new TeamActionPayload(ACTION_SET_PERMS, playerId.toString(), "", mask, false, false, false);
    }

    /**
     * Whether the member's rank shows its rank item icon.
     */
    public static final TeamActionPayload setRankIcon(UUID playerId, boolean show) {
        return new TeamActionPayload(ACTION_SET_RANK_ICON, playerId.toString(), "", 0, show, false, false);
    }

    public static final TeamActionPayload accept(UUID playerId) {
        return new TeamActionPayload(ACTION_ACCEPT, playerId.toString(), "", 0, false, false, false);
    }

    public static final TeamActionPayload reject(UUID playerId) {
        return new TeamActionPayload(ACTION_REJECT, playerId.toString(), "", 0, false, false, false);
    }

    public static final TeamActionPayload leave() {
        return new TeamActionPayload(ACTION_LEAVE, "", "", 0, false, false, false);
    }

    public static final TeamActionPayload update(String name, int colorIndex, boolean open,
                                                  boolean disablePvp, boolean lockRequests) {
        return new TeamActionPayload(ACTION_UPDATE, name, "", colorIndex, open, disablePvp, lockRequests);
    }

    public static final TeamActionPayload invite(UUID playerId) {
        return new TeamActionPayload(ACTION_INVITE, playerId.toString(), "", 0, false, false, false);
    }

    public static final Type<TeamActionPayload> TYPE =
            new Type<>(EliteTeams.id("team_action"));

    public static final StreamCodec<ByteBuf, TeamActionPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public TeamActionPayload decode(ByteBuf buffer) {
            return new TeamActionPayload(
                    readSmallUtf(buffer),
                    readSmallUtf(buffer),
                    readSmallUtf(buffer),
                    readVarInt(buffer),
                    buffer.readBoolean(),
                    buffer.readBoolean(),
                    buffer.readBoolean()
            );
        }

        @Override
        public void encode(ByteBuf buffer, TeamActionPayload payload) {
            writeSmallUtf(buffer, payload.action);
            writeSmallUtf(buffer, payload.s1);
            writeSmallUtf(buffer, payload.s2);
            writeVarInt(buffer, payload.i1);
            buffer.writeBoolean(payload.b1);
            buffer.writeBoolean(payload.b2);
            buffer.writeBoolean(payload.b3);
        }
    };

    static String readSmallUtf(ByteBuf buffer) {
        int length = readVarInt(buffer);
        byte[] bytes = new byte[length];
        buffer.readBytes(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    static void writeSmallUtf(ByteBuf buffer, String value) {
        byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        writeVarInt(buffer, bytes.length);
        buffer.writeBytes(bytes);
    }

    /**
     * Minecraft-compatible VarInt encoding written on a raw ByteBuf.
     */
    static void writeVarInt(ByteBuf buffer, int value) {
        while ((value & -128) != 0) {
            buffer.writeByte(value & 127 | 128);
            value >>>= 7;
        }
        buffer.writeByte(value);
    }

    static int readVarInt(ByteBuf buffer) {
        int value = 0;
        int position = 0;
        byte currentByte;
        do {
            currentByte = buffer.readByte();
            value |= (currentByte & 127) << position;
            if ((currentByte & 128) == 0) {
                return value;
            }
            position += 7;
            if (position >= 35) {
                throw new RuntimeException("VarInt too big");
            }
        } while (true);
    }

    static void writeUuid(ByteBuf buffer, UUID uuid) {
        buffer.writeLong(uuid.getMostSignificantBits());
        buffer.writeLong(uuid.getLeastSignificantBits());
    }

    static UUID readUuid(ByteBuf buffer) {
        return new UUID(buffer.readLong(), buffer.readLong());
    }

    /**
     * Minecraft-compatible VarLong encoding written on a raw ByteBuf.
     */
    static void writeVarLong(ByteBuf buffer, long value) {
        while ((value & -128L) != 0L) {
            buffer.writeByte((int) (value & 127L) | 128);
            value >>>= 7;
        }
        buffer.writeByte((int) value);
    }

    static long readVarLong(ByteBuf buffer) {
        long value = 0L;
        int position = 0;
        byte currentByte;
        do {
            currentByte = buffer.readByte();
            value |= (long) (currentByte & 127) << position;
            if ((currentByte & 128) == 0) {
                return value;
            }
            position += 7;
            if (position >= 70) {
                throw new RuntimeException("VarLong too big");
            }
        } while (true);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
