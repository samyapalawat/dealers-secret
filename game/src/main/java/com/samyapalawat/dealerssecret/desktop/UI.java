package com.samyapalawat.dealerssecret.desktop;

import com.samyapalawat.dealerssecret.domain.*;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: UI.java
 * File Description: Builds the Swing window and displays cards, buttons, and messages.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 12/9/26       sp       created GUI window, dubugging
 * 12/13/26      sp       updated headers and comments
 */

import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;

public class UI {

    private GameController controller;

    private JFrame frame;
    private JButton[] cardButtons;

    private JButton submitButton;
    private JButton nextButton;
    private JButton historyButton;
    private JButton guessButton;

    private JLabel roundLabel;
    private JLabel scoreLabel;
    private JLabel actionLabel;

    public UI(GameController controller) {
        this.controller = controller;
        buildWindow();
    }

    private void buildWindow() {

        // Main window
        frame = new JFrame("The Dealer's Secret");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 400);
        frame.setLayout(new BorderLayout(10, 10));

        // Top panel: title, round, score, feedback
        JPanel topPanel =
            new JPanel(new GridLayout(1, 4));

        JLabel titleLabel =
            new JLabel("The Dealer's Secret");

        roundLabel = new JLabel("Round: 1");
        scoreLabel = new JLabel("Total Score: 0");
        actionLabel =
            new JLabel("Select two cards to swap");

        topPanel.add(titleLabel);
        topPanel.add(roundLabel);
        topPanel.add(scoreLabel);
        topPanel.add(actionLabel);

        // Center panel: five clickable cards
        JPanel cardPanel =
            new JPanel(new GridLayout(1, 5, 10, 0));

        cardButtons = new JButton[5];

        for (int i = 0; i < 5; i++) {

            cardButtons[i] = new JButton();

            // keep the index for this button when it gets clicked
            final int index = i;

            cardButtons[i].addActionListener(
                e -> controller.handleCardClick(index)
            );

            cardButtons[i].setEnabled(false);
            cardPanel.add(cardButtons[i]);
        }

        // Bottom panel: game controls
        JPanel bottomPanel = new JPanel();

        submitButton = new JButton("Submit Hand");
        nextButton = new JButton("Next Round");
        historyButton = new JButton("History");
        guessButton = new JButton("Guess Rule");

        // Connect buttons to the controller
        submitButton.addActionListener(
            e -> controller.submitHand()
        );

        nextButton.addActionListener(
            e -> controller.nextRound()
        );

        historyButton.addActionListener(
            e -> controller.showHistory()
        );

        guessButton.addActionListener(
            e -> controller.guessRule()
        );

        // Initial button states
        submitButton.setEnabled(false);
        nextButton.setEnabled(false);
        guessButton.setEnabled(false);

        bottomPanel.add(submitButton);
        bottomPanel.add(nextButton);
        bottomPanel.add(historyButton);
        bottomPanel.add(guessButton);

        // Assemble the window
        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(cardPanel, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Display the player's five cards
    public void displayHand(ArrayList<Card> hand) {

        for (int i = 0; i < 5; i++) {
            cardButtons[i].setText(
                hand.get(i).toString()
            );
        }
    }

    // Update round number
    public void updateRound(int roundNumber) {
        roundLabel.setText(
            "Round: " + roundNumber
        );
    }

    // Update total score
    public void updateScore(int totalScore) {
        scoreLabel.setText(
            "Total Score: " + totalScore
        );
    }

    // Enable or disable card selection
    public void setCardsEnabled(boolean enabled) {

        for (int i = 0; i < 5; i++) {
            cardButtons[i].setEnabled(enabled);
        }
    }

    // Highlight a selected card
    public void highlightCard(int selectedIndex) {

        for (int i = 0; i < 5; i++) {

            if (i == selectedIndex) {
                cardButtons[i].setBorder(
                    BorderFactory.createLineBorder(
                        Color.BLACK, 5
                    )
                );
            } else {
                cardButtons[i].setBorder(
                    BorderFactory.createLineBorder(
                        Color.GRAY, 1
                    )
                );
            }
        }

        if (selectedIndex >= 0) {
            actionLabel.setText(
                "Selected card " + (selectedIndex + 1)
            );
        } else {
            actionLabel.setText(
                "Select two cards to swap"
            );
        }
    }

    // show both card positions that were swapped, without animation
    public void showSwap(int first, int second) {

        cardButtons[first].setBorder(
            BorderFactory.createLineBorder(
                Color.DARK_GRAY, 5
            )
        );

        cardButtons[second].setBorder(
            BorderFactory.createLineBorder(
                Color.DARK_GRAY, 5
            )
        );

        actionLabel.setText(
            "Swapped " + (first + 1)
            + " ↔ " + (second + 1)
        );
    }

    // Update the feedback message
    public void setActionText(String text) {
        actionLabel.setText(text);
    }

    // Enable or disable Submit Hand
    public void setSubmitEnabled(boolean enabled) {
        submitButton.setEnabled(enabled);
    }

    // Enable or disable Next Round
    public void setNextEnabled(boolean enabled) {
        nextButton.setEnabled(enabled);
    }

    // Enable or disable Guess Rule
    public void setGuessEnabled(boolean enabled) {
        guessButton.setEnabled(enabled);
    }

    // Display a message
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
            frame, message
        );
    }

    // show the saved deals, player orders, and dealer orders
    public void showHistory(
        ArrayList<RoundRecord> history
    ) {

        if (history.isEmpty()) {
            showMessage("No completed rounds yet.");
            return;
        }

        StringBuilder text = new StringBuilder();

        for (RoundRecord round : history) {

            text.append("Round ")
                .append(round.getRoundNumber())
                .append("\n");

            text.append("Dealt:  ")
                .append(round.getOriginalHand())
                .append("\n");

            text.append("Player: ")
                .append(round.getPlayerOrder())
                .append("\n");

            text.append("Dealer: ")
                .append(round.getDealerOrder())
                .append("\n");

            text.append("Correct Pairs: ")
                .append(
                    round.getScore().getPairwisePoints()
                )
                .append("/10\n");

            text.append("Exact Positions: ")
                .append(
                    round.getScore().getExactPositions()
                )
                .append("/5\n");

            if (round.getRoundNumber() <= 6) {

                text.append("Points Earned: ")
                    .append(
                        round.getScore().getPairwisePoints()
                    )
                    .append("\n");

            } else {
                text.append(
                    "Investigation: 0 points earned\n"
                );
            }

            text.append("\n");
        }

        JTextArea area = new JTextArea(
            text.toString(), 18, 45
        );

        area.setEditable(false);
        area.setCaretPosition(0);

        JOptionPane.showMessageDialog(
            frame,
            new JScrollPane(area),
            "Round History",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // let the player choose a full suit order and parity rule
    public void showGuessDialog() {

        // Suit dropdowns
        JComboBox<Card.Suit> first =
            new JComboBox<>(Card.Suit.values());

        JComboBox<Card.Suit> second =
            new JComboBox<>(Card.Suit.values());

        JComboBox<Card.Suit> third =
            new JComboBox<>(Card.Suit.values());

        JComboBox<Card.Suit> fourth =
            new JComboBox<>(Card.Suit.values());

        // Parity dropdown
        JComboBox<DealerSecret.ParityRule> parity =
            new JComboBox<>(
                DealerSecret.ParityRule.values()
            );

        // Begin with four different suits
        first.setSelectedIndex(0);
        second.setSelectedIndex(1);
        third.setSelectedIndex(2);
        fourth.setSelectedIndex(3);

        // Arrange input fields
        JPanel panel =
            new JPanel(new GridLayout(5, 2, 6, 6));

        panel.add(
            new JLabel("1st suit (highest priority):")
        );
        panel.add(first);

        panel.add(new JLabel("2nd suit:"));
        panel.add(second);

        panel.add(new JLabel("3rd suit:"));
        panel.add(third);

        panel.add(
            new JLabel("4th suit (lowest priority):")
        );
        panel.add(fourth);

        panel.add(new JLabel("Parity rule:"));
        panel.add(parity);

        // Collect a valid guess
        while (true) {

            int choice = JOptionPane.showConfirmDialog(
                frame,
                panel,
                "Final Rule Guess",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            Card.Suit[] guessedOrder = {
                (Card.Suit) first.getSelectedItem(),
                (Card.Suit) second.getSelectedItem(),
                (Card.Suit) third.getSelectedItem(),
                (Card.Suit) fourth.getSelectedItem()
            };

            // each suit must be used once in the guess
            boolean duplicate = false;

            for (int i = 0; i < 4; i++) {
                for (int j = i + 1; j < 4; j++) {
                    if (guessedOrder[i] == guessedOrder[j]) {
                        duplicate = true;
                    }
                }
            }

            if (duplicate) {

                showMessage(
                    "Choose each suit exactly once."
                );

            } else {

                DealerSecret.ParityRule guessedParity =
                    (DealerSecret.ParityRule)
                        parity.getSelectedItem();

                controller.submitRuleGuess(
                    guessedOrder, guessedParity
                );

                return;
            }
        }
    }
}
