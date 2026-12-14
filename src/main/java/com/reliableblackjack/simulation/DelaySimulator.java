
package com.reliableblackjack.simulation;

import java.rmi.RemoteException;

public class DelaySimulator {

    private final long delayMillis;

    public DelaySimulator(long delayMillis) {
        if (delayMillis < 0) {
            throw new IllegalArgumentException(
                    "Delay cannot be negative");
        }

        this.delayMillis = delayMillis;
    }

    public void applyDelay() throws RemoteException {
        if (delayMillis == 0) {
            return;
        }

        try {
            System.out.println(
                    "Simulating network delay: "
                            + delayMillis + " ms");

            Thread.sleep(delayMillis);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new RemoteException(
                    "Delay simulation was interrupted", e);
        }
    }
}
