/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: GameController.java
 * File Description: Handles the rounds, swaps, scoring, history, and final guess.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, GameUI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 12/8/26       sp       created constructor and basic game logic
 * 12/9/26       sp       connected to UI, debugging
 * 12/13/26      sp       updated headers and comments
 */

import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class GameController {

    private Deck deck;
    private DealerSecret secret;
    private Sorter sorter;
    private ArrayList<RoundRecord> history;
    private GameUI ui;

    private int totalScore;
    private int roundNumber;

    private ArrayList<Card> originalHand;
    private ArrayList<Card> playerHand;

    private int selectedIndex = -1;
    private boolean roundSubmitted = false;
    private boolean gameOver = false;

    // correct final guess bonuses for rounds 1 through 10
    private static final int[] BONUSES = {
        80, 68, 56, 44, 32, 20, 4, 3, 2, 1
    };

    public GameController() {
        deck = new Deck();
        secret = new DealerSecret();
        sorter = new Sorter(secret);
        history = new ArrayList<RoundRecord>();

        totalScore = 0;
        roundNumber = 1;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameController game = new GameController();
            game.startGame();
        });
    }

    // open the UI and start round 1
    public void startGame() {
        ui = new GameUI(this);
        startRound();
    }

    // deal 5 cards and reset the hand for the current round
    public void startRound() {
        if (gameOver || roundNumber > 10) {
            return;
        }

        originalHand = deck.drawHand();
        playerHand = new ArrayList<Card>(originalHand);

        selectedIndex = -1;
        roundSubmitted = false;

        ui.displayHand(playerHand);
        ui.updateRound(roundNumber);
        ui.updateScore(totalScore);

        ui.highlightCard(-1);
        ui.setActionText("Select two cards to swap");

        ui.setCardsEnabled(true);
        ui.setSubmitEnabled(true);
        ui.setNextEnabled(false);
        ui.setGuessEnabled(false);
    }

    // select two card positions and swap them
    public void handleCardClick(int index) {

        if (roundSubmitted || gameOver) {
            return;
        }

        // First card selected
        if (selectedIndex == -1) {
            selectedIndex = index;
            ui.highlightCard(selectedIndex);
            return;
        }

        // Clicking the same card cancels selection
        if (selectedIndex == index) {
            selectedIndex = -1;
            ui.highlightCard(-1);
            return;
        }

        // save the first position before clearing selection
        int firstIndex = selectedIndex;

        // Swap the two cards
        Card temp = playerHand.get(firstIndex);
        playerHand.set(
            firstIndex, playerHand.get(index)
        );
        playerHand.set(index, temp);

        selectedIndex = -1;

        // Refresh and highlight both swapped positions
        ui.displayHand(playerHand);
        ui.highlightCard(-1);
        ui.showSwap(firstIndex, index);
    }

    // sort the hand, calculate the score, and save the round
    public void submitHand() {

        if (roundSubmitted || gameOver) {
            return;
        }

        ArrayList<Card> dealerHand =
            sorter.sortHand(originalHand);

        Score score = new Score(
            playerHand, dealerHand, secret
        );

        // rounds 7-10 are for investigation, so only 1-6 add points
        if (roundNumber <= 6) {
            totalScore += score.getPairwisePoints();
        }

        RoundRecord round = new RoundRecord(
            roundNumber,
            originalHand,
            playerHand,
            dealerHand,
            score
        );

        history.add(round);
        roundSubmitted = true;

        // Update the interface
        ui.setCardsEnabled(false);
        ui.setSubmitEnabled(false);
        ui.setNextEnabled(roundNumber < 10);
        ui.setGuessEnabled(true);

        ui.highlightCard(-1);
        ui.setActionText(
            roundNumber == 10
                ? "Final guess required"
                : "Hand submitted"
        );
        ui.updateScore(totalScore);

        String message =
            "Dealer Order: " + dealerHand
            + "\nCorrect Pairs: "
            + score.getPairwisePoints() + "/10"
            + "\nExact Positions: "
            + score.getExactPositions() + "/5";

        if (roundNumber <= 6) {
            message += "\nRound Points: "
                + score.getPairwisePoints();
        } else {
            message +=
                "\nInvestigation round: 0 points awarded.";
        }

        message += "\nTotal Score: " + totalScore;

        ui.showMessage(message);

        // Final guess is required after round 10
        if (roundNumber == 10) {
            ui.showMessage(
                "Round 10 is complete. You must guess "
                + "the dealer's rule to finish."
            );
            ui.showGuessDialog();
        }
    }

    // Advance to the next round
    public void nextRound() {

        if (!roundSubmitted || gameOver
                || roundNumber >= 10) {
            return;
        }

        roundNumber++;
        startRound();
    }

    // send the saved round history to the UI
    public void showHistory() {
        ui.showHistory(history);
    }

    // Open the final-guess dialog
    public void guessRule() {

        if (!roundSubmitted || gameOver) {
            return;
        }

        ui.showGuessDialog();
    }

    // compare the full guess to the secret and end the game
    public void submitRuleGuess(
        Card.Suit[] guessedOrder,
        DealerSecret.ParityRule guessedParity
    ) {

        if (!roundSubmitted || gameOver) {
            return;
        }

        boolean correct = secret.checkGuess(
            guessedOrder, guessedParity
        );

        int bonus = 0;

        if (correct) {
            bonus = BONUSES[roundNumber - 1];
            totalScore += bonus;
        }

        gameOver = true;

        // Disable gameplay
        ui.setCardsEnabled(false);
        ui.setSubmitEnabled(false);
        ui.setNextEnabled(false);
        ui.setGuessEnabled(false);
        ui.setActionText("Game over");
        ui.updateScore(totalScore);

        String message;

        if (correct) {
            message = "Correct guess! Bonus: +" + bonus;
        } else {
            message =
                "Incorrect guess. No bonus awarded.";
        }

        message += "\n\nDealer's Secret:\n" + secret
            + "\n\nFinal Score: " + totalScore;

        ui.showMessage(message);
    }
}
