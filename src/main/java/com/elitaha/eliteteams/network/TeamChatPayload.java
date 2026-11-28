package com.elitaha.eliteteams.network;

import com.elitaha.eliteteams.EliteTeams;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/**
 * Server-to-client payload broadcast to all online team members when a new
 * team chat message is sent. The receiving screen appends it to the open
 * team conversation.
 */
public record TeamChatPayload(String senderName, UUID senderId, boolean owner, String text)
        implements CustomPacketPayload {

    public static final Type<TeamChatPayload> TYPE =
            new Type<>(EliteTeams.id("team_chat"));

    public static final StreamCodec<ByteBuf, TeamChatPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public TeamChatPayload decode(ByteBuf buffer) {
            return new TeamChatPayload(
                    TeamActionPayload.readSmallUtf(buffer),
                    TeamActionPayload.readUuid(buffer),
                    buffer.readBoolean(),
                    TeamActionPayload.readSmallUtf(buffer));
        }

        @Override
        public void encode(ByteBuf buffer, TeamChatPayload payload) {
            TeamActionPayload.writeSmallUtf(buffer, payload.senderName);
            TeamActionPayload.writeUuid(buffer, payload.senderId);
            buffer.writeBoolean(payload.owner);
            TeamActionPayload.writeSmallUtf(buffer, payload.text);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
