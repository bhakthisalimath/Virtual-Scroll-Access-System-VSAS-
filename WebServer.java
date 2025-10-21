import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class WebServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(8081);
            System.out.println("Server running on http://localhost:8081");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream());
                
                // Read the HTTP request
                String request = in.readLine();
                
                // Send HTTP response
                out.println("HTTP/1.1 200 OK");
                out.println("Content-Type: text/html; charset=UTF-8");
                out.println("Connection: close");
                out.println();
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><title>Simple Website</title></head>");
                out.println("<body>");
                out.println("<h1>Welcome to my website!</h1>");
                out.println("<p>This is a simple Java web server.</p>");
                out.println("</body>");
                out.println("</html>");
                
                out.flush();
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}
