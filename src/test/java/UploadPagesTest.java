import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class UploadPagesTest {

    @Test
    public void loggedUploadPageContainsExpectedFields() {
        String html = Logged_UploadScrolls.uploadPage();

        assertTrue(html.contains("Upload a PDF Scroll"));
        assertTrue(html.contains("form id=\"uploadForm\""));
        assertTrue(html.contains("name=\"file_b64\""));
        assertTrue(html.contains("name=\"filename\""));
        assertTrue("Client-side guard should mention PDF files",
            html.contains("Only PDF files are allowed"));
    }

    @Test
    public void adminUploadPageContainsAdminAction() {
        String html = Admin_UploadScrolls.uploadPage();

        assertTrue(html.contains("Admin Upload Scroll"));
        assertTrue(html.contains("action=\"/admin-upload\""));
        assertTrue(html.contains("← Back to My Scrolls"));
    }
}
