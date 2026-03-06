import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class PageRenderSmokeTest {

    private static final Database.ScrollListRow SAMPLE_ROW =
        new Database.ScrollListRow(42, "Sample Scroll", "Alice", "2024-05-01");

    private static final Database.UserProfile SAMPLE_PROFILE =
        new Database.UserProfile(7, "sampleUser", "sample@example.com", "0123456789", "Sample User");

    @Test
    public void adminDashboardPageRenders() {
        String html = Admin_Dashboard.adminPage();
        assertTrue(html.contains("Admin Dashboard"));
    }

    @Test
    public void adminMyScrollsWithDataRenders() {
        String html = Admin_MyScrolls.myScrollsPage(
            List.of(SAMPLE_ROW),
            "Scroll renamed successfully!",
            true
        );
        assertTrue(html.contains("Sample Scroll"));
        assertTrue(html.contains("inline-form"));
    }

    @Test
    public void loggedMyScrollsWithFlashRenders() {
        String html = Logged_MyScrolls.myScrollsPage(
            "sampleUser",
            List.of(SAMPLE_ROW),
            "Updated name",
            true
        );
        assertTrue(html.contains("Updated name"));
        assertTrue(html.contains("Sample Scroll"));
    }

    @Test
    public void browseScreensRenderFilters() {
        String adminHtml = Admin_BrowseScrolls.pageWithFilters(
            "11", "12", "quest", "2024-05-05",
            List.of("<div>Row</div>")
        );
        assertTrue(adminHtml.contains("Uploader ID"));

        String loggedHtml = Logged_BrowseScrolls.pageWithFilters(
            "11", "12", "quest", "2024-05-05",
            List.of("<div>Row</div>"),
            "sampleUser"
        );
        assertTrue(loggedHtml.contains("Filter"));
        assertTrue(loggedHtml.contains("Row"));
    }

    @Test
    public void profilePagesRender() {
        String adminProfile = Admin_Profile.profilePage(SAMPLE_PROFILE, "Success", null);
        assertTrue(adminProfile.contains("Success"));
        assertTrue(adminProfile.contains("sample@example.com"));

        String userProfile = Logged_Profile.profilePage(SAMPLE_PROFILE, null, "Error");
        assertTrue(userProfile.contains("Error"));
        assertTrue(userProfile.contains("sampleUser"));
    }

    @Test
    public void dashboardsRenderNames() {
        String loggedDash = Logged_Dashboard.dashboardPage("Sample User");
        assertTrue(loggedDash.contains("Sample User"));

        String guestDash = Guest_Dashboard.guestPage();
        assertTrue(guestDash.contains("Guest Access"));
        assertTrue(guestDash.contains("/guest-scrolls"));
    }

    @Test
    public void previewsRender() {
        byte[] pdfBytes = new byte[64];
        for (int i = 0; i < pdfBytes.length; i++) {
            pdfBytes[i] = (byte) (i + 1);
        }
        String guestPreview = Guest_ScrollPreview.page("Scroll Title", "Uploader", "2024-05-01", pdfBytes);
        assertTrue(guestPreview.contains("Preview"));
        assertTrue(guestPreview.contains("iframe"));

        String loggedPreview = Logged_ScrollPreview.page("Scroll Title", "Uploader", "2024-05-01", pdfBytes, "sampleUser");
        assertTrue(loggedPreview.contains("Logout"));
    }

    @Test
    public void loginAndSignupPagesRender() {
        String loginHtml = Login_Page.html("Welcome back!");
        assertTrue(loginHtml.contains("Welcome back!"));

        String signupHtml = Signup_Page.signupPage("Please try again.");
        assertTrue(signupHtml.contains("Please try again."));

        String signupSuccess = Signup_Page.signupSuccessOverlay();
        assertTrue(signupSuccess.contains("overlay"));
    }

    @Test
    public void guestViewAllScrollsRendersRows() {
        String html = Guest_ViewAllScrolls.pageWithFilters(
            "1", "2", "sample", "2024-05-05",
            List.of("<a>Scroll Item</a>")
        );
        assertTrue(html.contains("Scroll Item"));
    }

    @Test
    public void adminUploadAndUserUploadPagesRender() {
        assertTrue(Admin_UploadScrolls.uploadPage().contains("Admin Upload Scroll"));
        assertTrue(Logged_UploadScrolls.uploadPage().contains("Upload a PDF Scroll"));
    }
}
