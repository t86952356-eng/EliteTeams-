package com.elitaha.eliteteams.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The EliteTeams menu: a large black panel with borders.
 * Main panel with the core buttons, create panel with a text field,
 * and invite panel with all online players.
 */
public class TeamScreen extends Screen {
    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 210;
    private static final int PANEL_MAIN = 0;
    private static final int PANEL_CREATE = 1;
    private static final int PANEL_INVITE = 2;

    private static final int PLAYERS_PER_PAGE = 5;

    private static final int COLOR_TITLE = 0xFFFFAA00;
    private static final int COLOR_SUBTITLE = 0xFF9E9E9E;
    private static final int COLOR_HINT = 0xFF707070;
    private static final int COLOR_FOOTER = 0xFF4E4E4E;
    private static final int COLOR_SUCCESS = 0xFF55FF55;

    private final int initialPanel;
    private boolean started;
    private int panel;
    private int panelX;
    private int panelY;
    private String nameText = "";
    private String status = "";
    private List<String> playerNames = List.of();
    private int page;

    public TeamScreen(int panel) {
        super(Component.literal("EliteTeams"));
        this.initialPanel = panel;
    }

    @Override
    protected void init() {
        this.panelX = (this.width - PANEL_WIDTH) / 2;
        this.panelY = (this.height - PANEL_HEIGHT) / 2;
        this.playerNames = collectPlayerNames();
        if (!this.started) {
            this.panel = this.initialPanel;
            this.started = true;
        }
        this.rebuild();
    }

    private void rebuild() {
        this.clearWidgets();
        switch (this.panel) {
            case PANEL_CREATE -> this.layoutCreate();
            case PANEL_INVITE -> this.layoutInvite();
            default -> this.layoutMain();
        }
    }

    private void layoutMain() {
        this.addRenderableWidget(Button.builder(Component.literal("Create Team"), button -> this.switchPanel(PANEL_CREATE))
                .bounds(this.panelX + 15, this.panelY + 44, 210, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Invite Player"), button -> this.switchPanel(PANEL_INVITE))
                .bounds(this.panelX + 15, this.panelY + 70, 102, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("My Team"), button -> {
                    this.onClose();
                    sendCommand("EliteTeams info");
                })
                .bounds(this.panelX + 123, this.panelY + 70, 102, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Leave Team"), button -> {
                    this.onClose();
                    sendCommand("EliteTeams leave");
                })
                .bounds(this.panelX + 15, this.panelY + 96, 102, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(this.panelX + 123, this.panelY + 96, 102, 20).build());
    }

    private void layoutCreate() {
        EditBox nameEdit = new EditBox(this.font, this.panelX + 15, this.panelY + 48, 210, 16, Component.literal("Team Name"));
        nameEdit.setMaxLength(32);
        nameEdit.setValue(this.nameText);
        this.addRenderableWidget(nameEdit);
        this.setInitialFocus(nameEdit);
        this.addRenderableWidget(Button.builder(Component.literal("Create Team"), button -> {
                    String name = nameEdit.getValue().trim();
                    if (name.isEmpty()) {
                        this.status = "Type a team name first.";
                        return;
                    }
                    this.nameText = name;
                    this.onClose();
                    sendCommand("EliteTeams create " + name);
                })
                .bounds(this.panelX + 15, this.panelY + 96, 210, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> this.switchPanel(PANEL_MAIN))
                .bounds(this.panelX + 15, this.panelY + 122, 210, 20).build());
    }

    private void layoutInvite() {
        int pages = Math.max(1, (this.playerNames.size() + PLAYERS_PER_PAGE - 1) / PLAYERS_PER_PAGE);
        this.page = Math.min(this.page, pages - 1);
        int first = this.page * PLAYERS_PER_PAGE;
        int y = this.panelY + 42;
        for (int i = 0; i < PLAYERS_PER_PAGE; i++) {
            int index = first + i;
            if (index >= this.playerNames.size()) {
                break;
            }
            String name = this.playerNames.get(index);
            this.addRenderableWidget(Button.builder(Component.literal(name), button -> {
                        sendCommand("EliteTeams invite " + name);
                        this.status = "Invite sent to " + name;
                    })
                    .bounds(this.panelX + 15, y + i * 24, 210, 20).build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("<"), button -> {
                    this.page = Math.max(0, this.page - 1);
                    this.rebuild();
                })
                .bounds(this.panelX + 15, this.panelY + 164, 30, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> this.switchPanel(PANEL_MAIN))
                .bounds(this.panelX + 53, this.panelY + 164, 134, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), button -> {
                    this.page = Math.min(pages - 1, this.page + 1);
                    this.rebuild();
                })
                .bounds(this.panelX + 195, this.panelY + 164, 30, 20).build());
    }

    private void switchPanel(int panel) {
        this.panel = panel;
        this.page = 0;
        this.status = "";
        this.rebuild();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x90000000);
        this.drawPanelFrame(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.drawPanelText(graphics);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // the custom panel draws its own background
    }

    private void drawPanelFrame(GuiGraphics graphics) {
        int x = this.panelX;
        int y = this.panelY;
        int w = PANEL_WIDTH;
        int h = PANEL_HEIGHT;
        graphics.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF0F0F0F);
        graphics.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFC68A00);
        graphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF333333);
        graphics.fill(x, y, x + w, y + h, 0xFF000000);
        graphics.fill(x - 3, y - 3, x + 5, y + 5, 0xFFC68A00);
        graphics.fill(x + w - 5, y - 3, x + w + 3, y + 5, 0xFFC68A00);
        graphics.fill(x - 3, y + h - 5, x + 5, y + h + 3, 0xFFC68A00);
        graphics.fill(x + w - 5, y + h - 5, x + w + 3, y + h + 3, 0xFFC68A00);
    }

    private void drawPanelText(GuiGraphics graphics) {
        int centerX = this.width / 2;
        int x = this.panelX;
        int y = this.panelY;
        graphics.drawCenteredString(this.font, "EliteTeams", centerX, y + 14, COLOR_TITLE);
        switch (this.panel) {
            case PANEL_CREATE -> {
                graphics.drawCenteredString(this.font, "Create a Team", centerX, y + 28, COLOR_SUBTITLE);
                graphics.drawCenteredString(this.font, "Type a team name (3-24 characters)", centerX, y + 70, COLOR_HINT);
                graphics.drawCenteredString(this.font, "Allowed: letters, numbers, spaces, - _", centerX, y + 80, COLOR_HINT);
                graphics.drawCenteredString(this.font, "You become the team owner", centerX, y + 152, COLOR_HINT);
            }
            case PANEL_INVITE -> {
                graphics.drawCenteredString(this.font, "Invite a Player", centerX, y + 28, COLOR_SUBTITLE);
                int pages = Math.max(1, (this.playerNames.size() + PLAYERS_PER_PAGE - 1) / PLAYERS_PER_PAGE);
                String pageLabel = (this.page + 1) + " / " + pages;
                graphics.drawString(this.font, pageLabel, x + PANEL_WIDTH - 15 - this.font.width(pageLabel), y + 28, COLOR_SUBTITLE);
                if (this.playerNames.isEmpty()) {
                    graphics.drawCenteredString(this.font, "No other players are online.", centerX, y + 92, COLOR_HINT);
                }
                if (!this.status.isEmpty()) {
                    graphics.drawCenteredString(this.font, this.status, centerX, y + 196, COLOR_SUCCESS);
                }
            }
            default -> {
                graphics.drawCenteredString(this.font, "Team Management", centerX, y + 28, COLOR_SUBTITLE);
                graphics.drawCenteredString(this.font, "You can also use /EliteTeams commands", centerX, y + 128, COLOR_HINT);
                graphics.drawCenteredString(this.font, "Leaving as owner disbands the team", centerX, y + 142, COLOR_HINT);
            }
        }
        if (this.panel != PANEL_INVITE || this.status.isEmpty()) {
            graphics.drawCenteredString(this.font, "EliteTeams by EliteTaha", centerX, y + 196, COLOR_FOOTER);
        }
    }

    private static List<String> collectPlayerNames() {
        List<String> names = new ArrayList<>();
        Minecraft minecraft = Minecraft.getInstance();
        String selfName = minecraft.player != null ? minecraft.player.getGameProfile().getName() : "";
        if (minecraft.getConnection() != null) {
            for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
                String name = info.getProfile().getName();
                if (name != null && !name.equalsIgnoreCase(selfName)) {
                    names.add(name);
                }
            }
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private static void sendCommand(String command) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.connection != null) {
            minecraft.player.connection.sendCommand(command);
        }
    }
}
