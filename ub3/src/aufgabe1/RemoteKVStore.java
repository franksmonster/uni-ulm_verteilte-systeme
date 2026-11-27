package aufgabe1;

import java.rmi.Remote;
import java.rmi.RemoteException;


public interface RemoteKVStore extends Remote {
    /**
     * Reads the value associated with the specified key.
     *
     * @param key the key whose associated value should be retrieved
     * @return the value associated with the specified key
     * @throws RemoteException if the key does not exist or a communication error occurs
     */
    public String readRemote(String key) throws RemoteException;
    /**
     * Stores a key-value pair in the Key-Value Store.
     * If the key already exists, its value is overwritten.
     *
     * @param key the key of the entry to be stored
     * @param value the value to be associated with the key
     * @throws RemoteException if a communication error occurs
     */
    public void  writeRemote(String key, String value) throws RemoteException;
    /**
     * Removes the key-value pair associated with the specified key.
     *
     * @param key the key of the entry to be removed
     * @throws RemoteException if the key does not exist or a communication error occurs
     */
    public void  removeRemote(String key)throws RemoteException;
}
