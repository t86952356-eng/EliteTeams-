package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

/**
 * The leave-team confirmation: a small warning dialog floating above the
 * still-visible team chat screen (the chat is dimmed behind it). It
 * smoothly scales and fades in when opened, and animates out again
 * before returning to the chat - or, when confirmed, before the leave
 * action is sent.
 *
 * The warning depends on the situation: the owner with other members is
 * told who receives the ownership (the most active member), the last
 * member is told the team will be deleted, and regular members get a
 * simple confirm.
 */
public class ConfirmLeaveScreen extends EliteScreen {
    private static final int WIDTH = 340;
    private static final int HEIGHT = 180;

    protected final TeamChatScreen parent;
    protected float openAmount;
    protected boolean closing;
    protected boolean finished;
    protected boolean leaveAfterClose;

    public ConfirmLeaveScreen(TeamChatScreen parent) {
        super(Component.literal("Leave Team"), WIDTH, HEIGHT);
        this.parent = parent;
        this.openAmount = 0.0F;
    }

    @Override
    protected void init() {
        super.init();
        // The dialog scales exactly like the team chat behind it (the
        // same dynamic UI scale), so it keeps the same proportion of the
        // chat panel at every window size instead of computing its own.
        if (this.parent != null) {
            applyScale(this.parent.uiScale);
        }
    }

    @Override
    protected void layout() {
        float y = this.panelY;
        float buttonWidth = ui(130.0F);
        float gap = ui(12.0F);
        float totalWidth = buttonWidth * 2.0F + gap;
        float left = this.panelX + (this.panelWidth - totalWidth) * 0.5F;
        float buttonY = y + this.panelHeight - ui(24.0F) - ui(28.0F);

        this.addRenderableWidget(new ModernButton(
                Math.round(left), Math.round(buttonY), Math.round(buttonWidth), Math.round(ui(28.0F)),
                Component.literal("Leave"), button -> close(true))
                .colors(ModernTheme.RED, ModernTheme.RED_HOVER, ModernTheme.RED)
                .textColor(0xFFFFFFFF)
                .icon(Icons.Type.EXIT));
        this.addRenderableWidget(new ModernButton(
                Math.round(left + buttonWidth + gap), Math.round(buttonY),
                Math.round(buttonWidth), Math.round(ui(28.0F)),
                Component.literal("Cancel"), button -> close(false))
                .icon(Icons.Type.ARROW_LEFT));
    }

    /**
     * Animates the dialog out first; the screen only switches (and the
     * leave action is only sent) after the animation finished.
     */
    protected void close(boolean leave) {
        this.closing = true;
        this.leaveAfterClose = leave;
    }

    protected void finishClose() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        if (this.leaveAfterClose) {
            PacketDistributor.sendToServer(TeamActionPayload.leave());
        }
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void onClose() {
        // Esc fades the dialog out instead of closing the whole UI
        close(false);
    }

    @Override
    public void tick() {
        // Switch screens only after the fade-out animation finished
        if (this.closing && !this.finished && this.openAmount < 0.03F) {
            finishClose();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.openAmount = Mth.lerp(0.25F, this.openAmount, this.closing ? 0.0F : 1.0F);
        float alpha = easeOut(Mth.clamp(this.openAmount, 0.0F, 1.0F));

        // The team chat stays visible behind the dim, rendered with its
        // own dynamic scale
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
        if (alpha < 0.02F) {
            graphics.pose().popPose();
            return;
        }

        // The small warning panel: scales in from a slightly smaller size
        float cx = this.width * 0.5F;
        float cy = this.height * 0.5F;
        float scale = 0.94F + 0.06F * alpha;
        graphics.pose().pushPose();
        graphics.pose().translate(cx, cy, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.pose().translate(-cx, -cy, 0.0F);

        // The small warning panel: a plain borderless surface - no outline
        // and no shadow, just the floating panel itself over the blurred
        // chat behind it. The Vanilla rebuild of this dialog overrides
        // this hook to draw its stone and wood pixel panel instead.
        drawPanelBackground(graphics, alpha);

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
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
        float alpha = easeOut(Mth.clamp(this.openAmount, 0.0F, 1.0F));
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;
        float titleSize = ModernTheme.fs(ModernTheme.FONT_TITLE);
        float textSize = ModernTheme.fs(ModernTheme.FONT_TEXT);
        float subSize = ModernTheme.fs(ModernTheme.FONT_SUB);

        font.drawCentered(graphics, "Leave Team", centerX, this.panelY + ui(26.0F),
                titleSize, fade(ModernTheme.TEXT, alpha));

        String teamName = ClientTeamState.teamName;
        if (ClientTeamState.isOwner) {
            if (ClientTeamState.MEMBERS.size() > 1) {
                String heir = findMostActiveMember();
                font.drawCentered(graphics, "You are the owner of \"" + teamName + "\".",
                        centerX, this.panelY + ui(58.0F), textSize, fade(ModernTheme.TEXT, alpha));
                font.drawCentered(graphics, "If you leave, ownership goes to",
                        centerX, this.panelY + ui(76.0F), textSize, fade(ModernTheme.TEXT_DIM, alpha));
                font.drawCentered(graphics, heir + ".",
                        centerX, this.panelY + ui(94.0F), subSize, fade(ModernTheme.RANK_OWNER, alpha));
            } else {
                font.drawCentered(graphics, "You are the last member of",
                        centerX, this.panelY + ui(58.0F), textSize, fade(ModernTheme.TEXT, alpha));
                font.drawCentered(graphics, "\"" + teamName + "\".",
                        centerX, this.panelY + ui(74.0F), subSize, fade(ModernTheme.TEXT_DIM, alpha));
                font.drawCentered(graphics, "Leaving deletes it permanently.",
                        centerX, this.panelY + ui(94.0F), subSize, fade(ModernTheme.RED, alpha));
            }
        } else {
            font.drawCentered(graphics, "Are you sure you want to leave",
                    centerX, this.panelY + ui(62.0F), textSize, fade(ModernTheme.TEXT, alpha));
            font.drawCentered(graphics, "\"" + teamName + "\"?",
                    centerX, this.panelY + ui(80.0F), subSize, fade(ModernTheme.TEXT_DIM, alpha));
        }
    }

    private static int fade(int color, float alpha) {
        int target = Math.round(alpha * 255.0F) & 0xFF;
        return (target << 24) | (color & 0x00FFFFFF);
    }

    protected static float easeOut(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    /**
     * The member (excluding the owner) with the most lifetime playtime.
     */
    protected static String findMostActiveMember() {
        UUID selfId = null;
        if (net.minecraft.client.Minecraft.getInstance().player != null) {
            selfId = net.minecraft.client.Minecraft.getInstance().player.getUUID();
        }
        String best = "the most active member";
        long bestTime = -1L;
        for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
            if (selfId != null && member.id().equals(selfId)) {
                continue;
            }
            if (member.playtimeMillis() > bestTime) {
                bestTime = member.playtimeMillis();
                best = member.name();
            }
        }
        return best;
    }
}
