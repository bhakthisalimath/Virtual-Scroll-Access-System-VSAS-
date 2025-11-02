import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ResetAdminPassword {
    private static final String URL = "jdbc:sqlite:vsas.db";

    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Usage: java ResetAdminPassword <username> <newpassword>");
            System.out.println("Example: java ResetAdminPassword admin newpassword123");
            return;
        }

        String username = args[0];
        String newPassword = args[1];

        try {
            resetPassword(username, newPassword);
            System.out.println("Password reset successfully for user: " + username);
        } catch (SQLException e) {
            System.err.println("Error resetting password: " + e.getMessage());
        }
    }

    public static void resetPassword(String username, String newPassword) throws SQLException {
        String hashedPassword = Password.hash(newPassword);

        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE users SET password_hash = ? WHERE username = ?")) {
            ps.setString(1, hashedPassword);
            ps.setString(2, username);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("User not found: " + username);
            }
        }
    }
}