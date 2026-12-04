package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ColorNameOption;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.ModernToggleButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The team settings screen for the owner (640 x 440 design units):
 * rename the team, pick a new color with the ColorName picker, switch
 * the team between public and private, toggle friendly-fire PVP
 * protection and lock the team against join requests. Only the owner
 * can open and save this screen (the server re-checks the permission).
 */
public class TeamSettingsScreen extends EliteScreen {
    private static final int WIDTH = 640;
    private static final int HEIGHT = 440;

    // Settings state shared with the Vanilla rebuild of this screen
    // (VanillaTeamSettingsScreen rebuilds the layout but saves through
    // the same fields and the same network action)
    protected String nameText;
    protected int selectedColor;
    protected boolean openTeam;
    protected boolean disablePvp;
    protected boolean lockRequests;
    private ColorNameOption colorOption;

    public TeamSettingsScreen() {
        super(Component.literal("Team Settings"), WIDTH, HEIGHT);
        this.nameText = ClientTeamState.teamName;
        this.selectedColor = findColorIndex();
        this.openTeam = ClientTeamState.teamOpen;
        this.disablePvp = ClientTeamState.disablePvp;
        this.lockRequests = ClientTeamState.requestsLocked;
    }

    private static int findColorIndex() {
        for (int i = 0; i < ModernTheme.TEAM_COLORS.length; i++) {
            if (ModernTheme.teamColor(i) == ClientTeamState.teamColor) {
                return i;
            }
        }
        return 3;
    }

    @Override
    protected void layout() {
        float x = this.panelX;
        float y = this.panelY;
        float fieldX = x + ui(24.0F);
        float fieldWidth = ui(592.0F);

        ModernEditBox nameEdit = new ModernEditBox(
                Math.round(fieldX), Math.round(y + ui(74.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)))
                .hint("Team name...")
                .maxLength(24);
        nameEdit.setValue(this.nameText);
        nameEdit.onChange(() -> this.nameText = nameEdit.value());
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);

        ModernToggleButton publicToggle = new ModernToggleButton(
                Math.round(fieldX), Math.round(y + ui(164.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.openTeam, (button, value) -> this.openTeam = value)
                .label("Public Team")
                .icon(Icons.Type.GLOBE);
        this.addRenderableWidget(publicToggle);

        ModernToggleButton pvpToggle = new ModernToggleButton(
                Math.round(fieldX), Math.round(y + ui(212.0F)),
                Math.round(fieldWidth), Math.round(ui(26.0F)),
                this.disablePvp, (button, value) -> this.disablePvp = value)
                .label("Disable PVP")
                .icon(Icons.Type.SHIELD);
        this.addRenderableWidget(pvpToggle);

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
                Component.literal("Save Settings"), button -> saveSettings())
                .accent()
                .icon(Icons.Type.CHECK)
                .fontSize(ModernTheme.FONT_SUB));

        this.addRenderableWidget(new ModernButton(
                Math.round(fieldX), Math.round(y + ui(366.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT));

        // ColorName picker - added last so its dropdown renders above the
        // rows below it while open.
        this.colorOption = new ColorNameOption(
                Math.round(fieldX), Math.round(y + ui(118.0F)),
                Math.round(fieldWidth), Math.round(ui(30.0F)),
                this.selectedColor, selected -> this.selectedColor = selected);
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

    protected void saveSettings() {
        PacketDistributor.sendToServer(TeamActionPayload.update(
                this.nameText == null ? "" : this.nameText.trim(),
                this.selectedColor, this.openTeam, this.disablePvp, this.lockRequests));
    }

    protected void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(ChatScreens.chat());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Team Settings", "Owner only - apply your changes");
        ModernFont font = ModernFont.get();
        float x = this.panelX;
        float y = this.panelY;
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float textX = x + ui(24.0F) + ModernTheme.fs(ModernTheme.FONT_TEXT) + 4.0F + ui(7.0F);

        font.draw(graphics, "Team Name", x + ui(24.0F), y + ui(66.0F), small, ModernTheme.TEXT_DIM);

        font.draw(graphics, this.openTeam ? "Anyone can join instantly."
                        : "Joins need an invite or an approved request.",
                textX, y + ui(196.0F), small,
                this.openTeam ? ModernTheme.GREEN : ModernTheme.TEXT_HINT);
        font.draw(graphics, "Members of the same team cannot hurt each other.",
                textX, y + ui(244.0F), small, ModernTheme.TEXT_HINT);
        font.draw(graphics, "Players cannot send join requests to this team.",
                textX, y + ui(292.0F), small, ModernTheme.TEXT_HINT);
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
