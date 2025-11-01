import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.*;

public class AdminUserListTest {

    private Path tempDir;
    private String originalUserDir;

    @Before
    public void setUp() throws Exception {
        originalUserDir = System.getProperty("user.dir");
        tempDir = Files.createTempDirectory("vsas-admin-userlist");

        Path sourceDb = Path.of(originalUserDir, "vsas.db");
        Files.copy(sourceDb, tempDir.resolve("vsas.db"), StandardCopyOption.REPLACE_EXISTING);
        Files.createDirectories(tempDir.resolve("uploads"));
        Files.createDirectories(tempDir.resolve("static"));

        System.setProperty("user.dir", tempDir.toString());
        Database.init();
    }

    @After
    public void tearDown() {
        System.setProperty("user.dir", originalUserDir);
    }

    @Test
    public void getAllUsersIncludesSeedAccounts() throws Exception {
        List<Admin_UserList.UserInfo> users = Admin_UserList.getAllUsers();
        assertFalse(users.isEmpty());
        assertTrue(users.stream().anyMatch(u -> "admin".equalsIgnoreCase(u.username)));
        assertTrue(users.stream().anyMatch(u -> "user".equalsIgnoreCase(u.username)));
    }

    @Test
    public void userListPageShowsFlashAndDisablesSelfDemote() throws Exception {
        String html = Admin_UserList.userListPage(
                "admin",
                1,
                "All good",
                true
        );

        assertTrue("Flash message should be rendered", html.contains("All good"));
        assertTrue("Current admin should not see role change action",
                html.contains("Current account"));
        assertFalse("Self entry should not display promote/demote link",
                html.contains("href=\"/admin-set-user-type?id=1&to=1\""));
    }

    @Test
    public void userListPageShowsPromoteActionForStandardUser() throws Exception {
        String username = "list_user_" + System.nanoTime();
        Database.registerUser(username, username + "@example.com",
                "0123456789", "List User", Password.hash("TempPass123"));

        String html = Admin_UserList.userListPage(
                "admin",
                2,
                null,
                null
        );

        assertTrue(html.contains(username));
        assertTrue(html.contains("Promote to Admin"));
        assertTrue(html.contains("/admin-set-user-type"));
    }
}
