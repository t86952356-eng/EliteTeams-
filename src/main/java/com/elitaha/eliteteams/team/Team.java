package com.elitaha.eliteteams.team;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A team. Owns its members, its chat history and the pending join
 * requests, and knows whether it is public (instant join) or private
 * (invite or approved request required).
 */
public class Team {
    public static final int MAX_CHAT_HISTORY = 100;

    private final UUID id;
    private final String name;
    private final UUID ownerId;
    private final long createdAt;
    private int colorIndex;
    private boolean open;
    private final Set<UUID> members = new LinkedHashSet<>();
    private final Map<UUID, String> memberNames = new LinkedHashMap<>();
    private final List<JoinRequest> requests = new ArrayList<>();
    private final List<ChatMessage> messages = new ArrayList<>();

    public record JoinRequest(UUID id, String name, long time) {
    }

    public record ChatMessage(UUID senderId, String senderName, String text, long time) {
    }

    public Team(UUID id, String name, UUID ownerId, long createdAt, int colorIndex, boolean open) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.colorIndex = colorIndex;
        this.open = open;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public int getColorIndex() {
        return colorIndex;
    }

    public void setColorIndex(int colorIndex) {
        this.colorIndex = colorIndex;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public Set<UUID> getMembers() {
        return Collections.unmodifiableSet(members);
    }

    public void addMember(UUID playerId, String playerName) {
        members.add(playerId);
        memberNames.put(playerId, playerName);
    }

    public void removeMember(UUID playerId) {
        members.remove(playerId);
        memberNames.remove(playerId);
    }

    public boolean isMember(UUID playerId) {
        return members.contains(playerId);
    }

    public boolean isOwner(UUID playerId) {
        return ownerId.equals(playerId);
    }

    public String getMemberName(UUID playerId) {
        return memberNames.getOrDefault(playerId, "Unknown");
    }

    public void updateMemberName(UUID playerId, String playerName) {
        if (memberNames.containsKey(playerId)) {
            memberNames.put(playerId, playerName);
        }
    }

    public List<String> getMemberNames() {
        return memberNames.values().stream().collect(Collectors.toList());
    }

    public List<JoinRequest> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    public boolean hasRequest(UUID playerId) {
        for (JoinRequest request : requests) {
            if (request.id().equals(playerId)) {
                return true;
            }
        }
        return false;
    }

    public void addJoinRequest(UUID playerId, String playerName) {
        requests.add(new JoinRequest(playerId, playerName, System.currentTimeMillis()));
    }

    public boolean removeJoinRequest(UUID playerId) {
        return requests.removeIf(request -> request.id().equals(playerId));
    }

    public List<ChatMessage> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public void addChatMessage(ChatMessage message) {
        messages.add(message);
        while (messages.size() > MAX_CHAT_HISTORY) {
            messages.remove(0);
        }
    }

    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("id", id.toString());
        object.addProperty("name", name);
        object.addProperty("owner", ownerId.toString());
        object.addProperty("createdAt", createdAt);
        object.addProperty("colorIndex", colorIndex);
        object.addProperty("open", open);
        JsonArray memberArray = new JsonArray();
        for (UUID memberId : members) {
            JsonObject entry = new JsonObject();
            entry.addProperty("uuid", memberId.toString());
            entry.addProperty("name", memberNames.getOrDefault(memberId, ""));
            memberArray.add(entry);
        }
        object.add("members", memberArray);
        JsonArray requestArray = new JsonArray();
        for (JoinRequest request : requests) {
            JsonObject entry = new JsonObject();
            entry.addProperty("uuid", request.id().toString());
            entry.addProperty("name", request.name());
            entry.addProperty("time", request.time());
            requestArray.add(entry);
        }
        object.add("requests", requestArray);
        JsonArray messageArray = new JsonArray();
        for (ChatMessage message : messages) {
            JsonObject entry = new JsonObject();
            entry.addProperty("sender", message.senderId().toString());
            entry.addProperty("name", message.senderName());
            entry.addProperty("text", message.text());
            entry.addProperty("time", message.time());
            messageArray.add(entry);
        }
        object.add("messages", messageArray);
        return object;
    }

    public static Team fromJson(JsonObject object) {
        Team team = new Team(
                UUID.fromString(object.get("id").getAsString()),
                object.get("name").getAsString(),
                UUID.fromString(object.get("owner").getAsString()),
                object.has("createdAt") ? object.get("createdAt").getAsLong() : 0L,
                object.has("colorIndex") ? object.get("colorIndex").getAsInt() : 3,
                object.has("open") && object.get("open").getAsBoolean()
        );
        if (object.has("members")) {
            for (JsonElement element : object.getAsJsonArray("members")) {
                JsonObject entry = element.getAsJsonObject();
                team.addMember(
                        UUID.fromString(entry.get("uuid").getAsString()),
                        entry.has("name") ? entry.get("name").getAsString() : ""
                );
            }
        }
        if (object.has("requests")) {
            for (JsonElement element : object.getAsJsonArray("requests")) {
                JsonObject entry = element.getAsJsonObject();
                team.requests.add(new JoinRequest(
                        UUID.fromString(entry.get("uuid").getAsString()),
                        entry.has("name") ? entry.get("name").getAsString() : "Unknown",
                        entry.has("time") ? entry.get("time").getAsLong() : 0L
                ));
            }
        }
        if (object.has("messages")) {
            for (JsonElement element : object.getAsJsonArray("messages")) {
                JsonObject entry = element.getAsJsonObject();
                team.messages.add(new ChatMessage(
                        UUID.fromString(entry.get("sender").getAsString()),
                        entry.has("name") ? entry.get("name").getAsString() : "Unknown",
                        entry.has("text") ? entry.get("text").getAsString() : "",
                        entry.has("time") ? entry.get("time").getAsLong() : 0L
                ));
            }
        }
        return team;
    }
}
