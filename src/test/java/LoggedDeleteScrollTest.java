import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;

import static org.junit.Assert.*;

public class LoggedDeleteScrollTest {

    private Path tempDir;
    private String originalUserDir;

    @Before
    public void setUp() throws Exception {
        originalUserDir = System.getProperty("user.dir");
        tempDir = Files.createTempDirectory("vsas-delete-scroll");

        Path sourceDb = Path.of(originalUserDir, "vsas.db");
        Files.copy(sourceDb, tempDir.resolve("vsas.db"), StandardCopyOption.REPLACE_EXISTING);
        Files.createDirectories(tempDir.resolve("uploads"));

        System.setProperty("user.dir", tempDir.toString());
        Database.init();
    }

    @After
    public void tearDown() {
        System.setProperty("user.dir", originalUserDir);
    }

    @Test
    public void unauthorizedDeleteShowsError() throws SQLException {
        String username = "deleter_" + System.nanoTime();
        Database.registerUser(username, username + "@example.com", "0123456789", "Deleter", Password.hash("Pass12345"));
        Integer userId = Database.findUserIdByUsername(username);
        assertNotNull(userId);

        int scrollId = Database.insertScroll("Protected Scroll", userId);

        String response = Logged_DeleteScroll.handle("id=" + scrollId, "otherUser");
        assertTrue(response.contains("You do not have permission"));

        assertNotNull("Scroll should remain", Database.findScrollById(scrollId));
    }

    @Test
    public void invalidScrollIdReturnsError() {
        String response = Logged_DeleteScroll.handle("id=abc", "user");
        assertTrue(response.contains("Invalid scroll id."));
    }
}
