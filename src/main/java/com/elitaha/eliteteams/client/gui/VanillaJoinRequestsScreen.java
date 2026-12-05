package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.PixelButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The complete classic-Minecraft rebuild of the join-requests screen:
 * the Vanilla pixel design of the owner's request list. Every
 * interaction stays exactly the shared one - the same request rows,
 * the same accept and reject actions, the same status line - only the
 * drawing pipeline is replaced.
 *
 * The window is a stone panel with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the gold title. Each
 * pending request is a flat stone card: the square pixel skin face and
 * the white name on the left, then the green Accept pixel button with
 * the pixel check and the red Reject pixel button with the pixel cross
 * on the right, all hard squares with the classic one-pixel text
 * shadow.
 */
public class VanillaJoinRequestsScreen extends JoinRequestsScreen {
    private static final float HEADER_H = 30.0F;

    public VanillaJoinRequestsScreen() {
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
        float x = this.panelX;
        float y = this.panelY;
        float rowY = y + ui(LIST_TOP);
        for (ClientTeamState.Request request : ClientTeamState.REQUESTS) {
            if (rowY + ui(ROW_HEIGHT) > y + ui(LIST_BOTTOM)) {
                break;
            }
            float currentY = rowY;
            float acceptX = x + this.panelWidth - ui(16.0F) - ui(60.0F) - ui(6.0F) - ui(60.0F);
            float buttonY = currentY + (ui(ROW_HEIGHT) - ui(30.0F)) / 2.0F;
            this.addRenderableWidget(new PixelButton(
                    Math.round(acceptX), Math.round(buttonY),
                    Math.round(ui(60.0F)), Math.round(ui(30.0F)),
                    Component.literal("Accept"),
                    button -> PacketDistributor.sendToServer(TeamActionPayload.accept(request.id())))
                    .kind(PixelButton.Kind.GREEN)
                    .glyph(PixelButton.Glyph.CHECK)
                    .fontSize(ModernTheme.FONT_SMALL));
            this.addRenderableWidget(new PixelButton(
                    Math.round(x + this.panelWidth - ui(16.0F) - ui(60.0F)), Math.round(buttonY),
                    Math.round(ui(60.0F)), Math.round(ui(30.0F)),
                    Component.literal("Reject"),
                    button -> PacketDistributor.sendToServer(TeamActionPayload.reject(request.id())))
                    .kind(PixelButton.Kind.RED)
                    .glyph(PixelButton.Glyph.CROSS)
                    .fontSize(ModernTheme.FONT_SMALL));
            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }

        this.addRenderableWidget(new PixelButton(
                Math.round(x + ui(24.0F)), Math.round(y + ui(HEIGHT - 24.0F - 26.0F)),
                Math.round(ui(220.0F)), Math.round(ui(26.0F)),
                Component.literal("Back"), button -> goBack()));
    }

    /**
     * The full pixel pipeline: the vanilla blur, the night dim, the
     * stone window with the wood header, the request cards, the widgets
     * (the accept and reject buttons) and the shared status line.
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
        String title = "Join Requests";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, sub)) * 0.5F,
                y + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(sub) * 0.5F,
                sub, VanillaStyle.GOLD_BRIGHT);
        String hint = "Players waiting to join your team";
        font.drawWithShadow(graphics, hint,
                x + this.panelWidth * 0.5F - font.width(hint, small) * 0.5F,
                y + ui(HEADER_H) + ui(11.0F), small, VanillaStyle.GRAY);

        // The flat stone cards behind the buttons, carrying the pixel
        // face and the white name of every waiting player
        float rowX = x + ui(16.0F);
        float rowW = this.panelWidth - ui(32.0F);
        float rowY = y + ui(LIST_TOP);
        for (ClientTeamState.Request request : ClientTeamState.REQUESTS) {
            if (rowY + ui(ROW_HEIGHT) > y + ui(LIST_BOTTOM)) {
                break;
            }
            VanillaStyle.fill(graphics, rowX, rowY, rowW, ui(ROW_HEIGHT), VanillaStyle.PLATE);
            VanillaStyle.pixelBorder(graphics, rowX, rowY, rowW, ui(ROW_HEIGHT),
                    VanillaStyle.CARD_BORDER);

            float faceSize = ui(24.0F);
            float faceX = rowX + ui(10.0F);
            float faceY = rowY + (ui(ROW_HEIGHT) - faceSize) * 0.5F;
            VanillaStyle.drawPixelFace(graphics, request.id(), request.name(), faceX, faceY,
                    faceSize, ClientTeamState.teamColor);

            float nameBaseline = faceY + faceSize * 0.5F + font.ascent(sub) * 0.5F;
            font.drawWithShadow(graphics, request.name(), faceX + faceSize + ui(10.0F),
                    nameBaseline, sub, VanillaStyle.WHITE);

            rowY += ui(ROW_HEIGHT) + ui(ROW_SPACING);
        }

        if (ClientTeamState.REQUESTS.isEmpty()) {
            String empty = "No pending requests.";
            font.drawWithShadow(graphics, empty,
                    x + this.panelWidth * 0.5F - font.width(empty, small) * 0.5F,
                    y + ui(200.0F), small, VanillaStyle.GRAY_DIM);
        }
    }
}
