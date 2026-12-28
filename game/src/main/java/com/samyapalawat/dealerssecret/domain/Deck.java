package com.samyapalawat.dealerssecret.domain;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: Deck.java
 * File Description: Creates and shuffles the deck, then deals five cards without repeats.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 12/8/26       sp       created deck class
 * 12/13/26      sp       updated headers and comments
 */

import java.util.ArrayList;
import java.util.Collections;

public class Deck {
    private ArrayList<Card> deck;


    // create all 52 cards and shuffle the deck once (Source 5)
    public Deck() {
        deck = new ArrayList<Card>(52);
        for (int i = 0; i < 4; ++i) {
            Card.Suit suit = Card.Suit.values()[i];
            for (int j = 1; j < 14; ++j){
                int rank = j;
                deck.add( new Card(rank, suit));
            }
        }
        Collections.shuffle(deck);


    }


    // deal 5 cards and remove them so they cannot repeat
    public ArrayList<Card> drawHand() {
        if (deck.size() < 5) {
            throw new IllegalStateException("Not enough cards to deal a hand");
        }
        
        ArrayList<Card> hand = new ArrayList<Card> (5);

        for (int i = 0; i < 5; ++i){
            Card card = deck.remove(deck.size() - 1);
            hand.add(card);
        }
        return hand;
    }
}
