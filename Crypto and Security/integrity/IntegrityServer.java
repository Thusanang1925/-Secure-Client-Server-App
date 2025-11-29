import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.MessageDigest;
import java.util.Base64;

public class IntegrityServer {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(1234)) {
            System.out.println("Server started. Waiting for a connection...");
            try (Socket clientSocket = serverSocket.accept()) {
                System.out.println("Client connected.");

                // Receive message and hash
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                String receivedMessage = reader.readLine();
                String receivedHash = reader.readLine();

                // Verify integrity
                String calculatedHash = hashSHA256(receivedMessage);
                if (calculatedHash.equals(receivedHash)) {
                    System.out.println("Integrity check passed. Message: " + receivedMessage);
                } else {
                    System.out.println("Integrity check failed!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String hashSHA256(String data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }
}
