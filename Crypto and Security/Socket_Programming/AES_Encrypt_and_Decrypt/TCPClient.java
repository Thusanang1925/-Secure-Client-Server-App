import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.Socket;
import java.util.Base64;
import java.util.Scanner;

public class TCPClient {
    public static void main(String[] args) throws Exception {
        // Key for AES encryption
        String secretKey = "1234567812345678"; // Example 128-bit key
        SecretKey key = new SecretKeySpec(secretKey.getBytes(), "AES");

        Socket s = new Socket("localhost", 1234);
        System.out.println("Connected to Server");

        // Input message from user
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter message to send to server: ");
        String message = scanner.nextLine();

        // Encrypt the message
        String encryptedMessage = encrypt(message, key);
        System.out.println("Encrypted Message Sent: " + encryptedMessage); // Log the encrypted message

        PrintWriter pr = new PrintWriter(s.getOutputStream());
        pr.println(encryptedMessage);
        pr.flush();

        // Receive response
        InputStreamReader in = new InputStreamReader(s.getInputStream());
        BufferedReader bf = new BufferedReader(in);
        String encryptedResponse = bf.readLine();
        System.out.println("Encrypted Response Received: " + encryptedResponse); // Log the encrypted response

        // Decrypt the response
        String decryptedResponse = decrypt(encryptedResponse, key);
        System.out.println("Decrypted Response: " + decryptedResponse); // Log the decrypted response

        s.close();
    }

    private static String encrypt(String data, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedData = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encryptedData);
    }

    private static String decrypt(String data, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decodedData = Base64.getDecoder().decode(data);
        byte[] decryptedData = cipher.doFinal(decodedData);
        return new String(decryptedData);
    }
}
