package com.samyapalawat.dealerssecret.domain;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: RoundRecord.java
 * File Description: Saves the dealt, player, and dealer orders for round history.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 12/8/26       sp       created
 * 12/13/26      sp       updated headers and comments
 */

import java.util.ArrayList;

public class RoundRecord {

    private int roundNumber;
    private final ArrayList<Card> originalHand;
    private final ArrayList<Card> playerOrder;
    private final ArrayList<Card> dealerOrder;
    private final Score score;

    // copy all three hands so past rounds do not change after a swap
    public RoundRecord(int roundNumber, ArrayList<Card> originalHand, ArrayList<Card> playerOrder, ArrayList<Card> dealerOrder, Score score) {
        this.roundNumber = roundNumber;
        this.score = score;
        this.originalHand = new ArrayList<Card>(originalHand);
        this.playerOrder = new ArrayList<Card>(playerOrder);
        this.dealerOrder = new ArrayList<Card>(dealerOrder);
    }

    public int getRoundNumber() {
        return roundNumber;


    }

    public ArrayList<Card> getOriginalHand() {
        return new ArrayList<>(originalHand);
    }

    public ArrayList<Card> getPlayerOrder() {
        return new ArrayList<>(playerOrder);
    }

    public ArrayList<Card> getDealerOrder() {
        return new ArrayList<>(dealerOrder);
    }

    public Score getScore() {
        return score;

    }
}
