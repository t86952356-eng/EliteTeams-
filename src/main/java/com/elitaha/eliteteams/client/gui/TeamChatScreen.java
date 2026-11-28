package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The main team screen (860 x 440 design units). The window is split in
 * two: a left sidebar listing the team members (framed square face,
 * online dot, name, rank, lifetime playtime and jump count, with
 * Profile and Settings buttons at the bottom), and the large group chat
 * area on the right. Every message is a smooth card whose background
 * fits the message length, with the sender's framed square face, name
 * and rank.
 */
public class TeamChatScreen extends EliteScreen {
    private static final int WIDTH = 860;
    private static final int HEIGHT = 440;
    private static final float SIDEBAR_WIDTH = 232.0F;
    private static final float TOP = 64.0F;
    private static final float NAV_HEIGHT = 66.0F;
    private static final float MEMBER_ROW = 52.0F;
    private static final float CARD_SPACING = 7.0F;
    private static final float FACE_SIZE = 19.0F;
    private static final int MAX_LINES_PER_MESSAGE = 14;

    private ModernEditBox input;
    private float chatScroll;
    private boolean followBottom = true;
    private float memberScroll;

    public TeamChatScreen() {
        super(Component.literal("Team Chat"), WIDTH, HEIGHT);
    }

    private float sidebarX() {
        return this.panelX + ui(14.0F);
    }

    private float sidebarBottom() {
        return this.panelY + this.panelHeight - ui(NAV_HEIGHT) - ui(10.0F);
    }

    private float chatLeft() {
        return this.panelX + ui(SIDEBAR_WIDTH) + ui(10.0F);
    }

    private float chatWidth() {
        return this.panelWidth - ui(SIDEBAR_WIDTH) - ui(10.0F) - ui(16.0F);
    }

    private float chatBottom() {
        return this.panelY + this.panelHeight - ui(52.0F);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;

        // Header buttons (chat area): Requests for the owner, Leave for all
        float leaveX = x + this.panelWidth - ui(16.0F) - ui(34.0F);
        this.addRenderableWidget(new ModernButton(
                Math.round(leaveX), Math.round(y + ui(14.0F)), Math.round(ui(34.0F)), Math.round(ui(28.0F)),
                Component.literal(""), button -> confirmLeave())
                .icon(Icons.Type.EXIT));
        if (ClientTeamState.isOwner) {
            float requestsX = leaveX - ui(104.0F) - ui(6.0F);
            this.addRenderableWidget(new ModernButton(
                    Math.round(requestsX), Math.round(y + ui(14.0F)),
                    Math.round(ui(104.0F)), Math.round(ui(28.0F)),
                    Component.literal("Requests"), button -> openRequests())
                    .icon(Icons.Type.PERSON_PLUS)
                    .fontSize(ModernTheme.FONT_SMALL));
        }

        // Chat input row
        float inputY = y + this.panelHeight - ui(44.0F);
        float sendWidth = ui(38.0F);
        float inputWidth = chatWidth() - sendWidth - ui(6.0F);
        this.input = new ModernEditBox(Math.round(chatLeft()), Math.round(inputY),
                Math.round(inputWidth), Math.round(ui(32.0F)))
                .hint("Type a message...")
                .maxLength(256);
        this.addRenderableWidget(this.input);
        this.setInitialFocus(this.input);

        this.addRenderableWidget(new ModernButton(
                Math.round(chatLeft() + inputWidth + ui(6.0F)), Math.round(inputY),
                Math.round(sendWidth), Math.round(ui(32.0F)),
                Component.literal(""), button -> sendMessage())
                .accent()
                .icon(Icons.Type.SEND));

        // Sidebar navigation: Profile (own face) + Settings (owner only)
        float navY = y + this.panelHeight - ui(NAV_HEIGHT) - ui(4.0F);
        float navWidth = (ui(SIDEBAR_WIDTH) - ui(8.0F)) * 0.5F;
        this.addRenderableWidget(new ProfileNavButton(
                Math.round(sidebarX()), Math.round(navY), Math.round(navWidth), Math.round(ui(NAV_HEIGHT)),
                button -> openProfile()));
        ModernButton settingsButton = new ModernButton(
                Math.round(sidebarX() + navWidth + ui(8.0F)), Math.round(navY),
                Math.round(navWidth), Math.round(ui(NAV_HEIGHT)),
                Component.literal(""), button -> openSettings())
                .icon(Icons.Type.GEAR)
                .fontSize(ModernTheme.FONT_SMALL);
        settingsButton.active = ClientTeamState.isOwner;
        this.addRenderableWidget(settingsButton);
    }

    private void openRequests() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new JoinRequestsScreen());
        }
    }

    private void openProfile() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new ProfileScreen());
        }
    }

    private void openSettings() {
        if (this.minecraft != null && ClientTeamState.isOwner) {
            this.minecraft.setScreen(new TeamSettingsScreen());
        }
    }

    private void confirmLeave() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new ConfirmLeaveScreen());
        }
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

    // ------------------------------------------------------------------
    // Layout measurement
    // ------------------------------------------------------------------

    private record MessageLayout(List<String> lines, float cardWidth, float cardHeight, float textWidth) {
    }

    private MessageLayout layoutMessage(ModernFont font, ClientTeamState.Message message) {
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float availableText = chatWidth() - ui(10.0F) - ui(FACE_SIZE) - ui(9.0F) - ui(10.0F) - ui(10.0F);
        List<String> lines = font.splitLines(message.text(), availableText, fontSize);
        if (lines.size() > MAX_LINES_PER_MESSAGE) {
            List<String> trimmed = new ArrayList<>(lines.subList(0, MAX_LINES_PER_MESSAGE));
            String last = trimmed.get(trimmed.size() - 1);
            while (last.length() > 1 && font.width(last + "...", fontSize) > availableText) {
                last = last.substring(0, last.length() - 1);
            }
            trimmed.set(trimmed.size() - 1, last + "...");
            lines = trimmed;
        }
        String rank = "(" + (message.owner() ? "Owner" : "Member") + ")";
        float nameWidth = font.width(message.name(), smallSize)
                + ui(5.0F) + font.width(rank, smallSize);
        float maxLineWidth = 0.0F;
        for (String line : lines) {
            maxLineWidth = Math.max(maxLineWidth, font.width(line, fontSize));
        }
        float contentWidth = Math.max(nameWidth, maxLineWidth);
        float cardWidth = Math.min(chatWidth(),
                ui(10.0F) + ui(FACE_SIZE) + ui(9.0F) + contentWidth + ui(12.0F));
        float cardHeight = ui(10.0F) + font.ascent(smallSize) + ui(3.0F)
                + lines.size() * font.lineHeight(fontSize) + ui(8.0F);
        return new MessageLayout(lines, cardWidth, cardHeight, contentWidth);
    }

    private float chatContentHeight(ModernFont font) {
        float total = 0.0F;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            total += layoutMessage(font, message).cardHeight() + ui(CARD_SPACING);
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float chatLeft = chatLeft();
        float chatRight = chatLeft + chatWidth();
        float top = this.panelY + ui(TOP);
        float bottom = chatBottom();
        if (mouseX >= chatLeft && mouseX <= chatRight && mouseY >= top && mouseY <= bottom) {
            ModernFont font = ModernFont.get();
            float viewHeight = bottom - top;
            float maxScroll = Math.max(0.0F, chatContentHeight(font) - viewHeight);
            this.chatScroll = Math.clamp(this.chatScroll - (float) scrollY * ui(22.0F), 0.0F, maxScroll);
            this.followBottom = maxScroll <= 0.0F || this.chatScroll >= maxScroll - 1.0F;
            return true;
        }
        float sidebarRight = sidebarX() + ui(SIDEBAR_WIDTH);
        if (mouseX >= sidebarX() && mouseX <= sidebarRight && mouseY >= top
                && mouseY <= sidebarBottom()) {
            float viewHeight = sidebarBottom() - top;
            float contentHeight = ClientTeamState.MEMBERS.size() * ui(MEMBER_ROW);
            float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
            this.memberScroll = Math.clamp(this.memberScroll - (float) scrollY * ui(22.0F),
                    0.0F, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float x = this.panelX;
        float y = this.panelY;

        renderChatHeader(graphics, font, x, y);
        renderMembersSidebar(graphics, font, mouseX, mouseY);
        renderChatArea(graphics, font);
        renderRequestsBadge(graphics, font, x, y);
    }

    private void renderChatHeader(GuiGraphics graphics, ModernFont font, float x, float y) {
        float chatX = chatLeft();
        float titleSize = ModernTheme.fs(ModernTheme.FONT_TITLE);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float nameWidth = font.draw(graphics, ClientTeamState.teamName, chatX, y + ui(26.0F),
                titleSize, ClientTeamState.teamColor);
        boolean open = ClientTeamState.teamOpen;
        Icons.Type typeIcon = open ? Icons.Type.GLOBE : Icons.Type.LOCK;
        int typeColor = open ? ModernTheme.GREEN : ModernTheme.TEXT_DIM;
        float iconX = chatX + nameWidth + ui(10.0F) + ui(5.0F);
        Icons.draw(graphics, typeIcon, iconX, y + ui(30.0F), ui(10.0F), typeColor,
                1.4F * this.uiScale);
        float typeWidth = font.draw(graphics, open ? "Public" : "Private", iconX + ui(7.0F),
                y + ui(32.0F), smallSize, typeColor);
        int memberCount = ClientTeamState.MEMBERS.size();
        font.draw(graphics, "  " + memberCount + "/" + ClientTeamState.maxMembers + " members",
                iconX + ui(7.0F) + typeWidth, y + ui(32.0F), smallSize, ModernTheme.TEXT_DIM);

        // Separator under the whole header
        ModernGraphics.fillLine(graphics, x + ui(16.0F), y + ui(50.0F),
                x + this.panelWidth - ui(16.0F), y + ui(50.0F), ui(1.0F), ModernTheme.STROKE);
        // Separator between sidebar and chat
        ModernGraphics.fillLine(graphics, x + ui(SIDEBAR_WIDTH) + ui(2.0F), y + ui(TOP) - ui(6.0F),
                x + ui(SIDEBAR_WIDTH) + ui(2.0F), y + this.panelHeight - ui(12.0F),
                ui(1.0F), ModernTheme.STROKE);
    }

    private void renderMembersSidebar(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        float sidebarX = sidebarX();
        float top = this.panelY + ui(TOP);
        float bottom = sidebarBottom();

        // Sidebar card background
        ModernGraphics.fillRoundRect(graphics, sidebarX, top, ui(SIDEBAR_WIDTH), bottom - top,
                ModernTheme.RADIUS_CARD, ModernTheme.CARD_BG);

        float viewHeight = bottom - top;
        float contentHeight = ClientTeamState.MEMBERS.size() * ui(MEMBER_ROW);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        this.memberScroll = Math.clamp(this.memberScroll, 0.0F, maxScroll);

        graphics.enableScissor((int) sidebarX, (int) top,
                (int) (sidebarX + ui(SIDEBAR_WIDTH)), (int) bottom);
        float rowY = top + ui(6.0F) - this.memberScroll;
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (rowY + ui(MEMBER_ROW) > top - ui(MEMBER_ROW) && rowY < bottom) {
                drawMemberRow(graphics, font, sidebarX, rowY, member);
            }
            rowY += ui(MEMBER_ROW);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = sidebarX + ui(SIDEBAR_WIDTH) - ui(6.0F);
            ModernGraphics.fillRoundRect(graphics, trackX, top + ui(4.0F), ui(3.0F),
                    viewHeight - ui(8.0F), ui(1.5F), ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(18.0F),
                    (viewHeight - ui(8.0F)) * viewHeight / contentHeight);
            float thumbY = top + ui(4.0F) + (viewHeight - ui(8.0F) - thumbHeight)
                    * (this.memberScroll / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(3.0F), thumbHeight,
                    ui(1.5F), ModernTheme.SCROLL_THUMB);
        }
    }

    private void drawMemberRow(GuiGraphics graphics, ModernFont font, float sidebarX,
                               float rowY, ClientTeamState.Member member) {
        float faceSize = ui(19.0F);
        float faceX = sidebarX + ui(10.0F);
        float faceY = rowY + ui(10.0F);
        FaceRenderer.drawFace(graphics, member.id(), member.name(), faceX, faceY,
                faceSize, ClientTeamState.teamColor);
        FaceRenderer.drawPresenceDot(graphics, faceX + faceSize, faceY + faceSize, member.online());

        float textX = faceX + faceSize + ui(8.0F);
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float nameWidth = font.draw(graphics, member.name(), textX, faceY + font.ascent(nameSize),
                nameSize, member.owner() ? ModernTheme.RANK_OWNER : ModernTheme.TEXT);
        font.draw(graphics, member.owner() ? "(Owner)" : "(Member)",
                textX + nameWidth + ui(4.0F), faceY + font.ascent(nameSize),
                nameSize, member.owner() ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);

        String playtime = formatPlaytime(member.playtimeMillis());
        String jumps = member.jumps() + (member.jumps() == 1 ? " jump" : " jumps");
        float hintSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float hintBaseline = faceY + faceSize + ui(3.0F) + font.ascent(hintSize);
        font.draw(graphics, playtime, textX, hintBaseline, hintSize, ModernTheme.TEXT_HINT);
        float playtimeWidth = font.width(playtime, hintSize);
        font.draw(graphics, jumps, textX + playtimeWidth + ui(8.0F), hintBaseline,
                hintSize, ModernTheme.TEXT_HINT);
    }

    private static String formatPlaytime(long millis) {
        if (millis < 60000L) {
            return "0h";
        }
        long hours = millis / 3600000L;
        if (hours >= 1L) {
            if (hours < 10L) {
                long minutes = (millis % 3600000L) / 60000L;
                return hours + "." + (minutes / 6L) + "h";
            }
            return hours + "h";
        }
        return (millis / 60000L) + "m";
    }

    private void renderChatArea(GuiGraphics graphics, ModernFont font) {
        float chatX = chatLeft();
        float top = this.panelY + ui(TOP);
        float bottom = chatBottom();
        float viewHeight = bottom - top;
        float contentHeight = chatContentHeight(font);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        if (this.followBottom) {
            this.chatScroll = maxScroll;
        }
        this.chatScroll = Math.clamp(this.chatScroll, 0.0F, maxScroll);

        graphics.enableScissor((int) chatX, (int) top,
                (int) (chatX + chatWidth()), (int) bottom);
        float baseY = top + ui(2.0F) - this.chatScroll;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            MessageLayout layout = layoutMessage(font, message);
            drawMessageCard(graphics, font, chatX, baseY, layout, message);
            baseY += layout.cardHeight() + ui(CARD_SPACING);
        }
        if (ClientTeamState.MESSAGES.isEmpty()) {
            font.drawCentered(graphics, "No messages yet. Say hello to your team!",
                    chatX + chatWidth() * 0.5F, top + viewHeight * 0.5F,
                    ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT_HINT);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = chatX + chatWidth() - ui(6.0F);
            ModernGraphics.fillRoundRect(graphics, trackX, top + ui(2.0F), ui(4.0F),
                    viewHeight - ui(4.0F), ui(2.0F), ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(18.0F),
                    (viewHeight - ui(4.0F)) * viewHeight / contentHeight);
            float thumbY = top + ui(2.0F) + (viewHeight - ui(4.0F) - thumbHeight)
                    * (this.chatScroll / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(4.0F), thumbHeight,
                    ui(2.0F), ModernTheme.SCROLL_THUMB);
        }
    }

    private void drawMessageCard(GuiGraphics graphics, ModernFont font, float x, float y,
                                 MessageLayout layout, ClientTeamState.Message message) {
        if (y > this.panelY + this.panelHeight || y + layout.cardHeight() < this.panelY + ui(TOP)) {
            return;
        }
        ModernGraphics.fillRoundRect(graphics, x, y, layout.cardWidth(), layout.cardHeight(),
                ModernTheme.RADIUS_SMALL, ModernTheme.CARD_BG);

        float faceSize = ui(FACE_SIZE);
        float faceX = x + ui(10.0F);
        float faceY = y + ui(9.0F);
        FaceRenderer.drawFace(graphics, message.id(), message.name(), faceX, faceY,
                faceSize, ClientTeamState.teamColor);

        float textX = faceX + faceSize + ui(9.0F);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float nameWidth = font.draw(graphics, message.name(), textX,
                faceY + font.ascent(smallSize), smallSize, ModernTheme.TEXT);
        font.draw(graphics, "(" + (message.owner() ? "Owner" : "Member") + ")",
                textX + nameWidth + ui(5.0F), faceY + font.ascent(smallSize), smallSize,
                message.owner() ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);

        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float lineY = faceY + faceSize + ui(2.0F);
        for (String line : layout.lines()) {
            font.draw(graphics, line, textX, lineY + font.ascent(fontSize), fontSize,
                    ModernTheme.TEXT);
            lineY += font.lineHeight(fontSize);
        }
    }

    private void renderRequestsBadge(GuiGraphics graphics, ModernFont font, float x, float y) {
        if (!ClientTeamState.isOwner || ClientTeamState.REQUESTS.isEmpty()) {
            return;
        }
        float leaveX = x + this.panelWidth - ui(16.0F) - ui(34.0F);
        float badgeX = leaveX - ui(104.0F) - ui(6.0F) - ui(4.0F);
        float badgeY = y + ui(16.0F);
        ModernGraphics.fillCircle(graphics, badgeX, badgeY, ui(6.5F), ModernTheme.RED);
        String count = ClientTeamState.REQUESTS.size() > 9 ? "9+"
                : String.valueOf(ClientTeamState.REQUESTS.size());
        float countWidth = font.width(count, ModernTheme.fs(ModernTheme.FONT_SMALL));
        font.draw(graphics, count, badgeX - countWidth * 0.5F,
                badgeY + font.ascent(ModernTheme.fs(ModernTheme.FONT_SMALL)) * 0.5F,
                ModernTheme.fs(ModernTheme.FONT_SMALL), 0xFFFFFFFF);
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
