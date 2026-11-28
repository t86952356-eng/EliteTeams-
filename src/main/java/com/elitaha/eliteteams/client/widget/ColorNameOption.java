package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.team.TeamColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The "ColorName" team option: a row that shows the currently selected
 * color name ("ColorName: Red") with the name drawn in its own color.
 * Clicking the row opens a dropdown with all 20 team colors (a 5 x 4
 * grid); picking one applies it immediately and closes the dropdown.
 *
 * While open the widget expands its own bounds over the rows below it
 * (dropdown behavior): it renders above them and swallows their clicks
 * until a color is picked or the dropdown is closed again.
 */
public class ColorNameOption extends AbstractWidget {
    public interface OnChange {
        void onChange(int colorIndex);
    }

    private static final int COLUMNS = 5;
    private static final float SWATCH_WIDTH = 30.0F;
    private static final float SWATCH_HEIGHT = 20.0F;
    private static final float GAP_X = 8.0F;
    private static final float GAP_Y = 7.0F;
    private static final float PADDING = 9.0F;

    private final int rowHeight;
    private final OnChange onChange;
    private int colorIndex;
    private boolean open;
    private float hoverAmount;

    public ColorNameOption(int x, int y, int width, int rowHeight, int initialIndex, OnChange onChange) {
        super(x, y, width, rowHeight, Component.literal("ColorName"));
        this.rowHeight = rowHeight;
        this.colorIndex = initialIndex;
        this.onChange = onChange;
        this.open = false;
    }

    public int colorIndex() {
        return this.colorIndex;
    }

    public boolean isOpen() {
        return this.open;
    }

    /**
     * Opens or closes the dropdown. The widget bounds grow to cover the
     * dropdown so it renders on top and eats the clicks below it.
     */
    public void setOpen(boolean open) {
        this.open = open;
        this.setHeight(open ? this.rowHeight + (int) dropdownHeight() : this.rowHeight);
    }

    private float dropdownHeight() {
        int rows = (TeamColors.COLORS.length + COLUMNS - 1) / COLUMNS;
        return PADDING * 2.0F + rows * SWATCH_HEIGHT + (rows - 1) * GAP_Y + 8.0F;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.open && mouseY >= getY() + this.rowHeight) {
            int picked = swatchAt(mouseX, mouseY);
            if (picked >= 0) {
                this.colorIndex = picked;
                if (this.onChange != null) {
                    this.onChange.onChange(this.colorIndex);
                }
            }
            setOpen(false);
            return;
        }
        setOpen(!this.open);
    }

    private int swatchAt(double mouseX, double mouseY) {
        float gridX = gridX();
        float gridY = getY() + this.rowHeight + 8.0F + PADDING;
        float scale = ModernTheme.scale();
        for (int i = 0; i < TeamColors.COLORS.length; i++) {
            float swatchX = gridX + (i % COLUMNS) * (SWATCH_WIDTH + GAP_X) * scale;
            float swatchY = gridY + (i / COLUMNS) * (SWATCH_HEIGHT + GAP_Y) * scale;
            if (mouseX >= swatchX && mouseX <= swatchX + SWATCH_WIDTH * scale
                    && mouseY >= swatchY && mouseY <= swatchY + SWATCH_HEIGHT * scale) {
                return i;
            }
        }
        return -1;
    }

    private float gridX() {
        float scale = ModernTheme.scale();
        float gridWidth = (COLUMNS * SWATCH_WIDTH + (COLUMNS - 1) * GAP_X) * scale;
        return getX() + (getWidth() - gridWidth) * 0.5F;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float scale = ModernTheme.scale();

        // Dropdown panel (below the row) while open
        if (this.open) {
            ModernGraphics.fillRoundRect(graphics, getX(), getY() + this.rowHeight,
                    getWidth(), dropdownHeight(), ModernTheme.RADIUS_FIELD, 0xF21A1D24);
            ModernGraphics.strokeRoundRect(graphics, getX() + 0.5F, getY() + this.rowHeight + 0.5F,
                    getWidth() - 1.0F, dropdownHeight() - 1.0F,
                    ModernTheme.RADIUS_FIELD - 0.5F, 1.0F, ModernTheme.STROKE);
        }

        // Option row
        this.hoverAmount = Mth.lerp(0.3F, this.hoverAmount, this.isHovered() ? 1.0F : 0.0F);
        int background = ModernButton.blend(0xE61A1D24, ModernTheme.INPUT_BG, this.hoverAmount);
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), this.rowHeight,
                ModernTheme.RADIUS_FIELD, background);
        ModernGraphics.strokeRoundRect(graphics, getX() + 0.5F, getY() + 0.5F,
                getWidth() - 1.0F, this.rowHeight - 1.0F,
                ModernTheme.RADIUS_FIELD - 0.5F, 1.0F, ModernTheme.STROKE);

        int color = TeamColors.color(this.colorIndex);
        float centerY = getY() + this.rowHeight * 0.5F;
        float iconSize = ModernTheme.fs(ModernTheme.FONT_TEXT) + 4.0F;
        Icons.draw(graphics, Icons.Type.PALETTE, getX() + 12.0F + iconSize * 0.5F, centerY,
                iconSize, color, 1.6F * scale);

        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float baseline = centerY + font.ascent(fontSize) * 0.5F;
        float cursorX = getX() + 12.0F + iconSize + 8.0F;
        cursorX += font.draw(graphics, "ColorName: ", cursorX, baseline, fontSize, ModernTheme.TEXT_DIM);
        font.draw(graphics, TeamColors.name(this.colorIndex), cursorX, baseline, fontSize, color);

        // Right side: current color square + open/close chevron
        float square = 11.0F * scale;
        ModernGraphics.fillRoundRect(graphics,
                getX() + getWidth() - 14.0F - square - 18.0F * scale - 8.0F,
                centerY - square * 0.5F, square, square, 0.0F, color);
        Icons.draw(graphics, Icons.Type.ARROW_DOWN,
                getX() + getWidth() - 12.0F - 7.0F * scale, centerY,
                11.0F * scale, ModernTheme.TEXT_DIM, 1.5F * scale);

        // The color grid while open
        if (this.open) {
            float gridX = gridX();
            float gridY = getY() + this.rowHeight + 8.0F + PADDING;
            for (int i = 0; i < TeamColors.COLORS.length; i++) {
                float swatchX = gridX + (i % COLUMNS) * (SWATCH_WIDTH + GAP_X) * scale;
                float swatchY = gridY + (i / COLUMNS) * (SWATCH_HEIGHT + GAP_Y) * scale;
                boolean selected = i == this.colorIndex;
                boolean hovered = mouseX >= swatchX && mouseX <= swatchX + SWATCH_WIDTH * scale
                        && mouseY >= swatchY && mouseY <= swatchY + SWATCH_HEIGHT * scale;
                int swatch = TeamColors.COLORS[i];
                if (hovered && !selected) {
                    swatch = ModernButton.blend(swatch, 0xFFFFFFFF, 0.30F);
                }
                ModernGraphics.fillRoundRect(graphics, swatchX, swatchY,
                        SWATCH_WIDTH * scale, SWATCH_HEIGHT * scale, 0.0F, swatch);
                if (selected) {
                    ModernGraphics.strokeRoundRect(graphics, swatchX - 0.5F, swatchY - 0.5F,
                            SWATCH_WIDTH * scale + 1.0F, SWATCH_HEIGHT * scale + 1.0F,
                            0.0F, 1.8F, 0xFFF5F6F8);
                    Icons.draw(graphics, Icons.Type.CHECK,
                            swatchX + SWATCH_WIDTH * scale * 0.5F, swatchY + SWATCH_HEIGHT * scale * 0.5F,
                            10.0F * scale, 0xFF17130A, 2.0F * scale);
                }
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
