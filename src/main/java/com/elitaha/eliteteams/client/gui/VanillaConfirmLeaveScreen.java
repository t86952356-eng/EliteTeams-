package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.PixelButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The complete classic-Minecraft rebuild of the leave-team warning:
 * the Vanilla pixel design of the small floating dialog above the
 * still-visible team chat. Every interaction stays exactly the shared
 * one - the fade and scale animation, the closing animation, the
 * ownership heir logic, the leave action - only the drawing pipeline
 * is replaced.
 *
 * The panel is a stone window with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the title; the warning
 * lines are drawn centered with the classic one-pixel text shadow
 * (the heir in gold, the deletion warning in red), and the two
 * buttons are pixel buttons: the red Leave and the stone Cancel.
 */
public class VanillaConfirmLeaveScreen extends ConfirmLeaveScreen {
    // The wood header bar of the dialog
    private static final float HEADER_H = 22.0F;

    public VanillaConfirmLeaveScreen(TeamChatScreen parent) {
        super(parent);
    }

    @Override
    protected void layout() {
        float y = this.panelY;
        float buttonWidth = ui(130.0F);
        float gap = ui(12.0F);
        float totalWidth = buttonWidth * 2.0F + gap;
        float left = this.panelX + (this.panelWidth - totalWidth) * 0.5F;
        float buttonY = y + this.panelHeight - ui(24.0F) - ui(28.0F);

        this.addRenderableWidget(new PixelButton(
                Math.round(left), Math.round(buttonY), Math.round(buttonWidth), Math.round(ui(28.0F)),
                Component.literal("Leave"), button -> close(true))
                .kind(PixelButton.Kind.RED));
        this.addRenderableWidget(new PixelButton(
                Math.round(left + buttonWidth + gap), Math.round(buttonY),
                Math.round(buttonWidth), Math.round(ui(28.0F)),
                Component.literal("Cancel"), button -> close(false)));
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
        String title = "Leave Team";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, titleSize)) * 0.5F,
                this.panelY + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(titleSize) * 0.5F,
                titleSize, fade(VanillaStyle.RED, alpha));
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float alpha = easeOut(net.minecraft.util.Mth.clamp(this.openAmount, 0.0F, 1.0F));
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;
        float textSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float subSize = ModernTheme.fs(ModernTheme.FONT_SUB);

        String teamName = ClientTeamState.teamName;
        if (ClientTeamState.isOwner) {
            if (ClientTeamState.MEMBERS.size() > 1) {
                String heir = findMostActiveMember();
                drawCenteredShadow(font, graphics, "You are the owner of \"" + teamName + "\".",
                        centerX, this.panelY + ui(58.0F), textSize, fade(VanillaStyle.WHITE, alpha));
                drawCenteredShadow(font, graphics, "If you leave, ownership goes to",
                        centerX, this.panelY + ui(76.0F), textSize, fade(VanillaStyle.GRAY, alpha));
                drawCenteredShadow(font, graphics, heir + ".",
                        centerX, this.panelY + ui(94.0F), subSize, fade(VanillaStyle.GOLD, alpha));
            } else {
                drawCenteredShadow(font, graphics, "You are the last member of",
                        centerX, this.panelY + ui(58.0F), textSize, fade(VanillaStyle.WHITE, alpha));
                drawCenteredShadow(font, graphics, "\"" + teamName + "\".",
                        centerX, this.panelY + ui(74.0F), subSize, fade(VanillaStyle.GRAY, alpha));
                drawCenteredShadow(font, graphics, "Leaving deletes it permanently.",
                        centerX, this.panelY + ui(94.0F), subSize, fade(VanillaStyle.RED, alpha));
            }
        } else {
            drawCenteredShadow(font, graphics, "Are you sure you want to leave",
                    centerX, this.panelY + ui(62.0F), textSize, fade(VanillaStyle.WHITE, alpha));
            drawCenteredShadow(font, graphics, "\"" + teamName + "\"?",
                    centerX, this.panelY + ui(80.0F), subSize, fade(VanillaStyle.GRAY, alpha));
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

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }
}
