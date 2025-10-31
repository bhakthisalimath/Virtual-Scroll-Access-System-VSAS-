import java.util.List;

public class Logged_MyScrolls {

    public static String myScrollsPage(String currentUser,
                                       List<Database.ScrollListRow> myRows,
                                       String flashMessage,
                                       boolean isSuccess) {

        StringBuilder grid = new StringBuilder();

        if (myRows == null || myRows.isEmpty()) {
            grid.append("""
                <div class="empty">You haven't uploaded any scrolls yet.</div>
            """);
        } else {
            for (Database.ScrollListRow row : myRows) {
                int id = row.id();
                String title = escape(row.title() == null ? "(untitled)" : row.title());
                String date = escape(row.createdAt() == null ? "" : row.createdAt());

                grid.append("""
                    <article class="my-card">
                      <div class="my-card-head">
                        <h2 class="my-card-title">#%d — %s</h2>
                        <p class="my-card-meta">Uploaded: %s</p>
                      </div>
                      <div class="my-card-body">
                        <form class="inline-form" method="POST" action="/my-scrolls/rename">
                          <input type="hidden" name="id" value="%d"/>
                          <label class="inline-label">
                            New name
                            <input name="newTitle" type="text" value="%s" required minlength="1"/>
                          </label>
                          <button type="submit" class="btn small">Save</button>
                        </form>
                      </div>
                      <div class="my-card-actions">
                        <a class="btn ghost" href="/scroll/%d/preview" target="_blank">Preview</a>
                        <a class="btn ghost" href="/scroll/%d/download">Download</a>
                        <form method="POST" action="/logged/delete-scroll" onsubmit="return confirm('Delete this scroll?');" style="display:inline;">
                          <input type="hidden" name="id" value="%d"/>
                          <button type="submit" class="btn danger">Delete</button>
                        </form>
                      </div>
                    </article>
                """.formatted(id, title, date, id, title, id, id, id));
            }
        }

        String alert = "";
        if (flashMessage != null && !flashMessage.isBlank()) {
            alert = """
                <div class="%s">%s</div>
            """.formatted(isSuccess ? "alert-ok" : "alert-err", escape(flashMessage));
        }

        String content = """
          %s
          <section class="card">
            <div class="grid">
              %s
            </div>
          </section>
        """.formatted(alert, grid.toString());

        return baseHtml(
                content,
                "My Scrolls",
                "Your uploaded scrolls • rename, preview, download, delete",
                currentUser
        );
    }

    private static String baseHtml(String innerContent,
                                   String title,
                                   String subtitle,
                                   String currentUser) {
        String tpl = """
        <!doctype html>
        <html lang="en">
        <head>
          <meta charset="utf-8"/>
          <meta name="viewport" content="width=device-width, initial-scale=1"/>
          <title>${TITLE}</title>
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
              --danger: #dc2626;
            }
            body { margin:0; background:var(--bg); color:var(--text); font-family: 'Segoe UI', Arial, sans-serif; }
            header {
              background: linear-gradient(135deg, #4f46e5 0%, #3b82f6 50%, #06b6d4 100%);
              color: #fff; padding: 16px 24px;
            }
            header .bar { display:flex; align-items:center; justify-content:space-between; gap:12px; }
            .brand { font-weight:700; font-size: 18px; letter-spacing: .3px; }
            .wrap { padding: 24px; max-width: 1000px; margin: 0 auto; }

            .heading { display:flex; align-items:flex-start; justify-content:space-between; gap: 12px; margin-bottom: 16px; }
            .heading h1 { margin: 0; font-size: 22px; color: var(--text); }
            .heading .sub { margin: 4px 0 0; color: var(--muted); }

            .actions-top { display:flex; gap:8px; }
            .btn-secondary {
              display:inline-block; text-decoration:none; border-radius:10px; padding:10px 14px; font-weight:600;
              border: 1px solid rgba(255,255,255,.2); color:#fff; background: transparent;
            }
            .btn-secondary:hover { background: rgba(255,255,255,.15); border-color: rgba(255,255,255,.3); }

            .card {
              background: var(--card); border:1px solid var(--border); border-radius: 14px; padding: 16px;
              box-shadow: 0 12px 30px -18px rgba(0,0,0,.15);
            }

            .grid { display:grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap:16px; }

            .empty {
              color: var(--muted); background:#fafafa; border:1px dashed var(--border); border-radius:12px; padding: 14px; text-align:center;
            }

            .my-card {
              background: #fff;
              border: 1px solid var(--border);
              border-radius: 14px;
              padding: 14px;
              display: flex;
              flex-direction: column;
              gap: 0.75rem;
            }

            .my-card-title { margin: 0; font-size: 1rem; }
            .my-card-meta { margin: 0; font-size: .75rem; color: var(--muted); }

            .my-card-body { display:flex; flex-direction:column; gap: .5rem; }
            .inline-form { display:flex; gap: .5rem; flex-wrap: wrap; align-items: center; }
            .inline-label { display:flex; flex-direction:column; font-size: .7rem; color: var(--muted); }
            .inline-form input[type="text"] {
              height: 34px;
              border-radius: 8px;
              border:1px solid #d1d5db;
              padding: 0 10px;
            }

            .my-card-actions {
              display:flex;
              gap: .5rem;
              flex-wrap: wrap;
            }

            .btn {
              background: var(--btn);
              color:#fff;
              border:none;
              border-radius: 10px;
              padding: 7px 14px;
              font-weight:600;
              cursor:pointer;
              font-size: .78rem;
            }
            .btn:hover { background: var(--btn-hover); }

            .btn.ghost {
              background:#fff;
              color: #1f2937;
              border: 1px solid #e5e7eb;
            }
            .btn.ghost:hover {
              background:#f3f4f6;
            }

            .btn.danger {
              background: var(--danger);
            }
            .btn.danger:hover {
              background: #b91c1c;
            }

            .alert-ok {
              background: #ecfdf3;
              color: #166534;
              border: 1px solid #bbf7d0;
              border-radius: 10px;
              padding: 8px 12px;
              margin-bottom: 12px;
            }
            .alert-err {
              background: #fef2f2;
              color: #b91c1c;
              border: 1px solid #fecaca;
              border-radius: 10px;
              padding: 8px 12px;
              margin-bottom: 12px;
            }

            @media (max-width: 720px) {
              .heading { flex-direction: column; }
              .inline-form { flex-direction: column; align-items:flex-start; }
              .my-card-actions { flex-direction: column; align-items:flex-start; }
            }
          </style>
        </head>
        <body>
          <header>
            <div class="bar">
              <div class="brand">VSAS — Logged in${USERPART}</div>
              <div class="actions-top">
                <a class="btn-secondary" href="/">Dashboard</a>
                <a class="btn-secondary" href="/logged-browse">Browse All Scrolls</a>
                <a class="btn-secondary" href="/logged-upload">Upload</a>
                <a class="btn-secondary" href="/my-profile">Profile</a>
                <a class="btn-secondary" href="/logout">Logout</a>
              </div>
            </div>
          </header>

          <div class="wrap">
            <div class="heading">
              <div>
                <h1>${TITLE}</h1>
                <div class="sub">${SUBTITLE}</div>
              </div>
            </div>

            ${CONTENT}
          </div>
        </body>
        </html>
        """;

        String userPart = (currentUser != null && !currentUser.isBlank())
                ? " (" + escape(currentUser) + ")"
                : "";

        return tpl
                .replace("${TITLE}", escape(title))
                .replace("${SUBTITLE}", escape(subtitle))
                .replace("${CONTENT}", innerContent)
                .replace("${USERPART}", userPart);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;")
                .replace("<","&lt;")
                .replace(">","&gt;")
                .replace("\"","&quot;")
                .replace("'","&#39;");
    }
}
