package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.PixelButton;
import com.elitaha.eliteteams.client.widget.PixelToggleButton;
import com.elitaha.eliteteams.team.TeamColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The complete classic-Minecraft rebuild of the team settings: the
 * Vanilla pixel design of the owner settings screen. Every interaction
 * stays exactly the shared one - the name field, the color picking,
 * the three switches, the save action, the status line - only the
 * drawing pipeline is replaced.
 *
 * The window is a stone panel with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the title; the name field
 * and the color row are sunken stone surfaces (the field frame lights
 * up gold while writing), the color dropdown is a beveled stone grid
 * of the twenty color squares, the switches are the pixel toggles,
 * and the Save button is a green pixel button carrying the pixel
 * check.
 */
public class VanillaTeamSettingsScreen extends TeamSettingsScreen {
    // The wood header bar and the label strip under it
    private static final float HEADER_H = 30.0F;
    private static final float LABEL_STRIP = 18.0F;

    // The color dropdown grid: 5 columns of the twenty team colors
    private static final int COLOR_COLUMNS = 5;
    private static final float COLOR_SWATCH = 18.0F;
    private static final float COLOR_GAP = 6.0F;

    // The color row and the dropdown hit rectangles (rebuilt per frame)
    private float[] colorRowRect;
    private float[] dropdownRect;
    private final List<float[]> colorSwatchRects = new ArrayList<>();
    private boolean colorDropdownOpen;

    public VanillaTeamSettingsScreen() {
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
        float x = this.panelX;
        float y = this.panelY;
        float fieldX = x + ui(24.0F);
        float fieldWidth = ui(592.0F);

        // The team name field: a sunken stone surface whose frame lights
        // up gold while writing (the shared edit box already carries the
        // pixel styling hooks of the chat input)
        ModernEditBox nameEdit = new ModernEditBox(
                Math.round(fieldX), Math.round(y + ui(74.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)))
                .hint("Team name...")
                .maxLength(24)
                .cornerRadius(0.0F)
                .chatStyle(VanillaStyle.INNER, 0xFF474747, VanillaStyle.GOLD);
        nameEdit.setValue(this.nameText == null ? "" : this.nameText);
        nameEdit.onChange(() -> this.nameText = nameEdit.value());
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);

        PixelToggleButton publicToggle = new PixelToggleButton(
                Math.round(fieldX), Math.round(y + ui(164.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.openTeam, (button, value) -> this.openTeam = value);
        publicToggle.label("Public Team");
        this.addRenderableWidget(publicToggle);

        PixelToggleButton pvpToggle = new PixelToggleButton(
                Math.round(fieldX), Math.round(y + ui(212.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.disablePvp, (button, value) -> this.disablePvp = value);
        pvpToggle.label("Disable PVP");
        this.addRenderableWidget(pvpToggle);

        PixelToggleButton lockToggle = new PixelToggleButton(
                Math.round(fieldX), Math.round(y + ui(260.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.lockRequests, (button, value) -> this.lockRequests = value);
        lockToggle.label("Lock Requests");
        this.addRenderableWidget(lockToggle);

        this.addRenderableWidget(new PixelButton(
                Math.round(fieldX), Math.round(y + ui(320.0F)),
                Math.round(ui(220.0F)), Math.round(ui(34.0F)),
                Component.literal("Save Settings"), button -> saveSettings())
                .kind(PixelButton.Kind.GREEN)
                .glyph(PixelButton.Glyph.CHECK)
                .fontSize(ModernTheme.FONT_SUB));

        this.addRenderableWidget(new PixelButton(
                Math.round(fieldX), Math.round(y + ui(366.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack()));
    }

    /**
     * While the color dropdown is open it swallows every click: a click
     * on a color square picks it, anything else only closes it.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (this.colorDropdownOpen) {
                for (int i = 0; i < this.colorSwatchRects.size(); i++) {
                    float[] rect = this.colorSwatchRects.get(i);
                    if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                            && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                        UiSounds.playClick();
                        this.selectedColor = i;
                        this.colorDropdownOpen = false;
                        return true;
                    }
                }
                this.colorDropdownOpen = false;
                return true;
            }
            if (this.colorRowRect != null
                    && mouseX >= this.colorRowRect[0]
                    && mouseX <= this.colorRowRect[0] + this.colorRowRect[2]
                    && mouseY >= this.colorRowRect[1]
                    && mouseY <= this.colorRowRect[1] + this.colorRowRect[3]) {
                UiSounds.playClick();
                this.colorDropdownOpen = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.colorDropdownOpen) {
            this.colorDropdownOpen = false;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
        // The color dropdown paints above the switches it covers
        drawColorDropdown(graphics, mouseX, mouseY);
        renderStatus(graphics);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float x = this.panelX;
        float y = this.panelY;
        float fieldX = x + ui(24.0F);

        // The dark-wood header bar with the title and the owner-only
        // subtitle in the label strip under it
        float headerX = x + ui(2.0F);
        float headerW = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, headerX, y + ui(2.0F), headerW, ui(HEADER_H));
        float titleSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        String title = "Team Settings";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, titleSize)) * 0.5F,
                y + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(titleSize) * 0.5F,
                titleSize, VanillaStyle.GOLD_BRIGHT);
        font.drawWithShadow(graphics, "Owner only - apply your changes",
                x + this.panelWidth * 0.5F - font.width("Owner only - apply your changes", small) * 0.5F,
                y + ui(HEADER_H) + ui(11.0F), small, VanillaStyle.GRAY);

        // The team name label
        font.drawWithShadow(graphics, "Team Name", fieldX, y + ui(66.0F), small,
                VanillaStyle.GRAY);

        // The color row: a sunken stone field carrying the color square,
        // the color name and the pixel chevron
        font.drawWithShadow(graphics, "Team Color", fieldX, y + ui(114.0F), small,
                VanillaStyle.GRAY);
        float rowY = y + ui(124.0F);
        float rowW = ui(592.0F);
        float rowH = ui(30.0F);
        boolean rowHover = this.colorDropdownOpen
                || (mouseX >= fieldX && mouseX <= fieldX + rowW
                && mouseY >= rowY && mouseY <= rowY + rowH);
        VanillaStyle.fill(graphics, fieldX, rowY, rowW, rowH,
                rowHover ? VanillaStyle.INNER_2 : VanillaStyle.INNER);
        VanillaStyle.pixelBorder(graphics, fieldX, rowY, rowW, rowH,
                rowHover ? VanillaStyle.GOLD : VanillaStyle.BORDER);
        VanillaStyle.bevel(graphics, fieldX + 1, rowY + 1, rowW - 2, rowH - 2,
                VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);
        float baseline = rowY + rowH * 0.5F + font.ascent(text) * 0.5F;
        VanillaStyle.fill(graphics, fieldX + ui(12.0F), rowY + ui(8.0F), ui(14.0F), ui(14.0F),
                TeamColors.color(this.selectedColor));
        VanillaStyle.pixelBorder(graphics, fieldX + ui(12.0F), rowY + ui(8.0F), ui(14.0F), ui(14.0F),
                VanillaStyle.CARD_BORDER);
        String colorName = TeamColors.name(this.selectedColor);
        font.drawWithShadow(graphics, colorName, fieldX + ui(34.0F), baseline, text,
                VanillaStyle.WHITE);
        VanillaStyle.drawChevronDown(graphics, fieldX + rowW - ui(13.0F),
                rowY + rowH * 0.5F - ui(5.0F), ui(10.0F),
                this.colorDropdownOpen ? VanillaStyle.GOLD : VanillaStyle.GRAY_DIM);
        this.colorRowRect = new float[]{fieldX, rowY, rowW, rowH};

        // The switch descriptions under their rows
        font.drawWithShadow(graphics, this.openTeam ? "Anyone can join instantly."
                        : "Joins need an invite or an approved request.",
                fieldX + ui(2.0F), y + ui(196.0F), small,
                this.openTeam ? VanillaStyle.GREEN : VanillaStyle.GRAY_DIM);
        font.drawWithShadow(graphics, "Members of the same team cannot hurt each other.",
                fieldX + ui(2.0F), y + ui(244.0F), small, VanillaStyle.GRAY_DIM);
        font.drawWithShadow(graphics, "Players cannot send join requests to this team.",
                fieldX + ui(2.0F), y + ui(292.0F), small, VanillaStyle.GRAY_DIM);
    }

    /**
     * The color dropdown: a beveled stone grid of the twenty team color
     * squares, painted above the widget layer so it covers the switch
     * rows below it while open.
     */
    private void drawColorDropdown(GuiGraphics graphics, int mouseX, int mouseY) {
        this.colorSwatchRects.clear();
        this.dropdownRect = null;
        if (!this.colorDropdownOpen) {
            return;
        }
        float fieldX = this.panelX + ui(24.0F);
        float rowY = this.panelY + ui(124.0F);
        float rowW = ui(592.0F);
        float rowH = ui(30.0F);
        int rows = (TeamColors.COLORS.length + COLOR_COLUMNS - 1) / COLOR_COLUMNS;
        float swatch = ui(COLOR_SWATCH);
        float gap = ui(COLOR_GAP);
        float gridW = COLOR_COLUMNS * swatch + (COLOR_COLUMNS - 1) * gap;
        float gridH = rows * swatch + (rows - 1) * gap;
        float dropX = fieldX + rowW - gridW - ui(10.0F);
        float dropY = rowY + rowH + ui(4.0F);
        VanillaStyle.fill(graphics, dropX - ui(5.0F), dropY - ui(5.0F),
                gridW + ui(10.0F), gridH + ui(10.0F), VanillaStyle.PANEL);
        VanillaStyle.pixelBorder(graphics, dropX - ui(5.0F), dropY - ui(5.0F),
                gridW + ui(10.0F), gridH + ui(10.0F), VanillaStyle.BORDER);
        VanillaStyle.bevel(graphics, dropX - ui(4.0F), dropY - ui(4.0F),
                gridW + ui(8.0F), gridH + ui(8.0F),
                VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);
        for (int i = 0; i < TeamColors.COLORS.length; i++) {
            int column = i % COLOR_COLUMNS;
            int row = i / COLOR_COLUMNS;
            float swX = dropX + column * (swatch + gap);
            float swY = dropY + row * (swatch + gap);
            boolean selected = i == this.selectedColor;
            boolean hover = mouseX >= swX && mouseX <= swX + swatch
                    && mouseY >= swY && mouseY <= swY + swatch;
            VanillaStyle.fill(graphics, swX, swY, swatch, swatch, TeamColors.COLORS[i]);
            VanillaStyle.pixelBorder(graphics, swX, swY, swatch, swatch,
                    VanillaStyle.CARD_BORDER);
            if (selected) {
                VanillaStyle.pixelBorder(graphics, swX - ui(2.0F), swY - ui(2.0F),
                        swatch + ui(4.0F), swatch + ui(4.0F), VanillaStyle.GOLD);
            } else if (hover) {
                VanillaStyle.pixelBorder(graphics, swX - ui(1.0F), swY - ui(1.0F),
                        swatch + ui(2.0F), swatch + ui(2.0F), VanillaStyle.WHITE);
            }
            this.colorSwatchRects.add(new float[]{swX, swY, swatch, swatch});
        }
        this.dropdownRect = new float[]{dropX - ui(5.0F), dropY - ui(5.0F),
                gridW + ui(10.0F), gridH + ui(10.0F)};
    }

    @Override
    public void onDataUpdated() {
        if (!ClientTeamState.status.isEmpty()) {
            showStatus(ClientTeamState.status,
                    ClientTeamState.status.startsWith("Team settings saved")
                            ? ModernTheme.GREEN : ModernTheme.RED);
        }
    }
}
