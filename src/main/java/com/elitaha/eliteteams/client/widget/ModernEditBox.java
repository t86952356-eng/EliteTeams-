package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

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
    // Corner radius of the field (the team chat message box uses sharp
    // corners: 0) and the optional vanilla item sprite drawn before the
    // hint text (the paper of "Type a message...").
    private float cornerRadius = ModernTheme.RADIUS_FIELD;
    private ResourceLocation hintItem;
    // Optional message-box styling: a fixed surface color plus a frame
    // that lights up in the active color only while the user is actually
    // writing (focused with content) and rests in the idle color
    // otherwise - after sending, when the box is empty again
    private int chatBackground;
    private int chatIdleStroke;
    private int chatActiveStroke;
    // The frame and caret color while the field is focused (the search
    // box of the join list uses the sky accent of that screen instead
    // of the global orange)
    private int focusColor = ModernTheme.STROKE_FOCUS;

    public ModernEditBox(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    public ModernEditBox hint(String hint) {
        this.hint = hint;
        return this;
    }

    public ModernEditBox cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    public ModernEditBox hintItem(ResourceLocation item) {
        this.hintItem = item;
        return this;
    }

    /**
     * The team chat message box style: a constant surface color and a
     * frame that is active (orange) only while writing and idle (gray)
     * when the box is untouched or empty after sending a message.
     */
    public ModernEditBox chatStyle(int background, int idleStroke, int activeStroke) {
        this.chatBackground = background;
        this.chatIdleStroke = idleStroke;
        this.chatActiveStroke = activeStroke;
        return this;
    }

    public ModernEditBox maxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    public ModernEditBox focusColor(int color) {
        this.focusColor = color;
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
        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        int best = this.value.length();
        float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i <= this.value.length(); i++) {
            float width = font.width(this.value.substring(0, i), fontSize);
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
        boolean chatStyled = this.chatActiveStroke != 0;
        // "Writing" = the box is clicked and carries text: the frame is
        // active only in that state, so it turns gray again the moment a
        // message is sent (the box clears) or the box loses focus
        boolean writing = chatStyled && this.isFocused() && !this.value.isEmpty();
        int background = chatStyled ? this.chatBackground
                : this.isHovered() || this.isFocused() ? ModernTheme.INPUT_BG : 0xE61A1D24;
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(),
                this.cornerRadius, background);
        float stroke = writing ? 1.2F : 1.0F;
        int strokeColor;
        if (chatStyled) {
            strokeColor = writing ? this.chatActiveStroke : this.chatIdleStroke;
        } else {
            strokeColor = this.isFocused() ? this.focusColor : ModernTheme.STROKE;
        }
        ModernGraphics.strokeRoundRect(graphics, getX() + 0.5F, getY() + 0.5F,
                getWidth() - 1.0F, getHeight() - 1.0F,
                Math.max(this.cornerRadius - 0.5F, 0.0F), stroke, strokeColor);

        float fontSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float baseline = getY() + getHeight() * 0.5F + font.ascent(fontSize) * 0.5F;
        if (this.value.isEmpty()) {
            if (!this.hint.isEmpty()) {
                // The optional item sprite (the paper) sits before the
                // transparent hint text, slightly enlarged and close to
                // the field's left edge; the hint text keeps the same
                // gap to it and moves along with it. Both are drawn
                // bottom-aligned on the text baseline.
                float textX = getX() + 6.0F;
                if (this.hintItem != null) {
                    float itemSize = fontSize * 1.15F;
                    ItemIcons.draw(graphics, this.hintItem, textX, baseline - itemSize,
                            itemSize, false, true);
                    textX += itemSize + 5.0F * ModernTheme.scale();
                }
                font.draw(graphics, this.hint, textX, baseline,
                        fontSize, ModernTheme.TEXT_HINT);
            }
            return;
        }
        // Clip the text to the field and keep the caret visible: long
        // content scrolls horizontally instead of drawing outside.
        float available = getWidth() - 20.0F;
        String beforeCursor = this.value.substring(0, this.cursor);
        float caretOffset = font.width(beforeCursor, fontSize);
        float textWidth = font.width(this.value, fontSize);
        float scroll = 0.0F;
        if (textWidth > available) {
            scroll = Math.clamp(caretOffset - available * 0.7F, 0.0F, textWidth - available);
        }
        float textX = getX() + 10.0F - scroll;
        graphics.enableScissor(getX() + 2, getY() + 2, getX() + getWidth() - 2, getY() + getHeight() - 2);
        font.draw(graphics, this.value, textX, baseline, fontSize, ModernTheme.TEXT);
        if (this.isFocused()) {
            boolean blink = (System.currentTimeMillis() / 500L) % 2L == 0L;
            if (blink) {
                // The caret follows the chat style's active color when the
                // field is styled (the team chat message box), so it stays
                // in the design's accent tone instead of the global one
                int caretColor = chatStyled ? this.chatActiveStroke : this.focusColor;
                ModernGraphics.fillLine(graphics, textX + caretOffset, getY() + 7.0F,
                        textX + caretOffset, getY() + getHeight() - 7.0F, 1.6F, caretColor);
            }
        }
        graphics.disableScissor();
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
