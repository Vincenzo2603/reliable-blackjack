
package com.reliableblackjack.remote.dto;

import java.io.Serializable;

public final class CardDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String suit;
    private final String rank;

    public CardDto(String suit, String rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public String getSuit() {
        return suit;
    }

    public String getRank() {
        return rank;
    }
}
