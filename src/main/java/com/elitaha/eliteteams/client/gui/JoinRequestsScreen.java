package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The join-requests screen for the team owner (280 x 420): every pending
 * request with smooth accept/reject buttons.
 */
public class JoinRequestsScreen extends EliteScreen {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 420;
    private static final int ROW_HEIGHT = 44;
    private static final int ROW_SPACING = 8;
    private static final int LIST_TOP = 64;
    private static final int LIST_BOTTOM = 382;

    public JoinRequestsScreen() {
        super(Component.literal("Join Requests"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        int rowY = y + LIST_TOP;
        for (ClientTeamState.Request request : ClientTeamState.REQUESTS) {
            if (rowY + ROW_HEIGHT > y + LIST_BOTTOM) {
                break;
            }
            int currentY = rowY;
            this.addRenderableWidget(new ModernButton(x + 16, currentY,
                    WIDTH - 32 - 2 * 60 - 18, ROW_HEIGHT,
                    Component.literal(request.name()), button -> {
                    })
                    .icon(Icons.Type.PERSON)
                    .fontSize(ModernTheme.FONT_TEXT));
            this.addRenderableWidget(new ModernButton(x + WIDTH - 16 - 60 - 6 - 60, currentY + (ROW_HEIGHT - 30) / 2,
                    60, 30, Component.literal("Accept"),
                    button -> PacketDistributor.sendToServer(TeamActionPayload.accept(request.id())))
                    .colors(ModernTheme.GREEN, ModernTheme.GREEN_HOVER, ModernTheme.GREEN)
                    .textColor(ModernTheme.TEXT_ON_ACCENT)
                    .icon(Icons.Type.CHECK)
                    .fontSize(ModernTheme.FONT_SMALL));
            this.addRenderableWidget(new ModernButton(x + WIDTH - 16 - 60, currentY + (ROW_HEIGHT - 30) / 2,
                    60, 30, Component.literal("Reject"),
                    button -> PacketDistributor.sendToServer(TeamActionPayload.reject(request.id())))
                    .colors(ModernTheme.RED, ModernTheme.RED_HOVER, ModernTheme.RED)
                    .textColor(0xFFFFFFFF)
                    .icon(Icons.Type.CROSS)
                    .fontSize(ModernTheme.FONT_SMALL));
            rowY += ROW_HEIGHT + ROW_SPACING;
        }

        this.addRenderableWidget(new ModernButton(x + 24, y + HEIGHT - 24 - 26, WIDTH - 48, 26,
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT));
    }

    private void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamChatScreen());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Join Requests", "Players waiting to join your team");
        ModernFont font = ModernFont.get();
        if (ClientTeamState.REQUESTS.isEmpty()) {
            font.drawCentered(graphics, "No pending requests.",
                    this.panelX + WIDTH * 0.5F, this.panelY + 200.0F,
                    ModernTheme.FONT_TEXT, ModernTheme.TEXT_HINT);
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
