package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.NavButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.team.MessageLevels;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The main team screen (860 x 440 design units). The window is split in
 * two: a left members section with a lighter background (a card per
 * member with the decorative frame image carrying the skin face, the
 * presence dot, the white name with the rank in parentheses directly
 * above the lifetime playtime and jump count, and a bottom navigation
 * bar section - a visible sharp-cornered footer strip holding the
 * Profile, Settings (glow ink sac) and Invite (book and quill)
 * buttons), and the large group chat area on the right.
 *
 * The conversation is a real messenger: the messages you send sit on
 * the RIGHT with your face at the far right edge, every received
 * message (from teammates or the system) sits on the LEFT with the
 * sender's face at the far left. Each bubble grows a classic curved
 * messenger tail out of its edge toward the sender's
 * face: a slim asymmetric wedge with a concave underside and a fully
 * rounded tip, blended into the body as one seamless piece. System
 * announcements arrive like a member without a profile: just a bubble
 * from the left under the purple "System" label, and milestone
 * announcements render the unlocked chat level with its color and item
 * icon. The system text itself is colored: the event keyword of every
 * announcement (online, kicked, left, joined) keeps its own color, and
 * the Top leaderboard paints its title and the first three ranked
 * names.
 *
 * The conversation scrolls smoothly (an eased glide toward the scroll
 * target) and jumps to a replied-to message the same way: pressing a
 * reply preview glides the view to the original message and flashes it
 * briefly.
 *
 * Every received member bubble carries a small curved reply arrow in
 * its bottom-right corner: pressing it opens the reply bar above the
 * input (a feather item, "Replying to ..." and the first words of the
 * original message) with an X to cancel, and the sent reply shows a
 * clickable preview above its bubble.
 *
 * The message box is a light-black sharp-cornered field whose frame
 * lights up orange only while writing (focused with text) and rests
 * gray otherwise. Typing "/" in it opens the command suggestion panel
 * above the box: every team chat command with a short gray
 * description, and clicking a suggestion types the full command.
 *
 * The whole screen follows the player's selected chat design (the
 * ChatTheme picked in the personal profile): the window panel, both
 * sections, the member cards, the bubbles, every button, the popups
 * and the small details - the accent underline of the header and the
 * glow around the own bubbles - all read from ChatThemes.current().
 *
 * The Vanilla design does not recolor this layout: it swaps it for the
 * complete pixel rebuild (VanillaChatScreen), a subclass that keeps
 * every interaction of this class - scrolling, replies, the drawer,
 * the command suggestions, the permission gates and the network calls -
 * while replacing the whole visual pipeline.
 *
 * Clicking a member card opens the member drawer: four separate action
 * tiles sliding out next to the card with real Minecraft item icons -
 * Profile (book, everyone), Permissions (heavy core, owner only),
 * Kick (barrier, owner only) and Mute (ender pearl, owner only, blocks
 * team chat until unmuted).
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
    // Message bubble geometry: face - tail - bubble. The tail is the
    // classic messenger tail: a slim asymmetric wedge with a concave
    // underside and a rounded tip that sweeps from the bubble edge down
    // toward the sender's face
    private static final float TAIL_WIDTH = 7.0F;
    private static final float TAIL_BASE_TOP = 5.0F;
    private static final float TAIL_BASE_BOTTOM = 2.0F;
    private static final float TAIL_TIP_DROP = 5.0F;
    private static final float BUBBLE_PAD = 9.0F;
    private static final int MAX_LINES_PER_MESSAGE = 13;
    // The curved reply arrow inside received bubbles
    private static final float REPLY_ARROW = 11.0F;
    // The member drawer: four tiles sliding out of the members sidebar
    private static final float DRAWER_W = 158.0F;
    private static final float DRAWER_ROW_H = 34.0F;
    private static final float DRAWER_GAP = 5.0F;
    private static final float DRAWER_PAD = 8.0F;
    // The outlined navigation bar container at the bottom of the
    // members section
    private static final float NAV_PAD = 5.0F;

    // Fields and hook methods the vanilla rebuild shares with this
    // layout: the interaction state (scrolling, reply, drawer, hit
    // rectangles) and the permission gates live here once, while every
    // visual method can be replaced by the pixel subclass.
    protected ModernEditBox input;
    protected float chatScroll;
    protected float chatTargetScroll;
    protected boolean followBottom = true;
    protected boolean snapScroll = true;
    protected float memberScroll;
    protected float memberTargetScroll;

    // Reply state: the message being answered (null = normal mode),
    // keeping a short preview of its text for the reply bar
    protected record ReplyTarget(long messageId, String name, String preview) {
    }

    protected ReplyTarget replyTarget;
    protected float[] replyCancelRect;

    // The member drawer
    protected UUID drawerMemberId;
    protected float drawerAmount;
    protected boolean drawerClosing;
    protected float[] drawerRect;
    protected final List<float[]> drawerRowRects = new ArrayList<>();

    // Hit areas captured while rendering (checked on the next click)
    protected record CardHit(UUID memberId, float x, float y, float w, float h) {
    }

    protected final List<CardHit> memberCardHits = new ArrayList<>();
    protected final Map<Long, float[]> replyArrowHits = new HashMap<>();
    protected final Map<Long, float[]> replyPreviewHits = new HashMap<>();

    // The team chat commands offered as suggestions: typing "/" in the
    // message box lists them above the input, each with a short gray
    // description, and clicking one types the full command into the box
    protected record ChatCommand(String label, String description) {
    }

    protected static final List<ChatCommand> CHAT_COMMANDS = List.of(
            new ChatCommand("/Top", "Show the top members by messages"),
            new ChatCommand("/States", "Show the team states"));

    protected record CommandHit(ChatCommand command, float x, float y, float w, float h) {
    }

    protected final List<CommandHit> commandHits = new ArrayList<>();

    // Jump-to-message flash
    protected long highlightMessageId;
    protected long highlightTime;

    public TeamChatScreen() {
        super(Component.literal("Team Chat"), WIDTH, HEIGHT);
    }

    // The window panel of the screen follows the selected chat design
    @Override
    protected int panelBackground() {
        return ChatThemes.current().panelBg;
    }

    @Override
    protected int panelStrokeColor() {
        return ChatThemes.current().panelStroke;
    }

    @Override
    protected float panelCornerRadius() {
        return ChatThemes.current().panelRadius;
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
        return this.panelY + this.panelHeight - ui(12.0F) - ui(NAV_PAD) - ui(NAV_HEIGHT);
    }

    private float sidebarBottom() {
        return navY() - ui(NAV_PAD) - ui(9.0F);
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

    /**
     * The exact width of the message input box (the reply bar copies
     * it, so both rectangles line up perfectly).
     */
    private float inputWidth() {
        return chatWidth() - ui(38.0F) - ui(6.0F);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        ChatTheme theme = ChatThemes.current();

        // Header buttons (top-right): Requests for the owner, Leave for
        // all. Both open a menu that carries its own sound, so their
        // vanilla UI click stays silent (ModernButton.suppressVanillaClick)
        float leaveX = x + this.panelWidth - ui(16.0F) - ui(34.0F);
        this.addRenderableWidget(new ModernButton(
                Math.round(leaveX), Math.round(y + ui(14.0F)), Math.round(ui(34.0F)), Math.round(ui(28.0F)),
                Component.literal(""), button -> confirmLeave())
                .icon(Icons.Type.EXIT)
                .colors(theme.buttonBg, theme.buttonBgHover, theme.buttonBgPressed)
                .cornerRadius(theme.buttonRadius)
                .suppressVanillaClick());
        if (selfCanAccept()) {
            float requestsX = leaveX - ui(104.0F) - ui(6.0F);
            this.addRenderableWidget(new ModernButton(
                    Math.round(requestsX), Math.round(y + ui(14.0F)),
                    Math.round(ui(104.0F)), Math.round(ui(28.0F)),
                    Component.literal("Requests"), button -> openRequests())
                    .icon(Icons.Type.PERSON_PLUS)
                    .fontSize(ModernTheme.FONT_SMALL)
                    .colors(theme.buttonBg, theme.buttonBgHover, theme.buttonBgPressed)
                    .cornerRadius(theme.buttonRadius)
                    .suppressVanillaClick());
        }

        // Chat input row: the message box carries the chat design's own
        // surface and corner style, and its transparent hint carries the
        // paper item at the exact size of the font
        float inputY = y + this.panelHeight - ui(44.0F);
        float sendWidth = ui(38.0F);
        float inputWidth = inputWidth();
        ModernEditBox chatInput = new ModernEditBox(Math.round(chatLeft()), Math.round(inputY),
                Math.round(inputWidth), Math.round(ui(32.0F)))
                .hint(inputHint())
                .maxLength(256)
                .cornerRadius(theme.inputRadius)
                .chatStyle(theme.inputBg, theme.inputIdleStroke, theme.inputActiveStroke);
        if (!selfChatBlocked()) {
            chatInput.hintItem(ItemIcons.PAPER);
        }
        this.input = chatInput;
        this.addRenderableWidget(this.input);
        this.setInitialFocus(this.input);

        this.addRenderableWidget(new ModernButton(
                Math.round(chatLeft() + inputWidth + ui(6.0F)), Math.round(inputY),
                Math.round(sendWidth), Math.round(ui(32.0F)),
                Component.literal(""), button -> sendMessage())
                .colors(theme.accent, theme.accentHover, theme.accentPressed)
                .textColor(theme.textOnAccent)
                .cornerRadius(theme.buttonRadius)
                .icon(Icons.Type.SEND));

        // Bottom navigation of the members section: Profile, Settings,
        // Invite - three compact buttons filling the sharp-cornered
        // navigation bar strip that runs from the panel's left border to
        // the section separator. Settings carries the glow ink sac
        // item and Invite the book and quill item, exactly like the real
        // vanilla item sprites.
        float navBarLeft = this.panelX + ui(0.25F);
        float navBarW = separatorX() + ui(0.75F) - navBarLeft;
        float navGap = ui(4.0F);
        float navW = (navBarW - ui(NAV_PAD) * 2.0F - navGap * 2.0F) / 3.0F;
        float navX = navBarLeft + ui(NAV_PAD);
        // The three navigation buttons open menus with their own sound,
        // so their vanilla UI click stays silent (NavButton.
        // suppressVanillaClick), and they follow the chat design
        this.addRenderableWidget(NavButton.profileButton(
                Math.round(navX), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_HEIGHT)),
                button -> openProfile())
                .style(theme.buttonBg, theme.buttonBgHover, theme.disabledBg,
                        theme.textDim, theme.labelHint, theme.buttonRadius)
                .suppressVanillaClick());
        NavButton settingsButton = new NavButton(
                Math.round(navX + navW + navGap), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_HEIGHT)),
                ItemIcons.GLOW_INK_SAC, "Settings", button -> openSettings())
                .style(theme.buttonBg, theme.buttonBgHover, theme.disabledBg,
                        theme.textDim, theme.labelHint, theme.buttonRadius)
                .suppressVanillaClick();
        settingsButton.active = selfCanSettings();
        this.addRenderableWidget(settingsButton);
        NavButton inviteButton = new NavButton(
                Math.round(navX + (navW + navGap) * 2.0F), Math.round(navY()),
                Math.round(navW), Math.round(ui(NAV_HEIGHT)),
                ItemIcons.BOOK_AND_QUILL, "Invite", button -> openInvite())
                .style(theme.buttonBg, theme.buttonBgHover, theme.disabledBg,
                        theme.textDim, theme.labelHint, theme.buttonRadius)
                .suppressVanillaClick();
        inviteButton.active = selfCanInvite();
        this.addRenderableWidget(inviteButton);
    }

    private boolean selfMuted() {
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.muted();
    }

    /**
     * Whether the local player cannot write right now: muted by a
     * moderator or blocked through their role permissions.
     */
    protected boolean selfChatBlocked() {
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && (self.muted() || self.blockMessages());
    }

    /**
     * The message box hint reflects why the player cannot write.
     */
    protected String inputHint() {
        ClientTeamState.Member self = ClientTeamState.self();
        if (self == null) {
            return "Type a message...";
        }
        if (self.muted()) {
            return "You are muted in this team";
        }
        if (self.blockMessages()) {
            return "You cannot send messages in this team";
        }
        return "Type a message...";
    }

    /**
     * The local player's own role flags for gating the navigation and
     * the member drawer (the owner entry carries every permission).
     */
    private boolean selfCanKick() {
        if (ClientTeamState.isOwner) {
            return true;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.canKick();
    }

    private boolean selfCanMute() {
        if (ClientTeamState.isOwner) {
            return true;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.canMute();
    }

    protected boolean selfCanSettings() {
        if (ClientTeamState.isOwner) {
            return true;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.canSettings();
    }

    protected boolean selfCanInvite() {
        if (ClientTeamState.isOwner) {
            return true;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.canInvite();
    }

    protected boolean selfCanAccept() {
        if (ClientTeamState.isOwner) {
            return true;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.canAccept();
    }

    /**
     * Only the owner and the Co-Owners may open the permission menu.
     */
    protected boolean selfCanEditPerms() {
        if (ClientTeamState.isOwner) {
            return true;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self != null && self.rank() == TeamRank.CO_OWNER;
    }

    protected boolean isSelf(UUID senderId) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && senderId != null
                && senderId.equals(minecraft.player.getUUID());
    }

    /**
     * Whether the sender's rank item icon shows next to their rank name:
     * the live value of their role for current members, on by default
     * for everyone else (for example old messages of members who left).
     */
    protected boolean showRankIcon(UUID senderId) {
        if (senderId == null) {
            return true;
        }
        ClientTeamState.Member member = ClientTeamState.findMember(senderId);
        return member == null || member.showIcon();
    }

    protected void openRequests() {
        if (this.minecraft != null) {
            UiSounds.playMenu();
            this.minecraft.setScreen(ChatScreens.requests());
        }
    }

    protected void openProfile() {
        if (this.minecraft != null) {
            UiSounds.playMenu();
            this.minecraft.setScreen(ChatScreens.profile());
        }
    }

    protected void openSettings() {
        if (this.minecraft != null && selfCanSettings()) {
            UiSounds.playMenu();
            this.minecraft.setScreen(ChatScreens.settings());
        }
    }

    protected void openInvite() {
        if (this.minecraft != null && selfCanInvite()) {
            UiSounds.playMenu();
            this.minecraft.setScreen(ChatScreens.invite());
        }
    }

    protected void confirmLeave() {
        if (this.minecraft != null) {
            UiSounds.playWarning();
            this.minecraft.setScreen(ChatScreens.confirmLeave(this));
        }
    }

    protected void sendMessage() {
        String message = this.input == null ? "" : this.input.value().trim();
        if (message.isEmpty()) {
            return;
        }
        long replyId = this.replyTarget == null ? 0L : this.replyTarget.messageId();
        PacketDistributor.sendToServer(TeamActionPayload.chat(message, replyId));
        this.input.setValue("");
        this.replyTarget = null;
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

    protected record MessageLayout(List<String> lines, float bubbleW, float bubbleH,
                                 float rowH, boolean right, boolean system,
                                 float aboveH, float levelW) {
    }

    protected MessageLayout layoutMessage(ModernFont font, ClientTeamState.Message message) {
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        // Bubbles of received member messages reserve room for the reply
        // arrow in their bottom-right corner. Own messages sit on the
        // right of the conversation, everything received (members and
        // system announcements) on the left.
        boolean system = message.system();
        boolean right = isSelf(message.senderId());
        float arrowRoom = !system && !right ? ui(REPLY_ARROW) + ui(3.0F) : 0.0F;
        // The States panel reserves room for the item icon drawn before
        // every line
        float iconPad = system && isStatesPanel(message.text()) ? ui(17.0F) : 0.0F;
        float availableText = chatWidth() - ui(FACE_SIZE) - ui(TAIL_WIDTH)
                - ui(BUBBLE_PAD) * 2.0F - iconPad - arrowRoom - ui(2.0F);
        List<String> lines = font.splitLines(message.text(), availableText, fontSize);
        // The Top leaderboard is one line per member and reads top to
        // bottom, so it is allowed to grow beyond the normal bubble cap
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
        // Sender name and rank in parentheses inside the bubble
        float nameRowH = 0.0F;
        float nameW = 0.0F;
        if (!system) {
            nameRowH = font.lineHeight(smallSize) + ui(3.0F);
            nameW = font.width(message.name(), smallSize)
                    + ui(2.0F) + RankStyle.labelWidth(font, message.rank(), true, smallSize,
                    showRankIcon(message.senderId()));
        }
        // The milestone announcement shows the unlocked level with its
        // item icon on an extra line inside the system bubble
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
        float bubbleW = Math.min(chatWidth() - ui(FACE_SIZE) - ui(TAIL_WIDTH),
                ui(BUBBLE_PAD) + iconPad + contentWidth + ui(BUBBLE_PAD) + arrowRoom);
        float bubbleH = ui(BUBBLE_PAD) + nameRowH
                + lines.size() * font.lineHeight(fontSize) + levelLineH + ui(BUBBLE_PAD - 2.0F);
        // The line above the bubble: the purple System label or the
        // clickable reply preview
        float aboveH = system || message.replyToId() > 0L
                ? font.lineHeight(smallSize) + ui(2.0F) : 0.0F;
        return new MessageLayout(lines, bubbleW, bubbleH, aboveH + bubbleH,
                right, system, aboveH, levelW);
    }

    protected float chatContentHeight(ModernFont font) {
        float total = 0.0F;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            total += layoutMessage(font, message).rowH() + ui(CARD_SPACING);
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
            // The wheel moves the scroll target; the view glides toward
            // it smoothly every frame (smooth scrolling)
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // 0. Clicking a command suggestion types the full command
            // into the message box (the box keeps its focus)
            for (CommandHit hit : this.commandHits) {
                if (mouseX >= hit.x() && mouseX <= hit.x() + hit.w()
                        && mouseY >= hit.y() && mouseY <= hit.y() + hit.h()) {
                    UiSounds.playClick();
                    if (this.input != null) {
                        this.input.setValue(hit.command().label());
                    }
                    return true;
                }
            }
            // 1. The member drawer consumes the click first
            if (this.drawerMemberId != null && this.drawerAmount > 0.6F && this.drawerRect != null) {
                if (inside(this.drawerRect, mouseX, mouseY)) {
                    handleDrawerClick(mouseX, mouseY);
                    return true;
                }
                closeDrawer();
                // A click on another member card swaps the drawer to that
                // member, anything else just closes it
                CardHit card = cardAt(mouseX, mouseY);
                if (card != null) {
                    UiSounds.playClick();
                    openDrawer(card.memberId());
                }
                return true;
            }
            // 2. The X of the reply bar cancels reply mode
            if (this.replyTarget != null && this.replyCancelRect != null
                    && inside(this.replyCancelRect, mouseX, mouseY)) {
                UiSounds.playClick();
                this.replyTarget = null;
                return true;
            }
            // 3. The curved reply arrow of a received bubble
            for (Map.Entry<Long, float[]> hit : this.replyArrowHits.entrySet()) {
                if (inside(hit.getValue(), mouseX, mouseY)) {
                    UiSounds.playClick();
                    startReply(hit.getKey());
                    return true;
                }
            }
            // 4. The reply preview above a bubble jumps to the original
            // message it answered
            for (Map.Entry<Long, float[]> hit : this.replyPreviewHits.entrySet()) {
                if (inside(hit.getValue(), mouseX, mouseY)) {
                    UiSounds.playClick();
                    jumpToMessage(hit.getKey());
                    return true;
                }
            }
            // 5. Member cards open the member drawer
            CardHit card = cardAt(mouseX, mouseY);
            if (card != null) {
                UiSounds.playClick();
                openDrawer(card.memberId());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    protected boolean inside(float[] rect, double mouseX, double mouseY) {
        return mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                && mouseY >= rect[1] && mouseY <= rect[1] + rect[3];
    }

    private CardHit cardAt(double mouseX, double mouseY) {
        for (CardHit card : this.memberCardHits) {
            if (mouseX >= card.x() && mouseX <= card.x() + card.w()
                    && mouseY >= card.y() && mouseY <= card.y() + card.h()) {
                return card;
            }
        }
        return null;
    }

    private ClientTeamState.Message messageById(long messageId) {
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            if (message.messageId() == messageId) {
                return message;
            }
        }
        return null;
    }

    private void startReply(long messageId) {
        ClientTeamState.Message message = messageById(messageId);
        if (message == null || message.system()) {
            return;
        }
        this.replyTarget = new ReplyTarget(messageId, message.name(), previewOf(message.text()));
    }

    /**
     * The first words of a message for the reply bar: at most five
     * words, with three trailing dots only when the original text
     * continues beyond them.
     */
    private static String previewOf(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String[] words = trimmed.split("\\s+");
        int count = Math.min(words.length, 5);
        StringBuilder preview = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                preview.append(' ');
            }
            preview.append(words[i]);
        }
        if (words.length > 5) {
            preview.append("...");
        }
        return preview.toString();
    }

    /**
     * Glides the conversation to the message a reply points at and
     * flashes it for a moment: the scroll target moves to center the
     * original message and the view animates toward it smoothly.
     */
    protected void jumpToMessage(long messageId) {
        ModernFont font = ModernFont.get();
        float top = this.panelY + ui(TOP);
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
            cursor += layout.rowH() + ui(CARD_SPACING);
        }
        showStatus("The original message is no longer available.", ModernTheme.TEXT_DIM);
    }

    private void openDrawer(UUID memberId) {
        this.drawerMemberId = memberId;
        this.drawerClosing = false;
        this.drawerAmount = Math.max(this.drawerAmount, 0.0F);
    }

    private void closeDrawer() {
        if (this.drawerMemberId != null) {
            this.drawerClosing = true;
        }
    }

    protected ClientTeamState.Member drawerMember() {
        if (this.drawerMemberId == null) {
            return null;
        }
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (this.drawerMemberId.equals(member.id())) {
                return member;
            }
        }
        return null;
    }

    private void handleDrawerClick(double mouseX, double mouseY) {
        ClientTeamState.Member member = drawerMember();
        if (member == null) {
            closeDrawer();
            return;
        }
        boolean self = isSelf(member.id());
        for (int row = 0; row < this.drawerRowRects.size(); row++) {
            if (!inside(this.drawerRowRects.get(row), mouseX, mouseY)) {
                continue;
            }
            switch (row) {
                case 0 -> { // Profile: every member can use it
                    if (this.minecraft != null) {
                        UiSounds.playClick();
                        UiSounds.playMenu();
                        this.minecraft.setScreen(ChatScreens.memberProfile(this, member.id()));
                    }
                }
                case 1 -> { // Permissions: owner and Co-Owners, never on
                    // yourself, the team owner or your own rank level
                    if (selfCanEditPerms() && !self && !member.owner()
                            && (ClientTeamState.isOwner
                            || member.rank().power() < selfRankPower())
                            && this.minecraft != null) {
                        UiSounds.playClick();
                        UiSounds.playMenu();
                        this.minecraft.setScreen(ChatScreens.memberPermissions(this, member.id()));
                    }
                }
                case 2 -> { // Kick: needs the kick permission and a lower rank
                    if (canDrawerKick(member) && !self) {
                        UiSounds.playClick();
                        PacketDistributor.sendToServer(TeamActionPayload.kick(member.id()));
                        closeDrawer();
                    }
                }
                case 3 -> { // Mute toggle: needs the mute permission and a
                    // lower rank, never yourself
                    if (canDrawerMute(member) && !self) {
                        UiSounds.playClick();
                        PacketDistributor.sendToServer(TeamActionPayload.mute(member.id(), !member.muted()));
                        closeDrawer();
                    }
                }
                default -> {
                }
            }
            return;
        }
        // A click on the drawer padding keeps it open
    }

    /**
     * The local player's rank power for the drawer gating.
     */
    protected int selfRankPower() {
        if (ClientTeamState.isOwner) {
            return Integer.MAX_VALUE;
        }
        ClientTeamState.Member self = ClientTeamState.self();
        return self == null ? 1 : self.rank().power();
    }

    /**
     * Drawer gating: the kick button needs the kick permission and a
     * target strictly below the viewer's rank (never the owner).
     */
    protected boolean canDrawerKick(ClientTeamState.Member member) {
        return selfCanKick() && !member.owner()
                && member.rank().power() < selfRankPower();
    }

    /**
     * Drawer gating: the mute button needs the mute permission and a
     * target strictly below the viewer's rank (never the owner).
     */
    protected boolean canDrawerMute(ClientTeamState.Member member) {
        return selfCanMute() && !member.owner()
                && member.rank().power() < selfRankPower();
    }

    @Override
    public void onClose() {
        // Esc closes the drawer first, the whole screen second
        if (this.drawerMemberId != null) {
            closeDrawer();
            return;
        }
        super.onClose();
    }

    @Override
    public void tick() {
        // Retire the finished close animation
        if (this.drawerClosing && this.drawerMemberId != null && this.drawerAmount < 0.04F) {
            this.drawerMemberId = null;
            this.drawerClosing = false;
        }
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float x = this.panelX;
        float y = this.panelY;

        this.memberCardHits.clear();
        this.replyArrowHits.clear();
        this.replyPreviewHits.clear();

        renderHeader(graphics, font, x, y);
        renderMembersSection(graphics, font);
        renderChatArea(graphics, font, mouseX, mouseY);
        renderDrawer(graphics, font, mouseX, mouseY);
        renderReplyBar(graphics, font, mouseX, mouseY);
        renderCommandsPopup(graphics, font, mouseX, mouseY);
        renderRequestsBadge(graphics, font, x, y);
    }

    /**
     * The full-width header: the team name in its own color in the
     * top-left corner, plus the section labels above the two sections.
     * (The public/private status and the small lowercase member counter
     * next to the name were removed: the uppercase MEMBERS n/max label
     * under the name is the one counter that stays.)
     */
    protected void renderHeader(GuiGraphics graphics, ModernFont font, float x, float y) {
        ChatTheme theme = ChatThemes.current();
        float titleSize = ModernTheme.fs(ModernTheme.FONT_TITLE);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);

        font.draw(graphics, ClientTeamState.teamName, x + ui(16.0F), y + ui(28.0F),
                titleSize, ClientTeamState.teamColor);

        // Section labels
        int memberCount = ClientTeamState.MEMBERS.size();
        font.draw(graphics, "MEMBERS " + memberCount + "/" + ClientTeamState.maxMembers,
                sidebarX(), y + ui(44.0F), smallSize, theme.labelHint);
        font.draw(graphics, "TEAM CHAT", chatLeft(), y + ui(44.0F), smallSize, theme.labelHint);

        // Separator under the whole header. Designs with a header accent
        // lead the line with a colored segment (the whole width when the
        // accent width is negative); the segments sit edge to edge so no
        // two half-transparent lines ever overlap
        float lineY = y + ui(54.0F);
        float left = x + ui(16.0F);
        float right = x + this.panelWidth - ui(16.0F);
        float accentWidth = theme.headerAccentWidth == 0.0F ? 0.0F
                : theme.headerAccentWidth < 0.0F ? right - left
                : Math.min(ui(theme.headerAccentWidth), right - left);
        if (accentWidth > 0.0F) {
            ModernGraphics.fillLine(graphics, left, lineY, left + accentWidth, lineY,
                    ui(1.0F), theme.headerAccent);
            left += accentWidth;
        }
        if (right > left) {
            ModernGraphics.fillLine(graphics, left, lineY, right, lineY, ui(1.0F), theme.stroke);
        }
        // Separator between the members section and the chat. It uses the
        // exact thickness and position of the navigation bar's right
        // border, so the vertical line flows seamlessly into the bar below
        ModernGraphics.fillLine(graphics, separatorX(),
                y + ui(TOP) - ui(4.0F),
                separatorX(),
                y + this.panelHeight - ui(12.0F), ui(1.5F), theme.stroke);
    }

    /**
     * The x position of the vertical separator between the members
     * section and the chat area. The bottom navigation bar docks exactly
     * onto this line from the left.
     */
    private float separatorX() {
        return this.panelX + ui(SIDEBAR_X_OFF) + sidebarWidth() + ui(4.0F);
    }

    protected void renderMembersSection(GuiGraphics graphics, ModernFont font) {
        ChatTheme theme = ChatThemes.current();
        float sidebarX = sidebarX();
        float top = this.panelY + ui(TOP);
        float bottom = sidebarBottom();

        // Section background: lighter than the chat area, always inside
        // the section separator line
        ModernGraphics.fillRoundRect(graphics, sidebarX, top, sidebarWidth(), bottom - top,
                theme.cardRadius, theme.sidebarBg);

        // The bottom navigation bar: a sharp-cornered strip with its own
        // visible footer color, docked between the panel's left border
        // and the section separator - flush with both, so its left
        // border continues the panel outline and its right border IS
        // the separator line. It frames the Profile / Settings / Invite
        // buttons as one navigation bar.
        float navTop = navY() - ui(NAV_PAD);
        float navH = ui(NAV_HEIGHT) + ui(NAV_PAD) * 2.0F;
        float barLeft = this.panelX + ui(0.25F);
        float barRight = separatorX() + ui(0.75F);
        ModernGraphics.fillRoundRect(graphics, barLeft, navTop, barRight - barLeft, navH,
                0.0F, theme.navbarBg);
        ModernGraphics.strokeRoundRect(graphics, this.panelX + ui(1.0F), navTop,
                separatorX() - this.panelX - ui(1.0F), navH, 0.0F, ui(1.5F), theme.stroke);

        float viewHeight = bottom - top;
        float contentHeight = ClientTeamState.MEMBERS.size()
                * (ui(MEMBER_ROW) + ui(MEMBER_SPACING)) - ui(MEMBER_SPACING);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        this.memberTargetScroll = Math.clamp(this.memberTargetScroll, 0.0F, maxScroll);
        // Smooth scrolling: the view glides toward the target every frame
        this.memberScroll = Mth.lerp(0.35F, this.memberScroll, this.memberTargetScroll);
        if (Math.abs(this.memberScroll - this.memberTargetScroll) < 0.25F) {
            this.memberScroll = this.memberTargetScroll;
        }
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
                    viewHeight - ui(8.0F), 0.0F, theme.scrollTrack);
            float thumbHeight = Math.max(ui(18.0F),
                    (viewHeight - ui(8.0F)) * viewHeight / contentHeight);
            float thumbY = top + ui(4.0F) + (viewHeight - ui(8.0F) - thumbHeight)
                    * (this.memberScroll / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(3.0F), thumbHeight,
                    0.0F, theme.scrollThumb);
        }
    }

    /**
     * One member card: the member's profile picture - the decorative
     * frame image carrying the skin face - with the presence dot on the
     * left, the white name with the rank in parentheses, and the
     * lifetime playtime (ticking live) and jump count directly under it.
     * Clicking the card opens the member drawer.
     */
    protected void drawMemberCard(GuiGraphics graphics, ModernFont font, float sidebarX,
                                 float rowY, ClientTeamState.Member member) {
        ChatTheme theme = ChatThemes.current();
        boolean selected = member.id() != null && member.id().equals(this.drawerMemberId);
        ModernGraphics.fillRoundRect(graphics, sidebarX, rowY, sidebarWidth(), ui(MEMBER_ROW),
                theme.cardRadius, selected
                        ? ModernButton.blend(theme.cardBg, theme.cardBgHover, 0.7F)
                        : theme.cardBg);

        float faceSize = ui(MEMBER_FACE_SIZE);
        float faceX = sidebarX + ui(9.0F);
        float faceY = rowY + (ui(MEMBER_ROW) - faceSize) * 0.5F;
        // The member's profile picture: the selected frame design drawn
        // in the member's rank color
        TeamRank rank = member.rank();
        FaceRenderer.drawFramedFace(graphics, member.id(), member.name(), faceX, faceY,
                faceSize, ClientTeamState.teamColor, RankStyle.color(rank));
        FaceRenderer.drawPresenceDot(graphics, faceX + faceSize, faceY + faceSize, member.online());

        float textX = faceX + faceSize + ui(9.0F);
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        // The name row sits a little lower so it lines up naturally
        // with the middle of the face
        float nameBaseline = faceY + font.ascent(nameSize) + ui(2.5F);
        // White name with the rank in parentheses directly after it,
        // painted in the rank's own color, and the member's rank item
        // icon after the parentheses (when their role shows it)
        float nameEnd = font.draw(graphics, member.name(), textX, nameBaseline,
                nameSize, 0xFFFFFFFF);
        RankStyle.drawLabel(font, graphics, rank, true, nameEnd + ui(2.0F),
                nameBaseline, nameSize, 1.0F, member.showIcon());

        String playtime = ClientTeamState.formatPlaytime(ClientTeamState.livePlaytime(member));
        String stats = playtime + " - " + member.jumps() + " jumps - " + member.messages() + " msgs";
        float statsBaseline = faceY + faceSize - ui(2.0F) - font.descent(
                ModernTheme.fs(ModernTheme.FONT_SMALL));
        font.draw(graphics, stats, textX, statsBaseline,
                ModernTheme.fs(ModernTheme.FONT_SMALL), theme.labelHint);

        if (member.muted()) {
            // A tiny muted marker at the card's right edge
            Icons.draw(graphics, Icons.Type.MUTE,
                    sidebarX + sidebarWidth() - ui(12.0F), rowY + ui(11.0F),
                    ui(9.0F), theme.labelHint, 1.4F * this.uiScale);
        }
        if (member.id() != null) {
            this.memberCardHits.add(new CardHit(member.id(), sidebarX, rowY,
                    sidebarWidth(), ui(MEMBER_ROW)));
        }
    }

    protected void renderChatArea(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        ChatTheme theme = ChatThemes.current();
        float chatX = chatLeft();
        float top = this.panelY + ui(TOP);
        float bottom = chatBottom();
        float viewHeight = bottom - top;

        // Chat area surface: a little darker than the members sidebar
        ModernGraphics.fillRoundRect(graphics, chatX, top, chatWidth(), viewHeight,
                theme.cardRadius, theme.chatAreaBg);

        float contentHeight = chatContentHeight(font);
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        if (this.followBottom) {
            this.chatTargetScroll = maxScroll;
        }
        this.chatTargetScroll = Math.clamp(this.chatTargetScroll, 0.0F, maxScroll);
        // The first frame after opening jumps straight to the target (no
        // opening animation), every later movement glides
        if (this.snapScroll) {
            this.chatScroll = this.chatTargetScroll;
            this.snapScroll = false;
        }
        // Smooth scrolling: the wheel and the jump-to-message logic only
        // move the target, and the visible position glides toward it
        // with an eased step every frame
        this.chatScroll = Mth.lerp(0.35F, this.chatScroll, this.chatTargetScroll);
        if (Math.abs(this.chatScroll - this.chatTargetScroll) < 0.25F) {
            this.chatScroll = this.chatTargetScroll;
        }
        this.chatScroll = Math.clamp(this.chatScroll, 0.0F, maxScroll);

        graphics.enableScissor((int) chatX, (int) top,
                (int) (chatX + chatWidth()), (int) bottom);
        float baseY = top + ui(2.0F) - this.chatScroll;
        for (ClientTeamState.Message message : ClientTeamState.MESSAGES) {
            MessageLayout layout = layoutMessage(font, message);
            drawMessageCard(graphics, font, chatX, baseY, layout, message, mouseX, mouseY);
            baseY += layout.rowH() + ui(CARD_SPACING);
        }
        if (ClientTeamState.MESSAGES.isEmpty()) {
            font.drawCentered(graphics, "No messages yet. Say hello to your team!",
                    chatX + chatWidth() * 0.5F, top + viewHeight * 0.5F,
                    ModernTheme.fs(ModernTheme.FONT_TEXT), theme.labelHint);
        }
        graphics.disableScissor();

        if (maxScroll > 0.0F) {
            float trackX = chatX + chatWidth() - ui(6.0F);
            ModernGraphics.fillRoundRect(graphics, trackX, top + ui(2.0F), ui(4.0F),
                    viewHeight - ui(4.0F), 0.0F, theme.scrollTrack);
            float thumbHeight = Math.max(ui(18.0F),
                    (viewHeight - ui(4.0F)) * viewHeight / contentHeight);
            float thumbY = top + ui(2.0F) + (viewHeight - ui(4.0F) - thumbHeight)
                    * (this.chatScroll / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(4.0F), thumbHeight,
                    0.0F, theme.scrollThumb);
        }
    }

    /**
     * One conversation row. Own messages anchor on the right (face at
     * the far right edge, bubble with a right tail), received messages
     * anchor on the left, and system messages arrive like a member
     * without a profile: a bubble from the left under the purple System
     * label.
     */
    protected void drawMessageCard(GuiGraphics graphics, ModernFont font, float chatX, float y,
                                 MessageLayout layout, ClientTeamState.Message message,
                                 int mouseX, int mouseY) {
        if (y > this.panelY + this.panelHeight || y + layout.rowH() < this.panelY + ui(TOP)) {
            return;
        }
        ChatTheme theme = ChatThemes.current();
        float faceSize = ui(FACE_SIZE);
        float bubbleX;
        float faceX = 0.0F;
        boolean member = !layout.system();
        if (layout.right()) {
            // Own: the face hugs the far right edge, the bubble sits to
            // its left and the tail points right
            faceX = chatX + chatWidth() - faceSize - ui(2.0F);
            bubbleX = faceX - ui(TAIL_WIDTH) - layout.bubbleW();
        } else {
            // Received: the face hugs the far left edge, the bubble sits
            // to its right and the tail points left; system announcements
            // align exactly like a received member bubble
            faceX = chatX + ui(2.0F);
            bubbleX = faceX + faceSize + ui(TAIL_WIDTH);
        }
        float bubbleY = y + layout.aboveH();
        float bubbleW = layout.bubbleW();
        float bubbleH = layout.bubbleH();

        // The line above the bubble: the purple System label of an
        // announcement, or the clickable reply preview of a reply
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        if (layout.aboveH() > 0.0F) {
            float labelBaseline = y + font.ascent(smallSize);
            if (layout.system()) {
                font.draw(graphics, "System", bubbleX, labelBaseline, smallSize,
                        theme.systemLabel);
            } else {
                String preview = "Reply to \"" + message.replyPreview() + "\"";
                float w = font.width(preview, smallSize);
                boolean hover = mouseX >= bubbleX && mouseX <= bubbleX + w
                        && mouseY >= y && mouseY <= y + layout.aboveH();
                font.draw(graphics, preview, bubbleX, labelBaseline, smallSize,
                        hover ? theme.textDim : theme.labelHint);
                // The hit area jumps to the message this reply answers
                this.replyPreviewHits.put(message.replyToId(),
                        new float[]{bubbleX, y, Math.min(w, bubbleW + ui(30.0F)), layout.aboveH()});
            }
        }

        // The bubble itself: own messages carry a light team tint, and
        // system announcements wear a light transparent veil of the
        // team color (v1.7.1) so they read as the team's own voice, a
        // touch apart from the member bubbles in every design
        int bubbleColor = layout.system()
                ? VanillaStyle.systemVeil(ClientTeamState.teamColor)
                : layout.right()
                ? ModernButton.blend(theme.bubbleIncoming, ClientTeamState.teamColor, 0.22F)
                : theme.bubbleIncoming;
        if (member && layout.right()) {
            // Own (right side): the classic tail grows out of the right
            // edge and curls down toward the face on the right
            float midY = bubbleY + bubbleH * 0.5F;
            float tailTip = faceX - ui(0.5F);
            ModernGraphics.fillBubbleTail(graphics, bubbleX, bubbleY, bubbleW, bubbleH,
                    theme.bubbleRadius, bubbleColor, tailTip, midY + ui(TAIL_TIP_DROP),
                    midY - ui(TAIL_BASE_TOP), midY + ui(TAIL_BASE_BOTTOM), false);
            FaceRenderer.drawFace(graphics, message.senderId(), message.name(), faceX,
                    bubbleY + (bubbleH - faceSize) * 0.5F, faceSize, ClientTeamState.teamColor);
        } else if (member) {
            // Received (left side): the same classic tail mirrored, growing
            // out of the left edge and curling down toward the face
            float midY = bubbleY + bubbleH * 0.5F;
            float tailTip = faceX + faceSize + ui(0.5F);
            ModernGraphics.fillBubbleTail(graphics, bubbleX, bubbleY, bubbleW, bubbleH,
                    theme.bubbleRadius, bubbleColor, tailTip, midY + ui(TAIL_TIP_DROP),
                    midY - ui(TAIL_BASE_TOP), midY + ui(TAIL_BASE_BOTTOM), true);
            FaceRenderer.drawFace(graphics, message.senderId(), message.name(), faceX,
                    bubbleY + (bubbleH - faceSize) * 0.5F, faceSize, ClientTeamState.teamColor);
        } else {
            // System: a plain bubble, no face and no tail
            ModernGraphics.fillRoundRect(graphics, bubbleX, bubbleY, bubbleW, bubbleH,
                    theme.bubbleRadius, bubbleColor);
        }
        // A design detail of some themes: the own bubbles carry a soft
        // accent glow around them
        if (member && layout.right() && theme.bubbleOutgoingStroke != 0) {
            ModernGraphics.strokeRoundRect(graphics, bubbleX + 0.5F, bubbleY + 0.5F,
                    bubbleW - 1.0F, bubbleH - 1.0F, Math.max(theme.bubbleRadius - 0.5F, 0.0F),
                    ui(1.2F), theme.bubbleOutgoingStroke);
        }

        // Jump flash: a short accent outline around the target bubble
        if (message.messageId() == this.highlightMessageId) {
            float age = (System.currentTimeMillis() - this.highlightTime) / 1600.0F;
            if (age < 1.0F) {
                int flash = fadeColor(theme.accent, 1.0F - age);
                ModernGraphics.strokeRoundRect(graphics, bubbleX - ui(2.0F), bubbleY - ui(2.0F),
                        bubbleW + ui(4.0F), bubbleH + ui(4.0F), theme.bubbleRadius + ui(1.0F),
                        ui(1.6F), flash);
            } else {
                this.highlightMessageId = 0L;
            }
        }

        float textX = bubbleX + ui(BUBBLE_PAD);
        float lineY = bubbleY + ui(BUBBLE_PAD);
        // The States panel draws an item icon before every line
        boolean states = layout.system() && isStatesPanel(message.text());
        if (states) {
            textX += ui(17.0F);
        }

        if (member) {
            // Sender name with the rank in parentheses inside the bubble
            // (right-aligned rows place the pair against their right edge),
            // the rank label painted in the rank's own color with the
            // sender's rank item icon after the parentheses
            TeamRank rank = message.rank();
            boolean rankIcon = showRankIcon(message.senderId());
            if (layout.right()) {
                float rankW = RankStyle.labelWidth(font, rank, true, smallSize, rankIcon);
                float nameW = font.width(message.name(), smallSize);
                font.draw(graphics, message.name(),
                        bubbleX + bubbleW - ui(BUBBLE_PAD) - nameW - ui(2.0F) - rankW,
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, 0xFFFFFFFF);
                RankStyle.drawLabel(font, graphics, rank, true,
                        bubbleX + bubbleW - ui(BUBBLE_PAD) - rankW,
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, 1.0F, rankIcon);
            } else {
                float nameEnd = font.draw(graphics, message.name(), textX,
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, 0xFFFFFFFF);
                RankStyle.drawLabel(font, graphics, rank, true, nameEnd + ui(2.0F),
                        lineY + font.ascent(smallSize) - ui(1.0F), smallSize, 1.0F, rankIcon);
            }
            lineY += font.lineHeight(smallSize) + ui(3.0F);
        }

        // The message text under the name: system announcements paint
        // their event keywords and leaderboard ranks in color, and the
        // States panel renders every line with its item icon
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        boolean ranking = layout.system() && isTopRanking(message.text());
        float iconX = bubbleX + ui(BUBBLE_PAD);
        for (String line : layout.lines()) {
            if (states) {
                drawStatesLine(graphics, font, line, iconX, textX,
                        lineY + font.ascent(fontSize), fontSize);
            } else if (layout.system()) {
                drawSystemTextLine(graphics, font, line, textX,
                        lineY + font.ascent(fontSize), fontSize, ranking);
            } else {
                font.draw(graphics, line, textX, lineY + font.ascent(fontSize), fontSize,
                        theme.text);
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
                font.draw(graphics, level.name() + " level unlocked!",
                        textX + iconSize + ui(5.0F), lineY + font.ascent(fontSize),
                        fontSize, level.color());
            }
        }

        // The curved reply arrow in the bottom-right (trailing) corner of
        // received member bubbles (never on your own messages or
        // announcements)
        if (member && !layout.right()) {
            float arrowCenterX = bubbleX + bubbleW - ui(8.0F);
            float arrowCenterY = bubbleY + bubbleH - ui(7.5F);
            float[] rect = new float[]{arrowCenterX - ui(REPLY_ARROW) * 0.7F,
                    arrowCenterY - ui(REPLY_ARROW) * 0.7F, ui(REPLY_ARROW) * 1.4F,
                    ui(REPLY_ARROW) * 1.4F};
            boolean hover = inside(rect, mouseX, mouseY);
            Icons.draw(graphics, Icons.Type.REPLY, arrowCenterX, arrowCenterY,
                    ui(REPLY_ARROW), hover ? theme.accent : theme.labelHint,
                    1.6F * this.uiScale);
            this.replyArrowHits.put(message.messageId(), rect);
        }
    }

    // ------------------------------------------------------------------
    // Colored system announcement text
    // ------------------------------------------------------------------

    /**
     * The keywords of the system announcements painted in their event
     * color, so the key fact of every announcement reads at a glance:
     * "online" green, "kicked" red, "left" gray and "joined" sky.
     */
    protected static final Map<String, Integer> SYSTEM_KEYWORD_COLORS = Map.of(
            "online", ModernTheme.GREEN,
            "kicked", ModernTheme.RED,
            "left", ModernTheme.TEXT_DIM,
            "joined", ModernTheme.ACCENT_SKY);

    /**
     * Whether a system message is the Top leaderboard published by the
     * Top //top command (its text starts with the fixed English title).
     */
    protected static boolean isTopRanking(String text) {
        return text != null && text.startsWith("Top Message Ranking");
    }

    /**
     * Whether a system message is the team states panel published by
     * the States //states command.
     */
    protected static boolean isStatesPanel(String text) {
        return text != null && text.startsWith("Team States:");
    }

    /**
     * One line of the States panel: the matching item icon before the
     * text (nether star for the name, eye of ender for the type, player
     * head for the members, diamond sword for PVP), the label dimmed
     * and the value in its event color - the team name in the team
     * color, Private orange / Public green, and Enabled green /
     * Disabled red for PVP. The title line paints "Team" sky and
     * "States" gold like the Top leaderboard title.
     */
    private void drawStatesLine(GuiGraphics graphics, ModernFont font, String line,
                                float iconX, float textX, float baseline, float fontSize) {
        if (line.startsWith("Team States:")) {
            float cursor = font.draw(graphics, "Team", textX, baseline, fontSize,
                    ModernTheme.ACCENT_SKY);
            cursor += font.width(" ", fontSize);
            cursor = font.draw(graphics, "States", cursor, baseline, fontSize, ModernTheme.ACCENT);
            font.draw(graphics, ":", cursor, baseline, fontSize, ModernTheme.TEXT_DIM);
            return;
        }
        ResourceLocation icon = null;
        ItemStack itemIcon = null;
        if (line.startsWith("Name:")) {
            icon = ItemIcons.NETHER_STAR;
        } else if (line.startsWith("Type:")) {
            icon = ItemIcons.ENDER_EYE;
        } else if (line.startsWith("Members:")) {
            itemIcon = new ItemStack(Items.PLAYER_HEAD);
        } else if (line.startsWith("PVP:")) {
            icon = ItemIcons.DIAMOND_SWORD;
        }
        if (icon != null) {
            ItemIcons.draw(graphics, icon, iconX, baseline - fontSize, fontSize, false, true);
        } else if (itemIcon != null) {
            ItemIcons.drawItem(graphics, itemIcon, iconX, baseline - fontSize, fontSize, false);
        }
        int colon = line.indexOf(':');
        if (colon <= 0) {
            font.draw(graphics, line, textX, baseline, fontSize, ChatThemes.current().text);
            return;
        }
        String label = line.substring(0, colon + 1);
        String value = line.substring(colon + 1).trim();
        float cursor = font.draw(graphics, label, textX, baseline, fontSize,
                ChatThemes.current().textDim);
        cursor += font.width(" ", fontSize);
        font.draw(graphics, value, cursor, baseline, fontSize, statesValueColor(line, value));
    }

    /**
     * The value color of a States panel line.
     */
    protected static int statesValueColor(String line, String value) {
        if (line.startsWith("Name:")) {
            return ClientTeamState.teamColor;
        }
        if (line.startsWith("Type:")) {
            return "Private".equals(value) ? ModernTheme.ACCENT_ORANGE : ModernTheme.GREEN;
        }
        if (line.startsWith("PVP:")) {
            return "Enabled".equals(value) ? ModernTheme.GREEN : ModernTheme.RED;
        }
        return ModernTheme.TEXT;
    }

    /**
     * Draws one line of a system announcement word by word, painting
     * the event keywords in their color. Leaderboard lines are special:
     * the title words "Top" and "Message" are sky and "Ranking" gold,
     * and every ranked member name carries the color of its position
     * (red, orange and purple for the podium, gray beyond it).
     */
    private void drawSystemTextLine(GuiGraphics graphics, ModernFont font, String line,
                                    float x, float baseline, float fontSize, boolean ranking) {
        // The base text follows the active chat design; the event keyword
        // and leaderboard colors stay semantic (they are message content)
        int baseColor = ChatThemes.current().text;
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
            int color = baseColor;
            if (rank > 0) {
                // "N. Name (X msgs)": the position and the count stay dim,
                // the name itself carries the rank color
                color = i == 1 ? rankColor(rank) : ModernTheme.TEXT_DIM;
            } else if (ranking) {
                color = titleTokenColor(token);
            } else {
                Integer keyword = keywordColor(token);
                if (keyword != null) {
                    color = keyword;
                }
            }
            cursor = font.draw(graphics, token, cursor, baseline, fontSize, color);
            cursor += spaceWidth;
        }
    }

    /**
     * The rank number at the start of a leaderboard line like
     * "3. Name (120 msgs)", or 0 when the line is not a rank entry.
     */
    protected static int leadingRank(String token) {
        int dot = token.indexOf('.');
        if (dot <= 0) {
            return 0;
        }
        try {
            return Integer.parseInt(token.substring(0, dot));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    /**
     * The color of a leaderboard member by position: the first name is
     * red, the second orange-red, the third purple, and every later
     * rank gray.
     */
    protected static int rankColor(int rank) {
        return switch (rank) {
            case 1 -> ModernTheme.TOP_RANK_1;
            case 2 -> ModernTheme.TOP_RANK_2;
            case 3 -> ModernTheme.TOP_RANK_3;
            default -> ModernTheme.TEXT_DIM;
        };
    }

    /**
     * The color of a leaderboard title word: "Top" and "Message" in
     * sky, "Ranking" (with any punctuation) in gold.
     */
    protected static int titleTokenColor(String token) {
        if (token.equals("Top") || token.equals("Message")) {
            return ModernTheme.ACCENT_SKY;
        }
        if (token.startsWith("Ranking")) {
            return ModernTheme.ACCENT;
        }
        return ModernTheme.TEXT;
    }

    /**
     * The event color of a keyword token. Matching ignores trailing
     * punctuation, so "online." still counts as the word "online".
     */
    protected static Integer keywordColor(String token) {
        String clean = token.toLowerCase(java.util.Locale.ROOT);
        while (!clean.isEmpty() && !Character.isLetterOrDigit(clean.charAt(clean.length() - 1))) {
            clean = clean.substring(0, clean.length() - 1);
        }
        return SYSTEM_KEYWORD_COLORS.get(clean);
    }

    /**
     * The command suggestion panel above the message box: while the
     * input text starts with "/", every team chat command is listed
     * inside a simple translucent panel, each with a short gray
     * description beside it; clicking a suggestion types the full
     * command into the message box.
     */
    protected void renderCommandsPopup(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        this.commandHits.clear();
        if (this.input == null || selfChatBlocked()
                || !this.input.value().startsWith("/")) {
            return;
        }
        ChatTheme theme = ChatThemes.current();
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float rowH = ui(19.0F);
        float pad = ui(4.0F);
        float panelH = rowH * CHAT_COMMANDS.size() + pad * 2.0F;
        float panelW = inputWidth();
        float panelX = chatLeft();
        float inputTop = this.panelY + this.panelHeight - ui(44.0F);
        // The panel floats above the input, above the reply bar too
        // when reply mode is active
        float panelBottom = this.replyTarget != null
                ? inputTop - ui(22.0F) - ui(4.0F) - ui(4.0F) : inputTop - ui(4.0F);
        float panelY = panelBottom - panelH;

        ModernGraphics.fillRoundRect(graphics, panelX, panelY, panelW, panelH,
                0.0F, theme.popupBg);
        ModernGraphics.strokeRoundRect(graphics, panelX + 0.5F, panelY + 0.5F,
                panelW - 1.0F, panelH - 1.0F, 0.0F, ui(1.0F), theme.stroke);

        float rowY = panelY + pad;
        for (ChatCommand command : CHAT_COMMANDS) {
            float[] rect = new float[]{panelX + ui(2.0F), rowY, panelW - ui(4.0F), rowH};
            boolean hover = inside(rect, mouseX, mouseY);
            if (hover) {
                ModernGraphics.fillRoundRect(graphics, rect[0], rect[1], rect[2], rect[3],
                        Math.min(theme.buttonRadius, ModernTheme.RADIUS_SMALL), theme.buttonBg);
            }
            this.commandHits.add(new CommandHit(command, rect[0], rect[1], rect[2], rect[3]));
            float baseline = rowY + rowH * 0.5F + font.ascent(smallSize) * 0.5F;
            float labelEnd = font.draw(graphics, command.label(),
                    panelX + pad + ui(6.0F), baseline, smallSize, theme.text);
            font.draw(graphics, command.description(), labelEnd + ui(8.0F),
                    baseline, smallSize, theme.labelHint);
            rowY += rowH;
        }
    }

    /**
     * The member drawer: four separate action tiles sliding out of the
     * members sidebar next to the clicked card, each with a real
     * Minecraft item icon - the book for Profile, the heavy core for
     * Permissions, the barrier for Kick and the ender pearl for
     * Mute/Unmute. Profile works for every member; Permissions is open
     * to the owner and the Co-Owners, and Kick and Mute follow the
     * viewer's own role permissions (and never apply to yourself or to
     * the team owner).
     */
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
        float panelX = Math.min(sidebarRight + ui(8.0F),
                this.panelX + this.panelWidth - panelW - ui(12.0F));
        float cardY = this.panelY + ui(TOP) + ui(5.0F) + ui(MEMBER_ROW) * 0.5F
                - this.memberScroll;
        for (ClientTeamState.Member candidate : ClientTeamState.MEMBERS) {
            if (candidate.id() != null && candidate.id().equals(member.id())) {
                break;
            }
            cardY += ui(MEMBER_ROW) + ui(MEMBER_SPACING);
        }
        float panelY = Math.clamp(cardY - panelH * 0.5F,
                this.panelY + ui(TOP) + ui(4.0F),
                this.panelY + this.panelHeight - panelH - ui(74.0F));

        float slide = (1.0F - alpha) * ui(26.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(-slide, 0.0F, 0.0F);

        ChatTheme theme = ChatThemes.current();
        ModernGraphics.fillRoundRect(graphics, panelX, panelY, panelW, panelH,
                theme.cardRadius, fadeColor(theme.panelBg, alpha));
        ModernGraphics.strokeRoundRect(graphics, panelX + ui(1.0F), panelY + ui(1.0F),
                panelW - ui(2.0F), panelH - ui(2.0F), Math.max(theme.cardRadius - 1.0F, 0.0F),
                ui(1.0F), fadeColor(theme.stroke, alpha));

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
            int background = row.enabled()
                    ? ModernButton.blend(theme.buttonBg, theme.buttonBgHover,
                    hover ? 1.0F : 0.0F)
                    : theme.disabledBg;
            ModernGraphics.fillRoundRect(graphics, rowX, rowY, rowW, ui(DRAWER_ROW_H),
                    theme.buttonRadius, fadeColor(background, alpha));
            float iconSize = Math.min(ui(DRAWER_ROW_H) * 0.42F, 13.0F * this.uiScale);
            // Real inventory-style item icon (the heavy core is a 3D block
            // model, so it needs the item renderer rather than a flat
            // sprite)
            ItemIcons.drawItem(graphics, row.icon(), rowX + ui(7.0F),
                    rowY + (ui(DRAWER_ROW_H) - iconSize) * 0.5F, iconSize, !row.enabled());
            float captionSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
            font.draw(graphics, row.caption(), rowX + ui(24.0F),
                    rowY + ui(DRAWER_ROW_H) * 0.5F + font.ascent(captionSize) * 0.5F,
                    captionSize, fadeColor(row.enabled()
                            ? (hover ? theme.text : theme.textDim)
                            : theme.labelHint, alpha));
            rowY += ui(DRAWER_ROW_H) + ui(DRAWER_GAP);
        }
        graphics.pose().popPose();

        this.drawerRect = new float[]{panelX, panelY, panelW, panelH};
    }

    /**
     * The reply bar floating above the input while reply mode is active,
     * redesigned for precision (v1.7.1): a quote strip carrying the
     * theme accent as a short quote marker at its left edge, the
     * feather item at text size, the dim "Replying to" label, the
     * bright name and the dim preview of the first words of the
     * original message on one baseline, and a round X to cancel with
     * its own clear zone at the right end. The bar is dynamic: it grows
     * with the sentence it quotes (up to the width of the message input
     * box), so a short reply stays a short bar, and every edge snaps to
     * whole pixels.
     */
    protected void renderReplyBar(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY) {
        if (this.replyTarget == null) {
            this.replyCancelRect = null;
            return;
        }
        ChatTheme theme = ChatThemes.current();
        float barX = Math.round(chatLeft());
        float barH = ui(22.0F);
        // The strip floats four pixels above the message box
        float barY = Math.round(this.panelY + this.panelHeight - ui(44.0F) - barH - ui(4.0F));

        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float iconSize = smallSize;
        // Left padding + quote marker + feather + gap + the quoted
        // sentence + the clear margin and the X zone at the right end
        float labelW = font.width("Replying to ", smallSize);
        float previewW = this.replyTarget.preview().isEmpty() ? 0.0F
                : ui(2.0F) + font.width("(" + this.replyTarget.preview() + ")", smallSize);
        float needed = ui(11.0F) + iconSize + ui(6.0F) + labelW
                + font.width(this.replyTarget.name(), smallSize) + previewW + ui(22.0F);
        float barW = Math.round(Math.min(needed, inputWidth()));

        ModernGraphics.fillRoundRect(graphics, barX, barY, barW, barH,
                theme.replyBarRadius, theme.replyBarBg);
        ModernGraphics.strokeRoundRect(graphics, barX + 0.5F, barY + 0.5F, barW - 1.0F,
                barH - 1.0F, Math.max(theme.replyBarRadius - 0.5F, 0.0F), ui(1.0F),
                ModernButton.blend(theme.stroke, theme.accent, 0.5F));
        // The quote marker: a short accent stripe at the left edge, the
        // sign of the active reply mode
        ModernGraphics.fillRoundRect(graphics, barX + ui(5.0F), barY + ui(5.0F), ui(3.0F),
                barH - ui(10.0F), Math.min(ui(1.5F), theme.replyBarRadius), theme.accent);

        float textBaseline = Math.round(barY + barH * 0.5F + font.ascent(smallSize) * 0.5F);
        // The feather item at the same size as the text, baseline-aligned
        ItemIcons.draw(graphics, ItemIcons.FEATHER, barX + ui(11.0F),
                textBaseline - iconSize, iconSize, false, true);
        float textX = barX + ui(11.0F) + iconSize + ui(6.0F);

        // Clip the sentence so a very long name or preview never leaves
        // the bar (the X button keeps its own clear zone at the right end)
        float cancelX = Math.round(barX + barW - ui(13.0F));
        graphics.enableScissor((int) textX, (int) barY, (int) (cancelX - ui(8.0F)),
                (int) (barY + barH));
        font.draw(graphics, "Replying to ", textX, textBaseline, smallSize, theme.labelHint);
        float nameEnd = font.draw(graphics, this.replyTarget.name(),
                textX + labelW, textBaseline, smallSize, theme.text);
        if (!this.replyTarget.preview().isEmpty()) {
            font.draw(graphics, "(" + this.replyTarget.preview() + ")",
                    nameEnd + ui(2.0F), textBaseline, smallSize, theme.labelHint);
        }
        graphics.disableScissor();

        // The X that cancels reply mode, centered on the strip's axis
        float cancelCy = Math.round(barY + barH * 0.5F);
        float[] rect = new float[]{cancelX - ui(9.0F), barY, ui(18.0F), barH};
        boolean hover = inside(rect, mouseX, mouseY);
        ModernGraphics.fillCircle(graphics, cancelX, cancelCy, ui(7.0F),
                hover ? theme.buttonBgHover : theme.buttonBg);
        Icons.draw(graphics, Icons.Type.CROSS, cancelX, cancelCy, ui(8.0F),
                hover ? theme.text : theme.textDim, 1.5F * this.uiScale);
        this.replyCancelRect = rect;
    }

    protected void renderRequestsBadge(GuiGraphics graphics, ModernFont font, float x, float y) {
        if (!selfCanAccept() || ClientTeamState.REQUESTS.isEmpty()) {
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

    protected static int fadeColor(int color, float alpha) {
        int target = Math.round(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }

    @Override
    public void onDataUpdated() {
        super.rebuild();
        // The member the drawer points at may have left the team
        if (this.drawerMemberId != null && drawerMember() == null) {
            this.drawerMemberId = null;
            this.drawerClosing = false;
            this.drawerAmount = 0.0F;
        }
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
        if (keyCode == 256 && this.replyTarget != null) { // ESC cancels reply mode
            this.replyTarget = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
