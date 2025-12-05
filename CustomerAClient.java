import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class CustomerAClient {

	public static void main(String[] args) {
		String hostname = "localhost";
		int portNumber = 4545;
		String clientId = "Customer A";

		try (Socket warehouseSocket = new Socket(hostname, portNumber);
				PrintWriter out = new PrintWriter(warehouseSocket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(warehouseSocket.getInputStream()));
				BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));) 
		{
			System.out.println(clientId + " connected to WLFB Warehouse on " + hostname + ":" + portNumber);

			String fromServer = in.readLine();
			if (fromServer != null) {
				System.out.println("Server: " + fromServer);
			}

			System.out.println("You can type commands like:");
			System.out.println("  CHECK_STOCK");
			System.out.println("  BUY_APPLES");
			System.out.println("  BUY_ORANGES");
			System.out.println("  QUIT");

			String fromUser;
			while ((fromUser = stdIn.readLine()) != null) {
				System.out.println(clientId + " sending: " + fromUser);
				out.println(fromUser);

				fromServer = in.readLine();
				if (fromServer == null) {
					System.out.println("Server closed connection.");
					break;
				}
				System.out.println("Server replied: " + fromServer);

				if (fromUser.equalsIgnoreCase("QUIT")) {
					break;
				}
			}

		} catch (IOException e) {
			System.err.println(clientId + " IOException: " + e.getMessage());
		}
	}
}