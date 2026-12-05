package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.PixelButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The complete classic-Minecraft rebuild of the invite screen: the
 * Vanilla pixel design of the owner's player picker. Every interaction
 * stays exactly the shared one - the same player list, the same click-
 * to-invite, the same full-team gate, the same status line - only the
 * drawing pipeline is replaced.
 *
 * The window is a stone panel with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the gold title. The player
 * list is a sunken stone groove of flat stone cards: the square pixel
 * skin face, the white name with the pixel shadow, the green Online
 * mark and the pixel plus of the invitation, all hard squares. The
 * card the pointer rests on lightens instantly and its plus turns
 * green, and the chunky square scrollbar of the design rides the right
 * edge of the groove.
 */
public class VanillaInviteScreen extends InviteScreen {
    private static final float HEADER_H = 30.0F;

    public VanillaInviteScreen() {
        super();
    }

    /**
     * The night overlay of the vanilla design over the blurred world.
     */
    @Override
    protected int dimOverlayColor() {
        return 0x80000000;
    }

    @Override
    protected void layout() {
        buildRows();

        this.addRenderableWidget(new PixelButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + ui(HEIGHT - 24.0F - 26.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack()));
    }

    /**
     * The full pixel pipeline: the vanilla blur, the night dim, the
     * stone window with the wood header, the sunken player groove, the
     * widgets and the shared status line.
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            renderBlurredBackground(partialTick);
        }
        graphics.fill(0, 0, this.width, this.height, dimOverlayColor());

        VanillaStyle.fill(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, VanillaStyle.PANEL);
        VanillaStyle.pixelBorder(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, VanillaStyle.BORDER);
        VanillaStyle.bevel(graphics, this.panelX + 1.0F, this.panelY + 1.0F,
                this.panelWidth - 2.0F, this.panelHeight - 2.0F,
                VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        renderStatus(graphics);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        float x = this.panelX;
        float y = this.panelY;

        // The dark-wood header bar with the gold title, and the quiet
        // hint line in the label strip under it
        float headerX = x + ui(2.0F);
        float headerW = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, headerX, y + ui(2.0F), headerW, ui(HEADER_H));
        String title = "Invite Players";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, sub)) * 0.5F,
                y + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(sub) * 0.5F,
                sub, VanillaStyle.GOLD_BRIGHT);
        String hint = "Click a player to send an invitation";
        font.drawWithShadow(graphics, hint,
                x + this.panelWidth * 0.5F - font.width(hint, small) * 0.5F,
                y + ui(HEADER_H) + ui(11.0F), small, VanillaStyle.GRAY);

        // The two empty states, centered in the groove
        if (ClientTeamState.MEMBERS.size() >= ClientTeamState.maxMembers) {
            font.drawWithShadow(graphics, "Your team is full ("
                            + ClientTeamState.MEMBERS.size() + "/" + ClientTeamState.maxMembers
                            + "). Kick a member first.",
                    x + this.panelWidth * 0.5F - font.width("Your team is full ("
                            + ClientTeamState.MEMBERS.size() + "/" + ClientTeamState.maxMembers
                            + "). Kick a member first.", small) * 0.5F,
                    y + ui(190.0F), small, VanillaStyle.RED);
            return;
        }
        if (this.rows.isEmpty()) {
            String empty = "No other players are online right now.";
            font.drawWithShadow(graphics, empty,
                    x + this.panelWidth * 0.5F - font.width(empty, small) * 0.5F,
                    y + ui(190.0F), small, VanillaStyle.GRAY_DIM);
            return;
        }

        // The sunken stone groove carrying the player cards
        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);
        VanillaStyle.sunken(graphics, x + ui(10.0F), y + ui(LIST_TOP - 6.0F),
                this.panelWidth - ui(20.0F), viewHeight + ui(12.0F), VanillaStyle.INNER);

        float rowX = x + ui(16.0F);
        float rowW = this.panelWidth - ui(32.0F);
        graphics.enableScissor((int) (x + ui(12.0F)), (int) (y + ui(LIST_TOP) - ui(4.0F)),
                (int) (x + this.panelWidth - ui(12.0F)), (int) (y + ui(LIST_BOTTOM)));
        float rowY = y + ui(LIST_TOP) - this.scrollOffset;
        for (PlayerRow row : this.rows) {
            drawRow(graphics, font, rowX, rowY, rowW, row, mouseX, mouseY);
            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }
        graphics.disableScissor();

        // The chunky square scrollbar riding the right edge of the groove
        if (maxScroll > 0.0F) {
            float trackX = x + this.panelWidth - ui(14.0F);
            float thumbHeight = Math.max(ui(20.0F), viewHeight * viewHeight / contentHeight());
            float thumbY = y + ui(LIST_TOP) + (viewHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            VanillaStyle.scrollbar(graphics, trackX, y + ui(LIST_TOP), viewHeight, thumbY, thumbHeight);
        }
    }

    /**
     * One flat stone card of the list: the square pixel face with the
     * presence square, the white name, the green Online mark at the
     * right and the pixel plus of the invitation. The hovered card
     * lightens instantly and its plus turns green - no animation, the
     * frame itself never changes.
     */
    private void drawRow(GuiGraphics graphics, ModernFont font, float x, float rowY, float w,
                         PlayerRow row, float mouseX, float mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w
                && mouseY >= rowY && mouseY <= rowY + ui(ROW_HEIGHT);
        VanillaStyle.fill(graphics, x, rowY, w, ui(ROW_HEIGHT),
                hovered ? VanillaStyle.INNER_2 : VanillaStyle.PLATE);
        VanillaStyle.pixelBorder(graphics, x, rowY, w, ui(ROW_HEIGHT),
                VanillaStyle.CARD_BORDER);

        float faceSize = ui(24.0F);
        float faceX = x + ui(10.0F);
        float faceY = rowY + (ui(ROW_HEIGHT) - faceSize) * 0.5F;
        VanillaStyle.drawPixelFace(graphics, row.id(), row.name(), faceX, faceY, faceSize,
                ClientTeamState.teamColor);

        float nameSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        float nameBaseline = faceY + faceSize * 0.5F + font.ascent(nameSize) * 0.5F;
        font.drawWithShadow(graphics, row.name(), faceX + faceSize + ui(10.0F),
                nameBaseline, nameSize, VanillaStyle.WHITE);

        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        String online = "Online";
        float onlineWidth = font.width(online, smallSize);
        font.drawWithShadow(graphics, online, x + w - ui(12.0F) - onlineWidth,
                faceY + faceSize * 0.5F + font.ascent(smallSize) * 0.5F,
                smallSize, VanillaStyle.GREEN);

        // The invitation affordance: a solid pixel plus, gray at rest and
        // green under the pointer (the whole row invites on click)
        VanillaStyle.drawPlus(graphics, x + w - ui(12.0F) - onlineWidth - ui(18.0F),
                faceY + faceSize * 0.5F - ui(6.0F), ui(12.0F),
                hovered ? VanillaStyle.GREEN : VanillaStyle.GRAY_DIM);
    }
}
