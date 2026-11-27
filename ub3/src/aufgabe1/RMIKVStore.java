package aufgabe1;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;


public class RMIKVStore implements RemoteKVStore {
    private HashMap<String, String> store;

    /**
     * Initializes the Key-Value Store and starts the RMI server.
     * Creates an RMI Registry, exports the remote object
     * and registers it under the name "KVStore".
     *
     * @throws RuntimeException if an RMI error occurs during server initialization
     */
    public RMIKVStore() {
        try {
            store = new HashMap<>();

            Registry registry = LocateRegistry.createRegistry(41337);

            RemoteKVStore skeleton =
                    (RemoteKVStore) UnicastRemoteObject.exportObject(this, 41338);

            registry.rebind("KVStore", skeleton);
            System.out.println("RMI Server gestartet!");

        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String readRemote(String key) throws RemoteException {
        if (!store.containsKey(key)) {
            throw new RemoteException("Key nicht gefunden!");
        }

        return store.get(key);
    }

    @Override
    public void writeRemote(String key, String value) throws RemoteException {
        store.put(key, value);
    }

    @Override
    public void removeRemote(String key) throws RemoteException {
        if (!store.containsKey(key)) {
            throw new RemoteException("Key nicht gefunden!");
        }

        store.remove(key);
    }

    /**
     * Main method that starts the RMI Key-Value Store server.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        RMIKVStore server = new RMIKVStore();
    }
}
