package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.EliteTeams;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

/**
 * The single UI sound of the mod: a soft short chime that plays when a
 * menu opens (the member permissions, the personal profile, the
 * invite, the settings and the requests screens, the member profile)
 * and when the leave-team warning appears. The warning uses a slightly
 * lower pitch so it reads as a caution while staying the same chime.
 *
 * Everything routes through this class - removing the feature means
 * deleting this class, its call sites, the registration block in
 * EliteTeams, sounds.json and the ogg file, nothing else.
 */
public final class UiSounds {
    private UiSounds() {
    }

    /**
     * The soft opening chime of a menu.
     */
    public static void playMenu() {
        play(1.0F);
    }

    /**
     * The warning variant of the same chime (a touch lower).
     */
    public static void playWarning() {
        play(0.85F);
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
