package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.team.MessageLevels;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.UUID;

/**
 * The member profile view (400 x 340 design units), a small floating
 * panel above the still-visible team chat (exactly like the leave
 * warning): the member's profile picture in the selected frame design
 * painted in their rank color, with their name beside it, the rank
 * under the name, and their stats below - lifetime playtime ticking
 * live, total jumps, the lifetime death counter (which never resets,
 * no matter which team the player is in), the messages they sent in
 * this team and their current chat level with its color and item icon.
 * Any member of the team can open it.
 */
public class MemberProfileScreen extends EliteScreen {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 340;

    protected final TeamChatScreen parent;
    protected final UUID memberId;
    protected float openAmount;

    public MemberProfileScreen(TeamChatScreen parent, UUID memberId) {
        super(Component.literal("Member Profile"), WIDTH, HEIGHT);
        this.parent = parent;
        this.memberId = memberId;
    }

    @Override
    protected void init() {
        super.init();
        // Scales exactly like the team chat behind it
        if (this.parent != null) {
            applyScale(this.parent.uiScale);
        }
    }

    @Override
    protected void layout() {
        // The Close button sits a little lower (near the panel's bottom
        // edge) and carries the oak door item as its icon
        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + (this.panelWidth - ui(150.0F)) * 0.5F),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(150.0F)), Math.round(ui(28.0F)),
                Component.literal("Close"), button -> close())
                .itemIcon(ItemIcons.OAK_DOOR));
    }

    protected void close() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void onClose() {
        close();
    }

    protected ClientTeamState.Member member() {
        if (this.memberId == null) {
            return null;
        }
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (this.memberId.equals(member.id())) {
                return member;
            }
        }
        return null;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.openAmount = Mth.lerp(0.3F, this.openAmount, 1.0F);
        float alpha = Mth.clamp(this.openAmount, 0.0F, 1.0F);
        if (alpha < 0.02F) {
            return;
        }

        // The team chat stays visible behind the dim
        if (this.parent != null) {
            ModernTheme.setScale(this.parent.uiScale);
            this.parent.render(graphics, mouseX, mouseY, partialTick);
            ModernTheme.setScale(this.uiScale);
        }
        // Vanilla layered menu blur: the chat behind the dialog softens
        // exactly like screens stacked over the pause menu in vanilla
        if (this.minecraft != null && this.minecraft.level != null) {
            renderBlurredBackground(partialTick);
        }
        // Raised z level: everything of this dialog (the dim, the panel,
        // the widgets) draws above the parent screen's item icons - the
        // item renderer places them at z=100, and a plain z=0 overlay
        // would fail the depth test there and let the icons of the member
        // drawer shine through the dialog
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        int dimAlpha = Math.round(0x66 * alpha) & 0xFF;
        if (dimAlpha > 1) {
            graphics.fill(0, 0, this.width, this.height, dimAlpha << 24);
        }

        // The profile panel: a plain borderless surface - no outline and
        // no shadow, just the floating panel itself over the blurred chat
        // behind it. The Vanilla rebuild of this dialog overrides this
        // hook to draw its stone and wood pixel panel instead.
        drawPanelBackground(graphics, alpha);

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
    }

    /**
     * The floating panel surface of the dialog. The Vanilla pixel
     * rebuild overrides this to draw the stone panel with its wood
     * header instead of the modern rounded fill.
     */
    protected void drawPanelBackground(GuiGraphics graphics, float alpha) {
        ModernGraphics.fillRoundRect(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, ModernTheme.RADIUS_PANEL,
                fade(ModernTheme.PANEL_BG, alpha));
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float alpha = Mth.clamp(this.openAmount, 0.0F, 1.0F);
        ModernFont font = ModernFont.get();
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        ClientTeamState.Member member = member();
        if (member == null) {
            font.drawCentered(graphics, "This member left the team.",
                    this.panelX + this.panelWidth * 0.5F, this.panelY + this.panelHeight * 0.5F,
                    text, fade(ModernTheme.TEXT_DIM, alpha));
            return;
        }

        float faceSize = ui(46.0F);
        float faceX = this.panelX + ui(28.0F);
        float faceY = this.panelY + ui(30.0F);
        TeamRank rank = member.rank();
        FaceRenderer.drawFramedFace(graphics, member.id(), member.name(), faceX, faceY, faceSize,
                ClientTeamState.teamColor, RankStyle.color(rank));

        float nameX = faceX + faceSize + ui(14.0F);
        float nameBaseline = faceY + ui(12.0F) + font.ascent(sub);
        font.draw(graphics, member.name(), nameX, nameBaseline, sub, fade(0xFFFFFFFF, alpha));
        RankStyle.drawLabel(font, graphics, rank, true, nameX,
                nameBaseline + font.lineHeight(small) + ui(2.0F), small, alpha, member.showIcon());

        // Stats card
        float cardX = this.panelX + ui(24.0F);
        float cardY = this.panelY + ui(96.0F);
        float cardW = this.panelWidth - ui(48.0F);
        float cardH = ui(140.0F);
        ModernGraphics.fillRoundRect(graphics, cardX, cardY, cardW, cardH,
                ModernTheme.RADIUS_CARD, fade(ModernTheme.CARD_BG, alpha));

        float rowStep = ui(26.0F);
        float labelX = cardX + ui(14.0F);
        float valueRight = cardX + cardW - ui(14.0F);

        // Rank
        font.draw(graphics, "Rank", labelX, cardY + ui(12.0F) + font.ascent(text),
                text, fade(ModernTheme.TEXT_DIM, alpha));
        RankStyle.drawLabel(font, graphics, rank, false,
                valueRight - RankStyle.labelWidth(font, rank, false, text, member.showIcon()),
                cardY + ui(12.0F) + font.ascent(text), text, alpha, member.showIcon());

        // Playtime (live)
        font.draw(graphics, "Played", labelX, cardY + ui(12.0F) + rowStep + font.ascent(text),
                text, fade(ModernTheme.TEXT_DIM, alpha));
        String played = ClientTeamState.formatPlaytime(ClientTeamState.livePlaytime(member));
        font.draw(graphics, played, valueRight - font.width(played, text),
                cardY + ui(12.0F) + rowStep + font.ascent(text), text, fade(ModernTheme.TEXT, alpha));

        // Jumps
        font.draw(graphics, "Jumps", labelX, cardY + ui(12.0F) + rowStep * 2.0F + font.ascent(text),
                text, fade(ModernTheme.TEXT_DIM, alpha));
        String jumps = String.valueOf(member.jumps());
        font.draw(graphics, jumps, valueRight - font.width(jumps, text),
                cardY + ui(12.0F) + rowStep * 2.0F + font.ascent(text), text,
                fade(ModernTheme.TEXT, alpha));

        // Deaths (lifetime, never resets - team independent)
        font.draw(graphics, "Deaths", labelX, cardY + ui(12.0F) + rowStep * 3.0F + font.ascent(text),
                text, fade(ModernTheme.TEXT_DIM, alpha));
        String deaths = String.valueOf(member.deaths());
        font.draw(graphics, deaths, valueRight - font.width(deaths, text),
                cardY + ui(12.0F) + rowStep * 3.0F + font.ascent(text), text,
                fade(ModernTheme.TEXT, alpha));

        // Messages in this team
        font.draw(graphics, "Messages", labelX, cardY + ui(12.0F) + rowStep * 4.0F + font.ascent(text),
                text, fade(ModernTheme.TEXT_DIM, alpha));
        String messages = member.messages() + " in this team";
        font.draw(graphics, messages, valueRight - font.width(messages, text),
                cardY + ui(12.0F) + rowStep * 4.0F + font.ascent(text), text,
                fade(ModernTheme.TEXT, alpha));

        // Current chat level with its color and item icon
        MessageLevels.Level level = MessageLevels.levelFor(member.messages());
        float levelY = this.panelY + this.panelHeight - ui(62.0F);
        if (level != null) {
            float iconSize = ui(14.0F);
            float levelTextWidth = font.width(level.name(), text);
            float totalW = iconSize + ui(6.0F) + levelTextWidth;
            float startX = this.panelX + (this.panelWidth - totalW) * 0.5F;
            ItemIcons.draw(graphics, level.icon(), startX, levelY - ui(2.0F), iconSize, false);
            font.draw(graphics, level.name(), startX + iconSize + ui(6.0F),
                    levelY + font.ascent(text), text, fade(level.color(), alpha));
        } else {
            font.drawCentered(graphics, "No chat level yet (10 messages needed)",
                    this.panelX + this.panelWidth * 0.5F, levelY + font.ascent(small),
                    small, fade(ModernTheme.TEXT_HINT, alpha));
        }
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }
}
