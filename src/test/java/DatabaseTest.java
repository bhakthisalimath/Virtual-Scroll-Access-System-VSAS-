import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.*;

public class DatabaseTest {

    private Path tempDir;
    private String originalUserDir;

    @Before
    public void setUp() throws Exception {
        originalUserDir = System.getProperty("user.dir");
        tempDir = Files.createTempDirectory("vsas-dbtest");

        Path sourceDb = Path.of(originalUserDir, "vsas.db");
        Files.copy(sourceDb, tempDir.resolve("vsas.db"), StandardCopyOption.REPLACE_EXISTING);

        // insure uploads dir exists even if empty
        Files.createDirectories(tempDir.resolve("uploads"));

        System.setProperty("user.dir", tempDir.toString());
        Database.init();
    }

    @After
    public void tearDown() {
        System.setProperty("user.dir", originalUserDir);
    }

    @Test
    public void registerUserCreatesAccountAndAllowsLogin() throws Exception {
        String username = "testuser_" + System.nanoTime();
        String email = username + "@example.com";
        Database.registerUser(username, email, "0123456789", "Test User", Password.hash("password123"));

        assertTrue("checkLogin should succeed for freshly registered user",
                Database.checkLogin(username, "password123"));
        assertEquals("Test User", Database.getName(username));
    }

    @Test
    public void insertScrollAndDeleteRemovesRecord() throws Exception {
        Integer userId = Database.findUserIdByUsername("user");
        assertNotNull("Seed account 'user' should exist", userId);

        int scrollId = Database.insertScroll("Temporary Scroll", userId);
        Database.ScrollDetails details = Database.findScrollById(scrollId);
        assertNotNull(details);
        assertEquals("Temporary Scroll", details.title());

        Database.deleteScroll(scrollId);
        assertNull(Database.findScrollById(scrollId));
    }

    @Test
    public void listAllScrollsWithDownloadsReturnsInRequestedOrder() throws Exception {
        List<Database.ScrollDownloadRow> rows =
                Database.listAllScrollsWithDownloadCounts("downloads-desc", 10, 0);
        assertNotNull(rows);
        if (!rows.isEmpty()) {
            int previous = Integer.MAX_VALUE;
            for (Database.ScrollDownloadRow row : rows) {
                assertTrue("download count should not increase in desc order",
                        row.downloadCount() <= previous);
                previous = row.downloadCount();
            }
        }
    }

    @Test
    public void updateUserTypeAndIsAdminReflectChange() throws Exception {
        String username = "roleuser_" + System.nanoTime();
        String email = username + "@example.com";
        Database.registerUser(username, email, "0987654321", "Role User", Password.hash("passwordABC"));

        Integer userId = Database.findUserIdByUsername(username);
        assertNotNull(userId);
        assertFalse(Database.isAdmin(username));

        assertTrue(Database.updateUserType(userId, 0));
        assertTrue(Database.isAdmin(username));

        assertTrue(Database.updateUserType(userId, 1));
        assertFalse(Database.isAdmin(username));
    }

    @Test
    public void findUserRoleByIdReturnsRecord() throws Exception {
        Integer adminId = Database.findUserIdByUsername("admin");
        assertNotNull(adminId);

        Database.UserRole role = Database.findUserRoleById(adminId);
        assertNotNull(role);
        assertEquals(adminId.intValue(), role.id());
        assertEquals("admin", role.username());
        assertEquals(0, role.userType());

        assertNull(Database.findUserRoleById(-999));
    }

    @Test
    public void listAllScrollSummariesReturnsSeedData() throws Exception {
        List<Database.ScrollSummary> summaries = Database.listAllScrollSummaries();
        assertNotNull(summaries);
        assertFalse("Expected seed scrolls to exist", summaries.isEmpty());
        Database.ScrollSummary first = summaries.get(0);
        assertTrue(first.id() > 0);
        assertNotNull(first.title());
    }

    @Test
    public void listFilteredScrollsAppliesCriteria() throws Exception {
        String username = "filter_user_" + System.nanoTime();
        Database.registerUser(username, username + "@example.com", "0234567890", "Filter User", Password.hash("StrongPass1!"));
        Integer userId = Database.findUserIdByUsername(username);
        assertNotNull(userId);

        int scrollId = Database.insertScroll("Filter Scroll Sample", userId);

        List<Database.ScrollListRow> rows = Database.listFilteredScrolls(String.valueOf(userId), "", "Filter", "");
        assertTrue(rows.stream().anyMatch(row -> row.id() == scrollId));

        rows = Database.listFilteredScrolls("", String.valueOf(scrollId), "", "");
        assertTrue(rows.stream().anyMatch(row -> row.id() == scrollId));
    }

    // @Test
    // public void bootstrapScrollsFromUploadsImportsFiles() throws Exception {
    //     try (var c = Database.get();
    //          var st = c.createStatement()) {
    //         st.executeUpdate("DELETE FROM stats");
    //         st.executeUpdate("DELETE FROM scrolls");
    //     }

    //     Path uploads = tempDir.resolve("uploads");
    //     try (var stream = Files.walk(uploads)) {
    //         stream.filter(Files::isRegularFile)
    //               .forEach(path -> {
    //                   try { Files.delete(path); } catch (Exception ignored) {}
    //               });
    //     }
    //     String uniqueTitle = "bootstrap_marker_" + System.nanoTime();
    //     Files.writeString(uploads.resolve(uniqueTitle + ".pdf"), "PDF content");

    //     Database.init();

    //     List<Database.ScrollSummary> summaries = Database.listAllScrollSummaries();
    //     assertTrue(summaries.stream().anyMatch(s -> uniqueTitle.equalsIgnoreCase(s.title())));
    // }

    @Test
    public void getAvatarIdReflectsStoredValue() throws Exception {
        int original = Database.getAvatarId("admin");
        Database.setAvatarId("admin", 4);
        assertEquals(4, Database.getAvatarId("admin"));
        Database.setAvatarId("admin", original);
        assertEquals(original, Database.getAvatarId("admin"));
    }

    @Test
    public void recordDownloadTracksStats() throws Exception {
        Integer userId = Database.findUserIdByUsername("user");
        assertNotNull(userId);
        int scrollId = Database.insertScroll("Download Stats Scroll", userId);

        long before = Database.countAllDownloads();
        Database.recordDownload(scrollId, "user");
        long after = Database.countAllDownloads();
        assertEquals(before + 1, after);

        List<Database.ScrollDownloadRow> rows =
                Database.listAllScrollsWithDownloadCounts("downloads-desc", 10, 0);
        assertTrue(rows.stream().anyMatch(r -> r.id() == scrollId && r.downloadCount() >= 1));
    }

    @Test
    public void listScrollsForUserReturnsOwnedScrolls() throws Exception {
        Integer userId = Database.findUserIdByUsername("user");
        assertNotNull(userId);
        int scrollId = Database.insertScroll("Owned Scroll", userId);

        List<Database.ScrollListRow> rows = Database.listScrollsForUser("user");
        assertTrue(rows.stream().anyMatch(row -> row.id() == scrollId));
    }

    @Test
    public void renameScrollForUserUpdatesTitle() throws Exception {
        Integer userId = Database.findUserIdByUsername("user");
        assertNotNull(userId);
        int scrollId = Database.insertScroll("Rename Original", userId);

        boolean renamed = Database.renameScrollForUser(scrollId, "user", "Renamed Scroll");
        assertTrue(renamed);

        Database.ScrollDetails details = Database.findScrollById(scrollId);
        assertNotNull(details);
        assertEquals("Renamed Scroll", details.title());

        assertFalse("Different user should not be able to rename",
                Database.renameScrollForUser(scrollId, "someoneElse", "Hack"));
    }

    @Test
    public void hasColumnReportsPresence() throws Exception {
        var method = Database.class.getDeclaredMethod("hasColumn", String.class, String.class);
        method.setAccessible(true);

        assertTrue((Boolean) method.invoke(null, "users", "username"));
        assertFalse((Boolean) method.invoke(null, "users", "nonexistent_column"));
    }

    @Test
    public void getAllScrollTitlesIncludesInserted() throws Exception {
        Integer userId = Database.findUserIdByUsername("user");
        assertNotNull(userId);
        String title = "Title Listings " + System.nanoTime();
        Database.insertScroll(title, userId);

        List<String> titles = Database.getAllScrollTitles();
        assertTrue(titles.contains(title));
    }

    @Test
    public void countAggregatesReflectChanges() throws Exception {
        int initialScrolls = Database.countAllScrolls();
        long initialDownloads = Database.countAllDownloads();
        int admins = Database.countAdmins();
        assertTrue(admins >= 1);

        Integer userId = Database.findUserIdByUsername("user");
        assertNotNull(userId);
        int scrollId = Database.insertScroll("Counting Scroll", userId);

        assertEquals(initialScrolls + 1, Database.countAllScrolls());
        Database.recordDownload(scrollId, "user");
        assertEquals(initialDownloads + 1, Database.countAllDownloads());
    }
}
