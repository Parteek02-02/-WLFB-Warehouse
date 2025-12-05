import java.util.StringTokenizer;

public class SharedWarehouseState {


	private int apples;
	private int oranges;

	private boolean accessing = false; 
	private int threadsWaiting = 0; 

	public SharedWarehouseState(int initialApples, int initialOranges) {
		this.apples = initialApples;
		this.oranges = initialOranges;
	}

	public synchronized void acquireLock() throws InterruptedException {
		Thread me = Thread.currentThread();
		System.out.println(me.getName() + " is attempting to acquire a lock!");
		threadsWaiting++;
		while (accessing) {
			System.out.println(me.getName() + " waiting to get a lock as someone else is accessing...");
			wait(); 
		}
		threadsWaiting--;
		accessing = true;
		System.out.println(me.getName() + " got a lock!");
	}

	public synchronized void releaseLock() {
		accessing = false;
		notifyAll(); 
		Thread me = Thread.currentThread();
		System.out.println(me.getName() + " released a lock!");
	}

	public String processInput(String threadName, String input) {
		System.out.println(threadName + " received [" + input + "]");
		if (input == null || input.trim().isEmpty()) {
			return "ERROR Empty command";
		}

		StringTokenizer st = new StringTokenizer(input);
		String command = st.nextToken().toUpperCase();

		switch (command) {
		case "CHECK_STOCK":
			return handleCheckStock();

		case "BUY_APPLES":
			if (!st.hasMoreTokens()) {
				return "ERROR BUY_APPLES requires a quantity";
			}
			return handleBuyApples(st.nextToken());

		case "BUY_ORANGES":
			if (!st.hasMoreTokens()) {
				return "ERROR BUY_ORANGES requires a quantity";
			}
			return handleBuyOranges(st.nextToken());

		case "ADD_APPLES":
			if (!st.hasMoreTokens()) {
				return "ERROR ADD_APPLES requires a quantity";
			}
			return handleAddApples(st.nextToken());

		case "ADD_ORANGES":
			if (!st.hasMoreTokens()) {
				return "ERROR ADD_ORANGES requires a quantity";
			}
			return handleAddOranges(st.nextToken());

		default:
			return "ERROR Unknown command: " + command;
		}
	}

	private String handleCheckStock() {
		return "STOCK apples=" + apples + " oranges=" + oranges;
	}

	private String handleBuyApples(String qtyStr) {
		int qty;
		try {
			qty = Integer.parseInt(qtyStr);
		} catch (NumberFormatException e) {
			return "ERROR Invalid quantity for BUY_APPLES";
		}

		if (qty <= 0) {
			return "ERROR Quantity must be positive";
		}

		if (apples < qty) {
			return "ERROR Not enough apples in stock (have " + apples + ")";
		}

		apples -= qty;
		return "OK Bought " + qty + " apples. Now apples=" + apples + " oranges=" + oranges;
	}

	private String handleBuyOranges(String qtyStr) {
		int qty;
		try {
			qty = Integer.parseInt(qtyStr);
		} catch (NumberFormatException e) {
			return "ERROR Invalid quantity for BUY_ORANGES";
		}

		if (qty <= 0) {
			return "ERROR Quantity must be positive";
		}

		if (oranges < qty) {
			return "ERROR Not enough oranges in stock (have " + oranges + ")";
		}

		oranges -= qty;
		return "OK Bought " + qty + " oranges. Now apples=" + apples + " oranges=" + oranges;
	}

	private String handleAddApples(String qtyStr) {
		int qty;
		try {
			qty = Integer.parseInt(qtyStr);
		} catch (NumberFormatException e) {
			return "ERROR Invalid quantity for ADD_APPLES";
		}

		if (qty <= 0) {
			return "ERROR Quantity must be positive";
		}

		apples += qty;
		return "OK Added " + qty + " apples. Now apples=" + apples + " oranges=" + oranges;
	}

	private String handleAddOranges(String qtyStr) {
		int qty;
		try {
			qty = Integer.parseInt(qtyStr);
		} catch (NumberFormatException e) {
			return "ERROR Invalid quantity for ADD_ORANGES";
		}

		if (qty <= 0) {
			return "ERROR Quantity must be positive";
		}

		oranges += qty;
		return "OK Added " + qty + " oranges. Now apples=" + apples + " oranges=" + oranges;
	}
}