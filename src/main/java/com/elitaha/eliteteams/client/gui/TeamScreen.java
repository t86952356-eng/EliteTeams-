package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.TeamCardButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The main EliteTeams menu: a compact panel-less screen (the dimmed
 * screen is the background) with two small action cards side by side in
 * the middle, CreateTeam (orange hover) and JoinTeam (sky-blue hover),
 * for players who are not in a team yet. Also shows the player's own
 * lifetime stats on this server (playtime and jumps), which keep ticking
 * live.
 *
 * When the menu is opened through the "Teams" button of the inventory it
 * floats directly above the still-visible inventory screen instead of
 * the plain dim background - the design stays exactly the same.
 */
public class TeamScreen extends EliteScreen {
    private static final int WIDTH = 440;
    private static final int HEIGHT = 260;
    private static final float CARD_WIDTH = 148.0F;
    private static final float CARD_HEIGHT = 66.0F;
    private static final float CARD_GAP = 14.0F;

    private final Screen parent;

    public TeamScreen() {
        this(null);
    }

    /**
     * @param parent the screen kept visible behind the dimmed floating
     *               menu (the inventory), or null for the plain menu.
     */
    public TeamScreen(Screen parent) {
        super(Component.literal("EliteTeams"), WIDTH, HEIGHT, true);
        this.parent = parent;
    }

    @Override
    protected void layout() {
        float totalWidth = ui(CARD_WIDTH) * 2.0F + ui(CARD_GAP);
        float left = this.panelX + (this.panelWidth - totalWidth) * 0.5F;
        float cardY = this.panelY + ui(84.0F);

        TeamCardButton createButton = new TeamCardButton(
                Math.round(left), Math.round(cardY), Math.round(ui(CARD_WIDTH)), Math.round(ui(CARD_HEIGHT)),
                Icons.Type.PLUS,
                "CreateTeam", "Create your own team",
                ModernTheme.ACCENT_ORANGE,
                button -> openCreateScreen());
        // Greyed out when the server disabled team creation
        createButton.active = ClientTeamState.allowTeamCreation;
        this.addRenderableWidget(createButton);
        this.addRenderableWidget(new TeamCardButton(
                Math.round(left + ui(CARD_WIDTH) + ui(CARD_GAP)), Math.round(cardY),
                Math.round(ui(CARD_WIDTH)), Math.round(ui(CARD_HEIGHT)),
                Icons.Type.ENTER,
                "JoinTeam", "Browse teams and join",
                ModernTheme.ACCENT_SKY,
                button -> PacketDistributor.sendToServer(TeamActionPayload.joinList())));
    }

    private void openCreateScreen() {
        if (this.minecraft != null) {
            if (!ClientTeamState.allowTeamCreation) {
                showStatus("Team creation is disabled on this server.", ModernTheme.RED);
                return;
            }
            this.minecraft.setScreen(ChatScreens.createTeam());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Keep the parent screen (the inventory) visible behind the dim
        if (this.parent != null) {
            this.parent.render(graphics, mouseX, mouseY, partialTick);
        }
        // Raised z level: the whole menu draws above the item icons of the
        // screen behind it (the item renderer places them at z=100, which
        // a plain z=0 dim would fail to cover)
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            // Esc returns to the inventory when we float above it
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        drawTitle(graphics, "EliteTeams", "Team Management");

        // Own lifetime stats (live), available even without a team
        String stats = "You played " + ClientTeamState.formatPlaytime(ClientTeamState.liveSelfPlaytime())
                + " on this server - " + ClientTeamState.selfJumps + " jumps";
        font.drawCentered(graphics, stats,
                this.panelX + this.panelWidth * 0.5F,
                this.panelY + this.panelHeight - ui(58.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_HINT);

        drawFooter(graphics, "EliteTeams by EliteTaha");
    }

    @Override
    public void onDataUpdated() {
        super.rebuild();
        if (!ClientTeamState.hasTeam && !ClientTeamState.status.isEmpty()) {
            showStatus(ClientTeamState.status, ModernTheme.TEXT_DIM);
        }
    }
}
