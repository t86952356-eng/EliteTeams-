package com.elitaha.eliteteams.network;

import com.elitaha.eliteteams.EliteTeams;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client payload that tells the client to open the EliteTeams screen.
 * The panel value selects which screen panel is shown first.
 */
public record OpenTeamScreenPayload(int panel) implements CustomPacketPayload {
    public static final int PANEL_MAIN = 0;
    public static final int PANEL_CREATE = 1;

    public static final Type<OpenTeamScreenPayload> TYPE =
            new Type<>(EliteTeams.id("open_team_screen"));

    public static final StreamCodec<ByteBuf, OpenTeamScreenPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenTeamScreenPayload decode(ByteBuf buffer) {
            return new OpenTeamScreenPayload(buffer.readByte());
        }

        @Override
        public void encode(ByteBuf buffer, OpenTeamScreenPayload payload) {
            buffer.writeByte(payload.panel());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
