
package com.reliableblackjack.game;

import com.reliableblackjack.common.Card;
import com.reliableblackjack.common.Deck;
import com.reliableblackjack.remote.dto.CardDto;
import com.reliableblackjack.remote.dto.GameSnapshot;
import com.reliableblackjack.remote.dto.PlayerDto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;

public class Game {

    public enum Status {
        WAITING,
        IN_PROGRESS,
        FINISHED
    }

    public enum Result {
        WIN,
        LOSS,
        PUSH
    }

    private final Deck deck;
    private final List<Player> players;
    private final Hand dealerHand;
    private final Set<String> finishedPlayers;
    private final Map<String, Result> results;

    private Status status;
    private int currentPlayerIndex;

    public Game() {
        this(new Deck());
    }

    public Game(Deck deck) {
        this.deck = Objects.requireNonNull(deck, "Deck cannot be null");
        this.players = new ArrayList<>();
        this.dealerHand = new Hand();
        this.finishedPlayers = new HashSet<>();
        this.results = new LinkedHashMap<>();
        this.status = Status.WAITING;
        this.currentPlayerIndex = 0;
    }

    public synchronized Player addPlayer(String name) {
        if (status != Status.WAITING) {
            throw new IllegalStateException(
                    "Cannot add players after the game has started");
        }

        if (players.size() >= 3) {
            throw new IllegalStateException(
                    "Maximum number of players reached");
        }

        Player player = new Player(name);
        players.add(player);

        return player;
    }

    public synchronized void start() {
        if (status != Status.WAITING) {
            throw new IllegalStateException("Game has already started");
        }

        if (players.isEmpty()) {
            throw new IllegalStateException(
                    "At least one player is required");
        }

        status = Status.IN_PROGRESS;

        for (Player player : players) {
            player.getHand().addCard(deck.draw());
            player.getHand().addCard(deck.draw());
        }

        dealerHand.addCard(deck.draw());
        dealerHand.addCard(deck.draw());

        // A natural Blackjack by the dealer ends the game immediately.
        if (dealerHand.isBlackjack()) {
            calculateResults();
            status = Status.FINISHED;
            return;
        }

        for (Player player : players) {
            if (player.getHand().isBlackjack()) {
                finishedPlayers.add(player.getId());
            }
        }

        currentPlayerIndex = -1;
        advanceTurn();
    }

    public synchronized Card hit(String playerId) {
        checkCurrentPlayer(playerId);

        Player player = players.get(currentPlayerIndex);
        Card card = deck.draw();

        player.getHand().addCard(card);

        if (player.getHand().isBust()) {
            finishedPlayers.add(playerId);
            advanceTurn();
        }

        return card;
    }

    public synchronized void stand(String playerId) {
        checkCurrentPlayer(playerId);

        finishedPlayers.add(playerId);
        advanceTurn();
    }

    private void checkCurrentPlayer(String playerId) {
        if (status != Status.IN_PROGRESS) {
            throw new IllegalStateException("Game is not in progress");
        }

        Player currentPlayer = getCurrentPlayer();

        if (currentPlayer == null || !currentPlayer.getId().equals(playerId)) {
            throw new IllegalStateException("It is not this player's turn");
        }
    }

    private void advanceTurn() {
        currentPlayerIndex++;

        while (currentPlayerIndex < players.size()
                && finishedPlayers.contains(
                        players.get(currentPlayerIndex).getId())) {
            currentPlayerIndex++;
        }

        if (currentPlayerIndex >= players.size()) {
            playDealerTurn();
            calculateResults();
            status = Status.FINISHED;
        }
    }

    private void playDealerTurn() {
        while (dealerHand.calculateScore() < 17) {
            dealerHand.addCard(deck.draw());
        }
    }

    private void calculateResults() {
        int dealerScore = dealerHand.calculateScore();
        boolean dealerBust = dealerHand.isBust();
        boolean dealerBlackjack = dealerHand.isBlackjack();

        for (Player player : players) {
            Hand playerHand = player.getHand();
            int playerScore = playerHand.calculateScore();

            Result result;

            if (playerHand.isBust()) {
                result = Result.LOSS;
            } else if (dealerBlackjack) {
                result = playerHand.isBlackjack() ? Result.PUSH : Result.LOSS;
            } else if (playerHand.isBlackjack()) {
                result = Result.WIN;
            } else if (dealerBust) {
                result = Result.WIN;
            } else if (playerScore > dealerScore) {
                result = Result.WIN;
            } else if (playerScore < dealerScore) {
                result = Result.LOSS;
            } else {
                result = Result.PUSH;
            }

            results.put(player.getId(), result);
        }
    }

    public synchronized GameSnapshot getSnapshot() {

        List<PlayerDto> playerSnapshots = new ArrayList<>();

        for (Player player : players) {

            List<CardDto> playerCards = new ArrayList<>();

            for (Card card : player.getHand().getCards()) {
                playerCards.add(
                        new CardDto(
                                card.getSuit().name(),
                                card.getRank().name()));
            }

            playerSnapshots.add(
                    new PlayerDto(
                            player.getId(),
                            player.getName(),
                            playerCards,
                            player.getHand().calculateScore()));
        }

        List<CardDto> dealerCards = new ArrayList<>();

        for (Card card : dealerHand.getCards()) {
            dealerCards.add(
                    new CardDto(
                            card.getSuit().name(),
                            card.getRank().name()));
        }

        Player currentPlayer = getCurrentPlayer();

        Map<String, String> resultSnapshots = new LinkedHashMap<>();

        for (Map.Entry<String, Result> entry : results.entrySet()) {
            resultSnapshots.put(
                    entry.getKey(),
                    entry.getValue().name());
        }

        return new GameSnapshot(
                status.name(),
                playerSnapshots,
                dealerCards,
                dealerHand.calculateScore(),
                currentPlayer != null ? currentPlayer.getId() : null,
                resultSnapshots);
    }

    public synchronized Player getCurrentPlayer() {
        if (status != Status.IN_PROGRESS
                || currentPlayerIndex < 0
                || currentPlayerIndex >= players.size()) {
            return null;
        }

        return players.get(currentPlayerIndex);
    }

    public synchronized List<Player> getPlayers() {
        return Collections.unmodifiableList(new ArrayList<>(players));
    }

    public synchronized Hand getDealerHand() {
        return dealerHand;
    }

    public synchronized Status getStatus() {
        return status;
    }

    public synchronized Map<String, Result> getResults() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(results));
    }
}
