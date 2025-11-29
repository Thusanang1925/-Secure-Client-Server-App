import java.io.*;
import java.net.*;

public class TCPClient{
	public static void main(String[] args) throws IOException {
		Socket s = new Socket("localhost", 1234);

		PrintWriter pr = new PrintWriter(s.getOutputStream());
		pr.println("Request");
		pr.flush();

		InputStreamReader in = new InputStreamReader(s.getInputStream());
		BufferedReader bf = new BufferedReader(in);

		String str = bf.readLine();
		System.out.println("Server :"+ str);
	}
}