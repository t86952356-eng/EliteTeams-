package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * A modern text field drawn by the smooth EliteTeams renderer. Supports
 * typing, caret movement, backspace/delete, copy and paste, and click to
 * place the caret. Smooth modern font is used for the content.
 */
public class ModernEditBox extends AbstractWidget {
    private String value = "";
    private String hint = "";
    private int cursor;
    private int maxLength = 32;
    private Runnable onChange;

    public ModernEditBox(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    public ModernEditBox hint(String hint) {
        this.hint = hint;
        return this;
    }

    public ModernEditBox maxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    public ModernEditBox onChange(Runnable onChange) {
        this.onChange = onChange;
        return this;
    }

    public String value() {
        return this.value;
    }

    public void setValue(String value) {
        String safe = sanitize(value);
        if (safe.length() > this.maxLength) {
            safe = safe.substring(0, this.maxLength);
        }
        this.value = safe;
        this.cursor = Math.min(this.cursor, this.value.length());
        notifyChange();
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        if (!this.isFocused() || !this.active) {
            return false;
        }
        if (character >= 32 && character != 127) {
            if (this.value.length() < this.maxLength) {
                this.value = this.value.substring(0, this.cursor) + character
                        + this.value.substring(this.cursor);
                this.cursor++;
                notifyChange();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.isFocused() || !this.active) {
            return false;
        }
        switch (keyCode) {
            case 259 -> { // BACKSPACE
                if (this.cursor > 0) {
                    this.value = this.value.substring(0, this.cursor - 1)
                            + this.value.substring(this.cursor);
                    this.cursor--;
                    notifyChange();
                }
                return true;
            }
            case 261 -> { // DELETE
                if (this.cursor < this.value.length()) {
                    this.value = this.value.substring(0, this.cursor)
                            + this.value.substring(this.cursor + 1);
                    notifyChange();
                }
                return true;
            }
            case 262 -> { // RIGHT
                this.cursor = Math.min(this.value.length(), this.cursor + 1);
                return true;
            }
            case 263 -> { // LEFT
                this.cursor = Math.max(0, this.cursor - 1);
                return true;
            }
            case 258 -> { // TAB out
                return false;
            }
            case 264 -> { // DOWN
                this.cursor = this.value.length();
                return true;
            }
            case 265 -> { // UP
                this.cursor = 0;
                return true;
            }
            case 268 -> { // HOME
                this.cursor = 0;
                return true;
            }
            case 269 -> { // END
                this.cursor = this.value.length();
                return true;
            }
            default -> {
                if (keyCode == 47 && ScreenKeys.isControl(modifiers)) { // V
                    try {
                        String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard();
                        insertAtCursor(sanitize(clipboard));
                    } catch (Exception ignored) {
                    }
                    return true;
                }
                if (keyCode == 46 && ScreenKeys.isControl(modifiers)) { // C
                    try {
                        Minecraft.getInstance().keyboardHandler.setClipboard(this.value);
                    } catch (Exception ignored) {
                    }
                    return true;
                }
                return false;
            }
        }
    }

    private void insertAtCursor(String text) {
        int room = this.maxLength - this.value.length();
        if (room <= 0 || text.isEmpty()) {
            return;
        }
        if (text.length() > room) {
            text = text.substring(0, room);
        }
        this.value = this.value.substring(0, this.cursor) + text
                + this.value.substring(this.cursor);
        this.cursor += text.length();
        notifyChange();
    }

    private static String sanitize(String text) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character >= 32 && character != 127) {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    private void notifyChange() {
        if (this.onChange != null) {
            this.onChange.run();
        }
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.setFocused(true);
        double relative = mouseX - (getX() + 10);
        ModernFont font = ModernFont.get();
        int best = this.value.length();
        float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i <= this.value.length(); i++) {
            float width = font.width(this.value.substring(0, i), ModernTheme.FONT_TEXT);
            float distance = Math.abs(width - (float) relative);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = i;
            }
        }
        this.cursor = best;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        int background = this.isHovered() || this.isFocused() ? ModernTheme.INPUT_BG : 0xE61A1D24;
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(),
                ModernTheme.RADIUS_FIELD, background);
        float stroke = this.isFocused() ? 1.2F : 1.0F;
        int strokeColor = this.isFocused() ? ModernTheme.STROKE_FOCUS : ModernTheme.STROKE;
        ModernGraphics.strokeRoundRect(graphics, getX() + 0.5F, getY() + 0.5F,
                getWidth() - 1.0F, getHeight() - 1.0F,
                ModernTheme.RADIUS_FIELD - 0.5F, stroke, strokeColor);

        float baseline = getY() + getHeight() * 0.5F + font.ascent(ModernTheme.FONT_TEXT) * 0.5F;
        if (this.value.isEmpty()) {
            if (!this.hint.isEmpty()) {
                font.draw(graphics, this.hint, getX() + 10.0F, baseline,
                        ModernTheme.FONT_TEXT, ModernTheme.TEXT_HINT);
            }
            return;
        }
        // Keep the caret visible when text is longer than the field.
        float available = getWidth() - 20.0F;
        String beforeCursor = this.value.substring(0, this.cursor);
        float caretOffset = font.width(beforeCursor, ModernTheme.FONT_TEXT);
        float scroll = 0.0F;
        float textWidth = font.width(this.value, ModernTheme.FONT_TEXT);
        if (textWidth > available) {
            scroll = Math.max(0.0F, caretOffset - available + 4.0F);
            scroll = Math.min(scroll, Math.max(0.0F, textWidth - available));
        }
        float textX = getX() + 10.0F - scroll;
        font.draw(graphics, this.value, textX, baseline, ModernTheme.FONT_TEXT, ModernTheme.TEXT);
        if (this.isFocused()) {
            boolean blink = (System.currentTimeMillis() / 500L) % 2L == 0L;
            if (blink) {
                ModernGraphics.fillLine(graphics, textX + caretOffset, getY() + 7.0F,
                        textX + caretOffset, getY() + getHeight() - 7.0F, 1.6F, ModernTheme.ACCENT);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (this.clicked(mouseX, mouseY) && button == 0) {
            this.onClick(mouseX, mouseY);
            return true;
        }
        return false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    /**
     * Small helper for cross-version control key detection.
     */
    private static final class ScreenKeys {
        static boolean isControl(int modifiers) {
            return (modifiers & 2) != 0; // GLFW_MOD_CONTROL
        }
    }
}
