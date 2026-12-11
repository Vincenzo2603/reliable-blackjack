
package com.reliableblackjack.server;

import com.reliableblackjack.game.Game;
import com.reliableblackjack.game.Player;
import com.reliableblackjack.remote.DealerRemote;
import com.reliableblackjack.remote.dto.GameSnapshot;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class DealerService extends UnicastRemoteObject
        implements DealerRemote {

    private static final long serialVersionUID = 1L;

    private final Game game;

    public DealerService() throws RemoteException {
        super();
        this.game = new Game();
    }

    @Override
    public synchronized String registerPlayer(String playerName)
            throws RemoteException {

        Player player = game.addPlayer(playerName);
        return player.getId();
    }

    @Override
    public synchronized GameSnapshot startGame()
            throws RemoteException {

        game.start();
        return game.getSnapshot();
    }

    @Override
    public synchronized GameSnapshot hit(String playerId, String requestId)
            throws RemoteException {

        validateRequestId(requestId);

        // TODO: implementare la deduplicazione tramite requestId.
        game.hit(playerId);

        return game.getSnapshot();
    }

    @Override
    public synchronized GameSnapshot stand(String playerId, String requestId)
            throws RemoteException {

        validateRequestId(requestId);

        // TODO: implementare la deduplicazione tramite requestId.
        game.stand(playerId);

        return game.getSnapshot();
    }

    @Override
    public synchronized GameSnapshot getGameSnapshot()
            throws RemoteException {

        return game.getSnapshot();
    }

    private void validateRequestId(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException(
                    "Request ID cannot be null or blank");
        }
    }
}
