import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;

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
                    
                    // Read and discard the rest of the HTTP headers
                    String line;
                    while ((line = in.readLine()) != null && !line.isEmpty()) {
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
                    
                    // Handle GET login request with URL parameters
                    if (method.equals("GET") && path.startsWith("/login")) {
                        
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
                        
                        try {
                            boolean ok = Database.checkLogin(username, password);

                            if (ok) {
                                if (username.equals("admin")) {
                                    body = Admin_Dashboard.adminPage();
                                } else {
                                    body = Logged_Dashboard.dashboardPage();
                                }
                            } else {
                                body = Login_Page.html("Invalid username or password");
                            }
                            
                        } catch (SQLException e) {
                            e.printStackTrace();
                            body = Login_Page.html("Database error while logging in");
                        }
                    }
                    // Handle GET requests
                    else if (path.equals("/guest")) {
                      body = Guest_Dashboard.guestPage();
                    } else if (path.equals("/guest-scrolls")) {
                        // View-all scrolls page (from feat/GuestViewAllScrolls)
                        java.util.List<String> titles;
                        try {
                            titles = Database.getAllScrollTitles();
                        } catch (SQLException e) {
                            e.printStackTrace();
                            titles = java.util.Collections.emptyList();
                        }
                        body = Guest_ViewAllScrolls.page(titles);
                    } else if (path.equals("/browse")) {
                        // Browse page (from main)
                        body = Guest_Dashboard.browsePage();
                    } else if (path.equals("/dashboard")) {
                        body = Logged_Dashboard.dashboardPage();
                    } else if (path.equals("/admin-dashboard")) {
                        body = Admin_Dashboard.adminPage();
                    } else if (path.equals("/admin-browse-scrolls")) {
                        body = Admin_BrowseScrolls.browsePage();
                    } else if (path.equals("/browse-scrolls")) {
                        body = Logged_BrowseScrolls.browsePage();
                    } else if (path.equals("/admin-my-scrolls")) {
                        body = Admin_MyScrolls.myScrollsPage();
                    } else if (path.equals("/my-scrolls")) {
                        body = Logged_MyScrolls.myScrollsPage();
                    } else if (path.equals("/admin-profile")) {
                        body = Admin_Profile.profilePage();
                    } else if (path.equals("/my-profile")) {
                        body = Logged_Profile.profilePage();
                    } else if (path.equals("/admin-user-list")) {
                        body = Admin_UserList.userListPage();
                    } else if (path.equals("/admin-scroll-statistics")) {
                        body = Admin_ScrollStatistics.scrollStatisticsPage();
                    
                    } else if (method.equals("GET") && path.startsWith("/register")) {
                        // Serve form or handle signup submission via query params
                        String query = null;
                        if (path.contains("?")) {
                            query = path.substring(path.indexOf("?") + 1);
                        }
                        if (query == null || query.isEmpty()) {
                            // initial GET -> show form
                            body = Signup_Page.signupPage();
                        } else {
                            // submission via GET params
                            String username = "";
                            String email = "";
                            String phone = "";
                            String fullName = "";
                            String password = "";
                            String confirm = "";
                            String[] pairs = query.split("&");
                            for (String pair : pairs) {
                                String[] kv = pair.split("=", 2);
                                if (kv.length == 2) {
                                    String key = kv[0];
                                    String val = java.net.URLDecoder.decode(kv[1], "UTF-8");
                                    switch (key) {
                                        case "username": username = val; break;
                                        case "email": email = val; break;
                                        case "phone": phone = val; break;
                                        case "fullName": fullName = val; break;
                                        case "password": password = val; break;
                                        case "confirm": confirm = val; break;
                                    }
                                }
                            }
                            // Basic validation
                            if (username.isEmpty() || email.isEmpty() || phone.isEmpty() || fullName.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                                body = Signup_Page.signupPage("Please fill in all fields.");
                            } else if (!password.equals(confirm)) {
                                body = Signup_Page.signupPage("Passwords do not match.");
                            } else if (password.length() < 8) {
                                body = Signup_Page.signupPage("Password must be at least 8 characters.");
                            } else {
                                try {
                                    String hash = Password.hash(password);
                                    Database.registerUser(username, email, phone, fullName, hash);

                                    body = Signup_Page.signupSuccessOverlay();

                                    System.out.println("User registered successfully -> showing overlay and redirecting");
                                } catch (SQLException e) {
                                    String msg = e.getMessage();
                                    if (msg != null && msg.toLowerCase().contains("unique")) {
                                        body = Signup_Page.signupPage("That username or email already exists.");
                                    } else {
                                        e.printStackTrace();
                                        body = Signup_Page.signupPage("Database error while creating account.");
                                    }
                                }
                            }
                        }
                    } else if (path.equals("/register")) {
                        body = Signup_Page.signupPage();
                    } else {
                        body = Login_Page.html(null);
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
