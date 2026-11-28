package com.elitaha.eliteteams.team;

import com.elitaha.eliteteams.EliteTeams;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server-wide mod configuration, stored in
 * config/EliteTeams/service_config.json. Applies to every player on the
 * server. New options will be added here over time.
 */
public final class EliteTeamsConfig {
    public static final int DEFAULT_MAX_TEAM_MEMBERS = 4;
    public static final int HARD_MAX_TEAM_MEMBERS = 100;

    private static int maxTeamMembers = DEFAULT_MAX_TEAM_MEMBERS;

    private EliteTeamsConfig() {
    }

    public static int maxTeamMembers() {
        return maxTeamMembers;
    }

    /**
     * Loads the config file, or creates it with defaults when missing.
     */
    public static void loadOrCreate(Path configDirectory) {
        Path file = configDirectory.resolve("EliteTeams").resolve("service_config.json");
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                    if (root.has("maxTeamMembers")) {
                        maxTeamMembers = clampMembers(root.get("maxTeamMembers").getAsInt());
                    }
                }
            } else {
                save(file);
                EliteTeams.LOGGER.info("Created default config at {}", file);
            }
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load config {}, using defaults", file, exception);
            maxTeamMembers = DEFAULT_MAX_TEAM_MEMBERS;
        }
    }

    private static int clampMembers(int value) {
        return Math.max(1, Math.min(value, HARD_MAX_TEAM_MEMBERS));
    }

    private static void save(Path file) {
        try {
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("maxTeamMembers", maxTeamMembers);
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            Files.write(file, gson.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to save config {}", file, exception);
        }
    }
}
