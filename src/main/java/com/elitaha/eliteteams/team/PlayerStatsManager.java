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
 * server and the total number of jumps. Kept in memory while the server
 * runs and saved to world/eliteteams/player_stats.json on logout, team
 * activity and server shutdown.
 *
 * Playtime is measured per session: on login the session start is
 * recorded, on demand the live session is added to the stored total, and
 * on logout or shutdown the session is folded into the stored total.
 */
public class PlayerStatsManager {
    private static final long MILLIS_PER_HOUR = 3600000L;

    private final Path storageFile;
    private final Map<UUID, Entry> stats = new HashMap<>();
    private final Map<UUID, Long> sessionStarts = new HashMap<>();
    private boolean dirty;

    /**
     * One player's accumulated stats.
     */
    public record Entry(String name, long playtimeMillis, long jumps) {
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
                            entry.has("jumps") ? entry.get("jumps").getAsLong() : 0L
                    ));
                }
            }
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load player stats from {}", storageFile, exception);
        }
    }

    public void onLogin(UUID playerId, String playerName) {
        sessionStarts.put(playerId, System.currentTimeMillis());
        Entry existing = stats.get(playerId);
        if (existing == null) {
            stats.put(playerId, new Entry(playerName, 0L, 0L));
            dirty = true;
        } else if (!existing.name().equals(playerName)) {
            stats.put(playerId, new Entry(playerName, existing.playtimeMillis(), existing.jumps()));
            dirty = true;
        }
    }

    public void onLogout(UUID playerId) {
        Long start = sessionStarts.remove(playerId);
        if (start != null) {
            Entry entry = stats.get(playerId);
            if (entry != null) {
                stats.put(playerId, new Entry(entry.name(),
                        entry.playtimeMillis() + (System.currentTimeMillis() - start), entry.jumps()));
                dirty = true;
            }
        }
        saveIfDirty();
    }

    public void onServerStop() {
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Long> session : sessionStarts.entrySet()) {
            Entry entry = stats.get(session.getKey());
            if (entry != null) {
                stats.put(session.getKey(), new Entry(entry.name(),
                        entry.playtimeMillis() + (now - session.getValue()), entry.jumps()));
            }
        }
        sessionStarts.clear();
        save();
    }

    /**
     * Adds one jump to the player's lifetime counter.
     */
    public void addJump(UUID playerId) {
        Entry entry = stats.get(playerId);
        if (entry != null) {
            stats.put(playerId, new Entry(entry.name(), entry.playtimeMillis(), entry.jumps() + 1L));
            dirty = true;
        }
    }

    /**
     * Total lifetime playtime including the current live session.
     */
    public long getPlaytimeMillis(UUID playerId) {
        Entry entry = stats.get(playerId);
        if (entry == null) {
            return 0L;
        }
        Long start = sessionStarts.get(playerId);
        long session = start == null ? 0L : Math.max(0L, System.currentTimeMillis() - start);
        return entry.playtimeMillis() + session;
    }

    public long getJumps(UUID playerId) {
        Entry entry = stats.get(playerId);
        return entry == null ? 0L : entry.jumps();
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

    public void save() {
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
}
