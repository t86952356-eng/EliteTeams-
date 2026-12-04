package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.PixelButton;
import com.elitaha.eliteteams.team.MessageLevels;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The complete classic-Minecraft rebuild of the member profile view:
 * the Vanilla pixel design of the floating dialog above the still
 * visible team chat. Every interaction (the fade-in, the live stats,
 * the close) stays exactly the shared one - only the drawing pipeline
 * is replaced.
 *
 * The panel is a stone window with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the title; the member's
 * square pixel face with the square presence marker sits beside their
 * name and rank, the stats live in a sunken stone list of flat rows,
 * the current chat level line carries the level item and its color,
 * and the Close button is a stone pixel button with the oak door.
 */
public class VanillaMemberProfileScreen extends MemberProfileScreen {
    // The wood header bar of the dialog
    private static final float HEADER_H = 22.0F;

    public VanillaMemberProfileScreen(TeamChatScreen parent, java.util.UUID memberId) {
        super(parent, memberId);
    }

    @Override
    protected void layout() {
        // The Close button sits a little lower (near the panel's bottom
        // edge) and carries the oak door item as its icon
        this.addRenderableWidget(new PixelButton(
                Math.round(this.panelX + (this.panelWidth - ui(150.0F)) * 0.5F),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(150.0F)), Math.round(ui(28.0F)),
                net.minecraft.network.chat.Component.literal("Close"), button -> close())
                .itemIcon(ItemIcons.OAK_DOOR));
    }

    /**
     * The stone window with its 3D bevel and the dark-wood header bar
     * carrying the centered title.
     */
    @Override
    protected void drawPanelBackground(GuiGraphics graphics, float alpha) {
        VanillaStyle.fill(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, fade(VanillaStyle.PANEL, alpha));
        VanillaStyle.pixelBorder(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, fade(VanillaStyle.BORDER, alpha));
        VanillaStyle.bevel(graphics, this.panelX + 1, this.panelY + 1,
                this.panelWidth - 2, this.panelHeight - 2,
                fade(VanillaStyle.BEVEL_LIGHT, alpha), fade(VanillaStyle.BEVEL_DARK, alpha));

        float headerX = this.panelX + ui(2.0F);
        float headerW = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, headerX, this.panelY + ui(2.0F), headerW, ui(HEADER_H));
        ModernFont font = ModernFont.get();
        float titleSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        String title = "Member Profile";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, titleSize)) * 0.5F,
                this.panelY + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(titleSize) * 0.5F,
                titleSize, fade(VanillaStyle.GOLD_BRIGHT, alpha));
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float alpha = fadeAmount();
        ModernFont font = ModernFont.get();
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        ClientTeamState.Member member = member();
        if (member == null) {
            drawCenteredShadow(font, graphics, "This member left the team.",
                    this.panelX + this.panelWidth * 0.5F,
                    this.panelY + this.panelHeight * 0.5F + font.ascent(text) * 0.5F,
                    text, fade(VanillaStyle.GRAY_DIM, alpha));
            return;
        }

        // The square pixel face with the square presence marker
        float faceSize = ui(46.0F);
        float faceX = this.panelX + ui(26.0F);
        float faceY = this.panelY + ui(34.0F);
        VanillaStyle.drawPixelFace(graphics, member.id(), member.name(), faceX, faceY, faceSize,
                ClientTeamState.teamColor);
        VanillaStyle.drawPresenceSquare(graphics, faceX + faceSize, faceY + faceSize, true);

        // Name and rank beside the face
        TeamRank rank = member.rank();
        float nameX = faceX + faceSize + ui(14.0F);
        float nameBaseline = faceY + ui(12.0F) + font.ascent(sub);
        font.drawWithShadow(graphics, member.name(), nameX, nameBaseline, sub,
                fade(VanillaStyle.WHITE, alpha));
        RankStyle.drawLabelShadow(font, graphics, rank, true, nameX,
                nameBaseline + font.lineHeight(small) + ui(2.0F), small, alpha, member.showIcon());

        // The stats: a sunken stone list of flat rows
        float cardX = this.panelX + ui(24.0F);
        float cardY = this.panelY + ui(96.0F);
        float cardW = this.panelWidth - ui(48.0F);
        float cardH = ui(148.0F);
        VanillaStyle.sunken(graphics, cardX, cardY, cardW, cardH, fade(VanillaStyle.INNER, alpha));

        float rowStep = ui(26.0F);
        float labelX = cardX + ui(14.0F);
        float valueRight = cardX + cardW - ui(14.0F);
        float rowBase = cardY + ui(13.0F) + font.ascent(text);

        // Rank
        font.drawWithShadow(graphics, "Rank", labelX, rowBase, text,
                fade(VanillaStyle.GRAY, alpha));
        RankStyle.drawLabelShadow(font, graphics, rank, false,
                valueRight - RankStyle.labelWidth(font, rank, false, text, member.showIcon()),
                rowBase, text, alpha, member.showIcon());

        // Playtime (live)
        rowBase += rowStep;
        font.drawWithShadow(graphics, "Played", labelX, rowBase, text,
                fade(VanillaStyle.GRAY, alpha));
        String played = ClientTeamState.formatPlaytime(ClientTeamState.livePlaytime(member));
        font.drawWithShadow(graphics, played, valueRight - font.width(played, text), rowBase,
                text, fade(VanillaStyle.WHITE, alpha));

        // Jumps
        rowBase += rowStep;
        font.drawWithShadow(graphics, "Jumps", labelX, rowBase, text,
                fade(VanillaStyle.GRAY, alpha));
        String jumps = String.valueOf(member.jumps());
        font.drawWithShadow(graphics, jumps, valueRight - font.width(jumps, text), rowBase,
                text, fade(VanillaStyle.WHITE, alpha));

        // Deaths (lifetime, never resets - team independent)
        rowBase += rowStep;
        font.drawWithShadow(graphics, "Deaths", labelX, rowBase, text,
                fade(VanillaStyle.GRAY, alpha));
        String deaths = String.valueOf(member.deaths());
        font.drawWithShadow(graphics, deaths, valueRight - font.width(deaths, text), rowBase,
                text, fade(VanillaStyle.WHITE, alpha));

        // Messages in this team
        rowBase += rowStep;
        font.drawWithShadow(graphics, "Messages", labelX, rowBase, text,
                fade(VanillaStyle.GRAY, alpha));
        String messages = member.messages() + " in this team";
        font.drawWithShadow(graphics, messages, valueRight - font.width(messages, text), rowBase,
                text, fade(VanillaStyle.WHITE, alpha));

        // Current chat level with its color and item icon
        MessageLevels.Level level = MessageLevels.levelFor(member.messages());
        float levelY = this.panelY + this.panelHeight - ui(62.0F);
        if (level != null) {
            float iconSize = ui(14.0F);
            float levelTextWidth = font.width(level.name(), text);
            float totalW = iconSize + ui(6.0F) + levelTextWidth;
            float startX = this.panelX + (this.panelWidth - totalW) * 0.5F;
            ItemIcons.draw(graphics, level.icon(), startX, levelY - ui(2.0F), iconSize, false);
            font.drawWithShadow(graphics, level.name(), startX + iconSize + ui(6.0F),
                    levelY + font.ascent(text), text, fade(level.color(), alpha));
        } else {
            drawCenteredShadow(font, graphics, "No chat level yet (10 messages needed)",
                    this.panelX + this.panelWidth * 0.5F, levelY + font.ascent(small),
                    small, fade(VanillaStyle.GRAY_DIM, alpha));
        }
    }

    /**
     * A centered line carrying the classic one-pixel text shadow.
     */
    private static void drawCenteredShadow(ModernFont font, GuiGraphics graphics, String text,
                                           float centerX, float baseline, float size, int color) {
        font.drawWithShadow(graphics, text, centerX - font.width(text, size) * 0.5F,
                baseline, size, color);
    }

    private float fadeAmount() {
        return net.minecraft.util.Mth.clamp(this.openAmount, 0.0F, 1.0F);
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }
}
