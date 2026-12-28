
package com.samyapalawat.dealerssecret.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;

class SessionTest {

    @Test
    void swappingCardsChangesTheirPositions() {
        Session session = new Session();
        session.startRound();

        ArrayList<Card> before = session.getPlayerHand();

        session.swapCards(0, 3);

        ArrayList<Card> after = session.getPlayerHand();

        assertSame(before.get(3), after.get(0));
        assertSame(before.get(0), after.get(3));
        assertSame(before.get(1), after.get(1));
        assertSame(before.get(2), after.get(2));
        assertSame(before.get(4), after.get(4));
    }

    @Test
    void submittingRoundRecordsScoreAndHistory() {
        Session session = new Session();
        session.startRound();

        RoundRecord round = session.submitHand();

        assertTrue(session.isRoundSubmitted());
        assertEquals(1, session.getHistory().size());
        assertSame(round, session.getHistory().get(0));

        assertEquals(1, round.getRoundNumber());
        assertEquals(5, round.getOriginalHand().size());
        assertEquals(5, round.getPlayerOrder().size());
        assertEquals(5, round.getDealerOrder().size());

        assertEquals(
            round.getScore().getPairwisePoints(),
            session.getTotalScore()
        );

        assertTrue(round.getScore().getPairwisePoints() >= 0);
        assertTrue(round.getScore().getPairwisePoints() <= 10);
    }

    @Test
    void advancingRoundsPreservesHistoryAndStopsScoringAfterSix() {
        Session session = new Session();
        session.startRound();

        int scoreAfterSix = 0;

        for (int roundNumber = 1; roundNumber <= 10; roundNumber++) {
            RoundRecord round = session.submitHand();

            assertEquals(roundNumber, round.getRoundNumber());
            assertEquals(roundNumber, session.getHistory().size());

            if (roundNumber == 6) {
                scoreAfterSix = session.getTotalScore();
            }

            if (roundNumber > 6) {
                assertEquals(scoreAfterSix, session.getTotalScore());
            }

            if (roundNumber < 10) {
                session.nextRound();
                assertEquals(roundNumber + 1, session.getRoundNumber());
                assertFalse(session.isRoundSubmitted());
                assertEquals(5, session.getPlayerHand().size());
            }
        }

        assertEquals(10, session.getRoundNumber());
        assertThrows(IllegalStateException.class, session::nextRound);
    }

    @Test
    void rejectsActionsWhenRoundIsNotActive() {
        Session session = new Session();

        assertThrows(
            IllegalStateException.class,
            () -> session.swapCards(0, 1)
        );

        assertThrows(
            IllegalStateException.class,
            session::submitHand
        );

        assertThrows(
            IllegalStateException.class,
            session::nextRound
        );

        session.startRound();
        session.submitHand();

        assertThrows(
            IllegalStateException.class,
            () -> session.swapCards(0, 1)
        );

        assertThrows(
            IllegalStateException.class,
            session::submitHand
        );

        assertDoesNotThrow(
            () -> session.submitRuleGuess(
                Card.Suit.values(),
                DealerSecret.ParityRule.NONE
            )
        );

        assertTrue(session.isGameOver());
    }

    @Test
    void submittingRuleGuessEndsGame() {
        Session session = new Session();
        session.startRound();
        session.submitHand();

        int scoreBeforeGuess = session.getTotalScore();

        Card.Suit[] guess = Card.Suit.values();

        Session.GuessResult result = session.submitRuleGuess(
            guess,
            DealerSecret.ParityRule.NONE
        );

        assertTrue(session.isGameOver());

        int expectedBonus = result.correct() ? 80 : 0;

        assertEquals(expectedBonus, result.bonus());
        assertEquals(
            scoreBeforeGuess + expectedBonus,
            result.totalScore()
        );
        assertEquals(result.totalScore(), session.getTotalScore());

        assertThrows(
            IllegalStateException.class,
            () -> session.submitRuleGuess(
                guess,
                DealerSecret.ParityRule.NONE
            )
        );

        assertThrows(
            IllegalStateException.class,
            () -> session.swapCards(0, 1)
        );

        assertThrows(
            IllegalStateException.class,
            session::nextRound
        );
    }

    @Test
    void rejectsInvalidSwapIndices() {
        Session session = new Session();
        session.startRound();

        assertThrows(IndexOutOfBoundsException.class,
            () -> session.swapCards(-1, 2));

        assertThrows(IndexOutOfBoundsException.class,
            () -> session.swapCards(0, 5));

        assertThrows(IndexOutOfBoundsException.class,
            () -> session.swapCards(5, 5));
    }


}


