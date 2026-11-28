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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Dedicated storage for team group-chat messages, kept in its own file
 * (world/eliteteams/teams_messages.json) so teams.json stays clean and
 * small.
 *
 * Every stored message has a compact numeric id (instead of repeating the
 * full text structures inside teams.json), the sender's uuid, name and
 * rank at send time. Each team keeps at most MAX_MESSAGES_PER_TEAM newest
 * messages: when the limit is exceeded the oldest message is dropped and
 * replaced by the newer one.
 */
public class TeamMessages {
    public static final int MAX_MESSAGES_PER_TEAM = 50;

    /**
     * One stored chat message.
     */
    public record StoredMessage(long id, UUID senderId, String senderName,
                                 boolean owner, long time, String text) {
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path storageFile;
    private final Map<UUID, List<StoredMessage>> messagesByTeam = new HashMap<>();
    private final Map<UUID, Long> lastIdByTeam = new HashMap<>();

    public TeamMessages(Path storageFile) {
        this.storageFile = storageFile;
    }

    public List<StoredMessage> getMessages(UUID teamId) {
        return messagesByTeam.getOrDefault(teamId, List.of());
    }

    /**
     * Appends a message. When the team already holds the maximum number of
     * messages the oldest one is removed first.
     */
    public void add(UUID teamId, UUID senderId, String senderName, boolean owner, String text) {
        List<StoredMessage> list = messagesByTeam.computeIfAbsent(teamId, key -> new ArrayList<>());
        if (list.size() >= MAX_MESSAGES_PER_TEAM) {
            list.remove(0);
        }
        long id = lastIdByTeam.merge(teamId, 1L, Long::sum);
        list.add(new StoredMessage(id, senderId, senderName, owner, System.currentTimeMillis(), text));
    }

    /**
     * Removes every stored message of a disbanded team.
     */
    public void removeTeam(UUID teamId) {
        messagesByTeam.remove(teamId);
        lastIdByTeam.remove(teamId);
    }

    public void load() {
        messagesByTeam.clear();
        lastIdByTeam.clear();
        if (!Files.exists(storageFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(storageFile, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("teams")) {
                for (Map.Entry<String, JsonElement> teamEntry : root.getAsJsonObject("teams").entrySet()) {
                    UUID teamId = UUID.fromString(teamEntry.getKey());
                    JsonObject teamObject = teamEntry.getValue().getAsJsonObject();
                    List<StoredMessage> list = new ArrayList<>();
                    long maxId = 0L;
                    if (teamObject.has("messages")) {
                        for (JsonElement element : teamObject.getAsJsonArray("messages")) {
                            JsonObject message = element.getAsJsonObject();
                            long id = message.has("id") ? message.get("id").getAsLong() : ++maxId;
                            maxId = Math.max(maxId, id);
                            list.add(new StoredMessage(
                                    id,
                                    UUID.fromString(message.get("sender").getAsString()),
                                    message.has("name") ? message.get("name").getAsString() : "Unknown",
                                    message.has("owner") && message.get("owner").getAsBoolean(),
                                    message.has("time") ? message.get("time").getAsLong() : 0L,
                                    message.has("text") ? message.get("text").getAsString() : ""
                            ));
                        }
                    }
                    messagesByTeam.put(teamId, list);
                    lastIdByTeam.put(teamId, maxId);
                }
            }
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load team messages from {}", storageFile, exception);
        }
    }

    public void save() {
        try {
            if (storageFile.getParent() != null) {
                Files.createDirectories(storageFile.getParent());
            }
            JsonObject root = new JsonObject();
            JsonObject teams = new JsonObject();
            for (Map.Entry<UUID, List<StoredMessage>> teamEntry : messagesByTeam.entrySet()) {
                JsonObject teamObject = new JsonObject();
                teamObject.addProperty("lastId", lastIdByTeam.getOrDefault(teamEntry.getKey(), 0L));
                JsonArray array = new JsonArray();
                for (StoredMessage message : teamEntry.getValue()) {
                    JsonObject entry = new JsonObject();
                    entry.addProperty("id", message.id());
                    entry.addProperty("sender", message.senderId().toString());
                    entry.addProperty("name", message.senderName());
                    entry.addProperty("owner", message.owner());
                    entry.addProperty("time", message.time());
                    entry.addProperty("text", message.text());
                    array.add(entry);
                }
                teamObject.add("messages", array);
                teams.add(teamEntry.getKey().toString(), teamObject);
            }
            root.add("teams", teams);
            Files.write(storageFile, GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to save team messages to {}", storageFile, exception);
        }
    }
}
