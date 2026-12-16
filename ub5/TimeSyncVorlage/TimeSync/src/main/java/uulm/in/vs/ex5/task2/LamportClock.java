package uulm.in.vs.ex5.task2;

public class LamportClock implements Comparable<LamportClock> {
	private long time;

	public LamportClock() {
		time = 0;
	}

	public LamportClock(long init) {
		time = init;
	}

	public long getTime() {
		return time;
	}

	/**
	 * Also returns incremented time.
	 */
	public long increment() {
		return ++time;
	}

	public long merge(LamportClock b) {
		if (b.getTime() > this.time) {
			this.time = b.getTime();
		}

		return increment();
	}

	public static LamportClock merge(LamportClock a, LamportClock b) {
		long time = Math.max(a.getTime(), b.getTime());
		LamportClock mergedLC = new LamportClock(time);
		mergedLC.increment();
		return mergedLC;
	}

	public static int compare(LamportClock a, LamportClock b) {
		return Long.compare(a.getTime(), b.getTime());
	}

	public boolean equals(LamportClock b) {
		return this.time == b.getTime();
	}

	@Override
	public int compareTo(LamportClock l) {
		return compare(this, l);
	}
}
