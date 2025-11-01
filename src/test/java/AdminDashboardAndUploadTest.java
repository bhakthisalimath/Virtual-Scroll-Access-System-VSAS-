import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class AdminDashboardAndUploadTest {

    @Test
    public void adminDashboardContainsFeatureLinks() {
        String html = Admin_Dashboard.adminPage();

        assertTrue(html.contains("Admin Dashboard"));
        assertTrue(html.contains("/admin-browse-scrolls"));
        assertTrue(html.contains("/admin-my-scrolls"));
        assertTrue(html.contains("/admin-profile"));
        assertTrue(html.contains("/admin-user-list"));
        assertTrue(html.contains("/admin-scroll-statistics"));
    }

    @Test
    public void adminUploadPageHasExpectedFields() {
        String html = Admin_UploadScrolls.uploadPage();

        assertTrue(html.contains("Admin Upload Scroll"));
        assertTrue(html.contains("form id=\"uploadForm\""));
        assertTrue(html.contains("name=\"file_b64\""));
        assertTrue(html.contains("name=\"filename\""));
        assertTrue(html.contains("href=\"/admin-my-scrolls\""));
        assertTrue(html.contains("application/pdf"));
    }
}
