package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

/**
 * The main team screen (340 x 420): a private group chat for the team.
 * Every message is a smooth card with the sender's round skin face, the
 * sender name and rank in parentheses (Owner gold / Member gray), and the
 * message text. The owner gets a join-requests button with a red badge.
 */
public class TeamChatScreen extends EliteScreen {
    private static final int WIDTH = 340;
    private static final int HEIGHT = 420;
    private static final int TOP = 62;
    private static final int BOTTOM = 336;
    private static final float CARD_HEIGHT = 48.0F;
    private static final float CARD_SPACING = 7.0F;

    private ModernEditBox input;
    private float scrollOffset;
    private boolean followBottom = true;

    public TeamChatScreen() {
        super(Component.literal("Team Chat"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;

        if (ClientTeamState.isOwner) {
            this.addRenderableWidget(new ModernButton(x + WIDTH - 24 - 32 - 6 - 100, y + 14, 100, 28,
                    Component.literal("Requests"), button -> openRequests())
                    .icon(Icons.Type.PERSON_PLUS)
                    .fontSize(ModernTheme.FONT_SMALL));
        }
        this.addRenderableWidget(new ModernButton(x + WIDTH - 24 - 32, y + 14, 32, 28,
                Component.literal(""), button -> confirmLeave())
                .icon(Icons.Type.EXIT));

        float inputWidth = WIDTH - 16 - 16 - 36 - 6;
        this.input = new ModernEditBox(x + 16, y + HEIGHT - 24 - 32, (int) inputWidth, 32)
                .hint("Type a message...")
                .maxLength(256);
        this.addRenderableWidget(this.input);
        this.setInitialFocus(this.input);

        this.addRenderableWidget(new ModernButton(x + 16 + (int) inputWidth + 6, y + HEIGHT - 24 - 32, 36, 32,
                Component.literal(""), button -> sendMessage())
                .accent()
                .icon(Icons.Type.SEND));
    }

    private void openRequests() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new JoinRequestsScreen());
        }
    }

    private void confirmLeave() {
        PacketDistributor.sendToServer(TeamActionPayload.leave());
    }

    private void sendMessage() {
        String message = this.input == null ? "" : this.input.value().trim();
        if (message.isEmpty()) {
            return;
        }
        PacketDistributor.sendToServer(TeamActionPayload.chat(message));
        this.input.setValue("");
        this.followBottom = true;
    }

    /**
     * Called by the client payload handler when a new chat message arrives.
     */
    public void onChatMessage() {
        this.followBottom = true;
    }

    private float contentHeight() {
        return ClientTeamState.MESSAGES.size() * (CARD_HEIGHT + CARD_SPACING);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float viewHeight = BOTTOM - TOP;
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset - (float) scrollY * 22.0F, 0.0F, maxScroll);
        this.followBottom = maxScroll <= 0.0F || this.scrollOffset >= maxScroll - 1.0F;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float x = this.panelX;
        float y = this.panelY;

        // Header
        String name = ClientTeamState.teamName;
        font.draw(graphics, name, x + 20.0F, y + 26.0F, ModernTheme.FONT_TITLE, ClientTeamState.teamColor);
        boolean open = ClientTeamState.teamOpen;
        Icons.Type typeIcon = open ? Icons.Type.GLOBE : Icons.Type.LOCK;
        int typeColor = open ? ModernTheme.GREEN : ModernTheme.TEXT_DIM;
        Icons.draw(graphics, typeIcon, x + 20.0F + 5.0F, y + 42.0F, 10.0F, typeColor, 1.4F);
        float typeWidth = font.draw(graphics, open ? "Public" : "Private", x + 20.0F + 14.0F, y + 44.0F,
                ModernTheme.FONT_SMALL, typeColor);
        int memberCount = ClientTeamState.MEMBERS.size();
        String members = "  " + memberCount + (memberCount == 1 ? " member" : " members");
        font.draw(graphics, members, typeWidth, y + 44.0F, ModernTheme.FONT_SMALL, ModernTheme.TEXT_DIM);

        // Separator
        ModernGraphics.fillLine(graphics, x + 16.0F, y + 56.0F, x + WIDTH - 16.0F, y + 56.0F, 1.0F,
                ModernTheme.STROKE);

        // Messages (clipped, scrollable)
        float viewHeight = BOTTOM - TOP;
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        if (this.followBottom) {
            this.scrollOffset = maxScroll;
        }
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);

        graphics.enableScissor((int) (x + 8), (int) (y + TOP),
                (int) (x + WIDTH - 8), (int) (y + BOTTOM));
        float baseY = y + TOP + 4.0F - this.scrollOffset;
        int index = 0;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            drawMessageCard(graphics, font, x + 16.0F, baseY + index * (CARD_HEIGHT + CARD_SPACING),
                    WIDTH - 32.0F, CARD_HEIGHT, message);
            index++;
        }
        if (ClientTeamState.MESSAGES.isEmpty()) {
            font.drawCentered(graphics, "No messages yet. Say hello to your team!",
                    x + WIDTH * 0.5F, y + TOP + viewHeight * 0.5F, ModernTheme.FONT_TEXT, ModernTheme.TEXT_HINT);
        }
        graphics.disableScissor();

        // Scrollbar
        if (maxScroll > 0.0F) {
            float trackX = x + WIDTH - 12.0F;
            float trackTop = y + TOP + 2.0F;
            float trackHeight = viewHeight - 4.0F;
            ModernGraphics.fillRoundRect(graphics, trackX, trackTop, 4.0F, trackHeight, 2.0F,
                    ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(18.0F, trackHeight * viewHeight / contentHeight());
            float thumbY = trackTop + (trackHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, 4.0F, thumbHeight, 2.0F,
                    ModernTheme.SCROLL_THUMB);
        }

        // Owner badge: pending request count
        if (ClientTeamState.isOwner && !ClientTeamState.REQUESTS.isEmpty()) {
            float badgeX = x + WIDTH - 24 - 32 - 6 - 100 - 4.0F;
            float badgeY = y + 16.0F;
            ModernGraphics.fillCircle(graphics, badgeX, badgeY, 6.5F, ModernTheme.RED);
            String count = ClientTeamState.REQUESTS.size() > 9 ? "9+"
                    : String.valueOf(ClientTeamState.REQUESTS.size());
            float countWidth = font.width(count, ModernTheme.FONT_SMALL);
            font.draw(graphics, count, badgeX - countWidth * 0.5F,
                    badgeY + font.ascent(ModernTheme.FONT_SMALL) * 0.5F,
                    ModernTheme.FONT_SMALL, 0xFFFFFFFF);
        }
    }

    private void drawMessageCard(GuiGraphics graphics, ModernFont font,
                                 float x, float y, float width, float height,
                                 ClientTeamState.Message message) {
        ModernGraphics.fillRoundRect(graphics, x, y, width, height, ModernTheme.RADIUS_SMALL,
                ModernTheme.CARD_BG);
        drawFace(graphics, x + 10.0F, y + height * 0.5F, 11.0F, message);

        float textX = x + 36.0F;
        float nameBaseline = y + 16.0F;
        float nameWidth = font.width(message.name(), ModernTheme.FONT_SMALL);
        font.draw(graphics, message.name(), textX, nameBaseline, ModernTheme.FONT_SMALL, ModernTheme.TEXT);
        font.draw(graphics, "(" + (message.owner() ? "Owner" : "Member") + ")",
                textX + nameWidth + 5.0F, nameBaseline, ModernTheme.FONT_SMALL,
                message.owner() ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);

        // Message text: wrap into up to two lines inside the card
        float available = width - 36.0F - 10.0F;
        var lines = font.splitLines(message.text(), available, ModernTheme.FONT_TEXT);
        int shown = Math.min(lines.size(), 2);
        for (int i = 0; i < shown; i++) {
            String line = lines.get(i);
            if (i == 1 && lines.size() > 2) {
                while (line.length() > 1 && font.width(line + "...", ModernTheme.FONT_TEXT) > available) {
                    line = line.substring(0, line.length() - 1);
                }
                line = line + "...";
            }
            font.draw(graphics, line, textX, y + 32.0F + i * 13.0F, ModernTheme.FONT_TEXT, ModernTheme.TEXT);
        }
    }

    private void drawFace(GuiGraphics graphics, float cx, float cy, float radius,
                          ClientTeamState.Message message) {
        UUID senderId = message.id();
        PlayerInfo info = this.minecraft != null && this.minecraft.getConnection() != null
                ? this.minecraft.getConnection().getPlayerInfo(senderId)
                : null;
        if (info != null) {
            ResourceLocation skin = info.getSkin().texture();
            ModernGraphics.drawTexRoundRect(graphics, skin,
                    cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius,
                    8.0F / 64.0F, 8.0F / 64.0F, 16.0F / 64.0F, 16.0F / 64.0F,
                    0xFFFFFFFF, false);
            ModernGraphics.drawTexRoundRect(graphics, skin,
                    cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius,
                    40.0F / 64.0F, 8.0F / 64.0F, 48.0F / 64.0F, 16.0F / 64.0F,
                    0xFFFFFFFF, false);
        } else {
            ModernGraphics.fillCircle(graphics, cx, cy, radius,
                    ClientTeamState.teamColor & 0x66FFFFFF | (ClientTeamState.teamColor & 0xFF000000));
            ModernFont font = ModernFont.get();
            String initial = message.name().isEmpty() ? "?" : message.name().substring(0, 1).toUpperCase();
            float initialWidth = font.width(initial, ModernTheme.FONT_SMALL);
            font.draw(graphics, initial, cx - initialWidth * 0.5F,
                    cy + font.ascent(ModernTheme.FONT_SMALL) * 0.5F, ModernTheme.FONT_SMALL, 0xFFF2F3F5);
        }
    }

    @Override
    public void onDataUpdated() {
        super.rebuild();
        String status = ClientTeamState.status;
        if (!status.isEmpty()) {
            showStatus(status, ModernTheme.TEXT_DIM);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) { // ENTER or KP_ENTER sends
            if (this.input != null && this.input.isFocused()) {
                sendMessage();
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
