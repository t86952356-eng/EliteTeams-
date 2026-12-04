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

/**
 * The "ColorName" team option: a plain option line (icon + label, no
 * background rectangle) that shows the selected color inside a small
 * rounded chip drawn around the color name only. Clicking the line
 * opens a dropdown with all 20 team colors (a 5 x 4 grid); picking one
 * applies it immediately and closes the dropdown.
 *
 * While the dropdown is open the owning screen routes every click to
 * this widget first (see the screens' mouseClicked overrides), so no
 * widget behind the dropdown can be activated - the click either picks
 * a color or closes the dropdown.
 */
public class ColorNameOption extends AbstractWidget {
    public interface OnChange {
        void onChange(int colorIndex);
    }

    private static final int COLUMNS = 5;

    private final int rowHeight;
    private final OnChange onChange;
    private int colorIndex;
    private boolean open;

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
     * dropdown so hover and narration stay correct.
     */
    public void setOpen(boolean open) {
        this.open = open;
        this.setHeight(open ? this.rowHeight + (int) dropdownHeight() : this.rowHeight);
    }

    // ------------------------------------------------------------------
    // Dropdown geometry (all measurements scaled by the dynamic UI scale)
    // ------------------------------------------------------------------

    private static float swatchWidth() {
        return 30.0F * ModernTheme.scale();
    }

    private static float swatchHeight() {
        return 20.0F * ModernTheme.scale();
    }

    private static float gapX() {
        return 8.0F * ModernTheme.scale();
    }

    private static float gapY() {
        return 7.0F * ModernTheme.scale();
    }

    public float dropdownHeight() {
        int rows = (TeamColors.COLORS.length + COLUMNS - 1) / COLUMNS;
        return 9.0F * ModernTheme.scale() * 2.0F + rows * swatchHeight()
                + (rows - 1) * gapY() + 8.0F * ModernTheme.scale();
    }

    private float dropdownTop() {
        return getY() + this.rowHeight;
    }

    private float gridX() {
        float gridWidth = COLUMNS * swatchWidth() + (COLUMNS - 1) * gapX();
        return getX() + (getWidth() - gridWidth) * 0.5F;
    }

    private float gridY() {
        return dropdownTop() + 8.0F * ModernTheme.scale() + 9.0F * ModernTheme.scale();
    }

    /**
     * The color swatch under the given point, or -1 when outside the grid.
     */
    public int swatchAt(double mouseX, double mouseY) {
        float gridX = gridX();
        float gridY = gridY();
        for (int i = 0; i < TeamColors.COLORS.length; i++) {
            float x = gridX + (i % COLUMNS) * (swatchWidth() + gapX());
            float y = gridY + (i / COLUMNS) * (swatchHeight() + gapY());
            if (mouseX >= x && mouseX <= x + swatchWidth()
                    && mouseY >= y && mouseY <= y + swatchHeight()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.open && mouseY >= dropdownTop()) {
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

    @Override
    public void playDownSound(net.minecraft.client.sounds.SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on the color row too (v1.7.0)
        com.elitaha.eliteteams.client.gui.UiSounds.playClick();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Only react to left clicks like a vanilla button.
        if (button != 0) {
            return false;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float scale = ModernTheme.scale();
        int color = TeamColors.color(this.colorIndex);
        float centerY = getY() + this.rowHeight * 0.5F;

        // Dropdown panel (below the row) while open
        if (this.open) {
            ModernGraphics.fillRoundRect(graphics, getX(), dropdownTop(), getWidth(), dropdownHeight(),
                    ModernTheme.RADIUS_FIELD, 0xF21A1D24);
            ModernGraphics.strokeRoundRect(graphics, getX() + 0.5F, dropdownTop() + 0.5F,
                    getWidth() - 1.0F, dropdownHeight() - 1.0F,
                    ModernTheme.RADIUS_FIELD - 0.5F, 1.0F, ModernTheme.STROKE);
        }

        // Option line: palette icon + label (no background rectangle)
        float iconSize = ModernTheme.fs(ModernTheme.FONT_TEXT) + 4.0F;
        Icons.draw(graphics, Icons.Type.PALETTE, getX() + 12.0F + iconSize * 0.5F, centerY,
                iconSize, color, 1.6F * scale);

        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float baseline = centerY + font.ascent(fontSize) * 0.5F;
        float cursorX = getX() + 12.0F + iconSize + 8.0F;
        cursorX = font.draw(graphics, "ColorName:", cursorX, baseline, fontSize, ModernTheme.TEXT_DIM);

        // Small chip around the selected color name only
        String colorName = TeamColors.name(this.colorIndex);
        float nameSize = fontSize;
        float nameWidth = font.width(colorName, nameSize);
        float chipPadX = 6.0F * scale;
        float chipPadY = 4.0F * scale;
        float chipX = cursorX + 5.0F * scale;
        float chipW = nameWidth + chipPadX * 2.0F;
        float chipH = font.ascent(nameSize) + font.descent(nameSize) + chipPadY * 1.2F;
        float chipY = centerY - chipH * 0.5F;
        int chipFill = (color & 0x33FFFFFF) | (color & 0xFF000000);
        ModernGraphics.fillRoundRect(graphics, chipX, chipY, chipW, chipH,
                ModernTheme.RADIUS_SMALL, chipFill);
        ModernGraphics.strokeRoundRect(graphics, chipX + 0.5F, chipY + 0.5F, chipW - 1.0F, chipH - 1.0F,
                ModernTheme.RADIUS_SMALL - 0.5F, 1.0F, color);
        font.draw(graphics, colorName, chipX + chipPadX, chipY + chipPadY * 0.6F + font.ascent(nameSize),
                nameSize, color);

        // Open/close chevron on the right
        Icons.draw(graphics, this.open ? Icons.Type.ARROW_UP : Icons.Type.ARROW_DOWN,
                getX() + getWidth() - 12.0F - 7.0F * scale, centerY,
                11.0F * scale, ModernTheme.TEXT_DIM, 1.5F * scale);

        // The color grid while open
        if (this.open) {
            float gridX = gridX();
            float gridY = gridY();
            for (int i = 0; i < TeamColors.COLORS.length; i++) {
                float x = gridX + (i % COLUMNS) * (swatchWidth() + gapX());
                float y = gridY + (i / COLUMNS) * (swatchHeight() + gapY());
                boolean selected = i == this.colorIndex;
                boolean hovered = mouseX >= x && mouseX <= x + swatchWidth()
                        && mouseY >= y && mouseY <= y + swatchHeight();
                int swatch = TeamColors.COLORS[i];
                if (hovered && !selected) {
                    swatch = ModernButton.blend(swatch, 0xFFFFFFFF, 0.30F);
                }
                ModernGraphics.fillRoundRect(graphics, x, y, swatchWidth(), swatchHeight(),
                        ModernTheme.RADIUS_SMALL, swatch);
                if (selected) {
                    ModernGraphics.strokeRoundRect(graphics, x - 0.5F, y - 0.5F,
                            swatchWidth() + 1.0F, swatchHeight() + 1.0F,
                            ModernTheme.RADIUS_SMALL, 1.8F, 0xFFF5F6F8);
                    Icons.draw(graphics, Icons.Type.CHECK,
                            x + swatchWidth() * 0.5F, y + swatchHeight() * 0.5F,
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
