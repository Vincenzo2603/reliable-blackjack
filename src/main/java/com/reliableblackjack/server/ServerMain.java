
package com.reliableblackjack.server;

import com.reliableblackjack.remote.DealerRemote;

import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {

    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "DealerService";

    public static void main(String[] args) {

        MetricsCollector metrics = new MetricsCollector();

        boolean idempotencyEnabled = Boolean.parseBoolean(
                System.getProperty("blackjack.idempotency", "true")
        );

        long delayMillis = Long.getLong(
                "blackjack.delayMillis", 10000L
        );

        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);

            DealerRemote dealer = new DealerService(metrics);

            registry.rebind(SERVICE_NAME, dealer);

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    metrics.writeCsv(
                            Paths.get("results", "server-metrics.csv"),
                            idempotencyEnabled,
                            delayMillis
                    );

                    System.out.println(
                            "Metrics saved to results/server-metrics.csv"
                    );

                } catch (Exception e) {
                    System.err.println(
                            "Could not save metrics: " + e.getMessage()
                    );
                }
            }));

            System.out.println("Dealer server is running.");
            System.out.println("RMI Registry port: " + RMI_PORT);
            System.out.println("Service name: " + SERVICE_NAME);

        } catch (Exception e) {
            System.err.println("Could not start Dealer server:");
            e.printStackTrace();
        }
    }
}
