package com.elitaha.eliteteams;

import com.elitaha.eliteteams.command.EliteTeamsCommand;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.network.TeamChatPayload;
import com.elitaha.eliteteams.network.TeamDataPayload;
import com.elitaha.eliteteams.team.TeamActions;
import com.elitaha.eliteteams.team.TeamManager;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod(EliteTeams.MOD_ID)
public class EliteTeams {
    public static final String MOD_ID = "eliteteams";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static TeamManager teamManager;
    private static MinecraftServer server;

    public EliteTeams(IEventBus modEventBus) {
        modEventBus.addListener(this::registerPayloads);

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> EliteTeamsCommand.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> onServerStarted(event));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> onServerStopping(event));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> onPlayerLoggedIn(event));
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(TeamActionPayload.TYPE, TeamActionPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        TeamActions.handleAction(player, payload);
                    }
                }));
        registrar.playToClient(TeamDataPayload.TYPE, TeamDataPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.elitaha.eliteteams.client.ClientPayloadHandlers.handleTeamData(payload)));
        registrar.playToClient(TeamChatPayload.TYPE, TeamChatPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.elitaha.eliteteams.client.ClientPayloadHandlers.handleTeamChat(payload)));
    }

    public static TeamManager getTeamManager() {
        return teamManager;
    }

    public static MinecraftServer getServer() {
        return server;
    }

    private static void onServerStarted(ServerStartedEvent event) {
        server = event.getServer();
        teamManager = new TeamManager(event.getServer().getWorldPath(LevelResource.ROOT).resolve("eliteteams").resolve("teams.json"));
        teamManager.load();
        LOGGER.info("Loaded {} teams", teamManager.getTeamCount());
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        if (teamManager != null) {
            teamManager.save();
            teamManager = null;
        }
        server = null;
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (teamManager != null && event.getEntity() instanceof ServerPlayer player) {
            teamManager.updatePlayerName(player);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
