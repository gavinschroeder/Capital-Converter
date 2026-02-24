import java.io.*;
import java.net.*;

public class server {
    public static void main(String[] args) {
        //validate execution format
        if (args.length != 1) {
            System.out.println("Usage: java server [port_number]");
            return;
        }

        int port = Integer.parseInt(args[0]);

        //socket continuously listening
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server running on port " + port);
            //while loop to keep running
            while (true)
            {
                //block until client connects
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected");
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
                //read data sent from client
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                //send to client
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ) {

            //initial greeting
            out.println("Hello!");
            String input;

            //open client
            while ((input = in.readLine()) != null) {
                System.out.println("Received: " + input);
                //termination condition
                if (input.equalsIgnoreCase("bye")) {
                    out.println("disconnected");
                    socket.close();
                    System.out.println("Client disconnected");
                    break;
                }
                //validate alphabet w regex
                if (!input.matches("[a-zA-Z]+")) {
                    out.println(
                            "Error: alphabets only. Please retransmit.");
                    continue;
                }
                //convert valid string to caps
                String result = input.toUpperCase();
                //ret capitalized result
                out.println(result);
            }

        } catch (IOException e) {
            System.out.println(
                    "Client handling error: " + e.getMessage());
        }
    }
}