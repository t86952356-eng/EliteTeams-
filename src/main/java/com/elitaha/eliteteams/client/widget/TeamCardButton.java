package com.elitaha.eliteteams.client.widget;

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
 * A large action card for the main EliteTeams menu: a smooth panel with a
 * circular icon badge, a big title and a short description line.
 */
public class TeamCardButton extends AbstractWidget {
    public interface OnPress {
        void onPress(TeamCardButton button);
    }

    private final OnPress onPress;
    private final Icons.Type icon;
    private final String title;
    private final String subtitle;
    private final int accent;
    private float hoverAmount;

    public TeamCardButton(int x, int y, int width, int height, Icons.Type icon,
                          String title, String subtitle, int accent, OnPress onPress) {
        super(x, y, width, height, Component.literal(title));
        this.icon = icon;
        this.title = title;
        this.subtitle = subtitle;
        this.accent = accent;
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
        this.hoverAmount = Mth.lerp(0.25F, this.hoverAmount, this.isHovered() ? 1.0F : 0.0F);
        int background = ModernButton.blend(ModernTheme.CARD_BG, ModernTheme.CARD_BG_HOVER, this.hoverAmount);
        float lift = this.hoverAmount * 1.5F;
        float x = getX();
        float y = getY() - lift;
        float w = getWidth();
        float h = getHeight();
        ModernGraphics.fillRoundRect(graphics, x, y, w, h, ModernTheme.RADIUS_CARD, background);
        ModernGraphics.strokeRoundRect(graphics, x + 1.0F, y + 1.0F, w - 2.0F, h - 2.0F,
                ModernTheme.RADIUS_CARD - 1.0F, 1.0F,
                ModernButton.blend(ModernTheme.STROKE, this.accent & 0x60FFFFFF | (this.accent & 0xFF000000),
                        this.hoverAmount));

        ModernFont font = ModernFont.get();
        float cx = x + w * 0.5F;
        float circleY = y + 44.0F;
        int badge = ModernButton.blend((this.accent & 0xFF000000) | 0x00242730,
                this.accent & 0x30FFFFFF | (this.accent & 0xFF000000), this.hoverAmount * 0.6F);
        ModernGraphics.fillCircle(graphics, cx, circleY, 22.0F, badge);
        Icons.draw(graphics, this.icon, cx, circleY, 22.0F, this.accent, 2.2F);

        font.drawCentered(graphics, this.title, cx, y + 82.0F, ModernTheme.FONT_BIG, ModernTheme.TEXT);
        font.drawCentered(graphics, this.subtitle, cx, y + 104.0F,
                ModernTheme.FONT_SMALL, ModernTheme.TEXT_DIM);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
