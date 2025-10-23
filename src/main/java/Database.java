import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:sqlite:vsas.db";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() {
        try (Connection c = get(); Statement st = c.createStatement()) {
            // users table
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  username VARCHAR(50) UNIQUE NOT NULL,
                  email VARCHAR(255) UNIQUE NOT NULL,
                  phone VARCHAR(32) NOT NULL,
                  name VARCHAR(255) NOT NULL,
                  password_hash VARCHAR(255) NOT NULL,
                  user_type INTEGER NOT NULL DEFAULT 1
                )
            """);

            // scrolls table
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS scrolls (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                uploader_id INTEGER,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (uploader_id) REFERENCES users(id) ON DELETE SET NULL
                )
            """);

            // admin stats table
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS stats (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  scroll_id INTEGER NOT NULL,
                  user_id INTEGER, -- NULL if guest
                  downloaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY (scroll_id) REFERENCES scrolls(id) ON DELETE CASCADE,
                  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
                )
            """);

            try (PreparedStatement checkAdmin = c.prepareStatement("SELECT id FROM users WHERE username='admin'");
                 ResultSet rsAdmin = checkAdmin.executeQuery()) {
                if (!rsAdmin.next()) {
                    try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users(username, email, phone, name, password_hash, user_type) VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, "admin");
                        ps.setString(2, "admin@gmail.com");
                        ps.setString(3, "123456789");
                        ps.setString(4, "admin");
                        ps.setString(5, Password.hash("admin.12345"));
                        ps.setInt(6, 0); // 0 = admin
                        ps.executeUpdate();
                    }
                }
            }

            try (PreparedStatement checkUser = c.prepareStatement("SELECT id FROM users WHERE username='user'");
                 ResultSet rsUser = checkUser.executeQuery()) {
                if (!rsUser.next()) {
                    try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users(username, email, phone, name, password_hash, user_type) VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, "user");
                        ps.setString(2, "user@gmail.com");
                        ps.setString(3, "987654321");
                        ps.setString(4, "user");
                        ps.setString(5, Password.hash("user.12345"));
                        ps.setInt(6, 1);
                        ps.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("DB init failed", e);
        }
    }

    // Minimal register (expects already-hashed password)
    public static void registerUser(String username, String email, String phone,
                                    String fullName, String passwordHash) throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO users(username,email,phone,name,password_hash) VALUES (?,?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, fullName);
            ps.setString(5, passwordHash);
            ps.executeUpdate();
        }
    }

    // Minimal login: return true if username/passwordHash matches
    public static boolean checkLogin(String username, String rawPassword) throws SQLException {
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(
                "SELECT password_hash FROM users WHERE username=? LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    return Password.check(rawPassword, storedHash);  // BCrypt verification
                }
            }
        }
        return false;
    }

    // Utility method to fetch titles only
    public static java.util.List<String> getAllScrollTitles() throws SQLException {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        boolean hasTitle = hasColumn("scrolls", "title");

        String sql = hasTitle
                ? "SELECT title AS t FROM scrolls ORDER BY uploaded_at DESC, id DESC"
                : "SELECT name  AS t FROM scrolls ORDER BY uploaded_at DESC, id DESC";

        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("t"));
            }
        }
        return list;
    }

    private static boolean hasColumn(String table, String column) throws SQLException {
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement("PRAGMA table_info(" + table + ")");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }


}