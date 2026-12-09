
package com.reliableblackjack.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import com.reliableblackjack.common.Card;
import com.reliableblackjack.common.Deck;
import com.reliableblackjack.remote.dto.GameSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class GameTest {

    private static Card card(Card.Rank rank, Card.Suit suit) {
        return new Card(suit, rank);
    }

    private static Deck createDeckInDrawOrder(Card... drawOrder) {
        List<Card> cards = new ArrayList<>(List.of(drawOrder));
        Collections.reverse(cards);
        return new Deck(cards);
    }

    @Test
    void shouldMoveToNextPlayerAfterBustWithDeterministicDeck() {
        Deck deck = createDeckInDrawOrder(
                card(Card.Rank.TEN, Card.Suit.HEARTS),
                card(Card.Rank.SEVEN, Card.Suit.HEARTS),

                card(Card.Rank.NINE, Card.Suit.DIAMONDS),
                card(Card.Rank.SEVEN, Card.Suit.DIAMONDS),

                card(Card.Rank.TEN, Card.Suit.CLUBS),
                card(Card.Rank.SEVEN, Card.Suit.CLUBS),

                card(Card.Rank.FIVE, Card.Suit.SPADES));

        Game game = new Game(deck);

        Player player1 = game.addPlayer("Player 1");
        Player player2 = game.addPlayer("Player 2");

        game.start();

        Card drawnCard = game.hit(player1.getId());

        assertEquals(Card.Rank.FIVE, drawnCard.getRank());
        assertTrue(player1.getHand().isBust());

        assertEquals(player2.getId(), game.getCurrentPlayer().getId());
        assertEquals(Game.Status.IN_PROGRESS, game.getStatus());
    }

    @Test
    void shouldRegisterPlayers() {
        Game game = new Game();

        Player player = game.addPlayer("Player 1");

        assertEquals(1, game.getPlayers().size());
        assertEquals("Player 1", player.getName());
    }

    @Test
    void shouldNotAllowMoreThanThreePlayers() {
        Game game = new Game();

        game.addPlayer("Player 1");
        game.addPlayer("Player 2");
        game.addPlayer("Player 3");

        assertThrows(
                IllegalStateException.class,
                () -> game.addPlayer("Player 4"));
    }

    @Test
    void shouldStartWithFirstPlayerTurn() {
        Deck deck = createDeckInDrawOrder(
                card(Card.Rank.TEN, Card.Suit.HEARTS),
                card(Card.Rank.SEVEN, Card.Suit.HEARTS),

                card(Card.Rank.NINE, Card.Suit.DIAMONDS),
                card(Card.Rank.SEVEN, Card.Suit.DIAMONDS),

                card(Card.Rank.TEN, Card.Suit.CLUBS),
                card(Card.Rank.SEVEN, Card.Suit.CLUBS));

        Game game = new Game(deck);

        Player player1 = game.addPlayer("Player 1");
        game.addPlayer("Player 2");

        game.start();

        assertEquals(Game.Status.IN_PROGRESS, game.getStatus());
        assertNotNull(game.getCurrentPlayer());
        assertEquals(player1.getId(), game.getCurrentPlayer().getId());
    }

    @Test
    void shouldMoveToNextPlayerAfterStand() {
        Deck deck = createDeckInDrawOrder(
                card(Card.Rank.TEN, Card.Suit.HEARTS),
                card(Card.Rank.SEVEN, Card.Suit.HEARTS),

                card(Card.Rank.NINE, Card.Suit.DIAMONDS),
                card(Card.Rank.SEVEN, Card.Suit.DIAMONDS),

                card(Card.Rank.TEN, Card.Suit.CLUBS),
                card(Card.Rank.SEVEN, Card.Suit.CLUBS));

        Game game = new Game(deck);

        Player player1 = game.addPlayer("Player 1");
        Player player2 = game.addPlayer("Player 2");

        game.start();

        assertEquals(player1.getId(), game.getCurrentPlayer().getId());

        game.stand(player1.getId());

        assertEquals(player2.getId(), game.getCurrentPlayer().getId());
        assertEquals(Game.Status.IN_PROGRESS, game.getStatus());
    }

    @Test
    void shouldFinishWhenAllPlayersStand() {
        Game game = new Game();

        Player player1 = game.addPlayer("Player 1");
        Player player2 = game.addPlayer("Player 2");

        game.start();

        if (game.getStatus() == Game.Status.IN_PROGRESS) {
            Player current = game.getCurrentPlayer();

            while (current != null) {
                game.stand(current.getId());
                current = game.getCurrentPlayer();
            }
        }

        assertEquals(Game.Status.FINISHED, game.getStatus());
        assertEquals(2, game.getResults().size());
    }

    @Test
    void shouldFinishImmediatelyWhenDealerHasNaturalBlackjack() {
        Deck deck = createDeckInDrawOrder(
                card(Card.Rank.TEN, Card.Suit.HEARTS),
                card(Card.Rank.SEVEN, Card.Suit.HEARTS),

                card(Card.Rank.NINE, Card.Suit.DIAMONDS),
                card(Card.Rank.SEVEN, Card.Suit.DIAMONDS),

                card(Card.Rank.ACE, Card.Suit.CLUBS),
                card(Card.Rank.KING, Card.Suit.CLUBS));

        Game game = new Game(deck);

        Player player1 = game.addPlayer("Player 1");
        Player player2 = game.addPlayer("Player 2");

        game.start();

        assertEquals(Game.Status.FINISHED, game.getStatus());
        assertNull(game.getCurrentPlayer());

        assertEquals(
                Game.Result.LOSS,
                game.getResults().get(player1.getId()));

        assertEquals(
                Game.Result.LOSS,
                game.getResults().get(player2.getId()));
    }

    @Test
    void shouldRejectActionFromWrongPlayer() {
        Game game = new Game();

        game.addPlayer("Player 1");
        Player player2 = game.addPlayer("Player 2");

        game.start();

        if (game.getCurrentPlayer() != null
                && !game.getCurrentPlayer().getId().equals(player2.getId())) {
            assertThrows(
                    IllegalStateException.class,
                    () -> game.stand(player2.getId()));
        }
    }

    @Test
    void shouldCreateGameSnapshotWithCorrectData() {
        Deck deck = createDeckInDrawOrder(
                card(Card.Rank.TEN, Card.Suit.HEARTS),
                card(Card.Rank.SEVEN, Card.Suit.HEARTS),

                card(Card.Rank.NINE, Card.Suit.DIAMONDS),
                card(Card.Rank.SEVEN, Card.Suit.DIAMONDS),

                card(Card.Rank.TEN, Card.Suit.CLUBS),
                card(Card.Rank.SEVEN, Card.Suit.CLUBS));

        Game game = new Game(deck);

        Player player1 = game.addPlayer("Player 1");
        game.addPlayer("Player 2");

        game.start();

        GameSnapshot snapshot = game.getSnapshot();

        assertEquals("IN_PROGRESS", snapshot.getStatus());

        assertEquals(2, snapshot.getPlayers().size());

        assertEquals("Player 1", snapshot.getPlayers().get(0).getName());
        assertEquals(17, snapshot.getPlayers().get(0).getScore());

        assertEquals(2, snapshot.getPlayers().get(0).getCards().size());

        assertEquals(2, snapshot.getDealerCards().size());
        assertEquals(17, snapshot.getDealerScore());

        assertEquals(
                player1.getId(),
                snapshot.getCurrentPlayerId());

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.getPlayers().clear());

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.getPlayers().get(0).getCards().clear());
    }

}
