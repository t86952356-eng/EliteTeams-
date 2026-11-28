package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

/**
 * The leave-team confirmation dialog. The warning depends on the
 * situation: the owner with other members is told who receives the
 * ownership (the most active member), the last member is told the team
 * will be deleted, and regular members get a simple confirm.
 */
public class ConfirmLeaveScreen extends EliteScreen {
    private static final int WIDTH = 420;
    private static final int HEIGHT = 240;

    public ConfirmLeaveScreen() {
        super(Component.literal("Leave Team"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        int x = this.panelX;
        int y = this.panelY;
        float buttonWidth = ui(160.0F);
        float buttonY = y + this.panelHeight - ui(24.0F) - ui(30.0F);
        float totalWidth = buttonWidth * 2.0F + ui(12.0F);
        float left = x + (this.panelWidth - totalWidth) * 0.5F;

        this.addRenderableWidget(new ModernButton(
                Math.round(left), Math.round(buttonY), Math.round(buttonWidth), Math.round(ui(30.0F)),
                Component.literal("Leave"), button -> leaveNow())
                .colors(ModernTheme.RED, ModernTheme.RED_HOVER, ModernTheme.RED)
                .textColor(0xFFFFFFFF)
                .icon(com.elitaha.eliteteams.client.modern.Icons.Type.EXIT));
        this.addRenderableWidget(new ModernButton(
                Math.round(left + buttonWidth + ui(12.0F)), Math.round(buttonY),
                Math.round(buttonWidth), Math.round(ui(30.0F)),
                Component.literal("Cancel"), button -> goBack())
                .icon(com.elitaha.eliteteams.client.modern.Icons.Type.ARROW_LEFT));
    }

    private void leaveNow() {
        PacketDistributor.sendToServer(TeamActionPayload.leave());
    }

    private void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamChatScreen());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Leave Team", null);
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;

        String teamName = ClientTeamState.teamName;
        if (ClientTeamState.isOwner) {
            if (ClientTeamState.MEMBERS.size() > 1) {
                String heir = findMostActiveMember();
                font.drawCentered(graphics, "You are the owner of \"" + teamName + "\".",
                        centerX, this.panelY + ui(72.0F),
                        ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT);
                font.drawCentered(graphics, "If you leave, ownership will be",
                        centerX, this.panelY + ui(92.0F),
                        ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT);
                font.drawCentered(graphics, "transferred to " + heir + ".",
                        centerX, this.panelY + ui(112.0F),
                        ModernTheme.fs(ModernTheme.FONT_SUB), ModernTheme.RANK_OWNER);
            } else {
                font.drawCentered(graphics, "You are the last member of \"" + teamName + "\".",
                        centerX, this.panelY + ui(72.0F),
                        ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT);
                font.drawCentered(graphics, "If you leave, the team will be",
                        centerX, this.panelY + ui(92.0F),
                        ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT);
                font.drawCentered(graphics, "deleted permanently.",
                        centerX, this.panelY + ui(112.0F),
                        ModernTheme.fs(ModernTheme.FONT_SUB), ModernTheme.RED);
            }
        } else {
            font.drawCentered(graphics, "Are you sure you want to leave",
                    centerX, this.panelY + ui(80.0F),
                    ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT);
            font.drawCentered(graphics, "\"" + teamName + "\"?",
                    centerX, this.panelY + ui(100.0F),
                    ModernTheme.fs(ModernTheme.FONT_SUB), ModernTheme.TEXT_DIM);
        }
    }

    /**
     * The member (excluding the owner) with the most lifetime playtime.
     */
    private static String findMostActiveMember() {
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
