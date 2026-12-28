package com.samyapalawat.dealerssecret.desktop;
import com.samyapalawat.dealerssecret.domain.*;



import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public final class UI extends JFrame {

    private final Session session;
    private final CardBoard cardBoard;

    private JLabel scoreLabel;
    private JLabel roundLabel;
    private JLabel phaseLabel;
    private JLabel resultsHeading;
    private JLabel pointsLabel;
    private JLabel playerOrderLabel;
    private JLabel dealerOrderLabel;
    private JLabel accuracyLabel;
    private JLabel guessErrorLabel;
    private JLabel finalOutcomeLabel;
    private JLabel finalBonusLabel;
    private JLabel finalScoreLabel;

    private JPanel[] roundSegments;
    private JPanel contentPanel;
    private JPanel historyList;

    private CardLayout contentLayout;


    private JButton submitButton;
    private JButton nextRoundButton;
    private JButton guessButton;
    private JButton historyButton;
    private JButton swapButton;

    private int firstSelected = -1;
    private int secondSelected = -1;



    private JComboBox<Card.Suit>[] suitSelectors;
    private JComboBox<DealerSecret.ParityRule> paritySelector;

    public UI(Session session) {
        this.session = session;

        setTitle("The Dealer's Secret");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardBoard = new CardBoard(this::onCardSelected);
        cardBoard.setHand(session.getPlayerHand());

        setContentPane(buildLayout());

        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);

        refreshUI();

        // The board takes keyboard focus when a card is clicked.
        // Binding Space to the focused board avoids button/dropdown focus conflicts.
        cardBoard.getInputMap(JComponent.WHEN_FOCUSED).put(
            KeyStroke.getKeyStroke("pressed SPACE"), "activateSwap"
        );
        cardBoard.getActionMap().put("activateSwap", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (swapButton.isEnabled()) {
                    swapButton.doClick();
                }
            }
        });
        setVisible(true);
    }

    // Explicit renderer keeps text legible on macOS light native combo boxes.
    private <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(Theme.BODY);
        combo.setBackground(Theme.CARD);
        combo.setForeground(Theme.CARD_TEXT);
        combo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(value == null ? "" : value.toString());
            label.setOpaque(true);
            label.setFont(Theme.BODY);
            label.setBackground(isSelected && index >= 0
                ? Theme.SURFACE_RAISED : Theme.CARD);
            label.setForeground(isSelected && index >= 0
                ? Theme.TEXT : Theme.CARD_TEXT);
            label.setBorder(BorderFactory.createEmptyBorder(
                Theme.XS, Theme.SM, Theme.XS, Theme.SM
            ));
            return label;
        });
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFont(Theme.BODY);
        button.setBackground(primary ? Theme.GOLD : Theme.SURFACE_RAISED);
        button.setForeground(primary ? Theme.BACKGROUND : Theme.TEXT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(
            Theme.SM, Theme.MD, Theme.SM, Theme.MD
        ));
    }
    // Build Interface Layout
    private JPanel buildLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BACKGROUND);

        // Container for the top (header and round tracker)
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Theme.BACKGROUND);

        top.add(buildHeader());
        top.add(buildRoundTracker());

        // Container for the center (card board and content panel)
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Theme.BACKGROUND);

        center.add(cardBoard, BorderLayout.CENTER);
        center.add(buildContentPanel(), BorderLayout.SOUTH);

        

        // Assemble the main layout
        mainPanel.add(top, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        mainPanel.add(buildControls(), BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(
            Theme.LG,
            Theme.XL,
            Theme.LG,
            Theme.XL
        ));

        JLabel title = new JLabel("The Dealer's Secret");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);

        scoreLabel = new JLabel(String.valueOf(session.getTotalScore()));
        scoreLabel.setFont(Theme.HEADING);
        scoreLabel.setForeground(Theme.GOLD);

        header.add(title, BorderLayout.WEST);
        header.add(scoreLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel buildRoundTracker() {
        JPanel tracker = new JPanel(new BorderLayout());
        tracker.setBackground(Theme.SURFACE);
        tracker.setBorder(BorderFactory.createEmptyBorder(
            Theme.MD, Theme.MD, Theme.MD, Theme.MD
        ));

        // Round number and phase
        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);

        roundLabel = new JLabel(
            "Round " + session.getRoundNumber() + " of " + session.getTotalRounds()
        );
        roundLabel.setFont(Theme.BODY);
        roundLabel.setForeground(Theme.TEXT);

        phaseLabel = new JLabel(
            session.getRoundNumber() <= session.getScoringRounds()
                ? "Scoring phase"
                : "Investigation phase"
        );
        phaseLabel.setFont(Theme.LABEL);
        phaseLabel.setForeground(Theme.GOLD);

        labels.add(roundLabel, BorderLayout.WEST);
        labels.add(phaseLabel, BorderLayout.EAST);

        // Progress segments
        int totalRounds = session.getTotalRounds();
        roundSegments = new JPanel[totalRounds];

        JPanel progress = new JPanel(
            new GridLayout(1, totalRounds, Theme.TRACKER_SEGMENT_GAP, 0)
        );
        progress.setOpaque(false);

        for (int i = 0; i < totalRounds; i++) {
            JPanel segment = new JPanel();
            segment.setBackground(
                i < session.getRoundNumber() ? Theme.GOLD : Theme.BORDER
            );
            segment.setPreferredSize(new Dimension(
                0, Theme.TRACKER_SEGMENT_HEIGHT
            ));

            roundSegments[i] = segment;
            progress.add(segment);
        }

        tracker.add(labels, BorderLayout.NORTH);
        tracker.add(progress, BorderLayout.SOUTH);

        return tracker;
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new BorderLayout());
        controls.setBackground(Theme.BACKGROUND);
        controls.setBorder(BorderFactory.createEmptyBorder(
            Theme.MD, Theme.XL, Theme.LG, Theme.XL
        ));

        // Secondary actions (left)
        JPanel secondary = new JPanel(new FlowLayout(
            FlowLayout.LEFT, Theme.SM, 0
        ));
        secondary.setOpaque(false);

        historyButton = new JButton("History");
        guessButton = new JButton("Guess Rule");

        styleButton(historyButton, false);
        styleButton(guessButton, false);

        historyButton.addActionListener(e -> showHistoryPanel());
        guessButton.addActionListener(e -> showGuessPanel());

        secondary.add(historyButton);
        secondary.add(guessButton);

        // Primary actions (right)
        JPanel primary = new JPanel(new FlowLayout(
            FlowLayout.RIGHT, Theme.SM, 0
        ));
        primary.setOpaque(false);

        nextRoundButton = new JButton("Next Round");
        submitButton = new JButton("Submit Hand");

        styleButton(nextRoundButton, false);
        styleButton(submitButton, true);

        nextRoundButton.addActionListener(e -> nextRound());
        submitButton.addActionListener(e -> submitHand());

        swapButton = new JButton("Swap Cards");
        styleButton(swapButton, false);
        swapButton.addActionListener(e -> swapSelectedCards());

        primary.add(nextRoundButton);
        primary.add(swapButton);
        primary.add(submitButton);
        

        // Assemble controls
        controls.add(secondary, BorderLayout.WEST);
        controls.add(primary, BorderLayout.EAST);

        return controls;
    }

    // Switchable layout panel for instructions, results, history, and guess
    private JPanel buildContentPanel() {
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        contentPanel.setBackground(Theme.SURFACE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(
            Theme.MD, Theme.MD, Theme.MD, Theme.MD
        ));
        contentPanel.setPreferredSize(
            new Dimension(Theme.BOARD_WIDTH, Theme.CONTENT_HEIGHT)
        );

        contentPanel.add(buildInstructionsPanel(), "instructions");
        contentPanel.add(buildResultsPanel(), "results");
        contentPanel.add(buildHistoryPanel(), "history");
        contentPanel.add(buildGuessPanel(), "guess");
        contentPanel.add(buildFinalResultsPanel(), "final");

        return contentPanel;
    }
    
    private JPanel buildInstructionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel heading = new JLabel("Round details");
        heading.setFont(Theme.HEADING);
        heading.setForeground(Theme.TEXT);

        JLabel instructions = new JLabel(
            "Select two cards to swap their positions. Submit when you're ready."
        );
        instructions.setFont(Theme.BODY);
        instructions.setForeground(Theme.MUTED);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(instructions, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildResultRow(String description, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JLabel label = new JLabel(description);
        label.setFont(Theme.LABEL);
        label.setForeground(Theme.MUTED);

        value.setFont(Theme.BODY);
        value.setForeground(Theme.TEXT);

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);

        return row;
    }

    private JPanel buildResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        // Heading and earned points
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        resultsHeading = new JLabel("Round results");
        resultsHeading.setFont(Theme.HEADING);
        resultsHeading.setForeground(Theme.TEXT);

        pointsLabel = new JLabel();
        pointsLabel.setFont(Theme.HEADING);
        pointsLabel.setForeground(Theme.GOLD);

        top.add(resultsHeading, BorderLayout.WEST);
        top.add(pointsLabel, BorderLayout.EAST);

        // Round details
        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        playerOrderLabel = new JLabel();
        dealerOrderLabel = new JLabel();
        accuracyLabel = new JLabel();

        details.add(buildResultRow("Your arrangement", playerOrderLabel));
        details.add(buildResultRow("Dealer's arrangement", dealerOrderLabel));

        accuracyLabel.setFont(Theme.LABEL);
        accuracyLabel.setForeground(Theme.MUTED);
        details.add(accuracyLabel);

        panel.add(top, BorderLayout.NORTH);
        panel.add(details, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel heading = new JLabel("Round history");
        heading.setFont(Theme.HEADING);
        heading.setForeground(Theme.TEXT);

        historyList = new JPanel();
        historyList.setLayout(new BoxLayout(historyList, BoxLayout.Y_AXIS));
        historyList.setBackground(Theme.SURFACE);

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.SURFACE);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    @SuppressWarnings("unchecked")
    private JPanel buildGuessPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        // Heading
        JLabel heading = new JLabel("Guess the dealer's rule");
        heading.setFont(Theme.HEADING);
        heading.setForeground(Theme.TEXT);

        // Input container
        JPanel inputs = new JPanel(new GridLayout(
            2, 1, Theme.SM, Theme.SM
        ));
        inputs.setOpaque(false);

        // Suit priority selectors
        JPanel suits = new JPanel(new GridLayout(
            1, Card.Suit.values().length, Theme.SM, 0
        ));
        suits.setOpaque(false);

        suitSelectors = new JComboBox[Card.Suit.values().length];

        for (int i = 0; i < suitSelectors.length; i++) {
            JComboBox<Card.Suit> selector =
                new JComboBox<>(Card.Suit.values());

            styleComboBox(selector);
            selector.setSelectedIndex(i);

            suitSelectors[i] = selector;
            suits.add(selector);
        }

        // Parity selector
        paritySelector = new JComboBox<>(
            DealerSecret.ParityRule.values()
        );
        styleComboBox(paritySelector);

        inputs.add(suits);
        inputs.add(paritySelector);

        // Inline validation message
        guessErrorLabel = new JLabel(" ");
        guessErrorLabel.setFont(Theme.LABEL);
        guessErrorLabel.setForeground(Theme.CARD_RED);

        // Submit button
        JButton submitGuess = new JButton("Submit Final Guess");
        styleButton(submitGuess, true);
        submitGuess.addActionListener(e -> submitRuleGuess());

        // Bottom section
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(guessErrorLabel, BorderLayout.NORTH);
        bottom.add(submitGuess, BorderLayout.SOUTH);

        // Assemble panel
        panel.add(heading, BorderLayout.NORTH);
        panel.add(inputs, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }
        

    private JPanel buildFinalResultsPanel() {
        JPanel panel = new JPanel(new GridLayout(
            4, 1, Theme.SM, Theme.SM
        ));
        panel.setOpaque(false);

        JLabel heading = new JLabel("Game complete");
        heading.setFont(Theme.HEADING);
        heading.setForeground(Theme.TEXT);

        finalOutcomeLabel = new JLabel();
        finalOutcomeLabel.setFont(Theme.BODY);
        finalOutcomeLabel.setForeground(Theme.TEXT);

        finalBonusLabel = new JLabel();
        finalBonusLabel.setFont(Theme.BODY);
        finalBonusLabel.setForeground(Theme.MUTED);

        finalScoreLabel = new JLabel();
        finalScoreLabel.setFont(Theme.HEADING);
        finalScoreLabel.setForeground(Theme.GOLD);

        panel.add(heading);
        panel.add(finalOutcomeLabel);
        panel.add(finalBonusLabel);
        panel.add(finalScoreLabel);

        return panel;
    }


    // Game actions
    private void onCardSelected(int index) {
        if (session.isRoundSubmitted() || session.isGameOver()) {
            return;
        }

        if (index == firstSelected) {
            firstSelected = secondSelected;
            secondSelected = -1;
        } else if (index == secondSelected) {
            secondSelected = -1;
        } else if (firstSelected == -1) {
            firstSelected = index;
        } else if (secondSelected == -1) {
            secondSelected = index;
        } else {
            return;
        }

        cardBoard.setSelectedCards(firstSelected, secondSelected);
        refreshUI();
    }

    private void swapSelectedCards() {
        if (firstSelected == -1 || secondSelected == -1
                || session.isRoundSubmitted() || session.isGameOver()) {
            return;
        }

        int first = firstSelected;
        int second = secondSelected;

        session.swapCards(first, second);

        firstSelected = -1;
        secondSelected = -1;

        cardBoard.setSelectedCards(-1, -1);
        cardBoard.showSwap(first, second, session.getPlayerHand());

        refreshUI();
    }
    
    private void submitHand() {
        RoundRecord record = session.submitHand();

        firstSelected = -1;
        secondSelected = -1;
        cardBoard.setSelectedCards(-1, -1);

        showResults(record);
        refreshUI();
    }
    
    private void nextRound() {
        session.nextRound();

        firstSelected = -1;
        secondSelected = -1;
        cardBoard.setSelectedCards(-1, -1);
        cardBoard.setHand(session.getPlayerHand());

        contentLayout.show(contentPanel, "instructions");

        refreshUI();
    }
    
    private void submitRuleGuess() {
        Card.Suit[] order = new Card.Suit[suitSelectors.length];

        for (int i = 0; i < suitSelectors.length; i++) {
            order[i] = (Card.Suit) suitSelectors[i].getSelectedItem();
        }

        if (Arrays.stream(order).distinct().count() != order.length) {
            guessErrorLabel.setText("Each suit must appear exactly once.");
            return;
        }

        DealerSecret.ParityRule parity =
            (DealerSecret.ParityRule) paritySelector.getSelectedItem();

        Session.GuessResult result = session.submitRuleGuess(order, parity);

        showFinalResults(result);
        refreshUI();
    }


    // Update the interface
    private void refreshUI() {
        scoreLabel.setText(String.valueOf(session.getTotalScore()));

        roundLabel.setText(
            "Round " + session.getRoundNumber()
            + " of " + session.getTotalRounds()
        );

        phaseLabel.setText(
            session.getRoundNumber() <= session.getScoringRounds()
                ? "Scoring phase"
                : "Investigation phase"
        );

        for (int i = 0; i < roundSegments.length; i++) {
            roundSegments[i].setBackground(
                i < session.getRoundNumber() ? Theme.GOLD : Theme.BORDER
            );
        }

        submitButton.setEnabled(
            !session.isRoundSubmitted() && !session.isGameOver()
        );

        nextRoundButton.setEnabled(
            session.isRoundSubmitted()
            && session.getRoundNumber() < session.getTotalRounds()
            && !session.isGameOver()
        );

        guessButton.setEnabled(
            session.isRoundSubmitted() && !session.isGameOver()
        );

        swapButton.setEnabled(
            firstSelected != -1
            && secondSelected != -1
            && !session.isRoundSubmitted()
            && !session.isGameOver()
        );
    }

    private void showResults(RoundRecord record) {
        Score score = record.getScore();

        int earnedPoints = record.getRoundNumber() <= session.getScoringRounds()
            ? score.getPairwisePoints()
            : 0;

        resultsHeading.setText("Round " + record.getRoundNumber() + " results");
        pointsLabel.setText("+" + earnedPoints + " points");

        playerOrderLabel.setText(record.getPlayerOrder().toString());
        dealerOrderLabel.setText(record.getDealerOrder().toString());

        accuracyLabel.setText(
            "Pairwise accuracy: " + score.getPairwisePoints()
            + "/10     Exact positions: " + score.getExactPositions()
            + "/5"
        );

        contentLayout.show(contentPanel, "results");
    }
    
    private JPanel buildHistoryEntry(RoundRecord record) {
        JPanel entry = new JPanel(new BorderLayout());
        entry.setBackground(Theme.SURFACE_RAISED);
        entry.setBorder(BorderFactory.createEmptyBorder(
            Theme.SM, Theme.MD, Theme.SM, Theme.MD
        ));

        JLabel heading = new JLabel(
            "Round " + record.getRoundNumber()
            + " — " + record.getScore().getPairwisePoints()
            + " pairs, " + record.getScore().getExactPositions() + " exact"
        );
        heading.setFont(Theme.LABEL);
        heading.setForeground(Theme.GOLD);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JLabel player = new JLabel("You: " + record.getPlayerOrder());
        JLabel dealer = new JLabel("Dealer: " + record.getDealerOrder());

        for (JLabel label : new JLabel[]{player, dealer}) {
            label.setFont(Theme.BODY);
            label.setForeground(Theme.TEXT);
        }

        details.add(player);
        details.add(dealer);

        entry.add(heading, BorderLayout.NORTH);
        entry.add(details, BorderLayout.CENTER);

        entry.setAlignmentX(Component.LEFT_ALIGNMENT);
        entry.setMaximumSize(new Dimension(
            Integer.MAX_VALUE,
            entry.getPreferredSize().height
        ));

        return entry;
    }

    private void showHistoryPanel() {
        historyList.removeAll();

        if (session.getHistory().isEmpty()) {
            JLabel empty = new JLabel("No completed rounds yet.");
            empty.setFont(Theme.BODY);
            empty.setForeground(Theme.MUTED);
            historyList.add(empty);
        } else {
            for (RoundRecord record : session.getHistory()) {
                historyList.add(buildHistoryEntry(record));
            }
        }

        historyList.revalidate();
        historyList.repaint();

        contentLayout.show(contentPanel, "history");
    }
    
    private void showGuessPanel() {
        contentLayout.show(contentPanel, "guess");
    }

    private void showFinalResults(Session.GuessResult result) {
        finalOutcomeLabel.setText(
            result.correct() ? "Correct rule guess!" : "Incorrect rule guess."
        );

        finalBonusLabel.setText(
            "Rule discovery bonus: +" + result.bonus() + " points"
        );

        finalScoreLabel.setText(
            "Final score: " + result.totalScore()
        );

        contentLayout.show(contentPanel, "final");
    }

}