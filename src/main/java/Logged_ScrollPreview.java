import java.util.Base64;

public class Logged_ScrollPreview {

    public static String page(String title, String uploader, String createdAt, byte[] pdfBytes, String currentUser) {
        String titleSafe    = escape(title == null ? "(untitled)" : title);
        String uploaderSafe = escape(uploader == null ? "Anonymous" : uploader);
        String createdSafe  = escape(createdAt == null ? "" : createdAt);

        boolean hasPdf = pdfBytes != null && pdfBytes.length >= 32;
        String b64 = hasPdf ? Base64.getEncoder().encodeToString(pdfBytes) : "";

        String viewerBlock;
        if (hasPdf) {
            viewerBlock = """
                <iframe id="pdfFrame" class="pdf" title="PDF preview"></iframe>
                <script>
                  (function(){
                    const b64 = '${B64}';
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
            """.replace("${B64}", b64);
        } else {
            viewerBlock = """
                <div class="err">
                  We couldn’t locate a PDF file for this scroll in the <code>uploads/</code> directory.
                  Ensure a matching file exists (e.g., <code>uploads/&lt;id&gt;_&lt;sanitized-title&gt;.pdf</code> or <code>uploads/&lt;sanitized-title&gt;.pdf</code>) and refresh.
                </div>
            """;
        }

        String tpl = """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>${PAGE_TITLE}</title>
              <style>
                *, *::before, *::after { box-sizing: border-box; }
                :root{
                  --bg: #f6f8fb;
                  --card: #ffffff;
                  --border: #e5e7eb;
                  --muted: #6b7280;
                  --text: #0f172a;
                  --btn: #1d4ed8;
                  --btn-hover: #2563eb;
                }
                body { margin:0; background:var(--bg); color:var(--text); font-family: 'Segoe UI', Arial, sans-serif; }
                header {
                  background: linear-gradient(135deg, #4f46e5 0%, #3b82f6 50%, #06b6d4 100%);
                  color:#fff; padding:16px 24px;
                }
                header .bar { display:flex; align-items:center; justify-content:space-between; gap:12px; }
                .brand { font-weight:700; font-size: 18px; letter-spacing: .3px; }
                .actions-top a {
                  display:inline-block; text-decoration:none; border-radius:10px; padding:10px 14px; font-weight:600;
                  border: 1px solid rgba(255,255,255,.2); color:#fff; background: transparent;
                }
                .actions-top a:hover { background: rgba(255,255,255,.15); border-color: rgba(255,255,255,.3); }

                .wrap { max-width:1100px; margin:0 auto; padding:24px; }

                .heading { display:flex; align-items:flex-start; justify-content:space-between; gap: 12px; margin-bottom: 16px; }
                .heading h1 { margin:0; font-size:22px; color:var(--text); }
                .sub { margin: 4px 0 0; color: var(--muted); }

                .page-top-actions { display:flex; gap:8px; }
                .link-light {
                  display:inline-block; text-decoration:none; border-radius:10px; padding:10px 14px; font-weight:600;
                  border: 1px solid var(--border); color:#374151; background:#fff;
                }
                .link-light:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(0,0,0,.06); }

                .card {
                  background:#fff; border:1px solid var(--border); border-radius:12px;
                  box-shadow:0 12px 30px -18px rgba(0,0,0,.15); padding:20px;
                }
                .meta { color:#475569; margin-bottom:16px; }
                .pdf { width:100%; height:80vh; border:1px solid #e5e7eb; border-radius:8px; }
                .err { color:#b91c1c; background:#fef2f2; border:1px solid #fecaca; padding:12px; border-radius:8px; }
                code { background:#eef2f7; padding:2px 6px; border-radius:4px; }
              </style>
            </head>
            <body>
              <header>
                <div class="bar">
                  <div class="brand">VSAS — Logged in${USER_PART}</div>
                  <div class="actions-top">
                    <a href="/">Dashboard</a>
                    <a href="/my-scrolls">My Scrolls</a>
                    <a href="/logged-upload">Upload</a>
                    <a href="/logged-browse">Browse</a>
                    <a href="/logged-profile">Profile</a>
                    <a href="/logout">Logout</a>
                  </div>
                </div>
              </header>

              <div class="wrap">
                <div class="heading">
                  <div>
                    <h1>${HEADING}</h1>
                    <div class="sub">${SUB}</div>
                  </div>
                  <div class="page-top-actions">
                    <a class="link-light" href="/logged-browse">← Back to all scrolls</a>
                  </div>
                </div>

                <div class="card">
                  <h2>${TITLE}</h2>
                  <div class="meta">Uploaded by ${UPLOADER} • ${DATE}</div>
                  ${VIEWER}
                </div>
              </div>
            </body>
            </html>
        """;

        String userPart = (currentUser != null && !currentUser.isBlank())
                ? " (" + escape(currentUser) + ")"
                : "";

        return tpl
            .replace("${PAGE_TITLE}", "Preview • " + titleSafe)
            .replace("${HEADING}", "Preview")
            .replace("${SUB}", "Logged-in view • Read-only preview")
            .replace("${TITLE}", titleSafe)
            .replace("${UPLOADER}", uploaderSafe)
            .replace("${DATE}", createdSafe)
            .replace("${VIEWER}", viewerBlock)
            .replace("${USER_PART}", userPart);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
}
