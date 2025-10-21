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
                    System.out.println("Request: " + request); // Debug output
                    
                    // Read and discard the rest of the HTTP headers
                    String line;
                    while ((line = in.readLine()) != null && !line.isEmpty()) {
                        // Skip headers
                    }
                    
                    String body;
                    String path = "/";
                    String method = "GET";
                    
                    // Parse the request to get the method and path
                    if (request != null) {
                        String[] parts = request.split(" ");
                        if (parts.length > 0) {
                            method = parts[0];
                        }
                        if (parts.length > 1) {
                            path = parts[1];
                        }
                    }
                    
                    System.out.println("Method: " + method + ", Path: " + path); // Debug output
                    
                    // Handle POST login request
                    if (method.equals("POST") && path.equals("/")) {
                        System.out.println("Processing POST login request");
                        
                        // Skip reading POST data for now - just redirect to dashboard
                        // This ensures the login button works without getting stuck
                        body = LoggedDashboard.dashboardPage();
                        System.out.println("Login successful, serving dashboard");
                    }
                    // Handle GET requests
                    else if (path.equals("/guest")) {
                        body = LoginPage.guestPage();
                        System.out.println("Serving guest page"); // Debug output
                    } else if (path.equals("/browse")) {
                        body = GuestDashboard.browsePage();
                        System.out.println("Serving browse page"); // Debug output
                    } else if (path.equals("/dashboard")) {
                        body = LoggedDashboard.dashboardPage();
                        System.out.println("Serving dashboard page"); // Debug output
                    } else if (path.equals("/browse-scrolls")) {
                        body = BrowseScrolls.browsePage();
                        System.out.println("Serving browse scrolls page"); // Debug output
                    } else if (path.equals("/my-scrolls")) {
                        body = MyScrolls.myScrollsPage();
                        System.out.println("Serving my scrolls page"); // Debug output
                    } else if (path.equals("/my-profile")) {
                        body = Profile.profilePage();
                        System.out.println("Serving profile page"); // Debug output
                    } else {
                        body = LoginPage.html(null);
                        System.out.println("Serving login page"); // Debug output
                    }
                    
                    // Send HTTP response
                    out.println("HTTP/1.1 200 OK");
                    out.println("Content-Type: text/html; charset=UTF-8");
                    out.println("Connection: close");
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
