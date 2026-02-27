import java.io.*;
import java.net.*;
import java.util.Random;


/** Körning 
    javac TableServer.java Philosopher.java
    java TableServer  

    Sen i olika terminaler kör:
    java Philosopher 0
    java Philosopher 1
    java Philosopher 2
    java Philosopher 3
    java Philosopher 4

 */

public class Philosopher {

    public static void main(String[] args) throws Exception {
        int philosopherId = Integer.parseInt(args[0]);
        String serverAddress = "localhost";
        int serverPort = 6000;
        Socket socket = new Socket(serverAddress, serverPort);

        BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter output = new PrintWriter(socket.getOutputStream(), true);

        Random random = new Random();
        output.println(philosopherId);
        while (true) {
            System.out.println("Philosopher " + philosopherId + " is thinking");
            Thread.sleep(200 + random.nextInt(800));
            System.out.println("Philosopher " + philosopherId + " is hungry");

            while (true) {
                output.println("HUNGRY");
                String serverResponse = input.readLine();
                if (serverResponse.equals("EAT")) {
                    break;
                }
                Thread.sleep(100);
            }
            System.out.println("Philosopher " + philosopherId + " is eating");
            Thread.sleep(200 + random.nextInt(800));
            output.println("DONE");
            System.out.println("Philosopher " + philosopherId + " finished eating");
        }
    }
}