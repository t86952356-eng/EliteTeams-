package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.NavButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The main team screen (860 x 440 design units). The window is split in
 * two: a left members section with a lighter background (a card per
 * member with a big framed square face, the presence dot, the name with
 * the rank in parentheses directly above the lifetime playtime and jump
 * count, and a bottom navigation bar with Profile, Settings and Invite),
 * and the large group chat area on the right. The team name with its
 * type and member count sits in the top-left corner of the header.
 * Every message is a messenger-style bubble (like Telegram): the
 * sender's framed square face sits left, a small tail points from the
 * bubble to the face, and the sender name with the rank in parentheses
 * plus the message text live inside the bubble itself.
 */
public class TeamChatScreen extends EliteScreen {
    private static final int WIDTH = 860;
    private static final int HEIGHT = 440;
    private static final float SIDEBAR_X_OFF = 14.0F;
    private static final float SIDEBAR_WIDTH = 216.0F;
    private static final float TOP = 64.0F;
    private static final float NAV_HEIGHT = 46.0F;
    private static final float MEMBER_ROW = 52.0F;
    private static final float MEMBER_SPACING = 6.0F;
    private static final float CARD_SPACING = 7.0F;
    private static final float FACE_SIZE = 19.0F;
    private static final float MEMBER_FACE_SIZE = 36.0F;
    // Message bubble geometry: avatar - tail - bubble
    private static final float TAIL_WIDTH = 7.0F;
    private static final float BUBBLE_PAD = 9.0F;
    private static final int MAX_LINES_PER_MESSAGE = 13;

    private ModernEditBox input;
    private float chatScroll;
    private boolean followBottom = true;
    private float memberScroll;

    public TeamChatScreen() {
        super(Component.literal("Team Chat"), WIDTH, HEIGHT);
    }

    // ------------------------------------------------------------------
    // Layout helpers (design units)
    // ------------------------------------------------------------------

    private float sidebarX() {
        return this.panelX + ui(SIDEBAR_X_OFF);
    }

    private float sidebarWidth() {
        return ui(SIDEBAR_WIDTH);
    }

    private float navY() {
        return this.panelY + this.panelHeight - ui(12.0F) - ui(NAV_HEIGHT);
    }

    private float sidebarBottom() {
        return navY() - ui(10.0F);
    }

    private float chatLeft() {
        return this.panelX + ui(SIDEBAR_X_OFF) + sidebarWidth() + ui(12.0F);
    }

    private float chatWidth() {
        return this.panelWidth - ui(SIDEBAR_X_OFF) - sidebarWidth() - ui(12.0F) - ui(16.0F);
    }

    private float chatBottom() {
        return this.panelY + this.panelHeight - ui(52.0F);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;

        // Header buttons (top-right): Requests for the owner, Leave for all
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

        // Bottom navigation of the members section: Profile, Settings,
        // Invite - three compact buttons that never cross the section line.
        float navW = (sidebarWidth() - ui(12.0F)) / 3.0F;
        float navGap = ui(6.0F);
        this.addRenderableWidget(NavButton.profileButton(
                Math.round(sidebarX()), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_HEIGHT)),
                button -> openProfile()));
        NavButton settingsButton = new NavButton(
                Math.round(sidebarX() + navW + navGap), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_HEIGHT)),
                Icons.Type.GEAR, "Settings", button -> openSettings());
        settingsButton.active = ClientTeamState.isOwner;
        this.addRenderableWidget(settingsButton);
        NavButton inviteButton = new NavButton(
                Math.round(sidebarX() + (navW + navGap) * 2.0F), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_HEIGHT)),
                Icons.Type.PERSON_PLUS, "Invite", button -> openInvite());
        inviteButton.active = ClientTeamState.isOwner;
        this.addRenderableWidget(inviteButton);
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

    private void openInvite() {
        if (this.minecraft != null && ClientTeamState.isOwner) {
            this.minecraft.setScreen(new InviteScreen());
        }
    }

    private void confirmLeave() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new ConfirmLeaveScreen(this));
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
        // Bubble inner width: chat width minus avatar, tail and padding
        float availableText = chatWidth() - ui(FACE_SIZE) - ui(TAIL_WIDTH)
                - ui(BUBBLE_PAD) * 2.0F - ui(2.0F);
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
        // Sender name and rank in parentheses inside the bubble (the
        // name font is a little smaller than the message font)
        String rank = "(" + (message.owner() ? "Owner" : "Member") + ")";
        float nameWidth = font.width(message.name(), smallSize)
                + ui(4.0F) + font.width(rank, smallSize);
        float maxLineWidth = 0.0F;
        for (String line : lines) {
            maxLineWidth = Math.max(maxLineWidth, font.width(line, fontSize));
        }
        float contentWidth = Math.max(nameWidth, maxLineWidth);
        float cardWidth = Math.min(chatWidth(),
                ui(FACE_SIZE) + ui(TAIL_WIDTH) + ui(BUBBLE_PAD) + contentWidth + ui(BUBBLE_PAD));
        float cardHeight = ui(BUBBLE_PAD) + font.lineHeight(smallSize) + ui(3.0F)
                + lines.size() * font.lineHeight(fontSize) + ui(BUBBLE_PAD - 2.0F);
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
        float sidebarRight = sidebarX() + sidebarWidth();
        if (mouseX >= sidebarX() && mouseX <= sidebarRight && mouseY >= top
                && mouseY <= sidebarBottom()) {
            float viewHeight = sidebarBottom() - top;
            float contentHeight = ClientTeamState.MEMBERS.size()
                    * (ui(MEMBER_ROW) + ui(MEMBER_SPACING)) - ui(MEMBER_SPACING);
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

        renderHeader(graphics, font, x, y);
        renderMembersSection(graphics, font, mouseX, mouseY);
        renderChatArea(graphics, font);
        renderRequestsBadge(graphics, font, x, y);
    }

    /**
     * The full-width header: the team name (in its own color) with the
     * public/private type and the member count in the top-left corner,
     * plus the section labels above the two sections.
     */
    private void renderHeader(GuiGraphics graphics, ModernFont font, float x, float y) {
        float titleSize = ModernTheme.fs(ModernTheme.FONT_TITLE);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);

        float nameWidth = font.draw(graphics, ClientTeamState.teamName, x + ui(16.0F), y + ui(28.0F),
                titleSize, ClientTeamState.teamColor);
        boolean open = ClientTeamState.teamOpen;
        Icons.Type typeIcon = open ? Icons.Type.GLOBE : Icons.Type.LOCK;
        int typeColor = open ? ModernTheme.GREEN : ModernTheme.TEXT_DIM;
        float iconX = x + ui(16.0F) + nameWidth + ui(10.0F) + ui(5.0F);
        Icons.draw(graphics, typeIcon, iconX, y + ui(30.0F), ui(10.0F), typeColor,
                1.4F * this.uiScale);
        float typeWidth = font.draw(graphics, open ? "Public" : "Private", iconX + ui(7.0F),
                y + ui(32.0F), smallSize, typeColor);
        int memberCount = ClientTeamState.MEMBERS.size();
        font.draw(graphics, "  " + memberCount + "/" + ClientTeamState.maxMembers + " members",
                iconX + ui(7.0F) + typeWidth, y + ui(32.0F), smallSize, ModernTheme.TEXT_DIM);

        // Section labels
        font.draw(graphics, "MEMBERS " + memberCount + "/" + ClientTeamState.maxMembers,
                sidebarX(), y + ui(44.0F), smallSize, ModernTheme.TEXT_HINT);
        font.draw(graphics, "TEAM CHAT", chatLeft(), y + ui(44.0F), smallSize, ModernTheme.TEXT_HINT);

        // Separator under the whole header
        ModernGraphics.fillLine(graphics, x + ui(16.0F), y + ui(54.0F),
                x + this.panelWidth - ui(16.0F), y + ui(54.0F), ui(1.0F), ModernTheme.STROKE);
        // Separator between the members section and the chat
        ModernGraphics.fillLine(graphics, x + ui(SIDEBAR_X_OFF) + sidebarWidth() + ui(4.0F),
                y + ui(TOP) - ui(4.0F),
                x + ui(SIDEBAR_X_OFF) + sidebarWidth() + ui(4.0F),
                y + this.panelHeight - ui(12.0F), ui(1.0F), ModernTheme.STROKE);
    }

    private void renderMembersSection(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        float sidebarX = sidebarX();
        float top = this.panelY + ui(TOP);
        float bottom = sidebarBottom();

        // Section background: lighter than the chat area, always inside
        // the section separator line
        ModernGraphics.fillRoundRect(graphics, sidebarX, top, sidebarWidth(), bottom - top,
                ModernTheme.RADIUS_CARD, ModernTheme.SIDEBAR_BG);

        float viewHeight = bottom - top;
        float contentHeight = ClientTeamState.MEMBERS.size()
                * (ui(MEMBER_ROW) + ui(MEMBER_SPACING)) - ui(MEMBER_SPACING);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        this.memberScroll = Math.clamp(this.memberScroll, 0.0F, maxScroll);

        graphics.enableScissor((int) sidebarX, (int) top,
                (int) (sidebarX + sidebarWidth()), (int) bottom);
        float rowY = top + ui(5.0F) - this.memberScroll;
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (rowY + ui(MEMBER_ROW) > top - ui(MEMBER_ROW) && rowY < bottom) {
                drawMemberCard(graphics, font, sidebarX, rowY, member);
            }
            rowY += ui(MEMBER_ROW) + ui(MEMBER_SPACING);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = sidebarX + sidebarWidth() - ui(5.0F);
            ModernGraphics.fillRoundRect(graphics, trackX, top + ui(4.0F), ui(3.0F),
                    viewHeight - ui(8.0F), 0.0F, ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(18.0F),
                    (viewHeight - ui(8.0F)) * viewHeight / contentHeight);
            float thumbY = top + ui(4.0F) + (viewHeight - ui(8.0F) - thumbHeight)
                    * (this.memberScroll / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(3.0F), thumbHeight,
                    0.0F, ModernTheme.SCROLL_THUMB);
        }
    }

    /**
     * One member card: the big framed square face with the presence dot
     * on the left, the name with the rank in parentheses, and the
     * lifetime playtime (ticking live) and jump count directly under it.
     */
    private void drawMemberCard(GuiGraphics graphics, ModernFont font, float sidebarX,
                                 float rowY, ClientTeamState.Member member) {
        ModernGraphics.fillRoundRect(graphics, sidebarX, rowY, sidebarWidth(), ui(MEMBER_ROW),
                ModernTheme.RADIUS_CARD, ModernTheme.CARD_BG);

        float faceSize = ui(MEMBER_FACE_SIZE);
        float faceX = sidebarX + ui(9.0F);
        float faceY = rowY + (ui(MEMBER_ROW) - faceSize) * 0.5F;
        FaceRenderer.drawFace(graphics, member.id(), member.name(), faceX, faceY,
                faceSize, ClientTeamState.teamColor);
        FaceRenderer.drawPresenceDot(graphics, faceX + faceSize, faceY + faceSize, member.online());

        float textX = faceX + faceSize + ui(9.0F);
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float nameBaseline = faceY + font.ascent(nameSize) - ui(1.0F);
        float nameWidth = font.draw(graphics, member.name(), textX, nameBaseline,
                nameSize, member.owner() ? ModernTheme.RANK_OWNER : ModernTheme.TEXT);
        font.draw(graphics, member.owner() ? " (Owner)" : " (Member)",
                textX + nameWidth, nameBaseline,
                nameSize, member.owner() ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);

        String playtime = ClientTeamState.formatPlaytime(ClientTeamState.livePlaytime(member));
        String stats = playtime + " - " + member.jumps() + " jumps";
        float statsBaseline = faceY + faceSize - ui(2.0F) - font.descent(
                ModernTheme.fs(ModernTheme.FONT_SMALL));
        font.draw(graphics, stats, textX, statsBaseline,
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_HINT);
    }

    private void renderChatArea(GuiGraphics graphics, ModernFont font) {
        float chatX = chatLeft();
        float top = this.panelY + ui(TOP);
        float bottom = chatBottom();
        float viewHeight = bottom - top;

        // Chat area surface: a little darker than the members sidebar
        ModernGraphics.fillRoundRect(graphics, chatX, top, chatWidth(), viewHeight,
                ModernTheme.RADIUS_CARD, ModernTheme.CHAT_AREA_BG);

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
                    viewHeight - ui(4.0F), 0.0F, ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(18.0F),
                    (viewHeight - ui(4.0F)) * viewHeight / contentHeight);
            float thumbY = top + ui(2.0F) + (viewHeight - ui(4.0F) - thumbHeight)
                    * (this.chatScroll / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(4.0F), thumbHeight,
                    0.0F, ModernTheme.SCROLL_THUMB);
        }
    }

    private void drawMessageCard(GuiGraphics graphics, ModernFont font, float x, float y,
                                 MessageLayout layout, ClientTeamState.Message message) {
        if (y > this.panelY + this.panelHeight || y + layout.cardHeight() < this.panelY + ui(TOP)) {
            return;
        }
        // Sender avatar on the left
        float faceSize = ui(FACE_SIZE);
        float faceX = x;
        float faceY = y + (layout.cardHeight() - faceSize) * 0.5F;
        FaceRenderer.drawFace(graphics, message.id(), message.name(), faceX, faceY,
                faceSize, ClientTeamState.teamColor);

        // The bubble: rounded panel with a small tail pointing at the face
        float bubbleX = faceX + faceSize + ui(TAIL_WIDTH);
        float bubbleW = layout.cardWidth() - ui(FACE_SIZE) - ui(TAIL_WIDTH);
        float bubbleH = layout.cardHeight();
        int bubbleColor = message.owner()
                ? ModernButton.blend(ModernTheme.CARD_BG, ModernTheme.RANK_OWNER, 0.10F)
                : ModernTheme.CARD_BG;
        ModernGraphics.fillRoundRect(graphics, bubbleX, y, bubbleW, bubbleH,
                ModernTheme.RADIUS_CARD, bubbleColor);
        // Tail: a short thick diagonal capsule from the bubble edge
        // toward the avatar (the message comes from this player)
        float tailY = y + Math.min(bubbleH * 0.5F, ui(20.0F));
        ModernGraphics.fillLine(graphics, bubbleX + ui(2.5F), tailY - ui(4.0F),
                bubbleX - ui(TAIL_WIDTH) + ui(2.0F), tailY + ui(3.5F),
                ui(6.5F), bubbleColor);

        // Sender name with the rank in parentheses inside the bubble,
        // top-left (a little smaller than the message font)
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float textX = bubbleX + ui(BUBBLE_PAD);
        float nameBaseline = y + ui(BUBBLE_PAD) - ui(1.0F) + font.ascent(smallSize);
        float nameWidth = font.draw(graphics, message.name(), textX, nameBaseline,
                smallSize, message.owner() ? ModernTheme.RANK_OWNER : ModernTheme.TEXT);
        font.draw(graphics, "(" + (message.owner() ? "Owner" : "Member") + ")",
                textX + nameWidth + ui(4.0F), nameBaseline, smallSize,
                message.owner() ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);

        // The message text under the name
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float lineY = y + ui(BUBBLE_PAD) + font.lineHeight(smallSize) + ui(3.0F);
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
