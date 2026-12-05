package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The join-requests screen for the team owner (560 x 420 design units):
 * every pending request with smooth accept/reject buttons.
 */
public class JoinRequestsScreen extends EliteScreen {
    // The list geometry, shared with the Vanilla pixel rebuild so the
    // buttons land on the very same rows
    protected static final int WIDTH = 560;
    protected static final int HEIGHT = 420;
    protected static final float ROW_HEIGHT = 44.0F;
    protected static final float ROW_SPACING = 8.0F;
    protected static final float LIST_TOP = 64.0F;
    protected static final float LIST_BOTTOM = 352.0F;

    public JoinRequestsScreen() {
        super(Component.literal("Join Requests"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        float rowY = y + ui(LIST_TOP);
        for (ClientTeamState.Request request : ClientTeamState.REQUESTS) {
            if (rowY + ui(ROW_HEIGHT) > y + ui(LIST_BOTTOM)) {
                break;
            }
            float currentY = rowY;
            float acceptX = x + this.panelWidth - ui(16.0F) - ui(60.0F) - ui(6.0F) - ui(60.0F);
            float buttonY = currentY + (ui(ROW_HEIGHT) - ui(30.0F)) / 2.0F;
            this.addRenderableWidget(new ModernButton(
                    Math.round(x + ui(16.0F)), Math.round(currentY),
                    Math.round(ui(WIDTH - 32.0F - 2 * 60.0F - 18.0F)), Math.round(ui(ROW_HEIGHT)),
                    Component.literal(request.name()), button -> {
                    })
                    .icon(Icons.Type.PERSON)
                    .fontSize(ModernTheme.FONT_TEXT));
            this.addRenderableWidget(new ModernButton(
                    Math.round(acceptX), Math.round(buttonY),
                    Math.round(ui(60.0F)), Math.round(ui(30.0F)),
                    Component.literal("Accept"),
                    button -> PacketDistributor.sendToServer(TeamActionPayload.accept(request.id())))
                    .colors(ModernTheme.GREEN, ModernTheme.GREEN_HOVER, ModernTheme.GREEN)
                    .textColor(ModernTheme.TEXT_ON_ACCENT)
                    .icon(Icons.Type.CHECK)
                    .fontSize(ModernTheme.FONT_SMALL));
            this.addRenderableWidget(new ModernButton(
                    Math.round(x + this.panelWidth - ui(16.0F) - ui(60.0F)), Math.round(buttonY),
                    Math.round(ui(60.0F)), Math.round(ui(30.0F)),
                    Component.literal("Reject"),
                    button -> PacketDistributor.sendToServer(TeamActionPayload.reject(request.id())))
                    .colors(ModernTheme.RED, ModernTheme.RED_HOVER, ModernTheme.RED)
                    .textColor(0xFFFFFFFF)
                    .icon(Icons.Type.CROSS)
                    .fontSize(ModernTheme.FONT_SMALL));
            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }

        this.addRenderableWidget(new ModernButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(HEIGHT - 24.0F - 26.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT));
    }

    protected void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(ChatScreens.chat());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Join Requests", "Players waiting to join your team");
        ModernFont font = ModernFont.get();
        if (ClientTeamState.REQUESTS.isEmpty()) {
            font.drawCentered(graphics, "No pending requests.",
                    this.panelX + this.panelWidth * 0.5F, this.panelY + ui(200.0F),
                    ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT_HINT);
        }
    }

    @Override
    public void onDataUpdated() {
        super.rebuild();
        String status = ClientTeamState.status;
        if (!status.isEmpty()) {
            showStatus(status, status.contains("joined") ? ModernTheme.GREEN : ModernTheme.TEXT_DIM);
        }
    }
}
