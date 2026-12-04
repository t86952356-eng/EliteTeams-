package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * One pill of the join list filter row (All / Public / Private). The
 * selected pill carries the sky accent of the join screen: a tinted
 * surface, a soft sky border and bright text; the resting pills stay
 * quiet gray. Hover lightens either state.
 */
public class FilterChip extends AbstractWidget {
    public interface OnSelect {
        void onSelect(FilterChip chip);
    }

    private final OnSelect onSelect;
    private final boolean selected;
    private final int accent;
    private float hoverAmount;

    public FilterChip(int x, int y, int width, int height, String label,
                      boolean selected, int accent, OnSelect onSelect) {
        super(x, y, width, height, Component.literal(label));
        this.selected = selected;
        this.accent = accent;
        this.onSelect = onSelect;
    }

    /**
     * The width a chip needs for its label (label + horizontal padding).
     */
    public static float preferredWidth(String label, float fontSize) {
        ModernFont font = ModernFont.get();
        return font.width(label, fontSize) + 22.0F * ModernTheme.scale();
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.onSelect != null) {
            this.onSelect.onSelect(this);
        }
    }

    @Override
    public void playDownSound(net.minecraft.client.sounds.SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on every filter pill (v1.7.0)
        com.elitaha.eliteteams.client.gui.UiSounds.playClick();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean hovered = this.isHovered() && this.active;
        this.hoverAmount = Mth.lerp(0.3F, this.hoverAmount, hovered ? 1.0F : 0.0F);
        float eased = this.hoverAmount;

        ModernFont font = ModernFont.get();
        float height = getHeight();
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        String label = this.getMessage().getString();

        int resting = this.selected
                ? ModernButton.blend(ModernTheme.CARD_BG, withAlpha(this.accent, 0.30F), 0.9F)
                : ModernTheme.CARD_BG;
        int hoverSurface = this.selected
                ? ModernButton.blend(ModernTheme.CARD_BG_HOVER, withAlpha(this.accent, 0.32F), 0.85F)
                : ModernTheme.CARD_BG_HOVER;
        int background = ModernButton.blend(resting, hoverSurface, eased);
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), height,
                height * 0.5F, background);

        if (this.selected) {
            ModernGraphics.strokeRoundRect(graphics, getX() + 0.75F, getY() + 0.75F,
                    getWidth() - 1.5F, height - 1.5F, (height - 1.5F) * 0.5F, 1.1F,
                    withAlpha(this.accent, 0.65F));
        }

        font.draw(graphics, label, getX() + 11.0F * ModernTheme.scale(),
                getY() + height * 0.5F + font.ascent(smallSize) * 0.5F, smallSize,
                this.selected ? ModernTheme.TEXT : ModernTheme.TEXT_DIM);
    }

    private static int withAlpha(int color, float alpha) {
        int a = Math.round(((color >>> 24) & 0xFF) * Mth.clamp(alpha, 0.0F, 1.0F));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
