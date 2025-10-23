import java.util.List;

public class Guest_ViewAllScrolls {

    public static String page(List<String> titles) {
        StringBuilder items = new StringBuilder();
        if (titles == null || titles.isEmpty()) {
            items.append("""
                <li class="empty">No scrolls available yet.</li>
            """);
        } else {
            for (String t : titles) {
                String safe = escape(t == null ? "(untitled)" : t);
                items.append("<li class=\"title-item\">" + safe + "</li>\n");
            }
        }

        return """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>All Scrolls</title>
              <style>
                *, *::before, *::after { box-sizing: border-box; }
                body {
                  font-family: 'Segoe UI', Arial, sans-serif;
                  margin: 0;
                  padding: 2rem 1.5rem;
                  min-height: 100vh;
                  background: #fff;
                }
                .container { max-width: 820px; margin: 0 auto; }
                .header {
                  display:flex; align-items:center; justify-content:space-between; gap:1rem; margin-bottom: 1.5rem;
                }
                .title { margin: 0; font-size: 1.5rem; color: #111827; }
                .sub   { margin: .25rem 0 0; color: #6b7280; }
                .back, .login {
                  display:inline-block; text-decoration:none; border-radius:12px; padding:10px 16px; font-weight:600;
                  border: 1px solid #e5e7eb; color:#374151; background:#fff;
                }
                .back:hover, .login:hover { transform: translateY(-1px); box-shadow: 0 8px 20px rgba(0,0,0,.06); }
                .card {
                  border:1px solid #e5e7eb; border-radius:14px; padding:1.25rem;
                  box-shadow: 0 20px 45px -20px rgba(0,0,0,.10), 0 10px 30px -25px rgba(0,0,0,.06);
                }
                ul.titles { list-style: none; margin: 0; padding: 0; }
                .title-item {
                  padding: 12px 14px; margin: 8px 0; border-radius: 10px; border: 1px solid #e5e7eb;
                  background:#fff; color:#111827; font-weight: 600;
                }
                .title-item:hover { background:#f9fafb; }
                .empty { padding: 14px; color:#6b7280; background:#f9fafb; border:1px dashed #e5e7eb; border-radius:10px;}
                .top-actions { display:flex; gap:.5rem; }
              </style>
            </head>
            <body>
              <div class="container">
                <div class="header">
                  <div>
                    <h1 class="title">All Scrolls</h1>
                    <p class="sub">View-only list of titles (guest access)</p>
                  </div>
                  <div class="top-actions">
                    <a class="back" href="/guest">← Guest dashboard</a>
                    <a class="login" href="/">Login</a>
                  </div>
                </div>

                <section class="card">
                  <ul class="titles">
                    %s
                  </ul>
                </section>
              </div>
            </body>
            </html>
        """.formatted(items.toString());
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
