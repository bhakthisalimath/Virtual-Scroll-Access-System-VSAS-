import java.util.Base64;

public class Guest_ScrollPreview {

    public static String page(String title, String uploader, String createdAt, byte[] pdfBytes) {
        String titleSafe = escape(title == null ? "(untitled)" : title);
        String uploaderSafe = escape(uploader == null ? "Anonymous" : uploader);
        String createdSafe = escape(createdAt == null ? "" : createdAt);
        String b64 = pdfBytes == null ? "" : Base64.getEncoder().encodeToString(pdfBytes);

        String pdfEmbed = pdfBytes == null
                ? "<div class=\"err\">The PDF file could not be found on the server.</div>"
                : "<embed type=\"application/pdf\" src=\"data:application/pdf;base64," + b64 + "\" class=\"pdf\" />";

        return """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Preview • %s</title>
              <style>
                body { font-family: 'Segoe UI', Arial, sans-serif; margin:0; background:#f6f8fb; color:#0f172a; }
                header { background:#0d1b2a; color:#fff; padding:16px 24px; }
                .wrap { max-width:1100px; margin:0 auto; padding:24px; }
                .card { background:#fff; border-radius:12px; box-shadow:0 6px 16px rgba(0,0,0,0.08); padding:20px; }
                .meta { color:#475569; margin-bottom:16px; }
                .pdf { width:100%%; height:80vh; border:1px solid #e5e7eb; border-radius:8px; }
                .back { display:inline-block; margin-bottom:12px; text-decoration:none; }
                .err { color:#b91c1c; background:#fef2f2; border:1px solid #fecaca; padding:12px; border-radius:8px; }
              </style>
            </head>
            <body>
              <header>
                <h1>Preview</h1>
              </header>
              <div class="wrap">
                <a class="back" href="/guest-scrolls">&#8592; Back to all scrolls</a>
                <div class="card">
                  <h2>%s</h2>
                  <div class="meta">Uploaded by %s • %s</div>
                  %s
                </div>
              </div>
            </body>
            </html>
        """.formatted(titleSafe, titleSafe, uploaderSafe, createdSafe, pdfEmbed);
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
