package uulm.in.vs.ex5.task1;

import org.zeromq.ZContext;

public class Main {

	public static void main(String[] args) {
        ZContext context = new ZContext();
        String host = "vs.lxd-vs.uni-ulm.de:3322";
		
		Clock initial = new SynchronizedClock(context, host, 5);

	}

}
