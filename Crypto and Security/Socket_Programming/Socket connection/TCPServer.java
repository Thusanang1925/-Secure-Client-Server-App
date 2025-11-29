import java.io.*;
import java.net.*;

public class TCPServer{
	public static void main(String[] args) throws IOException {
		ServerSocket ss = new ServerSocket(1234);
		Socket s = ss.accept();

		System.out.println("Client Connected");
		
		InputStreamReader in = new InputStreamReader(s.getInputStream());
		BufferedReader bf = new BufferedReader(in);

		String str = bf.readLine();
		System.out.println("Client :"+ str);

		PrintWriter pr = new PrintWriter(s.getOutputStream());
		pr.println("Request Aknowledged");
		pr.flush();
	}
}