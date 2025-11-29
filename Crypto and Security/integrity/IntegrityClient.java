import java.io.*;
import java.net.Socket;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Scanner;

public class IntegrityClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 1234)) {
            System.out.println("Connected to the server.");

            // Input message
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter message to send: ");
            String message = scanner.nextLine();

            // Calculate hash
            String hash = hashSHA256(message);

            // Intentionally modify the hash to cause failure (e.g., adding random characters)
            hash = "modified" + hash;

            // Send message and hash
            PrintWriter writer = new PrintWriter(socket.getOutputStream());
            writer.println(message);
            writer.println(hash);
            writer.flush();

            System.out.println("Message and hash sent.");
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
