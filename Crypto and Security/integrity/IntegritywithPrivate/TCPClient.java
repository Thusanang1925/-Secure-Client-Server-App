import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.Socket;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Scanner;

public class TCPClient {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 1234);
        System.out.println("Connected to Server");

        // Step 1: Receive server's RSA public key
        ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
        byte[] publicKeyBytes = (byte[]) ois.readObject();
        PublicKey serverPublicKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(publicKeyBytes));
        System.out.println("Received RSA Public Key from Server: " + Base64.getEncoder().encodeToString(publicKeyBytes));

        // Step 2: Generate AES key
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128); // AES 128-bit key
        SecretKey aesKey = keyGen.generateKey();
        System.out.println("Generated AES Key: " + Base64.getEncoder().encodeToString(aesKey.getEncoded()));

        // Step 3: Encrypt AES key using server's RSA public key
        Cipher rsaCipher = Cipher.getInstance("RSA");
        rsaCipher.init(Cipher.ENCRYPT_MODE, serverPublicKey);
        byte[] encryptedAESKey = rsaCipher.doFinal(aesKey.getEncoded());
        System.out.println("Encrypted AES Key: " + Base64.getEncoder().encodeToString(encryptedAESKey));

        // Step 4: Send encrypted AES key to the server
        ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
        oos.writeObject(encryptedAESKey);
        System.out.println("Sent Encrypted AES Key to Server");

        // Step 5: Input message from user
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter message to send to server: ");
        String message = scanner.nextLine();

        // Step 6: Encrypt message with AES key and send to server
        String encryptedMessage = encrypt(message, aesKey);
        System.out.println("Encrypted Message Sent: " + encryptedMessage);
        PrintWriter pr = new PrintWriter(socket.getOutputStream());
        pr.println(encryptedMessage);
        pr.flush();

        // Step 7: Receive encrypted response and its digital signature from server
        BufferedReader bf = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        String encryptedResponse = bf.readLine();
        String digitalSignature = bf.readLine();
        System.out.println("Encrypted Response Received: " + encryptedResponse);
        System.out.println("Digital Signature Received: " + digitalSignature);

        // Step 8: Verify digital signature
        boolean isVerified = verifySignature(encryptedResponse, digitalSignature, serverPublicKey);
        if (isVerified) {
            System.out.println("Digital Signature Verified!");
            String decryptedResponse = decrypt(encryptedResponse, aesKey);
            System.out.println("Decrypted Response: " + decryptedResponse);
        } else {
            System.out.println("Digital Signature Verification Failed! Response is not trusted.");
        }

        socket.close();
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

    private static boolean verifySignature(String data, String signature, PublicKey publicKey) throws Exception {
        Signature rsaSignature = Signature.getInstance("SHA256withRSA");
        rsaSignature.initVerify(publicKey);
        rsaSignature.update(data.getBytes());
        return rsaSignature.verify(Base64.getDecoder().decode(signature));
    }
}
