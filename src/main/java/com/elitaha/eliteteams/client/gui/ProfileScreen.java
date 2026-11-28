package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The member profile screen (480 x 360 design units). A placeholder for
 * now: shows the member's framed square face and name. Profile
 * customization will be added in a future version.
 */
public class ProfileScreen extends EliteScreen {
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;

    public ProfileScreen() {
        super(Component.literal("Profile"), WIDTH, HEIGHT);
    }

    @Override
    protected void layout() {
        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + ui(24.0F)),
                Math.round(this.panelY + this.panelHeight - ui(24.0F) - ui(28.0F)),
                Math.round(ui(180.0F)), Math.round(ui(28.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(com.elitaha.eliteteams.client.modern.Icons.Type.ARROW_LEFT));
    }

    private void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamChatScreen());
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawTitle(graphics, "Profile", null);
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;

        Minecraft minecraft = Minecraft.getInstance();
        String name = minecraft.player != null
                ? minecraft.player.getGameProfile().getName() : "?";
        java.util.UUID selfId = minecraft.player != null ? minecraft.player.getUUID() : null;

        float faceSize = ui(44.0F);
        if (selfId != null) {
            FaceRenderer.drawFace(graphics, selfId, name,
                    centerX - faceSize * 0.5F, this.panelY + ui(80.0F),
                    faceSize, ClientTeamState.teamColor);
        }
        font.drawCentered(graphics, name, centerX, this.panelY + ui(150.0F),
                ModernTheme.fs(ModernTheme.FONT_BIG), ModernTheme.TEXT);
        String rank = ClientTeamState.isOwner ? "(Owner)" : "(Member)";
        font.drawCentered(graphics, rank, centerX, this.panelY + ui(170.0F),
                ModernTheme.fs(ModernTheme.FONT_SUB),
                ClientTeamState.isOwner ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);
        font.drawCentered(graphics, "Profile customization is coming soon.",
                centerX, this.panelY + ui(210.0F),
                ModernTheme.fs(ModernTheme.FONT_TEXT), ModernTheme.TEXT_HINT);
    }
}
