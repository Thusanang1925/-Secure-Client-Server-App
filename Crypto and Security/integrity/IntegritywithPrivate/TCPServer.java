import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.*;
import java.util.Base64;
import java.util.Scanner;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(1234);
        System.out.println("Server is running...");
        try (Socket socket = serverSocket.accept()) {
            System.out.println("Client Connected");

            // Step 1: Generate RSA key pair
            KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
            keyPairGen.initialize(2048); // RSA 2048-bit keys
            KeyPair keyPair = keyPairGen.generateKeyPair();
            PrivateKey privateKey = keyPair.getPrivate();
            PublicKey publicKey = keyPair.getPublic(); 
            System.out.println("Generated RSA Key Pair"+ publicKey);

            // Step 2: Send RSA public key to client
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeObject(publicKey.getEncoded());
            System.out.println("Sent RSA Public Key to Client: " + Base64.getEncoder().encodeToString(publicKey.getEncoded()));

            // Step 3: Receive encrypted AES key from client
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            byte[] encryptedAESKey = (byte[]) ois.readObject();
            System.out.println("Received Encrypted AES Key from Client: " + Base64.getEncoder().encodeToString(encryptedAESKey));

            // Step 4: Decrypt AES key using private key
            Cipher rsaCipher = Cipher.getInstance("RSA");
            rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] aesKeyBytes = rsaCipher.doFinal(encryptedAESKey);
            SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");
            System.out.println("Decrypted AES Key: " + Base64.getEncoder().encodeToString(aesKey.getEncoded()));

            // Step 5: Receive encrypted message from client
            BufferedReader bf = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String encryptedMessage = bf.readLine();
            System.out.println("Encrypted Message Received: " + encryptedMessage);

            // Step 6: Decrypt message
            String decryptedMessage = decrypt(encryptedMessage, aesKey);
            System.out.println("Decrypted Message: " + decryptedMessage);

            // Step 7: Input response message from server user
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter response to send to client: ");
            String response = scanner.nextLine();

            // Step 8: Encrypt response with AES key
            String encryptedResponse = encrypt(response, aesKey);

            // Step 9: Sign the encrypted response
            String digitalSignature = signMessage(encryptedResponse, privateKey);

            // Step 10: Send encrypted response and its digital signature to client
            PrintWriter pr = new PrintWriter(socket.getOutputStream(), true);
            pr.println(encryptedResponse);
            pr.println(digitalSignature);
            System.out.println("Encrypted Response Sent: " + encryptedResponse);
            System.out.println("Digital Signature Sent: " + digitalSignature);
        }
        serverSocket.close();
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

    private static String signMessage(String data, PrivateKey privateKey) throws Exception {
        Signature rsaSignature = Signature.getInstance("SHA256withRSA");
        rsaSignature.initSign(privateKey);
        rsaSignature.update(data.getBytes());
        byte[] signatureBytes = rsaSignature.sign();
        return Base64.getEncoder().encodeToString(signatureBytes);
    }
}
