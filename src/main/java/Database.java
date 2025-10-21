import java.sql.*;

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
                  email VARCHAR(50) NOT NULL,
                  phone VARCHAR(50) NOT NULL,
                  name VARCHAR(50) NOT NULL,
                  password_hash VARCHAR(50) NOT NULL,
                  user_type TEXT NOT NULL DEFAULT 'user', -- 'user'|'admin'
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // scrolls table
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS scrolls (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  uploader_id INTEGER NOT NULL,
                  name TEXT NOT NULL,
                  unique_id TEXT UNIQUE NOT NULL,
                  uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY (uploader_id) REFERENCES users(id) ON DELETE CASCADE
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
}