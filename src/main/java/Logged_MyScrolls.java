import java.util.List;

public class Logged_MyScrolls {

    public static String myScrollsPage(String username,
                                       List<Database.ScrollListRow> rows,
                                       String flashMessage,
                                       boolean success) {
        StringBuilder cards = new StringBuilder();

        if (rows == null || rows.isEmpty()) {
            cards.append("""
                <div class="empty">
                  <p>You don't have any uploaded scrolls yet.</p>
                  <a href="/upload" class="upload-btn">➕ Upload one now</a>
                </div>
            """);
        } else {
            for (Database.ScrollListRow row : rows) {
                String safeTitle = escape(row.title() == null ? "(untitled)" : row.title());
                String safeDate = escape(row.createdAt() == null ? "" : row.createdAt());
                int id = row.id();

                cards.append("""
                    <div class="scroll-card">
                      <div class="scroll-main">
                        <h3 class="scroll-title">#%d — %s</h3>
                        <p class="scroll-meta">Uploaded: %s</p>
                      </div>
                      <form class="rename-form" method="POST" action="/my-scrolls/rename">
                        <input type="hidden" name="id" value="%d"/>
                        <label>
                          New name:
                          <input name="newTitle" type="text" value="%s" required minlength="1"/>
                        </label>
                        <button type="submit" class="rename-btn">Save</button>
                        <a class="preview-link" href="/scroll/%d/preview" target="_blank">Preview</a>
                        <a class="download-link" href="/scroll/%d/download">Download</a>
                      </form>
                    </div>
                """.formatted(
                        id,
                        safeTitle,
                        safeDate,
                        id,
                        safeTitle,
                        id,
                        id
                ));
            }
        }

        String flashBlock = "";
        if (flashMessage != null && !flashMessage.isBlank()) {
            flashBlock = """
                <div class="flash %s">%s</div>
            """.formatted(success ? "ok" : "err", escape(flashMessage));
        }

        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>My Scrolls</title>
                  <style>
                    :root {
                      --bg: #f6f8fb;
                      --card: #ffffff;
                      --border: #e2e8f0;
                      --accent: #0f766e;
                      --accent-soft: rgba(15,118,110,0.08);
                      --danger: #b91c1c;
                    }
                    body {
                      font-family: 'Segoe UI', Arial, sans-serif;
                      margin: 0;
                      padding: 2rem;
                      min-height: 100vh;
                      background: var(--bg);
                    }
                    .topbar {
                      display: flex;
                      justify-content: space-between;
                      align-items: center;
                      margin-bottom: 1.5rem;
                    }
                    .back-btn, .upload-btn {
                      display: inline-flex;
                      gap: .4rem;
                      align-items: center;
                      text-decoration: none;
                      background: white;
                      border: 1px solid #e2e8f0;
                      padding: .5rem 1rem;
                      border-radius: .6rem;
                      color: #1f2937;
                      font-weight: 500;
                      transition: .15s ease-in-out;
                    }
                    .upload-btn {
                      background: #0f766e;
                      color: white;
                      border: none;
                    }
                    .back-btn:hover, .upload-btn:hover {
                      transform: translateY(-1px);
                    }
                    h1 {
                      margin: 0 0 .25rem 0;
                      font-size: 1.5rem;
                    }
                    .subtitle {
                      color: #475569;
                      margin-bottom: .5rem;
                    }
                    .list {
                      display: flex;
                      flex-direction: column;
                      gap: 1rem;
                    }
                    .scroll-card {
                      background: var(--card);
                      border: 1px solid var(--border);
                      border-radius: .9rem;
                      padding: 1rem 1.25rem;
                      display: flex;
                      flex-direction: column;
                      gap: .7rem;
                      box-shadow: 0 10px 30px rgba(15, 23, 42, 0.03);
                    }
                    .scroll-title {
                      margin: 0;
                      font-size: 1rem;
                      color: #0f172a;
                    }
                    .scroll-meta {
                      margin: 0;
                      color: #64748b;
                      font-size: .8rem;
                    }
                    .rename-form {
                      display: flex;
                      flex-wrap: wrap;
                      gap: .6rem;
                      align-items: center;
                    }
                    .rename-form label {
                      font-size: .8rem;
                      color: #1f2937;
                      display: flex;
                      gap: .4rem;
                      align-items: center;
                    }
                    .rename-form input[type="text"] {
                      border: 1px solid #cbd5f5;
                      border-radius: .4rem;
                      padding: .35rem .45rem;
                      min-width: 160px;
                    }
                    .rename-btn {
                      background: var(--accent);
                      color: white;
                      border: none;
                      border-radius: .4rem;
                      padding: .35rem .9rem;
                      cursor: pointer;
                      font-weight: 500;
                    }
                    .preview-link,
                    .download-link {
                      font-size: .75rem;
                      text-decoration: none;
                      color: #0f766e;
                      border: 1px solid rgba(15,118,110,0.15);
                      border-radius: .35rem;
                      padding: .25rem .6rem;
                      background: #ecfdf3;
                    }
                    .empty {
                      background: white;
                      border: 1px dashed #cbd5e1;
                      border-radius: 1rem;
                      padding: 2rem;
                      text-align: center;
                      color: #475569;
                    }
                    .flash {
                      margin-bottom: 1rem;
                      padding: .7rem 1rem;
                      border-radius: .6rem;
                      font-weight: 500;
                      animation: fadein .25s ease;
                    }
                    .flash.ok {
                      background: #ecfdf3;
                      color: #166534;
                      border: 1px solid rgba(22,101,52,0.08);
                    }
                    .flash.err {
                      background: #fef2f2;
                      color: #b91c1c;
                      border: 1px solid rgba(185,28,28,0.08);
                    }
                    @keyframes fadein {
                      from {opacity: 0; transform: translateY(-3px);}
                      to {opacity: 1; transform: translateY(0);}
                    }
                    @media (max-width: 640px) {
                      .rename-form {
                        flex-direction: column;
                        align-items: flex-start;
                      }
                    }
                  </style>
                </head>
                <body>
                  <div class="topbar">
                    <a href="/dashboard" class="back-btn">← Back to Dashboard</a>
                    <a href="/upload" class="upload-btn">➕ Upload New Scroll</a>
                  </div>
                  <h1>My Scrolls</h1>
                  <p class="subtitle">Total scrolls uploaded: <strong>%d</strong></p>
                  %s
                  <div class="list">
                    %s
                  </div>
                </body>
                </html>
                """.formatted(
                        rows == null ? 0 : rows.size(),
                        flashBlock,
                        cards.toString()
                );
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
