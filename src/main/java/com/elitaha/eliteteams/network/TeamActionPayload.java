package com.elitaha.eliteteams.network;

import com.elitaha.eliteteams.EliteTeams;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client-to-server payload carrying a GUI action from an EliteTeams screen.
 * One generic envelope keeps the protocol small and easy to extend.
 */
public record TeamActionPayload(String action, String s1, String s2, int i1, boolean b1)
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

    public static final TeamActionPayload menu() {
        return new TeamActionPayload(ACTION_MENU, "", "", 0, false);
    }

    public static final TeamActionPayload joinList() {
        return new TeamActionPayload(ACTION_JOIN_LIST, "", "", 0, false);
    }

    public static final TeamActionPayload create(String name, int colorIndex, boolean open) {
        return new TeamActionPayload(ACTION_CREATE, name, "", colorIndex, open);
    }

    public static final TeamActionPayload joinPublic(UUID teamId) {
        return new TeamActionPayload(ACTION_JOIN_PUBLIC, teamId.toString(), "", 0, false);
    }

    public static final TeamActionPayload request(UUID teamId) {
        return new TeamActionPayload(ACTION_REQUEST, teamId.toString(), "", 0, false);
    }

    public static final TeamActionPayload chat(String message) {
        return new TeamActionPayload(ACTION_CHAT, message, "", 0, false);
    }

    public static final TeamActionPayload accept(UUID playerId) {
        return new TeamActionPayload(ACTION_ACCEPT, playerId.toString(), "", 0, false);
    }

    public static final TeamActionPayload reject(UUID playerId) {
        return new TeamActionPayload(ACTION_REJECT, playerId.toString(), "", 0, false);
    }

    public static final TeamActionPayload leave() {
        return new TeamActionPayload(ACTION_LEAVE, "", "", 0, false);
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
                    buffer.readVarInt(),
                    buffer.readBoolean()
            );
        }

        @Override
        public void encode(ByteBuf buffer, TeamActionPayload payload) {
            writeSmallUtf(buffer, payload.action);
            writeSmallUtf(buffer, payload.s1);
            writeSmallUtf(buffer, payload.s2);
            buffer.writeVarInt(payload.i1);
            buffer.writeBoolean(payload.b1);
        }
    };

    static String readSmallUtf(ByteBuf buffer) {
        return buffer.readUtf(512);
    }

    static void writeSmallUtf(ByteBuf buffer, String value) {
        buffer.writeUtf(value, 512);
    }

    static void writeUuid(ByteBuf buffer, java.util.UUID uuid) {
        buffer.writeLong(uuid.getMostSignificantBits());
        buffer.writeLong(uuid.getLeastSignificantBits());
    }

    static java.util.UUID readUuid(ByteBuf buffer) {
        return new java.util.UUID(buffer.readLong(), buffer.readLong());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
