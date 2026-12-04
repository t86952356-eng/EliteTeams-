package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.EliteTeams;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

import java.util.List;

/**
 * Every UI sound of the mod routes through this class.
 *
 * The universal click (playClick) is the Tick preview sound
 * (ui_s07_tick, the seventh candidate of the preview list): it plays
 * on EVERY button press of the mod - the modern buttons, the pixel
 * buttons, the toggles, the nav buttons and the custom-drawn clickable
 * cells - and replaces the plain Minecraft UI click everywhere in the
 * mod's own interface, so one single crisp tick is the click sound of
 * the whole UI.
 *
 * The menu chime (playMenu / playWarning) is the live sound of the mod's
 * menus: a soft short chime that plays when a menu opens (the member
 * permissions, the personal profile, the invite, the settings and the
 * requests screens, the member profile) and when the leave-team warning
 * appears. The warning uses a slightly lower pitch so it reads as a
 * caution while staying the same chime.
 *
 * The preview list (PREVIEW_NAMES / playPreview) is a temporary feature
 * of the personal profile: ten candidate menu sounds the player can
 * audition by ear - entry 0 is the current chime, entries 1-9 are the
 * generated candidates - so the final one can be picked and the rest
 * dropped later.
 *
 * Removing the experimental parts later means deleting playPreview, the
 * preview constants and the call site in the profile screen plus the
 * UI_PREVIEW_SOUNDS registration, sounds.json entries and ogg files -
 * nothing else (playClick survives by keeping the tick registration).
 */
public final class UiSounds {
    private UiSounds() {
    }

    /**
     * The index of the Tick candidate inside the preview list (the
     * seventh entry, ui_s07_tick) - the sound the universal click uses.
     */
    private static final int TICK_PREVIEW_INDEX = 6;

    /**
     * The ten audition entries of the personal profile preview grid.
     */
    public static final List<String> PREVIEW_NAMES = List.of(
            "Current Chime",
            "Soft Pop",
            "Wood Tap",
            "Bubble",
            "Bell",
            "Descend",
            "Arpeggio",
            "Tick",
            "Glass Ping",
            "Swipe");

    /**
     * The soft opening chime of a menu.
     */
    public static void playMenu() {
        play(1.0F);
    }

    /**
     * The universal click tick of the mod's UI: plays on every button
     * press (see the class comment). Callers that already play their own
     * sound on click (the sound preview cells of the profile) skip it.
     */
    public static void playClick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || TICK_PREVIEW_INDEX >= EliteTeams.UI_PREVIEW_SOUNDS.size()) {
            return;
        }
        SoundEvent sound = EliteTeams.UI_PREVIEW_SOUNDS.get(TICK_PREVIEW_INDEX).get();
        if (sound == null) {
            return;
        }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
    }

    /**
     * The warning variant of the same chime (a touch lower).
     */
    public static void playWarning() {
        play(0.85F);
    }

    /**
     * Plays one of the preview entries (0 = the current menu chime,
     * 1..9 = the generated candidates). Invalid indices do nothing.
     */
    public static void playPreview(int index) {
        if (index == 0) {
            playMenu();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || index < 1 || index > PREVIEW_NAMES.size() - 1) {
            return;
        }
        SoundEvent sound = previewSound(index);
        if (sound == null) {
            return;
        }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
    }

    /**
     * The registered sound event of a preview entry, or null.
     */
    private static SoundEvent previewSound(int index) {
        if (index < 1 || index > EliteTeams.UI_PREVIEW_SOUNDS.size()) {
            return null;
        }
        return EliteTeams.UI_PREVIEW_SOUNDS.get(index - 1).get();
    }

    private static void play(float pitch) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        SoundEvent sound = EliteTeams.UI_MENU_SOUND.get();
        if (sound == null) {
            return;
        }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
    }
}
