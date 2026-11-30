package DiskManagement.SCAN;

// -- Assigned Member: Andrea Venice R. Virador -- //

import java.util.*;
public class Main_SCAN {

	// variables for inputs and results
	private int diskSize;
	private int initialHead;
	private String direction; 
	private int[] requests; 
	private int requestCount;
	private int[] seekSequence;
	private int[] stepMovements;
	private int sequenceCount;
	private int totalHeadMovement;
	private double averageSeekDistance;

	// constructor - to initialize the variables
	public Main_SCAN(int diskSize, int initialHead, String direction, int[] requests, int requestCount) { 
		this.diskSize = diskSize; // total number of cylinders in the disk (0 to 199 for default)
		this.initialHead = initialHead; // starting position of the disk head
		this.direction = direction; // left or right
		this.requests = requests; // actual request queue
		this.requestCount = requestCount; // number of requests to serve
		this.seekSequence = new int[requestCount + 2]; // the order of the head movement, +2 to account for the initial head and possible end boundary
		this.stepMovements = new int[requestCount + 2];
		this.sequenceCount = 0; // how many steps to serve the requests
		this.totalHeadMovement = 0; // sum of all the head movements
		this.averageSeekDistance = 0.0; // average head movement per request
	}

	// getters
	public int[] getSeekSequence() {
		return seekSequence;
	}

	public int[] getStepMovements() {
		return stepMovements;
	}

	public int getSequenceCount() {
		return sequenceCount;
	}

	public int getTotalHeadMovement() {
		return totalHeadMovement;
	}

	public double getAverageSeekDistance() {
		return averageSeekDistance;
	}

	// main SCAN logic
	public void computeSCAN() {
		int[] left = new int[requestCount + 1]; // dito ung requests n mas mababa sa initial head
		int[] right = new int[requestCount + 1]; // dito ung requests n mas malaki sa initial head
		int leftCount = 0; // count of requests on the left side of initial head
		int rightCount = 0; // count of requests on the right side of initial head
		boolean hasZeroRequest = false; // if merong 0
		boolean hasMaxRequest = false; // if merong last cylinder request (diskSize - 1)

		// separate requests to left and right of initial head
		for (int i = 0; i < requestCount; i++) {
			if (requests[i] == 0) { // check if there is a request for the first cylinder (0)
				hasZeroRequest = true;
			}
			if (requests[i] == diskSize - 1) { // check if there is a request for the last cylinder (diskSize - 1 or 199 for default)
				hasMaxRequest = true;
			}

			if (requests[i] < initialHead) { // if mas mababa sa initial head, lalagay sa left array 
				left[leftCount] = requests[i];
				leftCount++;
			} 
			else if (requests[i] >= initialHead) { // if mas malaki or equal sa initial head, lalagay sa right array
				right[rightCount] = requests[i];
				rightCount++;
			}
		}

		// add physical end boundary only if not already requested
		if (direction.equalsIgnoreCase("Left") && !hasZeroRequest) { // pag wala pang request sa 0, lalagay sa left array ang 0
			left[leftCount] = 0;
			leftCount++;
		} 
		else if (direction.equalsIgnoreCase("Right") && !hasMaxRequest) { // pag wala pang request sa last cylinder, lalagay sa right array ang last cylinder
			right[rightCount] = diskSize - 1;
			rightCount++;
		}

		// sort both sides in ascending order so that we can serve them in the correct order based on the direction
		Arrays.sort(left, 0, leftCount);
		Arrays.sort(right, 0, rightCount);

		int currentHead = initialHead;
		int distance = 0;
		String currentDir = direction; // 

		// run two passes depending on initial direction
		for (int run = 0; run < 2; run++) {
			if (currentDir.equalsIgnoreCase("Left")) {
				// serve left side from highest to lowest
				for (int i = leftCount - 1; i >= 0; i--) { // habang mas malaki pa yung leftcount magdecrement after each loop
					int curTrack = left[i]; // where the head is currently moving to
					seekSequence[sequenceCount] = curTrack; // store the current track in the seek sequence
					distance = Math.abs(curTrack - currentHead); // compute the distance from current head to the current track
					stepMovements[sequenceCount] = distance; // store the distance in the step movements array
					totalHeadMovement += distance; // add the distance to the total head movement
					currentHead = curTrack; // update the current head position to the current track
					sequenceCount++; // increment the sequence count for the next step
				}
				currentDir = "Right"; // switch direction for the next pass
			} 
			else if (currentDir.equalsIgnoreCase("Right")) {
				// serve right side from lowest to highest
				for (int i = 0; i < rightCount; i++) {
					int curTrack = right[i]; // where the head is currently moving to
					seekSequence[sequenceCount] = curTrack; // store the current track in the seek sequence
					distance = Math.abs(curTrack - currentHead); // compute the distance from current head to the current track
					stepMovements[sequenceCount] = distance; // store the distance in the step movements array
					totalHeadMovement += distance; // add the distance to the total head movement
					currentHead = curTrack; // update the current head position to the current track
					sequenceCount++; // increment the sequence count for the next step
				}
				currentDir = "Left"; // switch direction for the next pass
			}
		}

		// compute average seek distance
		if (requestCount > 0) {
			averageSeekDistance = (double) totalHeadMovement / requestCount; // compute average seek distance only if there are requests to serve
		}
	}

	// DISPLAY RESULTS
	public void printResults() {
		System.out.println("\n--- SCAN DISK SCHEDULING RESULTS (INITIAL DIRECTION: " + direction.toUpperCase() + ") ---");
		System.out.println("Disk Size: " + diskSize + " (Cylinders 0 to " + (diskSize - 1) + ")");
		System.out.println("Initial Head Position: " + initialHead);
		System.out.print("Order of Service (Seek Sequence): " + initialHead);
		for (int i = 0; i < sequenceCount; i++) { // print the seek sequence starting from the initial head position
			System.out.print(" -> " + seekSequence[i]); 
		}
		System.out.println();

		System.out.println("\nHead Movement Computation per Step:");
		int prev = initialHead; // initialize previous head position to the initial head
		for (int i = 0; i < sequenceCount; i++) { // print the computation of head movement for each step
			System.out.println("Step " + (i + 1) + ": |" + seekSequence[i] + " - " + prev + "| = " + stepMovements[i]); // compute the absolute difference between the current track and the previous head position
			prev = seekSequence[i]; // update previous head position to the current track for the next iteration
		}

		System.out.print("\nTotal Head Movement = ");
		for (int i = 0; i < sequenceCount; i++) { // print the total head movement computation
			System.out.print(stepMovements[i]); // print each step movement
			if (i < sequenceCount - 1) { // if not the last step, print a plus sign for addition
				System.out.print(" + ");
			}
		}
		System.out.println(" = " + totalHeadMovement); // print the total head movement result
		System.out.printf("Average Seek Distance = %d / %d = %.2f\n", totalHeadMovement, requestCount, averageSeekDistance); // print the average seek distance result
	}

	public static void main(String[] args) {
		Scanner input = new Scanner(System.in);

		System.out.println("Welcome to SCAN Disk Scheduling Simulator!");

		// input disk size (press Enter to default to 200)
		int diskSize = 200;
		while (true) {
			System.out.print("Enter Disk Size (press Enter for default 200): ");
			String diskInput = input.nextLine().trim();
			if (diskInput.isEmpty()) {
				diskSize = 200;
				System.out.println("Using default Disk Size: 200 (Cylinders 0 to 199)");
				break;
			} else {
				try {
					diskSize = Integer.parseInt(diskInput);
					if (diskSize > 1) {
						break;
					} else {
						System.out.println("Invalid Entry. Disk size must be greater than 1.");
					}
				} catch (NumberFormatException e) {
					System.out.println("Invalid Entry. Please enter a valid whole number.");
				}
			}
		}

		// input initial head position
		int initialHead = 0;
		while (true) {
			System.out.print("Enter Initial Head Position (0 to " + (diskSize - 1) + "): ");
			String headInput = input.nextLine().trim();
			if (headInput.isEmpty()) {
				System.out.println("Invalid Entry. Input cannot be empty.");
			} else {
				try {
					initialHead = Integer.parseInt(headInput);
					if (initialHead >= 0 && initialHead < diskSize) {
						break;
					} else {
						System.out.println("Invalid Entry. Must be between 0 and " + (diskSize - 1) + ".");
					}
				} catch (NumberFormatException e) {
					System.out.println("Invalid Entry. Please enter a valid whole number.");
				}
			}
		}

		// input initial direction (press Enter to default to Right)
		String direction = "Right";
		while (true) {
			System.out.print("Enter Initial Direction (Left / Right, press Enter for Right): ");
			String dirInput = input.nextLine().trim();
			if (dirInput.isEmpty()) {
				direction = "Right";
				System.out.println("Using default Direction: Right (towards " + (diskSize - 1) + ")");
				break;
			} else if (dirInput.equalsIgnoreCase("Left") || dirInput.equalsIgnoreCase("Right")) {
				direction = dirInput;
				break;
			} else {
				System.out.println("Invalid Entry. Type Left or Right.");
			}
		}

		// input number of requests (supports at least 20 requests, up to 100)
		int requestCount = 0;
		while (true) {
			System.out.print("Enter Number of Requests (1 to 100): ");
			String countInput = input.nextLine().trim();
			if (countInput.isEmpty()) {
				System.out.println("Invalid Entry. Input cannot be empty.");
			} else {
				try {
					requestCount = Integer.parseInt(countInput);
					if (requestCount >= 1 && requestCount <= 100) {
						break;
					} else {
						System.out.println("Invalid Entry. Enter between 1 and 100.");
					}
				} catch (NumberFormatException e) {
					System.out.println("Invalid Entry. Please enter a valid whole number.");
				}
			}
		}

		// input request queue
		int[] requests = new int[100];
		for (int i = 0; i < requestCount; i++) {
			while (true) {
				System.out.print("Enter Request #" + (i + 1) + " (0 to " + (diskSize - 1) + "): ");
				String reqInput = input.nextLine().trim();
				if (reqInput.isEmpty()) {
					System.out.println("Invalid Entry. Input cannot be empty.");
				} else {
					try {
						int req = Integer.parseInt(reqInput);
						if (req >= 0 && req < diskSize) {
							requests[i] = req;
							break;
						} else {
							System.out.println("Invalid Entry. Cylinder must be between 0 and " + (diskSize - 1) + ".");
						}
					} catch (NumberFormatException e) {
						System.out.println("Invalid Entry. Please enter a valid whole number.");
					}
				}
			}
		}

		// create object and run SCAN
		Main_SCAN scan = new Main_SCAN(diskSize, initialHead, direction, requests, requestCount);
		scan.computeSCAN();
		scan.printResults();

		input.close();
	}
}