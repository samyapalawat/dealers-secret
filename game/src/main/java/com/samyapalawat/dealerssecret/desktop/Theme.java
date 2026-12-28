package com.samyapalawat.dealerssecret.desktop;

import java.awt.Color;
import java.awt.Font;

final class Theme {
    // Window
    static final int WINDOW_WIDTH = 1100;
    static final int WINDOW_HEIGHT = 720;

    // Board
    static final int CARDS_PER_HAND = 5;
    static final int BOARD_WIDTH = 700;
    static final int BOARD_HEIGHT = 220;

    // Appearance

    //Card
    static final int CARD_CORNER_RADIUS = 12;
    static final int CARD_TEXT_INSET = 12;
    static final int CARD_LABEL_BASELINE = 24;

    static final float CARD_BORDER_WIDTH = 1f;
    static final float CARD_SELECTED_BORDER_WIDTH = 3f;

    //Tracker
    static final int TRACKER_SEGMENT_HEIGHT = 8;
    static final int TRACKER_SEGMENT_GAP = 4;
    static final int TRACKER_CORNER_RADIUS = 8;

    //Content Panel
    static final int CONTENT_HEIGHT = 180;

    // Animation
    static final int SWAP_HIGHLIGHT_MS = 400;

    // Palette
    static final Color BACKGROUND = new Color(0x141B26);
    static final Color SURFACE = new Color(0x202B3B);
    static final Color SURFACE_RAISED = new Color(0x263246);

    static final Color GOLD = new Color(0xD7B77B);
    static final Color TEXT = new Color(0xF7F3EC);
    static final Color MUTED = new Color(0xA8B7C9);
    static final Color BORDER = new Color(0x3D4959);

    static final Color CARD = new Color(0xF7F3EC);
    static final Color CARD_TEXT = new Color(0x1E2733);
    static final Color CARD_RED = new Color(0xB44448);

    static final Color BUTTON_DISABLED = new Color(0x344154);
    static final Color BUTTON_DISABLED_TEXT = new Color(0xB9C5D4);

    // Spacing scale
    static final int XS = 4;
    static final int SM = 8;
    static final int MD = 16;
    static final int LG = 24;
    static final int XL = 32;

    // Card dimensions
    static final int CARD_WIDTH = 112;
    static final int CARD_HEIGHT = 160;
    static final int CARD_GAP = 16;

    // Typography
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    static final Font HEADING = new Font("SansSerif", Font.BOLD, 18);
    static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    static final Font LABEL = new Font("SansSerif", Font.BOLD, 12);
    static final Font CARD_RANK = new Font("Serif", Font.BOLD, 40);
    static final Font CARD_SUIT = new Font("Serif", Font.PLAIN, 30);

    //Constants
    static final String VIEW_INSTRUCTIONS = "instructions";
    static final String VIEW_RESULTS = "results";
    static final String VIEW_HISTORY = "history";
    static final String VIEW_GUESS = "guess";

    private Theme() {}
}