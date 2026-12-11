
package com.reliableblackjack.remote;

import com.reliableblackjack.remote.dto.GameSnapshot;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface DealerRemote extends Remote {

    String registerPlayer(String playerName) throws RemoteException;

    GameSnapshot startGame() throws RemoteException;

    GameSnapshot hit(String playerId, String requestId)
            throws RemoteException;

    GameSnapshot stand(String playerId, String requestId)
            throws RemoteException;

    GameSnapshot getGameSnapshot() throws RemoteException;
}
