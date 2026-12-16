
package com.reliableblackjack.server;

import com.reliableblackjack.simulation.DelaySimulator;
import com.reliableblackjack.game.Game;
import com.reliableblackjack.game.Player;
import com.reliableblackjack.remote.DealerRemote;
import com.reliableblackjack.remote.dto.GameSnapshot;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class DealerService extends UnicastRemoteObject
        implements DealerRemote {

    private static final long serialVersionUID = 1L;

    private final Game game;

    private final DelaySimulator delaySimulator =
            new DelaySimulator(5000);

    // Memorizza le risposte delle richieste già elaborate.
    private final Map<String, GameSnapshot> processedRequests =
            new HashMap<>();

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
    public synchronized GameSnapshot hit(
            String playerId,
            String requestId
    ) throws RemoteException {

        validateRequestId(requestId);

        // Se la richiesta è già stata elaborata,
        // restituisce la risposta precedente.
        if (processedRequests.containsKey(requestId)) {
            System.out.println(
                    "Duplicate HIT request detected: " + requestId
            );

            return processedRequests.get(requestId);
        }

        // Prima esecuzione della richiesta.
        System.out.println(
                "Processing new HIT request: " + requestId
        );

        game.hit(playerId);

        GameSnapshot snapshot = game.getSnapshot();

        // Registra la risposta prima di restituirla.
        processedRequests.put(requestId, snapshot);

        // Simula un ritardo prima di inviare la risposta.
        delaySimulator.applyDelay();

        return snapshot;
    }

    @Override
    public synchronized GameSnapshot stand(
            String playerId,
            String requestId
    ) throws RemoteException {

        validateRequestId(requestId);

        // Se la richiesta è già stata elaborata,
        // restituisce la risposta precedente.
        if (processedRequests.containsKey(requestId)) {
            System.out.println(
                    "Duplicate STAND request detected: " + requestId
            );

            return processedRequests.get(requestId);
        }

        // Prima esecuzione della richiesta.
        System.out.println(
                "Processing new STAND request: " + requestId
        );

        game.stand(playerId);

        GameSnapshot snapshot = game.getSnapshot();

        // Registra la risposta.
        processedRequests.put(requestId, snapshot);

        return snapshot;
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
