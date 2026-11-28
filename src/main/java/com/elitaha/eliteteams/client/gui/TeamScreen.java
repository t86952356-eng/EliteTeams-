package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.TeamCardButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The main EliteTeams menu (280 x 420): two large action cards in the
 * middle of the panel, CreateTeam and JoinTeam, for players who are not
 * in a team yet.
 */
public class TeamScreen extends EliteScreen {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 420;

    public TeamScreen() {
        super(Component.literal("EliteTeams"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        this.addRenderableWidget(new TeamCardButton(
                x + 24, y + 80, WIDTH - 48, 130,
                Icons.Type.PLUS,
                "CreateTeam", "Create your own team",
                ModernTheme.ACCENT,
                button -> openCreateScreen()));
        this.addRenderableWidget(new TeamCardButton(
                x + 24, y + 228, WIDTH - 48, 130,
                Icons.Type.ENTER,
                "JoinTeam", "Browse teams and join",
                ModernTheme.ACCENT_BLUE,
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
