
package e2;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;

public class SubRMIKVStore extends UnicastRemoteObject
        implements SubscribeKVStore {

    private static final long serialVersionUID = 1L;

    // Local Key-Value-Store.
    private HashMap<String, String> store = new HashMap<>();

    // Stores every subscribed client for each key.
    private HashMap<String, ArrayList<Subscriber>> subscriptions
            = new HashMap<>();

    protected SubRMIKVStore() throws RemoteException {
        super();

        try {
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("SubRMIKVStore", this);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

        @Override
    public String readRemote(String key) throws RemoteException {

        if (store.containsKey(key)) {
            return store.get(key);
        }

        throw new RemoteException();
    }

    @Override
    public void writeRemote(String key, String value) throws RemoteException {

        store.put(key, value);

        if (subscriptions.containsKey(key)) {

            for (Subscriber sub : subscriptions.get(key)) {
                sub.updateEntry(key, value);
            }
        }
    }

    @Override
    public void removeRemote(String key) throws RemoteException {

        if (!store.containsKey(key)) {
            throw new RemoteException();
        }

        store.remove(key);

        if (subscriptions.containsKey(key)) {

            for (Subscriber sub : subscriptions.get(key)) {
                sub.removeEntry(key);
            }

            subscriptions.remove(key);
        }
    }

    @Override
    public void subscribe(String key, Subscriber sub) throws RemoteException {

        if (!store.containsKey(key)) {
            throw new RemoteException();
        }

        subscriptions.computeIfAbsent(
                key, k -> new ArrayList<>()
        );

        if (!subscriptions.get(key).contains(sub)) {
            subscriptions.get(key).add(sub);
        }
    }

    @Override
    public void unsubscribe(String key, Subscriber sub) throws RemoteException {

        if (!store.containsKey(key)) {
            throw new RemoteException();
        }

        if (subscriptions.containsKey(key)) {

            subscriptions.get(key).remove(sub);

            if (subscriptions.get(key).isEmpty()) {
                subscriptions.remove(key);
            }
        }
    }

}
