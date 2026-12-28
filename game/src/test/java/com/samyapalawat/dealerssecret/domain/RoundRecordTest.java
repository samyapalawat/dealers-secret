
package com.samyapalawat.dealerssecret.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class RoundRecordTest {

    @Test
    void preservesHistoryWhenOriginalListsChange() {
        DealerSecret secret = new DealerSecret(
            new Card.Suit[] {
                Card.Suit.HEARTS,
                Card.Suit.SPADES,
                Card.Suit.DIAMONDS,
                Card.Suit.CLUBS
            },
            DealerSecret.ParityRule.NONE
        );

        ArrayList<Card> original = new ArrayList<>(List.of(
            new Card(1, Card.Suit.HEARTS),
            new Card(2, Card.Suit.HEARTS),
            new Card(3, Card.Suit.HEARTS),
            new Card(4, Card.Suit.HEARTS),
            new Card(5, Card.Suit.HEARTS)
        ));

        ArrayList<Card> player = new ArrayList<>(original);
        ArrayList<Card> dealer = new ArrayList<>(original);

        Score score = new Score(player, dealer, secret);

        RoundRecord record = new RoundRecord(
            1, original, player, dealer, score
        );

        Card originalFirst = original.get(0);
        Card playerFirst = player.get(0);
        Card dealerFirst = dealer.get(0);

        Collections.reverse(original);
        Collections.reverse(player);
        Collections.reverse(dealer);

        assertSame(originalFirst, record.getOriginalHand().get(0));
        assertSame(playerFirst, record.getPlayerOrder().get(0));
        assertSame(dealerFirst, record.getDealerOrder().get(0));

        assertEquals(1, record.getRoundNumber());
        assertEquals(10, record.getScore().getPairwisePoints());
        assertEquals(5, record.getScore().getExactPositions());
    }
}
