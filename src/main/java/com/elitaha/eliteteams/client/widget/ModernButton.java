package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.UiSounds;
import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * A smooth rounded button with an optional line icon, rendered by the
 * EliteTeams modern (SDF) drawing system instead of pixelated sprites.
 */
public class ModernButton extends AbstractWidget {
    public interface OnPress {
        void onPress(ModernButton button);
    }

    private final OnPress onPress;
    private Icons.Type icon;
    private ResourceLocation itemIcon;
    private int backgroundColor = ModernTheme.BUTTON_BG;
    private int backgroundHover = ModernTheme.BUTTON_BG_HOVER;
    private int backgroundPressed = ModernTheme.BUTTON_BG_PRESSED;
    private int textColor = ModernTheme.TEXT;
    private int fontSize = ModernTheme.FONT_TEXT;
    private float hoverAmount;
    private long pressTime;
    private float cornerRadius = ModernTheme.RADIUS_BUTTON;
    private float iconThickness = 1.7F;
    // Buttons that play their own sound effect skip the vanilla UI click
    // so the two never stack; every other button keeps it
    private boolean suppressVanillaClick;

    public ModernButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    public ModernButton icon(Icons.Type icon) {
        this.icon = icon;
        return this;
    }

    /**
     * Shows a real vanilla item sprite (for example the oak door of the
     * Close buttons) instead of a line icon, drawn at the size of the
     * text with a smooth filter.
     */
    public ModernButton itemIcon(ResourceLocation icon) {
        this.itemIcon = icon;
        return this;
    }

    public ModernButton colors(int background, int hover, int pressed) {
        this.backgroundColor = background;
        this.backgroundHover = hover;
        this.backgroundPressed = pressed;
        return this;
    }

    public ModernButton accent() {
        return colors(ModernTheme.ACCENT, ModernTheme.ACCENT_HOVER, ModernTheme.ACCENT_PRESSED)
                .textColor(ModernTheme.TEXT_ON_ACCENT);
    }

    public ModernButton blue() {
        return colors(ModernTheme.ACCENT_BLUE, ModernTheme.ACCENT_BLUE_HOVER, ModernTheme.ACCENT_BLUE_PRESSED)
                .textColor(0xFFFFFFFF);
    }

    public ModernButton textColor(int color) {
        this.textColor = color;
        return this;
    }

    public ModernButton fontSize(int size) {
        this.fontSize = size;
        return this;
    }

    public ModernButton iconThickness(float thickness) {
        this.iconThickness = thickness;
        return this;
    }

    public ModernButton cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    /**
     * Marks this button as carrying its own click sound. Since the
     * universal Tick click (v1.7.0) every mod button plays the Tick
     * instead of the vanilla UI click, so this flag only documents the
     * intent - the vanilla click is already silent for every button.
     */
    public ModernButton suppressVanillaClick() {
        this.suppressVanillaClick = true;
        return this;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.pressTime = System.currentTimeMillis();
        if (this.onPress != null) {
            this.onPress.onPress(this);
        }
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on every button (v1.7.0)
        UiSounds.playClick();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.hoverAmount = Mth.lerp(0.35F, this.hoverAmount, this.isHovered() ? 1.0F : 0.0F);
        boolean pressed = System.currentTimeMillis() - this.pressTime < 150L;
        int background = pressed ? this.backgroundPressed : blend(this.backgroundColor, this.backgroundHover, this.hoverAmount);
        if (!this.active) {
            background = blend(background & 0x00FFFFFF | 0xFF000000, 0xFF171A20, 0.6F);
        }
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(), this.cornerRadius, background);

        String text = this.getMessage().getString();
        ModernFont font = ModernFont.get();
        float scaledFontSize = ModernTheme.fs(this.fontSize);
        float textWidth = text.isEmpty() ? 0.0F : font.width(text, scaledFontSize);
        float iconSize = scaledFontSize + 2.0F;
        boolean hasIcon = this.icon != null || this.itemIcon != null;
        float spacing = text.isEmpty() || !hasIcon ? 0.0F : 7.0F * ModernTheme.scale();
        float totalWidth = textWidth + (hasIcon ? iconSize + spacing : 0.0F);
        float centerX = getX() + getWidth() * 0.5F;
        float cursorX = centerX - totalWidth * 0.5F;
        float baseline = getY() + getHeight() * 0.5F + font.ascent(scaledFontSize) * 0.5F;
        int color = this.active ? this.textColor : (this.textColor & 0x60FFFFFF);
        if (this.icon != null) {
            Icons.draw(graphics, this.icon, cursorX + iconSize * 0.5F,
                    getY() + getHeight() * 0.5F, iconSize, color, this.iconThickness * ModernTheme.scale());
            cursorX += iconSize + spacing;
        } else if (this.itemIcon != null) {
            // The item sprite is vertically centered on the text body and
            // drawn a touch larger than the letters, like a real icon
            float centerY = baseline - font.ascent(scaledFontSize) * 0.5F;
            ItemIcons.draw(graphics, this.itemIcon, cursorX, centerY - iconSize * 0.5F,
                    iconSize, !this.active, true);
            cursorX += iconSize + spacing;
        }
        if (!text.isEmpty()) {
            font.draw(graphics, text, cursorX, baseline, scaledFontSize, color);
        }
    }

    public static int blend(int from, int to, float t) {
        if (t <= 0.0F) {
            return from;
        }
        if (t >= 1.0F) {
            return to;
        }
        int a = (int) (((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
        int r = (int) (((from >>> 16) & 0xFF) + (((to >>> 16) & 0xFF) - ((from >>> 16) & 0xFF)) * t);
        int g = (int) (((from >>> 8) & 0xFF) + (((to >>> 8) & 0xFF) - ((from >>> 8) & 0xFF)) * t);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
