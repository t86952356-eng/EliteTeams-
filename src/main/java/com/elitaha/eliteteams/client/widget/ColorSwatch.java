package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * One color option of the team color grid, drawn with the smooth renderer.
 * The selected swatch shows a check mark and a highlighted border.
 */
public class ColorSwatch extends AbstractWidget {
    public interface OnSelect {
        void onSelect(ColorSwatch swatch);
    }

    private final int color;
    private final int index;
    private final OnSelect onSelect;
    private boolean selected;
    private float hoverAmount;

    public ColorSwatch(int x, int y, int width, int height, int index, int color, OnSelect onSelect) {
        super(x, y, width, height, Component.literal("#" + Integer.toHexString(color)));
        this.color = color;
        this.index = index;
        this.onSelect = onSelect;
    }

    public int colorIndex() {
        return this.index;
    }

    public void selected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.onSelect != null) {
            this.onSelect.onSelect(this);
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.hoverAmount = Mth.lerp(0.3F, this.hoverAmount, this.isHovered() ? 1.0F : 0.0F);
        int background = ModernButton.blend(this.color,
                ModernButton.blend(this.color, 0xFFFFFFFF, 0.35F), this.hoverAmount);
        float x = getX();
        float y = getY() - (this.selected ? 1.0F : 0.0F);
        ModernGraphics.fillRoundRect(graphics, x, y, getWidth(), getHeight(),
                ModernTheme.RADIUS_SMALL, background);
        if (this.selected) {
            ModernGraphics.strokeRoundRect(graphics, x - 0.5F, y - 0.5F,
                    getWidth() + 1.0F, getHeight() + 1.0F, ModernTheme.RADIUS_SMALL + 0.5F, 2.0F, 0xFFF5F6F8);
            Icons.draw(graphics, Icons.Type.CHECK, x + getWidth() * 0.5F, y + getHeight() * 0.5F,
                    11.0F, 0xFF17130A, 2.2F);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
