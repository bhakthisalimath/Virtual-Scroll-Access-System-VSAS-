import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WebServerRoutingTest {

    private Path tempDir;
    private String originalUserDir;

    @Before
    public void setUp() throws Exception {
        originalUserDir = System.getProperty("user.dir");
        tempDir = Files.createTempDirectory("vsas-web-routing");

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

    private static String callHandleRoute(String method,
                                          String path,
                                          String query,
                                          String body,
                                          String currentUser) throws Exception {
        Method m = Web_Server.class.getDeclaredMethod(
            "handleRoute",
            String.class,
            String.class,
            String.class,
            String.class,
            String.class,
            List.class
        );
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        String html = (String) m.invoke(null,
            method,
            path,
            query,
            body,
            currentUser,
            new ArrayList<>()
        );
        return html;
    }

    @Test
    public void rootWithoutLoginShowsLoginPage() throws Exception {
        String html = callHandleRoute("GET", "/", null, "", null);
        assertTrue(html.contains("<form method=\"GET\" action=\"/login\">"));
    }

    @Test
    public void dashboardForUserShowsLoggedDashboard() throws Exception {
        String html = callHandleRoute("GET", "/dashboard", null, "", "user");
        assertTrue(html.contains("My Scrolls"));
        assertTrue(html.contains("Browse"));
    }

    @Test
    public void dashboardForAdminShowsAdminDashboard() throws Exception {
        String html = callHandleRoute("GET", "/dashboard", null, "", "admin");
        assertTrue(html.contains("Admin Dashboard"));
    }

    @Test
    public void adminDashboardGuardRejectsNonAdmin() throws Exception {
        String html = callHandleRoute("GET", "/admin-dashboard", null, "", "user");
        assertTrue(html.contains("Access denied"));
        assertFalse(html.contains("Admin Dashboard"));
    }

    @Test
    public void loggedBrowseRequiresLogin() throws Exception {
        String response = callHandleRoute("GET", "/logged-browse", null, "", null);
        assertTrue(response.contains("Please log in"));

        String authorized = callHandleRoute("GET", "/logged-browse", null, "", "user");
        assertTrue(authorized.contains("Filter"));
    }

    @Test
    public void adminBrowseRequiresAdmin() throws Exception {
        String response = callHandleRoute("GET", "/admin-browse-scrolls", null, "", "user");
        assertTrue(response.contains("Access denied"));

        String authorized = callHandleRoute("GET", "/admin-browse-scrolls", null, "", "admin");
        assertTrue(authorized.contains("Uploader ID"));
    }
}
