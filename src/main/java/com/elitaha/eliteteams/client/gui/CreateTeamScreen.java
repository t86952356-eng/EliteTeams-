package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ColorSwatch;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.ModernToggleButton;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The CreateTeam screen (280 x 420): team name field, the 20 color grid,
 * the public/private switch and the create action. Everything is drawn by
 * the modern smooth renderer.
 */
public class CreateTeamScreen extends EliteScreen {
    private static final int WIDTH = 280;
    private static final int HEIGHT = 420;
    private static final int COLUMNS = 5;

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

        ModernEditBox nameEdit = new ModernEditBox(x + 24, y + 76, WIDTH - 48, 30)
                .hint("Type a team name...")
                .maxLength(24);
        nameEdit.setValue(this.nameText);
        nameEdit.onChange(() -> this.nameText = nameEdit.value());
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);

        int swatchWidth = 36;
        int swatchHeight = 22;
        int gapX = 11;
        int gapY = 8;
        int gridWidth = COLUMNS * swatchWidth + (COLUMNS - 1) * gapX;
        int startX = x + (WIDTH - gridWidth) / 2;
        int startY = y + 134;
        for (int i = 0; i < ModernTheme.TEAM_COLORS.length; i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;
            int swatchX = startX + column * (swatchWidth + gapX);
            int swatchY = startY + row * (swatchHeight + gapY);
            ColorSwatch swatch = new ColorSwatch(swatchX, swatchY, swatchWidth, swatchHeight,
                    i, ModernTheme.TEAM_COLORS[i], selected -> {
                this.selectedColor = selected.colorIndex();
                refreshSwatchSelection();
            });
            swatch.selected(this.selectedColor == i);
            this.addRenderableWidget(swatch);
        }

        ModernToggleButton publicToggle = new ModernToggleButton(x + 24, y + 250, WIDTH - 48, 22,
                this.openTeam, (button, value) -> this.openTeam = value)
                .label("Public Team");
        this.addRenderableWidget(publicToggle);

        this.addRenderableWidget(new ModernButton(x + 24, y + 312, WIDTH - 48, 34,
                Component.literal("Create Team"), button -> attemptCreate())
                .accent()
                .icon(com.elitaha.eliteteams.client.modern.Icons.Type.PLUS)
                .fontSize(ModernTheme.FONT_SUB));

        this.addRenderableWidget(new ModernButton(x + 24, y + 356, WIDTH - 48, 26,
                Component.literal("Back"), button -> goBack())
                .icon(com.elitaha.eliteteams.client.modern.Icons.Type.ARROW_LEFT));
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
        if (!com.elitaha.eliteteams.team.TeamManager.isValidName(name)) {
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
        int x = this.panelX;
        int y = this.panelY;
        font.draw(graphics, "Team Name", x + 24, y + 68.0F, ModernTheme.FONT_SMALL, ModernTheme.TEXT_DIM);
        font.draw(graphics, "Team Color", x + 24, y + 126.0F, ModernTheme.FONT_SMALL, ModernTheme.TEXT_DIM);
        font.draw(graphics, this.openTeam ? "Anyone can join instantly." : "Joins need an invite or an approved request.",
                x + 24, y + 284.0F, ModernTheme.FONT_SMALL,
                this.openTeam ? ModernTheme.GREEN : ModernTheme.TEXT_HINT);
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
