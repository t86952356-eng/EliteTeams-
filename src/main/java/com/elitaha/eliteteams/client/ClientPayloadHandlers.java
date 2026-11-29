package com.elitaha.eliteteams.client;

import com.elitaha.eliteteams.client.gui.ClientTeamState;
import com.elitaha.eliteteams.client.gui.CreateTeamScreen;
import com.elitaha.eliteteams.client.gui.EliteScreen;
import com.elitaha.eliteteams.client.gui.JoinTeamScreen;
import com.elitaha.eliteteams.client.gui.TeamChatScreen;
import com.elitaha.eliteteams.client.gui.TeamScreen;
import com.elitaha.eliteteams.network.TeamChatPayload;
import com.elitaha.eliteteams.network.TeamDataPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/**
 * Client-side handlers for the EliteTeams network payloads. Runs on the
 * client only and opens or refreshes the modern EliteTeams screens.
 */
public final class ClientPayloadHandlers {
    private ClientPayloadHandlers() {
    }

    public static void handleTeamData(TeamDataPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientTeamState.apply(payload);
        Screen current = minecraft.screen;
        if (payload.openScreen() != TeamDataPayload.OPEN_NONE) {
            switch (payload.openScreen()) {
                // When the player opened the menu through the "Teams"
                // button in the inventory, the main menu floats directly
                // above the still-open inventory screen.
                case TeamDataPayload.OPEN_MAIN -> minecraft.setScreen(
                        current instanceof InventoryScreen inventory
                                ? new TeamScreen(inventory)
                                : new TeamScreen());
                case TeamDataPayload.OPEN_CREATE -> minecraft.setScreen(new CreateTeamScreen());
                case TeamDataPayload.OPEN_CHAT -> minecraft.setScreen(new TeamChatScreen());
                case TeamDataPayload.OPEN_JOIN -> minecraft.setScreen(new JoinTeamScreen());
                default -> {
                }
            }
        } else if (current instanceof EliteScreen screen) {
            screen.onDataUpdated();
        }
    }

    public static void handleTeamChat(TeamChatPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientTeamState.addMessage(payload.senderName(), payload.senderId(), payload.owner(), payload.text());
        if (minecraft.screen instanceof TeamChatScreen screen) {
            screen.onChatMessage();
        }
    }
}
