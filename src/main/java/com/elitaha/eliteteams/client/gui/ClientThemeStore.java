package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.EliteTeams;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The client-side chat theme preference: which of the four designs of
 * the team chat screen (see ChatThemes) the player selected in their
 * personal profile. Like the avatar frame preference it is purely a
 * local visual choice, so it lives in the client config folder and
 * never travels through the network.
 */
public final class ClientThemeStore {
    private static final String FILE_NAME = "client_theme.json";

    private static int theme;
    private static boolean loaded;

    private ClientThemeStore() {
    }

    /**
     * The selected chat theme index (0 .. ChatThemes.THEMES-1).
     */
    public static int theme() {
        if (!loaded) {
            loaded = true;
            load();
        }
        return theme;
    }

    public static void setTheme(int value) {
        theme = Math.clamp(value, 0, ChatThemes.THEMES.length - 1);
        save();
    }

    private static void load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("EliteTeams").resolve(FILE_NAME);
        if (!Files.exists(file)) {
            return;
        }
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("chatTheme")) {
                theme = Math.clamp(root.get("chatTheme").getAsInt(), 0,
                        ChatThemes.THEMES.length - 1);
            }
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load the chat theme preference", exception);
        }
    }

    private static void save() {
        try {
            Path file = FMLPaths.CONFIGDIR.get().resolve("EliteTeams").resolve(FILE_NAME);
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            JsonObject root = new JsonObject();
            root.addProperty("chatTheme", theme);
            Files.write(file, root.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to save the chat theme preference", exception);
        }
    }
}
