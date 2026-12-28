package com.samyapalawat.dealerssecret.domain;

/*
 * Program Description: The Dealer's Secret is a card game where the player
 * tries to figure out the dealer's hidden sorting rule by arranging cards.
 *
 * File Name: Sorter.java
 * File Description: Sorts the dealer's hand using a custom min heap priority queue.
 *
 * Files in this Program:
 * Card.java, Deck.java, DealerSecret.java, Sorter.java,
 * Score.java, RoundRecord.java, GameController.java, UI.java
 *
 * Revision History:
 * Date          By       Action
 * --------------------------------------------------
 * 11/19/26      sp       created
 * 12/13/26      sp       updated headers and comments
 */

import java.util.ArrayList; // not the demonstrated data stucture

// HEAP - custom data stucture demonstrated
// HEAP SORT - associated custom sort demostrated

public class Sorter {
    // ArrayList stores our min heap; compareCards decides which card is smaller
    private ArrayList<Card> heap;
    private DealerSecret secret;


    public Sorter (DealerSecret secret){
        heap = new ArrayList<Card>();
        this.secret = secret;
    }

    // get the parent and child indexes in the heap
    int parent (int j) { return (j-1)/2;}
    int left (int j) { return (2 * j) + 1;}
    int right (int j) { return (2 * j) + 2;}
    boolean hasLeft (int j) { return left(j) < heap.size();}
    boolean hasRight (int j) { return right(j) < heap.size();}


    // swap two positions inside the heap
    void swap(int i, int j) {
        Card temp = heap.get(i);
        heap.set (i, heap.get(j));
        heap.set (j, temp);
    }

    // after inserting a card, move it up until the heap order is correct
    public void upheap (int j) {
        while (j > 0) {
            int p = parent(j);
            if (secret.compareCards(heap.get(j), heap.get(p)) >= 0) {
                break;

            }
            swap(j, p);
            j = p;
        }

    }
    // add a card to the heap and fix its position
    public void insert (Card card) {
        heap.add(card);
        upheap(heap.size() - 1);
    }

    // after removing the root, move the new root down to restore heap order
    public void downheap (int j) {
        while (hasLeft(j)) {
            int leftIndex = left(j);
            int smallChildIndex = leftIndex;
            if (hasRight(j)) {
                int rightIndex = right(j);
                if (secret.compareCards(heap.get(leftIndex), heap.get(rightIndex)) > 0) {
                    smallChildIndex = rightIndex;
                }
            }
            if (secret.compareCards(heap.get(smallChildIndex), heap.get(j)) >= 0) {
                break;
            }

            swap(j, smallChildIndex);
            j = smallChildIndex;

        }
    }
    // remove the card that comes first in the dealer's order
    public Card removeMin(){
        if (heap.isEmpty()) {
            return null;
        }

        Card min = heap.get(0);
        swap(0, heap.size() - 1);
        heap.remove (heap.size() - 1);
        downheap (0);
        return min;

    }

    // insert all 5 cards, then remove the smallest until the hand is sorted
    public ArrayList<Card> sortHand (ArrayList<Card> hand){
        heap.clear();
        for (int i = 0; i < 5; i ++) {
            insert(hand.get(i));
        }
        ArrayList<Card> result = new ArrayList<Card>();
        for (int i = 0; i < 5; i ++) {
            result.add(removeMin());
        }
        return result;
    }
}


