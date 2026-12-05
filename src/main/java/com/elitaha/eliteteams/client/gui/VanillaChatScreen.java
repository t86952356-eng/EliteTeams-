package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.PixelButton;
import com.elitaha.eliteteams.team.MessageLevels;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * The complete classic-Minecraft rebuild of the team chat screen: the
 * "Vanilla" design picked in the personal profile. This subclass keeps
 * every interaction of the shared chat screen - smooth scrolling,
 * replies, the member drawer, the command suggestions, the jump-to-
 * message flash, the permission gates, the network actions - while the
 * entire visual pipeline is replaced with pixel art.
 *
 * The window is a stone panel with a near-black hard border and a 3D
 * bevel (light top/left, dark bottom/right) carrying a dark-wood
 * header bar - its own darker border, a wood bevel and flat plank
 * lines - with the golden team crown and the team name in its color,
 * the Requests and Leave pixel buttons at its right and a ~50% night
 * overlay over the blurred world behind.
 *
 * The members list is a sunken stone list of flat member cards (a
 * square pixel skin face with a square presence marker, the white name
 * with the colored rank and the live stats under it) above a row of
 * three stone pixel buttons (Profile with your own face, Settings with
 * the glow ink sac, Invite with the book and quill).
 *
 * The conversation keeps the messenger arrangement (your messages on
 * the right, everything received on the left, system announcements
 * like a member without a face) but renders message plates with hard
 * pixel borders instead of curved bubbles: no tails, no smooth curves,
 * no glow - the plate corners carry a two-step pixel staircase cut,
 * the own plates carry a light team tint, and every whole row (the
 * face and the plate together) keeps clear of the scrollbar groove at
 * the right edge. Every text line is drawn with the classic one-pixel
 * drop shadow.
 *
 * The message box is a sunken stone field whose frame lights up gold
 * while writing, with a green send button carrying a pixel arrow, the
 * reply bar is a stone strip with a feather and a square cancel
 * button, the command suggestions are a bordered stone panel, the
 * member drawer slides out as a beveled stone tile with its four item
 * rows, and the scrollbars are chunky beveled squares. All popups of
 * this screen (the leave warning, the member profile, the permissions)
 * keep their own floating design exactly like with the other themes.
 */
public class VanillaChatScreen extends TeamChatScreen {
    // The wood header bar and the label strip under it
    private static final float HEADER_H = 30.0F;
    private static final float LABEL_STRIP = 14.0F;
    // The members sidebar (its list and its navigation buttons)
    private static final float SIDEBAR_W = 216.0F;
    private static final float MEMBER_ROW = 52.0F;
    private static final float MEMBER_SPACING = 5.0F;
    private static final float MEMBER_FACE = 36.0F;
    private static final float NAV_H = 30.0F;
    // The chat geometry: a square face, a pixel-round plate, no tail
    private static final float FACE_SIZE = 18.0F;
    private static final float FACE_GAP = 4.0F;
    private static final float PLATE_PAD = 6.0F;
    private static final float ROW_SPACING = 5.0F;
    private static final float REPLY_ARROW = 11.0F;
    private static final float STATES_ICON_PAD = 15.0F;
    private static final int MAX_LINES_PER_MESSAGE = 13;
    // Every conversation row (the face, the plate, everything) keeps
    // this clear of the chunky scrollbar groove hugging the right edge
    // of the chat area, so the scroll level marker never covers a
    // message unit on either side
    private static final float SCROLL_CLEAR = 11.0F;
    // The input row (shared by the chat field and the sidebar buttons)
    private static final float SEND_W = 56.0F;
    // The member drawer
    private static final float DRAWER_W = 150.0F;
    private static final float DRAWER_ROW_H = 34.0F;
    private static final float DRAWER_GAP = 5.0F;
    private static final float DRAWER_PAD = 7.0F;

    public VanillaChatScreen() {
        // The design size of the shared chat screen is kept, so the
        // dynamic window scaling and the parented dialogs behave
        // exactly like with the messenger layout
        super();
    }

    // ------------------------------------------------------------------
    // Geometry (design units)
    // ------------------------------------------------------------------

    /**
     * The night overlay of the vanilla design is heavier than the
     * shared one: about half-opaque black over the blurred world.
     */
    @Override
    protected int dimOverlayColor() {
        return 0x80000000;
    }

    private float headerY() {
        return this.panelY + ui(2.0F);
    }

    private float headerBottom() {
        return headerY() + ui(HEADER_H);
    }

    private float sectionsTop() {
        return headerBottom() + ui(LABEL_STRIP);
    }

    private float sidebarX() {
        return this.panelX + ui(2.0F);
    }

    private float sidebarWidth() {
        return ui(SIDEBAR_W);
    }

    private float navY() {
        return this.panelY + this.panelHeight - ui(3.0F) - ui(NAV_H);
    }

    private float sidebarBottom() {
        return navY() - ui(6.0F);
    }

    private float chatLeft() {
        return sidebarX() + sidebarWidth() + ui(8.0F);
    }

    private float chatWidth() {
        return this.panelX + this.panelWidth - ui(4.0F) - chatLeft();
    }

    private float chatBottom() {
        return navY() - ui(5.0F);
    }

    private float inputWidth() {
        return chatWidth() - ui(SEND_W) - ui(4.0F);
    }

    // ------------------------------------------------------------------
    // Widgets
    // ------------------------------------------------------------------

    @Override
    protected void layout() {
        // Wood header buttons: the red Leave for everyone and the gold
        // Requests for whoever can accept join requests. Both open a
        // menu that carries its own sound, so their vanilla UI click
        // stays silent (PixelButton.suppressVanillaClick)
        float leaveW = ui(44.0F);
        float leaveX = this.panelX + this.panelWidth - ui(3.0F) - leaveW;
        this.addRenderableWidget(new PixelButton(
                Math.round(leaveX), Math.round(headerY() + ui(4.0F)),
                Math.round(leaveW), Math.round(ui(22.0F)),
                Component.literal("Leave"), button -> confirmLeave())
                .kind(PixelButton.Kind.RED)
                .fontSize(ModernTheme.FONT_SMALL)
                .suppressVanillaClick());
        if (selfCanAccept()) {
            float requestsW = ui(84.0F);
            this.addRenderableWidget(new PixelButton(
                    Math.round(leaveX - requestsW - ui(4.0F)), Math.round(headerY() + ui(4.0F)),
                    Math.round(requestsW), Math.round(ui(22.0F)),
                    Component.literal("Requests"), button -> openRequests())
                    .kind(PixelButton.Kind.GOLD)
                    .fontSize(ModernTheme.FONT_SMALL)
                    .suppressVanillaClick());
        }

        // The message box: a sunken stone field whose frame lights up
        // gold while writing, with the paper item in the hint. The send
        // button is a green pixel button with the pixel arrow and keeps
        // the plain vanilla click like the messenger layout
        float inputY = navY();
        ModernEditBox chatInput = new ModernEditBox(Math.round(chatLeft()), Math.round(inputY),
                Math.round(inputWidth()), Math.round(ui(NAV_H)))
                .hint(inputHint())
                .maxLength(256)
                .cornerRadius(0.0F)
                .chatStyle(VanillaStyle.INNER, 0xFF474747, VanillaStyle.GOLD);
        if (!selfChatBlocked()) {
            chatInput.hintItem(ItemIcons.PAPER);
        }
        this.input = chatInput;
        this.addRenderableWidget(this.input);
        this.setInitialFocus(this.input);

        this.addRenderableWidget(new PixelButton(
                Math.round(chatLeft() + inputWidth() + ui(4.0F)), Math.round(inputY),
                Math.round(ui(SEND_W)), Math.round(ui(NAV_H)),
                Component.literal(""), button -> sendMessage())
                .kind(PixelButton.Kind.GREEN)
                .glyph(PixelButton.Glyph.SEND));

        // The three navigation buttons of the members section: stone
        // pixel buttons carrying the player's own face, the glow ink
        // sac and the book and quill. They open menus with their own
        // sound, so their vanilla click stays silent; the ones the
        // local player has no permission for are dimmed
        float navPad = ui(4.0F);
        float navGap = ui(4.0F);
        float navW = (sidebarWidth() - navPad * 2.0F - navGap * 2.0F) / 3.0F;
        float navX = sidebarX() + navPad;
        Minecraft minecraft = Minecraft.getInstance();
        String selfName = minecraft.player != null
                ? minecraft.player.getGameProfile().getName() : "?";
        java.util.UUID selfId = minecraft.player != null ? minecraft.player.getUUID() : null;
        this.addRenderableWidget(new PixelButton(
                Math.round(navX), Math.round(navY()), Math.round(navW), Math.round(ui(NAV_H)),
                Component.literal("Profile"), button -> openProfile())
                .faceIcon(selfId, selfName)
                .fontSize(ModernTheme.FONT_SMALL)
                .suppressVanillaClick());
        PixelButton settingsButton = new PixelButton(
                Math.round(navX + navW + navGap), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_H)),
                Component.literal("Settings"), button -> openSettings())
                .itemIcon(ItemIcons.GLOW_INK_SAC)
                .fontSize(ModernTheme.FONT_SMALL)
                .suppressVanillaClick();
        settingsButton.active = selfCanSettings();
        this.addRenderableWidget(settingsButton);
        PixelButton inviteButton = new PixelButton(
                Math.round(navX + (navW + navGap) * 2.0F), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_H)),
                Component.literal("Invite"), button -> openInvite())
                .itemIcon(ItemIcons.BOOK_AND_QUILL)
                .fontSize(ModernTheme.FONT_SMALL)
                .suppressVanillaClick();
        inviteButton.active = selfCanInvite();
        this.addRenderableWidget(inviteButton);
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();

        this.memberCardHits.clear();
        this.replyArrowHits.clear();
        this.replyPreviewHits.clear();

        renderPanelBevel(graphics);
        renderWoodHeader(graphics, font);
        renderHeader(graphics, font, this.panelX, this.panelY);
        renderMembersSection(graphics, font);
        renderChatArea(graphics, font, mouseX, mouseY);
        renderDrawer(graphics, font, mouseX, mouseY);
        renderReplyBar(graphics, font, mouseX, mouseY);
        renderCommandsPopup(graphics, font, mouseX, mouseY);
        renderRequestsBadge(graphics, font, this.panelX, this.panelY);
    }

    /**
     * The 3D bevel of the stone window: a light edge on the top and
     * left and a dark one on the bottom and right, just inside the
     * near-black border EliteScreen draws. Everything else (the wood
     * bar, the lists) is drawn on top of it.
     */
    private void renderPanelBevel(GuiGraphics graphics) {
        float x = this.panelX + ui(1.5F);
        float y = this.panelY + ui(1.5F);
        float w = this.panelWidth - ui(3.0F);
        float h = this.panelHeight - ui(3.0F);
        VanillaStyle.bevel(graphics, x, y, w, h, VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);
    }

    /**
     * The dark-wood header bar: the golden team crown, the team name in
     * its own color, and space for the Requests / Leave pixel buttons
     * the layout placed at its right end.
     */
    private void renderWoodHeader(GuiGraphics graphics, ModernFont font) {
        float x = this.panelX + ui(2.0F);
        float w = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, x, headerY(), w, ui(HEADER_H));

        float crownSize = ui(14.0F);
        VanillaStyle.drawCrown(graphics, x + ui(8.0F), headerY() + (ui(HEADER_H) - crownSize) * 0.5F,
                crownSize);
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        float nameX = x + ui(8.0F) + crownSize + ui(7.0F);
        // The name shrinks with an ellipsis before it can reach the
        // header buttons (the owner carries the wider Requests button)
        String name = ClientTeamState.teamName;
        float reserved = selfCanAccept() ? ui(142.0F) : ui(62.0F);
        float room = this.panelX + this.panelWidth - reserved - nameX;
        if (room > nameSize * 2.0F) {
            while (!name.isEmpty() && font.width(name, nameSize) > room) {
                name = name.substring(0, name.length() - 1);
            }
            if (!name.equals(ClientTeamState.teamName)) {
                name = name + "...";
            }
        }
        font.drawWithShadow(graphics, name, nameX,
                headerY() + ui(HEADER_H) * 0.5F + font.ascent(nameSize) * 0.5F, nameSize,
                ClientTeamState.teamColor == 0 ? VanillaStyle.WHITE : ClientTeamState.teamColor);
    }

    /**
     * The label strip between the wood bar and the two sections: the
     * uppercase section labels in gray, with their one-pixel shadow.
     */
    @Override
    protected void renderHeader(GuiGraphics graphics, ModernFont font, float x, float y) {
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float baseline = headerBottom() + ui(8.0F);
        int members = ClientTeamState.MEMBERS.size();
        font.drawWithShadow(graphics, "MEMBERS " + members + "/" + ClientTeamState.maxMembers,
                sidebarX() + ui(3.0F), baseline, smallSize, VanillaStyle.GRAY);
        font.drawWithShadow(graphics, "TEAM CHAT", chatLeft() + ui(2.0F), baseline,
                smallSize, VanillaStyle.GRAY);
    }

    // ------------------------------------------------------------------
    // Members list
    // ------------------------------------------------------------------

    @Override
    protected void renderMembersSection(GuiGraphics graphics, ModernFont font) {
        float x = sidebarX();
        float top = sectionsTop();
        float bottom = sidebarBottom();

        // The sunken stone list carrying the member cards
        VanillaStyle.sunken(graphics, x, top, sidebarWidth(), bottom - top, VanillaStyle.INNER);

        float viewHeight = bottom - top;
        float contentHeight = ClientTeamState.MEMBERS.size()
                * (ui(MEMBER_ROW) + ui(MEMBER_SPACING)) - ui(MEMBER_SPACING);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        this.memberTargetScroll = Math.clamp(this.memberTargetScroll, 0.0F, maxScroll);
        this.memberScroll = Mth.lerp(0.35F, this.memberScroll, this.memberTargetScroll);
        if (Math.abs(this.memberScroll - this.memberTargetScroll) < 0.25F) {
            this.memberScroll = this.memberTargetScroll;
        }
        this.memberScroll = Math.clamp(this.memberScroll, 0.0F, maxScroll);

        graphics.enableScissor(Math.round(x + 1.0F), Math.round(top + 1.0F),
                Math.round(x + sidebarWidth() - 1.0F), Math.round(bottom - 1.0F));
        float rowY = top + ui(3.0F) - this.memberScroll;
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (rowY + ui(MEMBER_ROW) > top - ui(MEMBER_ROW) && rowY < bottom) {
                drawMemberCard(graphics, font, x, rowY, member);
            }
            rowY += ui(MEMBER_ROW) + ui(MEMBER_SPACING);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = x + sidebarWidth() - ui(9.0F);
            float thumbHeight = Math.max(ui(18.0F), viewHeight * viewHeight / contentHeight);
            float thumbY = top + (viewHeight - thumbHeight) * (this.memberScroll / maxScroll);
            VanillaStyle.scrollbar(graphics, trackX, top + ui(3.0F),
                    viewHeight - ui(6.0F), thumbY, thumbHeight);
        }
    }

    /**
     * One member card of the pixel list: a flat stone square with a
     * hard border (golden while its drawer is open), the square skin
     * face with the square presence marker, the white name with the
     * rank in parentheses and the live stats under it.
     */
    @Override
    protected void drawMemberCard(GuiGraphics graphics, ModernFont font, float sidebarX,
                                 float rowY, ClientTeamState.Member member) {
        boolean selected = member.id() != null && member.id().equals(this.drawerMemberId);
        float cardX = sidebarX + ui(3.0F);
        float cardW = sidebarWidth() - ui(6.0F);
        VanillaStyle.fill(graphics, cardX, rowY, cardW, ui(MEMBER_ROW),
                selected ? VanillaStyle.PLATE : VanillaStyle.INNER_2);
        VanillaStyle.pixelBorder(graphics, cardX, rowY, cardW, ui(MEMBER_ROW),
                selected ? VanillaStyle.GOLD : VanillaStyle.CARD_BORDER);

        float faceSize = ui(MEMBER_FACE);
        float faceX = cardX + ui(6.0F);
        float faceY = rowY + (ui(MEMBER_ROW) - faceSize) * 0.5F;
        TeamRank rank = member.rank();
        VanillaStyle.drawPixelFace(graphics, member.id(), member.name(), faceX, faceY, faceSize,
                RankStyle.color(rank));
        VanillaStyle.drawPresenceSquare(graphics, faceX + faceSize, faceY + faceSize, member.online());

        float textX = faceX + faceSize + ui(8.0F);
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float nameBaseline = faceY + font.ascent(nameSize) + ui(3.0F);
        float nameEnd = font.drawWithShadow(graphics, member.name(), textX, nameBaseline,
                nameSize, VanillaStyle.WHITE);
        RankStyle.drawLabelShadow(font, graphics, rank, true, nameEnd + ui(2.0F),
                nameBaseline, nameSize, 1.0F, member.showIcon());

        String playtime = ClientTeamState.formatPlaytime(ClientTeamState.livePlaytime(member));
        String stats = playtime + " - " + member.jumps() + " jumps - " + member.messages() + " msgs";
        float statsBaseline = faceY + faceSize - ui(2.0F)
                - font.descent(ModernTheme.fs(ModernTheme.FONT_SMALL));
        font.drawWithShadow(graphics, stats, textX, statsBaseline,
                ModernTheme.fs(ModernTheme.FONT_SMALL), VanillaStyle.GRAY_DIM);

        if (member.muted()) {
            VanillaStyle.drawMutedMark(graphics, cardX + cardW - ui(13.0F), rowY + ui(5.0F),
                    ui(9.0F));
        }
        if (member.id() != null) {
            this.memberCardHits.add(new CardHit(member.id(), cardX, rowY, cardW, ui(MEMBER_ROW)));
        }
    }

    // ------------------------------------------------------------------
    // Conversation
    // ------------------------------------------------------------------

    @Override
    protected MessageLayout layoutMessage(ModernFont font, ClientTeamState.Message message) {
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        boolean system = message.system();
        boolean right = isSelf(message.senderId());
        // Received member plates reserve room for the reply arrow in
        // their bottom-right corner; system announcements are centered
        // members without a face. Every plate also keeps the scrollbar
        // clear zone free, on both sides of the conversation
        float arrowRoom = !system && !right ? ui(REPLY_ARROW) + ui(3.0F) : 0.0F;
        float iconPad = system && isStatesPanel(message.text()) ? ui(STATES_ICON_PAD) : 0.0F;
        float availableText = chatWidth() - ui(FACE_SIZE) - ui(FACE_GAP) - ui(PLATE_PAD) * 2.0F
                - iconPad - arrowRoom - ui(2.0F) - ui(SCROLL_CLEAR) - ui(3.0F);
        List<String> lines = font.splitLines(message.text(), availableText, fontSize);
        int lineCap = isTopRanking(message.text()) ? 128 : MAX_LINES_PER_MESSAGE;
        if (lines.size() > lineCap) {
            List<String> trimmed = new ArrayList<>(lines.subList(0, lineCap));
            String last = trimmed.get(trimmed.size() - 1);
            while (last.length() > 1 && font.width(last + "...", fontSize) > availableText) {
                last = last.substring(0, last.length() - 1);
            }
            trimmed.set(trimmed.size() - 1, last + "...");
            lines = trimmed;
        }
        // Sender name and rank in parentheses inside the plate
        float nameRowH = 0.0F;
        float nameW = 0.0F;
        if (!system) {
            nameRowH = font.lineHeight(smallSize) + ui(3.0F);
            nameW = font.width(message.name(), smallSize)
                    + ui(2.0F) + RankStyle.labelWidth(font, message.rank(), true, smallSize,
                    showRankIcon(message.senderId()));
        }
        // The milestone announcement shows the unlocked level with its
        // item icon on an extra line inside the system plate
        float levelLineH = 0.0F;
        float levelW = 0.0F;
        MessageLevels.Level level = system && message.levelIndex() >= 0
                && message.levelIndex() < MessageLevels.LEVELS.length
                ? MessageLevels.LEVELS[message.levelIndex()] : null;
        if (level != null) {
            levelLineH = font.lineHeight(fontSize) + ui(2.0F);
            levelW = ui(12.0F) + ui(5.0F)
                    + font.width(level.name() + " level unlocked!", fontSize);
        }
        float maxLineWidth = 0.0F;
        for (String line : lines) {
            maxLineWidth = Math.max(maxLineWidth, font.width(line, fontSize));
        }
        float contentWidth = Math.max(Math.max(nameW, maxLineWidth), levelW);
        float plateW = Math.min(chatWidth() - ui(FACE_SIZE) - ui(FACE_GAP)
                - ui(SCROLL_CLEAR) - ui(3.0F),
                ui(PLATE_PAD) + iconPad + contentWidth + ui(PLATE_PAD) + arrowRoom);
        float plateH = ui(PLATE_PAD) + nameRowH
                + lines.size() * font.lineHeight(fontSize) + levelLineH + ui(PLATE_PAD - 2.0F);
        // The line above the plate: the purple System label or the
        // clickable reply preview
        float aboveH = system || message.replyToId() > 0L
                ? font.lineHeight(smallSize) + ui(2.0F) : 0.0F;
        return new MessageLayout(lines, plateW, plateH, aboveH + plateH,
                right, system, aboveH, levelW);
    }

    @Override
    protected float chatContentHeight(ModernFont font) {
        float total = 0.0F;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            total += layoutMessage(font, message).rowH() + ui(ROW_SPACING);
        }
        return total;
    }

    @Override
    protected void renderChatArea(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        float chatX = chatLeft();
        float top = sectionsTop();
        float bottom = chatBottom();
        float viewHeight = bottom - top;

        // The sunken stone surface of the conversation
        VanillaStyle.sunken(graphics, chatX, top, chatWidth(), viewHeight, VanillaStyle.INNER);

        float contentHeight = chatContentHeight(font);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        if (this.followBottom) {
            this.chatTargetScroll = maxScroll;
        }
        this.chatTargetScroll = Math.clamp(this.chatTargetScroll, 0.0F, maxScroll);
        if (this.snapScroll) {
            this.chatScroll = this.chatTargetScroll;
            this.snapScroll = false;
        }
        this.chatScroll = Mth.lerp(0.35F, this.chatScroll, this.chatTargetScroll);
        if (Math.abs(this.chatScroll - this.chatTargetScroll) < 0.25F) {
            this.chatScroll = this.chatTargetScroll;
        }
        this.chatScroll = Math.clamp(this.chatScroll, 0.0F, maxScroll);

        graphics.enableScissor(Math.round(chatX + 1.0F), Math.round(top + 1.0F),
                Math.round(chatX + chatWidth() - 1.0F), Math.round(bottom - 1.0F));
        float baseY = top + ui(2.0F) - this.chatScroll;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            MessageLayout layout = layoutMessage(font, message);
            drawMessageCard(graphics, font, chatX, baseY, layout, message, mouseX, mouseY);
            baseY += layout.rowH() + ui(ROW_SPACING);
        }
        if (ClientTeamState.MESSAGES.isEmpty()) {
            font.drawWithShadow(graphics, "No messages yet. Say hello to your team!",
                    chatX + (chatWidth() - font.width("No messages yet. Say hello to your team!",
                            ModernTheme.fs(ModernTheme.FONT_TEXT))) * 0.5F,
                    top + viewHeight * 0.5F, ModernTheme.fs(ModernTheme.FONT_TEXT),
                    VanillaStyle.GRAY_DIM);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = chatX + chatWidth() - ui(9.0F);
            float thumbHeight = Math.max(ui(18.0F), viewHeight * viewHeight / contentHeight);
            float thumbY = top + (viewHeight - thumbHeight) * (this.chatScroll / maxScroll);
            VanillaStyle.scrollbar(graphics, trackX, top + ui(3.0F),
                    viewHeight - ui(6.0F), thumbY, thumbHeight);
        }
    }

    /**
     * One conversation row of the pixel design: a square face at the
     * outer edge and a pixel-round hard-bordered plate next to it - your
     * messages anchor on the right with your face clear of the scrollbar
     * groove, everything received anchors on the left, and system
     * announcements arrive like a member without a face. The own plates
     * carry a light tint of the team color.
     */
    @Override
    protected void drawMessageCard(GuiGraphics graphics, ModernFont font, float chatX, float y,
                                 MessageLayout layout, ClientTeamState.Message message,
                                 int mouseX, int mouseY) {
        if (y > this.panelY + this.panelHeight || y + layout.rowH() < sectionsTop()) {
            return;
        }
        float faceSize = ui(FACE_SIZE);
        float plateW = layout.bubbleW();
        float plateH = layout.bubbleH();
        boolean member = !layout.system();
        float faceX;
        float plateX;
        if (layout.right()) {
            // The own whole unit (face + plate) shifts left of the
            // scrollbar groove at the right edge of the conversation
            faceX = chatX + chatWidth() - faceSize - ui(SCROLL_CLEAR);
            plateX = faceX - ui(FACE_GAP) - plateW;
        } else if (member) {
            faceX = chatX + ui(3.0F);
            plateX = faceX + faceSize + ui(FACE_GAP);
        } else {
            // System: no face, aligned like a received member plate
            faceX = -1.0F;
            plateX = chatX + ui(3.0F);
        }
        float plateY = y + layout.aboveH();

        // The line above the plate: the purple System label of an
        // announcement, or the clickable reply preview of a reply
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        if (layout.aboveH() > 0.0F) {
            float labelBaseline = y + font.ascent(smallSize);
            if (layout.system()) {
                font.drawWithShadow(graphics, "System", plateX, labelBaseline, smallSize,
                        VanillaStyle.PURPLE);
            } else {
                String preview = "Reply to \"" + message.replyPreview() + "\"";
                float w = font.width(preview, smallSize);
                boolean hover = mouseX >= plateX && mouseX <= plateX + w
                        && mouseY >= y && mouseY <= y + layout.aboveH();
                font.drawWithShadow(graphics, preview, plateX, labelBaseline, smallSize,
                        hover ? VanillaStyle.WHITE : VanillaStyle.GRAY_DIM);
                this.replyPreviewHits.put(message.replyToId(),
                        new float[]{plateX, y, Math.min(w, plateW + ui(30.0F)), layout.aboveH()});
            }
        }

        // The plate: a pixel-round stone surface (the two-step staircase
        // corner cut) with a hard border; the own plates carry a light
        // tint of the team color, and the system announcements wear a
        // light transparent veil of the team color (v1.7.1) so they read
        // apart from the member plates at a glance while following the
        // team's own color
        int plateBody = layout.system() ? VanillaStyle.systemVeil(ClientTeamState.teamColor)
                : layout.right() && member
                ? ModernButton.blend(VanillaStyle.PLATE, ClientTeamState.teamColor, 0.22F)
                : VanillaStyle.PLATE;
        VanillaStyle.pixelRoundPlate(graphics, plateX, plateY, plateW, plateH,
                plateBody, VanillaStyle.CARD_BORDER);

        // The sender's square pixel face next to the plate
        if (member) {
            VanillaStyle.drawPixelFace(graphics, message.senderId(), message.name(), faceX,
                    plateY + (plateH - faceSize) * 0.5F, faceSize, ClientTeamState.teamColor);
        }

        // Jump flash: a golden hard border that fades out around the
        // message a reply pointed at (the same pixel-round silhouette)
        if (message.messageId() == this.highlightMessageId) {
            float age = (System.currentTimeMillis() - this.highlightTime) / 1600.0F;
            if (age < 1.0F) {
                int flash = fadeColor(VanillaStyle.GOLD, 1.0F - age);
                VanillaStyle.pixelRoundRing(graphics, plateX - ui(2.0F), plateY - ui(2.0F),
                        plateW + ui(4.0F), plateH + ui(4.0F), flash);
            } else {
                this.highlightMessageId = 0L;
            }
        }

        float textX = plateX + ui(PLATE_PAD);
        float lineY = plateY + ui(PLATE_PAD);
        boolean states = layout.system() && isStatesPanel(message.text());
        if (states) {
            textX += ui(STATES_ICON_PAD - PLATE_PAD);
        }

        if (member) {
            // Sender name with the rank in parentheses inside the plate
            // (right-aligned rows place the pair against their right
            // edge), the rank label painted in the rank's own color
            // with the sender's rank item icon after the parentheses
            TeamRank rank = message.rank();
            boolean rankIcon = showRankIcon(message.senderId());
            if (layout.right()) {
                float rankW = RankStyle.labelWidth(font, rank, true, smallSize, rankIcon);
                float nameW = font.width(message.name(), smallSize);
                float nameStart = plateX + plateW - ui(PLATE_PAD) - ui(2.0F) - rankW - nameW;
                float nameEnd = font.drawWithShadow(graphics, message.name(), nameStart,
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, VanillaStyle.WHITE);
                RankStyle.drawLabelShadow(font, graphics, rank, true, nameEnd + ui(2.0F),
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, 1.0F, rankIcon);
            } else {
                float nameEnd = font.drawWithShadow(graphics, message.name(), textX,
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, VanillaStyle.WHITE);
                RankStyle.drawLabelShadow(font, graphics, rank, true, nameEnd + ui(2.0F),
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, 1.0F, rankIcon);
            }
            lineY += font.lineHeight(smallSize) + ui(3.0F);
        }

        // The message text under the name: system announcements paint
        // their event keywords and leaderboard ranks in color, and the
        // States panel renders every line with its item icon
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        boolean ranking = layout.system() && isTopRanking(message.text());
        float iconX = plateX + ui(PLATE_PAD);
        for (String line : layout.lines()) {
            if (states) {
                drawStatesLineShadow(graphics, font, line, iconX, textX,
                        lineY + font.ascent(fontSize), fontSize);
            } else if (layout.system()) {
                drawSystemTextLineShadow(graphics, font, line, textX,
                        lineY + font.ascent(fontSize), fontSize, ranking);
            } else {
                font.drawWithShadow(graphics, line, textX, lineY + font.ascent(fontSize),
                        fontSize, VanillaStyle.WHITE);
            }
            lineY += font.lineHeight(fontSize);
        }

        // The unlocked level line of a milestone announcement, with the
        // level's item icon and its color
        if (layout.levelW() > 0.0F) {
            MessageLevels.Level level = message.levelIndex() >= 0
                    && message.levelIndex() < MessageLevels.LEVELS.length
                    ? MessageLevels.LEVELS[message.levelIndex()] : null;
            if (level != null) {
                lineY += ui(2.0F);
                float iconSize = ui(12.0F);
                ItemIcons.draw(graphics, level.icon(), textX,
                        lineY + (font.lineHeight(fontSize) - iconSize) * 0.5F, iconSize, false);
                font.drawWithShadow(graphics, level.name() + " level unlocked!",
                        textX + iconSize + ui(5.0F), lineY + font.ascent(fontSize),
                        fontSize, level.color());
            }
        }

        // The pixel reply arrow in the bottom-right corner of received
        // member plates (never on your own messages or announcements):
        // the glyph's ink covers six of its eight grid rows, so the
        // position and the hit zone follow that real ink height with the
        // same 4px breathing room from the plate edges
        if (member && !layout.right()) {
            float inkH = ui(REPLY_ARROW) * 0.75F;
            float arrowX = plateX + plateW - ui(REPLY_ARROW) - ui(4.0F);
            float arrowY = plateY + plateH - ui(4.0F) - inkH;
            float[] rect = new float[]{arrowX - ui(2.0F), arrowY - ui(2.0F),
                    ui(REPLY_ARROW) + ui(4.0F), inkH + ui(4.0F)};
            boolean hover = inside(rect, mouseX, mouseY);
            VanillaStyle.drawReplyArrow(graphics, arrowX, arrowY, ui(REPLY_ARROW),
                    hover ? VanillaStyle.GOLD : VanillaStyle.GRAY_DIM);
            this.replyArrowHits.put(message.messageId(), rect);
        }
    }

    // ------------------------------------------------------------------
    // Colored system text (the pixel variants of the shared logic)
    // ------------------------------------------------------------------

    /**
     * One line of a system announcement word by word with the pixel
     * shadow, painting the event keywords in their vanilla chat color.
     * Leaderboard lines keep the shared title and rank colors.
     */
    private void drawSystemTextLineShadow(GuiGraphics graphics, ModernFont font, String line,
                                          float x, float baseline, float fontSize, boolean ranking) {
        String[] tokens = line.split(" ");
        if (tokens.length == 0) {
            return;
        }
        int rank = ranking ? leadingRank(tokens[0]) : 0;
        float spaceWidth = font.width(" ", fontSize);
        float cursor = x;
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i];
            if (token.isEmpty()) {
                cursor += spaceWidth;
                continue;
            }
            int color = VanillaStyle.WHITE;
            if (rank > 0) {
                // "N. Name (X msgs)": the position and the count stay
                // dim, the name itself carries the rank color
                color = i == 1 ? rankColor(rank) : VanillaStyle.GRAY_DIM;
            } else if (ranking) {
                color = titleTokenColor(token);
            } else {
                Integer keyword = VanillaStyle.SYSTEM_KEYWORD_COLORS.get(cleanKeyword(token));
                if (keyword != null) {
                    color = keyword;
                }
            }
            cursor = font.drawWithShadow(graphics, token, cursor, baseline, fontSize, color);
            cursor += spaceWidth;
        }
    }

    /**
     * The keyword of a system token with its trailing punctuation
     * stripped, so "online." still counts as the word "online".
     */
    private static String cleanKeyword(String token) {
        String clean = token.toLowerCase(java.util.Locale.ROOT);
        while (!clean.isEmpty() && !Character.isLetterOrDigit(clean.charAt(clean.length() - 1))) {
            clean = clean.substring(0, clean.length() - 1);
        }
        return clean;
    }

    /**
     * One line of the States panel: the matching item icon before the
     * text, the label dimmed and the value in its event color (the
     * team name in the team color, Private orange / Public green, and
     * Enabled green / Disabled red for PVP), all with the pixel shadow.
     */
    private void drawStatesLineShadow(GuiGraphics graphics, ModernFont font, String line,
                                      float iconX, float textX, float baseline, float fontSize) {
        if (line.startsWith("Team States:")) {
            float cursor = font.drawWithShadow(graphics, "Team", textX, baseline, fontSize,
                    VanillaStyle.AQUA);
            cursor += font.width(" ", fontSize);
            cursor = font.drawWithShadow(graphics, "States", cursor, baseline, fontSize,
                    VanillaStyle.GOLD);
            font.drawWithShadow(graphics, ":", cursor, baseline, fontSize, VanillaStyle.GRAY_DIM);
            return;
        }
        ItemStack itemIcon = null;
        if (line.startsWith("Name:")) {
            itemIcon = new ItemStack(Items.NETHER_STAR);
        } else if (line.startsWith("Type:")) {
            itemIcon = new ItemStack(Items.ENDER_EYE);
        } else if (line.startsWith("Members:")) {
            itemIcon = new ItemStack(Items.PLAYER_HEAD);
        } else if (line.startsWith("PVP:")) {
            itemIcon = new ItemStack(Items.DIAMOND_SWORD);
        }
        if (itemIcon != null) {
            ItemIcons.drawItem(graphics, itemIcon, iconX, baseline - fontSize, fontSize, false);
        }
        int colon = line.indexOf(':');
        if (colon <= 0) {
            font.drawWithShadow(graphics, line, textX, baseline, fontSize, VanillaStyle.WHITE);
            return;
        }
        String label = line.substring(0, colon + 1);
        String value = line.substring(colon + 1).trim();
        float cursor = font.drawWithShadow(graphics, label, textX, baseline, fontSize,
                VanillaStyle.GRAY_DIM);
        cursor += font.width(" ", fontSize);
        font.drawWithShadow(graphics, value, cursor, baseline, fontSize,
                statesValueColor(line, value));
    }

    // ------------------------------------------------------------------
    // Reply bar, command suggestions, drawer, badge
    // ------------------------------------------------------------------

    /**
     * The reply bar above the message box, redesigned for precision
     * (v1.7.1): a sunken stone strip that exactly matches the message
     * box below it, marked by a short gold accent stripe at its left
     * edge (the sign of the active reply mode), carrying the feather
     * item, the dim "Replying to" label, the white name and the dim
     * preview on one baseline, and a square raised stone cancel button
     * that lives fully inside the strip with its cross centered on
     * whole pixels. Like the shared design the bar grows with the
     * sentence it quotes, up to the width of the message box, and
     * every coordinate snaps to whole pixels so the frame stays crisp.
     */
    @Override
    protected void renderReplyBar(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        if (this.replyTarget == null) {
            this.replyCancelRect = null;
            return;
        }
        float barX = Math.round(chatLeft());
        float barH = ui(22.0F);
        float barY = Math.round(navY() - barH - ui(4.0F));

        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float iconSize = smallSize;
        // Left padding + gold stripe + feather + gap + the quoted
        // sentence + the clear margin and the cancel square at the end
        float labelW = font.width("Replying to ", smallSize);
        float previewW = this.replyTarget.preview().isEmpty() ? 0.0F
                : ui(2.0F) + font.width("(" + this.replyTarget.preview() + ")", smallSize);
        float needed = ui(10.0F) + iconSize + ui(6.0F) + labelW
                + font.width(this.replyTarget.name(), smallSize) + previewW + ui(22.0F);
        float barW = Math.round(Math.min(needed, inputWidth()));

        // The sunken strip, the twin of the message box below it
        VanillaStyle.pixelBorder(graphics, barX, barY, barW, barH, VanillaStyle.BORDER);
        VanillaStyle.fill(graphics, barX + 1.0F, barY + 1.0F, barW - 2.0F, barH - 2.0F,
                VanillaStyle.INNER);
        VanillaStyle.bevel(graphics, barX + 1.0F, barY + 1.0F, barW - 2.0F, barH - 2.0F,
                VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);
        // The gold accent stripe: the mark of the active reply mode,
        // inset from both edges of the left border
        VanillaStyle.fill(graphics, barX + ui(5.0F), barY + ui(4.0F), ui(2.0F),
                barH - ui(8.0F), VanillaStyle.GOLD);

        float textBaseline = Math.round(barY + barH * 0.5F + font.ascent(smallSize) * 0.5F);
        ItemIcons.draw(graphics, ItemIcons.FEATHER, barX + ui(10.0F), textBaseline - iconSize,
                iconSize, false, false);
        float textX = barX + ui(10.0F) + iconSize + ui(6.0F);

        // Clip the sentence so a very long name or preview never leaves
        // the strip (the cancel square keeps its own clear zone)
        float cancelW = ui(16.0F);
        float cancelX = Math.round(barX + barW - cancelW - ui(3.0F));
        graphics.enableScissor(Math.round(textX), Math.round(barY),
                Math.round(cancelX - ui(4.0F)), Math.round(barY + barH));
        font.drawWithShadow(graphics, "Replying to ", textX, textBaseline, smallSize,
                VanillaStyle.GRAY_DIM);
        float nameEnd = font.drawWithShadow(graphics, this.replyTarget.name(),
                textX + labelW, textBaseline, smallSize, VanillaStyle.WHITE);
        if (!this.replyTarget.preview().isEmpty()) {
            font.drawWithShadow(graphics, "(" + this.replyTarget.preview() + ")",
                    nameEnd + ui(2.0F), textBaseline, smallSize, VanillaStyle.GRAY_DIM);
        }
        graphics.disableScissor();

        // The square cancel button: a raised stone square fully inside
        // the strip, its pixel cross centered on whole pixels and its
        // body turning red under the pointer
        float cancelY = Math.round(barY + (barH - cancelW) * 0.5F);
        float[] rect = new float[]{cancelX - ui(2.0F), cancelY - ui(2.0F),
                cancelW + ui(4.0F), cancelW + ui(4.0F)};
        boolean hover = inside(rect, mouseX, mouseY);
        VanillaStyle.pixelBorder(graphics, cancelX, cancelY, cancelW, cancelW,
                VanillaStyle.CARD_BORDER);
        VanillaStyle.fill(graphics, cancelX + 1.0F, cancelY + 1.0F, cancelW - 2.0F,
                cancelW - 2.0F, hover ? 0xFF7A2020 : VanillaStyle.INNER_2);
        VanillaStyle.bevel(graphics, cancelX + 1.0F, cancelY + 1.0F, cancelW - 2.0F,
                cancelW - 2.0F, VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);
        VanillaStyle.drawCross(graphics, cancelX + ui(4.0F), cancelY + ui(4.0F),
                ui(8.0F), hover ? VanillaStyle.WHITE : VanillaStyle.GRAY);
        this.replyCancelRect = rect;
    }

    /**
     * The command suggestion panel above the message box: a bordered
     * stone panel listing every team chat command with a short gray
     * description; the hovered row highlights flat and clicking a
     * suggestion types the full command into the box.
     */
    @Override
    protected void renderCommandsPopup(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        this.commandHits.clear();
        if (this.input == null || selfChatBlocked()
                || !this.input.value().startsWith("/")) {
            return;
        }
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float rowH = ui(19.0F);
        float pad = ui(4.0F);
        float panelH = rowH * CHAT_COMMANDS.size() + pad * 2.0F;
        float panelW = inputWidth();
        float panelX = chatLeft();
        // The panel floats above the input, above the reply bar too
        // when reply mode is active
        float panelBottom = this.replyTarget != null
                ? navY() - ui(22.0F) - ui(4.0F) - ui(4.0F) - ui(4.0F) : navY() - ui(4.0F);
        float panelY = panelBottom - panelH;

        VanillaStyle.fill(graphics, panelX, panelY, panelW, panelH, 0xFF202020);
        VanillaStyle.pixelBorder(graphics, panelX, panelY, panelW, panelH, VanillaStyle.BEVEL_LIGHT);
        VanillaStyle.bevel(graphics, panelX + 1, panelY + 1, panelW - 2, panelH - 2,
                VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);

        float rowY = panelY + pad;
        for (ChatCommand command : CHAT_COMMANDS) {
            float[] rect = new float[]{panelX + ui(2.0F), rowY, panelW - ui(4.0F), rowH};
            boolean hover = inside(rect, mouseX, mouseY);
            if (hover) {
                VanillaStyle.fill(graphics, rect[0], rect[1], rect[2], rect[3], VanillaStyle.PLATE);
            }
            this.commandHits.add(new CommandHit(command, rect[0], rect[1], rect[2], rect[3]));
            float baseline = rowY + rowH * 0.5F + font.ascent(smallSize) * 0.5F;
            float labelEnd = font.drawWithShadow(graphics, command.label(),
                    panelX + pad + ui(6.0F), baseline, smallSize, VanillaStyle.WHITE);
            font.drawWithShadow(graphics, command.description(), labelEnd + ui(8.0F),
                    baseline, smallSize, VanillaStyle.GRAY);
            rowY += rowH;
        }
    }

    /**
     * The member drawer: a beveled stone tile sliding out of the
     * members sidebar next to the clicked card, with the four item
     * rows - the book for Profile, the heavy core for Permissions, the
     * barrier for Kick and the ender pearl for Mute/Unmute - drawn as
     * flat stone rows that highlight flat on hover.
     */
    @Override
    protected void renderDrawer(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        ClientTeamState.Member member = drawerMember();
        if (member == null) {
            this.drawerRect = null;
            this.drawerRowRects.clear();
            return;
        }
        this.drawerAmount = Mth.lerp(0.3F, this.drawerAmount, this.drawerClosing ? 0.0F : 1.0F);
        float alpha = Mth.clamp(this.drawerAmount, 0.0F, 1.0F);
        if (alpha < 0.02F) {
            this.drawerRect = null;
            this.drawerRowRects.clear();
            return;
        }

        // Anchor: right of the members sidebar, vertically centered on
        // the member's card, always fully inside the panel
        float sidebarRight = sidebarX() + sidebarWidth();
        float panelH = ui(DRAWER_PAD * 2.0F + DRAWER_ROW_H * 4.0F + DRAWER_GAP * 3.0F);
        float panelW = ui(DRAWER_W);
        float panelX = Math.min(sidebarRight + ui(7.0F),
                this.panelX + this.panelWidth - panelW - ui(10.0F));
        float cardY = sectionsTop() + ui(3.0F) + ui(MEMBER_ROW) * 0.5F - this.memberScroll;
        for (ClientTeamState.Member candidate : ClientTeamState.MEMBERS) {
            if (candidate.id() != null && candidate.id().equals(member.id())) {
                break;
            }
            cardY += ui(MEMBER_ROW) + ui(MEMBER_SPACING);
        }
        float panelY = Math.clamp(cardY - panelH * 0.5F,
                sectionsTop() - ui(2.0F),
                navY() - panelH - ui(4.0F));

        float slide = (1.0F - alpha) * ui(26.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(-slide, 0.0F, 0.0F);

        VanillaStyle.fill(graphics, panelX, panelY, panelW, panelH,
                fadeColor(VanillaStyle.PANEL, alpha));
        VanillaStyle.pixelBorder(graphics, panelX, panelY, panelW, panelH,
                fadeColor(VanillaStyle.BORDER, alpha));
        VanillaStyle.bevel(graphics, panelX + 1, panelY + 1, panelW - 2, panelH - 2,
                fadeColor(VanillaStyle.BEVEL_LIGHT, alpha),
                fadeColor(VanillaStyle.BEVEL_DARK, alpha));

        boolean self = isSelf(member.id());
        boolean canEdit = selfCanEditPerms() && !self && !member.owner()
                && (ClientTeamState.isOwner || member.rank().power() < selfRankPower());
        boolean canKickTarget = canDrawerKick(member) && !self;
        boolean canMuteTarget = canDrawerMute(member) && !self;
        record RowSpec(ItemStack icon, String caption, boolean enabled) {
        }
        List<RowSpec> rows = List.of(
                new RowSpec(new ItemStack(Items.BOOK), "Profile", true),
                new RowSpec(new ItemStack(Items.HEAVY_CORE), "Permissions", canEdit),
                new RowSpec(new ItemStack(Items.BARRIER), "Kick", canKickTarget),
                new RowSpec(new ItemStack(Items.ENDER_PEARL),
                        member.muted() ? "Unmute" : "Mute", canMuteTarget));

        float rowX = panelX + ui(DRAWER_PAD);
        float rowW = panelW - ui(DRAWER_PAD * 2.0F);
        float rowY = panelY + ui(DRAWER_PAD);
        this.drawerRowRects.clear();
        for (RowSpec row : rows) {
            float[] rect = new float[]{rowX, rowY, rowW, ui(DRAWER_ROW_H)};
            this.drawerRowRects.add(rect);
            boolean hover = row.enabled() && alpha > 0.85F && inside(rect, mouseX, mouseY);
            VanillaStyle.fill(graphics, rowX, rowY, rowW, ui(DRAWER_ROW_H),
                    fadeColor(row.enabled() ? hover ? VanillaStyle.PLATE : VanillaStyle.INNER_2
                            : VanillaStyle.INNER, alpha));
            VanillaStyle.pixelBorder(graphics, rowX, rowY, rowW, ui(DRAWER_ROW_H),
                    fadeColor(VanillaStyle.CARD_BORDER, alpha));
            float iconSize = Math.min(ui(DRAWER_ROW_H) * 0.42F, 13.0F * this.uiScale);
            // Real inventory-style item icon drawn as a bare floating
            // sprite (no dim plate behind it - the muted caption and
            // body carry the disabled row alone; the heavy core is a 3D
            // block model, so it needs the item renderer)
            ItemIcons.drawItem(graphics, row.icon(), rowX + ui(7.0F),
                    rowY + (ui(DRAWER_ROW_H) - iconSize) * 0.5F, iconSize, false);
            float captionSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
            font.drawWithShadow(graphics, row.caption(), rowX + ui(24.0F),
                    rowY + ui(DRAWER_ROW_H) * 0.5F + font.ascent(captionSize) * 0.5F,
                    captionSize, fadeColor(row.enabled()
                            ? (hover ? VanillaStyle.WHITE : VanillaStyle.GRAY)
                            : VanillaStyle.GRAY_DIM, alpha));
            rowY += ui(DRAWER_ROW_H) + ui(DRAWER_GAP);
        }
        graphics.pose().popPose();

        this.drawerRect = new float[]{panelX, panelY, panelW, panelH};
    }

    /**
     * The requests badge: a red square carrying the number of pending
     * join requests, floating left of the Requests button of the wood
     * header.
     */
    @Override
    protected void renderRequestsBadge(GuiGraphics graphics, ModernFont font, float x, float y) {
        if (!selfCanAccept() || ClientTeamState.REQUESTS.isEmpty()) {
            return;
        }
        float leaveW = ui(44.0F);
        float leaveX = x + this.panelWidth - ui(3.0F) - leaveW;
        float badgeX = leaveX - ui(84.0F) - ui(4.0F) - ui(17.0F);
        float badgeY = headerY() + ui(5.0F);
        float badge = ui(13.0F);
        VanillaStyle.fill(graphics, badgeX, badgeY, badge, badge, VanillaStyle.RED);
        VanillaStyle.pixelBorder(graphics, badgeX, badgeY, badge, badge, VanillaStyle.CARD_BORDER);
        String count = ClientTeamState.REQUESTS.size() > 9 ? "9+"
                : String.valueOf(ClientTeamState.REQUESTS.size());
        float tiny = ModernTheme.fs(ModernTheme.FONT_SMALL) * 0.85F;
        font.drawWithShadow(graphics, count, badgeX + (badge - font.width(count, tiny)) * 0.5F,
                badgeY + badge * 0.5F + font.ascent(tiny) * 0.5F, tiny, VanillaStyle.WHITE);
    }

    // ------------------------------------------------------------------
    // Input routing
    // ------------------------------------------------------------------

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float chatLeft = chatLeft();
        float chatRight = chatLeft + chatWidth();
        float top = sectionsTop();
        float bottom = chatBottom();
        if (mouseX >= chatLeft && mouseX <= chatRight && mouseY >= top && mouseY <= bottom) {
            ModernFont font = ModernFont.get();
            float viewHeight = bottom - top;
            float maxScroll = Math.max(0.0F, chatContentHeight(font) - viewHeight);
            this.chatTargetScroll = Math.clamp(this.chatTargetScroll - (float) scrollY * ui(34.0F),
                    0.0F, maxScroll);
            this.followBottom = maxScroll <= 0.0F || this.chatTargetScroll >= maxScroll - 1.0F;
            return true;
        }
        float sidebarRight = sidebarX() + sidebarWidth();
        if (mouseX >= sidebarX() && mouseX <= sidebarRight && mouseY >= top
                && mouseY <= sidebarBottom()) {
            float viewHeight = sidebarBottom() - top;
            float contentHeight = ClientTeamState.MEMBERS.size()
                    * (ui(MEMBER_ROW) + ui(MEMBER_SPACING)) - ui(MEMBER_SPACING);
            float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
            this.memberTargetScroll = Math.clamp(
                    this.memberTargetScroll - (float) scrollY * ui(22.0F), 0.0F, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /**
     * Glides the pixel conversation to the message a reply points at
     * and flashes it with the golden border, exactly like the shared
     * design but with this layout's geometry.
     */
    @Override
    protected void jumpToMessage(long messageId) {
        ModernFont font = ModernFont.get();
        float top = sectionsTop();
        float viewHeight = chatBottom() - top;
        float cursor = top + ui(2.0F);
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            MessageLayout layout = layoutMessage(font, message);
            if (message.messageId() == messageId) {
                float maxScroll = Math.max(0.0F, chatContentHeight(font) - viewHeight);
                this.chatTargetScroll = Math.clamp(cursor + layout.rowH() * 0.5F - viewHeight * 0.5F,
                        0.0F, maxScroll);
                this.followBottom = false;
                this.highlightMessageId = messageId;
                this.highlightTime = System.currentTimeMillis();
                return;
            }
            cursor += layout.rowH() + ui(ROW_SPACING);
        }
        showStatus("The original message is no longer available.", ModernTheme.TEXT_DIM);
    }
}
