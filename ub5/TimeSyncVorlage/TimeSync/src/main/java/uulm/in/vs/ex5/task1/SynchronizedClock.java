package uulm.in.vs.ex5.task1;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

/**
 * @author David Mödinger
 * 
 */

public class SynchronizedClock implements Clock {
	private BaseClock baseClock;
	private int numReq = 0;
	private ZMQ.Socket socket = null;
	
    public SynchronizedClock(ZContext context, String host, int numRequests) {
    	baseClock = new BaseClock();
    	numReq = numRequests;
    	
    	JeroMQConnectToServer(context, host);
    	
    }

    public SynchronizedClock(ZContext context, String host, int numRequests, long start) {
        baseClock = new BaseClock(start);
        numReq = numRequests;
        
    	JeroMQConnectToServer(context, host);

    
    
    }
    

    public long getTime() {
		return 0; 
        // TODO
    
    }
    
    private void JeroMQConnectToServer(ZContext context, String host) {
    	try (context) {
    		socket = context.createSocket(SocketType.REQ);
    		socket.connect("tcp://" + host);
    		
    		// Soll in extra Funktion, nur Test:
    		socket.send("Wieviel Uhr ham mas?".getBytes());
    		
    		System.out.println("Server-Uhrzeit: " + socket.recvStr());
    	}
    }
    
    private long JeroMQRequestServerTime() {
    	long serverTime = 0;
    	
    	return serverTime;
    }
}































