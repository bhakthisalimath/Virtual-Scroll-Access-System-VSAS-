public class LoginPage {
    public static String html(String error) {
        String err = (error != null && !error.isEmpty())
                ? "<div class=\"error\">" + escape(error) + "</div>"
                : "";
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Login</title>
                  <style>
                    body { font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif; margin: 0; display: flex; justify-content: center; align-items: center;}
                    .card { max-width: 400px; width: 100%%; padding: 2rem; border: 1px solid #ddd; border-radius: 12px; margin-top: 15vh;}
                    .row { margin: .75rem 0; display: flex; flex-direction: column;}
                    label { font-weight: 600; margin-bottom: .25rem; }
                    input { padding: .6rem .7rem; border: 1px solid #ccc; border-radius: 8px; }
                    button { padding: .6rem .9rem; border: 0; border-radius: 8px; cursor: pointer; }
                    .primary { background: #2f6fed; color: white; }
                    .error { color: #b00020; margin-bottom: .5rem; }
                    .guest-link { display:inline-block; color:#2f6fed; text-decoration:none; font-weight:500; }
                    .guest-link:hover { text-decoration:underline; }
                    .register-link { display:inline-block; margin-top:1rem; color:#2f6fed; text-decoration:none; font-weight:500; }
                    .register-link:hover { text-decoration:underline; }
                  </style>
                </head>
                <body>
                  <div class="card">
                    <h2>Login</h2>
                    %s
                    <form method="POST" action="/">
                      <div class="row">
                        <label for="username">Username</label>
                        <input id="username" name="username" type="text" required>
                      </div>
                      <div class="row">
                        <label for="password">Password</label>
                        <input id="password" name="password" type="password" required>
                      </div>
                      <div class="row">
                        <button class="primary" type="submit">Sign in</button>
                      </div>
                    </form>
                    <div class="row">
                      <a class="register-link" href="/register">Don't have an account? Sign up</a>
                    </div>
                    <div class="row">
                      <a class="guest-link" href="/guest">Continue as guest</a>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(err);
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}