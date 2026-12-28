package com.samyapalawat.dealerssecret.domain;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: Card.java
 * File Description: Stores a card's rank, suit, parity, and display symbol.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 11/16/26      sp       created Card class
 * 12/13/26      sp       updated headers and comments
 */

public class Card {
    private final int rank;
    private final Suit suit;

    // suit symbols used when displaying each card
    public enum Suit {
        HEARTS("♥"),
        SPADES("♠"),
        DIAMONDS("♦"),
        CLUBS("♣");

        private final String symbol;

        Suit(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }


    public Card(int r, Suit s ){
        if (r < 1 || r > 13) {
            throw new IllegalArgumentException("Rank must be between 1 and 13.");
        }

        if (s == null) {
            throw new IllegalArgumentException("Suit cannot be null");
        }

        this.rank = r;
        this.suit = s;
    }

    public Suit getSuit() {
        return suit;
    }

    public int getRank() {
        return rank;
    }

    public boolean isEven(){
        if (rank % 2 == 0){
            return true;
        }else{
            return false;
        }

    }

    // use letters for A, J, Q, K and numbers for the other ranks
    @Override
    public String toString() {
        String display = "";

    if (rank == 1) {
        display = "A";
    } else if (rank == 11) {
        display = "J";
    } else if (rank == 12) {
        display = "Q";
    } else if (rank == 13) {
        display = "K";
    } else {
        display = "" + rank;
    }

    return display + suit.getSymbol();
    }

}
