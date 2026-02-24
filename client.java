import java.io.*;
import java.net.*;
import java.util.*;

public class client {
    public static void main(String[] args) {
        //verify execution format
        if (args.length != 2) {
            System.out.println("Usage: java client [serverURL] [port]");
            return;
        }
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        //stores RTT values for stats
        List<Long> rtts = new ArrayList<>();
        try (
                //TCP connect
                Socket socket = new Socket(host, port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                //read keyboard input
                BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
        ) {

            //receive server greeting
            System.out.println(in.readLine());
            while (true) {
                System.out.print("Enter string: ");
                String message = userInput.readLine();
                long start = System.nanoTime();
                out.println(message);

                //wait for server response
                String response = in.readLine();
                //stop timer after received
                long end = System.nanoTime();

                //convert ns --> ms
                long rtt = (end - start) / 1_000_000;
                if (response.equals("disconnected")) {
                    System.out.println("exit");
                    break;
                }
                System.out.println("Server: " + response);

                //RTT only valid
                if (!response.startsWith("Error"))
                    rtts.add(rtt);

                //print stats after 5 trials
                if (rtts.size() >= 5)
                    printStats(rtts);
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    //print stats func
    private static void printStats(List<Long> rtts) {
        long min = Collections.min(rtts);
        long max = Collections.max(rtts);
        double mean = rtts.stream().mapToLong(Long::longValue).average().orElse(0);
        double variance = 0;
        for (long t : rtts)
            variance += Math.pow(t - mean, 2);
        variance /= rtts.size();
        double stddev = Math.sqrt(variance);
        System.out.println("\nRTT Stats (milliseconds)");
        System.out.println("Min: " + min);
        System.out.println("Mean: " + mean);
        System.out.println("Max: " + max);
        System.out.println("StdDev: " + stddev);
    }
}