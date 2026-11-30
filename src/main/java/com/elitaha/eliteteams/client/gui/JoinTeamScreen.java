package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.TeamListEntry;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The JoinTeam screen (640 x 420 design units): lists every existing team
 * with its color, type and member count (n/max). Public teams are joined
 * instantly, private teams send a join request that waits for the
 * owner's approval, full teams cannot be clicked. The list scrolls
 * smoothly and is clipped to the panel.
 */
public class JoinTeamScreen extends EliteScreen {
    private static final int WIDTH = 640;
    private static final int HEIGHT = 420;
    private static final float ROW_HEIGHT = 42.0F;
    private static final float ROW_SPACING = 6.0F;
    private static final float LIST_TOP = 66.0F;
    private static final float LIST_BOTTOM = 352.0F;
    private static final float SCROLL_SPEED = 22.0F;

    private final List<TeamListEntry> rows = new ArrayList<>();
    private float scrollOffset;

    public JoinTeamScreen() {
        super(Component.literal("Join a Team"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        this.rows.clear();
        for (ClientTeamState.TeamInfo team : ClientTeamState.TEAMS) {
            this.rows.add(new TeamListEntry(0, 0, Math.round(ui(WIDTH - 32.0F)),
                    Math.round(ui(ROW_HEIGHT)), team, ClientTeamState.maxMembers,
                    entry -> selectTeam(entry.team())));
        }

        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + ui(HEIGHT - 24.0F - 26.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(com.elitaha.eliteteams.client.modern.Icons.Type.ARROW_LEFT));
    }

    private void selectTeam(ClientTeamState.TeamInfo team) {
        if (team.open()) {
            PacketDistributor.sendToServer(TeamActionPayload.joinPublic(team.id()));
        } else {
            PacketDistributor.sendToServer(TeamActionPayload.request(team.id()));
        }
    }

    private void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamScreen());
        }
    }

    private float contentHeight() {
        return this.rows.size() * (ui(ROW_HEIGHT) + ui(ROW_SPACING));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset - (float) scrollY * ui(SCROLL_SPEED),
                0.0F, maxScroll);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (TeamListEntry row : this.rows) {
            if (row.hovered(mouseX, mouseY)) {
                row.press();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Join a Team",
                "Public teams join instantly. Private teams need approval.");
        float x = this.panelX;
        float y = this.panelY;
        ModernFont font = ModernFont.get();

        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);

        if (this.rows.isEmpty()) {
            font.drawCentered(graphics, "No teams have been created yet.",
                    x + this.panelWidth * 0.5F, y + ui(200.0F),
                    ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT_HINT);
        }

        float listX = x + ui(16.0F);
        float listTop = y + ui(LIST_TOP);
        float listBottom = y + ui(LIST_BOTTOM);
        graphics.enableScissor((int) (x + ui(10.0F)), (int) (listTop - ui(2.0F)),
                (int) (x + this.panelWidth - ui(10.0F)), (int) listBottom);
        float rowY = listTop - this.scrollOffset;
        for (TeamListEntry row : this.rows) {
            row.position(Math.round(listX), Math.round(rowY));
            if (rowY + ui(ROW_HEIGHT) > listTop - ui(ROW_HEIGHT) && rowY < listBottom) {
                row.draw(graphics, mouseX, mouseY, partialTick);
            }
            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = x + this.panelWidth - ui(14.0F);
            float trackHeight = viewHeight;
            ModernGraphics.fillRoundRect(graphics, trackX, listTop, ui(4.0F), trackHeight,
                    ui(2.0F), ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(18.0F), trackHeight * viewHeight / contentHeight());
            float thumbY = listTop + (trackHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(4.0F), thumbHeight,
                    ui(2.0F), ModernTheme.SCROLL_THUMB);
        }

        String status = ClientTeamState.status;
        if (!status.isEmpty() && !status.startsWith("Invalid")) {
            showStatus(status, status.contains("joined") || status.contains("sent") || status.contains("request")
                    ? ModernTheme.GREEN : ModernTheme.TEXT_DIM);
        }
    }

    @Override
    public void onDataUpdated() {
        super.rebuild();
        String status = ClientTeamState.status;
        if (!status.isEmpty()) {
            showStatus(status, status.contains("joined") || status.contains("sent") || status.contains("request")
                    ? ModernTheme.GREEN : ModernTheme.TEXT_DIM);
        }
    }
}
