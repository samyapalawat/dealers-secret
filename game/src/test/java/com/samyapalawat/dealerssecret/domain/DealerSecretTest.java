package com.samyapalawat.dealerssecret.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class DealerSecretTest {

    private static final Card.Suit[] ORDER = {
        Card.Suit.HEARTS,
        Card.Suit.SPADES,
        Card.Suit.DIAMONDS,
        Card.Suit.CLUBS
    };

    @Test
    void comparesSuitPriorityBeforeRank() {
        DealerSecret dealer = new DealerSecret(
            ORDER, DealerSecret.ParityRule.EVEN_FIRST
        );

        Card heart = new Card(13, Card.Suit.HEARTS);
        Card spade = new Card(2, Card.Suit.SPADES);

        assertTrue(dealer.compareCards(heart, spade) < 0);
        assertTrue(dealer.compareCards(spade, heart) > 0);
    }

    @Test
    void appliesParityRules() {
        Card odd = new Card(3, Card.Suit.HEARTS);
        Card even = new Card(8, Card.Suit.HEARTS);

        DealerSecret evenFirst = new DealerSecret(
            ORDER, DealerSecret.ParityRule.EVEN_FIRST
        );
        DealerSecret oddFirst = new DealerSecret(
            ORDER, DealerSecret.ParityRule.ODD_FIRST
        );
        DealerSecret none = new DealerSecret(
            ORDER, DealerSecret.ParityRule.NONE
        );

        assertTrue(evenFirst.compareCards(even, odd) < 0);
        assertTrue(oddFirst.compareCards(odd, even) < 0);
        assertTrue(none.compareCards(odd, even) < 0);
    }

    @Test
    void breaksTiesUsingRank() {
        DealerSecret dealer = new DealerSecret(
            ORDER, DealerSecret.ParityRule.EVEN_FIRST
        );

        Card low = new Card(2, Card.Suit.HEARTS);
        Card high = new Card(10, Card.Suit.HEARTS);

        assertTrue(dealer.compareCards(low, high) < 0);
        assertEquals(0, dealer.compareCards(low, low));
    }

    @ParameterizedTest
    @EnumSource(DealerSecret.ParityRule.class)
    void acceptsOnlyCorrectGuess(DealerSecret.ParityRule rule) {
        DealerSecret dealer = new DealerSecret(ORDER.clone(), rule);

        assertTrue(dealer.checkGuess(ORDER.clone(), rule));

        DealerSecret.ParityRule wrongRule =
            rule == DealerSecret.ParityRule.NONE
                ? DealerSecret.ParityRule.EVEN_FIRST
                : DealerSecret.ParityRule.NONE;

        assertFalse(dealer.checkGuess(ORDER.clone(), wrongRule));

        Card.Suit[] wrongOrder = ORDER.clone();

        Card.Suit temp = wrongOrder[0];
        wrongOrder[0] = wrongOrder[1];
        wrongOrder[1] = temp;

        assertFalse(dealer.checkGuess(wrongOrder, rule));
        assertFalse(dealer.checkGuess(null, rule));
        assertFalse(dealer.checkGuess(new Card.Suit[0], rule));
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class,
            () -> new DealerSecret(null, DealerSecret.ParityRule.NONE));

        assertThrows(IllegalArgumentException.class,
            () -> new DealerSecret(ORDER, null));

        assertThrows(IllegalArgumentException.class,
            () -> new DealerSecret(
                new Card.Suit[]{Card.Suit.HEARTS},
                DealerSecret.ParityRule.NONE
            ));

        assertThrows(IllegalArgumentException.class,
            () -> new DealerSecret(
                new Card.Suit[]{
                    Card.Suit.HEARTS,
                    Card.Suit.HEARTS,
                    Card.Suit.SPADES,
                    Card.Suit.CLUBS
                },
                DealerSecret.ParityRule.NONE
            ));
    }

    @Test
    void protectsSecretFromExternalMutation() {
        Card.Suit[] order = ORDER.clone();

        DealerSecret dealer = new DealerSecret(
            order, DealerSecret.ParityRule.NONE
        );

        order[0] = Card.Suit.CLUBS;

        assertTrue(dealer.checkGuess(
            ORDER, DealerSecret.ParityRule.NONE
        ));
    }
}
