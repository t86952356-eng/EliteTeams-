package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The member permissions panel (320 x 210 design units): a small floating
 * menu above the still-visible team chat, opened from the member drawer.
 * It is intentionally empty for now - the rank and permission management
 * arriving with the future rank system will live here.
 */
public class MemberPermissionsScreen extends EliteScreen {
    private static final int WIDTH = 320;
    private static final int HEIGHT = 210;

    private final TeamChatScreen parent;
    private final String memberName;
    private float openAmount;

    public MemberPermissionsScreen(TeamChatScreen parent, String memberName) {
        super(Component.literal("Member Permissions"), WIDTH, HEIGHT);
        this.parent = parent;
        this.memberName = memberName == null ? "?" : memberName;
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
                Math.round(this.panelX + (this.panelWidth - ui(140.0F)) * 0.5F),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(140.0F)), Math.round(ui(28.0F)),
                Component.literal("Close"), button -> close())
                .itemIcon(ItemIcons.OAK_DOOR));
    }

    private void close() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void onClose() {
        close();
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

        // The permissions panel: a plain borderless surface - no outline
        // and no shadow, matching the member profile dialog
        ModernGraphics.fillRoundRect(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, ModernTheme.RADIUS_PANEL,
                fade(ModernTheme.PANEL_BG, alpha));

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float alpha = Mth.clamp(this.openAmount, 0.0F, 1.0F);
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;
        font.drawCentered(graphics, memberName + " - Permissions", centerX,
                this.panelY + ui(26.0F) + font.ascent(ModernTheme.fs(ModernTheme.FONT_TITLE)),
                ModernTheme.fs(ModernTheme.FONT_TITLE), fade(ModernTheme.TEXT, alpha));
        font.drawCentered(graphics, "Rank and permission management is coming soon.",
                centerX, this.panelY + ui(70.0F) + font.ascent(ModernTheme.fs(ModernTheme.FONT_SMALL)),
                ModernTheme.fs(ModernTheme.FONT_SMALL), fade(ModernTheme.TEXT_HINT, alpha));
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }
}
