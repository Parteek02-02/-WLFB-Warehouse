import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class WarehouseServerThread extends Thread {
	private Socket clientSocket;
	private SharedWarehouseState sharedState;
	private String threadName;

	public WarehouseServerThread(Socket clientSocket, String threadName, SharedWarehouseState sharedState) {
		this.clientSocket = clientSocket;
		this.sharedState = sharedState;
		this.threadName = threadName;
		setName(threadName);
	}

	@Override
	public void run() {
		System.out.println(threadName + " initialising.");
		try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));) {
			String inputLine;
			String outputLine;
			out.println("Welcome to WLFB Warehouse. Type commands or QUIT to exit.");
			while ((inputLine = in.readLine()) != null) {
				if (inputLine.equalsIgnoreCase("QUIT")) {
					out.println("Goodbye from WLFB Warehouse.");
					break;
				}
				try {
					sharedState.acquireLock();
					outputLine = sharedState.processInput(threadName, inputLine);
					System.out.println(threadName + " sending to client: " + outputLine);
					out.println(outputLine);
					sharedState.releaseLock();
				} catch (InterruptedException e) {
					System.err.println(threadName + " failed to get lock: " + e);
					out.println("ERROR Internal locking problem");
				}
			}

		} catch (IOException e) {
			System.err.println(threadName + " IOException: " + e.getMessage());
		} finally {
			try {
				clientSocket.close();
			} catch (IOException e) {

			}
			System.out.println(threadName + " connection closed.");
		}
	}
}