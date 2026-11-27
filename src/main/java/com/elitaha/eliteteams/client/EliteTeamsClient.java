package com.elitaha.eliteteams.client;

import com.elitaha.eliteteams.EliteTeams;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client-only mod entry. Adds a "Teams" button to the vanilla inventory screen
 * that opens the EliteTeams menu.
 */
@Mod(value = EliteTeams.MOD_ID, dist = Dist.CLIENT)
public class EliteTeamsClient {

    public EliteTeamsClient() {
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> {
            if (!(event.getScreen() instanceof InventoryScreen screen)) {
                return;
            }
            Button button = Button.builder(Component.literal("Teams"), pressed -> {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.player != null && minecraft.player.connection != null) {
                    minecraft.player.connection.sendCommand("eliteteams");
                }
            })
                    .bounds(screen.getGuiLeft() + screen.getXSize() - 42, screen.getGuiTop() + 4, 40, 14)
                    .tooltip(Tooltip.create(Component.literal("Open the EliteTeams menu")))
                    .build();
            event.addListener(button);
        });
    }
}
