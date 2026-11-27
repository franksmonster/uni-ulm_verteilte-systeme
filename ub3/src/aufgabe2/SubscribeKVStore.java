package aufgabe2;

import aufgabe1.RemoteKVStore;

import java.rmi.RemoteException;


public interface SubscribeKVStore extends RemoteKVStore {

    /**
     * Registers a subscriber for updates to the specified key.
     * The subscriber will be notified when the associated value changes
     * or the entry is removed.
     *
     * @param key the key for which the subscription should be created
     * @param sub the subscriber that should receive update notifications
     * @throws RemoteException if the specified key does not exist
     * or a communication error occurs
     */
    void subscribe(String key, Subscriber sub) throws RemoteException;

    /**
     * Removes an existing subscription for the specified key.
     *
     * @param key the key for which the subscription should be removed
     * @param sub the subscriber whose subscription should be removed
     * @throws RemoteException if the specified key does not exist
     * or a communication error occurs
     */
    void unsubscribe(String key, Subscriber sub) throws RemoteException;
}