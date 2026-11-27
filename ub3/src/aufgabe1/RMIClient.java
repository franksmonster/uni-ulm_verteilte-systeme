package aufgabe1;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIClient {
    private RemoteKVStore remoteStore;

    /**
     * Creates a new RMI client and connects to the remote Key-Value Store.
     *
     * @param hostname the hostname of the server hosting the RMI Registry
     * @param port the port number of the RMI Registry
     * @throws RuntimeException if a remote communication error occurs
     */
    public RMIClient(String hostname, int port) {
        try {
            Registry registry = LocateRegistry.getRegistry(hostname, port);
            remoteStore = (RemoteKVStore) registry.lookup("KVStore");
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        } catch (NotBoundException e) {
            System.out.println("Service is not available");
        }
    }

    /**
     * Main method demonstrating the functionality of the remote Key-Value Store.
     * Writes a key-value pair, reads its value, removes the entry
     * and attempts to read the removed key.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        RMIClient client = new RMIClient("localhost", 41337);

        try {
            client.remoteStore.writeRemote("name", "Kylian Mbappé");
            System.out.println(client.remoteStore.readRemote("name"));
            client.remoteStore.removeRemote("name");
            System.out.println(client.remoteStore.readRemote("name"));

        } catch (RemoteException e) {
            System.out.println("Remote call failed: " + e.getMessage());
        }
    }
}
