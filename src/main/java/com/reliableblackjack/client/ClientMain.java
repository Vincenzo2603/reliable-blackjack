
package com.reliableblackjack.client;

import com.reliableblackjack.remote.DealerRemote;
import com.reliableblackjack.remote.dto.GameSnapshot;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.UUID;

public class ClientMain {

    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "DealerService";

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
                    dealer.hit(playerId, requestId);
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
