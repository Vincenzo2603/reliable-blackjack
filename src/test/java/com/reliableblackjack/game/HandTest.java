
package com.reliableblackjack.game;

import com.reliableblackjack.common.Card;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    @Test
    void shouldCalculateNormalHandScore() {
        Hand hand = new Hand();

        hand.addCard(new Card(Card.Suit.HEARTS, Card.Rank.TEN));
        hand.addCard(new Card(Card.Suit.CLUBS, Card.Rank.SEVEN));

        assertEquals(17, hand.calculateScore());
    }

    @Test
    void aceShouldCountAsElevenWhenPossible() {
        Hand hand = new Hand();

        hand.addCard(new Card(Card.Suit.HEARTS, Card.Rank.ACE));
        hand.addCard(new Card(Card.Suit.CLUBS, Card.Rank.SEVEN));

        assertEquals(18, hand.calculateScore());
    }

    @Test
    void aceShouldCountAsOneWhenNecessary() {
        Hand hand = new Hand();

        hand.addCard(new Card(Card.Suit.HEARTS, Card.Rank.ACE));
        hand.addCard(new Card(Card.Suit.CLUBS, Card.Rank.NINE));
        hand.addCard(new Card(Card.Suit.SPADES, Card.Rank.FIVE));

        assertEquals(15, hand.calculateScore());
    }

    @Test
    void shouldRecognizeBlackjack() {
        Hand hand = new Hand();

        hand.addCard(new Card(Card.Suit.HEARTS, Card.Rank.ACE));
        hand.addCard(new Card(Card.Suit.CLUBS, Card.Rank.KING));

        assertTrue(hand.isBlackjack());
    }

    @Test
    void shouldRecognizeBust() {
        Hand hand = new Hand();

        hand.addCard(new Card(Card.Suit.HEARTS, Card.Rank.TEN));
        hand.addCard(new Card(Card.Suit.CLUBS, Card.Rank.EIGHT));
        hand.addCard(new Card(Card.Suit.SPADES, Card.Rank.FIVE));

        assertTrue(hand.isBust());
    }
}
