package com.elitaha.eliteteams.team;

import com.elitaha.eliteteams.EliteTeams;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class TeamManager {
    public static final int NAME_MIN_LENGTH = 3;
    public static final int NAME_MAX_LENGTH = 24;
    public static final int MAX_MEMBERS = 50;
    private static final String NAME_PATTERN = "^[A-Za-z0-9 _-]+$";
    private static final Logger LOGGER = EliteTeams.LOGGER;

    private final Path storageFile;
    private final Map<UUID, Team> teamsById = new HashMap<>();
    private final Map<UUID, UUID> teamIdByPlayer = new HashMap<>();
    private final Map<String, UUID> teamIdByNameLower = new HashMap<>();
    private final Map<UUID, TeamInvite> invitesByPlayer = new HashMap<>();

    public TeamManager(Path storageFile) {
        this.storageFile = storageFile;
    }

    public int getTeamCount() {
        return teamsById.size();
    }

    public Team getTeamById(UUID teamId) {
        return teamsById.get(teamId);
    }

    public Team getTeamOf(UUID playerId) {
        UUID teamId = teamIdByPlayer.get(playerId);
        return teamId == null ? null : teamsById.get(teamId);
    }

    public boolean isNameTaken(String name) {
        return teamIdByNameLower.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public Collection<Team> getTeams() {
        return teamsById.values();
    }

    public TeamInvite getInvite(UUID playerId) {
        return invitesByPlayer.get(playerId);
    }

    public void setInvite(UUID playerId, TeamInvite invite) {
        invitesByPlayer.put(playerId, invite);
    }

    public void clearInvite(UUID playerId) {
        invitesByPlayer.remove(playerId);
    }

    public static boolean isValidName(String name) {
        return name != null
                && name.length() >= NAME_MIN_LENGTH
                && name.length() <= NAME_MAX_LENGTH
                && name.matches(NAME_PATTERN);
    }

    public Team createTeam(UUID ownerId, String ownerName, String teamName, int colorIndex, boolean open) {
        Team team = new Team(UUID.randomUUID(), teamName, ownerId, System.currentTimeMillis(),
                colorIndex, open);
        team.addMember(ownerId, ownerName);
        teamsById.put(team.getId(), team);
        teamIdByNameLower.put(teamName.toLowerCase(Locale.ROOT), team.getId());
        teamIdByPlayer.put(ownerId, team.getId());
        save();
        return team;
    }

    public void addMember(Team team, UUID playerId, String playerName) {
        team.addMember(playerId, playerName);
        teamIdByPlayer.put(playerId, team.getId());
        save();
    }

    public void removeMember(Team team, UUID playerId) {
        team.removeMember(playerId);
        teamIdByPlayer.remove(playerId);
        save();
    }

    public void disbandTeam(Team team) {
        for (UUID memberId : team.getMembers()) {
            teamIdByPlayer.remove(memberId);
        }
        teamsById.remove(team.getId());
        teamIdByNameLower.remove(team.getName().toLowerCase(Locale.ROOT));
        save();
    }

    public void updatePlayerName(ServerPlayer player) {
        Team team = getTeamOf(player.getUUID());
        if (team == null) {
            return;
        }
        String currentName = team.getMemberName(player.getUUID());
        String newName = player.getGameProfile().getName();
        if (!newName.equals(currentName)) {
            team.updateMemberName(player.getUUID(), newName);
            save();
        }
    }

    public void load() {
        teamsById.clear();
        teamIdByPlayer.clear();
        teamIdByNameLower.clear();
        if (!Files.exists(storageFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(storageFile, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("teams")) {
                for (var element : root.getAsJsonArray("teams")) {
                    Team team = Team.fromJson(element.getAsJsonObject());
                    teamsById.put(team.getId(), team);
                    teamIdByNameLower.put(team.getName().toLowerCase(Locale.ROOT), team.getId());
                    for (UUID memberId : team.getMembers()) {
                        teamIdByPlayer.put(memberId, team.getId());
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to load teams from {}", storageFile, exception);
        }
    }

    public void save() {
        try {
            if (storageFile.getParent() != null) {
                Files.createDirectories(storageFile.getParent());
            }
            JsonObject root = new JsonObject();
            JsonArray array = new JsonArray();
            for (Team team : teamsById.values()) {
                array.add(team.toJson());
            }
            root.add("teams", array);
            Files.write(storageFile, new Gson().toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            LOGGER.error("Failed to save teams to {}", storageFile, exception);
        }
    }
}
