package com.elitaha.eliteteams.client.gui;

import com.elitaha.eliteteams.client.modern.ModernFont;
import com.elitaha.eliteteams.client.modern.ModernGraphics;
import com.elitaha.eliteteams.client.modern.ModernTheme;
import com.elitaha.eliteteams.client.widget.ModernButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Base class of every EliteTeams screen: a large rounded dark panel with
 * a smooth border, a dim background, a fading status line and shared
 * helpers. All drawing goes through the modern (non-pixelated) system.
 * Screens can also opt out of the panel (panel-less mode) and float
 * directly on the dimmed screen, like the main menu.
 *
 * Dynamic sizing: screens define their design size (at scale 1.0). The
 * panel is scaled to the actual window: large screens get a slightly
 * bigger panel, small screens (or a high GUI scale) shrink it so the
 * panel always fits completely. Font sizes and icons follow the same
 * scale through ModernTheme.
 */
public abstract class EliteScreen extends Screen {
    private final int designWidth;
    private final int designHeight;
    private final boolean panelless;
    private float statusAlpha;
    private String status = "";
    private int statusColor = ModernTheme.TEXT_DIM;
    private long statusTime;

    protected int panelWidth;
    protected int panelHeight;
    protected int panelX;
    protected int panelY;
    protected float uiScale = 1.0F;

    protected EliteScreen(Component title, int designWidth, int designHeight) {
        this(title, designWidth, designHeight, false);
    }

    /**
     * @param panelless when true no panel background or border is drawn;
     *                  the screen floats on the dimmed screen instead.
     */
    protected EliteScreen(Component title, int designWidth, int designHeight, boolean panelless) {
        super(title);
        this.designWidth = designWidth;
        this.designHeight = designHeight;
        this.panelless = panelless;
    }

    @Override
    protected void init() {
        // Window adaptation: how much space does the window give the
        // design size? Values above 1 grow the panel a little (big
        // screens), values below 1 shrink it (small windows / high GUI
        // scale) so it always fits.
        float fit = Math.min(
                (this.width * 0.96F) / designWidth,
                (this.height * 0.94F) / designHeight);
        applyScale(Mth.clamp(fit, 0.40F, 1.35F));
    }

    /**
     * Applies an explicit UI scale, recomputes the panel geometry and
     * rebuilds the layout. Floating dialogs pass the scale of the screen
     * behind them so they keep the exact same proportion at every window
     * size.
     */
    protected void applyScale(float scale) {
        this.uiScale = scale;
        this.panelWidth = Math.round(designWidth * scale);
        this.panelHeight = Math.round(designHeight * scale);
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = (this.height - this.panelHeight) / 2;
        ModernTheme.setScale(scale);
        this.clearWidgets();
        layout();
    }

    /**
     * Scales a design length by the dynamic UI scale.
     */
    protected float ui(float designLength) {
        return designLength * this.uiScale;
    }

    /**
     * Builds all widgets of the screen. Called on init and on rebuild.
     */
    protected abstract void layout();

    /**
     * Draws the static panel content (texts, custom drawings) below widgets.
     */
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    protected void rebuild() {
        this.clearWidgets();
        layout();
    }

    /**
     * Called when a fresh snapshot arrived from the server.
     */
    public void onDataUpdated() {
        this.rebuild();
    }

    /**
     * Renders only the widget layer (buttons, edit boxes). Screens that
     * fully control their own frame animation call this instead of the
     * regular render pipeline.
     */
    protected void renderWidgetsLayer(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // The vanilla menu blur (the exact effect the pause menu uses,
        // honoring the game's accessibility blurriness option) applied to
        // everything already drawn this frame: the world behind the menu,
        // or the parent screen when the menu floats above another one.
        if (this.minecraft != null && this.minecraft.level != null) {
            renderBlurredBackground(partialTick);
        }
        graphics.fill(0, 0, this.width, this.height, dimOverlayColor());
        if (!this.panelless) {
            ModernGraphics.fillRoundRect(graphics, this.panelX, this.panelY,
                    this.panelWidth, this.panelHeight, panelCornerRadius(), panelBackground());
            // The border thickness follows the dynamic UI scale, so its
            // weight relative to the panel stays identical at every
            // window size (never thick on one size, faint on another).
            ModernGraphics.strokeRoundRect(graphics, this.panelX + ui(1.0F), this.panelY + ui(1.0F),
                    this.panelWidth - ui(2.0F), this.panelHeight - ui(2.0F),
                    panelCornerRadius() - 1.0F, ui(1.5F), panelStrokeColor());
        }
        renderContent(graphics, mouseX, mouseY, partialTick);
        renderWidgetsLayer(graphics, mouseX, mouseY, partialTick);
        renderStatus(graphics);
    }

    /**
     * The window panel of the screen. Screens with their own visual
     * theme (the team chat) override these three to repaint the panel
     * without touching the shared pipeline.
     */
    protected int panelBackground() {
        return ModernTheme.PANEL_BG;
    }

    protected int panelStrokeColor() {
        return ModernTheme.STROKE;
    }

    protected float panelCornerRadius() {
        return ModernTheme.RADIUS_PANEL;
    }

    /**
     * The dim overlay painted over the blurred background. Screens with
     * their own visual language deepen it (the vanilla pixel style uses
     * a heavier night overlay).
     */
    protected int dimOverlayColor() {
        return ModernTheme.DIM_OVERLAY;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // the panel draws its own dim background
    }

    protected void renderStatus(GuiGraphics graphics) {
        if (this.status.isEmpty()) {
            return;
        }
        long age = System.currentTimeMillis() - this.statusTime;
        float target = age > 3500L ? 0.0F : 1.0F;
        this.statusAlpha = Mth.lerp(0.2F, this.statusAlpha, target);
        if (this.statusAlpha < 0.02F) {
            return;
        }
        int color = ModernButton.blend((this.statusColor & 0x00FFFFFF), this.statusColor, this.statusAlpha);
        ModernFont font = ModernFont.get();
        font.drawCentered(graphics, this.status,
                this.panelX + this.panelWidth * 0.5F,
                this.panelY + this.panelHeight - ui(26.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), color);
    }

    protected void showStatus(String text, int color) {
        this.status = text;
        this.statusColor = color;
        this.statusTime = System.currentTimeMillis();
        this.statusAlpha = 1.0F;
    }

    protected void drawTitle(GuiGraphics graphics, String title, String subtitle) {
        ModernFont font = ModernFont.get();
        float centerX = this.panelX + this.panelWidth * 0.5F;
        font.drawCentered(graphics, title, centerX, this.panelY + ui(24.0F),
                ModernTheme.fs(ModernTheme.FONT_TITLE), ModernTheme.TEXT);
        if (subtitle != null && !subtitle.isEmpty()) {
            font.drawCentered(graphics, subtitle, centerX, this.panelY + ui(42.0F),
                    ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_DIM);
        }
    }

    protected void drawFooter(GuiGraphics graphics, String text) {
        ModernFont.get().drawCentered(graphics, text,
                this.panelX + this.panelWidth * 0.5F,
                this.panelY + this.panelHeight - ui(12.0F),
                ModernTheme.fs(ModernTheme.FONT_SMALL), ModernTheme.TEXT_HINT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
