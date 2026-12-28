package com.samyapalawat.dealerssecret.domain;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: Score.java
 * File Description: Counts the player's correct pairs and exact positions in a round.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 11/21/26      sp       created
 * 11/22/26      sp       used compareCards instead of findMatch
 * 11/23/26      sp       moved scoring into constructor
 * 12/13/26      sp       updated headers and comments
 */

import java.util.ArrayList;

public class Score {
    private int pairwisePoints;
    private int exactPositions;

    public Score(ArrayList<Card> playerHand, ArrayList<Card> dealerHand, DealerSecret secret) {
        pairwisePoints = 0;
        exactPositions = 0;


        // count cards in the same positions as the dealer's sorted hand
        for (int i = 0; i < 5; i++) {
            if (secret.compareCards(playerHand.get(i), dealerHand.get(i)) == 0) {
                exactPositions++;
            }
        }

        // check all 10 pairs of the 5 cards
        // give 1 point when a pair follows the dealer's secret order
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                if (secret.compareCards(playerHand.get(i), playerHand.get(j)) < 0) {
                    pairwisePoints++;
                }
            }
        }
    }


    public int getPairwisePoints() {
        return pairwisePoints;
    }

    public int getExactPositions() {
        return exactPositions;
    }

}
