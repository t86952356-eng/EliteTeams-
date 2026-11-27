package com.elitaha.eliteteams.team;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class Team {
    private final UUID id;
    private final String name;
    private final UUID ownerId;
    private final long createdAt;
    private final Set<UUID> members = new LinkedHashSet<>();
    private final Map<UUID, String> memberNames = new LinkedHashMap<>();

    public Team(UUID id, String name, UUID ownerId, long createdAt) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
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

    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("id", id.toString());
        object.addProperty("name", name);
        object.addProperty("owner", ownerId.toString());
        object.addProperty("createdAt", createdAt);
        JsonArray array = new JsonArray();
        for (UUID memberId : members) {
            JsonObject entry = new JsonObject();
            entry.addProperty("uuid", memberId.toString());
            entry.addProperty("name", memberNames.getOrDefault(memberId, ""));
            array.add(entry);
        }
        object.add("members", array);
        return object;
    }

    public static Team fromJson(JsonObject object) {
        Team team = new Team(
                UUID.fromString(object.get("id").getAsString()),
                object.get("name").getAsString(),
                UUID.fromString(object.get("owner").getAsString()),
                object.has("createdAt") ? object.get("createdAt").getAsLong() : 0L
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
        return team;
    }
}
