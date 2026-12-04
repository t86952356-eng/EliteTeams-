package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.UiSounds;
import com.elitaha.eliteteams.client.gui.VanillaStyle;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

/**
 * The pixel toggle switch of the classic Vanilla design: a full row
 * carrying the label on the left (with the classic one-pixel text
 * shadow) and a chunky square switch on the right - a sunken stone
 * groove whose body turns green while on and dark while off, with a
 * raised square stone thumb that snaps between its two ends instantly
 * (no sliding animation, like every hover and state swap of the pixel
 * design). A disabled row mutes its colors exactly like PixelButton.
 *
 * Only the switch itself responds to clicks and hover, like the modern
 * toggle - the label and the rest of the row stay inert. The universal
 * Tick click plays on every press.
 */
public class PixelToggleButton extends AbstractWidget {
    public interface OnToggle {
        void onToggle(PixelToggleButton button, boolean value);
    }

    // Switch geometry (design units, scaled by the dynamic UI scale)
    private static final float TRACK_WIDTH = 28.0F;
    private static final float TRACK_HEIGHT = 14.0F;
    private static final float THUMB_SIZE = 10.0F;

    private final OnToggle onToggle;
    private boolean value;
    private String label = "";
    private long pressTime;

    public PixelToggleButton(int x, int y, int width, int height, boolean initialValue,
                             OnToggle onToggle) {
        super(x, y, width, height, Component.empty());
        this.value = initialValue;
        this.onToggle = onToggle;
    }

    public PixelToggleButton label(String label) {
        this.label = label;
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
        this.pressTime = System.currentTimeMillis();
        this.value = !this.value;
        if (this.onToggle != null) {
            this.onToggle.onToggle(this, this.value);
        }
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on every switch
        UiSounds.playClick();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float trackWidth = TRACK_WIDTH * ModernTheme.scale();
        float trackHeight = TRACK_HEIGHT * ModernTheme.scale();
        float trackX = trackX();
        float trackY = trackY();
        boolean hover = this.active && this.isHovered();
        boolean pressed = this.active && System.currentTimeMillis() - this.pressTime < 140L;

        // The sunken groove: a hard border, a body that reads green while
        // on and dark stone while off (a touch lighter while hovered),
        // and the inverted bevel of a carved-in surface
        int groove = !this.active
                ? ModernButton.blend(VanillaStyle.INNER, 0xFF000000, 0.25F)
                : this.value
                ? hover ? 0xFF6BFF6B : VanillaStyle.GREEN
                : hover ? VanillaStyle.INNER_2 : VanillaStyle.INNER;
        VanillaStyle.pixelBorder(graphics, trackX, trackY, trackWidth, trackHeight,
                VanillaStyle.CARD_BORDER);
        VanillaStyle.fill(graphics, trackX + 1.0F, trackY + 1.0F,
                trackWidth - 2.0F, trackHeight - 2.0F, groove);
        VanillaStyle.bevel(graphics, trackX + 1.0F, trackY + 1.0F,
                trackWidth - 2.0F, trackHeight - 2.0F,
                pressed ? 0xFF3F3F3F : VanillaStyle.BEVEL_DARK,
                pressed ? VanillaStyle.BEVEL_LIGHT : 0xFF3F3F3F);

        // The raised square thumb snapped to its end (instant swap)
        float thumb = THUMB_SIZE * ModernTheme.scale();
        float margin = (trackHeight - 2.0F - thumb) * 0.5F;
        float thumbX = trackX + 1.0F + margin
                + (trackWidth - 2.0F - thumb - margin * 2.0F) * (this.value ? 1.0F : 0.0F);
        float thumbY = trackY + 1.0F + margin;
        int thumbBody = !this.active
                ? ModernButton.blend(0xFF4A4A4A, 0xFF000000, 0.25F)
                : pressed ? 0xFF2E2E2E : 0xFF4A4A4A;
        VanillaStyle.pixelBorder(graphics, thumbX, thumbY, thumb, thumb, VanillaStyle.CARD_BORDER);
        VanillaStyle.fill(graphics, thumbX + 1.0F, thumbY + 1.0F, thumb - 2.0F, thumb - 2.0F,
                thumbBody);
        VanillaStyle.bevel(graphics, thumbX + 1.0F, thumbY + 1.0F, thumb - 2.0F, thumb - 2.0F,
                VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);

        if (!this.label.isEmpty()) {
            float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
            float baseline = getY() + getHeight() * 0.5F + font.ascent(fontSize) * 0.5F;
            font.drawWithShadow(graphics, this.label, getX(), baseline, fontSize,
                    this.active ? VanillaStyle.WHITE : 0xFF6A6A6A);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
