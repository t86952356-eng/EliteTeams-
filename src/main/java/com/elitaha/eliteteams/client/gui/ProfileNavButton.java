package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/**
 * The Profile navigation button of the members sidebar: the player's
 * own framed square face above the "Profile" caption. Opens the (future)
 * member profile screen.
 */
public class ProfileNavButton extends AbstractWidget {
    public interface OnPress {
        void onPress(ProfileNavButton button);
    }

    private final OnPress onPress;

    public ProfileNavButton(int x, int y, int width, int height, OnPress onPress) {
        super(x, y, width, height, Component.literal("Profile"));
        this.onPress = onPress;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.onPress != null) {
            this.onPress.onPress(this);
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int background = this.isHovered() ? ModernTheme.BUTTON_BG_HOVER : ModernTheme.BUTTON_BG;
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(),
                ModernTheme.RADIUS_BUTTON, background);

        float faceSize = Math.min(getHeight() * 0.44F, 19.0F * ModernTheme.scale());
        float faceX = getX() + (getWidth() - faceSize) * 0.5F;
        float faceY = getY() + getHeight() * 0.16F;
        UUID selfId = Minecraft.getInstance().player != null
                ? Minecraft.getInstance().player.getUUID() : null;
        String selfName = Minecraft.getInstance().player != null
                ? Minecraft.getInstance().player.getGameProfile().getName() : "?";
        if (selfId != null) {
            FaceRenderer.drawFace(graphics, selfId, selfName, faceX, faceY, faceSize,
                    ClientTeamState.teamColor);
        }

        ModernFont font = ModernFont.get();
        float captionSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        font.drawCentered(graphics, "Profile", getX() + getWidth() * 0.5F,
                faceY + faceSize + getHeight() * 0.12F + font.ascent(captionSize),
                captionSize, ModernTheme.TEXT_DIM);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
