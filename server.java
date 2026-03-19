import java.io.*;
import java.net.*;

public class server {
    //predetermined path where BMP files are stored
    private static final String FILE_DIR = "server_files";

    public static void main(String[] args) {
        //validate execution format
        if (args.length != 1) {
            System.out.println("Usage: java server [port_number]");
            return;
        }

        int port = Integer.parseInt(args[0]);

        //ensure the file directory exists
        File dir = new File(FILE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("Directory: " + FILE_DIR);
        }

        //socket continuously listening
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server running on port " + port);
            System.out.println("Serving files from: " + dir.getAbsolutePath());
            //while loop to keep running
            while (true) {
                //block until client connects
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
                //single stream pair — avoids BufferedReader/PrintWriter buffering conflicts
                DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
                DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
        ) {

            //initial greeting
            sendLine(out, "Hello!");
            String input;

            //open client loop
            while ((input = readLine(in)) != null) {
                System.out.println("Received: " + input);

                //termination condition
                if (input.equalsIgnoreCase("bye")) {
                    sendLine(out, "disconnected");
                    System.out.println("Client disconnected");
                    break;
                }

                //treat input as a file name request
                File requestedFile = new File(FILE_DIR, input);
                try {
                    if (requestedFile.exists() && requestedFile.isFile()) {
                        //file found — read bytes
                        byte[] fileBytes = readFileBytes(requestedFile);
                        //send status line so client knows file is coming
                        sendLine(out, "SENDING " + fileBytes.length);
                        //send file size as long, then raw file bytes
                        out.writeLong(fileBytes.length);
                        out.write(fileBytes);
                        out.flush();
                        System.out.println("Sent file: " + input + " (" + fileBytes.length + " bytes)");
                    } else {
                        //file not found
                        sendLine(out, "File not found");
                        System.out.println("File not found: " + input);
                    }
                } catch (Exception e) {
                    //handle exceptions for large files or I/O issues
                    String errMsg = "Error: " + e.getMessage();
                    sendLine(out, errMsg);
                    System.out.println("Exception while handling file: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Client handling error: " + e.getMessage());
        }
    }

    //send a text line terminated by newline over DataOutputStream
    private static void sendLine(DataOutputStream out, String msg) throws IOException {
        out.write((msg + "\n").getBytes("UTF-8"));
        out.flush();
    }

    //read a text line (up to newline) from DataInputStream
    private static String readLine(DataInputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') return sb.toString();
            if (c != '\r') sb.append((char) c);
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    //read all bytes from a file
    private static byte[] readFileBytes(File file) throws IOException {
        byte[] data = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            int offset = 0;
            int bytesRead;
            while (offset < data.length) {
                bytesRead = fis.read(data, offset, data.length - offset);
                if (bytesRead == -1) break;
                offset += bytesRead;
            }
        }
        return data;
    }
}