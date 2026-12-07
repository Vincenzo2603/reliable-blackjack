
package com.reliableblackjack.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Deck {

    private final List<Card> cards;

    // Creates a standard 52-card deck and shuffles it.
    public Deck() {
        this.cards = new ArrayList<>();

        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }

        shuffle();
    }

    // Creates a deck with a predefined order, mainly for testing.
    public Deck(List<Card> predefinedCards) {
        Objects.requireNonNull(predefinedCards, "Cards cannot be null");

        this.cards = new ArrayList<>(predefinedCards);

        if (this.cards.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "The deck cannot contain null cards"
            );
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("No cards remaining in the deck");
        }

        return cards.remove(cards.size() - 1);
    }

    public int remainingCards() {
        return cards.size();
    }
}
