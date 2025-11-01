import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class LoggedDashboardTest {

    @Test
    public void dashboardWelcomesUserAndListsFeatures() {
        String html = Logged_Dashboard.dashboardPage("Alex");

        assertTrue(html.contains("User Dashboard"));
        assertTrue(html.contains("Welcome Alex"));
        assertTrue(html.contains("/logged-browse"));
        assertTrue(html.contains("/my-scrolls"));
        assertTrue(html.contains("/my-profile"));
        assertTrue(html.contains("/logout"));
    }
}
