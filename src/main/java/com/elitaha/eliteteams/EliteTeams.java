package com.elitaha.eliteteams;

import com.elitaha.eliteteams.command.EliteTeamsCommand;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.network.TeamChatPayload;
import com.elitaha.eliteteams.network.TeamDataPayload;
import com.elitaha.eliteteams.team.EliteTeamsConfig;
import com.elitaha.eliteteams.team.PlayerStatsManager;
import com.elitaha.eliteteams.team.Team;
import com.elitaha.eliteteams.team.TeamActions;
import com.elitaha.eliteteams.team.TeamManager;
import com.elitaha.eliteteams.team.TeamMessages;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.List;
import java.util.function.Supplier;

@Mod(EliteTeams.MOD_ID)
public class EliteTeams {
    public static final String MOD_ID = "eliteteams";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final long STATS_SAVE_INTERVAL_TICKS = 600L; // 30 seconds

    private static TeamManager teamManager;
    private static TeamMessages teamMessages;
    private static PlayerStatsManager playerStats;
    private static MinecraftServer server;
    private static long statSaveCounter;

    // The soft UI chime of the mod's menus (see client/gui/UiSounds)
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
    public static final Supplier<SoundEvent> UI_MENU_SOUND = SOUND_EVENTS.register("ui_menu",
            () -> SoundEvent.createVariableRangeEvent(id("ui_menu")));

    // The experimental preview collection of the personal profile: nine
    // extra candidate menu sounds the player can audition to pick the
    // final one (see client/gui/UiSounds - the whole list is temporary)
    public static final List<Supplier<SoundEvent>> UI_PREVIEW_SOUNDS = List.of(
            SOUND_EVENTS.register("ui_s01_pop", () -> SoundEvent.createVariableRangeEvent(id("ui_s01_pop"))),
            SOUND_EVENTS.register("ui_s02_wood", () -> SoundEvent.createVariableRangeEvent(id("ui_s02_wood"))),
            SOUND_EVENTS.register("ui_s03_bubble", () -> SoundEvent.createVariableRangeEvent(id("ui_s03_bubble"))),
            SOUND_EVENTS.register("ui_s04_bell", () -> SoundEvent.createVariableRangeEvent(id("ui_s04_bell"))),
            SOUND_EVENTS.register("ui_s05_down", () -> SoundEvent.createVariableRangeEvent(id("ui_s05_down"))),
            SOUND_EVENTS.register("ui_s06_arp", () -> SoundEvent.createVariableRangeEvent(id("ui_s06_arp"))),
            SOUND_EVENTS.register("ui_s07_tick", () -> SoundEvent.createVariableRangeEvent(id("ui_s07_tick"))),
            SOUND_EVENTS.register("ui_s08_glass", () -> SoundEvent.createVariableRangeEvent(id("ui_s08_glass"))),
            SOUND_EVENTS.register("ui_s09_swipe", () -> SoundEvent.createVariableRangeEvent(id("ui_s09_swipe"))));

    public EliteTeams(IEventBus modEventBus) {
        modEventBus.addListener(this::registerPayloads);
        SOUND_EVENTS.register(modEventBus);

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> EliteTeamsCommand.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> onServerStarted(event));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> onServerStopping(event));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> onPlayerLoggedIn(event));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> onPlayerLoggedOut(event));
        NeoForge.EVENT_BUS.addListener((LivingEvent.LivingJumpEvent event) -> onPlayerJump(event));
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent event) -> onPlayerDeath(event));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> onServerTick(event));
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent event) -> onIncomingDamage(event));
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

    public static TeamMessages getTeamMessages() {
        return teamMessages;
    }

    public static PlayerStatsManager getPlayerStats() {
        return playerStats;
    }

    public static MinecraftServer getServer() {
        return server;
    }

    private static void onServerStarted(ServerStartedEvent event) {
        server = event.getServer();
        EliteTeamsConfig.loadOrCreate(FMLPaths.CONFIGDIR.get());
        java.nio.file.Path dataFolder = event.getServer().getWorldPath(LevelResource.ROOT).resolve("eliteteams");
        teamMessages = new TeamMessages(dataFolder.resolve("teams_messages.json"));
        teamMessages.load();
        teamManager = new TeamManager(dataFolder.resolve("teams.json"));
        teamManager.load(teamMessages);
        playerStats = new PlayerStatsManager(dataFolder.resolve("player_stats.json"));
        playerStats.load();
        statSaveCounter = 0L;
        LOGGER.info("Loaded {} teams (member limit {})", teamManager.getTeamCount(),
                EliteTeamsConfig.maxTeamMembers());
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        if (playerStats != null) {
            playerStats.onServerStop();
            playerStats = null;
        }
        if (teamManager != null) {
            teamManager.save();
            teamManager = null;
        }
        if (teamMessages != null) {
            teamMessages.save();
            teamMessages = null;
        }
        server = null;
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // Static session tracking: always recorded first, even when
            // this fires before the server-started hook created the
            // managers (single-player world reloads).
            PlayerStatsManager.onLogin(player.getUUID(), player.getGameProfile().getName());
            if (teamManager != null) {
                teamManager.updatePlayerName(player);
                // Refresh the team screens of the other online members so
                // presence dots and live stats update immediately, and the
                // team conversation notes the member coming online.
                Team team = teamManager.getTeamOf(player.getUUID());
                if (team != null) {
                    TeamActions.addSystemMessage(team,
                            player.getGameProfile().getName() + " is now online.", -1, false);
                    TeamActions.broadcastTeamSnapshot(team, player.getUUID(), "", TeamDataPayload.OPEN_NONE);
                }
            }
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerStatsManager.onLogout(player.getUUID());
            // Refresh the team screens of the remaining online members.
            if (teamManager != null) {
                Team team = teamManager.getTeamOf(player.getUUID());
                if (team != null) {
                    TeamActions.broadcastTeamSnapshot(team, player.getUUID(), "", TeamDataPayload.OPEN_NONE);
                }
            }
        }
    }

    private static void onPlayerJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide) {
            PlayerStatsManager.addJump(player.getUUID(), player.getGameProfile().getName());
        }
    }

    /**
     * The lifetime death counter: it belongs to the player alone and is
     * never reset, no matter which team they are in (or none).
     */
    private static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide) {
            PlayerStatsManager.addDeath(player.getUUID(), player.getGameProfile().getName());
        }
    }

    /**
     * Friendly-fire protection: when a team has PVP disabled, members
     * of the same team cannot hurt each other (melee or projectiles).
     */
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (teamManager == null || event.getEntity().level().isClientSide) {
            return;
        }
        if (!(event.getEntity() instanceof Player target)) {
            return;
        }
        Player attacker = resolveAttacker(event.getSource().getDirectEntity());
        if (attacker == null || attacker == target) {
            return;
        }
        Team attackerTeam = teamManager.getTeamOf(attacker.getUUID());
        if (attackerTeam == null || !attackerTeam.isDisablePvp()) {
            return;
        }
        if (attackerTeam.isMember(target.getUUID())) {
            event.setCanceled(true);
        }
    }

    /**
     * The player behind the damage source (direct melee or projectile).
     */
    private static Player resolveAttacker(Entity direct) {
        if (direct instanceof Player player) {
            return player;
        }
        if (direct instanceof Projectile projectile && projectile.getOwner() instanceof Player owner) {
            return owner;
        }
        return null;
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (playerStats == null) {
            return;
        }
        // Lightweight periodic save of lifetime stats (playtime, jumps).
        if (++statSaveCounter >= STATS_SAVE_INTERVAL_TICKS) {
            statSaveCounter = 0L;
            playerStats.save();
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
