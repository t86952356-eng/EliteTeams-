package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ColorSwatch;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.ModernToggleButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The team settings screen for the owner (640 x 420 design units):
 * rename the team, pick a new color from the 20 colors and switch the
 * team between public and private. More settings will be added in a
 * future version. Only the owner can open and save this screen (the
 * server re-checks the permission).
 */
public class TeamSettingsScreen extends EliteScreen {
    private static final int WIDTH = 640;
    private static final int HEIGHT = 420;
    private static final int COLUMNS = 10;

    private String nameText;
    private int selectedColor;
    private boolean openTeam;

    public TeamSettingsScreen() {
        super(Component.literal("Team Settings"), WIDTH, HEIGHT);
        this.nameText = ClientTeamState.teamName;
        this.selectedColor = findColorIndex();
        this.openTeam = ClientTeamState.teamOpen;
    }

    private static int findColorIndex() {
        for (int i = 0; i < TeamColorsHelper.count(); i++) {
            if (ModernTheme.teamColor(i) == ClientTeamState.teamColor) {
                return i;
            }
        }
        return 3;
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        float fieldWidth = ui(240.0F);

        ModernEditBox nameEdit = new ModernEditBox(
                Math.round(x + ui(24.0F)), Math.round(y + ui(76.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)))
                .hint("Team name...")
                .maxLength(24);
        nameEdit.setValue(this.nameText);
        nameEdit.onChange(() -> this.nameText = nameEdit.value());
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);

        float swatchWidth = ui(30.0F);
        float swatchHeight = ui(20.0F);
        float gapX = ui(8.0F);
        float gapY = ui(7.0F);
        float gridWidth = COLUMNS * swatchWidth + (COLUMNS - 1) * gapX;
        float gridHeight = 2.0F * swatchHeight + gapY;
        float gridX = x + this.panelWidth - ui(24.0F) - gridWidth;
        float gridY = y + ui(76.0F) + (ui(30.0F) - gridHeight) * 0.5F;
        for (int i = 0; i < ModernTheme.TEAM_COLORS.length; i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;
            ColorSwatch swatch = new ColorSwatch(
                    Math.round(gridX + column * (swatchWidth + gapX)),
                    Math.round(gridY + row * (swatchHeight + gapY)),
                    Math.round(swatchWidth), Math.round(swatchHeight),
                    i, ModernTheme.TEAM_COLORS[i], selected -> {
                this.selectedColor = selected.colorIndex();
                refreshSwatchSelection();
            });
            swatch.selected(this.selectedColor == i);
            this.addRenderableWidget(swatch);
        }

        ModernToggleButton publicToggle = new ModernToggleButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(212.0F)),
                Math.round(ui(160.0F)), Math.round(ui(24.0F)),
                this.openTeam, (button, value) -> this.openTeam = value)
                .label("Public Team");
        this.addRenderableWidget(publicToggle);

        this.addRenderableWidget(new ModernButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(300.0F)),
                Math.round(ui(220.0F)), Math.round(ui(34.0F)),
                Component.literal("Save Settings"), button -> saveSettings())
                .accent()
                .icon(Icons.Type.CHECK)
                .fontSize(ModernTheme.FONT_SUB));

        this.addRenderableWidget(new ModernButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(344.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT));
    }

    private void refreshSwatchSelection() {
        for (var widget : this.children()) {
            if (widget instanceof ColorSwatch swatch) {
                swatch.selected(swatch.colorIndex() == this.selectedColor);
            }
        }
    }

    private void saveSettings() {
        PacketDistributor.sendToServer(TeamActionPayload.update(
                this.nameText == null ? "" : this.nameText.trim(),
                this.selectedColor, this.openTeam));
    }

    private void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamChatScreen());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Team Settings", "Owner only - apply your changes");
        ModernFont font = ModernFont.get();
        float x = this.panelX;
        float y = this.panelY;
        font.draw(graphics, "Team Name", x + ui(24.0F), y + ui(68.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_DIM);
        font.draw(graphics, "Team Color", x + this.panelWidth - ui(24.0F) - ui(160.0F), y + ui(68.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_DIM);
        font.draw(graphics, this.openTeam ? "Anyone can join instantly."
                        : "Joins need an invite or an approved request.",
                x + ui(24.0F), y + ui(252.0F), ModernTheme.fs(ModernTheme.FONT_SMALL),
                this.openTeam ? ModernTheme.GREEN : ModernTheme.TEXT_HINT);
        font.draw(graphics, "More team settings will be added in future updates.",
                x + ui(24.0F), y + ui(276.0F), ModernTheme.fs(ModernTheme.FONT_SMALL),
                ModernTheme.TEXT_HINT);
    }

    @Override
    public void onDataUpdated() {
        if (!ClientTeamState.status.isEmpty()) {
            showStatus(ClientTeamState.status,
                    ClientTeamState.status.startsWith("Team settings saved")
                            ? ModernTheme.GREEN : ModernTheme.RED);
        }
    }

    /**
     * Small helper so the screen does not depend on the server class.
     */
    private static final class TeamColorsHelper {
        static int count() {
            return ModernTheme.TEAM_COLORS.length;
        }
    }
}
