import java.util.List;

public class Admin_MyScrolls {

    public static String myScrollsPage(List<Database.ScrollListRow> rows,
                                       String flashMessage,
                                       boolean success) {

        StringBuilder grid = new StringBuilder();

        if (rows == null || rows.isEmpty()) {
            grid.append("""
                <div class="empty">
                  You haven't uploaded any scrolls as admin yet.
                  <div style="margin-top:10px;">
                    <a class="btn" href="/admin-upload">Upload one now</a>
                  </div>
                </div>
            """);
        } else {
            for (Database.ScrollListRow row : rows) {
                int id = row.id();
                String title = escape(row.title() == null ? "(untitled)" : row.title());
                String created = escape(row.createdAt() == null ? "" : row.createdAt());

                grid.append("""
                    <article class="my-card">
                      <div class="my-card-head">
                        <h2 class="my-card-title">#%d — %s</h2>
                        <p class="my-card-meta">Uploaded: %s</p>
                      </div>
                      <div class="my-card-body">
                        <form class="inline-form" method="POST" action="/admin-my-scrolls/rename">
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
                        <form method="POST" action="/admin-delete-scroll" onsubmit="return confirm('Delete this scroll?');" style="display:inline;">
                          <input type="hidden" name="id" value="%d"/>
                          <button type="submit" class="btn danger small">Delete</button>
                        </form>
                      </div>
                    </article>
                """.formatted(
                        id,
                        title,
                        created,
                        id,
                        title,
                        id,
                        id,
                        id
                ));
            }
        }

        String alert = "";
        if (flashMessage != null && !flashMessage.isBlank()) {
            alert = """
                <div class="%s">%s</div>
            """.formatted(success ? "alert-ok" : "alert-err", escape(flashMessage));
        }

        String content = """
          %s
          <section class="card">
            <div class="grid">
              %s
            </div>
          </section>
        """.formatted(alert, grid.toString());

        return baseHtmlAdmin(
                content,
                "Admin • My Scrolls",
                "Manage, rename, preview, download and delete scrolls as an administrator"
        );
    }

    private static String baseHtmlAdmin(String innerContent,
                                        String title,
                                        String subtitle) {
        // all % -> %% in CSS because of String::formatted
        String tpl = """
        <!doctype html>
        <html lang="en">
        <head>
          <meta charset="utf-8"/>
          <meta name="viewport" content="width=device-width, initial-scale=1"/>
          <title>%s</title>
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
              background: linear-gradient(135deg, #4f46e5 0%%, #3b82f6 50%%, #06b6d4 100%%);
              color: #fff; padding: 16px 24px;
            }
            .bar {
              max-width: 1100px;
              margin: 0 auto;
              display: flex;
              align-items: center;
              justify-content: space-between;
              gap: 14px;
            }
            .brand {
              font-weight: 700;
              font-size: 1rem;
            }
            .actions-top { display:flex; gap:8px; flex-wrap:wrap; }
            .btn-secondary {
              display:inline-block; text-decoration:none; border-radius:10px; padding:10px 14px; font-weight:600;
              border: 1px solid rgba(255,255,255,.2); color:#fff; background: transparent;
            }
            .btn-secondary:hover { background: rgba(255,255,255,.15); border-color: rgba(255,255,255,.3); }

            .wrap { padding: 24px; max-width: 1000px; margin: 0 auto; }
            .heading { display:flex; align-items:flex-start; justify-content:space-between; gap: 12px; margin-bottom: 16px; }
            .heading h1 { margin: 0; font-size: 22px; color: var(--text); }
            .heading .sub { margin: 4px 0 0; color: var(--muted); }

            .card {
              background: var(--card); border:1px solid var(--border); border-radius: 14px; padding: 16px;
              box-shadow: 0 12px 30px -18px rgba(0,0,0,.15);
            }
            .grid { display:grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap:16px; }

            .empty {
              color: var(--muted);
              background:#fafafa;
              border:1px dashed #e2e8f0;
              border-radius:12px;
              padding: 24px 14px;
              text-align:center;
            }
            .empty .btn {
              display:inline-block;
              margin-top:8px;
            }

            .my-card {
              background: #fff;
              border: 1px solid var(--border);
              border-radius: 14px;
              padding: 14px;
              display: flex;
              flex-direction: column;
              gap: 12px;
            }
            .my-card-head { display:flex; flex-direction:column; gap:4px; }
            .my-card-title { margin:0; font-size:1rem; }
            .my-card-meta { margin:0; font-size:.7rem; color:var(--muted); }
            .inline-form {
              display:flex;
              gap:8px;
              align-items:flex-end;
              flex-wrap:wrap;
            }
            .inline-label {
              display:flex;
              flex-direction:column;
              gap:3px;
              font-size:.75rem;
              color:var(--muted);
            }
            .inline-label input {
              border:1px solid #e2e8f0;
              border-radius:10px;
              padding:6px 8px;
              font-size:.8rem;
              min-width:180px;
            }
            .my-card-actions {
              display:flex;
              gap:8px;
              flex-wrap:wrap;
            }
            .btn {
              background: var(--btn);
              border: none;
              color: #fff;
              border-radius: 9999px;
              padding: 7px 14px;
              cursor:pointer;
              font-size: .78rem;
              text-decoration:none;
              display:inline-block;
            }
            .btn.small { padding:6px 10px; font-size:.72rem; }
            .btn:hover { background: var(--btn-hover); }
            .btn.danger {
              background: var(--danger);
            }
            .btn.danger:hover {
              background: #b91c1c;
            }
            .btn.ghost {
              background:#fff;
              color: #1f2937;
              border: 1px solid #e5e7eb;
            }
            .btn.ghost:hover {
              background:#f3f4f6;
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
              .bar { flex-direction:column; align-items:flex-start; }
            }
          </style>
        </head>
        <body>
          <header>
            <div class="bar">
              <div class="brand">VSAS — Admin</div>
              <div class="actions-top">
                <a class="btn-secondary" href="/admin-dashboard">Dashboard</a>
                <a class="btn-secondary" href="/admin-browse">Browse All Scrolls</a>
                <a class="btn-secondary" href="/admin-upload">Upload</a>
                <a class="btn-secondary" href="/admin-my-scrolls">My Scrolls</a>
                <a class="btn-secondary" href="/admin-user-list">Users</a>
                <a class="btn-secondary" href="/admin-profile">Profile</a>
                <a class="btn-secondary" href="/logout">Logout</a>
              </div>
            </div>
          </header>

          <div class="wrap">
            <div class="heading">
              <div>
                <h1>%s</h1>
                <div class="sub">%s</div>
              </div>
            </div>

            %s
          </div>
        </body>
        </html>
        """;

        return tpl.formatted(
                escape(title),
                escape(title),
                escape(subtitle),
                innerContent
        );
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
