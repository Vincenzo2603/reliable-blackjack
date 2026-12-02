
package com.reliableblackjack.game;

import java.util.UUID;

public class Player {

    private final String id;
    private final String name;
    private final Hand hand;

    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be empty");
        }

        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.hand = new Hand();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public void resetHand() {
        hand.clear();
    }

    @Override
    public String toString() {
        return name + " (Score: " + hand.calculateScore() + ")";
    }
}
