package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.Icons;
import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.FilterChip;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.TeamCard;
import com.elitaha.eliteteams.network.TeamActionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The JoinTeam screen (680 x 460 design units): a team directory.
 *
 * The header carries the title and a live count of the teams and their
 * open spots; below it a search field filters teams by name and a row
 * of filter pills (All / Public / Private) narrows the list. Each team
 * is a full card: the team color as a side capsule and a round monogram,
 * the name in the team color, a live member bar (n / max) and a status
 * pill. Hovering an open team lifts the card and slides in a "Join" or
 * "Request" hint, so the player knows what the click does before doing
 * it. Public teams join instantly, private teams send a join request
 * that waits for the owner's approval, full and locked teams stay
 * dimmed and cannot be clicked.
 *
 * The list is sorted so joinable teams come first (then the fullest,
 * then alphabetical), scrolls smoothly, and every card enters with a
 * small staggered rise while its member bar fills up. The search text,
 * the chosen filter and the scroll position survive data refreshes.
 */
public class JoinTeamScreen extends EliteScreen {
    protected static final int WIDTH = 680;
    protected static final int HEIGHT = 460;
    protected static final float CARD_HEIGHT = 64.0F;
    protected static final float CARD_SPACING = 8.0F;
    protected static final float LIST_TOP = 92.0F;
    protected static final float LIST_BOTTOM = 434.0F;
    protected static final float SCROLL_SPEED = 26.0F;
    protected static final long STAGGER_MS = 40L;
    protected static final long MAX_STAGGER_MS = 360L;
    protected static final long ENTRY_DURATION_MS = 260L;
    protected static final long BAR_DELAY_MS = 180L;
    protected static final long BAR_DURATION_MS = 380L;

    private final List<TeamCard> cards = new ArrayList<>();
    private ModernEditBox searchBox;
    // The full browsing state, shared with the Vanilla pixel rebuild
    // (the child swaps the widgets and the drawing, not the logic)
    protected String searchText = "";
    protected int filterMode; // 0 = all, 1 = public, 2 = private
    protected float scrollOffset;
    protected long entryTime = -1L;

    public JoinTeamScreen() {
        super(Component.literal("Join a Team"), WIDTH, HEIGHT);
        // The soft chime every other menu of the mod plays on open
        UiSounds.playMenu();
    }

    @Override
    protected void layout() {
        if (this.entryTime < 0L) {
            this.entryTime = System.currentTimeMillis();
        }

        // The cards: joinable teams first, then the fullest, then by name
        this.cards.clear();
        List<ClientTeamState.TeamInfo> teams = new ArrayList<>(ClientTeamState.TEAMS);
        teams.sort(this::compareTeams);
        for (ClientTeamState.TeamInfo team : teams) {
            this.cards.add(new TeamCard(0, 0, Math.round(ui(WIDTH - 32.0F)),
                    Math.round(ui(CARD_HEIGHT)), team, ClientTeamState.maxMembers,
                    card -> selectTeam(card.team())));
        }

        // Back: a round icon button in the top right corner
        this.addRenderableWidget(new ModernButton(
                Math.round(this.panelX + this.panelWidth - ui(24.0F) - ui(30.0F)),
                Math.round(this.panelY + ui(16.0F)),
                Math.round(ui(30.0F)), Math.round(ui(30.0F)),
                Component.literal("Back"), button -> goBack())
                .icon(Icons.Type.ARROW_LEFT)
                .cornerRadius(ui(15.0F))
                .iconThickness(1.8F));

        // The search field (its text survives data refreshes)
        this.searchBox = new ModernEditBox(
                Math.round(this.panelX + ui(16.0F)),
                Math.round(this.panelY + ui(58.0F)),
                Math.round(ui(240.0F)), Math.round(ui(24.0F)))
                .hint("Search teams...")
                .maxLength(24)
                .focusColor(withAlpha(ModernTheme.ACCENT_SKY, 0.85F))
                .onChange(() -> {
                    this.searchText = this.searchBox.value();
                    this.scrollOffset = 0.0F;
                });
        this.searchBox.setValue(this.searchText);
        this.addRenderableWidget(this.searchBox);

        // The filter row, right-aligned next to the search field
        int total = ClientTeamState.TEAMS.size();
        int publicCount = 0;
        for (ClientTeamState.TeamInfo team : ClientTeamState.TEAMS) {
            if (team.open()) {
                publicCount++;
            }
        }
        String[] chipLabels = {
                "All (" + total + ")",
                "Public (" + publicCount + ")",
                "Private (" + (total - publicCount) + ")"
        };
        float smallSize = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float[] chipWidths = new float[chipLabels.length];
        float rowWidth = 0.0F;
        for (int i = 0; i < chipLabels.length; i++) {
            chipWidths[i] = FilterChip.preferredWidth(chipLabels[i], smallSize);
            rowWidth += chipWidths[i] + ui(8.0F);
        }
        float chipX = this.panelX + this.panelWidth - ui(16.0F) - rowWidth + ui(8.0F);
        float chipY = this.panelY + ui(58.0F);
        for (int i = 0; i < chipLabels.length; i++) {
            int mode = i;
            this.addRenderableWidget(new FilterChip(
                    Math.round(chipX), Math.round(chipY),
                    Math.round(chipWidths[i]), Math.round(ui(24.0F)),
                    chipLabels[i], this.filterMode == mode, ModernTheme.ACCENT_SKY,
                    chip -> selectFilter(mode)));
            chipX += chipWidths[i] + ui(8.0F);
        }

        // The empty states carry their action button directly in the list
        if (ClientTeamState.TEAMS.isEmpty()) {
            if (ClientTeamState.allowTeamCreation) {
                this.addRenderableWidget(new ModernButton(
                        Math.round(this.panelX + (this.panelWidth - ui(150.0F)) * 0.5F),
                        Math.round(this.panelY + ui(284.0F)),
                        Math.round(ui(150.0F)), Math.round(ui(26.0F)),
                        Component.literal("Create Team"), button -> openCreateScreen())
                        .accent());
            }
        } else if (visibleCount() == 0) {
            this.addRenderableWidget(new ModernButton(
                    Math.round(this.panelX + (this.panelWidth - ui(150.0F)) * 0.5F),
                    Math.round(this.panelY + ui(284.0F)),
                    Math.round(ui(150.0F)), Math.round(ui(26.0F)),
                    Component.literal("Clear Filters"), button -> clearFilters()));
        }
    }

    protected void selectTeam(ClientTeamState.TeamInfo team) {
        if (team.open()) {
            PacketDistributor.sendToServer(TeamActionPayload.joinPublic(team.id()));
        } else {
            PacketDistributor.sendToServer(TeamActionPayload.request(team.id()));
        }
    }

    protected void selectFilter(int mode) {
        this.filterMode = mode;
        this.scrollOffset = 0.0F;
        rebuild();
    }

    protected void clearFilters() {
        this.searchText = "";
        this.filterMode = 0;
        this.scrollOffset = 0.0F;
        rebuild();
    }

    protected void openCreateScreen() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(ChatScreens.createTeam());
        }
    }

    protected void goBack() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new TeamScreen());
        }
    }

    @Override
    public void onClose() {
        // Esc behaves like the Back button
        goBack();
    }

    /**
     * Joinable teams first, then the fullest teams, then by name.
     */
    protected int compareTeams(ClientTeamState.TeamInfo a, ClientTeamState.TeamInfo b) {
        boolean aBlocked = (a.members() >= ClientTeamState.maxMembers) || a.locked();
        boolean bBlocked = (b.members() >= ClientTeamState.maxMembers) || b.locked();
        if (aBlocked != bBlocked) {
            return aBlocked ? 1 : -1;
        }
        int byMembers = Integer.compare(b.members(), a.members());
        if (byMembers != 0) {
            return byMembers;
        }
        return a.name().compareToIgnoreCase(b.name());
    }

    protected boolean matches(ClientTeamState.TeamInfo team) {
        if (!this.searchText.isEmpty()
                && !team.name().toLowerCase().contains(this.searchText.toLowerCase())) {
            return false;
        }
        if (this.filterMode == 1 && !team.open()) {
            return false;
        }
        if (this.filterMode == 2 && team.open()) {
            return false;
        }
        return true;
    }

    /**
     * Counts the teams passing the current search and filter - a pure
     * function of the state, so the Vanilla pixel rebuild counts the very
     * same list without needing the modern card widgets.
     */
    protected int visibleCount() {
        int count = 0;
        for (ClientTeamState.TeamInfo team : ClientTeamState.TEAMS) {
            if (matches(team)) {
                count++;
            }
        }
        return count;
    }

    protected float contentHeight() {
        int count = visibleCount();
        if (count == 0) {
            return 0.0F;
        }
        return count * (ui(CARD_HEIGHT) + ui(CARD_SPACING)) - ui(CARD_SPACING);
    }

    protected String subtitleText() {
        int total = ClientTeamState.TEAMS.size();
        if (total == 0) {
            return "No teams on this server yet";
        }
        int spots = 0;
        for (ClientTeamState.TeamInfo team : ClientTeamState.TEAMS) {
            if (!team.locked()) {
                spots += Math.max(0, ClientTeamState.maxMembers - team.members());
            }
        }
        return total + (total == 1 ? " team - " : " teams - ")
                + spots + (spots == 1 ? " spot open" : " spots open");
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float maxScroll = Math.max(0.0F, contentHeight() - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset - (float) scrollY * ui(SCROLL_SPEED),
                0.0F, maxScroll);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (TeamCard card : this.cards) {
            if (matches(card.team()) && card.hovered(mouseX, mouseY)) {
                // The universal Tick click of the mod on the team cards
                UiSounds.playClick();
                card.press();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        long now = System.currentTimeMillis();

        // The header: title and live counts, left aligned
        font.draw(graphics, "Join a Team", this.panelX + ui(24.0F), this.panelY + ui(30.0F),
                ModernTheme.fs(ModernTheme.FONT_TITLE), ModernTheme.TEXT);
        font.draw(graphics, subtitleText(), this.panelX + ui(24.0F), this.panelY + ui(47.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_DIM);

        float listX = this.panelX + ui(16.0F);
        float listTop = this.panelY + ui(LIST_TOP);
        float listBottom = this.panelY + ui(LIST_BOTTOM);
        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float contentHeight = contentHeight();
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);

        // The two empty states
        if (ClientTeamState.TEAMS.isEmpty()) {
            drawEmptyState(graphics, Icons.Type.ENTER, "No teams yet",
                    ClientTeamState.allowTeamCreation
                            ? "Be the first - create a team of your own."
                            : "Team creation is disabled on this server.");
        } else if (visibleCount() == 0) {
            drawEmptyState(graphics, Icons.Type.SEARCH, "No teams match your filters",
                    "Try a shorter name or switch back to All.");
        }

        // The scrolling card list, clipped to the panel
        graphics.enableScissor((int) (this.panelX + ui(10.0F)), (int) (listTop - ui(2.0F)),
                (int) (this.panelX + this.panelWidth - ui(10.0F)), (int) listBottom);
        float rowY = listTop - this.scrollOffset;
        int visibleIndex = 0;
        for (TeamCard card : this.cards) {
            if (!matches(card.team())) {
                continue;
            }
            // Staggered rise + the member bar filling up, once per open
            float delay = Math.min(visibleIndex * STAGGER_MS, MAX_STAGGER_MS);
            float entry = easeOutClamp((now - this.entryTime - delay) / (float) ENTRY_DURATION_MS);
            float barProgress = easeOutClamp(
                    (now - this.entryTime - delay - BAR_DELAY_MS) / (float) BAR_DURATION_MS);
            float rise = (1.0F - entry) * 10.0F * ModernTheme.scale();
            card.position(Math.round(listX), Math.round(rowY + rise));
            if (rowY + ui(CARD_HEIGHT) > listTop - ui(CARD_HEIGHT) && rowY < listBottom) {
                card.draw(graphics, mouseX, mouseY, partialTick, entry, barProgress);
            }
            rowY += ui(CARD_HEIGHT) + ui(CARD_SPACING);
            visibleIndex++;
        }
        graphics.disableScissor();

        // The scrollbar
        if (maxScroll > 0.0F) {
            float trackX = this.panelX + this.panelWidth - ui(13.0F);
            ModernGraphics.fillRoundRect(graphics, trackX, listTop, ui(5.0F), viewHeight,
                    ui(2.5F), ModernTheme.SCROLL_TRACK);
            float thumbHeight = Math.max(ui(24.0F), viewHeight * viewHeight / contentHeight);
            float thumbY = listTop + (viewHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            ModernGraphics.fillRoundRect(graphics, trackX, thumbY, ui(5.0F), thumbHeight,
                    ui(2.5F), ModernTheme.SCROLL_THUMB);
        }

        drawFooter(graphics, "Public teams join instantly - private teams need the owner's approval.");
    }

    /**
     * The shared look of both empty states: a round badge with an icon and
     * two quiet lines under it (the action button is a real widget placed
     * by layout()).
     */
    private void drawEmptyState(GuiGraphics graphics, Icons.Type icon, String title, String hint) {
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;
        float centerY = this.panelY + ui(190.0F);
        float badgeRadius = ui(26.0F);
        ModernGraphics.fillCircle(graphics, centerX, centerY, badgeRadius, ModernTheme.CARD_BG);
        ModernGraphics.strokeRoundRect(graphics, centerX - badgeRadius, centerY - badgeRadius,
                badgeRadius * 2.0F, badgeRadius * 2.0F, badgeRadius, ui(1.2F), ModernTheme.STROKE);
        Icons.draw(graphics, icon, centerX, centerY, ui(22.0F),
                withAlpha(ModernTheme.ACCENT_SKY, 0.75F), ui(1.8F));
        font.drawCentered(graphics, title, centerX, centerY + badgeRadius + ui(22.0F),
                ModernTheme.fs(ModernTheme.FONT_SUB), ModernTheme.TEXT);
        font.drawCentered(graphics, hint, centerX, centerY + badgeRadius + ui(40.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_HINT);
    }

    private static float easeOutClamp(float progress) {
        float t = Mth.clamp(progress, 0.0F, 1.0F);
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    /**
     * The shared one-shot entrance easing of the list (the staggered rise
     * and the member-bar fill), used by both designs.
     */
    protected static float easeOut(float progress) {
        return easeOutClamp(progress);
    }

    private static int withAlpha(int color, float alpha) {
        int a = Math.round(((color >>> 24) & 0xFF) * Mth.clamp(alpha, 0.0F, 1.0F));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    @Override
    public void onDataUpdated() {
        // Keep the search box focused and its text while the snapshot lands
        boolean searchFocused = this.searchBox != null && this.searchBox.isFocused();
        super.rebuild();
        if (searchFocused && this.searchBox != null) {
            this.searchBox.setFocused(true);
        }
        String status = ClientTeamState.status;
        if (!status.isEmpty() && !status.startsWith("Invalid")) {
            showStatus(status, status.contains("joined") || status.contains("sent") || status.contains("request")
                    ? ModernTheme.GREEN : ModernTheme.TEXT_DIM);
        }
    }
}
