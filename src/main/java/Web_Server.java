import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

public class Web_Server {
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
                    
                    // Handle GET login request with URL parameters
                    if (method.equals("GET") && path.startsWith("/login")) {
                        System.out.println("Processing GET login request");
                        
                        // Parse URL parameters
                        String username = "";
                        String password = "";
                        
                        if (path.contains("?")) {
                            String queryString = path.substring(path.indexOf("?") + 1);
                            String[] pairs = queryString.split("&");
                            for (String pair : pairs) {
                                String[] keyValue = pair.split("=");
                                if (keyValue.length == 2) {
                                    if (keyValue[0].equals("username")) {
                                        username = java.net.URLDecoder.decode(keyValue[1], "UTF-8");
                                    } else if (keyValue[0].equals("password")) {
                                        password = java.net.URLDecoder.decode(keyValue[1], "UTF-8");
                                    }
                                }
                            }
                        }
                        
                        System.out.println("Username: " + username + ", Password: " + password);
                        
                        try {
                            // Check credentials and redirect accordingly
                            // hardcoded admin and user
                            if (username.equals("admin") && password.equals("admin.12345")) {
                                body = Admin_Dashboard.adminPage();
                                System.out.println("Admin login successful, serving admin dashboard");
                            } else if (username.equals("user") && password.equals("user.12345")) {
                                body = Logged_Dashboard.dashboardPage();
                                System.out.println("User login successful, serving user dashboard");
                            } 

                            else {
                                boolean ok = Database.checkLogin(username, password);

                                if (ok) {
                                    if (username.equals("admin")) {
                                        body = Admin_Dashboard.adminPage();
                                        System.out.println("Admin login successful (via DB)");
                                    } else {
                                        body = Logged_Dashboard.dashboardPage();
                                        System.out.println("User login successful (via DB)");
                                    }
                                } else {
                                    body = Login_Page.html("Invalid username or password");
                                    System.out.println("Login failed, showing error");
                                }
                            }
                        } catch (SQLException e) {
                            e.printStackTrace();
                            body = Login_Page.html("Database error while logging in");
                        }
                    }
                    // Handle GET requests
                    else if (path.equals("/guest")) {
                        body = Login_Page.guestPage();
                        System.out.println("Serving guest page"); // Debug output
                    } else if (path.equals("/browse")) {
                        body = Guest_Dashboard.browsePage();
                        System.out.println("Serving browse page"); // Debug output
                    } else if (path.equals("/dashboard")) {
                        body = Logged_Dashboard.dashboardPage();
                        System.out.println("Serving dashboard page"); // Debug output
                    } else if (path.equals("/admin-dashboard")) {
                        body = Admin_Dashboard.adminPage();
                        System.out.println("Serving admin dashboard page"); // Debug output
                    } else if (path.equals("/admin-browse-scrolls")) {
                        body = Admin_BrowseScrolls.browsePage();
                        System.out.println("Serving admin browse scrolls page"); // Debug output
                    } else if (path.equals("/browse-scrolls")) {
                        body = Logged_BrowseScrolls.browsePage();
                        System.out.println("Serving browse scrolls page"); // Debug output
                    } else if (path.equals("/admin-my-scrolls")) {
                        body = Admin_MyScrolls.myScrollsPage();
                        System.out.println("Serving admin my scrolls page"); // Debug output
                    } else if (path.equals("/my-scrolls")) {
                        body = Logged_MyScrolls.myScrollsPage();
                        System.out.println("Serving my scrolls page"); // Debug output
                    } else if (path.equals("/admin-profile")) {
                        body = Admin_Profile.profilePage();
                        System.out.println("Serving admin profile page"); // Debug output
                    } else if (path.equals("/my-profile")) {
                        body = Logged_Profile.profilePage();
                        System.out.println("Serving profile page"); // Debug output
                    } else if (path.equals("/admin-user-list")) {
                        body = Admin_UserList.userListPage();
                        System.out.println("Serving admin user list page"); // Debug output
                    } else if (path.equals("/admin-scroll-statistics")) {
                        body = Admin_ScrollStatistics.scrollStatisticsPage();
                        System.out.println("Serving admin scroll statistics page"); // Debug output
                    } else if (path.equals("/register")) {
                        body = Signup_Page.signupPage();
                        System.out.println("Serving signup page"); // Debug output
                    } else {
                        body = Login_Page.html(null);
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
