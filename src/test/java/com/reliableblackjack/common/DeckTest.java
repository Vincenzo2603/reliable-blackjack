
package com.reliableblackjack.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    @Test
    void newDeckShouldContain52Cards() {
        Deck deck = new Deck();

        assertEquals(52, deck.remainingCards());
    }

    @Test
    void drawingCardShouldReduceDeckSize() {
        Deck deck = new Deck();

        Card card = deck.draw();

        assertNotNull(card);
        assertEquals(51, deck.remainingCards());
    }

    @Test
    void drawingAllCardsShouldEmptyDeck() {
        Deck deck = new Deck();

        for (int i = 0; i < 52; i++) {
            assertNotNull(deck.draw());
        }

        assertEquals(0, deck.remainingCards());
        assertThrows(IllegalStateException.class, deck::draw);
    }
}
