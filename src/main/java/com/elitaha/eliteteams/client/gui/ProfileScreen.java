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
 * The personal profile screen (480 x 620 design units): the player's
 * framed square face, name and rank above their lifetime stats on this
 * server (total playtime ticking live, total jump count and the
 * messages they sent in their current team).
 *
 * Under the stats live the three personal pickers of the screen, each
 * one a temporary experiment to be narrowed down later:
 *
 * - The UI sound preview: a 5x2 grid of the ten candidate menu sounds
 *   (the current chime plus nine generated ones). Clicking a cell plays
 *   it - a tiny animated equalizer marks the one currently playing - so
 *   the best menu sound can be picked by ear before the list goes away.
 *
 * - The chat theme picker: the five complete designs of the team chat
 *   screen (Vanilla, Aurora, Carbon, Royal and the current Modern
 *   design), each previewed as a miniature of its palette. Clicking one
 *   applies it to the whole chat screen - the Vanilla design swaps in
 *   the complete classic-Minecraft pixel rebuild - and the choice is a
 *   local preference, saved on the client.
 *
 * - The avatar frame picker: a 5x2 grid of the ten frame designs, each
 *   previewed live with the player's own face inside it and painted in
 *   the player's own rank color.
 */
public class ProfileScreen extends EliteScreen {
    private static final int WIDTH = 480;
    private static final int HEIGHT = 620;

    // The sound preview grid: 5 columns, 2 rows
    private static final int GRID_COLS = 5;
    private static final float CELL_W = 72.0F;
    private static final float CELL_H = 36.0F;
    private static final float CELL_GAP = 12.0F;
    private static final float FACE_PREVIEW = 22.0F;

    // The theme picker row: 5 miniature previews side by side
    private static final float THEME_CELL_W = 84.0F;
    private static final float THEME_CELL_H = 50.0F;
    private static final float THEME_GAP = 8.0F;

    // How long the little equalizer of a previewing sound cell plays
    private static final long PLAYING_MARK_MS = 900L;

    private final List<float[]> frameCellRects = new ArrayList<>();
    private final List<float[]> soundCellRects = new ArrayList<>();
    private final List<float[]> themeCellRects = new ArrayList<>();
    private final List<Integer> themeCellIndices = new ArrayList<>();
    private int playingSound = -1;
    private long playingSoundTime;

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
            this.minecraft.setScreen(ChatScreens.chat());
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

        renderSoundPreview(graphics, font, mouseX, mouseY);
        renderThemePicker(graphics, font, mouseX, mouseY);
        renderFramePicker(graphics, font, mouseX, mouseY, selfId, name, rank);
    }

    /**
     * The experimental UI sound preview: the ten candidate menu sounds
     * as a 5x2 grid. Clicking a cell plays its sound and animates a
     * small equalizer on it while it plays, so the candidates can be
     * auditioned by ear and the best one picked.
     */
    private void renderSoundPreview(GuiGraphics graphics, ModernFont font,
                                    int mouseX, int mouseY) {
        this.soundCellRects.clear();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float tiny = small * 0.85F;
        float centerX = this.panelX + this.panelWidth * 0.5F;

        font.drawCentered(graphics, "UI Sound Preview (experimental)", centerX,
                this.panelY + ui(272.0F) + font.ascent(small), small, ModernTheme.TEXT_DIM);

        int names = UiSounds.PREVIEW_NAMES.size();
        float gridW = GRID_COLS * CELL_W + (GRID_COLS - 1) * CELL_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(284.0F);
        long now = System.currentTimeMillis();
        boolean playingAlive = this.playingSound >= 0 && now - this.playingSoundTime < PLAYING_MARK_MS;
        for (int i = 0; i < names; i++) {
            int column = i % GRID_COLS;
            int row = i / GRID_COLS;
            float cellX = gridX + ui(column * (CELL_W + CELL_GAP));
            float cellY = gridY + ui(row * (CELL_H + 9.0F));
            float cellW = ui(CELL_W);
            float cellH = ui(CELL_H);
            this.soundCellRects.add(new float[]{cellX, cellY, cellW, cellH});
            boolean hover = mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            boolean playing = playingAlive && i == this.playingSound;
            ModernGraphics.fillRoundRect(graphics, cellX, cellY, cellW, cellH,
                    ModernTheme.RADIUS_CARD,
                    playing ? ModernTheme.CARD_BG_HOVER
                            : hover ? ModernButton.blend(ModernTheme.CARD_BG, ModernTheme.CARD_BG_HOVER, 0.5F)
                            : ModernTheme.CARD_BG);
            if (playing || hover) {
                ModernGraphics.strokeRoundRect(graphics, cellX + 0.5F, cellY + 0.5F,
                        cellW - 1.0F, cellH - 1.0F, ModernTheme.RADIUS_CARD - 0.5F, ui(1.0F),
                        playing ? ModernTheme.ACCENT : ModernTheme.STROKE_FOCUS);
            }
            // A small speaker glyph that turns into an animated
            // equalizer while the sound plays
            float iconCy = cellY + cellH * 0.34F;
            if (playing) {
                float t = (now - this.playingSoundTime) / 1000.0F;
                for (int bar = 0; bar < 3; bar++) {
                    float h = (3.0F + 3.0F * (0.5F + 0.5F * (float) Math.sin(t * 9.0F + bar * 1.9F)))
                            * this.uiScale;
                    ModernGraphics.fillRoundRect(graphics, cellX + cellW * 0.5F + ui(-8.0F + bar * 6.5F),
                            iconCy - h * 0.5F, ui(3.0F), h, ui(1.5F), ModernTheme.ACCENT);
                }
            } else {
                Icons.draw(graphics, Icons.Type.SPEAKER, cellX + cellW * 0.5F, iconCy,
                        ui(11.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
            }
            String label = (i + 1) + ". " + UiSounds.PREVIEW_NAMES.get(i);
            float labelWidth = font.width(label, tiny);
            font.draw(graphics, label, cellX + (cellW - labelWidth) * 0.5F,
                    cellY + cellH - ui(9.0F), tiny,
                    playing ? ModernTheme.TEXT : ModernTheme.TEXT_HINT);
        }
    }

    /**
     * The chat theme picker: the five complete designs of the team chat
     * screen as a row of miniature live previews (the window panel, the
     * players list strip, two bubbles and the accent underline of every
     * design - the Vanilla design shows its wood header and square
     * pixel plates). Clicking one selects it and the whole chat screen
     * follows it; the newest designs come first and the current classic
     * one last.
     */
    private void renderThemePicker(GuiGraphics graphics, ModernFont font,
                                   int mouseX, int mouseY) {
        this.themeCellRects.clear();
        this.themeCellIndices.clear();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float tiny = small * 0.85F;
        float centerX = this.panelX + this.panelWidth * 0.5F;
        int selected = ClientThemeStore.theme();

        font.drawCentered(graphics, "Chat Theme (experimental)", centerX,
                this.panelY + ui(381.0F) + font.ascent(small), small, ModernTheme.TEXT_DIM);

        int count = ChatThemes.PICKER_ORDER.length;
        float gridW = count * THEME_CELL_W + (count - 1) * THEME_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(393.0F);
        for (int slot = 0; slot < count; slot++) {
            int themeIndex = ChatThemes.PICKER_ORDER[slot];
            ChatTheme theme = ChatThemes.THEMES[themeIndex];
            float cellX = gridX + ui(slot * (THEME_CELL_W + THEME_GAP));
            float cellY = gridY;
            float cellW = ui(THEME_CELL_W);
            float cellH = ui(THEME_CELL_H);
            this.themeCellRects.add(new float[]{cellX, cellY, cellW, cellH});
            this.themeCellIndices.add(themeIndex);
            boolean hover = mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            boolean isSelected = themeIndex == selected;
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

            // The miniature: the design's own window panel carrying a
            // tiny players strip, an incoming and an outgoing bubble and
            // the accent underline of the header - the Vanilla design
            // shows its stone panel, its wood header bar and its square
            // pixel plates instead
            float previewX = cellX + ui(5.0F);
            float previewY = cellY + ui(6.0F);
            float previewW = cellW - ui(10.0F);
            float previewH = ui(26.0F);
            if (theme.vanillaLayout) {
                drawVanillaThemeMini(graphics, previewX, previewY, previewW, previewH);
            } else {
                drawThemeMini(graphics, theme, previewX, previewY, previewW, previewH);
            }

            String label = theme.name + (themeIndex == 0 ? " (current)" : "");
            float labelWidth = font.width(label, tiny);
            font.draw(graphics, label, cellX + (cellW - labelWidth) * 0.5F,
                    cellY + cellH - ui(8.0F), tiny,
                    isSelected ? ModernTheme.TEXT : ModernTheme.TEXT_HINT);
        }
    }

    /**
     * The miniature of a recolor design: rounded or sharp surfaces
     * straight from the theme's own palette.
     */
    private void drawThemeMini(GuiGraphics graphics, ChatTheme theme,
                               float previewX, float previewY, float previewW, float previewH) {
        float radius = Math.min(theme.panelRadius * 0.45F, previewH * 0.5F);
        ModernGraphics.fillRoundRect(graphics, previewX, previewY, previewW, previewH,
                radius, theme.panelBg);
        ModernGraphics.strokeRoundRect(graphics, previewX + 0.5F, previewY + 0.5F,
                previewW - 1.0F, previewH - 1.0F, Math.max(radius - 0.5F, 0.0F),
                ui(1.0F), theme.panelStroke);
        ModernGraphics.fillRoundRect(graphics, previewX + ui(3.0F), previewY + ui(3.0F),
                ui(16.0F), previewH - ui(6.0F), Math.min(radius * 0.6F, 4.0F), theme.sidebarBg);
        ModernGraphics.fillRoundRect(graphics, previewX + ui(22.0F), previewY + ui(4.0F),
                ui(20.0F), ui(8.0F), 2.0F, theme.bubbleIncoming);
        int outgoing = ModernButton.blend(theme.bubbleIncoming, theme.accent, 0.30F);
        ModernGraphics.fillRoundRect(graphics, previewX + previewW - ui(28.0F),
                previewY + ui(14.0F), ui(22.0F), ui(8.0F), 2.0F, outgoing);
        // The accent underline (full width of the miniature when the
        // design draws it across the whole header)
        float accentWidth = theme.headerAccentWidth == 0.0F ? 0.0F
                : theme.headerAccentWidth < 0.0F ? previewW - ui(6.0F)
                : Math.min(ui(theme.headerAccentWidth * 0.45F), previewW - ui(6.0F));
        if (accentWidth > 0.0F) {
            ModernGraphics.fillLine(graphics, previewX + ui(3.0F),
                    previewY + previewH - ui(2.0F), previewX + ui(3.0F) + accentWidth,
                    previewY + previewH - ui(2.0F), ui(1.5F), theme.headerAccent);
        }
    }

    /**
     * The miniature of the Vanilla design: a stone pixel panel with its
     * hard border, the dark-wood header strip with the golden crown
     * mark, the players list strip and the two square message plates.
     */
    private void drawVanillaThemeMini(GuiGraphics graphics,
                                      float previewX, float previewY, float previewW, float previewH) {
        // Stone panel with the near-black hard border
        VanillaStyle.fill(graphics, previewX, previewY, previewW, previewH, VanillaStyle.PANEL);
        VanillaStyle.pixelBorder(graphics, previewX, previewY, previewW, previewH,
                VanillaStyle.BORDER);
        // The wood header strip with the golden crown mark
        VanillaStyle.fill(graphics, previewX + 1.0F, previewY + 1.0F, previewW - 2.0F, ui(6.0F),
                VanillaStyle.WOOD);
        VanillaStyle.fill(graphics, previewX + 1.0F, previewY + ui(6.0F), previewW - 2.0F, 1.0F,
                VanillaStyle.WOOD_DARK);
        VanillaStyle.fill(graphics, previewX + ui(4.0F), previewY + ui(2.0F), ui(3.0F), ui(3.0F),
                VanillaStyle.GOLD);
        // The players list strip
        VanillaStyle.fill(graphics, previewX + ui(3.0F), previewY + ui(9.0F),
                ui(15.0F), previewH - ui(12.0F), VanillaStyle.INNER);
        // An incoming and an outgoing square plate
        VanillaStyle.fill(graphics, previewX + ui(21.0F), previewY + ui(10.0F),
                ui(19.0F), ui(7.0F), VanillaStyle.PLATE);
        VanillaStyle.pixelBorder(graphics, previewX + ui(21.0F), previewY + ui(10.0F),
                ui(19.0F), ui(7.0F), VanillaStyle.CARD_BORDER);
        int outgoing = ModernButton.blend(VanillaStyle.PLATE, VanillaStyle.GREEN, 0.25F);
        VanillaStyle.fill(graphics, previewX + previewW - ui(26.0F), previewY + ui(19.0F),
                ui(21.0F), ui(7.0F), outgoing);
        VanillaStyle.pixelBorder(graphics, previewX + previewW - ui(26.0F), previewY + ui(19.0F),
                ui(21.0F), ui(7.0F), VanillaStyle.CARD_BORDER);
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
                this.panelY + ui(461.0F) + font.ascent(small), small, ModernTheme.TEXT_DIM);

        int selected = ClientFrameStore.style();
        int frameColor = RankStyle.color(rank);
        float gridW = GRID_COLS * CELL_W + (GRID_COLS - 1) * CELL_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(473.0F);
        for (int i = 0; i < FrameStyles.COUNT; i++) {
            int column = i % GRID_COLS;
            int row = i / GRID_COLS;
            float cellX = gridX + ui(column * (CELL_W + CELL_GAP));
            float cellY = gridY + ui(row * (CELL_H + 9.0F));
            float cellW = ui(CELL_W);
            float cellH = ui(CELL_H);
            this.frameCellRects.add(new float[]{cellX, cellY, cellW, cellH});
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
            // 1. The sound preview cells play their candidate sound (a
            // custom sound plays, so no vanilla click is wanted here -
            // these cells are custom-drawn and never produced one)
            for (int i = 0; i < this.soundCellRects.size(); i++) {
                float[] rect = this.soundCellRects.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    UiSounds.playPreview(i);
                    this.playingSound = i;
                    this.playingSoundTime = System.currentTimeMillis();
                    return true;
                }
            }
            // 2. The theme cells select the chat design of the player
            for (int i = 0; i < this.themeCellRects.size(); i++) {
                float[] rect = this.themeCellRects.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    int themeIndex = this.themeCellIndices.get(i);
                    ClientThemeStore.setTheme(themeIndex);
                    showStatus("Chat theme: " + ChatThemes.THEMES[themeIndex].name,
                            ModernTheme.TEXT_DIM);
                    return true;
                }
            }
            // 3. The frame cells keep their picker behavior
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
