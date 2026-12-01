package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.EliteTeams;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The client-side avatar frame preference: which of the ten frame
 * designs (see FrameStyles) the player selected in their personal
 * profile. It is purely a local visual preference, so it lives in the
 * client config folder and never travels through the network.
 */
public final class ClientFrameStore {
    private static final String FILE_NAME = "client_frame.json";

    private static int style;
    private static boolean loaded;

    private ClientFrameStore() {
    }

    /**
     * The selected frame design (0 .. FrameStyles.COUNT-1).
     */
    public static int style() {
        if (!loaded) {
            loaded = true;
            load();
        }
        return style;
    }

    public static void setStyle(int value) {
        style = Math.clamp(value, 0, FrameStyles.COUNT - 1);
        save();
    }

    private static void load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("EliteTeams").resolve(FILE_NAME);
        if (!Files.exists(file)) {
            return;
        }
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("frameStyle")) {
                style = Math.clamp(root.get("frameStyle").getAsInt(), 0, FrameStyles.COUNT - 1);
            }
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load the frame style preference", exception);
        }
    }

    private static void save() {
        try {
            Path file = FMLPaths.CONFIGDIR.get().resolve("EliteTeams").resolve(FILE_NAME);
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            JsonObject root = new JsonObject();
            root.addProperty("frameStyle", style);
            Files.write(file, root.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to save the frame style preference", exception);
        }
    }
}
