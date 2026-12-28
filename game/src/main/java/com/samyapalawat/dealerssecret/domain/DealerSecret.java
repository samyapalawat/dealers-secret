package com.samyapalawat.dealerssecret.domain;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: DealerSecret.java
 * File Description: Stores the dealer's hidden suit and parity rules and compares cards.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 11/17/26      sp       created
 * 11/18/26      sp       added compareCards, checkGuess, toString
 * 12/13/26      sp       updated headers and comments
 */

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class DealerSecret {
    private Card.Suit[] suitPriority;
    private ParityRule parityRule;

    public enum ParityRule {
        EVEN_FIRST,
        ODD_FIRST,
        NONE
    }


    // shuffle the suit order and pick a random parity rule (Sources 1-3)
    public DealerSecret (){
        suitPriority = Card.Suit.values();
        Collections.shuffle(Arrays.asList(suitPriority));

        ParityRule[] rules = ParityRule.values();
        parityRule = rules[new Random().nextInt(rules.length)];
    }

    DealerSecret(Card.Suit[] order, ParityRule rule){

        if (order == null || order.length != 4 || rule == null) {
            throw new IllegalArgumentException("Invalid dealer rules");
        }

        if (Arrays.stream(order).anyMatch(suit -> suit == null)
                || Arrays.stream(order).distinct().count() != 4) {
            throw new IllegalArgumentException("Suit order must contain four unique suits");
        }


        suitPriority = order.clone();
        parityRule = rule;
    }

    // compare suit first, parity within the suit, then rank
    public int compareCards (Card cardA, Card cardB){
        // the suit with higher priority should come first
        int suitA = Arrays.asList(suitPriority).indexOf(cardA.getSuit());
        int suitB = Arrays.asList(suitPriority).indexOf(cardB.getSuit());

        if (suitA != suitB) {
            return Integer.compare(suitA, suitB);
        }

        // only use parity if the suits match and parity is part of the rule
        if (parityRule != ParityRule.NONE) {
            boolean parA = cardA.isEven();
            boolean parB = cardB.isEven();
            // if parity differs, put even or odd first depending on the rule
            if (parA != parB){
                // Source 4: Boolean.compare helps decide which parity goes first
                if (parityRule == ParityRule.EVEN_FIRST) {
                    return Boolean.compare(parB, parA);
                }
                if (parityRule == ParityRule.ODD_FIRST) {
                    return Boolean.compare(parA, parB);
                }
            }

        }
        // within the same group, ranks go from low to high
        return Integer.compare(cardA.getRank(), cardB.getRank());

    }


    // the guess is only correct if parity and all 4 suit positions match
    public boolean checkGuess(Card.Suit[] guessedOrder, ParityRule guessedParity) {
        if (guessedOrder == null || guessedOrder.length != 4) {
            return false;
        }



       if (guessedParity != parityRule) {
            return false;
        }

        for (int i = 0; i < suitPriority.length; i++) {
            if (guessedOrder[i] != suitPriority[i]) {
                return false;
            }
        }

        return true;
    }


    // show the actual secret only when the game ends
    public String toString() {
        String result = "Suit Order: ";

        for (int i = 0; i < suitPriority.length; i++) {
            result += suitPriority[i].getSymbol();

            // put an arrow between the suits
            if (i < suitPriority.length - 1) {
                result += " → ";
            }
        }

        if (parityRule == ParityRule.EVEN_FIRST){
            result += "\nParity Rule: Even First";

        } else if (parityRule == ParityRule.ODD_FIRST){
            result += "\nParity Rule: Odd First";

        } else if (parityRule == ParityRule.NONE){
            result += "\nParity Rule: None";
        }

        return result;
    }
}
