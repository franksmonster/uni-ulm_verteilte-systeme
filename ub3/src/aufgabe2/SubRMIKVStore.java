package aufgabe2;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;

public class SubRMIKVStore implements SubscribeKVStore {

    private HashMap<String, String> store = new HashMap<>();
    private HashMap<String, ArrayList<Subscriber>> subscriptions = new HashMap<>();

    /**
     * Initializes the Key-Value Store and starts the RMI server.
     * Creates an RMI Registry, exports the remote object
     * and registers the service under the name "KVStore".
     *
     * @throws RuntimeException if an RMI error occurs during server initialization
     */
    public SubRMIKVStore() {
        try {
            Registry registry = LocateRegistry.createRegistry(41337);

            SubscribeKVStore skeleton =
                    (SubscribeKVStore) UnicastRemoteObject.exportObject(this, 41338);

            registry.rebind("KVStore", skeleton);

            System.out.println("Server started!");

        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reads the value associated with the specified key.
     *
     * @param key the key whose associated value should be retrieved
     * @return the value associated with the specified key
     * @throws RemoteException if the key does not exist
     */
    public String readRemote(String key) throws RemoteException {
        if (!store.containsKey(key))
            throw new RemoteException("Key not found!");

        return store.get(key);
    }

    /**
     * Stores or updates a key-value pair in the Key-Value Store.
     * Notifies all subscribers of the specified key about the new value.
     * Unreachable subscribers are removed from the subscription list.
     *
     * @param key the key of the entry to be stored
     * @param value the new value associated with the key
     * @throws RemoteException if a communication error occurs
     */
    public void writeRemote(String key, String value) throws RemoteException {
        store.put(key, value);

        if (subscriptions.containsKey(key)) {
            for (Subscriber sub : new ArrayList<>(subscriptions.get(key))) {
                try {
                    sub.updateEntry(key, value);
                } catch (RemoteException e) {
                    subscriptions.get(key).remove(sub);
                }
            }
        }
    }

    /**
     * Removes a key-value pair from the Key-Value Store.
     * Notifies all subscribers that the entry has been removed
     * and deletes the corresponding subscription list.
     *
     * @param key the key of the entry to be removed
     * @throws RemoteException if the key does not exist
     */
    public void removeRemote(String key) throws RemoteException {
        if (!store.containsKey(key))
            throw new RemoteException("Key not found!");

        store.remove(key);

        if (subscriptions.containsKey(key)) {
            for (Subscriber sub : new ArrayList<>(subscriptions.get(key))) {
                try {
                    sub.removeEntry(key);
                } catch (RemoteException e) {
                    // Client unavailable
                }
            }

            subscriptions.remove(key);
        }
    }

    public void subscribe(String key, Subscriber sub) throws RemoteException {
        if (!store.containsKey(key))
            throw new RemoteException("Key not found!");

        subscriptions.putIfAbsent(key, new ArrayList<>());

        if (!subscriptions.get(key).contains(sub))
            subscriptions.get(key).add(sub);
    }

    public void unsubscribe(String key, Subscriber sub) throws RemoteException {
        if (!store.containsKey(key))
            throw new RemoteException("Key not found!");

        if (subscriptions.containsKey(key))
            subscriptions.get(key).remove(sub);
    }

    /**
     * Main method that starts the remote Key-Value Store server.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        new SubRMIKVStore();
    }
}