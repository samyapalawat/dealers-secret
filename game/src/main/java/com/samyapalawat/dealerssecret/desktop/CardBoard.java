package com.samyapalawat.dealerssecret.desktop;

import com.samyapalawat.dealerssecret.domain.Card;

import javax.swing.JPanel;
import java.util.List;
import java.util.function.IntConsumer;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.*;
import javax.swing.Timer;

public final class CardBoard extends JPanel {

    private final IntConsumer onCardSelected;


    private List<Card> hand = List.of();
    private int firstSelected = -1;
    private int secondSelected = -1;

    private int swapFirst = -1;
    private int swapSecond = -1;
    private Timer swapTimer;

    public CardBoard(IntConsumer onCardSelected) {
        this.onCardSelected = onCardSelected;
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(Theme.BOARD_WIDTH, Theme.BOARD_HEIGHT));
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                requestFocusInWindow();

                // End only the temporary flash; never discard the next click.
                if (swapTimer != null) {
                    swapTimer.stop();
                }
                swapFirst = -1;
                swapSecond = -1;

                int index = cardIndexAt(e.getX(), e.getY());
                if (index >= 0) {
                    onCardSelected.accept(index);
                } else {
                    repaint();
                }
            }
        });
    
    }


    private Rectangle cardBounds(int index) {
        int rowWidth = Theme.CARDS_PER_HAND * Theme.CARD_WIDTH
             + (Theme.CARDS_PER_HAND - 1) * Theme.CARD_GAP;

        int startX = (getWidth() - rowWidth) / 2;
        int startY = (getHeight() - Theme.CARD_HEIGHT) / 2;

        int x = startX + index * (Theme.CARD_WIDTH + Theme.CARD_GAP);

        return new Rectangle(
            x, startY,
            Theme.CARD_WIDTH,
            Theme.CARD_HEIGHT
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        for (int i = 0; i < hand.size(); i++) {
            boolean highlighted = i == firstSelected || i == secondSelected
                || i == swapFirst || i == swapSecond;
            drawCard(g2, hand.get(i), cardBounds(i), highlighted);
        }

        g2.dispose();
    }


    private void drawCard(Graphics2D g, Card card, Rectangle bounds, boolean selected) {
        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;

        // Card background
        g.setColor(Theme.CARD);
        g.fillRoundRect(x, y, w, h, Theme.CARD_CORNER_RADIUS, Theme.CARD_CORNER_RADIUS);

        // Selection border
        g.setStroke(new BasicStroke(selected ? Theme.CARD_SELECTED_BORDER_WIDTH : Theme.CARD_BORDER_WIDTH));
        g.setColor(selected ? Theme.GOLD : Theme.BORDER);
        g.drawRoundRect(x, y, w, h, Theme.CARD_CORNER_RADIUS, Theme.CARD_CORNER_RADIUS);

        // Suit color
        boolean red = card.getSuit() == Card.Suit.HEARTS || card.getSuit() == Card.Suit.DIAMONDS;

        g.setColor(red ? Theme.CARD_RED : Theme.CARD_TEXT);

        // Card text: reuse Card.toString()
        String label = card.toString();
        String symbol = card.getSuit().getSymbol();

        // Upper-left rank and suit
        g.setFont(Theme.BODY);
        g.drawString(label, x + Theme.CARD_TEXT_INSET, y + Theme.CARD_LABEL_BASELINE);

        // Large center suit
        g.setFont(Theme.CARD_SUIT);
        FontMetrics metrics = g.getFontMetrics();

        int symbolWidth = metrics.stringWidth(symbol);
        int symbolX = x + (w - symbolWidth) / 2;
        int symbolY = y + (h - metrics.getHeight()) / 2 + metrics.getAscent();

        g.drawString(symbol, symbolX, symbolY);

        // Lower-right rank and suit
        g.setFont(Theme.BODY);
        FontMetrics labelMetrics = g.getFontMetrics();

        g.drawString(
            label,
            x + w - labelMetrics.stringWidth(label) - Theme.CARD_TEXT_INSET,
            y + h - Theme.CARD_TEXT_INSET
        );
    }


    private int cardIndexAt(int x, int y) {
        for (int i = 0; i < hand.size(); i++) {
            if (cardBounds(i).contains(x, y)) {
                return i;
            }
        }

        return -1;
    }

    public void setHand(List<Card> hand) {
        this.hand = List.copyOf(hand);
        repaint();
    }

    public void setSelectedCards(int first, int second) {
        firstSelected = first;
        secondSelected = second;
        repaint();
    }


    public void showSwap(int first, int second, List<Card> updatedHand) {
        if (swapTimer != null) {
            swapTimer.stop();
        }

        setHand(updatedHand);


        swapFirst = first;
        swapSecond = second;

        repaint();

        swapTimer = new Timer(Theme.SWAP_HIGHLIGHT_MS, e -> {
            swapFirst = -1;
            swapSecond = -1;
            repaint();
        });

        swapTimer.setRepeats(false);
        swapTimer.start();
    }




}