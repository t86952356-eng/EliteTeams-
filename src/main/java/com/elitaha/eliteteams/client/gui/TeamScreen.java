package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.TeamCardButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The main EliteTeams menu: a wide panel (840 x 420 design units) with
 * the two large action cards side by side in the middle, CreateTeam
 * (orange hover) and JoinTeam (sky-blue hover), for players who are not
 * in a team yet.
 */
public class TeamScreen extends EliteScreen {
    private static final int WIDTH = 840;
    private static final int HEIGHT = 420;

    public TeamScreen() {
        super(Component.literal("EliteTeams"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;

        float cardWidth = ui(350.0F);
        float cardHeight = ui(180.0F);
        float gap = ui(40.0F);
        float totalWidth = cardWidth * 2.0F + gap;
        float left = x + (this.panelWidth - totalWidth) * 0.5F;
        float cardY = y + ui(120.0F);

        this.addRenderableWidget(new TeamCardButton(
                Math.round(left), Math.round(cardY), Math.round(cardWidth), Math.round(cardHeight),
                Icons.Type.PLUS,
                "CreateTeam", "Create your own team",
                ModernTheme.ACCENT_ORANGE,
                button -> openCreateScreen()));
        this.addRenderableWidget(new TeamCardButton(
                Math.round(left + cardWidth + gap), Math.round(cardY),
                Math.round(cardWidth), Math.round(cardHeight),
                Icons.Type.ENTER,
                "JoinTeam", "Browse teams and join",
                ModernTheme.ACCENT_SKY,
                button -> PacketDistributor.sendToServer(TeamActionPayload.joinList())));
    }

    private void openCreateScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new CreateTeamScreen());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "EliteTeams", "Team Management");
        drawFooter(graphics, "EliteTeams by EliteTaha");
    }

    @Override
    public void onDataUpdated() {
        if (!ClientTeamState.hasTeam && !ClientTeamState.status.isEmpty()) {
            showStatus(ClientTeamState.status, ModernTheme.TEXT_DIM);
        }
    }
}
