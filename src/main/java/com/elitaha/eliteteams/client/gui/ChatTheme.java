package com.elitaha.eliteteams.client.gui;

/**
 * One complete visual design of the team chat screen: the window panel,
 * the players list, the conversation, the widgets and every floating
 * element of that screen. All five designs live in ChatThemes; the
 * active one is a purely local preference of the player (see
 * ClientThemeStore).
 *
 * The field order of the constructor (and of every theme definition):
 * name - panel (background, stroke, radius) - section surfaces
 * (sidebar, chat area, navbar) - cards (background, hover, radius) and
 * bubbles - message input and reply bar - buttons - accent - text
 * tones - lines, scrollbar and popups - the header accent detail - the
 * vanilla layout flag.
 *
 * The vanilla layout flag marks the one design that is not a recolor of
 * the shared messenger layout but a complete classic-Minecraft rebuild
 * of the screen (VanillaChatScreen): stone and wood pixel panels with
 * hard borders and 3D bevels, square message plates and pixel faces. The
 * other flag values are the marker only - every color of that rebuild
 * lives in VanillaStyle.
 */
public final class ChatTheme {
    public final String name;

    // The window panel of the screen
    public final int panelBg;
    public final int panelStroke;
    public final float panelRadius;

    // Section surfaces: the players list, the conversation and the
    // bottom navigation strip
    public final int sidebarBg;
    public final int chatAreaBg;
    public final int navbarBg;

    // Member cards, the section surfaces and the member drawer: the
    // corner radius shared by every card-like surface of the design
    public final int cardBg;
    public final int cardBgHover;
    public final float cardRadius;
    public final int bubbleIncoming;
    public final float bubbleRadius;
    // An optional stroke around the own (outgoing) bubbles, 0 = none
    public final int bubbleOutgoingStroke;

    // The message box and the reply bar above it
    public final int inputBg;
    public final int inputIdleStroke;
    public final int inputActiveStroke;
    public final float inputRadius;
    public final int replyBarBg;
    public final float replyBarRadius;

    // Regular buttons
    public final int buttonBg;
    public final int buttonBgHover;
    public final int buttonBgPressed;
    public final float buttonRadius;
    public final int disabledBg;

    // The accent (the send button and every live interaction)
    public final int accent;
    public final int accentHover;
    public final int accentPressed;
    public final int textOnAccent;

    // Text tones
    public final int text;
    public final int textDim;
    public final int labelHint;
    public final int systemLabel;

    // Lines, the scrollbar and the command suggestion popup
    public final int stroke;
    public final int scrollTrack;
    public final int scrollThumb;
    public final int popupBg;

    // A small colored underline under the team name in the header:
    // width 0 = none, a negative width = the full header width
    public final int headerAccent;
    public final float headerAccentWidth;

    // True only for the Vanilla design: the screen swaps its whole
    // layout for the pixel rebuild instead of recoloring the shared one
    public final boolean vanillaLayout;

    public ChatTheme(String name,
                     int panelBg, int panelStroke, float panelRadius,
                     int sidebarBg, int chatAreaBg, int navbarBg,
                     int cardBg, int cardBgHover, float cardRadius,
                     int bubbleIncoming, float bubbleRadius, int bubbleOutgoingStroke,
                     int inputBg, int inputIdleStroke, int inputActiveStroke,
                     float inputRadius, int replyBarBg, float replyBarRadius,
                     int buttonBg, int buttonBgHover, int buttonBgPressed,
                     float buttonRadius, int disabledBg,
                     int accent, int accentHover, int accentPressed, int textOnAccent,
                     int text, int textDim, int labelHint, int systemLabel,
                     int stroke, int scrollTrack, int scrollThumb, int popupBg,
                     int headerAccent, float headerAccentWidth, boolean vanillaLayout) {
        this.name = name;
        this.panelBg = panelBg;
        this.panelStroke = panelStroke;
        this.panelRadius = panelRadius;
        this.sidebarBg = sidebarBg;
        this.chatAreaBg = chatAreaBg;
        this.navbarBg = navbarBg;
        this.cardBg = cardBg;
        this.cardBgHover = cardBgHover;
        this.cardRadius = cardRadius;
        this.bubbleIncoming = bubbleIncoming;
        this.bubbleRadius = bubbleRadius;
        this.bubbleOutgoingStroke = bubbleOutgoingStroke;
        this.inputBg = inputBg;
        this.inputIdleStroke = inputIdleStroke;
        this.inputActiveStroke = inputActiveStroke;
        this.inputRadius = inputRadius;
        this.replyBarBg = replyBarBg;
        this.replyBarRadius = replyBarRadius;
        this.buttonBg = buttonBg;
        this.buttonBgHover = buttonBgHover;
        this.buttonBgPressed = buttonBgPressed;
        this.buttonRadius = buttonRadius;
        this.disabledBg = disabledBg;
        this.accent = accent;
        this.accentHover = accentHover;
        this.accentPressed = accentPressed;
        this.textOnAccent = textOnAccent;
        this.text = text;
        this.textDim = textDim;
        this.labelHint = labelHint;
        this.systemLabel = systemLabel;
        this.stroke = stroke;
        this.scrollTrack = scrollTrack;
        this.scrollThumb = scrollThumb;
        this.popupBg = popupBg;
        this.headerAccent = headerAccent;
        this.headerAccentWidth = headerAccentWidth;
        this.vanillaLayout = vanillaLayout;
    }
}
