
package com.reliableblackjack.remote.dto;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GameSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String status;
    private final List<PlayerDto> players;
    private final List<CardDto> dealerCards;
    private final int dealerScore;
    private final String currentPlayerId;
    private final Map<String, String> results;

    public GameSnapshot(
            String status,
            List<PlayerDto> players,
            List<CardDto> dealerCards,
            int dealerScore,
            String currentPlayerId,
            Map<String, String> results) {

        this.status = status;
        this.players = List.copyOf(players);
        this.dealerCards = List.copyOf(dealerCards);
        this.dealerScore = dealerScore;
        this.currentPlayerId = currentPlayerId;
        this.results = Collections.unmodifiableMap(
                new LinkedHashMap<>(results)
        );
    }

    public String getStatus() {
        return status;
    }

    public List<PlayerDto> getPlayers() {
        return players;
    }

    public List<CardDto> getDealerCards() {
        return dealerCards;
    }

    public int getDealerScore() {
        return dealerScore;
    }

    public String getCurrentPlayerId() {
        return currentPlayerId;
    }

    public Map<String, String> getResults() {
        return results;
    }
}
