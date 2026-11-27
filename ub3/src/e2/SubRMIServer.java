package e2;

import java.rmi.RemoteException;

public class SubRMIServer {

    public static void main(String[] args) throws RemoteException {
    	
        SubRMIKVStore store = new SubRMIKVStore();
        
        System.out.println("RMI Server is running.");
        
    }

}
