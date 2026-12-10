package uulm.in.vs.ex5.task1;

import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;

/**
 * @author David Mödinger
 * 
 */

public class SynchronizedClock implements Clock {
	
	private ScheduledExecutorService scheduler;
	private int initDelayMS = 0;
	private int periodMS = 1000;
	
	private BaseClock baseClock;
	private int numReq = 0;
	
	private ZMQ.Socket socket = null;
	
	
	/**
	 * Initializes the Class and connects to the JeroMQ-Server and requests a timestamp.
	 * 
	 * @param context JeroMQContext
	 * @param host Host-URL
	 * @param numRequests Number of request per sync-cycle
	 */
    public SynchronizedClock(ZContext context, String host, int numRequests) {
    	baseClock = new BaseClock();
    	numReq = numRequests;
    	// Creates the scheduler instance.
    	scheduler = Executors.newSingleThreadScheduledExecutor();
    	
    	JeroMQConnectToServer(context, host);
    	
    	JeroMQRequestServerTime();
    	
    	Future<?> syncFuture = scheduler.scheduleAtFixedRate(
    				syncWithJeroMQServer(), 
    				initDelayMS, 
    				periodMS, 
    				TimeUnit.MILLISECONDS);
    }

    /**
     * Connects to the JeroMQ-Server but does not request a timestamp right 
     * away but initializes the clock with start.
     * 
     * @param context
     * @param host
     * @param numRequests
     * @param start
     */
    public SynchronizedClock(ZContext context, String host, int numRequests, long start) {
        baseClock = new BaseClock(start);
        numReq = numRequests;
        
    	scheduler = Executors.newSingleThreadScheduledExecutor();
    	
    	JeroMQConnectToServer(context, host);
    	
    	Future<?> syncFuture = scheduler.scheduleAtFixedRate(
				syncWithJeroMQServer(), 
				initDelayMS, 
				periodMS, 
				TimeUnit.MILLISECONDS);   
    
    }
    

    public long getTime() {
		return 0; 
        // TODO
    
    }
    
    /**
     * 
     */
    private Runnable syncWithJeroMQServer() {
    	
    	
    	// TODO
    	
		return baseClock;
    	
    	
    }
    
    /**
     * Connects to the given JermoMQ-Server.
     * 
     * @param context: ZermoMQContext
     * @param host: Host-URL
     */
    private void JeroMQConnectToServer(ZContext context, String host) {
    	try {
    		socket = context.createSocket(SocketType.REQ);
    		socket.connect("tcp://" + host);
    		    		
    	} catch (Exception e) {        	
            System.err.println("[Exception] " + e.toString());
            e.printStackTrace();
    	}
    }
    
    /**
     * Clean up JeroMQ after shutdown.
     */
    private void JeroMQCleanUp() {
    	// First close JeroMQ-Socket.
    	socket.close();
    	
    	// TODO?
    }    
    
    /**
     * Requests a timestamp from the JeroMQ-Server and logs it.
     * 
     * @return serverTimeMS: server-timestamp in milliseconds.
     */
    private long JeroMQRequestServerTime() {
    	// Random String works:
    	String clientRequest = "hallo"; 
    	
    	String serverResponse;
    	
    	long serverTimeMS = 0;
    	
    	if (socket == null) {
    		System.err.println("No connection to server established!");
    		return 0;
    	}

    	socket.send(clientRequest.getBytes());
    	serverResponse = socket.recvStr();
    	serverTimeMS = Long.parseLong(serverResponse);

		// Log the response:
		System.out.println("[Raw response] " + serverResponse);
		
		System.out.println("[ServerTime] " + 
		    		String.format("%02d min, %02d sec", 
		        	    TimeUnit.MILLISECONDS.toMinutes(serverTimeMS),
		        	    TimeUnit.MILLISECONDS.toSeconds(serverTimeMS) - 
		        	    TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(serverTimeMS))
		        	));
		
    	return serverTimeMS;
    }
}































