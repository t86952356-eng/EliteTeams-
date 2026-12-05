package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The invite screen for the team owner (560 x 380 design units): lists
 * every online player except the owner and their own teammates with a
 * framed face and an online dot. Clicking a row sends a join invitation;
 * the server re-checks every rule (already in a team, member limit) and
 * reports the result on the screen.
 */
public class InviteScreen extends EliteScreen {
    // The list geometry, shared with the Vanilla pixel rebuild so the
    // row hit-testing of the parent works on the very same rectangles
    protected static final int WIDTH = 560;
    protected static final int HEIGHT = 380;
    protected static final float ROW_HEIGHT = 42.0F;
    protected static final float ROW_SPACING = 6.0F;
    protected static final float LIST_TOP = 66.0F;
    protected static final float LIST_BOTTOM = 316.0F;

    /** One selectable online player of the list (shared with the Vanilla rebuild). */
    protected record PlayerRow(UUID id, String name) {
    }

    protected final List<PlayerRow> rows = new ArrayList<>();
    protected float scrollOffset;

    public InviteScreen() {
        super(Component.literal("Invite Players"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        buildRows();

        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + ui(HEIGHT - 24.0F - 26.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT));
    }

    /**
     * Fills the row list: every online player except the owner and their
     * own teammates, sorted by name. Shared by both designs so the child
     * pixel screen lists exactly the same players.
     */
    protected void buildRows() {
        this.rows.clear();
        Minecraft minecraft = Minecraft.getInstance();
        UUID selfId = minecraft.player != null ? minecraft.player.getUUID() : null;
        if (minecraft.getConnection() != null && selfId != null) {
            for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
                UUID playerId = info.getProfile().getId();
                if (playerId.equals(selfId) || isTeammate(playerId)) {
                    continue;
                }
                this.rows.add(new PlayerRow(playerId, info.getProfile().getName()));
            }
            this.rows.sort((a, b) -> a.name().compareToIgnoreCase(b.name()));
        }
    }

    private static boolean isTeammate(UUID playerId) {
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (member.id().equals(playerId)) {
                return true;
            }
        }
        return false;
    }

    protected void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(ChatScreens.chat());
        }
    }

    protected void invite(PlayerRow row) {
        PacketDistributor.sendToServer(TeamActionPayload.invite(row.id()));
        showStatus("Invitation sent to " + row.name() + ".", ModernTheme.GREEN);
    }

    protected float contentHeight() {
        return this.rows.size() * (ui(ROW_HEIGHT) + ui(ROW_SPACING)) - ui(ROW_SPACING);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset - (float) scrollY * ui(22.0F),
                0.0F, maxScroll);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float x = this.panelX;
        float y = this.panelY;
        float rowX = x + ui(16.0F);
        float rowW = this.panelWidth - ui(32.0F);
        float rowY = y + ui(LIST_TOP) - this.scrollOffset;
        for (PlayerRow row : this.rows) {
            if (mouseX >= rowX && mouseX <= rowX + rowW
                    && mouseY >= rowY && mouseY <= rowY + ui(ROW_HEIGHT)) {
                // The universal Tick click of the mod on the player rows
                UiSounds.playClick();
                invite(row);
                return true;
            }
            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Invite Players", "Click a player to send an invitation");
        ModernFont font = ModernFont.get();
        float x = this.panelX;
        float y = this.panelY;

        if (ClientTeamState.MEMBERS.size() >= ClientTeamState.maxMembers) {
            font.drawCentered(graphics, "Your team is full (" + ClientTeamState.MEMBERS.size()
                            + "/" + ClientTeamState.maxMembers + "). Kick a member first.",
                    x + this.panelWidth * 0.5F, y + ui(200.0F),
                    ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.RED);
            return;
        }
        if (this.rows.isEmpty()) {
            font.drawCentered(graphics, "No other players are online right now.",
                    x + this.panelWidth * 0.5F, y + ui(200.0F),
                    ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT_HINT);
            return;
        }

        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);

        float rowX = x + ui(16.0F);
        float rowW = this.panelWidth - ui(32.0F);
        graphics.enableScissor((int) (x + ui(10.0F)), (int) (y + ui(LIST_TOP) - ui(2.0F)),
                (int) (x + this.panelWidth - ui(10.0F)), (int) (y + ui(LIST_BOTTOM)));
        float rowY = y + ui(LIST_TOP) - this.scrollOffset;
        for (PlayerRow row : this.rows) {
            drawRow(graphics, font, rowX, rowY, rowW, row, mouseX, mouseY);
            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = x + this.panelWidth - ui(14.0F);
            ModernGraphics.fillRoundRect(graphics, trackX, y + ui(LIST_TOP), ui(4.0F),
                    viewHeight, 0.0F, ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(18.0F), viewHeight * viewHeight / contentHeight());
            float thumbY = y + ui(LIST_TOP) + (viewHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(4.0F), thumbHeight,
                    0.0F, ModernTheme.SCROLL_THUMB);
        }
    }

    private void drawRow(GuiGraphics graphics, ModernFont font, float x, float rowY, float w,
                         PlayerRow row, float mouseX, float mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w
                && mouseY >= rowY && mouseY <= rowY + ui(ROW_HEIGHT);
        int background = ModernButton.blend(ModernTheme.CARD_BG, ModernTheme.CARD_BG_HOVER,
                hovered ? 1.0F : 0.0F);
        ModernGraphics.fillRoundRect(graphics, x, rowY, w, ui(ROW_HEIGHT),
                ModernTheme.RADIUS_SMALL, background);

        float faceSize = ui(24.0F);
        float faceX = x + ui(10.0F);
        float faceY = rowY + (ui(ROW_HEIGHT) - faceSize) * 0.5F;
        FaceRenderer.drawFace(graphics, row.id(), row.name(), faceX, faceY, faceSize,
                ClientTeamState.teamColor);

        float nameSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        font.draw(graphics, row.name(), faceX + faceSize + ui(10.0F),
                faceY + faceSize * 0.5F + font.ascent(nameSize) * 0.5F, nameSize,
                hovered ? ModernTheme.TEXT : ModernTheme.TEXT_DIM);

        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        String online = "Online";
        float onlineWidth = font.width(online, smallSize);
        font.draw(graphics, online, x + w - ui(12.0F) - onlineWidth,
                faceY + faceSize * 0.5F + font.ascent(smallSize) * 0.5F,
                smallSize, ModernTheme.GREEN);
        Icons.draw(graphics, Icons.Type.PERSON_PLUS,
                x + w - ui(12.0F) - onlineWidth - ui(16.0F),
                faceY + faceSize * 0.5F, ui(12.0F),
                hovered ? ModernTheme.ACCENT : ModernTheme.TEXT_HINT, 1.5F * this.uiScale);
    }

    @Override
    public void onDataUpdated() {
        if (!ClientTeamState.status.isEmpty()) {
            showStatus(ClientTeamState.status,
                    ClientTeamState.status.startsWith("Invitation") ? ModernTheme.GREEN
                            : ModernTheme.TEXT_DIM);
        }
    }
}
