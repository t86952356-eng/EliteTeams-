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
 * A team. Owns its members and the pending join requests, and knows
 * whether it is public (instant join) or private (invite or approved
 * request required), whether friendly-fire PVP between its members is
 * disabled, and whether it is locked against join requests. Team chat
 * history lives in its own file, see {@link TeamMessages}.
 */
public class Team {
    private final UUID id;
    private String name;
    private UUID ownerId;
    private final long createdAt;
    private int colorIndex;
    private boolean open;
    private boolean disablePvp;
    private boolean requestsLocked;
    private final Set<UUID> members = new LinkedHashSet<>();
    private final Map<UUID, String> memberNames = new LinkedHashMap<>();
    private final List<JoinRequest> requests = new ArrayList<>();
    // Chat messages sent per player inside this team. Deliberately kept
    // when a player leaves: joining another team gives them a separate
    // counter there, and returning to this team restores this one.
    private final Map<UUID, Integer> messageCounts = new LinkedHashMap<>();
    // Members muted by the owner: they cannot send team chat messages
    // until unmuted. Kicked or leaving members are removed from here.
    private final java.util.Set<UUID> mutedMembers = new java.util.LinkedHashSet<>();
    // The stored role (rank + individual permission switches) of every
    // member. The owner's role is derived from the ownership itself and
    // is never stored. Members without an entry carry the Member role.
    private final Map<UUID, MemberRole> memberRoles = new LinkedHashMap<>();

    public record JoinRequest(UUID id, String name, long time) {
    }

    public Team(UUID id, String name, UUID ownerId, long createdAt, int colorIndex, boolean open) {
        this(id, name, ownerId, createdAt, colorIndex, open, true, false);
    }

    public Team(UUID id, String name, UUID ownerId, long createdAt, int colorIndex, boolean open,
                boolean disablePvp, boolean requestsLocked) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.colorIndex = colorIndex;
        this.open = open;
        this.disablePvp = disablePvp;
        this.requestsLocked = requestsLocked;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Renames the team. The caller must update the name index.
     */
    public void setName(String name) {
        this.name = name;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    /**
     * Transfers ownership to another existing member.
     */
    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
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

    /**
     * When true, members of this team cannot hurt each other.
     */
    public boolean isDisablePvp() {
        return disablePvp;
    }

    public void setDisablePvp(boolean disablePvp) {
        this.disablePvp = disablePvp;
    }

    /**
     * When true, players cannot join this team and cannot send join
     * requests to it (the owner can still invite players).
     */
    public boolean isRequestsLocked() {
        return requestsLocked;
    }

    public void setRequestsLocked(boolean requestsLocked) {
        this.requestsLocked = requestsLocked;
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
        mutedMembers.remove(playerId);
        memberRoles.remove(playerId);
        // The message counter intentionally survives leaving the team.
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

    /**
     * How many chat messages this player has sent in this team so far.
     */
    public int getMessageCount(UUID playerId) {
        Integer count = messageCounts.get(playerId);
        return count == null ? 0 : count;
    }

    /**
     * Counts one more sent chat message for this player.
     */
    public void incrementMessageCount(UUID playerId) {
        messageCounts.merge(playerId, 1, Integer::sum);
    }

    /**
     * When true this member cannot send messages in the team chat.
     */
    public boolean isMuted(UUID playerId) {
        return mutedMembers.contains(playerId);
    }

    public void setMuted(UUID playerId, boolean muted) {
        if (muted) {
            mutedMembers.add(playerId);
        } else {
            mutedMembers.remove(playerId);
        }
    }

    /**
     * The member's role: the derived owner role for the team owner,
     * the stored role for everyone else, and the default Member role
     * when nothing was stored yet.
     */
    public MemberRole getRole(UUID playerId) {
        if (isOwner(playerId)) {
            return MemberRole.of(TeamRank.OWNER);
        }
        return memberRoles.getOrDefault(playerId, MemberRole.of(TeamRank.MEMBER));
    }

    public TeamRank getRank(UUID playerId) {
        return getRole(playerId).rank();
    }

    /**
     * Stores the member's role. The owner's rank is fixed and can never
     * be overwritten.
     */
    public void setRole(UUID playerId, MemberRole role) {
        if (isOwner(playerId) || !members.contains(playerId) || role == null) {
            return;
        }
        memberRoles.put(playerId, role);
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

    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("id", id.toString());
        object.addProperty("name", name);
        object.addProperty("owner", ownerId.toString());
        object.addProperty("createdAt", createdAt);
        object.addProperty("colorIndex", colorIndex);
        object.addProperty("open", open);
        object.addProperty("disablePvp", disablePvp);
        object.addProperty("requestsLocked", requestsLocked);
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
        JsonArray countArray = new JsonArray();
        for (Map.Entry<UUID, Integer> entry : messageCounts.entrySet()) {
            JsonObject countEntry = new JsonObject();
            countEntry.addProperty("uuid", entry.getKey().toString());
            countEntry.addProperty("count", entry.getValue());
            countArray.add(countEntry);
        }
        object.add("messageCounts", countArray);
        JsonArray mutedArray = new JsonArray();
        for (UUID mutedId : mutedMembers) {
            mutedArray.add(mutedId.toString());
        }
        object.add("muted", mutedArray);
        JsonObject rolesObject = new JsonObject();
        for (Map.Entry<UUID, MemberRole> entry : memberRoles.entrySet()) {
            JsonObject role = new JsonObject();
            role.addProperty("rank", entry.getValue().rank().name());
            role.addProperty("mask", entry.getValue().mask());
            role.addProperty("icon", entry.getValue().showIcon());
            rolesObject.add(entry.getKey().toString(), role);
        }
        object.add("roles", rolesObject);
        return object;
    }

    public static Team fromJson(JsonObject object) {
        Team team = new Team(
                UUID.fromString(object.get("id").getAsString()),
                object.get("name").getAsString(),
                UUID.fromString(object.get("owner").getAsString()),
                object.has("createdAt") ? object.get("createdAt").getAsLong() : 0L,
                object.has("colorIndex") ? object.get("colorIndex").getAsInt() : 3,
                object.has("open") && object.get("open").getAsBoolean(),
                !object.has("disablePvp") || object.get("disablePvp").getAsBoolean(),
                object.has("requestsLocked") && object.get("requestsLocked").getAsBoolean()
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
        if (object.has("messageCounts")) {
            for (JsonElement element : object.getAsJsonArray("messageCounts")) {
                JsonObject entry = element.getAsJsonObject();
                team.messageCounts.put(
                        UUID.fromString(entry.get("uuid").getAsString()),
                        entry.has("count") ? entry.get("count").getAsInt() : 0);
            }
        }
        if (object.has("muted")) {
            for (JsonElement element : object.getAsJsonArray("muted")) {
                team.mutedMembers.add(UUID.fromString(element.getAsString()));
            }
        }
        if (object.has("roles")) {
            for (Map.Entry<String, JsonElement> entry : object.getAsJsonObject("roles").entrySet()) {
                try {
                    JsonObject role = entry.getValue().getAsJsonObject();
                    TeamRank rank = TeamRank.valueOf(role.get("rank").getAsString());
                    int mask = role.has("mask") ? role.get("mask").getAsInt() : 0;
                    boolean showIcon = !role.has("icon") || role.get("icon").getAsBoolean();
                    team.memberRoles.put(UUID.fromString(entry.getKey()),
                            MemberRole.fromMask(rank, mask).withIcon(showIcon));
                } catch (Exception ignored) {
                    // A rank name that no longer exists falls back to Member
                    team.memberRoles.put(UUID.fromString(entry.getKey()),
                            MemberRole.of(TeamRank.MEMBER));
                }
            }
        }
        return team;
    }
}
