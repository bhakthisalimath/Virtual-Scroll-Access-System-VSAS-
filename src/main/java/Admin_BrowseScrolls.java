import java.util.List;

public class Admin_BrowseScrolls {

    public static String pageWithFilters(String uploaderId,
                                         String scrollId,
                                         String name,
                                         String uploadDate,
                                         List<String> anchors) {

        String uploaderIdSafe = escape(uploaderId == null ? "" : uploaderId);
        String scrollIdSafe   = escape(scrollId == null ? "" : scrollId);
        String nameSafe       = escape(name == null ? "" : name);
        String dateSafe       = escape(uploadDate == null ? "" : uploadDate);

        StringBuilder grid = new StringBuilder();
        if (anchors == null || anchors.isEmpty()) {
            grid.append("""
                <div class="empty">No scrolls match your filters.</div>
            """);
        } else {
            for (String a : anchors) grid.append(a);
        }

        String toolbar = """
          <form class="toolbar" method="GET" action="/admin-browse-scrolls">
            <div class="field">
              <label for="uploaderId">Uploader ID</label>
              <input id="uploaderId" name="uploaderId" type="text" value="%s" placeholder="e.g., 2"/>
            </div>
            <div class="field">
              <label for="scrollId">Scroll ID</label>
              <input id="scrollId" name="scrollId" type="text" value="%s" placeholder="e.g., 125"/>
            </div>
            <div class="field">
              <label for="name">Name (contains)</label>
              <input id="name" name="name" type="text" value="%s" placeholder="e.g., SOFT2412-W2-Lecture"/>
            </div>
            <div class="field">
              <label for="uploadDate">Upload Date</label>
              <input id="uploadDate" name="uploadDate" type="date" value="%s"/>
            </div>
            <div class="actions">
              <button class="btn" type="submit">Filter</button>
              <a class="reset" href="/admin-browse-scrolls">Reset</a>
            </div>
          </form>
        """.formatted(uploaderIdSafe, scrollIdSafe, nameSafe, dateSafe);

        String content = """
          %s
          <section class="card">
            <div class="grid">
              %s
            </div>
          </section>
        """.formatted(toolbar, grid.toString());

        return baseHtml(
                content,
                "Browse & Filter Scrolls",
                "",
                uploaderIdSafe,
                scrollIdSafe,
                nameSafe,
                dateSafe
        );
    }

    private static String baseHtml(String innerContent,
                                   String title,
                                   String subtitle,
                                   String uploaderId,
                                   String scrollId,
                                   String name,
                                   String date) {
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
              --field-bg: #fff;
              --field-border: #d1d5db;
            }
            body { margin:0; background:var(--bg); color:var(--text); font-family: 'Segoe UI', Arial, sans-serif; }
            .wrap { padding: 24px; max-width: 1000px; margin: 0 auto; }

            .heading { display:flex; align-items:flex-start; justify-content:space-between; gap: 12px; margin-bottom: 16px; }
            .heading h1 {
              margin: 0;
              font-size: 1.5rem;
              font-weight: 600;
              background: linear-gradient(135deg, #667eea, #764ba2);
              -webkit-background-clip: text;
              -webkit-text-fill-color: transparent;
              background-clip: text;
            }
            .heading .sub { margin: 4px 0 0; color: var(--muted); }

            .dashboard-btn {
              display:inline-block; text-decoration:none; border-radius:10px; padding:10px 18px; font-weight:600;
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color: #fff; border: none;
              transition: all 0.3s ease;
              box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
              margin-bottom: 2rem;
            }
            .dashboard-btn:hover {
              transform: translateY(-2px);
              box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
              background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
            }

            .card {
              background: var(--card); border:1px solid var(--border); border-radius: 14px; padding: 16px;
              box-shadow: 0 12px 30px -18px rgba(0,0,0,.15);
            }

            .scroll-card {
              display: flex;
              flex-direction: column;
              gap: 0.75rem;
            }

            .scroll-card .card-main {
              text-decoration: none;
              color: inherit;
            }

            .download-form {
              margin-top: auto;
            }

            .btn-small {
              display: inline-block;
              padding: 0.35rem 0.7rem;
              font-size: 0.8rem;
              border: none;
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color: #fff;
              border-radius: 0.4rem;
              cursor: pointer;
              transition: all 0.3s ease;
            }
            .btn-small:hover {
              background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
              transform: translateY(-1px);
            }

            /* Toolbar (filters) */
            .toolbar {
              display:flex; flex-wrap:wrap; gap:12px; align-items:end;
              background: var(--card); border:1px solid var(--border); border-radius: 14px; padding: 12px 12px 10px;
              margin-bottom: 16px;
            }
            .field { display:flex; flex-direction:column; gap:6px; min-width: 180px; }
            .field label { font-size: 12px; color: var(--muted); }
            .toolbar input {
              height: 40px; border-radius: 10px; border:1px solid var(--field-border); background: var(--field-bg);
              color: var(--text); padding: 0 12px; outline: none;
            }
            .toolbar input:focus { border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,.15); }
            .toolbar input[type="date"] { padding-right: 8px; }
            .actions { display:flex; gap: 8px; margin-left:auto; }
            .btn {
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color:#fff; border:none; border-radius: 10px; padding: 10px 16px;
              font-weight:600; cursor:pointer;
              transition: all 0.3s ease;
              box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
            }
            .btn:hover {
              background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
              transform: translateY(-2px);
              box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
            }
            .reset {
              align-self:center;
              color: #667eea;
              text-decoration:none;
              font-weight:600;
              line-height:40px;
              transition: all 0.3s ease;
            }
            .reset:hover {
              color: #764ba2;
              text-decoration: underline;
            }

            /* Lists / Grid */
            ul.titles { list-style:none; padding:0; margin:0; }
            li.title-item { padding:12px 8px; border-bottom:1px solid #eef2f7; }
            li.title-item:last-child { border-bottom:none; }
            .empty {
              color: var(--muted); background:#fafafa; border:1px dashed var(--border); border-radius:12px; padding: 14px; text-align:center;
            }

            .grid { display:grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap:16px; }
            a.card {
              display:block; text-decoration:none; color:inherit; background:var(--card); border:1px solid var(--border);
              border-radius:14px; padding:14px; transition: box-shadow .2s, transform .2s, border-color .2s;
            }
            a.card:hover { border-color: #c7d2fe; box-shadow: 0 10px 30px -20px rgba(29,78,216,.45); transform: translateY(-1px); }
            .card-title { font-weight:600; margin-bottom:6px; color: var(--text); }
            .meta { display:flex; flex-direction:column; gap:2px; color:#64748b; font-size:13px; }

            .page-top-actions { display:flex; gap:8px; }
            .link-light {
              display:inline-block; text-decoration:none; border-radius:10px; padding:10px 14px; font-weight:600;
              border: 1px solid var(--border); color:#374151; background:#fff;
            }
            .link-light:hover { transform: translateY(-1px); box-shadow: 0 10px 22px rgba(0,0,0,.06); }

            @media (max-width: 720px) {
              .toolbar { flex-direction: column; align-items: flex-start; }
              .actions { margin-left: 0; }
              .heading { flex-direction: column; }
            }
          </style>
        </head>
        <body>
          <div class="wrap">
            <a href="/admin-dashboard" class="dashboard-btn">← Back to Dashboard</a>
            <div class="heading">
              <div>
                <h1>${TITLE}</h1>
                <div class="sub">${SUBTITLE}</div>
              </div>
              <div class="page-top-actions">
                ${ACTIONS}
              </div>
            </div>

            ${CONTENT}
          </div>
        </body>
        </html>
        """;

        return tpl
            .replace("${TITLE}", escape(title))
            .replace("${SUBTITLE}", escape(subtitle))
            .replace("${ACTIONS}", "")
            .replace("${CONTENT}", innerContent);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
}
