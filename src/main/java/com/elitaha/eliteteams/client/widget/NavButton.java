package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.ClientTeamState;
import com.elitaha.eliteteams.client.gui.FaceRenderer;
import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.UUID;

/**
 * One compact button of the members sidebar navigation bar: a rounded
 * tile with a player face (own profile) or a line icon above a small
 * caption ("Profile", "Settings", "Invite"). Inactive buttons are greyed
 * out.
 */
public class NavButton extends AbstractWidget {
    public interface OnPress {
        void onPress(NavButton button);
    }

    private final OnPress onPress;
    private final Icons.Type icon;
    private final boolean face;
    private float hoverAmount;

    public NavButton(int x, int y, int width, int height, Icons.Type icon, String caption, OnPress onPress) {
        this(x, y, width, height, icon, caption, false, onPress);
    }

    private NavButton(int x, int y, int width, int height, Icons.Type icon,
                      String caption, boolean face, OnPress onPress) {
        super(x, y, width, height, Component.literal(caption));
        this.icon = icon;
        this.face = face;
        this.onPress = onPress;
    }

    /**
     * A nav button showing the local player's own skin face.
     */
    public static NavButton profileButton(int x, int y, int width, int height, OnPress onPress) {
        return new NavButton(x, y, width, height, Icons.Type.PERSON, "Profile", true, onPress);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.onPress != null) {
            this.onPress.onPress(this);
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.hoverAmount = Mth.lerp(0.3F, this.hoverAmount, this.isHovered() ? 1.0F : 0.0F);
        int background = this.active
                ? ModernButton.blend(ModernTheme.BUTTON_BG, ModernTheme.BUTTON_BG_HOVER, this.hoverAmount)
                : 0xFF20232B;
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(),
                ModernTheme.RADIUS_BUTTON, background);
        if (!this.active) {
            ModernGraphics.strokeRoundRect(graphics, getX() + 0.5F, getY() + 0.5F,
                    getWidth() - 1.0F, getHeight() - 1.0F, ModernTheme.RADIUS_BUTTON - 0.5F,
                    1.0F, ModernTheme.STROKE);
        }

        float w = getWidth();
        float h = getHeight();
        float centerY = getY() + h * 0.44F;
        int iconColor = this.active
                ? ModernTheme.TEXT_DIM : (ModernTheme.TEXT_DIM & 0x60FFFFFF);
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
        } else if (this.icon != null) {
            Icons.draw(graphics, this.icon, getX() + w * 0.5F, centerY, iconSize,
                    iconColor, 1.6F * ModernTheme.scale());
        }

        ModernFont font = ModernFont.get();
        float captionSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        font.drawCentered(graphics, this.getMessage().getString(),
                getX() + w * 0.5F,
                getY() + h * 0.78F + font.ascent(captionSize) * 0.55F,
                captionSize, this.active ? ModernTheme.TEXT_DIM : ModernTheme.TEXT_HINT);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
