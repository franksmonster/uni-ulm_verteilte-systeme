package aufgabe2;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Subscriber extends Remote {

    /**
     * Updates an existing entry in the subscriber's local cache.
     *
     * @param key the key of the entry to be updated
     * @param value the new value associated with the key
     * @throws RemoteException if no entry for the specified key exists
     * or a communication error occurs
     */
    void updateEntry(String key, String value) throws RemoteException;

    /**
     * Removes an existing entry from the subscriber's local cache.
     *
     * @param key the key of the entry to be removed
     * @throws RemoteException if no entry for the specified key exists
     * or a communication error occurs
     */
    void removeEntry(String key) throws RemoteException;
}