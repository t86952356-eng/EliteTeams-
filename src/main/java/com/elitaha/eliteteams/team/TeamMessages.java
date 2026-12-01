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
 * rank at send time (its enum ordinal, -1 marks legacy entries), plus
 * the system flag, the message-level unlock for milestone announcements
 * and the reply reference (the id, author and preview of the message
 * being answered). Each team keeps at most MAX_MESSAGES_PER_TEAM newest
 * messages: when the limit is exceeded the oldest message is dropped and
 * replaced by the newer one.
 */
public class TeamMessages {
    public static final int MAX_MESSAGES_PER_TEAM = 50;

    /**
     * One stored chat message.
     */
    public record StoredMessage(long id, UUID senderId, String senderName, int rankId,
                                 long time, String text, boolean system,
                                 int levelIndex, long replyToId, String replyToName,
                                 String replyPreview) {

        /**
         * Whether the message was sent by the team owner (rank Owner).
         */
        public boolean owner() {
            return rankId == TeamRank.OWNER.ordinal();
        }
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
     * Appends a member message. When the team already holds the maximum
     * number of messages the oldest one is removed first. Returns the
     * new message id.
     */
    public long add(UUID teamId, UUID senderId, String senderName, int rankId,
                    String text, long replyToId, String replyToName, String replyPreview) {
        return append(teamId, senderId, senderName, rankId, text, false, -1,
                replyToId, replyToName, replyPreview);
    }

    /**
     * Appends a system message (announcements: joins, leaves, kicks,
     * level unlocks). Returns the new message id.
     */
    public long addSystem(UUID teamId, String text, int levelIndex) {
        return append(teamId, teamId, "System", -1, text, true, levelIndex, 0L, "", "");
    }

    private long append(UUID teamId, UUID senderId, String senderName, int rankId,
                        String text, boolean system, int levelIndex,
                        long replyToId, String replyToName, String replyPreview) {
        List<StoredMessage> list = messagesByTeam.computeIfAbsent(teamId, key -> new ArrayList<>());
        if (list.size() >= MAX_MESSAGES_PER_TEAM) {
            list.remove(0);
        }
        long id = lastIdByTeam.merge(teamId, 1L, Long::sum);
        list.add(new StoredMessage(id, senderId, senderName, rankId, System.currentTimeMillis(),
                text, system, levelIndex, replyToId, replyToName, replyPreview));
        return id;
    }

    /**
     * Finds a stored message of the team by its id (used to resolve the
     * reply target), or null when it already scrolled out.
     */
    public StoredMessage find(UUID teamId, long messageId) {
        for (StoredMessage message : messagesByTeam.getOrDefault(teamId, List.of())) {
            if (message.id() == messageId) {
                return message;
            }
        }
        return null;
    }

    /**
     * Builds the compact reply preview shown above a bubble: the first
     * one or two words of the original message, ending with dots.
     */
    public static String replyPreview(String originalText) {
        if (originalText == null) {
            return "";
        }
        String trimmed = originalText.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String[] words = trimmed.split("\\s+", 3);
        String preview = words[0];
        if (words.length > 2 || words.length == 2 && words[0].length() + words[1].length() + 1 <= 18) {
            if (words.length >= 2) {
                preview = words[0] + " " + words[1];
            }
        }
        if (preview.length() > 24) {
            preview = preview.substring(0, 24);
        }
        return preview + "...";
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
                            int rankId = -1;
                            if (message.has("rank")) {
                                rankId = message.get("rank").getAsInt();
                            } else if (message.has("owner")) {
                                rankId = message.get("owner").getAsBoolean()
                                        ? TeamRank.OWNER.ordinal() : TeamRank.MEMBER.ordinal();
                            }
                            list.add(new StoredMessage(
                                    id,
                                    UUID.fromString(message.get("sender").getAsString()),
                                    message.has("name") ? message.get("name").getAsString() : "Unknown",
                                    rankId,
                                    message.has("time") ? message.get("time").getAsLong() : 0L,
                                    message.has("text") ? message.get("text").getAsString() : "",
                                    message.has("system") && message.get("system").getAsBoolean(),
                                    message.has("level") ? message.get("level").getAsInt() : -1,
                                    message.has("replyTo") ? message.get("replyTo").getAsLong() : 0L,
                                    message.has("replyName") ? message.get("replyName").getAsString() : "",
                                    message.has("replyPreview") ? message.get("replyPreview").getAsString() : ""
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
                    entry.addProperty("rank", message.rankId());
                    entry.addProperty("owner", message.owner());
                    entry.addProperty("time", message.time());
                    entry.addProperty("text", message.text());
                    if (message.system()) {
                        entry.addProperty("system", true);
                    }
                    if (message.levelIndex() >= 0) {
                        entry.addProperty("level", message.levelIndex());
                    }
                    if (message.replyToId() > 0L) {
                        entry.addProperty("replyTo", message.replyToId());
                        entry.addProperty("replyName", message.replyToName());
                        entry.addProperty("replyPreview", message.replyPreview());
                    }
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
