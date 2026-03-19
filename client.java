import java.io.*;
import java.net.*;
import java.util.*;

public class client {
    //folder to save received files
    private static final String SAVE_DIR = "client_files";

    public static void main(String[] args) {
        //verify execution format
        if (args.length != 2) {
            System.out.println("Usage: java client [serverURL] [port]");
            return;
        }
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        //ensure save directory exists
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("Created directory: " + SAVE_DIR);
        }

        //stores RTT values for stats
        List<Long> rtts = new ArrayList<>();
        try (
                //TCP connect
                Socket socket = new Socket(host, port);
                //single stream pair
                DataInputStream dataIn = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
                DataOutputStream dataOut = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
                //read keyboard input
                BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
        ) {

            //receive server greeting
            System.out.println("Server: " + readLine(dataIn));

            while (true) {
                System.out.print("Enter file name (or 'bye' to quit): ");
                String message = userInput.readLine();

                //start timer
                long start = System.nanoTime();
                //send file name to server
                sendLine(dataOut, message);

                //wait for server response
                String response = readLine(dataIn);

                //handle disconnection
                if (response == null || response.equals("disconnected")) {
                    System.out.println("exit");
                    break;
                }

                //check if server is sending file
                if (response.startsWith("SENDING ")) {
                    //read exact file size as long (binary)
                    long fileSize = dataIn.readLong();

                    //receive the file bytes
                    byte[] fileData = new byte[(int) fileSize];
                    int totalRead = 0;
                    while (totalRead < fileSize) {
                        int bytesRead = dataIn.read(fileData, totalRead, (int)(fileSize - totalRead));
                        if (bytesRead == -1) break;
                        totalRead += bytesRead;
                    }

                    //stop timer after file fully received
                    long end = System.nanoTime();
                    //convert ns --> ms
                    long rtt = (end - start) / 1_000_000;

                    //save the file
                    File savedFile = new File(SAVE_DIR, message);
                    try (FileOutputStream fos = new FileOutputStream(savedFile)) {
                        fos.write(fileData, 0, totalRead);
                    }

                    System.out.println("File received and saved: " + savedFile.getPath()
                            + " (" + totalRead + " bytes)");
                    System.out.println("RTT: " + rtt + " ms");

                    rtts.add(rtt);

                    //print stats after 5 successful runs
                    if (rtts.size() >= 5) {
                        printStats(rtts);
                    }

                } else if (response.equals("File not found")) {
                    //file does not exist on server
                    System.out.println("Server: " + response);
                    System.out.println("Please try a different file name.");
                } else if (response.startsWith("Error")) {
                    //server encountered exception
                    System.out.println("Server: " + response);
                } else {
                    //any other server message
                    System.out.println("Server: " + response);
                }
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    //send text line terminated by newline over dataoutputstream
    private static void sendLine(DataOutputStream out, String msg) throws IOException {
        out.write((msg + "\n").getBytes("UTF-8"));
        out.flush();
    }

    //read a text line from datainputstream
    private static String readLine(DataInputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') return sb.toString();
            if (c != '\r') sb.append((char) c);
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    //print RTT stats
    private static void printStats(List<Long> rtts) {
        long min = Collections.min(rtts);
        long max = Collections.max(rtts);
        double mean = rtts.stream().mapToLong(Long::longValue).average().orElse(0);
        double variance = 0;
        for (long t : rtts)
            variance += Math.pow(t - mean, 2);
        variance /= rtts.size();
        double stddev = Math.sqrt(variance);
        System.out.println("\n--- RTT Stats (milliseconds) ---");
        System.out.println("Samples: " + rtts.size());
        System.out.println("Min:    " + min + " ms");
        System.out.println("Mean:   " + String.format("%.2f", mean) + " ms");
        System.out.println("Max:    " + max + " ms");
        System.out.println("StdDev: " + String.format("%.2f", stddev) + " ms");
        System.out.println("--------------------------------\n");
    }
}