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
 * The JoinTeam screen (280 x 420): lists every existing team with its
 * color and type. Public teams are joined instantly, private teams send
 * a join request that waits for the owner's approval. The list scrolls
 * smoothly and is clipped to the panel.
 */
public class JoinTeamScreen extends EliteScreen {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 420;
    private static final float ROW_HEIGHT = 42.0F;
    private static final float ROW_SPACING = 6.0F;
    private static final float LIST_TOP = 62.0F;
    private static final float LIST_BOTTOM = 384.0F;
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
            this.rows.add(new TeamListEntry(0, 0, WIDTH - 32, (int) ROW_HEIGHT, team,
                    entry -> selectTeam(entry.team())));
        }

        this.addRenderableWidget(new ModernButton(this.panelX + 24, this.panelY + HEIGHT - 24 - 26,
                WIDTH - 48, 26, Component.literal("Back"), button -> goBack())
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
        return this.rows.size() * (ROW_HEIGHT + ROW_SPACING);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float viewHeight = LIST_BOTTOM - LIST_TOP;
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset - (float) scrollY * SCROLL_SPEED, 0.0F, maxScroll);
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

        float viewHeight = LIST_BOTTOM - LIST_TOP;
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);

        if (this.rows.isEmpty()) {
            font.drawCentered(graphics, "No teams have been created yet.",
                    x + WIDTH * 0.5F, y + 200.0F, ModernTheme.FONT_TEXT, ModernTheme.TEXT_HINT);
        }

        graphics.enableScissor((int) (x + 10), (int) (y + LIST_TOP - 2),
                (int) (x + WIDTH - 10), (int) (y + LIST_BOTTOM));
        float rowY = y + LIST_TOP - this.scrollOffset;
        for (TeamListEntry row : this.rows) {
            row.position((int) (x + 16), (int) rowY);
            if (rowY + ROW_HEIGHT > y + LIST_TOP - ROW_HEIGHT && rowY < y + LIST_BOTTOM) {
                row.draw(graphics, mouseX, mouseY, partialTick);
            }
            rowY += ROW_HEIGHT + ROW_SPACING;
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = x + WIDTH - 14.0F;
            float trackTop = y + LIST_TOP;
            float trackHeight = viewHeight;
            ModernGraphics.fillRoundRect(graphics, trackX, trackTop, 4.0F, trackHeight, 2.0F,
                    ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(18.0F, trackHeight * viewHeight / contentHeight());
            float thumbY = trackTop + (trackHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, 4.0F, thumbHeight, 2.0F,
                    ModernTheme.SCROLL_THUMB);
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
