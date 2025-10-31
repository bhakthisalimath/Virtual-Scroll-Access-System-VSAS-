import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class Database {
    private static final String URL = "jdbc:sqlite:vsas.db";

    public record UserProfile(int id, String username, String email, String phone, String name) {}
    public record ScrollSummary(int id, String title) {}
    public record ScrollDetails(int id, String title, String uploaderName, String createdAt) {}
    public static record ScrollListRow(int id, String title, String uploaderName, String createdAt) {}
    public record UserRole(int id, String username, int userType) {}
    public static record ScrollDownloadRow(int id, String title, String uploaderName, String createdAt, int downloadCount) {}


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

            if (scrollsTableEmpty(c)) {
                bootstrapScrollsFromUploads(c);
            }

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

            // Ensure avatar_id column exists (1..5; default 1)
            try (PreparedStatement chk = c.prepareStatement("PRAGMA table_info(users)");
                ResultSet cols = chk.executeQuery()) {
                boolean hasAvatar = false;
                while (cols.next()) {
                    if ("avatar_id".equalsIgnoreCase(cols.getString("name"))) {
                        hasAvatar = true;
                        break;
                    }
                }
                if (!hasAvatar) {
                    try (Statement alter = c.createStatement()) {
                        alter.executeUpdate("ALTER TABLE users ADD COLUMN avatar_id INTEGER NOT NULL DEFAULT 1");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("DB init failed", e);
        }
    }

    private static boolean scrollsTableEmpty(Connection c) throws SQLException {
            try (Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) AS cnt FROM scrolls")) {
                return rs.next() && rs.getInt("cnt") == 0;
            }
        }

        private static void bootstrapScrollsFromUploads(Connection c) throws SQLException {
        java.io.File uploadsDir = new java.io.File("uploads");
        if (!uploadsDir.isDirectory()) {
            return; 
        }

        java.io.File[] files = uploadsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));
        if (files == null) return;

        for (java.io.File f : files) {
            String name = f.getName();
            String title = name;
            if (title.endsWith(".pdf")) {
                title = title.substring(0, title.length() - 4);
            }
            if (title.matches("\\d+_.*")) {
                title = title.substring(title.indexOf('_') + 1);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO scrolls(title, uploader_id) VALUES (?, NULL)")) {
                ps.setString(1, title);
                ps.executeUpdate();
            }
        }
    }


    public static java.util.List<ScrollSummary> listAllScrollSummaries() throws SQLException {
        java.util.ArrayList<ScrollSummary> list = new java.util.ArrayList<>();
        String sql = """
            SELECT s.id, s.title
            FROM scrolls s
            ORDER BY s.created_at DESC, s.id DESC
        """;
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ScrollSummary(rs.getInt("id"), rs.getString("title")));
            }
        }
        return list;
    }

    public static int countAllScrolls() throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) AS cnt FROM scrolls");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("cnt");
            }
        }
        return 0;
    }

    public static long countAllDownloads() throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) AS cnt FROM stats");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("cnt");
            }
        }
        return 0L;
    }

    public static int countAdmins() throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) AS cnt FROM users WHERE user_type = 0");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("cnt");
            }
        }
        return 0;
    }

    public static boolean isAdmin(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            return false;
        }
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT user_type FROM users WHERE LOWER(username) = LOWER(?) LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_type") == 0;
                }
            }
        }
        return false;
    }

    public static UserRole findUserRoleById(int userId) throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id, username, user_type FROM users WHERE id = ? LIMIT 1")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserRole(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getInt("user_type")
                    );
                }
            }
        }
        return null;
    }

    public static java.util.List<ScrollDownloadRow> listAllScrollsWithDownloadCounts(String sortMode, int limit, int offset) throws SQLException {
        if (limit <= 0) {
            limit = 20;
        }
        if (offset < 0) {
            offset = 0;
        }
        java.util.ArrayList<ScrollDownloadRow> list = new java.util.ArrayList<>();
        String baseSql = """
            SELECT s.id,
                   s.title,
                   COALESCE(u.name, 'Anonymous') AS uploader_name,
                   s.created_at,
                   COUNT(st.id) AS download_count
            FROM scrolls s
            LEFT JOIN users u ON u.id = s.uploader_id
            LEFT JOIN stats st ON st.scroll_id = s.id
            GROUP BY s.id, s.title, u.name, s.created_at
        """;
        String orderClause;
        if ("name-asc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY LOWER(s.title) ASC, s.id ASC";
        } else if ("name-desc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY LOWER(s.title) DESC, s.id DESC";
        } else if ("date-asc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY s.created_at ASC, s.id ASC";
        } else if ("uploader-asc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY LOWER(COALESCE(u.name, '')) ASC, s.id ASC";
        } else if ("uploader-desc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY LOWER(COALESCE(u.name, '')) DESC, s.id DESC";
        } else if ("downloads-asc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY download_count ASC, s.id ASC";
        } else if ("downloads-desc".equalsIgnoreCase(sortMode)) {
            orderClause = "ORDER BY download_count DESC, s.id DESC";
        } else { // default
            orderClause = "ORDER BY s.created_at DESC, s.id DESC";
        }

        String sql = baseSql + " " + orderClause + " LIMIT ? OFFSET ?";
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ScrollDownloadRow(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("uploader_name"),
                        rs.getString("created_at"),
                        rs.getInt("download_count")
                    ));
                }
            }
        }
        return list;
    }

    public static ScrollDetails findScrollById(int id) throws SQLException {
        String sql = """
            SELECT s.id, s.title, s.created_at,
                COALESCE(u.name, 'Anonymous') AS uploader_name
            FROM scrolls s
            LEFT JOIN users u ON u.id = s.uploader_id
            WHERE s.id = ?
            LIMIT 1
        """;
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ScrollDetails(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("uploader_name"),
                        rs.getString("created_at")
                    );
                }
            }
        }
        return null; 
    }

    public static java.util.List<ScrollListRow> listFilteredScrolls(
            String uploaderId, String scrollId, String name, String uploadDate
    ) throws SQLException {

        StringBuilder sql = new StringBuilder("""
            SELECT s.id,
                s.title,
                COALESCE(u.name, 'Anonymous') AS uploader_name,
                s.created_at
            FROM scrolls s
            LEFT JOIN users u ON u.id = s.uploader_id
            WHERE 1=1
        """);

        java.util.ArrayList<Object> params = new java.util.ArrayList<>();

        if (uploaderId != null && !uploaderId.isBlank()) {
            try {
                int uid = Integer.parseInt(uploaderId.trim());
                sql.append(" AND u.id = ?");
                params.add(uid); 
            } catch (NumberFormatException ignore) {
            }
        }
        if (scrollId != null && !scrollId.isBlank()) {
            try {
                int sid = Integer.parseInt(scrollId.trim());
                sql.append(" AND s.id = ?");
                params.add(sid); 
            } catch (NumberFormatException ignore) {
            }
        }
        if (name != null && !name.isBlank()) {
            sql.append(" AND LOWER(s.title) LIKE ?");
            params.add("%" + name.toLowerCase() + "%");
        }
        if (uploadDate != null && !uploadDate.isBlank()) {
            sql.append(" AND DATE(s.created_at) = DATE(?)");
            params.add(uploadDate);
        }

        sql.append(" ORDER BY s.created_at DESC, s.id DESC");

        java.util.ArrayList<ScrollListRow> list = new java.util.ArrayList<>();
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    ps.setInt(i + 1, (Integer) p);
                } else {
                    ps.setString(i + 1, String.valueOf(p));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ScrollListRow(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("uploader_name"),
                        rs.getString("created_at")
                    ));
                }
            }
        }
        return list;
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

    public static UserProfile getUserProfile(String username) throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id, username, email, phone, name FROM users WHERE username = ? LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserProfile(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("name")
                    );
                }
            }
        }
        return null;
    }

    public static int getAvatarId(String username) throws SQLException {
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(
                "SELECT avatar_id FROM users WHERE username=? LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("avatar_id");
                    if (id < 1 || id > 5) return 1; // clamp to valid range
                    return id;
                }
            }
        }
        return 1;
    }

    public static void setAvatarId(String username, int id) throws SQLException {
        if (id < 1 || id > 5) id = 1; // clamp for safety
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET avatar_id=? WHERE username=?")) {
            ps.setInt(1, id);
            ps.setString(2, username);
            ps.executeUpdate();
        }
    }

    public static String getName(String username) throws SQLException {
        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(
                "SELECT name FROM users WHERE username = ? LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        }
        return "X";
    }

    // Utility method to fetch titles only
    public static java.util.List<String> getAllScrollTitles() throws SQLException {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        boolean hasTitle = hasColumn("scrolls", "title");

        String sql = hasTitle
                ? "SELECT title AS t FROM scrolls ORDER BY created_at DESC, id DESC"
                : "SELECT name  AS t FROM scrolls ORDER BY created_at DESC, id DESC";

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
    public static Integer findUserIdByUsername(String username) throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement("SELECT id FROM users WHERE username = ? LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        return null;
    }

    public static boolean scrollTitleExists(String title) throws SQLException {
        boolean exists = false;
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT 1 FROM scrolls WHERE LOWER(title) = LOWER(?) LIMIT 1")) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                exists = rs.next();
            }
        }
        return exists;
    }

    public static int insertScroll(String title, Integer uploaderId) throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO scrolls(title, uploader_id) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            if (uploaderId == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, uploaderId);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to obtain generated scroll id");
    }

    public static void deleteScroll(int id) throws SQLException {
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM scrolls WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public static void updateUserProfile(int userId, String email, String phone, String name, String newPasswordHash) throws SQLException {
        boolean updatePassword = newPasswordHash != null && !newPasswordHash.isEmpty();
        String sql = updatePassword
            ? "UPDATE users SET email = ?, phone = ?, name = ?, password_hash = ? WHERE id = ?"
            : "UPDATE users SET email = ?, phone = ?, name = ? WHERE id = ?";

        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, phone);
            ps.setString(3, name);
            if (updatePassword) {
                ps.setString(4, newPasswordHash);
                ps.setInt(5, userId);
            } else {
                ps.setInt(4, userId);
            }
            ps.executeUpdate();
        }
    }

    // List only the scrolls uploaded by the given username
    public static java.util.List<ScrollListRow> listScrollsForUser(String username) throws SQLException {
        java.util.ArrayList<ScrollListRow> out = new java.util.ArrayList<>();
        if (username == null || username.isBlank()) {
            return out;
        }

        String sql = """
            SELECT s.id,
                s.title,
                COALESCE(u.name, 'Anonymous') AS uploader_name,
                s.created_at
            FROM scrolls s
            JOIN users u ON u.id = s.uploader_id
            WHERE u.username = ?
            ORDER BY s.created_at DESC, s.id DESC
        """;

        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new ScrollListRow(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("uploader_name"),
                        rs.getString("created_at")
                    ));
                }
            }
        }
        return out;
    }

    /**
     * Rename a scroll but only if it belongs to the given username.
     * Returns true if a row was actually updated.
     */
    public static boolean renameScrollForUser(int scrollId, String username, String newTitle) throws SQLException {
        if (username == null || username.isBlank()) return false;
        if (newTitle == null) newTitle = "";
        newTitle = newTitle.trim();
        if (newTitle.isEmpty()) return false;

        String sql = """
            UPDATE scrolls
            SET title = ?
            WHERE id = ?
            AND uploader_id = (SELECT id FROM users WHERE username = ?)
        """;

        try (Connection c = get();
            PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newTitle);
            ps.setInt(2, scrollId);
            ps.setString(3, username);
            int updated = ps.executeUpdate();
            return updated > 0;
        }
    }

    public static boolean updateUserType(int userId, int newType) throws SQLException {
        if (newType != 0 && newType != 1) newType = 1; // clamp
        try (Connection c = get();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET user_type = ? WHERE id = ?")) {
            ps.setInt(1, newType);
            ps.setInt(2, userId);
            int updated = ps.executeUpdate();
            return updated > 0;
        }
    }
    
    public static void recordDownload(int scrollId, String username) throws SQLException {
        try (Connection c = get()) {
            Integer userId = null;
            if (username != null && !username.isBlank()) {
                try (PreparedStatement ps = c.prepareStatement("SELECT id FROM users WHERE username = ? LIMIT 1")) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            userId = rs.getInt("id");
                        }
                    }
                }
            }

            try (PreparedStatement insert = c.prepareStatement(
                    "INSERT INTO stats(scroll_id, user_id) VALUES (?, ?)")) {
                insert.setInt(1, scrollId);
                if (userId == null) {
                    insert.setNull(2, Types.INTEGER);
                } else {
                    insert.setInt(2, userId);
                }
                insert.executeUpdate();
            }
        }
    }

}
