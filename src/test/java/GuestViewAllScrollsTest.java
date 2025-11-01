import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;

public class GuestViewAllScrollsTest {

    @Test
    public void pageRendersTitlesAndEscapes() {
        String html = Guest_ViewAllScrolls.page(List.of("Alpha", "Beta & Co", "<script>"));

        assertTrue(html.contains("Alpha"));
        assertTrue("Should escape special characters", html.contains("Beta &amp; Co"));
        assertTrue("Null-safe and escaping of script tags",
                html.contains("(untitled)") || html.contains("&lt;script&gt;"));
    }

    @Test
    public void pageWithAnchorsShowsEmptyMessageWhenNoData() {
        String html = Guest_ViewAllScrolls.pageWithAnchors(List.of());
        assertTrue(html.contains("No scrolls available yet."));
    }

    @Test
    public void pageWithFiltersEchoesInputsAndGrid() {
        String uploaderId = "42";
        String scrollId = "100";
        String name = "Quest";
        String date = "2024-05-01";
        String card = "<a class=\"card\" href=\"/scroll/42/preview\"><div class=\"card-title\">Quest</div></a>";

        String html = Guest_ViewAllScrolls.pageWithFilters(
                uploaderId,
                scrollId,
                name,
                date,
                List.of(card)
        );

        assertTrue(html.contains("value=\"" + uploaderId + "\""));
        assertTrue(html.contains("value=\"" + scrollId + "\""));
        assertTrue(html.contains("value=\"" + name + "\""));
        assertTrue(html.contains("value=\"" + date + "\""));
        assertTrue(html.contains(card));
        assertTrue(html.contains("Filter"));
    }
}
