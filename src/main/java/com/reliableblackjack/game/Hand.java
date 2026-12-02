
package com.reliableblackjack.game;

import com.reliableblackjack.common.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hand {

    private final List<Card> cards = new ArrayList<>();

    public void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null");
        }

        cards.add(card);
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int calculateScore() {
        int score = 0;
        int aces = 0;

        for (Card card : cards) {
            switch (card.getRank()) {
                case ACE:
                    score += 11;
                    aces++;
                    break;
                case JACK:
                case QUEEN:
                case KING:
                    score += 10;
                    break;
                default:
                    score += card.getRank().ordinal() + 2;
                    break;
            }
        }

        while (score > 21 && aces > 0) {
            score -= 10;
            aces--;
        }

        return score;
    }

    public boolean isBust() {
        return calculateScore() > 21;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && calculateScore() == 21;
    }

    public void clear() {
        cards.clear();
    }
}
