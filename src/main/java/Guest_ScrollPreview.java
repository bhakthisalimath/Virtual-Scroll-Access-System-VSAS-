import java.util.Base64;

public class Guest_ScrollPreview {

    public static String page(String title, String uploader, String createdAt, byte[] pdfBytes) {
        String titleSafe = escape(title == null ? "(untitled)" : title);
        String uploaderSafe = escape(uploader == null ? "Anonymous" : uploader);
        String createdSafe = escape(createdAt == null ? "" : createdAt);

        boolean hasPdf = pdfBytes != null && pdfBytes.length >= 32;
        String b64 = hasPdf ? Base64.getEncoder().encodeToString(pdfBytes) : "";

        String viewerBlock = hasPdf
            ? String.format("""
                <iframe id="pdfFrame" class="pdf" title="PDF preview"></iframe>
                <script>
                  (function(){
                    const b64 = '%1$s';
                    try {
                      const byteChars = atob(b64);
                      const bytes = new Uint8Array(byteChars.length);
                      for (let i = 0; i < byteChars.length; i++) {
                        bytes[i] = byteChars.charCodeAt(i);
                      }
                      const blob = new Blob([bytes], { type: 'application/pdf' });
                      const url = URL.createObjectURL(blob);
                      document.getElementById('pdfFrame').src = url;
                    } catch (e) {
                      console.error(e);
                      const err = document.createElement('div');
                      err.className = 'err';
                      err.textContent = 'We loaded the scroll but your browser could not render the PDF.';
                      document.querySelector('.card').appendChild(err);
                    }
                  })();
                </script>
                """, b64)
            : """
                <div class="err">
                  We couldn’t locate a PDF file for this scroll in the <code>uploads/</code> directory.
                  Ensure a matching file exists (e.g., <code>uploads/&lt;id&gt;_&lt;sanitized-title&gt;.pdf</code> or <code>uploads/&lt;sanitized-title&gt;.pdf</code>) and refresh.
                </div>
                """;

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
                code { background:#eef2f7; padding:2px 6px; border-radius:4px; }
              </style>
            </head>
            <body>
              <header><h1>Preview</h1></header>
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
        """.formatted(titleSafe, titleSafe, uploaderSafe, createdSafe, viewerBlock);
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
