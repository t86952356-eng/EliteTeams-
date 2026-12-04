package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.PixelButton;
import com.elitaha.eliteteams.client.widget.PixelToggleButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.team.MemberRole;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The complete classic-Minecraft rebuild of the member permissions
 * panel: the Vanilla pixel design of the floating menu above the
 * still-visible team chat. Every interaction stays exactly the shared
 * one - the fade-in, the rank drawer, the immediate server saves, the
 * permission gates - only the drawing pipeline is replaced.
 *
 * The panel is a stone window with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the title; under the
 * member name the rank row is a sunken stone field with the pixel
 * chevron, the switches are the pixel toggles, the rank drawer is a
 * beveled stone list, and the Close button is a stone pixel button
 * with the oak door.
 */
public class VanillaMemberPermissionsScreen extends MemberPermissionsScreen {
    // The wood header bar of the dialog
    private static final float HEADER_H = 22.0F;

    // The pixel switches of this rebuild (the parent's sendPermissions
    // and selectRank are overridden to read this list instead)
    private final List<PixelToggleButton> pixelToggles = new ArrayList<>();
    private PixelToggleButton pixelIconToggle;

    // The rank row and the drawer rows of this rebuild
    private float[] vanillaRankRowRect;
    private final List<VanillaRankRow> vanillaRankRows = new ArrayList<>();

    private record VanillaRankRow(TeamRank rank, boolean enabled, boolean current,
                                  float x, float y, float w, float h) {
    }

    public VanillaMemberPermissionsScreen(TeamChatScreen parent, java.util.UUID memberId) {
        super(parent, memberId);
    }

    @Override
    protected void layout() {
        this.pixelToggles.clear();
        ClientTeamState.Member member = member();
        MemberRole role = roleOf(member);

        // The rank item switch: whether the member's rank item icon
        // shows next to their rank name (saved to the server at once)
        this.pixelIconToggle = new PixelToggleButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + ui(ICON_TOGGLE_Y)),
                Math.round(this.panelWidth - ui(48.0F)), Math.round(ui(TOGGLE_H)),
                member == null || member.showIcon(),
                (button, value) -> sendRankIcon(value));
        this.pixelIconToggle.label("Show rank item");
        this.pixelIconToggle.active = member != null;
        this.addRenderableWidget(this.pixelIconToggle);

        boolean[] values = {
                role.blockMessages(), role.kick(), role.mute(),
                role.settings(), role.accept(), role.invite()
        };
        for (int i = 0; i < TOGGLE_LABELS.length; i++) {
            int index = i;
            PixelToggleButton toggle = new PixelToggleButton(
                    Math.round(this.panelX + ui(24.0F)),
                    Math.round(this.panelY + ui(TOGGLE_Y + TOGGLE_STEP * i)),
                    Math.round(this.panelWidth - ui(48.0F)), Math.round(ui(TOGGLE_H)),
                    values[i],
                    (button, value) -> sendPermissions(index, value));
            toggle.label(TOGGLE_LABELS[i]);
            toggle.active = member != null;
            this.pixelToggles.add(toggle);
            this.addRenderableWidget(toggle);
        }

        // The Close button sits near the panel's bottom edge and carries
        // the oak door item as its icon
        this.addRenderableWidget(new PixelButton(
                Math.round(this.panelX + (this.panelWidth - ui(140.0F)) * 0.5F),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(140.0F)), Math.round(ui(28.0F)),
                Component.literal("Close"), button -> close())
                .itemIcon(ItemIcons.OAK_DOOR));
    }

    /**
     * The pixel rebuild sends the permission bitmask of ITS switches
     * (the parent's list stays empty because its layout never runs).
     */
    @Override
    protected void sendPermissions(int changedIndex, boolean value) {
        int mask = 0;
        for (int i = 0; i < this.pixelToggles.size(); i++) {
            boolean on = i == changedIndex ? value : this.pixelToggles.get(i).value();
            if (on) {
                mask |= 1 << i;
            }
        }
        PacketDistributor.sendToServer(TeamActionPayload.setPerms(this.memberId, mask));
    }

    /**
     * The pixel rebuild resets its own switches when a rank changes.
     */
    @Override
    protected void selectRank(TeamRank rank) {
        PacketDistributor.sendToServer(TeamActionPayload.setRank(this.memberId, rank.ordinal()));
        MemberRole defaults = MemberRole.of(rank);
        boolean[] values = {
                defaults.blockMessages(), defaults.kick(), defaults.mute(),
                defaults.settings(), defaults.accept(), defaults.invite()
        };
        for (int i = 0; i < this.pixelToggles.size(); i++) {
            this.pixelToggles.get(i).setValue(values[i]);
        }
        // A rank change resets the rank item to the rank's default: on
        if (this.pixelIconToggle != null) {
            this.pixelIconToggle.setValue(true);
        }
        this.rankDrawerOpen = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // While the rank drawer is open it consumes every click: a
            // click on a row selects the rank, anything else closes it
            if (this.rankDrawerOpen) {
                for (VanillaRankRow row : this.vanillaRankRows) {
                    if (mouseX >= row.x() && mouseX <= row.x() + row.w()
                            && mouseY >= row.y() && mouseY <= row.y() + row.h()) {
                        if (row.enabled()) {
                            UiSounds.playClick();
                            selectRank(row.rank());
                        }
                        return true;
                    }
                }
                this.rankDrawerOpen = false;
                return true;
            }
            // The rank row opens the drawer
            if (this.vanillaRankRowRect != null
                    && mouseX >= this.vanillaRankRowRect[0]
                    && mouseX <= this.vanillaRankRowRect[0] + this.vanillaRankRowRect[2]
                    && mouseY >= this.vanillaRankRowRect[1]
                    && mouseY <= this.vanillaRankRowRect[1] + this.vanillaRankRowRect[3]) {
                UiSounds.playClick();
                this.rankDrawerOpen = true;
                return true;
            }
        }
        // The parent handler finds the parent's own rects null and empty
        // (this rebuild draws its own), so it safely routes to the widgets
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * The full pixel pipeline: the chat behind (with its own scale), the
     * vanilla blur, the raised z level, the night dim, the stone panel
     * with the wood header, the content, the switches and the rank
     * drawer above them.
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.openAmount = Mth.lerp(0.3F, this.openAmount, 1.0F);
        float alpha = Mth.clamp(this.openAmount, 0.0F, 1.0F);
        if (alpha < 0.02F) {
            return;
        }

        // The team chat stays visible behind the dim
        if (this.parent != null) {
            ModernTheme.setScale(this.parent.uiScale);
            this.parent.render(graphics, mouseX, mouseY, partialTick);
            ModernTheme.setScale(this.uiScale);
        }
        // Vanilla layered menu blur: the chat behind the dialog softens
        // exactly like screens stacked over the pause menu in vanilla
        if (this.minecraft != null && this.minecraft.level != null) {
            renderBlurredBackground(partialTick);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        int dimAlpha = Math.round(0x66 * alpha) & 0xFF;
        if (dimAlpha > 1) {
            graphics.fill(0, 0, this.width, this.height, dimAlpha << 24);
        }

        // The stone window with the wood header
        VanillaStyle.fill(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, fade(VanillaStyle.PANEL, alpha));
        VanillaStyle.pixelBorder(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, fade(VanillaStyle.BORDER, alpha));
        VanillaStyle.bevel(graphics, this.panelX + 1, this.panelY + 1,
                this.panelWidth - 2, this.panelHeight - 2,
                fade(VanillaStyle.BEVEL_LIGHT, alpha), fade(VanillaStyle.BEVEL_DARK, alpha));
        float headerX = this.panelX + ui(2.0F);
        float headerW = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, headerX, this.panelY + ui(2.0F), headerW, ui(HEADER_H));
        ModernFont font = ModernFont.get();
        float titleSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        String title = "Permissions";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, titleSize)) * 0.5F,
                this.panelY + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(titleSize) * 0.5F,
                titleSize, fade(VanillaStyle.GOLD_BRIGHT, alpha));

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        // The rank drawer paints above the switches it covers
        if (this.rankDrawerOpen) {
            drawVanillaRankDrawer(graphics, font, mouseX, mouseY, alpha);
        }
        graphics.pose().popPose();
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float alpha = Mth.clamp(this.openAmount, 0.0F, 1.0F);
        ModernFont font = ModernFont.get();
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        ClientTeamState.Member member = member();
        float centerX = this.panelX + this.panelWidth * 0.5F;

        // The member this panel edits, centered under the wood header
        font.drawWithShadow(graphics, member == null ? "?" : member.name(),
                centerX - font.width(member == null ? "?" : member.name(), sub) * 0.5F,
                this.panelY + ui(34.0F) + font.ascent(sub) * 0.5F, sub,
                fade(VanillaStyle.WHITE, alpha));

        if (member == null) {
            font.drawWithShadow(graphics, "This member left the team.",
                    centerX - font.width("This member left the team.", small) * 0.5F,
                    this.panelY + this.panelHeight * 0.5F, small,
                    fade(VanillaStyle.GRAY_DIM, alpha));
            this.vanillaRankRowRect = null;
            return;
        }

        // The rank row: a sunken stone field carrying the label, the
        // member's rank (with its item) and the pixel chevron
        TeamRank rank = member.rank();
        boolean showIcon = member.showIcon();
        float rowX = this.panelX + ui(24.0F);
        float rowY = this.panelY + ui(RANK_ROW_Y);
        float rowW = this.panelWidth - ui(48.0F);
        float rowH = ui(RANK_ROW_H);
        boolean rowHover = this.rankDrawerOpen || (mouseX >= rowX && mouseX <= rowX + rowW
                && mouseY >= rowY && mouseY <= rowY + rowH);
        VanillaStyle.fill(graphics, rowX, rowY, rowW, rowH,
                fade(rowHover ? VanillaStyle.INNER_2 : VanillaStyle.INNER, alpha));
        VanillaStyle.pixelBorder(graphics, rowX, rowY, rowW, rowH,
                fade(rowHover ? VanillaStyle.GOLD : VanillaStyle.BORDER, alpha));
        VanillaStyle.bevel(graphics, rowX + 1, rowY + 1, rowW - 2, rowH - 2,
                fade(VanillaStyle.BEVEL_DARK, alpha), fade(0xFF3F3F3F, alpha));
        float baseline = rowY + rowH * 0.5F + font.ascent(text) * 0.5F;
        font.drawWithShadow(graphics, "Rank", rowX + ui(12.0F), baseline, text,
                fade(VanillaStyle.GRAY, alpha));
        float rankRight = rowX + rowW - ui(12.0F);
        RankStyle.drawLabelShadow(font, graphics, rank, false,
                rankRight - RankStyle.labelWidth(font, rank, false, text, showIcon) - ui(16.0F),
                baseline, text, alpha, showIcon);
        VanillaStyle.drawChevronDown(graphics, rankRight - ui(10.0F),
                rowY + rowH * 0.5F - ui(5.0F), ui(10.0F),
                fade(this.rankDrawerOpen ? VanillaStyle.GOLD : VanillaStyle.GRAY_DIM, alpha));
        this.vanillaRankRowRect = new float[]{rowX, rowY, rowW, rowH};

        // The live preview of the member's rank item next to the rank
        // item switch label (dimmed while the switch is off)
        if (this.pixelIconToggle != null && RankStyle.icon(rank) != null) {
            float toggleY = this.panelY + ui(ICON_TOGGLE_Y);
            float toggleH = ui(TOGGLE_H);
            float labelX = rowX;
            float previewBaseline = toggleY + toggleH * 0.5F + font.ascent(text) * 0.5F;
            float labelEnd = labelX + font.width("Show rank item", text);
            RankStyle.drawIcon(graphics, rank, labelEnd + ui(6.0F), previewBaseline, text,
                    !this.pixelIconToggle.value());
        }
    }

    /**
     * The rank drawer of the pixel design: a beveled stone list below
     * the rank row - every rank in its own color with a short gray
     * description, the current rank framed in gold, the disabled ranks
     * dimmed under a flat cover. The Owner rank stays display only and
     * a Co-Owner viewer cannot hand out their own rank or higher.
     */
    private void drawVanillaRankDrawer(GuiGraphics graphics, ModernFont font,
                                       int mouseX, int mouseY, float alpha) {
        this.vanillaRankRows.clear();
        TeamRank[] ranks = TeamRank.values();
        float pad = ui(4.0F);
        float panelX = this.panelX + ui(24.0F);
        float panelW = this.panelWidth - ui(48.0F);
        float panelY = this.panelY + ui(RANK_ROW_Y + RANK_ROW_H) + ui(4.0F);
        float panelH = ui(DRAWER_ROW_H) * ranks.length + pad * 2.0F;
        float rowH = ui(DRAWER_ROW_H);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);

        ClientTeamState.Member member = member();
        TeamRank current = member == null ? TeamRank.MEMBER : member.rank();
        boolean viewerIsOwner = ClientTeamState.isOwner;

        VanillaStyle.fill(graphics, panelX, panelY, panelW, panelH,
                fade(VanillaStyle.PANEL, alpha));
        VanillaStyle.pixelBorder(graphics, panelX, panelY, panelW, panelH,
                fade(VanillaStyle.BORDER, alpha));
        VanillaStyle.bevel(graphics, panelX + 1, panelY + 1, panelW - 2, panelH - 2,
                fade(VanillaStyle.BEVEL_LIGHT, alpha), fade(VanillaStyle.BEVEL_DARK, alpha));

        float rowY = panelY + pad;
        for (TeamRank rank : ranks) {
            float[] rect = new float[]{panelX + ui(2.0F), rowY, panelW - ui(4.0F), rowH};
            // The Owner rank is display only; a Co-Owner cannot grant
            // their own rank or higher
            boolean enabled = rank != TeamRank.OWNER
                    && (viewerIsOwner || rank.power() < TeamRank.CO_OWNER.power());
            boolean currentRow = rank == current;
            boolean hover = enabled && mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                    && mouseY >= rect[1] && mouseY <= rect[1] + rect[3];
            VanillaStyle.fill(graphics, rect[0], rect[1], rect[2], rect[3],
                    fade(hover ? VanillaStyle.PLATE
                            : currentRow ? VanillaStyle.INNER_2 : VanillaStyle.INNER, alpha));
            VanillaStyle.pixelBorder(graphics, rect[0], rect[1], rect[2], rect[3],
                    fade(currentRow ? VanillaStyle.GOLD_DARK : VanillaStyle.CARD_BORDER, alpha));
            this.vanillaRankRows.add(new VanillaRankRow(rank, enabled, currentRow,
                    rect[0], rect[1], rect[2], rect[3]));
            float baseline = rowY + rowH * 0.5F + font.ascent(small) * 0.5F;
            float nameEnd = RankStyle.drawLabelShadow(font, graphics, rank, false,
                    panelX + pad + ui(6.0F), baseline, small,
                    enabled ? alpha : alpha * 0.55F, true);
            font.drawWithShadow(graphics, rankDescription(rank), nameEnd + ui(8.0F), baseline,
                    small, fade(enabled ? VanillaStyle.GRAY_DIM : 0xFF494949, alpha));
            if (!enabled) {
                // A dim cover over the disabled rank row
                VanillaStyle.fill(graphics, rect[0], rect[1], rect[2], rect[3],
                        fade(0x66141414, alpha));
            }
            rowY += rowH;
        }
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }
}
