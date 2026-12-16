package uulm.in.vs.ex5.task2;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public class VectorClock {
	private int id;
	private ArrayList<Long> vector;
	private int size;

	public VectorClock(Collection<Long> C, int id) {
		this.vector = new ArrayList<>(C);
		this.id = id;
		this.size = this.vector.size();
	}

	public VectorClock(int size, int id) {
		this.vector = new ArrayList<Long>(0);

		for (int i = 0; i < size; i++) {
			this.vector.add(0L);
		}

		this.id = id;
		this.size = size;
	}

	/**
	 * Returns all times in the vector
	 */
	public long[] getTime() {
		long[] arrayVC = new long[this.vector.size()];

		for (int i = 0; i < this.vector.size(); i++) {
			arrayVC[i] = this.vector.get(i);
		}

		return arrayVC;
	}

	/**
	 * Also returns incremented time for own processID
	 */
	public long increment() {
		this.vector.set(id, (getTime(id) + 1));
		return getTime(id);
	}

	/**
	 * Returns time of given id
	 */
	public long getTime(int id) {
		return this.vector.get(id);
	}

	public long merge(VectorClock b) throws IllegalArgumentException {

		if (b == null || this.size != b.size) {
			throw new IllegalArgumentException();
		}

		for (int i = 0; i < this.size; i++) {
			this.vector.set(i, Math.max(this.vector.get(i), b.vector.get(i)));
		}

		return increment();
	}

	public long size() {
		return this.vector.size();
	}

	/**
	 * Greater-or-Equals comparison IllegalArgumentException is thrown when vectors
	 * are of different size.
	 */
	public boolean geq(VectorClock b) throws IllegalArgumentException {

		if (this.size != b.size()) {
			throw new IllegalArgumentException();
		}

		boolean isGreater = false;

		if (this.equals(b)) {
			return true;
		}

		for (int i = 0; i < size; i++) {
			if (this.vector.get(i) > b.vector.get(i)) {
				isGreater = true;
				return isGreater;
			}
		}

		return false;
	}

	/**
	 *
	 * @return Positive if a>b, Negative if a<b, 0 if a==b, empty Optional if not
	 *         ordered
	 * @throws IllegalArgumentException If Vectors are of different size
	 */
	public static Optional<Integer> compare(VectorClock a, VectorClock b) throws IllegalArgumentException {
		
		if (a == null || b == null || a.size != b.size) {
			throw new IllegalArgumentException();
		}

		boolean aGreater = false;
		boolean bGreater = false;

		for (int i = 0; i < a.size; i++) {

			if (a.vector.get(i) > b.vector.get(i)) {
				aGreater = true;
			}

			if (a.vector.get(i) < b.vector.get(i)) {
				bGreater = true;
			}
		}

		if (aGreater && bGreater) {
			return Optional.empty();
		} else if (aGreater) {
			return Optional.of(1);
		} else if (bGreater) {
			return Optional.of(-1);
		} else {
			return Optional.of(0);
		}
	}

	public boolean equals(VectorClock b) {
		if (this.size != b.size()) {
			return false;
		}

		for (int i = 0; i < this.size(); i++) {
			if (this.vector.get(i) != b.vector.get(i)) {
				return false;
			}
		}
		return true;
	}
}
