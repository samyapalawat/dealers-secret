package com.samyapalawat.dealerssecret.domain;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Stream;
import java.util.Random;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class SorterTest {

    @ParameterizedTest
    @MethodSource("sortingCases")
    void sortsByDealerRules(Card.Suit[] suitOrder,
        DealerSecret.ParityRule parityRule,
        ArrayList<Card> cards,
        int[] expectedRanks) {
        
        // Same test logic for every case
        DealerSecret dealer = new DealerSecret(suitOrder, parityRule);
        Sorter sorter = new Sorter(dealer);

        ArrayList<Card> sorted = sorter.sortHand(cards);

        int[] actualRanks = sorted.stream().mapToInt(Card::getRank)
            .toArray();
        assertArrayEquals(expectedRanks, actualRanks);


    }

    static Stream<Arguments> sortingCases() {
        return Stream.of(
            Arguments.of(
                new Card.Suit[]{
                    Card.Suit.HEARTS,
                    Card.Suit.SPADES,
                    Card.Suit.DIAMONDS,
                    Card.Suit.CLUBS
                },
                DealerSecret.ParityRule.EVEN_FIRST, 
                new ArrayList<>(java.util.List.of(
                    new Card(3, Card.Suit.HEARTS),
                    new Card(4, Card.Suit.HEARTS),
                    new Card(5, Card.Suit.HEARTS),
                    new Card(6, Card.Suit.HEARTS),
                    new Card(7, Card.Suit.HEARTS)
                )),
                new int[]{4, 6, 3, 5, 7}
            ),
            Arguments.of(
                new Card.Suit[]{
                    Card.Suit.HEARTS,
                    Card.Suit.SPADES,
                    Card.Suit.DIAMONDS,
                    Card.Suit.CLUBS
                },
                DealerSecret.ParityRule.ODD_FIRST,
                new ArrayList<>(java.util.List.of(
                    new Card(3, Card.Suit.HEARTS),
                    new Card(4, Card.Suit.HEARTS),
                    new Card(5, Card.Suit.HEARTS),
                    new Card(6, Card.Suit.HEARTS),
                    new Card(7, Card.Suit.HEARTS)
                )),
                new int[]{3, 5, 7, 4, 6}
            ),
            Arguments.of(
                new Card.Suit[]{
                    Card.Suit.HEARTS,
                    Card.Suit.SPADES,
                    Card.Suit.DIAMONDS,
                    Card.Suit.CLUBS
                },
                DealerSecret.ParityRule.NONE,
                new ArrayList<>(java.util.List.of(
                    new Card(3, Card.Suit.HEARTS),
                    new Card(4, Card.Suit.HEARTS),
                    new Card(5, Card.Suit.HEARTS),
                    new Card(6, Card.Suit.HEARTS),
                    new Card(7, Card.Suit.HEARTS)
                )),
                new int[]{3, 4, 5, 6, 7}
            ),
            Arguments.of(
            new Card.Suit[]{
                Card.Suit.HEARTS,
                Card.Suit.SPADES,
                Card.Suit.DIAMONDS,
                Card.Suit.CLUBS
            },
            DealerSecret.ParityRule.NONE,
            new ArrayList<>(java.util.List.of(
                new Card(3, Card.Suit.DIAMONDS),
                new Card(4, Card.Suit.HEARTS),
                new Card(5, Card.Suit.SPADES),
                new Card(6, Card.Suit.CLUBS),
                new Card(7, Card.Suit.HEARTS)
            )),
            new int[]{4, 7, 5, 3, 6}
            )
        );
    }


    @Test
    void maintainsMinHeapOrder() {
        Card.Suit[] suitOrder = {
            Card.Suit.HEARTS,
            Card.Suit.SPADES,
            Card.Suit.DIAMONDS,
            Card.Suit.CLUBS
        };

        DealerSecret dealer = new DealerSecret(
            suitOrder,
            DealerSecret.ParityRule.EVEN_FIRST
        );

        Sorter sorter = new Sorter(dealer);

        Card[] cards = {
            new Card(7, Card.Suit.SPADES),
            new Card(3, Card.Suit.HEARTS),
            new Card(6, Card.Suit.DIAMONDS),
            new Card(4, Card.Suit.HEARTS),
            new Card(2, Card.Suit.SPADES)
        };

        int[] expectedOrder = {3, 1, 4, 0, 2};

        for (Card card : cards) {
            sorter.insert(card);
        }

        for (int index : expectedOrder) {
            assertSame(cards[index], sorter.removeMin());
        }

        assertNull(sorter.removeMin());
    }
    













    @Test
    void sortsManyHandsWithoutLosingCards() {
        Random random = new Random(42);

        Card.Suit[] suitOrder = {
            Card.Suit.SPADES,
            Card.Suit.HEARTS,
            Card.Suit.CLUBS,
            Card.Suit.DIAMONDS
        };

        DealerSecret.ParityRule parityRule =
            DealerSecret.ParityRule.EVEN_FIRST;

        DealerSecret dealer = new DealerSecret(suitOrder, parityRule);
        Sorter sorter = new Sorter(dealer);

        for (int trial = 0; trial < 100; trial++) {

            // 1. Generate and shuffle a 52-card deck
            ArrayList<Card> deck = new ArrayList<>();
            for (Card.Suit suit : Card.Suit.values()) {
                for (int rank = 1; rank <= 13; rank++) {
                    deck.add(new Card(rank, suit));
                }
            }

            Collections.shuffle(deck, random);

            // 2. Select five cards
            ArrayList<Card> hand =
                new ArrayList<>(deck.subList(0, 5));

            // 3. Preserve the original order
            ArrayList<Card> original =
                new ArrayList<>(hand);

            // 4. Sort
            ArrayList<Card> sorted =
                sorter.sortHand(hand);

            // 5. Check card preservation
            assertEquals(5, sorted.size(), "Failed on trial " + trial);

            for (Card card : original) {
                assertEquals(1, Collections.frequency(sorted, card));
            }

            // 6. Check ordering
            for (int i = 0; i < sorted.size() - 1; i++) {
                assertTrue(
                    dealer.compareCards(
                        sorted.get(i),
                        sorted.get(i + 1)
                    ) <= 0
                );
            }

            // 7. Check that input wasn't modified
            assertEquals(original, hand);
        }

    }




}