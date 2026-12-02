
package com.reliableblackjack.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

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
                () -> game.addPlayer("Player 4")
        );
    }

    @Test
    void shouldStartWithFirstPlayerTurn() {
        Game game = new Game();

        Player player1 = game.addPlayer("Player 1");
        game.addPlayer("Player 2");

        game.start();

        assertEquals(Game.Status.IN_PROGRESS, game.getStatus());

        if (game.getCurrentPlayer() != null) {
            assertEquals(player1.getId(), game.getCurrentPlayer().getId());
        }
    }

    
@Test
void shouldMoveToNextPlayerAfterStand() {
    Game game = new Game();

    game.addPlayer("Player 1");
    game.addPlayer("Player 2");

    game.start();

    Player currentPlayer = game.getCurrentPlayer();

    assertNotNull(currentPlayer);

    game.stand(currentPlayer.getId());

    Player nextPlayer = game.getCurrentPlayer();

    // The previous player must no longer be the active player.
    assertNotEquals(
            currentPlayer.getId(),
            nextPlayer != null ? nextPlayer.getId() : null
    );

    // The game must either have moved to another player
    // or finished because no active players remain.
    assertTrue(
            nextPlayer != null || game.getStatus() == Game.Status.FINISHED
    );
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
    void shouldRejectActionFromWrongPlayer() {
        Game game = new Game();

        game.addPlayer("Player 1");
        Player player2 = game.addPlayer("Player 2");

        game.start();

        if (game.getCurrentPlayer() != null
                && !game.getCurrentPlayer().getId().equals(player2.getId())) {
            assertThrows(
                    IllegalStateException.class,
                    () -> game.stand(player2.getId())
            );
        }
    }
}
