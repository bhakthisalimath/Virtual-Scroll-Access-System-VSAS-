import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Admin_UserList {
    
    public static class UserInfo {
        public final String username;
        public final String email;
        public final String phone;
        public final String name;
        public final String userType;
        public final int id;
        
        public UserInfo(String username, String email, String phone, String name, String userType, int id) {
            this.username = username;
            this.email = email;
            this.phone = phone;
            this.name = name;
            this.userType = userType;
            this.id = id;
        }
    }
    
    public static List<UserInfo> getAllUsers() throws SQLException {
        List<UserInfo> users = new ArrayList<>();
        String sql = "SELECT id, username, email, phone, name, user_type FROM users ORDER BY id";
        
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String userType = rs.getInt("user_type") == 0 ? "Admin" : "User";
                users.add(new UserInfo(
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("name"),
                    userType,
                    rs.getInt("id")
                ));
            }
        }
        return users;
    }
    
    public static boolean deleteUser(int userId) throws SQLException {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    public static String userListPage() {
        return userListPage(null, 0, null, null);
    }

    public static String userListPage(String currentUsername,
                                      int adminCount,
                                      String flashMessage,
                                      Boolean success) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>User List</title>
                  <style>
                    body { 
                      font-family: 'Segoe UI', Arial, sans-serif; 
                      margin: 0; 
                      padding: 2rem;
                      min-height: 100vh;
                      background: white;
                    }
                    .container {
                      max-width: 1200px;
                      margin: 0 auto;
                      background: white;
                      border-radius: 20px;
                      padding: 2rem;
                      box-shadow: 0 20px 40px rgba(0,0,0,0.1);
                      animation: cardSlideIn 0.6s ease-out;
                    }
                    @keyframes cardSlideIn {
                      from { opacity: 0; transform: translateY(30px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    .back-btn {
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      color: white;
                      padding: 14px 32px;
                      border: none;
                      border-radius: 12px;
                      cursor: pointer;
                      text-decoration: none;
                      display: inline-block;
                      margin-bottom: 2rem;
                      font-weight: 600;
                      font-size: 16px;
                      transition: all 0.3s ease;
                      box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
                      animation: fadeInUp 0.8s ease-out 0.2s both;
                    }
                    .back-btn:hover {
                      transform: translateY(-3px);
                      box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
                      background: linear-gradient(135deg, #5a6fd8, #6a4190);
                    }
                    @keyframes fadeInUp {
                      from { opacity: 0; transform: translateY(20px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    .page-title {
                      font-size: 1.5rem;
                      font-weight: 600;
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      -webkit-background-clip: text;
                      -webkit-text-fill-color: transparent;
                      background-clip: text;
                      margin-bottom: 2rem;
                      text-align: left;
                      animation: fadeInUp 0.8s ease-out 0.3s both;
                    }
                    .table-container {
                      background: white;
                      border-radius: 15px;
                      overflow: hidden;
                      box-shadow: 0 10px 30px rgba(0,0,0,0.1);
                      animation: fadeInUp 0.8s ease-out 0.4s both;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                      font-size: 14px;
                    }
                    th {
                      background: #f8f9fa;
                      color: #495057;
                      padding: 20px 15px;
                      text-align: left;
                      font-weight: 600;
                      font-size: 16px;
                      letter-spacing: 0.5px;
                      border-bottom: 2px solid #e9ecef;
                    }
                    td {
                      padding: 18px 15px;
                      border-bottom: 1px solid #e2e8f0;
                      color: #4a5568;
                    }
                    tr:hover {
                      background-color: #f7fafc;
                      transition: background-color 0.2s ease;
                    }
                    tr:last-child td {
                      border-bottom: none;
                    }
                    .user-type-admin {
                      background: linear-gradient(135deg, #ff6b6b, #ee5a24);
                      color: white;
                      padding: 6px 12px;
                      border-radius: 20px;
                      font-size: 12px;
                      font-weight: 600;
                      display: inline-block;
                    }
                    .user-type-user {
                      background: linear-gradient(135deg, #4ecdc4, #44a08d);
                      color: white;
                      padding: 6px 12px;
                      border-radius: 20px;
                      font-size: 12px;
                      font-weight: 600;
                      display: inline-block;
                    }
                    .no-users {
                      text-align: center;
                      padding: 3rem;
                      color: #718096;
                      font-size: 1.1rem;
                    }
                    .flash {
                      padding: 1rem 1.25rem;
                      border-radius: 12px;
                      margin-bottom: 1.5rem;
                      font-weight: 600;
                    }
                    .flash.success {
                      background: #ecfdf3;
                      color: #166534;
                      border: 1px solid rgba(22,101,52,0.25);
                    }
                    .flash.error {
                      background: #fef2f2;
                      color: #b91c1c;
                      border: 1px solid rgba(185,28,28,0.25);
                    }
                    .delete-btn {
                      background: linear-gradient(135deg, #ff6b6b, #ee5a24);
                      color: white;
                      border: none;
                      padding: 8px 16px;
                      border-radius: 6px;
                      cursor: pointer;
                      font-size: 12px;
                      font-weight: 600;
                      transition: all 0.3s ease;
                      text-decoration: none;
                      display: inline-block;
                    }
                    .delete-btn:hover {
                      background: linear-gradient(135deg, #ff5252, #d63031);
                      transform: translateY(-1px);
                      box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
                    }
                    .role-btn {
                      border: none;
                      padding: 8px 12px;
                      border-radius: 6px;
                      cursor: pointer;
                      font-size: 12px;
                      font-weight: 600;
                      transition: all 0.3s ease;
                      text-decoration: none;
                      display: inline-block;
                      margin-left: 8px;
                    }
                    .role-note {
                      font-size: 12px;
                      color: #6b7280;
                      font-weight: 500;
                      display: inline-block;
                      padding: 6px 0;
                    }
                    .role-note.warning {
                      color: #b45309;
                    }
                    .role-note.self {
                      color: #2563eb;
                    }
                    .promote-btn {
                      background: linear-gradient(135deg, #4ecdc4, #44a08d);
                      color: white;
                    }
                    .promote-btn:hover {
                      background: linear-gradient(135deg, #3fb8b0, #3a8b78);
                      transform: translateY(-1px);
                      box-shadow: 0 4px 12px rgba(78, 205, 196, 0.3);
                    }
                    .demote-btn {
                      background: linear-gradient(135deg, #ff9f43, #ff6f00);
                      color: white;
                    }
                    .demote-btn:hover {
                      background: linear-gradient(135deg, #ff8f1a, #e65c00);
                      transform: translateY(-1px);
                      box-shadow: 0 4px 12px rgba(255, 159, 67, 0.3);
                    }
                    .user-type-cell { 
                      display: flex; 
                      flex-direction: column; 
                      gap: 8px; 
                      align-items: flex-start; 
                    }
                    .actions-column {
                      text-align: center;
                      width: 260px;
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <a href="/admin-dashboard" class="back-btn">← Back to Dashboard</a>
                    <h1 class="page-title">User Management</h1>
                """);

        if (flashMessage != null && !flashMessage.isBlank()) {
            String flashClass = (success != null && !success) ? "flash error" : "flash success";
            html.append("<div class=\"")
                .append(flashClass)
                .append("\">")
                .append(escapeHtml(flashMessage))
                .append("</div>");
        }

        html.append("""
                    <div class="table-container">
                """);

        try {
            List<UserInfo> users = getAllUsers();
            if (users.isEmpty()) {
                html.append("<div class='no-users'>No users found in the database.</div>");
            } else {
                html.append("""
                        <table>
                          <thead>
                            <tr>
                              <th>Username</th>
                              <th>Email</th>
                              <th>Phone</th>
                              <th>Name</th>
                              <th>User Type</th>
                              <th class="actions-column">Actions</th>
                            </tr>
                          </thead>
                          <tbody>
                        """);

                for (UserInfo user : users) {
                    String userTypeClass = user.userType.equals("Admin") ? "user-type-admin" : "user-type-user";
                    boolean isAdminRole = user.userType.equals("Admin");
                    int targetType = isAdminRole ? 1 : 0;
                    String roleLabel = isAdminRole ? "Demote to User" : "Promote to Admin";
                    String roleBtnClass = isAdminRole ? "demote-btn" : "promote-btn";

                    String safeUsername = escapeHtml(nullSafe(user.username));
                    String safeEmail = escapeHtml(nullSafe(user.email));
                    String safePhone = escapeHtml(nullSafe(user.phone));
                    String safeName = escapeHtml(nullSafe(user.name));
                    String safeUserType = escapeHtml(nullSafe(user.userType));
                    String confirmUsername = escapeJs(nullSafe(user.username));

                    boolean isCurrent = currentUsername != null
                            && currentUsername.equalsIgnoreCase(nullSafe(user.username));
                    boolean disableRoleChange = isCurrent;
                    String roleNoteClass = "role-note";
                    String roleNoteText = null;

                    if (!disableRoleChange && isAdminRole && adminCount <= 1) {
                        disableRoleChange = true;
                        roleNoteClass += " warning";
                        roleNoteText = "At least one admin required";
                    }
                    if (isCurrent) {
                        roleNoteClass += " self";
                        roleNoteText = "Current account";
                    }

                    String roleActionHtml;
                    if (disableRoleChange) {
                        roleActionHtml = roleNoteText == null ? ""
                                : "<span class=\"" + roleNoteClass + "\">" + escapeHtml(roleNoteText) + "</span>";
                    } else {
                        roleActionHtml = String.format("""
                                <a href="/admin-set-user-type?id=%d&to=%d" class="role-btn %s"
                                   onclick="return confirm('Are you sure you want to %s \\'%s\\'?')">%s</a>
                                """,
                                user.id, targetType, roleBtnClass,
                                roleLabel.toLowerCase(),
                                confirmUsername,
                                escapeHtml(roleLabel));
                    }

                    html.append(String.format("""
                            <tr>
                              <td><strong>%s</strong></td>
                              <td>%s</td>
                              <td>%s</td>
                              <td>%s</td>
                              <td class="user-type-cell">
                                <span class="%s">%s</span>
                                %s
                              </td>
                              <td class="actions-column">
                                <a href="/admin-delete-user?id=%d" class="delete-btn"
                                   onclick="return confirm('Are you sure you want to delete user \\'%s\\'? This action cannot be undone.')">Delete</a>
                              </td>
                            </tr>
                            """,
                            safeUsername, safeEmail, safePhone, safeName,
                            userTypeClass, safeUserType,
                            roleActionHtml,
                            user.id, confirmUsername));
                }

                html.append("""
                          </tbody>
                        </table>
                        """);
            }
        } catch (SQLException e) {
            html.append("<div class='no-users'>Error loading users: " + escapeHtml(e.getMessage()) + "</div>");
        }

        html.append("""
                    </div>
                  </div>
                </body>
                </html>
                """);

        return html.toString();
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private static String escapeHtml(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (char c : input.toCharArray()) {
            switch (c) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String escapeJs(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("'", "\\'");
    }
}
