package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ColorSwatch;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.ModernToggleButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.team.TeamManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The CreateTeam screen (640 x 420 design units): team name field, the
 * 20 color grid, the public/private switch and the create action.
 * Everything is drawn by the modern smooth renderer.
 */
public class CreateTeamScreen extends EliteScreen {
    private static final int WIDTH = 640;
    private static final int HEIGHT = 420;
    private static final int COLUMNS = 10;

    private String nameText = "";
    private int selectedColor = 3;
    private boolean openTeam = false;

    public CreateTeamScreen() {
        super(Component.literal("Create Team"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        float fieldWidth = ui(240.0F);

        ModernEditBox nameEdit = new ModernEditBox(
                Math.round(x + ui(24.0F)), Math.round(y + ui(76.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)))
                .hint("Type a team name...")
                .maxLength(24);
        nameEdit.setValue(this.nameText);
        nameEdit.onChange(() -> this.nameText = nameEdit.value());
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);

        // Color grid (10 x 2) on the right of the name field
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

        float toggleWidth = ui(160.0F);
        ModernToggleButton publicToggle = new ModernToggleButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(212.0F)),
                Math.round(toggleWidth), Math.round(ui(24.0F)),
                this.openTeam, (button, value) -> this.openTeam = value)
                .label("Public Team");
        this.addRenderableWidget(publicToggle);

        this.addRenderableWidget(new ModernButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(300.0F)),
                Math.round(ui(220.0F)), Math.round(ui(34.0F)),
                Component.literal("Create Team"), button -> attemptCreate())
                .accent()
                .icon(Icons.Type.PLUS)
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

    private void attemptCreate() {
        String name = this.nameText == null ? "" : this.nameText.trim();
        if (name.isEmpty()) {
            showStatus("Type a team name first.", ModernTheme.RED);
            return;
        }
        if (!TeamManager.isValidName(name)) {
            showStatus("Invalid name. Use 3-24 letters, numbers, spaces, - or _.", ModernTheme.RED);
            return;
        }
        PacketDistributor.sendToServer(TeamActionPayload.create(name, this.selectedColor, this.openTeam));
    }

    private void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamScreen());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Create Team", "Set up your new team");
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
        font.draw(graphics, "Max members per team: " + ClientTeamState.maxMembers + ".",
                x + ui(24.0F), y + ui(276.0F), ModernTheme.fs(ModernTheme.FONT_SMALL),
                ModernTheme.TEXT_HINT);
    }

    @Override
    public void onDataUpdated() {
        if (!ClientTeamState.status.isEmpty()) {
            String status = ClientTeamState.status;
            boolean error = status.startsWith("Invalid") || status.startsWith("That team name");
            showStatus(status, error ? ModernTheme.RED : ModernTheme.GREEN);
        }
    }
}
