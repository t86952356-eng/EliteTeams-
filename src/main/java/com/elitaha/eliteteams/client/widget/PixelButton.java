package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.UiSounds;
import com.elitaha.eliteteams.client.gui.VanillaStyle;
import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/**
 * A classic-Minecraft button of the vanilla pixel design: a flat stone
 * (or gold / red / green) surface with a hard one-pixel black border and
 * a raised 3D bevel that inverts while the button is pressed, exactly
 * like the bevels of the classic game interfaces. The hover swap is
 * instant (no fading, no animation) and the label carries the classic
 * one-pixel text drop shadow.
 *
 * The button can show a vanilla item sprite, the player's own square
 * pixel face or a small pixel glyph instead of / next to its label. The
 * item sprite is always drawn as a bare floating icon (never a dimmed
 * plate behind it), and a disabled button keeps exactly the frame of
 * the enabled one with muted colors, so every state of a row of these
 * buttons reads as the very same size. It reuses the shared edit box
 * conventions of the mod (ModernFont for the label, so Arabic stays
 * shaped) while everything visible stays pixel art. Buttons that play
 * their own sound effect skip the vanilla UI click so the two never
 * stack, exactly like ModernButton.
 */
public class PixelButton extends AbstractWidget {
    public interface OnPress {
        void onPress(PixelButton button);
    }

    /** The pixel glyph drawn instead of (or before) the label. */
    public enum Glyph {
        NONE,
        SEND,
        CHECK,
        CROSS
    }

    /** The color families of the design: stone is the default. */
    public enum Kind {
        STONE,
        GOLD,
        RED,
        GREEN
    }

    private final OnPress onPress;
    private Kind kind = Kind.STONE;
    private Glyph glyph = Glyph.NONE;
    private ResourceLocation itemIcon;
    private UUID faceId;
    private String faceName;
    private int fontSize = ModernTheme.FONT_TEXT;
    private boolean suppressVanillaClick;
    private long pressTime;

    public PixelButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    public PixelButton kind(Kind kind) {
        this.kind = kind;
        return this;
    }

    public PixelButton glyph(Glyph glyph) {
        this.glyph = glyph;
        return this;
    }

    /**
     * Shows a vanilla item sprite next to (or instead of) the label,
     * drawn with the crisp nearest filter to keep the pixel look.
     */
    public PixelButton itemIcon(ResourceLocation icon) {
        this.itemIcon = icon;
        return this;
    }

    /**
     * Shows the player's own square pixel face instead of an item
     * sprite (the Profile navigation button).
     */
    public PixelButton faceIcon(UUID playerId, String name) {
        this.faceId = playerId;
        this.faceName = name;
        return this;
    }

    public PixelButton fontSize(int size) {
        this.fontSize = size;
        return this;
    }

    /**
     * Marks this button as carrying its own click sound. Since the
     * universal Tick click (v1.7.0) every mod button plays the Tick
     * instead of the vanilla UI click, so this flag only documents the
     * intent - the vanilla click is already silent for every button.
     */
    public PixelButton suppressVanillaClick() {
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
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();

        int body;
        int bodyHover;
        int bodyPressed;
        int border;
        int topLeft = VanillaStyle.BEVEL_LIGHT;
        int bottomRight = VanillaStyle.BEVEL_DARK;
        int textColor = VanillaStyle.WHITE;
        switch (this.kind) {
            case GOLD -> {
                body = VanillaStyle.GOLD;
                bodyHover = 0xFFFFCB2E;
                bodyPressed = 0xFFD9A200;
                border = 0xFF3A2B00;
                topLeft = 0xFFFFD35C;
                bottomRight = 0xFF9A7500;
                textColor = VanillaStyle.TEXT_ON_GOLD;
            }
            case RED -> {
                body = 0xFFA03535;
                bodyHover = 0xFFB44747;
                bodyPressed = 0xFF8F2D22;
                border = 0xFF1A0A0A;
                topLeft = 0xFFC96A6A;
                bottomRight = 0xFF551919;
            }
            case GREEN -> {
                body = VanillaStyle.GREEN;
                bodyHover = 0xFF6BFF6B;
                bodyPressed = 0xFF3FD93F;
                border = 0xFF0F3A0F;
                topLeft = 0xFF8CFF8C;
                bottomRight = 0xFF2B7F2B;
                textColor = VanillaStyle.TEXT_ON_GREEN;
            }
            default -> {
                body = 0xFF3A3A3A;
                bodyHover = 0xFF4A4A4A;
                bodyPressed = 0xFF2E2E2E;
                border = VanillaStyle.CARD_BORDER;
            }
        }

        boolean pressed = this.active && System.currentTimeMillis() - this.pressTime < 140L;
        boolean hover = this.active && this.isHovered();
        // The disabled button keeps the EXACT frame of the enabled one -
        // same one-pixel border, same raised bevel, same body extent and
        // the same icon and label spots - so the two states always read
        // as precisely the same size; only the colors mute a touch
        int fill = !this.active ? ModernButton.blend(body, 0xFF000000, 0.28F)
                : pressed ? bodyPressed : hover ? bodyHover : body;
        int bevelTop = !this.active ? ModernButton.blend(topLeft, 0xFF000000, 0.22F)
                : pressed ? bottomRight : topLeft;
        int bevelBottom = !this.active ? ModernButton.blend(bottomRight, 0xFF000000, 0.22F)
                : pressed ? topLeft : bottomRight;

        VanillaStyle.pixelBorder(graphics, x, y, w, h, border);
        VanillaStyle.fill(graphics, x + 1, y + 1, w - 2, h - 2, fill);
        // The raised bevel inverts while pressed: the classic 3D press
        VanillaStyle.bevel(graphics, x + 1, y + 1, w - 2, h - 2, bevelTop, bevelBottom);

        ModernFont font = ModernFont.get();
        float scaledFontSize = ModernTheme.fs(this.fontSize);
        String text = this.getMessage().getString();
        float textWidth = text.isEmpty() ? 0.0F : font.width(text, scaledFontSize);
        float iconSize = Math.min(h - 6.0F, scaledFontSize + 4.0F);
        boolean hasIcon = this.glyph != Glyph.NONE || this.itemIcon != null || this.faceId != null;
        float spacing = text.isEmpty() || !hasIcon ? 0.0F : 5.0F * ModernTheme.scale();
        float totalWidth = textWidth + (hasIcon ? iconSize + spacing : 0.0F);
        float cursorX = x + (w - totalWidth) * 0.5F;
        int color = this.active ? textColor : 0xFF6A6A6A;

        if (this.glyph == Glyph.SEND) {
            VanillaStyle.drawSendArrow(graphics, cursorX, y + (h - iconSize) * 0.5F, iconSize, color);
            cursorX += iconSize + spacing;
        } else if (this.glyph == Glyph.CHECK) {
            VanillaStyle.drawCheck(graphics, cursorX, y + (h - iconSize * 0.6F) * 0.5F,
                    iconSize, color);
            cursorX += iconSize + spacing;
        } else if (this.glyph == Glyph.CROSS) {
            VanillaStyle.drawCross(graphics, cursorX, y + (h - iconSize * 0.7F) * 0.5F,
                    iconSize, color);
            cursorX += iconSize + spacing;
        } else if (this.itemIcon != null) {
            // The item sprite stays a clean floating icon in both states:
            // no dim rectangle behind it, the muted body and label carry
            // the disabled look on their own
            ItemIcons.draw(graphics, this.itemIcon, cursorX, y + (h - iconSize) * 0.5F,
                    iconSize, false, false);
            cursorX += iconSize + spacing;
        } else if (this.faceId != null) {
            VanillaStyle.drawPixelFace(graphics, this.faceId, this.faceName, cursorX,
                    y + (h - iconSize) * 0.5F, iconSize, VanillaStyle.GRAY);
            cursorX += iconSize + spacing;
        }
        if (!text.isEmpty()) {
            float baseline = y + h * 0.5F + font.ascent(scaledFontSize) * 0.5F;
            font.drawWithShadow(graphics, text, cursorX, baseline, scaledFontSize, color);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
