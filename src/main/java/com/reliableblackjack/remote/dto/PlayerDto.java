
package com.reliableblackjack.remote.dto;

import java.io.Serializable;
import java.util.List;

public final class PlayerDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final List<CardDto> cards;
    private final int score;

    public PlayerDto(
            String id,
            String name,
            List<CardDto> cards,
            int score) {

        this.id = id;
        this.name = name;
        this.cards = List.copyOf(cards);
        this.score = score;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<CardDto> getCards() {
        return cards;
    }

    public int getScore() {
        return score;
    }
}
