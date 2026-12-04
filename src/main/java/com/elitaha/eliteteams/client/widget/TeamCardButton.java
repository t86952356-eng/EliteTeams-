package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/**
 * A compact horizontal action card for the main EliteTeams menu: a smooth
 * rounded panel with a circular icon badge on the left, a title and a
 * short description. Inactive cards (active=false) are greyed out with
 * all hover animation turned off.
 *
 * Hover animation: the card smoothly grows a little, its border turns
 * into the accent color, a soft 20% accent tint fills the card (under
 * the icon and text), and a diagonal light band repeatedly sweeps
 * across the card like a glass gleam. The gleam is strictly clipped to
 * the card bounds (inward-rounded scissor), so its ends never leak
 * outside the card frame while the card is scaled up.
 */
public class TeamCardButton extends AbstractWidget {
    public interface OnPress {
        void onPress(TeamCardButton button);
    }

    private static final long SHINE_PERIOD_MS = 1500L;
    private static final float HOVER_SCALE = 1.06F;

    private final OnPress onPress;
    private final Icons.Type icon;
    private final String title;
    private final String subtitle;
    private final int accent;
    private float hoverAmount;
    private long hoverStart;

    public TeamCardButton(int x, int y, int width, int height, Icons.Type icon,
                          String title, String subtitle, int accent, OnPress onPress) {
        super(x, y, width, height, Component.literal(title));
        this.icon = icon;
        this.title = title;
        this.subtitle = subtitle;
        this.accent = accent;
        this.onPress = onPress;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.onPress != null) {
            this.onPress.onPress(this);
        }
    }

    @Override
    public void playDownSound(net.minecraft.client.sounds.SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on every clickable card (v1.7.0)
        com.elitaha.eliteteams.client.gui.UiSounds.playClick();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean usable = this.active;
        boolean hovered = usable && this.isHovered();
        if (hovered && this.hoverAmount < 0.02F) {
            this.hoverStart = System.currentTimeMillis();
        }
        this.hoverAmount = Mth.lerp(0.22F, this.hoverAmount, hovered ? 1.0F : 0.0F);
        float eased = easeOut(this.hoverAmount);

        float scale = 1.0F + (HOVER_SCALE - 1.0F) * eased;
        float baseX = getX();
        float baseY = getY();
        float w = getWidth();
        float h = getHeight();
        float cx = baseX + w * 0.5F;
        float cy = baseY + h * 0.5F;
        float x = cx - (w * scale) * 0.5F;
        float y = cy - (h * scale) * 0.5F;
        w *= scale;
        h *= scale;

        // Card surface
        int background = ModernButton.blend(ModernTheme.CARD_BG, ModernTheme.CARD_BG_HOVER, eased);
        ModernGraphics.fillRoundRect(graphics, x, y, w, h, ModernTheme.RADIUS_CARD, background);
        // Soft 20% accent tint under the text and icon
        int tint = (this.accent & 0x33FFFFFF) | (this.accent & 0xFF000000);
        ModernGraphics.fillRoundRect(graphics, x, y, w, h, ModernTheme.RADIUS_CARD,
                ModernButton.blend(ModernTheme.CARD_BG, tint, eased));

        // Diagonal gleam sweeping across the card while hovered
        if (eased > 0.04F) {
            drawShine(graphics, x, y, w, h, eased);
        }

        // The border only exists for usable cards (it warms into the accent
        // color on hover); a disabled card carries no outline frame at all
        if (usable) {
            int borderColor = ModernButton.blend(ModernTheme.STROKE, this.accent, eased);
            ModernGraphics.strokeRoundRect(graphics, x + 1.0F, y + 1.0F, w - 2.0F, h - 2.0F,
                    ModernTheme.RADIUS_CARD - 1.0F, 1.2F, borderColor);
        }

        // Content, scaled with the card
        ModernFont font = ModernFont.get();
        float titleSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        float subtitleSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float badgeRadius = Math.min(h * 0.25F, 15.0F * ModernTheme.scale());
        float gap = 10.0F * ModernTheme.scale();
        float iconX = x + w * 0.5F - (contentWidth(font, titleSize, subtitleSize) + badgeRadius * 2.0F
                + gap) * 0.5F + badgeRadius;
        float badgeY = cy;

        int badge = ModernButton.blend((this.accent & 0xFF000000) | 0x00242730,
                this.accent & 0x30FFFFFF | (this.accent & 0xFF000000), eased * 0.6F);
        if (!usable) {
            badge = 0xFF24272F;
        }
        ModernGraphics.fillCircle(graphics, iconX, badgeY, badgeRadius, badge);
        Icons.draw(graphics, this.icon, iconX, badgeY, badgeRadius * 1.5F,
                usable ? this.accent : ModernTheme.TEXT_HINT,
                2.0F * ModernTheme.scale());

        float textX = iconX + badgeRadius + gap;
        float titleBaseline = badgeY - 3.0F * ModernTheme.scale();
        float subtitleBaseline = badgeY + subtitleSize + 6.0F * ModernTheme.scale();
        font.draw(graphics, this.title, textX, titleBaseline, titleSize,
                usable ? ModernTheme.TEXT : ModernTheme.TEXT_DIM);
        font.draw(graphics, this.subtitle, textX, subtitleBaseline, subtitleSize,
                usable ? ModernTheme.TEXT_DIM : ModernTheme.TEXT_HINT);
    }

    private float contentWidth(ModernFont font, float titleSize, float subtitleSize) {
        float titleWidth = font.width(this.title, titleSize);
        float subtitleWidth = font.width(this.subtitle, subtitleSize);
        return Math.max(titleWidth, subtitleWidth);
    }

    /**
     * The glass gleam: a soft diagonal light band sweeps from the left
     * edge to the right edge, repeating while the card is hovered. The
     * scissor box is rounded inwards (ceil/floor), so no part of the
     * band can escape the card frame even while the card is scaled up.
     */
    private void drawShine(GuiGraphics graphics, float x, float y, float w, float h, float eased) {
        long time = (System.currentTimeMillis() - this.hoverStart) % SHINE_PERIOD_MS;
        float progress = time / (float) SHINE_PERIOD_MS;
        float bandWidth = Math.max(12.0F * ModernTheme.scale(), w * 0.10F);
        float travel = w + bandWidth * 3.0F;
        // Local band center X inside the rotated space (origin = card center)
        float localX = -w * 0.5F - bandWidth * 1.5F + progress * travel;

        int left = Mth.ceil(x - 0.5F);
        int top = Mth.ceil(y - 0.5F);
        int right = Mth.floor(x + w + 0.5F);
        int bottom = Mth.floor(y + h + 0.5F);
        if (right <= left || bottom <= top) {
            return;
        }
        graphics.enableScissor(left, top, right, bottom);
        graphics.pose().pushPose();
        graphics.pose().translate(x + w * 0.5F, y + h * 0.5F, 0.0F);
        graphics.pose().mulPose(new Quaternionf().rotationZ((float) Math.toRadians(28.0)));
        float bandH = (w + h) * 1.5F;
        int coreColor = ModernButton.blend(0x00FFFFFF, 0x40FFFFFF, eased);
        ModernGraphics.fillRoundRect(graphics, localX - bandWidth * 0.5F,
                -bandH * 0.5F, bandWidth, bandH, bandWidth * 0.5F, coreColor);
        graphics.pose().popPose();
        graphics.disableScissor();
    }

    private static float easeOut(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
