package DiskManagement.SSTF;

// -- Assigned member: Jewel Jose T. Chua -- //

import java.util.*;

public class Main_SSTF {

	public static void main(String[] args) {
		Scanner in = new Scanner(System.in);
		List<Integer> pending = new ArrayList<>();
		int head, n, request, current, closest, shortest, distance, next;
		int total = 0;
		String path; // seek path

		System.out.println("SSTF DISK SCHEDULING");

		System.out.print("Enter initial head position: ");
		head = in.nextInt();
		while (head < 0) { // bawal negative
			System.out.print("INVALID HEAD POSITION\nPlease enter 0 or higher: ");
			head = in.nextInt();
		}

		System.out.print("Enter number of requests: ");
		n = in.nextInt();
		while (n < 1) { // at least 1 request
			System.out.print("INVALID NUMBER\nPlease enter 1 or higher: ");
			n = in.nextInt();
		}

		for (int i = 0; i < n; i++) {
			System.out.print("Request " + (i + 1) + ": ");
			request = in.nextInt();
			while (request < 0) { // bawal negative
				System.out.print("INVALID REQUEST\nPlease enter 0 or higher: ");
				request = in.nextInt();
			}
			pending.add(request); // add the request to the waiting list
		}

		current = head; // head starts at the initial position
		path = String.valueOf(head); // seek path starts at the initial head
		System.out.println("\nSSTF RESULT");

		//repeat until all requests are done
		while (!pending.isEmpty()) {
			closest = 0; // index ng closest request assume the first one at the start
			shortest = pending.get(0) - current; // distance of the first request from the head
			if (shortest < 0) { // if negative gawing positive
				shortest = current - pending.get(0);
			}

			// check the other pending requests
			for (int i = 1; i < pending.size(); i++) {
				distance = pending.get(i) - current; // distance of this request from the head
				if (distance < 0) { // if negative gawing positive
					distance = current - pending.get(i);
				}
				if (distance < shortest) { // < only, if nag tie fcfs dapat
					closest = i;
					shortest = distance;
				}
			}

			next = pending.remove(closest);
			System.out.println(current + " -> " + next + " = " + shortest);
			path += " -> " + next;
			total += shortest;
			current = next; // done na un head so yun next distances are measured from here
		}

		System.out.println("Seek path: " + path);
		System.out.println("Total head movement: " + total);
		System.out.printf("Average seek distance: %.2f\n", (double) total / n); 

		in.close();
	}
}
