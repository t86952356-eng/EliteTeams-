package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ItemIcons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernToggleButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import com.elitaha.eliteteams.team.MemberRole;
import com.elitaha.eliteteams.team.TeamRank;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The member permissions panel (380 x 360 design units): a small floating
 * menu above the still-visible team chat, opened from the member drawer.
 *
 * The rank row at the top opens a drawer listing every rank in its own
 * color with a short gray description - Member, Co-Owner, Admin, Elite,
 * the cosmetic ranks, and the Owner (display only, it can never be
 * granted). Selecting a rank sends it to the server, which resets the
 * member's individual permission switches to that rank's defaults.
 *
 * Under the rank row sits the rank item switch: whether the item icon
 * of the member's rank (the nether star of the Owner, the diamond of
 * the Elite and so on) shows next to the rank name everywhere it is
 * painted. It is on by default for every rank and resets to on when
 * the rank changes.
 *
 * Under it sit the six individual permission switches: block
 * messages, allow the kick button, allow the mute button, allow the
 * team settings, allow accepting join requests and allow the invite
 * menu. They start from the selected rank's defaults and can be flipped
 * individually; every change is saved to the server immediately.
 */
public class MemberPermissionsScreen extends EliteScreen {
    private static final int WIDTH = 380;
    private static final int HEIGHT = 360;

    // The shared geometry of the two designs (design units): the
    // Vanilla rebuild reads the same constants
    protected static final float RANK_ROW_Y = 52.0F;
    protected static final float RANK_ROW_H = 32.0F;
    protected static final float ICON_TOGGLE_Y = 100.0F;
    protected static final float TOGGLE_Y = 129.0F;
    protected static final float TOGGLE_STEP = 27.0F;
    protected static final float TOGGLE_H = 24.0F;
    protected static final float DRAWER_ROW_H = 20.0F;

    protected final TeamChatScreen parent;
    protected final UUID memberId;
    protected float openAmount;

    // The rank item visibility switch
    private ModernToggleButton iconToggle;

    // The rank drawer (dropdown) state: the shared field drives the
    // open/closed flag (the Esc handler of the parent reads it), while
    // the Vanilla rebuild keeps its own row rectangles
    protected boolean rankDrawerOpen;
    private float[] rankRowRect;
    private final List<RankRow> rankRows = new ArrayList<>();

    private record RankRow(TeamRank rank, boolean enabled, boolean current,
                           float x, float y, float w, float h) {
    }

    // The permission toggles in MemberRole bitmask order (shared labels
    // with the Vanilla rebuild)
    private final List<ModernToggleButton> toggles = new ArrayList<>();
    protected static final String[] TOGGLE_LABELS = {
            "Block messages",
            "Allow kick",
            "Allow mute",
            "Team settings",
            "Accept requests",
            "Invite players"
    };

    public MemberPermissionsScreen(TeamChatScreen parent, UUID memberId) {
        super(Component.literal("Member Permissions"), WIDTH, HEIGHT);
        this.parent = parent;
        this.memberId = memberId;
    }

    @Override
    protected void init() {
        super.init();
        // Scales exactly like the team chat behind it
        if (this.parent != null) {
            applyScale(this.parent.uiScale);
        }
    }

    protected ClientTeamState.Member member() {
        return ClientTeamState.findMember(this.memberId);
    }

    @Override
    protected void layout() {
        this.toggles.clear();
        ClientTeamState.Member member = member();
        MemberRole role = roleOf(member);

        // The rank item switch: whether the member's rank item icon
        // shows next to their rank name (saved to the server at once)
        this.iconToggle = new ModernToggleButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + ui(ICON_TOGGLE_Y)),
                Math.round(this.panelWidth - ui(48.0F)), Math.round(ui(TOGGLE_H)),
                member == null || member.showIcon(),
                (button, value) -> sendRankIcon(value));
        this.iconToggle.label("Show rank item");
        this.iconToggle.active = member != null;
        this.addRenderableWidget(this.iconToggle);

        boolean[] values = {
                role.blockMessages(), role.kick(), role.mute(),
                role.settings(), role.accept(), role.invite()
        };
        for (int i = 0; i < TOGGLE_LABELS.length; i++) {
            int index = i;
            ModernToggleButton toggle = new ModernToggleButton(
                    Math.round(this.panelX + ui(24.0F)),
                    Math.round(this.panelY + ui(TOGGLE_Y + TOGGLE_STEP * i)),
                    Math.round(this.panelWidth - ui(48.0F)), Math.round(ui(TOGGLE_H)),
                    values[i],
                    (button, value) -> sendPermissions(index, value));
            toggle.label(TOGGLE_LABELS[i]);
            toggle.active = member != null;
            this.toggles.add(toggle);
            this.addRenderableWidget(toggle);
        }

        // The Close button sits near the panel's bottom edge and carries
        // the oak door item as its icon
        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + (this.panelWidth - ui(140.0F)) * 0.5F),
                Math.round(this.panelY + this.panelHeight - ui(16.0F) - ui(28.0F)),
                Math.round(ui(140.0F)), Math.round(ui(28.0F)),
                Component.literal("Close"), button -> close())
                .itemIcon(ItemIcons.OAK_DOOR));
    }

    /**
     * The target member's current role (member entry or optimistic local
     * state while the snapshot is on its way).
     */
    protected MemberRole roleOf(ClientTeamState.Member member) {
        if (member == null) {
            return MemberRole.of(TeamRank.MEMBER);
        }
        return new MemberRole(member.rank(), member.blockMessages(), member.canKick(),
                member.canMute(), member.canSettings(), member.canAccept(), member.canInvite(),
                member.showIcon());
    }

    /**
     * Sends the full permission bitmask after one switch changed.
     */
    protected void sendPermissions(int changedIndex, boolean value) {
        int mask = 0;
        for (int i = 0; i < this.toggles.size(); i++) {
            boolean on = i == changedIndex ? value : this.toggles.get(i).value();
            if (on) {
                mask |= 1 << i;
            }
        }
        PacketDistributor.sendToServer(TeamActionPayload.setPerms(this.memberId, mask));
    }

    /**
     * Sends the rank item visibility switch after it changed.
     */
    protected void sendRankIcon(boolean show) {
        PacketDistributor.sendToServer(TeamActionPayload.setRankIcon(this.memberId, show));
    }

    /**
     * Selects a new rank: it is sent to the server (which resets the
     * permission switches to the rank's defaults) and applied locally at
     * once so the switches snap to their new defaults immediately.
     */
    protected void selectRank(TeamRank rank) {
        PacketDistributor.sendToServer(TeamActionPayload.setRank(this.memberId, rank.ordinal()));
        MemberRole defaults = MemberRole.of(rank);
        boolean[] values = {
                defaults.blockMessages(), defaults.kick(), defaults.mute(),
                defaults.settings(), defaults.accept(), defaults.invite()
        };
        for (int i = 0; i < this.toggles.size(); i++) {
            this.toggles.get(i).setValue(values[i]);
        }
        // A rank change resets the rank item to the rank's default: on
        if (this.iconToggle != null) {
            this.iconToggle.setValue(true);
        }
        this.rankDrawerOpen = false;
    }

    protected void close() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void onClose() {
        if (this.rankDrawerOpen) {
            this.rankDrawerOpen = false;
            return;
        }
        close();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // While the rank drawer is open it consumes every click: a
            // click on a row selects the rank, anything else closes it
            if (this.rankDrawerOpen) {
                for (RankRow row : this.rankRows) {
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
            if (this.rankRowRect != null
                    && mouseX >= this.rankRowRect[0] && mouseX <= this.rankRowRect[0] + this.rankRowRect[2]
                    && mouseY >= this.rankRowRect[1] && mouseY <= this.rankRowRect[1] + this.rankRowRect[3]) {
                UiSounds.playClick();
                this.rankDrawerOpen = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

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
        // Raised z level: everything of this dialog (the dim, the panel,
        // the widgets) draws above the parent screen's item icons - the
        // item renderer places them at z=100, and a plain z=0 overlay
        // would fail the depth test there and let the icons of the member
        // drawer shine through the dialog
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        int dimAlpha = Math.round(0x66 * alpha) & 0xFF;
        if (dimAlpha > 1) {
            graphics.fill(0, 0, this.width, this.height, dimAlpha << 24);
        }

        // The permissions panel: a plain borderless surface - no outline
        // and no shadow, matching the member profile dialog. The Vanilla
        // rebuild of this dialog overrides this hook to draw its stone
        // and wood pixel panel instead.
        drawPanelBackground(graphics, alpha);

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        // The rank drawer paints above the switches it covers
        if (this.rankDrawerOpen) {
            drawRankDrawer(graphics, ModernFont.get(), mouseX, mouseY, alpha);
        }
        graphics.pose().popPose();
    }

    /**
     * The floating panel surface of the dialog. The Vanilla pixel
     * rebuild overrides this to draw the stone panel with its wood
     * header instead of the modern rounded fill.
     */
    protected void drawPanelBackground(GuiGraphics graphics, float alpha) {
        ModernGraphics.fillRoundRect(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, ModernTheme.RADIUS_PANEL,
                fade(ModernTheme.PANEL_BG, alpha));
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float alpha = Mth.clamp(this.openAmount, 0.0F, 1.0F);
        ModernFont font = ModernFont.get();
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        ClientTeamState.Member member = member();
        float centerX = this.panelX + this.panelWidth * 0.5F;

        font.drawCentered(graphics, (member == null ? "?" : member.name()) + " - Permissions",
                centerX, this.panelY + ui(26.0F) + font.ascent(ModernTheme.fs(ModernTheme.FONT_TITLE)),
                ModernTheme.fs(ModernTheme.FONT_TITLE), fade(ModernTheme.TEXT, alpha));

        if (member == null) {
            font.drawCentered(graphics, "This member left the team.", centerX,
                    this.panelY + this.panelHeight * 0.5F, small, fade(ModernTheme.TEXT_HINT, alpha));
            this.rankRowRect = null;
            return;
        }

        // The rank row: label + the member's rank chip (with the item
        // icon when their role shows it) + a small chevron
        TeamRank rank = member.rank();
        boolean showIcon = member.showIcon();
        float rowX = this.panelX + ui(24.0F);
        float rowY = this.panelY + ui(RANK_ROW_Y);
        float rowW = this.panelWidth - ui(48.0F);
        float rowH = ui(RANK_ROW_H);
        boolean rowHover = this.rankDrawerOpen || (mouseX >= rowX && mouseX <= rowX + rowW
                && mouseY >= rowY && mouseY <= rowY + rowH);
        ModernGraphics.fillRoundRect(graphics, rowX, rowY, rowW, rowH,
                ModernTheme.RADIUS_FIELD, fade(rowHover ? ModernTheme.INPUT_BG : 0xE61A1D24, alpha));
        ModernGraphics.strokeRoundRect(graphics, rowX + 0.5F, rowY + 0.5F, rowW - 1.0F, rowH - 1.0F,
                ModernTheme.RADIUS_FIELD - 0.5F, ui(1.0F),
                fade(rowHover ? ModernTheme.STROKE_FOCUS : ModernTheme.STROKE, alpha));
        float baseline = rowY + rowH * 0.5F + font.ascent(text) * 0.5F;
        font.draw(graphics, "Rank", rowX + ui(12.0F), baseline, text,
                fade(ModernTheme.TEXT_DIM, alpha));
        float rankRight = rowX + rowW - ui(12.0F);
        RankStyle.drawLabel(font, graphics, rank, false,
                rankRight - RankStyle.labelWidth(font, rank, false, text, showIcon) - ui(12.0F),
                baseline, text, alpha, showIcon);
        Icons.draw(graphics, Icons.Type.ARROW_DOWN, rowRightChevronX(rowX, rowW),
                rowY + rowH * 0.5F, ui(9.0F), fade(ModernTheme.TEXT_DIM, alpha), 1.5F * this.uiScale);
        this.rankRowRect = new float[]{rowX, rowY, rowW, rowH};

        // The live preview of the member's rank item next to the rank
        // item switch label (dimmed while the switch is off)
        if (this.iconToggle != null && RankStyle.icon(rank) != null) {
            float toggleY = this.panelY + ui(ICON_TOGGLE_Y);
            float toggleH = ui(TOGGLE_H);
            float labelX = rowX;
            float previewBaseline = toggleY + toggleH * 0.5F + font.ascent(text) * 0.5F;
            float labelEnd = labelX + font.width("Show rank item", text);
            RankStyle.drawIcon(graphics, rank, labelEnd + ui(6.0F), previewBaseline, text,
                    !this.iconToggle.value());
        }
    }

    private float rowRightChevronX(float rowX, float rowW) {
        return rowX + rowW - ui(10.0F);
    }

    /**
     * The rank drawer: a translucent sharp-cornered panel below the rank
     * row listing every rank in its own color with a short gray
     * description. The Owner row is display only (it can never be
     * granted), and a Co-Owner viewer cannot hand out the Co-Owner rank
     * or higher.
     */
    private void drawRankDrawer(GuiGraphics graphics, ModernFont font, int mouseX, int mouseY,
                                float alpha) {
        this.rankRows.clear();
        TeamRank[] ranks = TeamRank.values();
        float pad = ui(4.0F);
        float panelX = this.panelX + ui(24.0F);
        float panelW = this.panelWidth - ui(48.0F);
        float panelY = this.panelY + ui(RANK_ROW_Y + RANK_ROW_H) + ui(4.0F);
        float panelH = ui(DRAWER_ROW_H) * ranks.length + pad * 2.0F;
        float rowH = ui(DRAWER_ROW_H);

        ClientTeamState.Member member = member();
        TeamRank current = member == null ? TeamRank.MEMBER : member.rank();
        boolean viewerIsOwner = ClientTeamState.isOwner;
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);

        ModernGraphics.fillRoundRect(graphics, panelX, panelY, panelW, panelH, 0.0F,
                fade(0xF214161B, alpha));
        ModernGraphics.strokeRoundRect(graphics, panelX + 0.5F, panelY + 0.5F,
                panelW - 1.0F, panelH - 1.0F, 0.0F, ui(1.0F), fade(ModernTheme.STROKE, alpha));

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
            if (hover) {
                ModernGraphics.fillRoundRect(graphics, rect[0], rect[1], rect[2], rect[3],
                        ModernTheme.RADIUS_SMALL, fade(ModernTheme.BUTTON_BG, alpha));
            } else if (currentRow) {
                ModernGraphics.fillRoundRect(graphics, rect[0], rect[1], rect[2], rect[3],
                        ModernTheme.RADIUS_SMALL, fade(0x33FFFFFF, alpha));
            }
            this.rankRows.add(new RankRow(rank, enabled, currentRow,
                    rect[0], rect[1], rect[2], rect[3]));
            float baseline = rowY + rowH * 0.5F + font.ascent(small) * 0.5F;
            float nameEnd = RankStyle.drawLabel(font, graphics, rank, false,
                    panelX + pad + ui(6.0F), baseline, small, enabled ? alpha : alpha * 0.55F);
            font.draw(graphics, rankDescription(rank), nameEnd + ui(8.0F), baseline, small,
                    fade(enabled ? ModernTheme.TEXT_HINT : 0xFF49505A, alpha));
            if (!enabled) {
                // A dim cover over the disabled rank name
                ModernGraphics.fillRoundRect(graphics, rect[0], rect[1], rect[2], rect[3],
                        ModernTheme.RADIUS_SMALL, fade(0x661C1F26, alpha));
            }
            rowY += rowH;
        }
    }

    /**
     * The short gray description of a rank inside the drawer.
     */
    protected static String rankDescription(TeamRank rank) {
        return switch (rank) {
            case MEMBER -> "Standard member";
            case CO_OWNER -> "Owner rights, cannot delete the team";
            case ADMIN -> "Kick, mute and accept requests";
            case ELITE -> "Can mute members";
            case OWNER -> "The team owner (fixed)";
            default -> "Cosmetic rank";
        };
    }

    @Override
    public void onDataUpdated() {
        super.rebuild();
        // The drawer rect list rebuilds on the next render pass
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }
}
