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
 *
 * System messages (join / leave / kick / online / level announcements)
 * travel the same way flagged as system: they have no player profile, the
 * label "System" is drawn above them and an optional level index that
 * renders the unlocked activity level with its color and item icon.
 * Member messages carry the sender's rank (its enum ordinal, -1 marks
 * legacy entries without one) and an optional reply reference (the id,
 * author and preview of the message being answered).
 */
public record TeamChatPayload(long messageId, String senderName, UUID senderId, boolean owner,
                              int rankId, String text, boolean system, int levelIndex,
                              long replyToId, String replyToName, String replyPreview)
        implements CustomPacketPayload {

    public static final Type<TeamChatPayload> TYPE =
            new Type<>(EliteTeams.id("team_chat"));

    public static final StreamCodec<ByteBuf, TeamChatPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public TeamChatPayload decode(ByteBuf buffer) {
            return new TeamChatPayload(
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
                    TeamActionPayload.readSmallUtf(buffer));
        }

        @Override
        public void encode(ByteBuf buffer, TeamChatPayload payload) {
            TeamActionPayload.writeVarLong(buffer, payload.messageId);
            TeamActionPayload.writeSmallUtf(buffer, payload.senderName);
            TeamActionPayload.writeUuid(buffer, payload.senderId);
            buffer.writeBoolean(payload.owner);
            TeamActionPayload.writeVarInt(buffer, payload.rankId);
            TeamActionPayload.writeSmallUtf(buffer, payload.text);
            buffer.writeBoolean(payload.system);
            TeamActionPayload.writeVarInt(buffer, payload.levelIndex);
            TeamActionPayload.writeVarLong(buffer, payload.replyToId);
            TeamActionPayload.writeSmallUtf(buffer, payload.replyToName);
            TeamActionPayload.writeSmallUtf(buffer, payload.replyPreview);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
