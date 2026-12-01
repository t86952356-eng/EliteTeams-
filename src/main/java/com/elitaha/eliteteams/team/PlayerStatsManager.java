package com.elitaha.eliteteams.team;

import com.elitaha.eliteteams.EliteTeams;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lightweight lifetime player statistics: total hours played on the
 * server, the total number of jumps and the total number of deaths.
 * Kept in memory while the server runs and saved to
 * world/eliteteams/player_stats.json.
 *
 * The death counter is a lifetime value by design: it is keyed by the
 * player's uuid alone, completely independent of teams, so joining,
 * leaving or switching teams never touches it - it is never reset.
 *
 * Session tracking is intentionally independent of the manager
 * lifecycle: the session start of every login is kept in a static map,
 * so it survives even when the manager instance is (re)created - for
 * example when a single-player world fires the login before the
 * server-started hook, or when events are missed. The live session is
 * folded into the stored total on every save, so the file on disk
 * always holds the accumulated lifetime totals; combined with the
 * frequent periodic saves, leaving or crashing can no longer lose or
 * reset anyone's playtime.
 */
public class PlayerStatsManager {
    private final Path storageFile;
    private final Map<UUID, Entry> stats = new HashMap<>();
    private boolean dirty;

    // Logins of the current server run, keyed by player id. Static so a
    // manager recreation (world reload) never loses a session.
    private record Login(String name, long start) {
    }

    private static final Map<UUID, Login> SESSIONS = new HashMap<>();

    /**
     * One player's accumulated stats.
     */
    public record Entry(String name, long playtimeMillis, long jumps, long deaths) {
    }

    public PlayerStatsManager(Path storageFile) {
        this.storageFile = storageFile;
    }

    public void load() {
        stats.clear();
        if (!Files.exists(storageFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(storageFile, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("players")) {
                for (JsonElement element : root.getAsJsonArray("players")) {
                    JsonObject entry = element.getAsJsonObject();
                    UUID id = UUID.fromString(entry.get("uuid").getAsString());
                    stats.put(id, new Entry(
                            entry.has("name") ? entry.get("name").getAsString() : "Unknown",
                            entry.has("playtimeMillis") ? entry.get("playtimeMillis").getAsLong() : 0L,
                            entry.has("jumps") ? entry.get("jumps").getAsLong() : 0L,
                            entry.has("deaths") ? entry.get("deaths").getAsLong() : 0L
                    ));
                }
            }
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load player stats from {}", storageFile, exception);
        }
        // Players that already logged in before this load (single-player
        // world reloads) get their entries now, with their live sessions
        // still counted from the original login time.
        for (Map.Entry<UUID, Login> session : SESSIONS.entrySet()) {
            ensureEntry(session.getKey(), session.getValue().name());
        }
    }

    /**
     * Records a login session start. Safe to call before load(); the
     * session map is independent of the stored entries.
     */
    public static void onLogin(UUID playerId, String playerName) {
        SESSIONS.put(playerId, new Login(playerName, System.currentTimeMillis()));
        PlayerStatsManager manager = EliteTeams.getPlayerStats();
        if (manager != null) {
            manager.ensureEntry(playerId, playerName);
        }
    }

    private void ensureEntry(UUID playerId, String playerName) {
        Entry existing = stats.get(playerId);
        if (existing == null) {
            stats.put(playerId, new Entry(playerName, 0L, 0L, 0L));
            dirty = true;
        } else if (!existing.name().equals(playerName)) {
            stats.put(playerId, new Entry(playerName, existing.playtimeMillis(),
                    existing.jumps(), existing.deaths()));
            dirty = true;
        }
    }

    /**
     * Folds the live session into the stored total and stops the
     * session. Safe to call even when no entry or session exists.
     */
    public static void onLogout(UUID playerId) {
        PlayerStatsManager manager = EliteTeams.getPlayerStats();
        Login login = SESSIONS.remove(playerId);
        if (manager == null) {
            return;
        }
        if (login != null) {
            long session = Math.max(0L, System.currentTimeMillis() - login.start());
            Entry entry = manager.stats.get(playerId);
            if (entry == null) {
                manager.stats.put(playerId, new Entry(login.name(), session, 0L, 0L));
            } else {
                manager.stats.put(playerId, new Entry(entry.name(),
                        entry.playtimeMillis() + session, entry.jumps(), entry.deaths()));
            }
            manager.dirty = true;
        }
        manager.saveIfDirty();
    }

    /**
     * Adds one jump to the player's lifetime counter, creating the
     * entry when needed so no jump is ever silently dropped.
     */
    public static void addJump(UUID playerId, String playerName) {
        PlayerStatsManager manager = EliteTeams.getPlayerStats();
        if (manager == null) {
            return;
        }
        Entry entry = manager.stats.get(playerId);
        if (entry == null) {
            Login login = SESSIONS.get(playerId);
            String name = login != null && login.name() != null
                    ? login.name() : (playerName == null ? "Unknown" : playerName);
            manager.stats.put(playerId, new Entry(name, 0L, 1L, 0L));
        } else {
            manager.stats.put(playerId, new Entry(entry.name(), entry.playtimeMillis(),
                    entry.jumps() + 1L, entry.deaths()));
        }
        manager.dirty = true;
    }

    /**
     * Adds one death to the player's lifetime counter, creating the
     * entry when needed. The death counter is global: it belongs to the
     * player, not to any team, and is never reset.
     */
    public static void addDeath(UUID playerId, String playerName) {
        PlayerStatsManager manager = EliteTeams.getPlayerStats();
        if (manager == null) {
            return;
        }
        Entry entry = manager.stats.get(playerId);
        if (entry == null) {
            Login login = SESSIONS.get(playerId);
            String name = login != null && login.name() != null
                    ? login.name() : (playerName == null ? "Unknown" : playerName);
            manager.stats.put(playerId, new Entry(name, 0L, 0L, 1L));
        } else {
            manager.stats.put(playerId, new Entry(entry.name(), entry.playtimeMillis(),
                    entry.jumps(), entry.deaths() + 1L));
        }
        manager.dirty = true;
    }

    /**
     * Total lifetime playtime including the current live session.
     */
    public long getPlaytimeMillis(UUID playerId) {
        Entry entry = stats.get(playerId);
        long stored = entry == null ? 0L : entry.playtimeMillis();
        Login login = SESSIONS.get(playerId);
        long session = login == null ? 0L : Math.max(0L, System.currentTimeMillis() - login.start());
        return stored + session;
    }

    public long getJumps(UUID playerId) {
        Entry entry = stats.get(playerId);
        return entry == null ? 0L : entry.jumps();
    }

    /**
     * The player's lifetime death count (never resets, team-independent).
     */
    public long getDeaths(UUID playerId) {
        Entry entry = stats.get(playerId);
        return entry == null ? 0L : entry.deaths();
    }

    /**
     * The member with the most playtime out of the given candidates, or
     * null when the list is empty. Used for team ownership transfer.
     */
    public UUID findMostActive(Iterable<UUID> candidates) {
        UUID best = null;
        long bestTime = -1L;
        for (UUID candidate : candidates) {
            long time = getPlaytimeMillis(candidate);
            if (time > bestTime) {
                bestTime = time;
                best = candidate;
            }
        }
        return best;
    }

    public void saveIfDirty() {
        if (dirty) {
            save();
        }
    }

    /**
     * Folds every live session into the stored totals (so the file
     * always holds the accumulated lifetime values) and writes the
     * file. Sessions keep running from the new fold point.
     */
    public void save() {
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Login> session : SESSIONS.entrySet()) {
            UUID id = session.getKey();
            Login login = session.getValue();
            long sessionTime = Math.max(0L, now - login.start());
            Entry entry = stats.get(id);
            if (entry == null) {
                stats.put(id, new Entry(login.name(), sessionTime, 0L, 0L));
            } else {
                stats.put(id, new Entry(entry.name(),
                        entry.playtimeMillis() + sessionTime, entry.jumps(), entry.deaths()));
            }
            session.setValue(new Login(login.name(), now));
        }
        try {
            if (storageFile.getParent() != null) {
                Files.createDirectories(storageFile.getParent());
            }
            JsonObject root = new JsonObject();
            JsonArray players = new JsonArray();
            for (Map.Entry<UUID, Entry> stat : stats.entrySet()) {
                JsonObject entry = new JsonObject();
                entry.addProperty("uuid", stat.getKey().toString());
                entry.addProperty("name", stat.getValue().name());
                entry.addProperty("playtimeMillis", stat.getValue().playtimeMillis());
                entry.addProperty("jumps", stat.getValue().jumps());
                entry.addProperty("deaths", stat.getValue().deaths());
                players.add(entry);
            }
            root.add("players", players);
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            Files.write(storageFile, gson.toJson(root).getBytes(StandardCharsets.UTF_8));
            dirty = false;
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to save player stats to {}", storageFile, exception);
        }
    }

    /**
     * Called when the server stops: folds and saves, then forgets every
     * session of this server run.
     */
    public void onServerStop() {
        save();
        SESSIONS.clear();
    }
}
