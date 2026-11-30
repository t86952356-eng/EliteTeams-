package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The member profile screen (480 x 380 design units): the player's framed
 * square face, name and rank above their lifetime stats on this server
 * (total playtime ticking live, total jump count and the messages they
 * sent in their current team). Further profile customization will be
 * added in a future version.
 */
public class ProfileScreen extends EliteScreen {
    private static final int WIDTH = 480;
    private static final int HEIGHT = 380;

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
                .icon(Icons.Type.ARROW_LEFT));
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

        float faceSize = ui(52.0F);
        if (selfId != null) {
            FaceRenderer.drawFace(graphics, selfId, name,
                    centerX - faceSize * 0.5F, this.panelY + ui(74.0F),
                    faceSize, ClientTeamState.teamColor);
        }
        font.drawCentered(graphics, name, centerX, this.panelY + ui(152.0F),
                ModernTheme.fs(ModernTheme.FONT_BIG), ModernTheme.TEXT);
        String rank = ClientTeamState.isOwner ? "(Owner)" : "(Member)";
        font.drawCentered(graphics, rank, centerX, this.panelY + ui(172.0F),
                ModernTheme.fs(ModernTheme.FONT_SUB),
                ClientTeamState.isOwner ? ModernTheme.RANK_OWNER : ModernTheme.RANK_MEMBER);

        // Lifetime stats (live), work even without a team
        float statsY = this.panelY + ui(212.0F);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float text = ModernTheme.fs(ModernTheme.FONT_TEXT);

        String played = "Played " + ClientTeamState.formatPlaytime(ClientTeamState.liveSelfPlaytime());
        float w1 = font.width(played, text);
        String jumps = ClientTeamState.selfJumps + " jumps";
        float w2 = font.width(jumps, text);
        float total = w1 + ui(24.0F) + w2;
        float cursorX = centerX - total * 0.5F;

        ModernGraphics.fillRoundRect(graphics, centerX - ui(150.0F), statsY - ui(14.0F),
                ui(300.0F), ui(64.0F), ModernTheme.RADIUS_CARD, ModernTheme.CARD_BG);
        Icons.draw(graphics, Icons.Type.CLOCK, cursorX + ui(6.0F), statsY + ui(8.0F),
                ui(13.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
        font.draw(graphics, played, cursorX + ui(16.0F), statsY + ui(12.0F), text, ModernTheme.TEXT);
        Icons.draw(graphics, Icons.Type.ARROW_UP, centerX + total * 0.5F - w2 - ui(10.0F),
                statsY + ui(8.0F), ui(13.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
        font.draw(graphics, jumps, centerX + total * 0.5F - w2, statsY + ui(12.0F), text,
                ModernTheme.TEXT);

        // Second row: the messages sent in the current team (per team,
        // kept even after leaving and rejoining the team)
        if (ClientTeamState.hasTeam && selfId != null) {
            ClientTeamState.Member self = null;
            for (ClientTeamState.Member member : ClientTeamState.MEMBERS) {
                if (selfId.equals(member.id())) {
                    self = member;
                    break;
                }
            }
            if (self != null) {
                String msgs = self.messages() + " messages in this team";
                float msgsWidth = font.width(msgs, small);
                Icons.draw(graphics, Icons.Type.CHAT, centerX - msgsWidth * 0.5F - ui(10.0F),
                        statsY + ui(31.0F), ui(12.0F), ModernTheme.TEXT_DIM, 1.4F * this.uiScale);
                font.draw(graphics, msgs, centerX - msgsWidth * 0.5F, statsY + ui(34.0F),
                        small, ModernTheme.TEXT);
            }
        }

        font.drawCentered(graphics, "More profile customization is coming soon.",
                centerX, this.panelY + ui(322.0F),
                small, ModernTheme.TEXT_HINT);
    }
}
