
package com.reliableblackjack.server;

import com.reliableblackjack.remote.DealerRemote;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {

    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "DealerService";

    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);

            DealerRemote dealer = new DealerService();

            registry.rebind(SERVICE_NAME, dealer);

            System.out.println("Dealer server is running.");
            System.out.println("RMI Registry port: " + RMI_PORT);
            System.out.println("Service name: " + SERVICE_NAME);

        } catch (Exception e) {
            System.err.println("Could not start Dealer server:");
            e.printStackTrace();
        }
    }
}
