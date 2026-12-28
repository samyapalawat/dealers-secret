package com.samyapalawat.dealerssecret.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CardTest {

    @Test
    void testAce() {
        Card ace = new Card(1, Card.Suit.HEARTS);

        assertEquals(1, ace.getRank());
        assertFalse(ace.isEven());
        assertEquals("A♥", ace.toString());
    }
    
    @Test
    void testQueen() {
        Card queen = new Card(12, Card.Suit.DIAMONDS);

        assertEquals(12, queen.getRank());
        assertTrue(queen.isEven());
        assertEquals("Q♦", queen.toString());
    }

    
    @Test
    void rejectsInvalidCards() {
        assertThrows(IllegalArgumentException.class,
            () -> new Card(0, Card.Suit.HEARTS));

        assertThrows(IllegalArgumentException.class,
            () -> new Card(14, Card.Suit.SPADES));

        assertThrows(IllegalArgumentException.class,
            () -> new Card(5, null));
    }


}
