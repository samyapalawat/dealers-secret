package com.samyapalawat.dealerssecret.domain;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

class ScoreTest {

    private final DealerSecret secret = new DealerSecret(
        new Card.Suit[]{
            Card.Suit.HEARTS,
            Card.Suit.SPADES,
            Card.Suit.DIAMONDS,
            Card.Suit.CLUBS
        },
        DealerSecret.ParityRule.NONE
    );

    private ArrayList<Card> sortedHand() {
        return new ArrayList<>(Arrays.asList(
            new Card(1, Card.Suit.HEARTS),
            new Card(2, Card.Suit.HEARTS),
            new Card(3, Card.Suit.HEARTS),
            new Card(4, Card.Suit.HEARTS),
            new Card(5, Card.Suit.HEARTS)
        ));
    }

    @Test
    void perfectHandGetsMaximumScore() {
        ArrayList<Card> hand = sortedHand();

        Score score = new Score(hand, hand, secret);

        assertEquals(10, score.getPairwisePoints());
        assertEquals(5, score.getExactPositions());
    }

    @Test
    void reversedHandGetsMinimumScore() {
        ArrayList<Card> dealerHand = sortedHand();
        ArrayList<Card> playerHand = new ArrayList<>(dealerHand);
        Collections.reverse(playerHand);

        Score score = new Score(playerHand, dealerHand, secret);

        assertEquals(0, score.getPairwisePoints());
        assertEquals(1, score.getExactPositions());
    }

    @Test
    void oneAdjacentSwapLosesOnePairwisePoint() {
        ArrayList<Card> dealerHand = sortedHand();
        ArrayList<Card> playerHand = new ArrayList<>(dealerHand);

        Collections.swap(playerHand, 1, 2);

        Score score = new Score(playerHand, dealerHand, secret);

        assertEquals(9, score.getPairwisePoints());
        assertEquals(3, score.getExactPositions());
    }
}
