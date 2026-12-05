package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ColorNameOption;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.ModernToggleButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.team.TeamManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The CreateTeam screen (640 x 440 design units). The options are stacked
 * top to bottom: the team name field first, the ColorName picker (a row
 * that opens a dropdown with all 20 colors and shows the selected color
 * name in its own color), the Public Team switch, the Disable PVP switch
 * (on by default: members of the same team cannot hurt each other) and
 * the Lock Requests switch (off by default: players cannot send join
 * requests). Every option has its own professional icon.
 */
public class CreateTeamScreen extends EliteScreen {
    private static final int WIDTH = 640;
    private static final int HEIGHT = 440;

    // The full creation form state, shared with the Vanilla pixel rebuild
    // (the child swaps the widgets and the drawing, not the logic)
    protected String nameText = "";
    protected int selectedColor = 3;
    protected boolean openTeam = false;
    protected boolean disablePvp = true;
    protected boolean lockRequests = false;
    protected ColorNameOption colorOption;

    public CreateTeamScreen() {
        super(Component.literal("Create Team"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        float x = this.panelX;
        float y = this.panelY;
        float fieldX = x + ui(24.0F);
        float fieldWidth = ui(592.0F);

        // 1. Team name
        ModernEditBox nameEdit = new ModernEditBox(
                Math.round(fieldX), Math.round(y + ui(74.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)))
                .hint("Type a team name...")
                .maxLength(24);
        nameEdit.setValue(this.nameText);
        nameEdit.onChange(() -> this.nameText = nameEdit.value());
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);

        // 2. Public Team
        ModernToggleButton publicToggle = new ModernToggleButton(
                Math.round(fieldX), Math.round(y + ui(164.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.openTeam, (button, value) -> this.openTeam = value)
                .label("Public Team")
                .icon(Icons.Type.GLOBE);
        this.addRenderableWidget(publicToggle);

        // 3. Disable PVP (on by default)
        ModernToggleButton pvpToggle = new ModernToggleButton(
                Math.round(fieldX), Math.round(y + ui(212.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.disablePvp, (button, value) -> this.disablePvp = value)
                .label("Disable PVP")
                .icon(Icons.Type.SHIELD);
        this.addRenderableWidget(pvpToggle);

        // 4. Lock Requests (off by default)
        ModernToggleButton lockToggle = new ModernToggleButton(
                Math.round(fieldX), Math.round(y + ui(260.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.lockRequests, (button, value) -> this.lockRequests = value)
                .label("Lock Requests")
                .icon(Icons.Type.LOCK);
        this.addRenderableWidget(lockToggle);

        this.addRenderableWidget(new ModernButton(
                Math.round(fieldX), Math.round(y + ui(320.0F)),
                Math.round(ui(220.0F)), Math.round(ui(34.0F)),
                Component.literal("Create Team"), button -> attemptCreate())
                .accent()
                .icon(Icons.Type.PLUS)
                .fontSize(ModernTheme.FONT_SUB));

        this.addRenderableWidget(new ModernButton(
                Math.round(fieldX), Math.round(y + ui(366.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT));

        // 5. ColorName picker - added last so its dropdown renders above
        // the rows below it while open.
        this.colorOption = new ColorNameOption(
                Math.round(fieldX), Math.round(y + ui(118.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)),
                this.selectedColor, selected -> {
                    this.selectedColor = selected;
                });
        this.addRenderableWidget(this.colorOption);
    }

    /**
     * While the color dropdown is open it swallows every click: a click
     * on the dropdown picks a color (or closes it), any other click only
     * closes it. No widget behind the dropdown can be activated.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.colorOption != null && this.colorOption.isOpen()) {
            if (this.colorOption.isMouseOver(mouseX, mouseY)) {
                this.colorOption.mouseClicked(mouseX, mouseY, button);
            } else {
                this.colorOption.setOpen(false);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.colorOption != null && this.colorOption.isOpen()) {
            this.colorOption.setOpen(false);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    protected void attemptCreate() {
        String name = this.nameText == null ? "" : this.nameText.trim();
        if (name.isEmpty()) {
            showStatus("Type a team name first.", ModernTheme.RED);
            return;
        }
        if (!TeamManager.isValidName(name)) {
            showStatus("Invalid name. Use 3-24 letters, numbers, spaces, - or _.", ModernTheme.RED);
            return;
        }
        PacketDistributor.sendToServer(TeamActionPayload.create(
                name, this.selectedColor, this.openTeam, this.disablePvp, this.lockRequests));
    }

    protected void goBack() {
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
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float textX = x + ui(24.0F) + ModernTheme.fs(ModernTheme.FONT_TEXT) + 4.0F + ui(7.0F);

        // Option labels above their rows
        font.draw(graphics, "Team Name", x + ui(24.0F), y + ui(66.0F), small, ModernTheme.TEXT_DIM);

        // Option descriptions
        font.draw(graphics, this.openTeam ? "Anyone can join instantly."
                        : "Joins need an invite or an approved request.",
                textX, y + ui(196.0F), small,
                this.openTeam ? ModernTheme.GREEN : ModernTheme.TEXT_HINT);
        font.draw(graphics, "Members of the same team cannot hurt each other.",
                textX, y + ui(244.0F), small, ModernTheme.TEXT_HINT);
        font.draw(graphics, "Players cannot send join requests to this team.",
                textX, y + ui(292.0F), small, ModernTheme.TEXT_HINT);
        font.draw(graphics, "Max members per team: " + ClientTeamState.maxMembers + ".",
                x + ui(24.0F), y + ui(304.0F), small, ModernTheme.TEXT_HINT);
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
