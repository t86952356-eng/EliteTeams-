package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.ClientTeamState;
import com.elitaha.eliteteams.client.gui.FaceRenderer;
import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.UUID;

/**
 * One compact button of the members sidebar navigation bar: a rounded
 * tile with a player face (own profile), a line icon or a real vanilla
 * Minecraft item sprite above a small caption ("Profile", "Settings",
 * "Invite"). Inactive buttons are greyed out.
 */
public class NavButton extends AbstractWidget {
    public interface OnPress {
        void onPress(NavButton button);
    }

    private final OnPress onPress;
    private final Icons.Type icon;
    private final net.minecraft.resources.ResourceLocation itemIcon;
    private final boolean face;
    private float hoverAmount;
    // The visual style of the navigation bar; the chat screen overrides
    // it from the active chat theme, everything else keeps the defaults
    private int background = ModernTheme.BUTTON_BG;
    private int backgroundHover = ModernTheme.BUTTON_BG_HOVER;
    private int backgroundDisabled = 0xFF20232B;
    private int captionColor = ModernTheme.TEXT_DIM;
    private int captionDimColor = ModernTheme.TEXT_HINT;
    private float cornerRadius = ModernTheme.RADIUS_BUTTON;
    // Nav buttons that open a menu with their own sound skip the vanilla
    // UI click so the two never stack
    private boolean suppressVanillaClick;

    public NavButton(int x, int y, int width, int height, Icons.Type icon, String caption, OnPress onPress) {
        this(x, y, width, height, icon, null, caption, false, onPress);
    }

    /**
     * A nav button showing a real vanilla item sprite instead of a
     * line icon (for example the glow ink sac or the book and quill).
     */
    public NavButton(int x, int y, int width, int height,
                     net.minecraft.resources.ResourceLocation itemIcon, String caption, OnPress onPress) {
        this(x, y, width, height, null, itemIcon, caption, false, onPress);
    }

    private NavButton(int x, int y, int width, int height, Icons.Type icon,
                      net.minecraft.resources.ResourceLocation itemIcon,
                      String caption, boolean face, OnPress onPress) {
        super(x, y, width, height, Component.literal(caption));
        this.icon = icon;
        this.itemIcon = itemIcon;
        this.face = face;
        this.onPress = onPress;
    }

    /**
     * A nav button showing the local player's own skin face.
     */
    public static NavButton profileButton(int x, int y, int width, int height, OnPress onPress) {
        return new NavButton(x, y, width, height, Icons.Type.PERSON, null, "Profile", true, onPress);
    }

    /**
     * Applies a custom visual style (the chat theme of the team screen).
     */
    public NavButton style(int background, int backgroundHover, int backgroundDisabled,
                           int captionColor, int captionDimColor, float cornerRadius) {
        this.background = background;
        this.backgroundHover = backgroundHover;
        this.backgroundDisabled = backgroundDisabled;
        this.captionColor = captionColor;
        this.captionDimColor = captionDimColor;
        this.cornerRadius = cornerRadius;
        return this;
    }

    /**
     * Marks this button as carrying its own click sound: the vanilla UI
     * button click stays silent for it (the custom sound plays instead
     * through the onPress handler).
     */
    public NavButton suppressVanillaClick() {
        this.suppressVanillaClick = true;
        return this;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.onPress != null) {
            this.onPress.onPress(this);
        }
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        // The universal Tick click of the mod replaces the plain
        // Minecraft UI click on every button (v1.7.0)
        com.elitaha.eliteteams.client.gui.UiSounds.playClick();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.hoverAmount = Mth.lerp(0.3F, this.hoverAmount, this.isHovered() ? 1.0F : 0.0F);
        int background = this.active
                ? ModernButton.blend(this.background, this.backgroundHover, this.hoverAmount)
                : this.backgroundDisabled;
        // Inactive buttons are simply dark and dimmed - no outline frame
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(),
                this.cornerRadius, background);

        float w = getWidth();
        float h = getHeight();
        float centerY = getY() + h * 0.44F;
        int iconColor = this.active
                ? this.captionColor : (this.captionColor & 0x60FFFFFF);
        float iconSize = Math.min(h * 0.42F, 15.0F * ModernTheme.scale());

        if (this.face) {
            float faceSize = Math.min(h * 0.46F, 17.0F * ModernTheme.scale());
            Minecraft minecraft = Minecraft.getInstance();
            UUID selfId = minecraft.player != null ? minecraft.player.getUUID() : null;
            String selfName = minecraft.player != null
                    ? minecraft.player.getGameProfile().getName() : "?";
            if (selfId != null) {
                FaceRenderer.drawFace(graphics, selfId, selfName,
                        getX() + w * 0.5F - faceSize * 0.5F, centerY - faceSize * 0.5F,
                        faceSize, ClientTeamState.teamColor);
            }
        } else if (this.itemIcon != null) {
            float itemSize = Math.min(h * 0.42F, 15.0F * ModernTheme.scale());
            ItemIcons.draw(graphics, this.itemIcon,
                    getX() + w * 0.5F - itemSize * 0.5F, centerY - itemSize * 0.5F,
                    itemSize, !this.active);
        } else if (this.icon != null) {
            Icons.draw(graphics, this.icon, getX() + w * 0.5F, centerY, iconSize,
                    iconColor, 1.6F * ModernTheme.scale());
        }

        ModernFont font = ModernFont.get();
        float captionSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        font.drawCentered(graphics, this.getMessage().getString(),
                getX() + w * 0.5F,
                getY() + h * 0.78F + font.ascent(captionSize) * 0.55F,
                captionSize, this.active ? this.captionColor : this.captionDimColor);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
