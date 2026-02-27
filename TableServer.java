import java.io.*;
import java.net.*;

/*
 Servern representerar bordet.
 Den äger alla gafflar.
 Filosofer skickar:
    - HUNGRY
    - DONE
 Servern svarar:
    - EAT
    - WAIT
*/

public class TableServer {

    // 5 gafflar som är lediga 
    static boolean[] forksAvailable = { true, true, true, true, true };

    //  kolla om vi kan ta gafffel + ta gafflar 
    // tagen gaffel(fasle)
    static synchronized boolean tryTakeForks(int philosopherId) {
        int leftForkIndex = philosopherId;
        int rightForkIndex = (philosopherId + 1) % 5;

        if (forksAvailable[leftForkIndex] && forksAvailable[rightForkIndex]) {
            forksAvailable[leftForkIndex] = false;
            forksAvailable[rightForkIndex] = false;
            return true;
        }
        return false;
    }

    static synchronized void releaseForks(int philosopherId) {
        int leftForkIndex = philosopherId;
        int rightForkIndex = (philosopherId + 1) % 5;

        forksAvailable[leftForkIndex] = true;
        forksAvailable[rightForkIndex] = true;
    }

    public static void main(String[] args) throws Exception {
        int portNumber = 6000;
        ServerSocket serverSocket = new ServerSocket(portNumber);
        System.out.println("Server started on port " + portNumber);

        while (true) {
            Socket clientSocket = serverSocket.accept();

            // En tråd per filosof-anslutning
            new Thread(() -> {
                try (BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter output = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    // Första meddelandet är filosofens id
                    String idLine = input.readLine();
                    if (idLine == null) return;

                    int philosopherId = Integer.parseInt(idLine.trim());
                    System.out.println("Philosopher " + philosopherId + " connected");

                    String msg;
                    while ((msg = input.readLine()) != null) {
                        msg = msg.trim();

                        if (msg.equals("HUNGRY")) {
                            if (tryTakeForks(philosopherId)) {
                                output.println("EAT");
                                System.out.println("Philosopher " + philosopherId + " starts eating");
                            } else {
                                output.println("WAIT");
                            }
                        } else if (msg.equals("DONE")) {
                            releaseForks(philosopherId);
                            System.out.println("Philosopher " + philosopherId + " finished eating");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try { clientSocket.close(); } catch (IOException ignored) {}
                }
            }).start();
        }
    }
}