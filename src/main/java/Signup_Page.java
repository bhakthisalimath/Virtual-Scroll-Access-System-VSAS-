public class Signup_Page {

    public static String signupPage() { return signupPage(null, false); }
    public static String signupPage(String error) { return signupPage(error, false); }
    public static String signupSuccessOverlay() { return signupPage(null, true); }

    public static String signupPage(String error, boolean showOverlay) {
        String err = (error != null && !error.isEmpty())
                ? "<div class=\"error\">" + escape(error) + "</div>"
                : "";

        String overlayClass = showOverlay ? "overlay show" : "overlay";

        return String.format("""
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Sign Up</title>
                  <style>
                    *, *::before, *::after { box-sizing: border-box; }
                    body { font-family: system-ui, -apple-system, Segoe UI, Roboto, Helvetica, Arial, sans-serif; margin: 0; padding: 0; background: linear-gradient(135deg, #667eea, #764ba2); }
                    .banner { position: absolute; top: 0; left: 0; right: 0; padding: 1rem 2rem; box-sizing: border-box; }
                    .banner h1 {margin: 0; font-family: 'Segoe UI', Arial, sans-serif; font-size: 1.25rem; color: #667eea; }
                    .page { display: flex; justify-content: center; align-items: center; min-height: 100vh; padding: 2rem 1rem; }
                    .card { max-width: 480px; width: 100%%; padding: 2rem; border: 1px solid #e5e7eb; border-radius: 14px; background: #fff;
                            box-shadow: 0 20px 45px -20px rgba(0,0,0,.15), 0 10px 30px -25px rgba(0,0,0,.06); animation: cardSlideIn .5s ease-out; }
                    .card h2 { margin-top: 0; margin-bottom: .25rem; }
                    .sub { color: #6b7280; margin-top: 0; }
                    .row { margin: .75rem 0; display: flex; gap: .75rem; }
                    .col { flex: 1; display: flex; flex-direction: column; }
                    label { font-weight: 600; margin-bottom: .25rem; }
                    input { padding: .6rem .7rem; border: 1px solid #d1d5db; border-radius: 8px; }
                    input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,.2); }
                    button { padding: .8rem 1rem; border: 0; border-radius: 10px; cursor: pointer; }
                    .primary { background: linear-gradient(135deg, #667eea, #764ba2); color: white; font-weight: 600; }
                    .link { color: #2f6fed; text-decoration: none; font-weight: 500; }
                    .error { color: #b00020; margin-bottom: .5rem; }
                    .actions { display:flex; justify-content: space-between; align-items: center; margin-top: 1rem; }
                    @keyframes cardSlideIn { from { opacity:0; transform: translateY(20px);} to { opacity:1; transform: translateY(0);} }

                    /* Success overlay */
                    .overlay { position: fixed; inset: 0; background: rgba(0,0,0,.25); display: none; align-items: center; justify-content: center; backdrop-filter: blur(6px); }
                    .overlay.show { display: flex; }
                    .modal { background: white; padding: 2rem; border-radius: 16px; max-width: 420px; width: 90vw; text-align: center; box-shadow: 0 20px 60px rgba(0,0,0,.2); }
                    .modal h3 { margin: .25rem 0 0 0; }
                    .modal p { color:#4b5563; }
                  </style>
                </head>
                <body>
                  <header>
                    <div class="banner"><h1>Virtual Scroll Access System</h1></div>
                  </header>
                  <main class="page">
                    <section class="card">
                      <h2>Create your account</h2>
                      <p class="sub">Fill in your details to get started.</p>
                      %s
                      <form method="GET" action="/register" autocomplete="on">
                        <div class="row">
                          <div class="col">
                            <label for="fullName">Full name</label>
                            <input id="fullName" name="fullName" type="text" required>
                          </div>
                        </div>

                        <div class="row">
                          <div class="col">
                            <label for="email">Email</label>
                            <input id="email" name="email" type="email" required>
                          </div>
                          <div class="col">
                            <label for="phone">Phone</label>
                            <input id="phone" name="phone" type="tel" required>
                          </div>
                        </div>
                        <div class="row">
                          <div class="col">
                            <label for="username">Username</label>
                            <input id="username" name="username" type="text" minlength="3" maxlength="50" required>
                          </div>
                        </div>
                        <div class="row">
                          <div class="col">
                            <label for="password">Password</label>
                            <input id="password" name="password" type="password" minlength="8" required>
                          </div>
                          <div class="col">
                            <label for="confirm">Re-enter password</label>
                            <input id="confirm" name="confirm" type="password" minlength="8" required>
                          </div>
                        </div>

                        <div class="actions">
                          <a class="link" href="/">Back to login</a>
                          <button class="primary" type="submit">Sign up</button>
                        </div>
                      </form>
                    </section>
                  </main>

                  <!-- success overlay -->
                  <div id="ok-overlay" class="%s">
                    <div class="modal">
                      <svg width="56" height="56" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                        <path d="M20 7L9 18l-5-5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"></path>
                      </svg>
                      <h3>Successfully signed up</h3>
                      <p>Redirecting you to the login page…</p>
                    </div>
                  </div>

                  <script>
                    (function() {
                      var overlay = document.getElementById('ok-overlay');
                      if (overlay && overlay.classList.contains('show')) {
                        setTimeout(function() { window.location.href = '/'; }, 1800);
                      }
                    })();
                  </script>
                </body>
                </html>
                """, err, overlayClass);
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
