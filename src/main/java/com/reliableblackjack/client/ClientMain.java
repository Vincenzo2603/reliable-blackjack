
package com.reliableblackjack.client;

import com.reliableblackjack.remote.DealerRemote;
import com.reliableblackjack.remote.dto.GameSnapshot;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class ClientMain {

    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "DealerService";
    private static final int REQUEST_TIMEOUT_SECONDS = 2;
    private static final int MAX_RETRIES = 1;
    private static final int RETRY_DELAY_MILLIS = 500;

    private static final ExecutorService remoteExecutor =
            Executors.newCachedThreadPool(task -> {
                Thread thread = new Thread(task, "rmi-request-worker");
                thread.setDaemon(true);
                return thread;
            });

    public static void main(String[] args) {

        String serverHost = args.length > 0
                ? args[0]
                : "localhost";

        try {
            Registry registry = LocateRegistry.getRegistry(
                    serverHost,
                    RMI_PORT
            );

            DealerRemote dealer = (DealerRemote) registry.lookup(
                    SERVICE_NAME
            );

            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter your player name: ");
            String playerName = scanner.nextLine();

            String playerId = dealer.registerPlayer(playerName);

            System.out.println("Registered successfully.");
            System.out.println("Your player ID: " + playerId);

            while (true) {

                GameSnapshot snapshot = dealer.getGameSnapshot();

                printSnapshot(snapshot);

                if ("FINISHED".equals(snapshot.getStatus())) {
                    System.out.println("Game finished.");
                    break;
                }

                if ("WAITING".equals(snapshot.getStatus())) {

                    boolean isFirstPlayer =
                            !snapshot.getPlayers().isEmpty()
                            && playerId.equals(
                                    snapshot.getPlayers().get(0).getId()
                            );

                    if (isFirstPlayer) {
                        System.out.println(
                                "You are the first registered player."
                        );
                        System.out.print(
                                "Type START to begin the game: "
                        );

                        String command = scanner.nextLine();

                        if ("START".equalsIgnoreCase(command.trim())) {
                            dealer.startGame();
                        }
                    } else {
                        System.out.println(
                                "Waiting for the first player to start..."
                        );
                        Thread.sleep(1000);
                    }

                    continue;
                }

                if (!playerId.equals(snapshot.getCurrentPlayerId())) {
                    System.out.println("Waiting for your turn...");
                    Thread.sleep(1000);
                    continue;
                }

                System.out.println("Your turn!");
                System.out.println("1. HIT");
                System.out.println("2. STAND");
                System.out.print("Choose an action: ");

                String choice = scanner.nextLine();

                String requestId = UUID.randomUUID().toString();

                if ("1".equals(choice)) {

                    boolean completed = false;

                    for (int attempt = 0;
                            attempt <= MAX_RETRIES;
                            attempt++) {

                        System.out.println(
                                "Sending HIT request. Attempt: "
                                        + (attempt + 1)
                        );

                        Future<GameSnapshot> hitFuture =
                                remoteExecutor.submit(
                                        () -> dealer.hit(playerId, requestId)
                                );

                        try {
                            hitFuture.get(
                                    REQUEST_TIMEOUT_SECONDS,
                                    TimeUnit.SECONDS
                            );

                            System.out.println("HIT response received.");
                            completed = true;
                            break;

                        } catch (TimeoutException e) {

                            hitFuture.cancel(true);

                            System.out.println(
                                    "TIMEOUT: HIT response not received "
                                            + "within "
                                            + REQUEST_TIMEOUT_SECONDS
                                            + " seconds."
                            );

                            if (attempt < MAX_RETRIES) {
                                System.out.println(
                                        "Retrying the same HIT request..."
                                );

                                Thread.sleep(RETRY_DELAY_MILLIS);
                            }

                        } catch (ExecutionException e) {

                            System.err.println(
                                    "HIT request failed: " + e.getCause()
                            );
                            break;

                        } catch (InterruptedException e) {

                            hitFuture.cancel(true);
                            Thread.currentThread().interrupt();

                            System.err.println(
                                    "HIT request interrupted."
                            );
                            return;
                        }
                    }

                    if (!completed) {

                        System.out.println(
                                "HIT response was not confirmed."
                        );

                        System.out.println(
                                "Refreshing authoritative game state "
                                        + "before another action..."
                        );

                        GameSnapshot refreshedSnapshot =
                                dealer.getGameSnapshot();

                        printSnapshot(refreshedSnapshot);

                        if ("FINISHED".equals(
                                refreshedSnapshot.getStatus())) {

                            System.out.println("Game finished.");
                            break;
                        }
                    }

                } else if ("2".equals(choice)) {

                    dealer.stand(playerId, requestId);

                } else {

                    System.out.println("Invalid choice.");
                }
            }

        } catch (Exception e) {
            System.err.println("Client error:");
            e.printStackTrace();
        }
    }

    private static void printSnapshot(GameSnapshot snapshot) {

        System.out.println("\n========== GAME STATUS ==========");
        System.out.println("Status: " + snapshot.getStatus());

        snapshot.getPlayers().forEach(player -> {
            System.out.println(
                    player.getName() + " - Score: " + player.getScore()
            );
        });

        System.out.println(
                "Dealer score: " + snapshot.getDealerScore()
        );

        if (snapshot.getCurrentPlayerId() != null) {
            System.out.println(
                    "Current player ID: " + snapshot.getCurrentPlayerId()
            );
        }

        if (!snapshot.getResults().isEmpty()) {
            System.out.println("Results:");
            snapshot.getResults().forEach((id, result) ->
                    System.out.println(id + ": " + result)
            );
        }

        System.out.println("=================================\n");
    }
}
