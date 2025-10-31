import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

public class Admin_ScrollStatistics {
    public static String scrollStatisticsPage(List<Database.ScrollDownloadRow> rows,
                                              String sortMode,
                                              int currentPage,
                                              int totalPages,
                                              int totalScrolls,
                                              long totalDownloads,
                                              int pageSize) {
        String mode = sortMode == null ? "date-desc" : sortMode;
        List<Database.ScrollDownloadRow> safeRows =
            rows == null ? Collections.emptyList() : rows;

        StringBuilder tableRows = new StringBuilder();
        if (safeRows.isEmpty()) {
            tableRows.append("""
                <tr class="empty-row">
                  <td colspan="5">No scrolls have been uploaded yet.</td>
                </tr>
            """);
        } else {
            for (Database.ScrollDownloadRow row : safeRows) {
                if (row == null) {
                    continue;
                }
                int id = row.id();
                String title = escape(row.title() == null ? "(untitled)" : row.title());
                String uploader = escape(row.uploaderName() == null ? "Anonymous" : row.uploaderName());
                String created = escape(row.createdAt() == null ? "" : row.createdAt());
                int downloads = Math.max(0, row.downloadCount());

                tableRows.append("""
                    <tr>
                      <td data-label="ID">#%d</td>
                      <td data-label="Title">%s</td>
                      <td data-label="Uploader">%s</td>
                      <td data-label="Uploaded">%s</td>
                      <td data-label="Downloads">%d</td>
                    </tr>
                """.formatted(id, title, uploader, created, downloads));
            }
        }

        String dateDescSelected = "date-desc".equals(mode) ? "selected" : "";
        String dateAscSelected = "date-asc".equals(mode) ? "selected" : "";
        String nameAscSelected = "name-asc".equals(mode) ? "selected" : "";
        String nameDescSelected = "name-desc".equals(mode) ? "selected" : "";
        String downloadsDescSelected = "downloads-desc".equals(mode) ? "selected" : "";
        String downloadsAscSelected = "downloads-asc".equals(mode) ? "selected" : "";
        String uploaderAscSelected = "uploader-asc".equals(mode) ? "selected" : "";
        String uploaderDescSelected = "uploader-desc".equals(mode) ? "selected" : "";

        int displayCount = safeRows.size();
        int startIndex;
        int endIndex;
        if (totalScrolls == 0 || displayCount == 0) {
            startIndex = 0;
            endIndex = 0;
        } else {
            startIndex = (currentPage - 1) * pageSize + 1;
            endIndex = startIndex + displayCount - 1;
            if (endIndex > totalScrolls) {
                endIndex = totalScrolls;
            }
        }

        String infoText;
        if (totalScrolls == 0) {
            infoText = "No scrolls to display.";
        } else if (displayCount == 0) {
            infoText = "No scrolls on this page.";
        } else {
            infoText = "Showing " + startIndex + " - " + endIndex + " of " + totalScrolls + " scrolls.";
        }

        String encodedSort = URLEncoder.encode(mode, StandardCharsets.UTF_8);
        String prevLink = currentPage > 1
            ? "/admin-scroll-statistics?sort=" + encodedSort + "&page=" + (currentPage - 1)
            : null;
        String nextLink = currentPage < totalPages
            ? "/admin-scroll-statistics?sort=" + encodedSort + "&page=" + (currentPage + 1)
            : null;

        String prevHtml = prevLink != null
            ? "<a class=\"page-btn\" href=\"" + prevLink + "\">Previous</a>"
            : "<span class=\"page-btn disabled\">Previous</span>";
        String nextHtml = nextLink != null
            ? "<a class=\"page-btn\" href=\"" + nextLink + "\">Next</a>"
            : "<span class=\"page-btn disabled\">Next</span>";

        String paginationHtml = """
            <div class="pagination-bar">
              <div class="pagination-info">%s</div>
              <div class="pagination-controls">
                %s
                <span class="page-indicator">Page %d of %d</span>
                %s
              </div>
            </div>
        """.formatted(infoText, prevHtml, currentPage, totalPages, nextHtml);

        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Scroll Statistics</title>
                  <style>
                    body { 
                      font-family: 'Segoe UI', Arial, sans-serif; 
                      margin: 0; 
                      padding: 2rem;
                      min-height: 100vh;
                      background: white;
                    }
                    .container {
                      max-width: 1200px;
                      margin: 0 auto;
                      background: white;
                      border-radius: 20px;
                      padding: 2rem;
                      box-shadow: 0 20px 40px rgba(0,0,0,0.1);
                      animation: cardSlideIn 0.6s ease-out;
                    }
                    @keyframes cardSlideIn {
                      from { opacity: 0; transform: translateY(30px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    .back-btn {
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      color: white;
                      padding: 14px 32px;
                      border: none;
                      border-radius: 12px;
                      cursor: pointer;
                      text-decoration: none;
                      display: inline-block;
                      margin-bottom: 2rem;
                      font-weight: 600;
                      font-size: 16px;
                      transition: all 0.3s ease;
                      box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
                      animation: fadeInUp 0.8s ease-out 0.2s both;
                    }
                    .back-btn:hover {
                      transform: translateY(-3px);
                      box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
                      background: linear-gradient(135deg, #5a6fd8, #6a4190);
                    }
                    .heading {
                      margin-bottom: 1.5rem;
                    }
                    .heading h1 {
                      margin: 0;
                      font-size: 1.8rem;
                      color: #1f2937;
                    }
                    .heading p {
                      margin: 0.4rem 0 0;
                      color: #6b7280;
                    }
                    .stats {
                      display: flex;
                      gap: 1rem;
                      flex-wrap: wrap;
                      margin-bottom: 1.5rem;
                    }
                    .stat {
                      flex: 1 1 180px;
                      background: #f9fafb;
                      border: 1px solid #e5e7eb;
                      border-radius: 14px;
                      padding: 1rem 1.25rem;
                      display: flex;
                      flex-direction: column;
                      gap: 0.3rem;
                    }
                    .stat-value {
                      font-size: 1.4rem;
                      font-weight: 700;
                      color: #111827;
                    }
                    .stat-label {
                      font-size: 0.85rem;
                      color: #6b7280;
                    }
                    .sort-bar {
                      display: flex;
                      align-items: center;
                      gap: 0.75rem;
                      margin-bottom: 1.5rem;
                      flex-wrap: wrap;
                    }
                    .sort-bar label {
                      font-weight: 600;
                      color: #374151;
                    }
                    .sort-bar select {
                      height: 40px;
                      border-radius: 10px;
                      border: 1px solid #d1d5db;
                      padding: 0 12px;
                      font-size: 0.95rem;
                      color: #1f2937;
                      background: #fff;
                    }
                    .sort-bar button {
                      background: #1d4ed8;
                      color: #fff;
                      border: none;
                      border-radius: 10px;
                      padding: 10px 16px;
                      font-weight: 600;
                      cursor: pointer;
                    }
                    .sort-bar button:hover {
                      background: #2563eb;
                    }
                    .card {
                      background: #ffffff;
                      border-radius: 16px;
                      padding: 1.5rem;
                      border: 1px solid #e5e7eb;
                      box-shadow: 0 12px 30px -18px rgba(0, 0, 0, 0.15);
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    thead {
                      background: #f3f4f6;
                    }
                    th, td {
                      padding: 0.75rem 1rem;
                      text-align: left;
                      border-bottom: 1px solid #e5e7eb;
                    }
                    th {
                      font-size: 0.83rem;
                      text-transform: uppercase;
                      letter-spacing: 0.05em;
                      color: #6b7280;
                    }
                    td {
                      font-size: 0.92rem;
                      color: #1f2937;
                    }
                    tbody tr:hover td {
                      background: #f9fafb;
                    }
                    .empty-row td {
                      text-align: center;
                      color: #6b7280;
                      font-style: italic;
                    }
                    .pagination-bar {
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                      gap: 1rem;
                      margin-top: 1rem;
                      flex-wrap: wrap;
                      background: #f9fafb;
                      border: 1px solid #e5e7eb;
                      border-radius: 12px;
                      padding: 0.75rem 1rem;
                    }
                    .pagination-info {
                      color: #4b5563;
                      font-size: 0.9rem;
                    }
                    .pagination-controls {
                      display: flex;
                      align-items: center;
                      gap: 0.75rem;
                    }
                    .page-btn {
                      display: inline-block;
                      padding: 0.45rem 0.9rem;
                      border-radius: 8px;
                      text-decoration: none;
                      font-weight: 600;
                      font-size: 0.88rem;
                      border: 1px solid #d1d5db;
                      color: #1d4ed8;
                      background: #fff;
                    }
                    .page-btn:hover {
                      background: #e0ebff;
                    }
                    .page-btn.disabled {
                      color: #9ca3af;
                      border-color: #e5e7eb;
                      background: #f3f4f6;
                      cursor: default;
                    }
                    .page-indicator {
                      font-size: 0.9rem;
                      color: #4b5563;
                    }
                    @media (max-width: 760px) {
                      table, thead, tbody, th, td, tr {
                        display: block;
                      }
                      thead {
                        display: none;
                      }
                      tr {
                        border: 1px solid #e5e7eb;
                        border-radius: 12px;
                        margin-bottom: 1rem;
                        overflow: hidden;
                      }
                      td {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        padding: 0.75rem;
                      }
                      td::before {
                        content: attr(data-label);
                        font-weight: 600;
                        margin-right: 1rem;
                        color: #6b7280;
                      }
                      .pagination-bar {
                        flex-direction: column;
                        align-items: flex-start;
                      }
                      .pagination-controls {
                        width: 100%%;
                        justify-content: space-between;
                      }
                    }
                    @keyframes fadeInUp {
                      from { opacity: 0; transform: translateY(20px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <a href="/admin-dashboard" class="back-btn">← Back to Dashboard</a>
                    <div class="heading">
                      <h1>Scroll Statistics</h1>
                      <p>Overview of every scroll and how many times it has been downloaded.</p>
                    </div>
                    <div class="stats">
                      <div class="stat">
                        <span class="stat-value">%d</span>
                        <span class="stat-label">Scrolls in system</span>
                      </div>
                      <div class="stat">
                        <span class="stat-value">%d</span>
                        <span class="stat-label">Total downloads recorded</span>
                      </div>
                    </div>
                    <form class="sort-bar" method="GET" action="/admin-scroll-statistics">
                      <label for="sortMode">Sort by</label>
                      <select id="sortMode" name="sort">
                        <option value="date-desc" %s>Date uploaded - newest first</option>
                        <option value="date-asc" %s>Date uploaded - oldest first</option>
                        <option value="name-asc" %s>Name (A-Z)</option>
                        <option value="name-desc" %s>Name (Z-A)</option>
                        <option value="uploader-asc" %s>Uploader (A-Z)</option>
                        <option value="uploader-desc" %s>Uploader (Z-A)</option>
                        <option value="downloads-desc" %s>Downloads - most popular</option>
                        <option value="downloads-asc" %s>Downloads - least popular</option>
                      </select>
                      <button type="submit">Sort</button>
                    </form>
                    <section class="card">
                      <table>
                        <thead>
                          <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Title</th>
                            <th scope="col">Uploader</th>
                            <th scope="col">Uploaded</th>
                            <th scope="col">Downloads</th>
                          </tr>
                        </thead>
                        <tbody>
                          %s
                        </tbody>
                      </table>
                    </section>
                    %s
                  </div>
                </body>
                </html>
                """.formatted(
                    totalScrolls,
                    totalDownloads,
                    dateDescSelected,
                    dateAscSelected,
                    nameAscSelected,
                    nameDescSelected,
                    uploaderAscSelected,
                    uploaderDescSelected,
                    downloadsDescSelected,
                    downloadsAscSelected,
                    tableRows.toString(),
                    paginationHtml
                );
    }

    private static String escape(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (char c : input.toCharArray()) {
            switch (c) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
