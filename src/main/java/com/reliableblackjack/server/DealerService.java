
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
    private final MetricsCollector metrics;
    private final boolean idempotencyEnabled;
    private final long delayMillis;

    private final DelaySimulator delaySimulator;

    private final Map<String, ProcessedRequest> processedRequests =
            new HashMap<>();

    private boolean gameCompletionRecorded;

    private enum Operation {
        HIT,
        STAND
    }

    private static class ProcessedRequest {

        private final String playerId;
        private final Operation operation;
        private final GameSnapshot response;

        private ProcessedRequest(
                String playerId,
                Operation operation,
                GameSnapshot response
        ) {
            this.playerId = playerId;
            this.operation = operation;
            this.response = response;
        }
    }

    public DealerService() throws RemoteException {
        this(new MetricsCollector());
    }

    public DealerService(MetricsCollector metrics)
            throws RemoteException {

        super();

        this.game = new Game();
        this.metrics = metrics;

        this.idempotencyEnabled = Boolean.parseBoolean(
                System.getProperty("blackjack.idempotency", "true")
        );

        this.delayMillis = Long.getLong(
                "blackjack.delayMillis", 10000L
        );

        this.delaySimulator = new DelaySimulator(delayMillis);

        System.out.println(
                "Idempotency enabled: " + idempotencyEnabled
        );
        System.out.println(
                "Response delay: " + delayMillis + " ms"
        );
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

        GameSnapshot snapshot = game.getSnapshot();
        recordCompletionIfNeeded(snapshot);

        return snapshot;
    }

    @Override
    public synchronized GameSnapshot hit(
            String playerId,
            String requestId
    ) throws RemoteException {

        validateRequest(playerId, requestId);
        metrics.recordRequest();

        long startTime = System.nanoTime();

        try {
            GameSnapshot previousResponse = getPreviousResponse(
                    playerId, requestId, Operation.HIT
            );

            if (previousResponse != null) {
                metrics.recordDuplicate();

                System.out.println(
                        "Duplicate HIT request detected: " + requestId
                );

                return previousResponse;
            }

            System.out.println(
                    "Processing new HIT request: " + requestId
            );

            game.hit(playerId);
            metrics.recordExecution("HIT");

            GameSnapshot snapshot = game.getSnapshot();

            rememberRequest(
                    playerId, requestId, Operation.HIT, snapshot
            );

            recordCompletionIfNeeded(snapshot);

            delaySimulator.applyDelay();

            return snapshot;

        } finally {
            metrics.recordLatency(System.nanoTime() - startTime);
        }
    }

    @Override
    public synchronized GameSnapshot stand(
            String playerId,
            String requestId
    ) throws RemoteException {

        validateRequest(playerId, requestId);
        metrics.recordRequest();

        long startTime = System.nanoTime();

        try {
            GameSnapshot previousResponse = getPreviousResponse(
                    playerId, requestId, Operation.STAND
            );

            if (previousResponse != null) {
                metrics.recordDuplicate();

                System.out.println(
                        "Duplicate STAND request detected: " + requestId
                );

                return previousResponse;
            }

            System.out.println(
                    "Processing new STAND request: " + requestId
            );

            game.stand(playerId);
            metrics.recordExecution("STAND");

            GameSnapshot snapshot = game.getSnapshot();

            rememberRequest(
                    playerId, requestId, Operation.STAND, snapshot
            );

            recordCompletionIfNeeded(snapshot);

            return snapshot;

        } finally {
            metrics.recordLatency(System.nanoTime() - startTime);
        }
    }

    @Override
    public synchronized GameSnapshot getGameSnapshot()
            throws RemoteException {

        return game.getSnapshot();
    }

    private GameSnapshot getPreviousResponse(
            String playerId,
            String requestId,
            Operation operation
    ) throws RemoteException {

        if (!idempotencyEnabled) {
            return null;
        }

        ProcessedRequest previous = processedRequests.get(requestId);

        if (previous == null) {
            return null;
        }

        if (!previous.playerId.equals(playerId)
                || previous.operation != operation) {

            throw new RemoteException(
                    "Request ID already used for a different operation"
            );
        }

        return previous.response;
    }

    private void rememberRequest(
            String playerId,
            String requestId,
            Operation operation,
            GameSnapshot response
    ) {

        if (!idempotencyEnabled) {
            return;
        }

        processedRequests.put(
                requestId,
                new ProcessedRequest(
                        playerId,
                        operation,
                        response
                )
        );
    }

    private void recordCompletionIfNeeded(GameSnapshot snapshot) {

        if (!gameCompletionRecorded
                && "FINISHED".equals(snapshot.getStatus())) {

            metrics.recordCompletedGame();
            gameCompletionRecorded = true;
        }
    }

    private void validateRequest(
            String playerId,
            String requestId
    ) {

        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Player ID cannot be null or blank"
            );
        }

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException(
                    "Request ID cannot be null or blank"
            );
        }
    }
}
