package com.elitaha.eliteteams.client.widget;

import com.elitaha.eliteteams.client.gui.ClientTeamState;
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
 * One row of the JoinTeam list: the team name in its own color, a
 * public/private badge with an icon and the member count (n/max). Full
 * teams show a red "Full" badge and locked teams show a "Locked" badge;
 * both cannot be clicked.
 */
public class TeamListEntry extends AbstractWidget {
    public interface OnPress {
        void onPress(TeamListEntry entry);
    }

    private final OnPress onPress;
    private final ClientTeamState.TeamInfo team;
    private final int maxMembers;
    private float hoverAmount;

    public TeamListEntry(int x, int y, int width, int height, ClientTeamState.TeamInfo team,
                         int maxMembers, OnPress onPress) {
        super(x, y, width, height, Component.literal(team.name()));
        this.team = team;
        this.maxMembers = maxMembers;
        this.onPress = onPress;
    }

    public ClientTeamState.TeamInfo team() {
        return this.team;
    }

    public boolean full() {
        return this.team.members() >= this.maxMembers;
    }

    public boolean locked() {
        return this.team.locked();
    }

    private boolean blocked() {
        return full() || locked();
    }

    public void position(int x, int y) {
        this.setX(x);
        this.setY(y);
    }

    public boolean hovered(double mouseX, double mouseY) {
        return this.isMouseOver(mouseX, mouseY);
    }

    public void press() {
        if (this.onPress != null && !blocked()) {
            this.onPress.onPress(this);
        }
    }

    /**
     * Manual draw pass used by the join list (the screen clips and scrolls).
     */
    public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderWidget(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        press();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean full = full();
        boolean locked = locked();
        boolean hovered = this.isMouseOver(mouseX, mouseY) && !blocked();
        this.hoverAmount = Mth.lerp(0.3F, this.hoverAmount, hovered ? 1.0F : 0.0F);
        int background = ModernButton.blend(ModernTheme.CARD_BG,
                blocked() ? ModernTheme.CARD_BG : ModernTheme.CARD_BG_HOVER, this.hoverAmount);
        ModernGraphics.fillRoundRect(graphics, getX(), getY(), getWidth(), getHeight(),
                ModernTheme.RADIUS_SMALL, background);

        ModernFont font = ModernFont.get();
        float x = getX();
        float y = getY();
        float h = getHeight();
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);

        // Color chip
        ModernGraphics.fillRoundRect(graphics, x + 10.0F, y + h * 0.5F - 8.0F, 16.0F, 16.0F,
                0.0F, this.team.color());

        float textWidth = blocked() ? 140.0F : 180.0F;
        String name = truncate(this.team.name(), font, textWidth * ModernTheme.scale(), nameSize);
        font.draw(graphics, name, x + 36.0F,
                y + h * 0.5F + font.ascent(nameSize) * 0.5F - 3.0F,
                nameSize, blocked() ? blendDim(this.team.color()) : this.team.color());

        // Right side: member count + type/full/locked badge
        String members = this.team.members() + "/" + this.maxMembers;
        float membersWidth = font.width(members, smallSize);
        font.draw(graphics, members, x + getWidth() - 12.0F - membersWidth,
                y + h * 0.5F + font.ascent(smallSize) * 0.5F - 3.0F,
                smallSize, full ? ModernTheme.RED : ModernTheme.TEXT_HINT);

        String type = full ? "Full" : locked ? "Locked" : this.team.open() ? "Public" : "Private";
        Icons.Type typeIcon = full ? Icons.Type.CROSS
                : locked ? Icons.Type.LOCK
                : this.team.open() ? Icons.Type.GLOBE : Icons.Type.LOCK;
        int typeColor = full ? ModernTheme.RED
                : locked ? ModernTheme.TEXT_HINT
                : this.team.open() ? ModernTheme.GREEN : ModernTheme.TEXT_DIM;
        float typeWidth = font.width(type, smallSize);
        float badgeX = x + getWidth() - 16.0F - membersWidth - 8.0F - typeWidth - 16.0F;
        Icons.draw(graphics, typeIcon, badgeX, y + h * 0.5F - 1.5F, 11.0F * ModernTheme.scale(),
                typeColor, 1.4F * ModernTheme.scale());
        font.draw(graphics, type, badgeX + 9.0F * ModernTheme.scale(),
                y + h * 0.5F + font.ascent(smallSize) * 0.5F - 1.5F, smallSize, typeColor);
    }

    private static int blendDim(int color) {
        return (color & 0x80FFFFFF) | (color & 0xFF000000);
    }

    private static String truncate(String text, ModernFont font, float maxWidth, float size) {
        if (font.width(text, size) <= maxWidth) {
            return text;
        }
        while (text.length() > 1 && font.width(text + "...", size) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
