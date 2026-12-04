package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.UiSounds;
import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * A modern pill-shaped toggle switch (like website switches), drawn with
 * the smooth SDF renderer. Renders an optional icon and its label on the
 * left side. Only the switch itself responds to clicks and hover - the
 * label and the rest of the row stay inert.
 */
public class ModernToggleButton extends AbstractWidget {
    public interface OnToggle {
        void onToggle(ModernToggleButton button, boolean value);
    }

    // Switch geometry (design units, scaled by the dynamic UI scale)
    private static final float TRACK_WIDTH = 31.0F;
    private static final float TRACK_HEIGHT = 17.0F;
    private static final float KNOB_DIAMETER = 11.5F;

    private final OnToggle onToggle;
    private boolean value;
    private float knobAnimation;
    private String label = "";
    private Icons.Type icon;

    public ModernToggleButton(int x, int y, int width, int height, boolean initialValue, OnToggle onToggle) {
        super(x, y, width, height, Component.empty());
        this.value = initialValue;
        this.knobAnimation = initialValue ? 1.0F : 0.0F;
        this.onToggle = onToggle;
    }

    public ModernToggleButton label(String label) {
        this.label = label;
        return this;
    }

    public ModernToggleButton icon(Icons.Type icon) {
        this.icon = icon;
        return this;
    }

    public boolean value() {
        return this.value;
    }

    /**
     * Sets the switch state silently (without firing the callback) - used
     * when a rank change resets the defaults of a whole permission group
     * at once.
     */
    public void setValue(boolean value) {
        this.value = value;
    }

    /**
     * The switch track rectangle (screen coordinates).
     */
    private float trackX() {
        return getX() + getWidth() - (TRACK_WIDTH * ModernTheme.scale());
    }

    private float trackY() {
        return getY() + (getHeight() - (TRACK_HEIGHT * ModernTheme.scale())) * 0.5F;
    }

    /**
     * Only the switch itself counts as hover/click area.
     */
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.active && this.visible
                && mouseX >= trackX() && mouseX <= trackX() + (TRACK_WIDTH * ModernTheme.scale())
                && mouseY >= trackY() && mouseY <= trackY() + (TRACK_HEIGHT * ModernTheme.scale());
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.value = !this.value;
        if (this.onToggle != null) {
            this.onToggle.onToggle(this, this.value);
        }
    }

    @Override
    public void playDownSound(net.minecraft.client.sounds.SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on every switch (v1.7.0)
        UiSounds.playClick();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.knobAnimation = Mth.lerp(0.35F, this.knobAnimation, this.value ? 1.0F : 0.0F);
        ModernFont font = ModernFont.get();

        float trackWidth = (TRACK_WIDTH * ModernTheme.scale());
        float trackHeight = (TRACK_HEIGHT * ModernTheme.scale());
        float trackX = trackX();
        float trackY = trackY();

        int trackOff = ModernButton.blend(ModernTheme.BUTTON_BG, ModernTheme.BUTTON_BG_HOVER, this.isHovered() ? 1.0F : 0.0F);
        int trackOn = ModernButton.blend(ModernTheme.ACCENT_PRESSED, ModernTheme.ACCENT, this.knobAnimation);
        int trackColor = ModernButton.blend(trackOff, trackOn, this.knobAnimation);
        if (!this.active) {
            trackColor = 0xFF22252D;
        }
        ModernGraphics.fillRoundRect(graphics, trackX, trackY, trackWidth, trackHeight,
                trackHeight * 0.5F, trackColor);

        float knobDiameter = (KNOB_DIAMETER * ModernTheme.scale());
        float knobMargin = (trackHeight - knobDiameter) * 0.5F;
        float knobX = trackX + knobMargin + (trackWidth - knobDiameter - knobMargin * 2.0F) * this.knobAnimation;
        float knobY = trackY + knobMargin;
        ModernGraphics.fillRoundRect(graphics, knobX, knobY, knobDiameter, knobDiameter,
                knobDiameter * 0.5F, 0xFFF2F3F5);

        if (!this.label.isEmpty()) {
            float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
            float baseline = getY() + getHeight() * 0.5F + font.ascent(fontSize) * 0.5F;
            float cursorX = getX();
            if (this.icon != null) {
                float iconSize = fontSize + 3.0F;
                Icons.draw(graphics, this.icon, cursorX + iconSize * 0.5F,
                        getY() + getHeight() * 0.5F, iconSize,
                        this.active ? ModernTheme.TEXT_DIM : ModernTheme.TEXT_HINT,
                        1.5F * ModernTheme.scale());
                cursorX += iconSize + 7.0F * ModernTheme.scale();
            }
            font.draw(graphics, this.label, cursorX, baseline, fontSize,
                    this.active ? ModernTheme.TEXT : ModernTheme.TEXT_HINT);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
