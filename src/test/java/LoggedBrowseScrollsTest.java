import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;

public class LoggedBrowseScrollsTest {

    @Test
    public void pageShowsTitlesAndUserName() {
        String html = Logged_BrowseScrolls.page(List.of("Scroll A", "Scroll B"), "tester");

        assertTrue(html.contains("Scroll A"));
        assertTrue(html.contains("Scroll B"));
        assertTrue("User name should appear in header", html.contains("tester"));
    }

    @Test
    public void pageWithAnchorsRendersCustomItems() {
        String html = Logged_BrowseScrolls.pageWithAnchors(
                List.of("<div>Anchor</div>"),
                "tester"
        );
        assertTrue(html.contains("<div>Anchor</div>"));
    }

    @Test
    public void pageWithFiltersEchoesInputs() {
        String html = Logged_BrowseScrolls.pageWithFilters(
                "5",
                "10",
                "Quest",
                "2024-05-01",
                List.of("<div class=\"card\">Item</div>"),
                "tester"
        );

        assertTrue(html.contains("value=\"5\""));
        assertTrue(html.contains("value=\"10\""));
        assertTrue(html.contains("value=\"Quest\""));
        assertTrue(html.contains("value=\"2024-05-01\""));
        assertTrue(html.contains("Item"));
    }
}
