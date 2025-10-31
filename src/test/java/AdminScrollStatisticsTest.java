import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class AdminScrollStatisticsTest {

    @Test
    public void scrollStatisticsPageRendersTotalsAndRows() {
        List<Database.ScrollDownloadRow> rows = Arrays.asList(
            new Database.ScrollDownloadRow(1, "First Scroll", "Alpha Admin", "2024-05-01", 5),
            new Database.ScrollDownloadRow(2, "Second Scroll", "Beta User", "2024-05-02", 2)
        );

        String html = Admin_ScrollStatistics.scrollStatisticsPage(
            rows,
            "downloads-desc",
            1,
            3,
            2,
            7,
            20
        );

        assertTrue(html.contains("Scroll Statistics"));
        assertTrue(html.contains("Scrolls in system"));
        assertTrue(html.contains("Total downloads recorded"));
        assertTrue(html.contains("First Scroll"));
        assertTrue(html.contains("Second Scroll"));
        assertTrue("Pagination info should mention current page", html.contains("Page 1 of 3"));
        assertTrue("Sort select should keep the current option selected",
            html.contains("<option value=\"downloads-desc\" selected>Downloads - most popular</option>"));
    }
}
