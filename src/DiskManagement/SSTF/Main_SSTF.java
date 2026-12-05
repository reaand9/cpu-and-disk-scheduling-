package DiskManagement.SSTF;

/* -- Assigned member: Jewel Jose T. Chua -- */

import java.util.*;

public class Main_SSTF {

	public static class SSTFResult {
		public final int[] seekSequence;
		public final int[] stepMovements;
		public final int sequenceCount;
		public final int totalHeadMovement;
		public final double averageSeekDistance;

		public SSTFResult(int[] seekSequence, int[] stepMovements, int sequenceCount,
				int totalHeadMovement, double averageSeekDistance) {
			this.seekSequence = seekSequence;
			this.stepMovements = stepMovements;
			this.sequenceCount = sequenceCount;
			this.totalHeadMovement = totalHeadMovement;
			this.averageSeekDistance = averageSeekDistance;
		}
	}

	public static SSTFResult computeSSTF(int initialHead, int[] requests, int requestCount) {
		List<Integer> pending = new ArrayList<>();
		for (int i = 0; i < requestCount; i++) {
			pending.add(requests[i]);
		}

		int current = initialHead;
		int total = 0;
		int[] seq = new int[requestCount];
		int[] steps = new int[requestCount];
		int idx = 0;

		while (!pending.isEmpty()) {
			int closest = 0;
			int shortest = Math.abs(pending.get(0) - current);

			for (int i = 1; i < pending.size(); i++) {
				int distance = Math.abs(pending.get(i) - current);
				if (distance < shortest) {
					closest = i;
					shortest = distance;
				}
			}

			int next = pending.remove(closest);
			seq[idx] = next;
			steps[idx] = shortest;
			idx++;
			total += shortest;
			current = next;
		}

		double avg = requestCount > 0 ? (double) total / requestCount : 0.0;
		return new SSTFResult(seq, steps, idx, total, avg);
	}

}