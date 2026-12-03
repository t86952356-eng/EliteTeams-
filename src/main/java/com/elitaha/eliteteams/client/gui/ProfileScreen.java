package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The personal profile screen (480 x 420 design units): the player's
 * framed square face, name and rank above their lifetime stats on this
 * server (total playtime ticking live, total jump count and the
 * messages they sent in their current team).
 *
 * Below the stats sits the experimental avatar frame picker: a 5x2 grid
 * of the ten frame designs, each previewed live with the player's own
 * face inside it and painted in the player's own rank color. Clicking a
 * design applies it immediately to every member profile picture in the
 * players list (the choice is a local preference, saved on the client).
 */
public class ProfileScreen extends EliteScreen {
    private static final int WIDTH = 480;
    private static final int HEIGHT = 420;

    // The frame picker grid: 5 columns, 2 rows
    private static final int GRID_COLS = 5;
    private static final float CELL_W = 72.0F;
    private static final float CELL_H = 36.0F;
    private static final float CELL_GAP = 12.0F;
    private static final float FACE_PREVIEW = 22.0F;

    private final List<float[]> frameCellRects = new ArrayList<>();

    public ProfileScreen() {
        super(Component.literal("Profile"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(180.0F)), Math.round(ui(28.0F)),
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
        drawTitle(graphics, "Profile", null);
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;

        Minecraft minecraft = Minecraft.getInstance();
        String name = minecraft.player != null
                ? minecraft.player.getGameProfile().getName() : "?";
        java.util.UUID selfId = minecraft.player != null ? minecraft.player.getUUID() : null;

        TeamRank rank = ClientTeamState.isOwner ? TeamRank.OWNER : TeamRank.MEMBER;
        ClientTeamState.Member self = ClientTeamState.self();
        if (self != null) {
            rank = self.rank();
        }
        boolean showIcon = self == null || self.showIcon();

        float faceSize = ui(52.0F);
        if (selfId != null) {
            FaceRenderer.drawFace(graphics, selfId, name,
                    centerX - faceSize * 0.5F, this.panelY + ui(64.0F),
                    faceSize, ClientTeamState.teamColor, RankStyle.color(rank));
        }
        font.drawCentered(graphics, name, centerX, this.panelY + ui(142.0F),
                ModernTheme.fs(ModernTheme.FONT_BIG), ModernTheme.TEXT);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        RankStyle.drawLabel(font, graphics, rank, true,
                centerX - RankStyle.labelWidth(font, rank, true, sub, showIcon) * 0.5F,
                this.panelY + ui(162.0F), sub, 1.0F, showIcon);

        // Lifetime stats (live), work even without a team
        float statsY = this.panelY + ui(200.0F);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);

        String played = "Played " + ClientTeamState.formatPlaytime(ClientTeamState.liveSelfPlaytime());
        float w1 = font.width(played, text);
        String jumps = ClientTeamState.selfJumps + " jumps";
        float w2 = font.width(jumps, text);
        float total = w1 + ui(24.0F) + w2;
        float cursorX = centerX - total * 0.5F;

        ModernGraphics.fillRoundRect(graphics, centerX - ui(150.0F), statsY - ui(14.0F),
                ui(300.0F), ui(64.0F), ModernTheme.RADIUS_CARD, ModernTheme.CARD_BG);
        Icons.draw(graphics, Icons.Type.CLOCK, cursorX + ui(6.0F), statsY + ui(8.0F),
                ui(13.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
        font.draw(graphics, played, cursorX + ui(16.0F), statsY + ui(12.0F), text, ModernTheme.TEXT);
        Icons.draw(graphics, Icons.Type.ARROW_UP, centerX + total * 0.5F - w2 - ui(10.0F),
                statsY + ui(8.0F), ui(13.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
        font.draw(graphics, jumps, centerX + total * 0.5F - w2, statsY + ui(12.0F), text,
                ModernTheme.TEXT);

        // Second row: the messages sent in the current team (per team,
        // kept even after leaving and rejoining the team)
        if (ClientTeamState.hasTeam && self != null) {
            String msgs = self.messages() + " messages in this team";
            float msgsWidth = font.width(msgs, small);
            Icons.draw(graphics, Icons.Type.CHAT, centerX - msgsWidth * 0.5F - ui(10.0F),
                    statsY + ui(31.0F), ui(12.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
            font.draw(graphics, msgs, centerX - msgsWidth * 0.5F, statsY + ui(34.0F),
                    small, ModernTheme.TEXT);
        }

        renderFramePicker(graphics, font, mouseX, mouseY, selfId, name, rank);
    }

    /**
     * The experimental frame design picker: the ten designs as a 5x2 grid
     * of live previews (the player's own face inside every design, in
     * the player's rank color). The selected design carries the accent
     * frame; clicking one applies and saves the choice.
     */
    private void renderFramePicker(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY,
                                   java.util.UUID selfId, String name, TeamRank rank) {
        this.frameCellRects.clear();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float tiny = small * 0.85F;
        float centerX = this.panelX + this.panelWidth * 0.5F;

        font.drawCentered(graphics, "Avatar Frame (experimental)", centerX,
                this.panelY + ui(278.0F) + font.ascent(small), small, ModernTheme.TEXT_DIM);

        int selected = ClientFrameStore.style();
        int frameColor = RankStyle.color(rank);
        float gridW = GRID_COLS * CELL_W + (GRID_COLS - 1) * CELL_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(292.0F);
        for (int i = 0; i < FrameStyles.COUNT; i++) {
            int column = i % GRID_COLS;
            int row = i / GRID_COLS;
            float cellX = gridX + ui(column * (CELL_W + CELL_GAP));
            float cellY = gridY + ui(row * (CELL_H + 9.0F));
            float cellW = ui(CELL_W);
            float cellH = ui(CELL_H);
            float[] rect = new float[]{cellX, cellY, cellW, cellH};
            this.frameCellRects.add(rect);
            boolean hover = mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            boolean isSelected = i == selected;
            ModernGraphics.fillRoundRect(graphics, cellX, cellY, cellW, cellH,
                    ModernTheme.RADIUS_CARD,
                    isSelected ? ModernTheme.CARD_BG_HOVER
                            : hover ? ModernButton.blend(ModernTheme.CARD_BG, ModernTheme.CARD_BG_HOVER, 0.5F)
                            : ModernTheme.CARD_BG);
            if (isSelected || hover) {
                ModernGraphics.strokeRoundRect(graphics, cellX + 0.5F, cellY + 0.5F,
                        cellW - 1.0F, cellH - 1.0F, ModernTheme.RADIUS_CARD - 0.5F, ui(1.0F),
                        isSelected ? ModernTheme.ACCENT : ModernTheme.STROKE_FOCUS);
            }
            // The live preview: the player's own face inside the design
            float faceSize = ui(FACE_PREVIEW);
            float faceX = cellX + (cellW - faceSize) * 0.5F;
            float faceY = cellY + ui(3.0F);
            if (selfId != null) {
                FaceRenderer.drawFramedFace(graphics, selfId, name, faceX, faceY, faceSize,
                        ClientTeamState.teamColor, frameColor);
            }
            String label = FrameStyles.NAMES[i];
            float labelWidth = font.width(label, tiny);
            font.draw(graphics, label, cellX + (cellW - labelWidth) * 0.5F,
                    cellY + cellH - ui(9.0F), tiny,
                    isSelected ? ModernTheme.TEXT : ModernTheme.TEXT_HINT);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < this.frameCellRects.size(); i++) {
                float[] rect = this.frameCellRects.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    ClientFrameStore.setStyle(i);
                    showStatus("Frame design: " + FrameStyles.NAMES[i], ModernTheme.TEXT_DIM);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
