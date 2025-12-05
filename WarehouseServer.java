import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class WarehouseServer {

	public static void main(String[] args) {
		int portNumber = 4545;
		int initialApples = 1000;
		int initialOranges = 1000;

		SharedWarehouseState sharedState = new SharedWarehouseState(initialApples, initialOranges);

		try (ServerSocket serverSocket = new ServerSocket(portNumber)) {
			System.out.println("WarehouseServer started. Waiting for clients...");

			int clientCount = 0;

			while (true) {
				Socket clientSocket = serverSocket.accept();
				clientCount++;
				String threadName = "WarehouseServerThread-" + clientCount;
				System.out.println("New client connected. Starting " + threadName);
				WarehouseServerThread t = new WarehouseServerThread(clientSocket, threadName, sharedState);
				t.start();
			}

		} catch (IOException e) {
			System.err.println("Could not listen on port " + portNumber);
			e.printStackTrace();
		}
	}
}