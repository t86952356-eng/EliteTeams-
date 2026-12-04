package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.PixelButton;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The complete classic-Minecraft rebuild of the personal profile: the
 * Vanilla pixel design of the screen opened from the Profile navigation
 * button. Every interaction stays exactly the shared one - the live
 * stats, the sound preview grid, the chat theme picker, the avatar
 * frame picker, the local saves - only the drawing pipeline is
 * replaced.
 *
 * The window is a stone panel with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the title; the framed
 * square face becomes a square pixel face, the stats live in a sunken
 * stone plate, and the three experimental pickers become grids of
 * pixel cells (sunken stone surfaces, a golden ring on the selected
 * cell) - the frame picker previews every design as a pixel frame
 * around the player's face in their rank color.
 */
public class VanillaProfileScreen extends ProfileScreen {
    // The wood header bar
    private static final float HEADER_H = 30.0F;

    // The sound preview grid: 5 columns, 2 rows (shared geometry)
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

    // The picker cells of this rebuild (rebuilt every frame)
    private final List<float[]> pixelSoundCells = new ArrayList<>();
    private final List<float[]> pixelThemeCells = new ArrayList<>();
    private final List<Integer> pixelThemeIndices = new ArrayList<>();
    private final List<float[]> pixelFrameCells = new ArrayList<>();
    private int playingSound = -1;
    private long playingSoundTime;

    public VanillaProfileScreen() {
        super();
    }

    /**
     * The night overlay of the vanilla design over the blurred world.
     */
    @Override
    protected int dimOverlayColor() {
        return 0x80000000;
    }

    @Override
    protected void layout() {
        this.addRenderableWidget(new PixelButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(180.0F)), Math.round(ui(28.0F)),
                Component.literal("Back"), button -> goBack()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // 1. The sound preview cells play their candidate sound - a
            // custom sound plays, so no extra tick on top of it
            for (int i = 0; i < this.pixelSoundCells.size(); i++) {
                float[] rect = this.pixelSoundCells.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    UiSounds.playPreview(i);
                    this.playingSound = i;
                    this.playingSoundTime = System.currentTimeMillis();
                    return true;
                }
            }
            // 2. The theme cells select the chat design of the player
            for (int i = 0; i < this.pixelThemeCells.size(); i++) {
                float[] rect = this.pixelThemeCells.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    int themeIndex = this.pixelThemeIndices.get(i);
                    UiSounds.playClick();
                    ClientThemeStore.setTheme(themeIndex);
                    showStatus("Chat theme: " + ChatThemes.THEMES[themeIndex].name,
                            ModernTheme.TEXT_DIM);
                    return true;
                }
            }
            // 3. The frame cells keep their picker behavior
            for (int i = 0; i < this.pixelFrameCells.size(); i++) {
                float[] rect = this.pixelFrameCells.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    UiSounds.playClick();
                    ClientFrameStore.setStyle(i);
                    showStatus("Frame design: " + FrameStyles.NAMES[i], ModernTheme.TEXT_DIM);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * The full pixel pipeline: the vanilla blur, the night dim, the
     * stone window with the wood header, the content, the widgets and
     * the shared status line.
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            renderBlurredBackground(partialTick);
        }
        graphics.fill(0, 0, this.width, this.height, dimOverlayColor());

        VanillaStyle.fill(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, VanillaStyle.PANEL);
        VanillaStyle.pixelBorder(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, VanillaStyle.BORDER);
        VanillaStyle.bevel(graphics, this.panelX + 1.0F, this.panelY + 1.0F,
                this.panelWidth - 2.0F, this.panelHeight - 2.0F,
                VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        renderStatus(graphics);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;

        // The dark-wood header bar with the title
        float headerX = this.panelX + ui(2.0F);
        float headerW = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, headerX, this.panelY + ui(2.0F), headerW, ui(HEADER_H));
        float titleSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        font.drawWithShadow(graphics, "Profile",
                headerX + (headerW - font.width("Profile", titleSize)) * 0.5F,
                this.panelY + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(titleSize) * 0.5F,
                titleSize, VanillaStyle.GOLD_BRIGHT);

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

        // The square pixel face, the name and the rank under it
        float faceSize = ui(52.0F);
        if (selfId != null) {
            VanillaStyle.drawPixelFace(graphics, selfId, name,
                    centerX - faceSize * 0.5F, this.panelY + ui(56.0F), faceSize,
                    ClientTeamState.teamColor);
        }
        float big = ModernTheme.fs(ModernTheme.FONT_BIG);
        font.drawWithShadow(graphics, name,
                centerX - font.width(name, big) * 0.5F, this.panelY + ui(124.0F), big,
                VanillaStyle.WHITE);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        RankStyle.drawLabelShadow(font, graphics, rank, true,
                centerX - RankStyle.labelWidth(font, rank, true, sub, showIcon) * 0.5F,
                this.panelY + ui(146.0F), sub, 1.0F, showIcon);

        // Lifetime stats (live), work even without a team: a sunken
        // stone plate carrying the two centered lines
        float statsY = this.panelY + ui(168.0F);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);
        VanillaStyle.sunken(graphics, centerX - ui(150.0F), statsY,
                ui(300.0F), ui(66.0F), VanillaStyle.INNER);

        String played = ClientTeamState.formatPlaytime(ClientTeamState.liveSelfPlaytime());
        String jumps = String.valueOf(ClientTeamState.selfJumps);
        float gap = ui(10.0F);
        float line1 = font.width("Played ", text) + font.width(played, text) + gap
                + font.width(jumps, text) + font.width(" jumps", text);
        float cursorX = centerX - line1 * 0.5F;
        float baseline = statsY + ui(22.0F);
        cursorX = font.drawWithShadow(graphics, "Played ", cursorX, baseline, text,
                VanillaStyle.GRAY);
        cursorX = font.drawWithShadow(graphics, played, cursorX, baseline, text,
                VanillaStyle.WHITE);
        cursorX += gap;
        cursorX = font.drawWithShadow(graphics, jumps, cursorX, baseline, text,
                VanillaStyle.WHITE);
        font.drawWithShadow(graphics, " jumps", cursorX, baseline, text, VanillaStyle.GRAY);

        if (ClientTeamState.hasTeam && self != null) {
            String msgs = self.messages() + " messages in this team";
            font.drawWithShadow(graphics, msgs,
                    centerX - font.width(msgs, text) * 0.5F, statsY + ui(46.0F), text,
                    VanillaStyle.WHITE);
        }

        renderSoundPreview(graphics, font, mouseX, mouseY);
        renderThemePicker(graphics, font, mouseX, mouseY);
        renderFramePicker(graphics, font, mouseX, mouseY, selfId, name, rank);
    }

    /**
     * The experimental UI sound preview as a grid of pixel cells: a
     * sunken stone surface carrying the little equalizer (a static trio
     * while idle, an animated gold trio while playing) above the
     * numbered candidate name.
     */
    private void renderSoundPreview(GuiGraphics graphics, ModernFont font,
                                    int mouseX, int mouseY) {
        this.pixelSoundCells.clear();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float tiny = small * 0.85F;
        float centerX = this.panelX + this.panelWidth * 0.5F;

        drawCenteredShadow(font, graphics, "UI Sound Preview (experimental)", centerX,
                this.panelY + ui(256.0F), small, VanillaStyle.GRAY);

        int names = UiSounds.PREVIEW_NAMES.size();
        float gridW = GRID_COLS * CELL_W + (GRID_COLS - 1) * CELL_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(266.0F);
        long now = System.currentTimeMillis();
        boolean playingAlive = this.playingSound >= 0 && now - this.playingSoundTime < PLAYING_MARK_MS;
        for (int i = 0; i < names; i++) {
            int column = i % GRID_COLS;
            int row = i / GRID_COLS;
            float cellX = gridX + ui(column * (CELL_W + CELL_GAP));
            float cellY = gridY + ui(row * (CELL_H + 9.0F));
            float cellW = ui(CELL_W);
            float cellH = ui(CELL_H);
            this.pixelSoundCells.add(new float[]{cellX, cellY, cellW, cellH});
            boolean hover = mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            boolean playing = playingAlive && i == this.playingSound;
            VanillaStyle.fill(graphics, cellX, cellY, cellW, cellH,
                    playing ? VanillaStyle.PLATE
                            : hover ? VanillaStyle.INNER_2 : VanillaStyle.INNER);
            VanillaStyle.pixelBorder(graphics, cellX, cellY, cellW, cellH,
                    playing ? VanillaStyle.GOLD : VanillaStyle.CARD_BORDER);
            VanillaStyle.bevel(graphics, cellX + 1, cellY + 1, cellW - 2, cellH - 2,
                    VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);

            // The little equalizer: a static gray trio while idle, an
            // animated gold trio while the sound plays
            float iconW = ui(13.0F);
            float iconH = ui(11.0F);
            float iconX = cellX + (cellW - iconW) * 0.5F;
            float iconY = cellY + ui(7.0F);
            if (playing) {
                float t = (now - this.playingSoundTime) / 1000.0F;
                float a = 0.35F + 0.55F * (0.5F + 0.5F * (float) Math.sin(t * 9.0F));
                float b = 0.35F + 0.55F * (0.5F + 0.5F * (float) Math.sin(t * 9.0F + 1.9F));
                float c = 0.35F + 0.55F * (0.5F + 0.5F * (float) Math.sin(t * 9.0F + 3.8F));
                VanillaStyle.drawEqualizer(graphics, iconX, iconY, iconW, iconH, a, b, c,
                        VanillaStyle.GOLD);
            } else {
                VanillaStyle.drawEqualizer(graphics, iconX, iconY, iconW, iconH,
                        0.45F, 0.95F, 0.65F, VanillaStyle.GRAY_DIM);
            }
            String label = (i + 1) + ". " + UiSounds.PREVIEW_NAMES.get(i);
            font.drawWithShadow(graphics, label,
                    cellX + (cellW - font.width(label, tiny)) * 0.5F,
                    cellY + cellH - ui(9.0F), tiny,
                    playing ? VanillaStyle.WHITE : VanillaStyle.GRAY_DIM);
        }
    }

    /**
     * The chat theme picker as a row of pixel cells carrying the
     * miniature previews: the Vanilla design shows its stone panel,
     * wood header and pixel-round plates, every other design keeps its
     * own miniature (it previews that design, not this one). Clicking
     * one selects it - the whole chat family follows it.
     */
    private void renderThemePicker(GuiGraphics graphics, ModernFont font,
                                   int mouseX, int mouseY) {
        this.pixelThemeCells.clear();
        this.pixelThemeIndices.clear();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float tiny = small * 0.85F;
        float centerX = this.panelX + this.panelWidth * 0.5F;
        int selected = ClientThemeStore.theme();

        drawCenteredShadow(font, graphics, "Chat Theme (experimental)", centerX,
                this.panelY + ui(368.0F), small, VanillaStyle.GRAY);

        int count = ChatThemes.PICKER_ORDER.length;
        float gridW = count * THEME_CELL_W + (count - 1) * THEME_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(378.0F);
        for (int slot = 0; slot < count; slot++) {
            int themeIndex = ChatThemes.PICKER_ORDER[slot];
            ChatTheme theme = ChatThemes.THEMES[themeIndex];
            float cellX = gridX + ui(slot * (THEME_CELL_W + THEME_GAP));
            float cellY = gridY;
            float cellW = ui(THEME_CELL_W);
            float cellH = ui(THEME_CELL_H);
            this.pixelThemeCells.add(new float[]{cellX, cellY, cellW, cellH});
            this.pixelThemeIndices.add(themeIndex);
            boolean hover = mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            boolean isSelected = themeIndex == selected;
            VanillaStyle.fill(graphics, cellX, cellY, cellW, cellH,
                    isSelected ? VanillaStyle.PLATE
                            : hover ? VanillaStyle.INNER_2 : VanillaStyle.INNER);
            VanillaStyle.pixelBorder(graphics, cellX, cellY, cellW, cellH,
                    isSelected ? VanillaStyle.GOLD : VanillaStyle.CARD_BORDER);
            VanillaStyle.bevel(graphics, cellX + 1, cellY + 1, cellW - 2, cellH - 2,
                    VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);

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
            font.drawWithShadow(graphics, label,
                    cellX + (cellW - font.width(label, tiny)) * 0.5F,
                    cellY + cellH - ui(8.0F), tiny,
                    isSelected ? VanillaStyle.WHITE : VanillaStyle.GRAY_DIM);
        }
    }

    /**
     * The miniature of a recolor design: rounded or sharp surfaces
     * straight from the theme's own palette (the same preview the
     * modern profile shows, inside the pixel cell chrome).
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
     * mark, the players list strip and the two pixel-round message
     * plates.
     */
    private void drawVanillaThemeMini(GuiGraphics graphics,
                                      float previewX, float previewY, float previewW, float previewH) {
        VanillaStyle.fill(graphics, previewX, previewY, previewW, previewH, VanillaStyle.PANEL);
        VanillaStyle.pixelBorder(graphics, previewX, previewY, previewW, previewH,
                VanillaStyle.BORDER);
        VanillaStyle.fill(graphics, previewX + 1.0F, previewY + 1.0F, previewW - 2.0F, ui(6.0F),
                VanillaStyle.WOOD);
        VanillaStyle.fill(graphics, previewX + 1.0F, previewY + ui(6.0F), previewW - 2.0F, 1.0F,
                VanillaStyle.WOOD_DARK);
        VanillaStyle.fill(graphics, previewX + ui(4.0F), previewY + ui(2.0F), ui(3.0F), ui(3.0F),
                VanillaStyle.GOLD);
        VanillaStyle.fill(graphics, previewX + ui(3.0F), previewY + ui(9.0F),
                ui(15.0F), previewH - ui(12.0F), VanillaStyle.INNER);
        VanillaStyle.pixelRoundPlate(graphics, previewX + ui(21.0F), previewY + ui(10.0F),
                ui(19.0F), ui(7.0F), VanillaStyle.PLATE, VanillaStyle.CARD_BORDER);
        int outgoing = ModernButton.blend(VanillaStyle.PLATE, VanillaStyle.GREEN, 0.25F);
        VanillaStyle.pixelRoundPlate(graphics, previewX + previewW - ui(26.0F),
                previewY + ui(19.0F), ui(21.0F), ui(7.0F), outgoing, VanillaStyle.CARD_BORDER);
    }

    /**
     * The experimental frame design picker as a grid of pixel cells:
     * the player's square pixel face wrapped in the pixel reading of
     * every design, painted in the player's rank color. The selected
     * design carries the golden ring.
     */
    private void renderFramePicker(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY,
                                   java.util.UUID selfId, String name, TeamRank rank) {
        this.pixelFrameCells.clear();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float tiny = small * 0.85F;
        float centerX = this.panelX + this.panelWidth * 0.5F;

        drawCenteredShadow(font, graphics, "Avatar Frame (experimental)", centerX,
                this.panelY + ui(448.0F), small, VanillaStyle.GRAY);

        int selected = ClientFrameStore.style();
        int frameColor = RankStyle.color(rank);
        float gridW = GRID_COLS * CELL_W + (GRID_COLS - 1) * CELL_GAP;
        float gridX = centerX - ui(gridW) * 0.5F;
        float gridY = this.panelY + ui(458.0F);
        for (int i = 0; i < FrameStyles.COUNT; i++) {
            int column = i % GRID_COLS;
            int row = i / GRID_COLS;
            float cellX = gridX + ui(column * (CELL_W + CELL_GAP));
            float cellY = gridY + ui(row * (CELL_H + 9.0F));
            float cellW = ui(CELL_W);
            float cellH = ui(CELL_H);
            this.pixelFrameCells.add(new float[]{cellX, cellY, cellW, cellH});
            boolean hover = mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            boolean isSelected = i == selected;
            VanillaStyle.fill(graphics, cellX, cellY, cellW, cellH,
                    isSelected ? VanillaStyle.PLATE
                            : hover ? VanillaStyle.INNER_2 : VanillaStyle.INNER);
            VanillaStyle.pixelBorder(graphics, cellX, cellY, cellW, cellH,
                    isSelected ? VanillaStyle.GOLD : VanillaStyle.CARD_BORDER);
            VanillaStyle.bevel(graphics, cellX + 1, cellY + 1, cellW - 2, cellH - 2,
                    VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);
            // The live preview: the player's pixel face wrapped in the
            // pixel reading of the design, in the rank color
            float faceSize = ui(FACE_PREVIEW);
            float faceX = cellX + (cellW - faceSize) * 0.5F;
            float faceY = cellY + ui(4.0F);
            if (selfId != null) {
                VanillaStyle.drawPixelFace(graphics, selfId, name, faceX, faceY, faceSize,
                        frameColor);
                drawPixelFramePreview(graphics, i, faceX, faceY, faceSize, frameColor);
            }
            String label = FrameStyles.NAMES[i];
            font.drawWithShadow(graphics, label,
                    cellX + (cellW - font.width(label, tiny)) * 0.5F,
                    cellY + cellH - ui(9.0F), tiny,
                    isSelected ? VanillaStyle.WHITE : VanillaStyle.GRAY_DIM);
        }
    }

    /**
     * The pixel reading of one frame design around a square face: every
     * design of the smooth picker gets a hard-square counterpart built
     * from the same idea (thin ring, bold ring, double line, corner
     * brackets, royal band, glow halo, side ticks, framed mat, dashed
     * ring, diamond pin).
     */
    private void drawPixelFramePreview(GuiGraphics graphics, int style,
                                       float x, float y, float size, int color) {
        switch (Math.clamp(style, 0, 9)) {
            case 0 -> VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
            case 1 -> {
                // Bold: a two-pixel ring
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
                VanillaStyle.pixelBorder(graphics, x + 1.0F, y + 1.0F, size - 2.0F, size - 2.0F,
                        color);
            }
            case 2 -> {
                // Double line: a ring with an inset ring
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
                VanillaStyle.pixelBorder(graphics, x + 3.0F, y + 3.0F, size - 6.0F, size - 6.0F,
                        color);
            }
            case 3 -> {
                // Corner brackets: a thin ring with thick L brackets
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
                float len = size * 0.3F;
                float t = 2.0F;
                VanillaStyle.fill(graphics, x, y, len, t, color);
                VanillaStyle.fill(graphics, x, y, t, len, color);
                VanillaStyle.fill(graphics, x + size - len, y, len, t, color);
                VanillaStyle.fill(graphics, x + size - t, y, t, len, color);
                VanillaStyle.fill(graphics, x, y + size - t, len, t, color);
                VanillaStyle.fill(graphics, x, y + size - len, t, len, color);
                VanillaStyle.fill(graphics, x + size - len, y + size - t, len, t, color);
                VanillaStyle.fill(graphics, x + size - t, y + size - len, t, len, color);
            }
            case 4 -> {
                // Royal: a bold ring with a darker inner line
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
                VanillaStyle.pixelBorder(graphics, x + 1.0F, y + 1.0F, size - 2.0F, size - 2.0F,
                        ModernButton.blend(color, 0xFF000000, 0.45F));
            }
            case 5 -> {
                // Soft glow: a translucent halo ring outside the ring
                VanillaStyle.pixelBorder(graphics, x - 2.0F, y - 2.0F, size + 4.0F, size + 4.0F,
                        (color & 0x66FFFFFF) | (color & 0xFF000000));
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
            }
            case 6 -> {
                // Side ticks: a ring with four mid-edge ticks
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
                float mid = (size - 4.0F) * 0.5F;
                VanillaStyle.fill(graphics, x + mid, y - 2.0F, 4.0F, 2.0F, color);
                VanillaStyle.fill(graphics, x + mid, y + size, 4.0F, 2.0F, color);
                VanillaStyle.fill(graphics, x - 2.0F, y + mid, 2.0F, 4.0F, color);
                VanillaStyle.fill(graphics, x + size, y + mid, 2.0F, 4.0F, color);
            }
            case 7 -> {
                // Framed mat: a filled band behind the ring
                VanillaStyle.fill(graphics, x - 2.0F, y - 2.0F, size + 4.0F, size + 4.0F,
                        ModernButton.blend(0xFF141414, color, 0.28F));
                VanillaStyle.pixelBorder(graphics, x - 2.0F, y - 2.0F, size + 4.0F, size + 4.0F,
                        color);
                VanillaStyle.pixelBorder(graphics, x, y, size, size,
                        ModernButton.blend(color, 0xFF000000, 0.35F));
            }
            case 8 -> {
                // Dashed: a two-on two-off dashed ring
                float seg = 4.0F;
                for (float px = 0.0F; px < size; px += seg) {
                    VanillaStyle.fill(graphics, x + px, y, 2.0F, 1.0F, color);
                    VanillaStyle.fill(graphics, x + px, y + size - 1.0F, 2.0F, 1.0F, color);
                }
                for (float py = 0.0F; py < size; py += seg) {
                    VanillaStyle.fill(graphics, x, y + py, 1.0F, 2.0F, color);
                    VanillaStyle.fill(graphics, x + size - 1.0F, y + py, 1.0F, 2.0F, color);
                }
            }
            default -> {
                // Diamond pin: a ring with a small diamond at the top
                VanillaStyle.pixelBorder(graphics, x, y, size, size, color);
                float cx = x + size * 0.5F - 2.0F;
                float cy = y - 3.0F;
                VanillaStyle.fill(graphics, cx + 1.5F, cy, 1.0F, 1.0F, VanillaStyle.GOLD);
                VanillaStyle.fill(graphics, cx + 0.5F, cy + 1.0F, 3.0F, 1.0F, VanillaStyle.GOLD);
                VanillaStyle.fill(graphics, cx, cy + 2.0F, 4.0F, 1.0F, VanillaStyle.GOLD);
                VanillaStyle.fill(graphics, cx + 0.5F, cy + 3.0F, 3.0F, 1.0F, VanillaStyle.GOLD);
                VanillaStyle.fill(graphics, cx + 1.5F, cy + 4.0F, 1.0F, 1.0F, VanillaStyle.GOLD);
            }
        }
    }

    /**
     * A centered line carrying the classic one-pixel text shadow.
     */
    private static void drawCenteredShadow(ModernFont font, GuiGraphics graphics, String text,
                                           float centerX, float baseline, float size, int color) {
        font.drawWithShadow(graphics, text, centerX - font.width(text, size) * 0.5F,
                baseline, size, color);
    }
}
