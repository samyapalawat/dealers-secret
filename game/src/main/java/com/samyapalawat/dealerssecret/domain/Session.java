package com.samyapalawat.dealerssecret.domain;

import java.util.ArrayList;

public class Session {

    private final Deck deck;
    private final DealerSecret secret;
    private final Sorter sorter;
    private final ArrayList<RoundRecord> history;

    private int totalScore;
    private int roundNumber;

    private ArrayList<Card> originalHand;
    private ArrayList<Card> playerHand;

    private boolean roundSubmitted;
    private boolean gameOver;

    private static final int[] BONUSES = {
        80, 68, 56, 44, 32, 20, 4, 3, 2, 1
    };

    public Session() {
        
        deck = new Deck();
        secret = new DealerSecret();
        sorter = new Sorter(secret);
        history = new ArrayList<>();

        totalScore = 0;
        roundNumber = 1;
        roundSubmitted = false;
        gameOver = false;
    }


    
    //getters for testing and UI purposes
    public ArrayList<Card> getPlayerHand() {
        return playerHand == null
            ? null
            : new ArrayList<>(playerHand);
    }

    public ArrayList<RoundRecord> getHistory() {
        return new ArrayList<>(history);
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public boolean isRoundSubmitted() {
        return roundSubmitted;
    }

    public boolean isGameOver() {
        return gameOver;
    }




    //engine methods for game logic

    public void startRound() {
        if (gameOver || roundNumber > 10 || originalHand != null) {
            return;
        }

        originalHand = deck.drawHand();
        playerHand = new ArrayList<>(originalHand);
        roundSubmitted = false;
    }

    public void swapCards(int first, int second) {
        if (gameOver || roundSubmitted || playerHand == null) {
            throw new IllegalStateException("No active round");
        }


        Card temp = playerHand.get(first);
        playerHand.set(first, playerHand.get(second));
        playerHand.set(second, temp);
    }

    public RoundRecord submitHand() {
        if (gameOver || roundSubmitted || playerHand == null) {
            throw new IllegalStateException("No active round");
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

        return round;
    }

    public void nextRound(){
        if (gameOver || !roundSubmitted || roundNumber >= 10) {
            throw new IllegalStateException("Cannot proceed to next round");
        }

        roundNumber++;

        originalHand = null;
        playerHand = null;
        roundSubmitted = false;

        startRound();

    }

    public GuessResult submitRuleGuess(Card.Suit[] guessedOrder, DealerSecret.ParityRule guessedParity) {
        
        if (gameOver || !roundSubmitted) {
            throw new IllegalStateException("Cannot submit guess at this time");
        }

        boolean correct = secret.checkGuess(guessedOrder, guessedParity);

        int bonus = correct ? BONUSES[roundNumber - 1] : 0;
        totalScore += bonus;

       
        gameOver = true;
    

        return new GuessResult(correct, bonus, totalScore);
    }

    public record GuessResult(boolean correct, int bonus, int totalScore) {}




}