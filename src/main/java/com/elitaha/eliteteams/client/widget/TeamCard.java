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
 * One team card of the join list: a colored side capsule, a round monogram
 * of the team's first letter in the team color, the team name, a live
 * member bar (n / max) and a status pill (Public / Private / Full /
 * Locked). Hovering an open team lifts the card two pixels, warms its
 * surface with the team color and slides in a "Join" or "Request" hint
 * so the player knows what the click does before doing it. Full and
 * locked teams stay flat, dimmed and silent.
 *
 * draw() receives the entry animation values of the screen (the fade
 * alpha and the member bar fill progress), so every card animates in
 * step with the list it belongs to.
 */
public class TeamCard extends AbstractWidget {
    public interface OnPress {
        void onPress(TeamCard card);
    }

    // Geometry (design units, scaled by the screen's dynamic scale)
    private static final float CAPSULE_WIDTH = 4.0F;
    private static final float MONOGRAM_RADIUS = 16.0F;
    private static final float BAR_WIDTH = 96.0F;
    private static final float BAR_HEIGHT = 5.0F;
    private static final float PILL_HEIGHT = 20.0F;
    private static final float LIFT = 2.0F;

    private final OnPress onPress;
    private final ClientTeamState.TeamInfo team;
    private final int maxMembers;
    private float hoverAmount;

    public TeamCard(int x, int y, int width, int height, ClientTeamState.TeamInfo team,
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
        if (this.onPress != null && !blocked() && this.active) {
            this.onPress.onPress(this);
        }
    }

    /**
     * Manual draw pass used by the join list (the screen clips and
     * scrolls the cards itself).
     *
     * @param entryAlpha  the fade-in alpha of the whole card (0..1)
     * @param barProgress the animated fill progress of the member bar
     */
    public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                     float entryAlpha, float barProgress) {
        renderWidget(graphics, mouseX, mouseY, partialTick, entryAlpha, barProgress);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        press();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderWidget(graphics, mouseX, mouseY, partialTick, 1.0F, 1.0F);
    }

    private void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                              float entryAlpha, float barProgress) {
        boolean full = full();
        boolean locked = locked();
        boolean blocked = full || locked;
        boolean hovered = this.isMouseOver(mouseX, mouseY) && !blocked && this.active;
        this.hoverAmount = Mth.lerp(0.25F, this.hoverAmount, hovered ? 1.0F : 0.0F);
        float eased = easeOut(this.hoverAmount);

        ModernFont font = ModernFont.get();
        float x = getX();
        float y = getY();
        float w = getWidth();
        float h = getHeight();
        float cy = y + h * 0.5F;
        float nameSize = ModernTheme.fs(ModernTheme.FONT_SUB);
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float scale = ModernTheme.scale();
        int color = this.team.color();
        // Blocked cards keep their identity at half strength
        float identity = blocked ? 0.5F : 1.0F;

        // The right-side status pill decides how much room the text keeps
        String pillText = full ? "Full" : locked ? "Locked" : this.team.open() ? "Public" : "Private";
        Icons.Type pillIcon = full ? Icons.Type.CROSS : Icons.Type.LOCK;
        if (!full && !locked) {
            pillIcon = this.team.open() ? Icons.Type.GLOBE : Icons.Type.LOCK;
        }
        int pillColor = full ? ModernTheme.RED
                : locked ? ModernTheme.TEXT_HINT
                : this.team.open() ? ModernTheme.GREEN : ModernTheme.TEXT_DIM;
        float pillTextWidth = font.width(pillText, smallSize);
        float pillIconSize = smallSize + 1.0F;
        float pillWidth = 10.0F * scale + pillIconSize + 5.0F * scale + pillTextWidth + 10.0F * scale;

        // The hover-revealed action hint reserves its room even at rest so
        // the name never re-truncates while the hint appears
        String hintText = blocked ? "" : this.team.open() ? "Join" : "Request";
        float hintIconSize = smallSize + 1.0F;
        float hintWidth = hintText.isEmpty() ? 0.0F
                : font.width(hintText, smallSize) + 5.0F * scale + hintIconSize;

        // Surface: the card lifts, gains a soft shadow, warms into the
        // team color and draws a matching border
        float lift = -LIFT * scale * eased;
        if (eased > 0.05F) {
            ModernGraphics.fillShadow(graphics, x, y + lift, w, h, ModernTheme.RADIUS_CARD,
                    fade(0x3C000000, 0.9F * eased), 6.0F * scale * eased, 2.5F * scale);
        }
        int resting = ModernTheme.CARD_BG;
        int hoverSurface = ModernButton.blend(ModernTheme.CARD_BG_HOVER, fade(color, 0.35F), 0.45F);
        int background = ModernButton.blend(resting, blocked ? resting : hoverSurface, eased);
        ModernGraphics.fillRoundRect(graphics, x, y + lift, w, h, ModernTheme.RADIUS_CARD,
                fade(background, entryAlpha));
        if (eased > 0.04F) {
            ModernGraphics.strokeRoundRect(graphics, x + 1.0F, y + lift + 1.0F, w - 2.0F, h - 2.0F,
                    ModernTheme.RADIUS_CARD - 1.0F, 1.2F * scale,
                    fade(color, 0.55F * eased * entryAlpha));
        }

        // The team color capsule hugging the left edge
        ModernGraphics.fillRoundRect(graphics, x + 10.0F * scale, cy - (h - 22.0F * scale) * 0.5F,
                CAPSULE_WIDTH * scale, h - 22.0F * scale, CAPSULE_WIDTH * 0.5F * scale,
                fade(color, 0.95F * identity * entryAlpha));

        // The round monogram: a tinted disc, a colored ring and the first
        // letter of the team name
        float monoCx = x + 38.0F * scale;
        float monoR = MONOGRAM_RADIUS * scale;
        ModernGraphics.fillCircle(graphics, monoCx, cy, monoR, fade(color, 0.20F * identity * entryAlpha));
        ModernGraphics.strokeRoundRect(graphics, monoCx - monoR, cy - monoR, monoR * 2.0F, monoR * 2.0F,
                monoR, 1.1F * scale, fade(color, 0.65F * identity * entryAlpha));
        String letter = this.team.name().isEmpty() ? "?"
                : String.valueOf(Character.toUpperCase(this.team.name().charAt(0)));
        font.drawCentered(graphics, letter, monoCx, cy + font.ascent(nameSize) * 0.5F,
                nameSize, fade(color, identity * entryAlpha));

        // The team name, truncated before the right-side zone
        float textX = x + 62.0F * scale;
        float nameMaxWidth = w - 62.0F * scale - 14.0F * scale - pillWidth - 14.0F * scale - hintWidth;
        String name = truncate(this.team.name(), font, Math.max(nameMaxWidth, 60.0F * scale), nameSize);
        font.draw(graphics, name, textX, y + 26.0F * scale, nameSize,
                fade(color, identity * entryAlpha));

        // The live member bar and its count
        float barX = textX;
        float barY = y + 36.0F * scale;
        float barW = BAR_WIDTH * scale;
        float barH = BAR_HEIGHT * scale;
        ModernGraphics.fillRoundRect(graphics, barX, barY, barW, barH, barH * 0.5F,
                fade(0x2EFFFFFF, entryAlpha));
        float fill = (float) Math.min(this.team.members(), this.maxMembers) / this.maxMembers;
        fill *= Mth.clamp(barProgress, 0.0F, 1.0F);
        if (fill > 0.004F) {
            ModernGraphics.fillRoundRect(graphics, barX, barY, barW * fill, barH, barH * 0.5F,
                    fade(color, 0.9F * identity * entryAlpha));
        }
        String members = this.team.members() + "/" + this.maxMembers;
        font.draw(graphics, members, barX + barW + 8.0F * scale,
                barY + barH * 0.5F + font.ascent(smallSize) * 0.5F, smallSize,
                fade(full ? ModernTheme.RED : ModernTheme.TEXT_HINT, entryAlpha));

        // The status pill
        float pillX = x + w - 14.0F * scale - pillWidth;
        float pillY = cy - PILL_HEIGHT * scale * 0.5F;
        ModernGraphics.fillRoundRect(graphics, pillX, pillY, pillWidth, PILL_HEIGHT * scale,
                PILL_HEIGHT * scale * 0.5F, fade(pillColor, 0.15F * entryAlpha));
        Icons.draw(graphics, pillIcon, pillX + 10.0F * scale + pillIconSize * 0.5F, cy,
                pillIconSize, fade(pillColor, entryAlpha), 1.4F * scale);
        font.draw(graphics, pillText, pillX + 10.0F * scale + pillIconSize + 5.0F * scale,
                cy + font.ascent(smallSize) * 0.5F, smallSize, fade(pillColor, entryAlpha));

        // The action hint sliding in next to the pill while hovered
        if (!hintText.isEmpty() && eased > 0.03F) {
            int hintColor = this.team.open() ? ModernTheme.ACCENT_SKY
                    : ModernButton.blend(ModernTheme.ACCENT_SKY, ModernTheme.TEXT_DIM, 0.35F);
            float shift = (1.0F - eased) * 6.0F * scale;
            float textWidth = font.width(hintText, smallSize);
            float hintTextX = pillX - 12.0F * scale - hintWidth + shift;
            font.draw(graphics, hintText, hintTextX, cy + font.ascent(smallSize) * 0.5F,
                    smallSize, fade(hintColor, eased * entryAlpha));
            Icons.draw(graphics, Icons.Type.ARROW_RIGHT,
                    hintTextX + textWidth + 5.0F * scale + hintIconSize * 0.5F, cy,
                    hintIconSize, fade(hintColor, eased * entryAlpha), 1.5F * scale);
        }
    }

    private static float easeOut(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    /**
     * Multiplies the alpha channel of a color (entry fades, tints).
     */
    private static int fade(int color, float alpha) {
        int a = Math.round(((color >>> 24) & 0xFF) * Mth.clamp(alpha, 0.0F, 1.0F));
        return (a << 24) | (color & 0x00FFFFFF);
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
