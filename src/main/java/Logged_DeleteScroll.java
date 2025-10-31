import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

/**
 * Handles: POST /logged/delete-scroll
 *
 * This does a HARD delete:
 * 1. check logged in
 * 2. load scroll from DB
 * 3. check (uploader == currentUser) OR currentUser == admin
 * 4. DELETE FROM scrolls WHERE id = ?
 * 5. best-effort delete file from uploads/
 * 6. return simple redirect page back to /my-scrolls
 */
public class Logged_DeleteScroll {

    public static String handle(String body, String currentUser) {
        // 1) must be logged in
        if (currentUser == null || currentUser.isBlank()) {
            return Login_Page.html("Please log in to delete your scroll.");
        }

        // 2) parse form (your server uses application/x-www-form-urlencoded everywhere)
        java.util.Map<String, String> form = parseFormEncoded(body);
        String idStr = form.getOrDefault("id", "").trim();

        int scrollId;
        try {
            scrollId = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            return errorHtml("Delete failed", "Invalid scroll id.");
        }

        // 3) load scroll from DB so we can check owner + get title for file delete
        Database.ScrollDetails scroll;
        try {
            scroll = Database.findScrollById(scrollId);
        } catch (SQLException e) {
            e.printStackTrace();
            return errorHtml("Delete failed", "Could not load scroll from database.");
        }

        if (scroll == null) {
            return errorHtml("Delete failed", "Scroll not found.");
        }

        // 4) authorisation: uploader or admin
        boolean isAdmin = "admin".equalsIgnoreCase(currentUser);
        String uploaderName = scroll.uploaderName(); // this is what your DB returns
        if (!isAdmin && (uploaderName == null || !currentUser.equalsIgnoreCase(uploaderName))) {
            return errorHtml("Delete failed", "You do not have permission to delete this scroll.");
        }

        // 5) HARD delete from DB
        try {
            Database.deleteScroll(scrollId);
        } catch (SQLException e) {
            e.printStackTrace();
            return errorHtml("Delete failed", "Database error while deleting scroll.");
        }

        // 6) best-effort: delete the physical PDF from uploads/
        try {
            Path pdfPath = findPdfPath(scrollId, scroll.title());
            if (pdfPath != null) {
                Files.deleteIfExists(pdfPath);
            }
        } catch (IOException ioe) {
            System.err.println("Warning: could not delete PDF for scroll " + scrollId + ": " + ioe.getMessage());
        }

        // 7) return a simple redirect page (your app doesn't have a central redirect() helper)
        return redirectTo("/my-scrolls");
    }

    /**
     * Local copy of the findPdfPath logic because Web_Server's one is private.
     * This matches the pattern used in /scroll/{id}/download.
     */
    private static Path findPdfPath(int scrollId, String title) {
        try {
            java.nio.file.Path uploads = java.nio.file.Path.of("uploads");
            if (!java.nio.file.Files.isDirectory(uploads)) return null;

            String base = sanitizeTitleForFilename(title == null ? "" : title);
            java.util.List<java.nio.file.Path> candidates = new java.util.ArrayList<>();
            candidates.add(uploads.resolve(scrollId + "_" + base + ".pdf"));
            candidates.add(uploads.resolve(base + ".pdf"));

            for (java.nio.file.Path c : candidates) {
                if (java.nio.file.Files.exists(c)) return c;
            }

            // fallback: any file starting with "<id>_"
            try (var stream = java.nio.file.Files.list(uploads)) {
                return stream
                        .filter(p -> p.getFileName().toString().startsWith(scrollId + "_"))
                        .findFirst()
                        .orElse(null);
            }
        } catch (Exception e) {
            return null;
        }
    }

    // same as in Web_Server
    private static String sanitizeTitleForFilename(String title) {
        return title
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
    }

    /**
     * Small local HTML error page so we don't have to call the private Web_Server.errorPage(...)
     */
    private static String errorHtml(String title, String message) {
        return """
                <!doctype html>
                <html lang="en">
                  <head>
                    <meta charset="utf-8">
                    <title>%s</title>
                    <style>
                      body{font-family:Segoe UI,Arial,sans-serif;background:#f8fafc;padding:32px;}
                      .card{max-width:520px;margin:40px auto;background:white;border-radius:12px;
                            border:1px solid #e2e8f0;box-shadow:0 15px 30px rgba(15,23,42,.08);padding:24px;}
                      h1{margin-top:0;font-size:1.35rem;color:#0f172a;}
                      p{color:#475569;}
                      a{display:inline-block;margin-top:14px;text-decoration:none;color:#2563eb;}
                    </style>
                  </head>
                  <body>
                    <div class="card">
                      <h1>%s</h1>
                      <p>%s</p>
                      <a href="/my-scrolls">← Back to My Scrolls</a>
                    </div>
                  </body>
                </html>
                """.formatted(escapeHtml(title), escapeHtml(title), escapeHtml(message));
    }

    /**
     * simple redirect HTML (your server sometimes sends headers, but for this
     * student project HTML meta refresh is fine)
     */
    private static String redirectTo(String target) {
        return """
                <!doctype html>
                <html lang="en">
                  <head>
                    <meta charset="utf-8">
                    <meta http-equiv="refresh" content="0; URL=%s">
                    <title>Redirecting...</title>
                  </head>
                  <body>
                    <p>Redirecting to <a href="%s">%s</a>...</p>
                  </body>
                </html>
                """.formatted(target, target, target);
    }

    /**
     * Local copy because Web_Server.parseFormEncoded(...) is private.
     */
    private static java.util.Map<String, String> parseFormEncoded(String body) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        if (body == null || body.isEmpty()) return map;

        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    String key = java.net.URLDecoder.decode(kv[0], java.nio.charset.StandardCharsets.UTF_8);
                    String val = java.net.URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8);
                    map.put(key, val);
                } catch (Exception ignored) {}
            }
        }
        return map;
    }


    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
