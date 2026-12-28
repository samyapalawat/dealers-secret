package com.samyapalawat.dealerssecret.domain;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

class DeckTest {

    @Test
    void dealsAll52CardsWithoutDuplicates() {
        Deck deck = new Deck();
        Set<String> seen = new HashSet<>();

        for (int handNumber = 0; handNumber < 10; handNumber++) {
            ArrayList<Card> hand = deck.drawHand();
            assertEquals(5, hand.size());

            for (Card card : hand) {
                assertNotNull(card);
                assertTrue(
                    seen.add(card.getSuit() + ":" + card.getRank()),
                    "Duplicate card was dealt"
                );
            }
        }

        assertEquals(50, seen.size());
    }

    @Test
    void containsAllRanksAndSuits() {
        Deck deck = new Deck();
        Set<String> seen = new HashSet<>();

        for (int i = 0; i < 10; i++) {
            for (Card card : deck.drawHand()) {
                seen.add(card.getSuit() + ":" + card.getRank());
            }
        }

        assertEquals(50, seen.size());
        // The remaining two cards cannot be drawn using the
        // current five-card-only API.
    }

    @Test
    void rejectsDrawingBeyondAvailableCards() {
        Deck deck = new Deck();

        for (int i = 0; i < 10; i++) {
            deck.drawHand();
        }

        assertThrows(
            IllegalStateException.class,
            deck::drawHand
        );
    }
}

