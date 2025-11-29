import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Base64;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        // Key for AES encryption
        String secretKey = "1234567812345678"; // Example 128-bit key
        SecretKey key = new SecretKeySpec(secretKey.getBytes(), "AES");

        ServerSocket ss = new ServerSocket(1234);
        System.out.println("Server is running...");

        Socket s = ss.accept();
        System.out.println("Client Connected");

        // Read encrypted message from client
        InputStreamReader in = new InputStreamReader(s.getInputStream());
        BufferedReader bf = new BufferedReader(in);
        String encryptedMessage = bf.readLine();
        System.out.println("Encrypted Message Received: " + encryptedMessage); // Log the encrypted message

        // Decrypt the message
        String decryptedMessage = decrypt(encryptedMessage, key);
        System.out.println("Decrypted Message: " + decryptedMessage); // Log the decrypted message

        // Encrypt response
        String response = "Request Acknowledged";
        String encryptedResponse = encrypt(response, key);
        System.out.println("Encrypted Response Sent: " + encryptedResponse); // Log the encrypted response

        // Send encrypted response to client
        PrintWriter pr = new PrintWriter(s.getOutputStream());
        pr.println(encryptedResponse);
        pr.flush();

        s.close();
        ss.close();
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
