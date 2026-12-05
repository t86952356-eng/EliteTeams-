package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import com.elitaha.eliteteams.client.widget.ModernEditBox;
import com.elitaha.eliteteams.client.widget.PixelButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * The complete classic-Minecraft rebuild of the team browser: the
 * Vanilla pixel design of the join-a-team screen. Every interaction
 * stays exactly the shared one - the same team list, the same sorting,
 * the search, the filter pills, the public-join and private-request
 * actions, the empty states and the scroll - only the drawing pipeline
 * is replaced.
 *
 * The window is a stone panel with the near-black border and the 3D
 * bevel carrying a dark-wood header bar with the gold title and the
 * live counts line. Under it the sunken stone search field (gold frame
 * while typing) sits next to the three stone filter cells; the list is
 * a sunken stone groove of flat team cards: the team color as a hard
 * side strip and a square monogram, the name in the team color, a
 * pixel member bar and the colored status word. Hovering a joinable
 * card lights its border gold and shows the Join / Request hint
 * instantly; full and locked cards stay dimmed and quiet. The list
 * enters with the same staggered rise while the member bars fill up,
 * and the chunky square scrollbar rides the right edge of the groove.
 */
public class VanillaJoinTeamScreen extends JoinTeamScreen {
    private static final float HEADER_H = 30.0F;

    // The pixel team card
    private static final float STRIP_W = 6.0F;
    private static final float MONOGRAM = 26.0F;
    private static final float BAR_W = 150.0F;
    private static final float BAR_H = 8.0F;

    // The search box of this design (the shared state lives in the parent)
    private ModernEditBox searchBox;

    // The hit rectangles of the filter cells and the team cards,
    // rebuilt every frame like every hand-drawn cell of the design
    private final List<float[]> filterCellRects = new ArrayList<>();
    private final List<TeamHit> teamHits = new ArrayList<>();

    /** One clickable team card of the list. */
    private record TeamHit(ClientTeamState.TeamInfo team, boolean joinable,
                           float x, float y, float w, float h) {
    }

    public VanillaJoinTeamScreen() {
        super();
    }

    /**
     * The night overlay of the vanilla design over the blurred world.
     */
    @Override
    protected int dimOverlayColor() {
        return 0x80000000;
    }

    @Override
    protected void layout() {
        if (this.entryTime < 0L) {
            this.entryTime = System.currentTimeMillis();
        }

        // The Back button of the wood header, exactly where the chat
        // screen carries its Requests and Leave buttons
        float backW = ui(52.0F);
        this.addRenderableWidget(new PixelButton(
                Math.round(this.panelX + this.panelWidth - ui(3.0F) - backW),
                Math.round(this.panelY + ui(4.0F)),
                Math.round(backW), Math.round(ui(22.0F)),
                Component.literal("Back"), button -> goBack())
                .fontSize(ModernTheme.FONT_SMALL));

        // The search field: the sunken stone input of the design, its
        // frame lighting up gold while typing (the text survives
        // refreshes through the shared parent state)
        this.searchBox = new ModernEditBox(
                Math.round(this.panelX + ui(16.0F)),
                Math.round(this.panelY + ui(58.0F)),
                Math.round(ui(240.0F)), Math.round(ui(24.0F)))
                .hint("Search teams...")
                .maxLength(24)
                .cornerRadius(0.0F)
                .chatStyle(VanillaStyle.INNER, 0xFF474747, VanillaStyle.GOLD)
                .onChange(() -> {
                    this.searchText = this.searchBox.value();
                    this.scrollOffset = 0.0F;
                });
        this.searchBox.setValue(this.searchText);
        this.addRenderableWidget(this.searchBox);

        // The empty states carry their action button directly in the list
        if (ClientTeamState.TEAMS.isEmpty()) {
            if (ClientTeamState.allowTeamCreation) {
                this.addRenderableWidget(new PixelButton(
                        Math.round(this.panelX + (this.panelWidth - ui(150.0F)) * 0.5F),
                        Math.round(this.panelY + ui(284.0F)),
                        Math.round(ui(150.0F)), Math.round(ui(26.0F)),
                        Component.literal("Create Team"), button -> openCreateScreen())
                        .kind(PixelButton.Kind.GOLD));
            }
        } else if (visibleCount() == 0) {
            this.addRenderableWidget(new PixelButton(
                    Math.round(this.panelX + (this.panelWidth - ui(150.0F)) * 0.5F),
                    Math.round(this.panelY + ui(284.0F)),
                    Math.round(ui(150.0F)), Math.round(ui(26.0F)),
                    Component.literal("Clear Filters"), button -> clearFilters()));
        }
    }

    /**
     * The filter cells and the team cards are hand-drawn, so their
     * clicks land here: a cell switches the filter, a joinable card
     * joins or requests, everything else falls through to the widgets.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < this.filterCellRects.size(); i++) {
                float[] rect = this.filterCellRects.get(i);
                if (mouseX >= rect[0] && mouseX <= rect[0] + rect[2]
                        && mouseY >= rect[1] && mouseY <= rect[1] + rect[3]) {
                    UiSounds.playClick();
                    selectFilter(i);
                    return true;
                }
            }
            for (TeamHit hit : this.teamHits) {
                if (mouseX >= hit.x() && mouseX <= hit.x() + hit.w()
                        && mouseY >= hit.y() && mouseY <= hit.y() + hit.h()) {
                    // The universal Tick click of the mod on the team cards
                    // (full and locked cards answer the click but do nothing,
                    // exactly like the modern cards)
                    UiSounds.playClick();
                    if (hit.joinable()) {
                        selectTeam(hit.team());
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * The full pixel pipeline: the vanilla blur, the night dim, the
     * stone window with the wood header, the browser content, the
     * widgets and the shared status line.
     */
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            renderBlurredBackground(partialTick);
        }
        graphics.fill(0, 0, this.width, this.height, dimOverlayColor());

        VanillaStyle.fill(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, VanillaStyle.PANEL);
        VanillaStyle.pixelBorder(graphics, this.panelX, this.panelY,
                this.panelWidth, this.panelHeight, VanillaStyle.BORDER);
        VanillaStyle.bevel(graphics, this.panelX + 1.0F, this.panelY + 1.0F,
                this.panelWidth - 2.0F, this.panelHeight - 2.0F,
                VanillaStyle.BEVEL_LIGHT, VanillaStyle.BEVEL_DARK);

        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        renderStatus(graphics);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ModernFont font = ModernFont.get();
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        float x = this.panelX;
        float y = this.panelY;
        long now = System.currentTimeMillis();

        // The dark-wood header bar with the gold title, and the live
        // counts line in the label strip under it
        float headerX = x + ui(2.0F);
        float headerW = this.panelWidth - ui(4.0F);
        VanillaStyle.woodBar(graphics, headerX, y + ui(2.0F), headerW, ui(HEADER_H));
        String title = "Join a Team";
        font.drawWithShadow(graphics, title,
                headerX + (headerW - font.width(title, sub)) * 0.5F,
                y + ui(2.0F) + ui(HEADER_H) * 0.5F + font.ascent(sub) * 0.5F,
                sub, VanillaStyle.GOLD_BRIGHT);
        String subtitle = subtitleText();
        font.drawWithShadow(graphics, subtitle,
                x + this.panelWidth * 0.5F - font.width(subtitle, small) * 0.5F,
                y + ui(HEADER_H) + ui(11.0F), small, VanillaStyle.GRAY);

        // The filter cells: three hand-drawn stone chips right-aligned
        // next to the search field, the selected one framed in gold
        drawFilterCells(graphics, font, mouseX, mouseY);

        float listX = x + ui(16.0F);
        float listTop = y + ui(LIST_TOP);
        float listBottom = y + ui(LIST_BOTTOM);
        float viewHeight = ui(LIST_BOTTOM - LIST_TOP);
        float contentHeight = contentHeight();
        float maxScroll = Math.max(0.0F, contentHeight - viewHeight);
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, maxScroll);

        // The sunken stone groove carrying the team cards
        VanillaStyle.sunken(graphics, x + ui(10.0F), listTop - ui(6.0F),
                this.panelWidth - ui(20.0F), viewHeight + ui(12.0F), VanillaStyle.INNER);

        // The two empty states: a sunken square badge with a pixel glyph
        // and two quiet lines under it (the action button is a real
        // widget placed by layout())
        if (ClientTeamState.TEAMS.isEmpty()) {
            drawEmptyState(graphics, font, true,
                    ClientTeamState.allowTeamCreation
                            ? "Be the first - create a team of your own."
                            : "Team creation is disabled on this server.");
        } else if (visibleCount() == 0) {
            drawEmptyState(graphics, font, false,
                    "Try a shorter name or switch back to All.");
        }

        // The scrolling card list, clipped to the groove
        graphics.enableScissor((int) (x + ui(12.0F)), (int) (listTop - ui(4.0F)),
                (int) (x + this.panelWidth - ui(12.0F)), (int) listBottom);
        this.teamHits.clear();
        float rowY = listTop - this.scrollOffset;
        int visibleIndex = 0;
        for (ClientTeamState.TeamInfo team : sortedTeams()) {
            if (!matches(team)) {
                continue;
            }
            // Staggered rise + the member bar filling up, once per open
            float delay = Math.min(visibleIndex * STAGGER_MS, MAX_STAGGER_MS);
            float entry = easeOut((now - this.entryTime - delay) / (float) ENTRY_DURATION_MS);
            float barProgress = easeOut(
                    (now - this.entryTime - delay - BAR_DELAY_MS) / (float) BAR_DURATION_MS);
            float rise = (1.0F - entry) * 10.0F * ModernTheme.scale();
            if (rowY + ui(CARD_HEIGHT) > listTop - ui(CARD_HEIGHT) && rowY < listBottom) {
                drawTeamCard(graphics, font, listX, rowY + rise, ui(WIDTH - 32.0F),
                        team, mouseX, mouseY, barProgress);
            }
            this.teamHits.add(new TeamHit(team, isJoinable(team), listX, rowY,
                    ui(WIDTH - 32.0F), ui(CARD_HEIGHT)));
            rowY += ui(CARD_HEIGHT) + ui(CARD_SPACING);
            visibleIndex++;
        }
        graphics.disableScissor();

        // The chunky square scrollbar riding the right edge of the groove
        if (maxScroll > 0.0F) {
            float trackX = x + this.panelWidth - ui(14.0F);
            float thumbHeight = Math.max(ui(24.0F), viewHeight * viewHeight / contentHeight);
            float thumbY = listTop + (viewHeight - thumbHeight) * (this.scrollOffset / maxScroll);
            VanillaStyle.scrollbar(graphics, trackX, listTop, viewHeight, thumbY, thumbHeight);
        }

        // The quiet footer rule of the browser
        String footer = "Public teams join instantly - private teams need the owner's approval.";
        font.drawWithShadow(graphics, footer,
                x + this.panelWidth * 0.5F - font.width(footer, small) * 0.5F,
                y + this.panelHeight - ui(12.0F), small, VanillaStyle.GRAY_DIM);
    }

    /**
     * The three filter chips of the design: flat stone cells, the
     * selected one carrying the gold frame and the gold label, the
     * others quiet stone; the hovered one lightens instantly.
     */
    private void drawFilterCells(GuiGraphics graphics, ModernFont font,
                                 float mouseX, float mouseY) {
        this.filterCellRects.clear();
        int total = ClientTeamState.TEAMS.size();
        int publicCount = 0;
        for (ClientTeamState.TeamInfo team : ClientTeamState.TEAMS) {
            if (team.open()) {
                publicCount++;
            }
        }
        String[] labels = {
                "All (" + total + ")",
                "Public (" + publicCount + ")",
                "Private (" + (total - publicCount) + ")"
        };
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        float cellH = ui(24.0F);
        float gap = ui(8.0F);
        float rowWidth = 0.0F;
        for (String label : labels) {
            rowWidth += ui(18.0F) + font.width(label, small) + gap;
        }
        rowWidth -= gap;
        float cellX = this.panelX + this.panelWidth - ui(16.0F) - rowWidth;
        float cellY = this.panelY + ui(58.0F);
        for (int i = 0; i < labels.length; i++) {
            float cellW = ui(18.0F) + font.width(labels[i], small);
            boolean selected = this.filterMode == i;
            boolean hover = !selected && mouseX >= cellX && mouseX <= cellX + cellW
                    && mouseY >= cellY && mouseY <= cellY + cellH;
            VanillaStyle.fill(graphics, cellX, cellY, cellW, cellH,
                    selected ? VanillaStyle.INNER_2
                            : hover ? VanillaStyle.PLATE : VanillaStyle.INNER);
            VanillaStyle.pixelBorder(graphics, cellX, cellY, cellW, cellH,
                    selected ? VanillaStyle.GOLD : VanillaStyle.CARD_BORDER);
            if (selected) {
                VanillaStyle.bevel(graphics, cellX + 1, cellY + 1, cellW - 2, cellH - 2,
                        VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);
            }
            font.drawWithShadow(graphics, labels[i], cellX + ui(9.0F),
                    cellY + cellH * 0.5F + font.ascent(small) * 0.5F, small,
                    selected ? VanillaStyle.GOLD_BRIGHT
                            : hover ? VanillaStyle.WHITE : VanillaStyle.GRAY);
            this.filterCellRects.add(new float[]{cellX, cellY, cellW, cellH});
            cellX += cellW + gap;
        }
    }

    /**
     * The shared sorted list: joinable teams first, then the fullest,
     * then by name (the same order the modern browser shows).
     */
    private List<ClientTeamState.TeamInfo> sortedTeams() {
        List<ClientTeamState.TeamInfo> teams = new ArrayList<>(ClientTeamState.TEAMS);
        teams.sort(this::compareTeams);
        return teams;
    }

    private static boolean isJoinable(ClientTeamState.TeamInfo team) {
        return team.members() < ClientTeamState.maxMembers && !team.locked();
    }

    /**
     * One flat pixel team card: the team color as a hard side strip and
     * a square monogram with the first letter, the name in the team
     * color, the sunken member bar with its team-colored fill, the
     * member count and the colored status word. A hovered joinable card
     * lights its border gold and shows the Join / Request hint; full
     * and locked cards stay dimmed with no hover.
     */
    private void drawTeamCard(GuiGraphics graphics, ModernFont font, float x, float rowY,
                              float w, ClientTeamState.TeamInfo team, float mouseX, float mouseY,
                              float barProgress) {
        float cardH = ui(CARD_HEIGHT);
        boolean joinable = isJoinable(team);
        boolean hovered = joinable && mouseX >= x && mouseX <= x + w
                && mouseY >= rowY && mouseY <= rowY + cardH;
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);

        // The body: a flat stone card, lightened instantly under the
        // pointer; blocked cards carry a dimmed body
        int body = !joinable ? ModernButton.blend(VanillaStyle.PLATE, 0xFF000000, 0.20F)
                : hovered ? VanillaStyle.INNER_2 : VanillaStyle.PLATE;
        VanillaStyle.fill(graphics, x, rowY, w, cardH, body);
        VanillaStyle.pixelBorder(graphics, x, rowY, w, cardH,
                hovered ? VanillaStyle.GOLD : VanillaStyle.CARD_BORDER);

        // The team color as a hard side strip inside the left edge
        VanillaStyle.fill(graphics, x + 2.0F, rowY + 2.0F, ui(STRIP_W), cardH - 4.0F,
                team.color());

        // The square monogram: the team color carrying the first letter
        float monoX = x + ui(14.0F);
        float monoY = rowY + (cardH - ui(MONOGRAM)) * 0.5F;
        VanillaStyle.fill(graphics, monoX, monoY, ui(MONOGRAM), ui(MONOGRAM), team.color());
        VanillaStyle.pixelBorder(graphics, monoX, monoY, ui(MONOGRAM), ui(MONOGRAM),
                VanillaStyle.CARD_BORDER);
        String initial = team.name().isEmpty() ? "?"
                : team.name().substring(0, 1).toUpperCase();
        font.drawWithShadow(graphics, initial,
                monoX + (ui(MONOGRAM) - font.width(initial, sub)) * 0.5F,
                monoY + ui(MONOGRAM) * 0.5F + font.ascent(sub) * 0.5F,
                sub, VanillaStyle.WHITE);

        // The team name in its own color (dimmed on blocked cards)
        int nameColor = joinable ? team.color()
                : ModernButton.blend(team.color(), VanillaStyle.GRAY_DIM, 0.45F);
        font.drawWithShadow(graphics, team.name(), x + ui(48.0F),
                rowY + ui(24.0F), sub, nameColor);

        // The hover hint: what the click does, shown instantly on
        // joinable cards only
        if (hovered) {
            String hint = team.open() ? "Join" : "Request";
            font.drawWithShadow(graphics, hint, x + w - ui(12.0F) - font.width(hint, sub),
                    rowY + ui(24.0F), sub, VanillaStyle.GOLD_BRIGHT);
        }

        // The member bar: a sunken groove with the team-colored fill
        // that grows into place, and the count next to it
        float barX = x + ui(48.0F);
        float barY = rowY + cardH - ui(24.0F);
        VanillaStyle.fill(graphics, barX, barY, ui(BAR_W), ui(BAR_H), 0xFF141414);
        VanillaStyle.pixelBorder(graphics, barX, barY, ui(BAR_W), ui(BAR_H),
                VanillaStyle.BORDER);
        float ratio = Mth.clamp(
                team.members() / (float) Math.max(1, ClientTeamState.maxMembers), 0.0F, 1.0F);
        float fillW = (ui(BAR_W) - 4.0F) * ratio * barProgress;
        if (fillW >= 1.0F) {
            VanillaStyle.fill(graphics, barX + 2.0F, barY + 2.0F, fillW, ui(BAR_H) - 4.0F,
                    team.color());
        }
        String count = team.members() + "/" + ClientTeamState.maxMembers;
        font.drawWithShadow(graphics, count, barX + ui(BAR_W) + ui(8.0F),
                barY + ui(BAR_H) * 0.5F + font.ascent(small) * 0.5F, small,
                joinable ? VanillaStyle.GRAY : VanillaStyle.GRAY_DIM);

        // The status word, colored by kind
        String status = !joinable
                ? (team.members() >= ClientTeamState.maxMembers ? "Full" : "Locked")
                : (team.open() ? "Public" : "Private");
        int statusColor = !joinable
                ? (team.members() >= ClientTeamState.maxMembers ? VanillaStyle.RED
                : VanillaStyle.GRAY_DIM)
                : (team.open() ? VanillaStyle.GREEN : VanillaStyle.GOLD);
        font.drawWithShadow(graphics, status, x + w - ui(12.0F) - font.width(status, small),
                rowY + cardH - ui(24.0F) + ui(BAR_H) * 0.5F + font.ascent(small) * 0.5F,
                small, statusColor);
    }

    /**
     * The shared look of both empty states: a sunken square badge with
     * a pixel glyph (the golden plus of "create one", the magnifier of
     * "nothing matches") and two quiet lines under it.
     */
    private void drawEmptyState(GuiGraphics graphics, ModernFont font, boolean noTeams,
                                String hint) {
        float centerX = this.panelX + this.panelWidth * 0.5F;
        float centerY = this.panelY + ui(190.0F);
        float badge = ui(52.0F);
        float sub = ModernTheme.fs(ModernTheme.FONT_SUB);
        float small = ModernTheme.fs(ModernTheme.FONT_SMALL);
        VanillaStyle.fill(graphics, centerX - badge * 0.5F, centerY - badge * 0.5F,
                badge, badge, VanillaStyle.INNER);
        VanillaStyle.pixelBorder(graphics, centerX - badge * 0.5F, centerY - badge * 0.5F,
                badge, badge, VanillaStyle.BORDER);
        VanillaStyle.bevel(graphics, centerX - badge * 0.5F + 1, centerY - badge * 0.5F + 1,
                badge - 2, badge - 2, VanillaStyle.BEVEL_DARK, 0xFF3F3F3F);
        if (noTeams) {
            VanillaStyle.drawPlus(graphics, centerX - ui(11.0F), centerY - ui(11.0F),
                    ui(22.0F), VanillaStyle.GOLD);
        } else {
            VanillaStyle.drawMagnifier(graphics, centerX - ui(14.0F), centerY - ui(10.0F),
                    ui(28.0F), VanillaStyle.GRAY);
        }
        String title = noTeams ? "No teams yet" : "No teams match your filters";
        font.drawWithShadow(graphics, title,
                centerX - font.width(title, sub) * 0.5F,
                centerY + badge * 0.5F + ui(22.0F), sub, VanillaStyle.WHITE);
        font.drawWithShadow(graphics, hint,
                centerX - font.width(hint, small) * 0.5F,
                centerY + badge * 0.5F + ui(40.0F), small, VanillaStyle.GRAY_DIM);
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
            showStatus(status, status.contains("joined") || status.contains("sent")
                    || status.contains("request")
                    ? ModernTheme.GREEN : ModernTheme.TEXT_DIM);
        }
    }
}
