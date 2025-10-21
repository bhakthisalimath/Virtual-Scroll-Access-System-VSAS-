import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class WebServer {
    public static void main(String[] args) {
        try {
            Database.init();
            ServerSocket serverSocket = new ServerSocket(8081);
            System.out.println("Server running on http://localhost:8081");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                    PrintWriter out = new PrintWriter(clientSocket.getOutputStream());
                    
                    // Read the HTTP request
                    String request = in.readLine();
                    
                    // Send HTTP response
                    out.println("HTTP/1.1 200 OK");
                    out.println("Content-Type: text/html; charset=UTF-8");
                    out.println("Connection: close");
                    String body = LoginPage.html(null);
                    out.print("Content-Length: " + body.getBytes(java.nio.charset.StandardCharsets.UTF_8).length + "\r\n");
                    out.print("\r\n");
                    out.print(body);
                    out.flush();
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try { clientSocket.close(); } catch (IOException ignore) {}
                }
            }
        } catch (IOException e) {
        System.err.println("Server error: " + e.getMessage());
        e.printStackTrace();
        }
    }
}
