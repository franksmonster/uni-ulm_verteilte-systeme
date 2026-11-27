package aufgabe2;

import java.rmi.NotBoundException;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;


public class CachedRMIClient implements Subscriber {

    private SubscribeKVStore remoteStore;
    private HashMap<String, String> cache = new HashMap<>();

    /**
     * Creates a new client, connects to the RMI Registry
     * and exports the client object to receive remote callbacks.
     *
     * @param hostName the hostname of the server
     * @param port the port number of the RMI Registry
     */
    public CachedRMIClient(String hostName, int port) {
        try {
            Registry registry = LocateRegistry.getRegistry(hostName, port);

            remoteStore = (SubscribeKVStore) registry.lookup("KVStore");

            UnicastRemoteObject.exportObject(this, 0);

        } catch (RemoteException | NotBoundException e) {
            System.out.println("Connection failed");
        }
    }

    /**
     * Writes a key-value pair to the remote store and the local cache.
     * Subscribes the client to updates for the specified key.
     *
     * @param key the key of the entry to be stored
     * @param value the value to be associated with the key
     */
    public void write(String key, String value) {
        try {
            remoteStore.writeRemote(key, value);
            cache.put(key, value);
            remoteStore.subscribe(key, this);
        } catch (RemoteException e) {
            System.out.println("Write failed");
        }
    }

    /**
     * Removes a key-value pair from the remote store and the local cache.
     *
     * @param key the key of the entry to be removed
     */
    public void remove(String key) {
        try {
            remoteStore.removeRemote(key);
            cache.remove(key);
        } catch (RemoteException e) {
            System.out.println("Remove failed");
        }
    }

    /**
     * Reads a value from the local cache.
     * If the key is not cached, the value is retrieved from the remote store
     * and stored in the local cache. The client then subscribes to updates
     * for the specified key.
     *
     * @param key the key whose associated value should be retrieved
     * @return the cached or remotely retrieved value, or null if the key does not exist
     */
    public String read(String key) {
        if (cache.containsKey(key))
            return cache.get(key);

        try {
            String value = remoteStore.readRemote(key);
            cache.put(key, value);
            remoteStore.subscribe(key, this);
            return value;
        } catch (RemoteException e) {
            return null;
        }
    }

    /**
     * Updates an existing entry in the local cache.
     * This method is called remotely by the server when the value changes.
     *
     * @param key the key of the entry to be updated
     * @param value the new value associated with the key
     * @throws RemoteException if the key does not exist in the local cache
     */
    @Override
    public void updateEntry(String key, String value) throws RemoteException {
        if (!cache.containsKey(key))
            throw new RemoteException("Key not in cache!");

        cache.put(key, value);
    }

    /**
     * Removes an existing entry from the local cache.
     * This method is called remotely by the server when the entry is deleted.
     *
     * @param key the key of the entry to be removed
     * @throws RemoteException if the key does not exist in the local cache
     */
    @Override
    public void removeEntry(String key) throws RemoteException {
        if (!cache.containsKey(key))
            throw new RemoteException("Key not in cache!");

        cache.remove(key);
    }
}