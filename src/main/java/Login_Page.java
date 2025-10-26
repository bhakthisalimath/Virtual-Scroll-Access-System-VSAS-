public class Login_Page {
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
                    *, *::before, *::after { box-sizing: border-box; }
                    body { font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif; margin: 0; display: flex; justify-content: center; align-items: center; min-height: 100vh; background: linear-gradient(135deg, #667eea, #764ba2); }
                    .card { max-width: 400px; width: 100%%; padding: 2rem; border: 1px solid #ddd; border-radius: 12px; background: #ffffffff}
                    .card h2 { font-family: 'Segoe UI', Arial, sans-serif; font-size: 2rem; margin-bottom: 1.5rem; color: #667eea}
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
                    .banner { position: absolute; top: 0; left: 0; right: 0; padding: 1rem 2rem; box-sizing: border-box; }
                    .banner h1 {margin: 0; font-family: 'Segoe UI', Arial, sans-serif; font-size: 1.25rem; color: #ffffffff; }
                  </style>
                </head>
                <body>
                  <header>
                    <div class="banner">
                      <h1>Virtual Scroll Access System</h1>
                    </div>
                  </header>
                  <div class="card">
                    <h2>Login</h2>
                    %s
                    <form method="GET" action="/login">
                      <div class="row">
                        <label for="username">Username</label>
                        <input id="username" name="username" type="text" required>
                      </div>
                      <div class="row">
                        <label for="password">Password</label>
                        <input id="password" name="password" type="password" required>
                      </div>
                      <div class="row">
                        <button class="primary" type="submit">Log In</button>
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


    public static String guestPage() {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Guest Access</title>
                  <style>
                    body { 
                      font-family: 'Segoe UI', Arial, sans-serif; 
                      margin: 0; 
                      display: flex; 
                      justify-content: center; 
                      align-items: center; 
                      min-height: 100vh;
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      animation: gradientShift 8s ease infinite;
                    }
                    @keyframes gradientShift {
                      0% { background: linear-gradient(135deg, #667eea, #764ba2); }
                      50% { background: linear-gradient(135deg, #764ba2, #667eea); }
                      100% { background: linear-gradient(135deg, #667eea, #764ba2); }
                    }
                    .card { 
                      max-width: 500px; 
                      width: 100%; 
                      padding: 2rem; 
                      border: none; 
                      border-radius: 20px; 
                      background: white; 
                      box-shadow: 0 20px 40px rgba(0,0,0,0.1);
                      animation: cardSlideIn 0.6s ease-out;
                    }
                    @keyframes cardSlideIn {
                      from { opacity: 0; transform: translateY(30px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    .welcome { text-align: center; margin-bottom: 2rem; }
                    .welcome h1 { 
                      color: #667eea; 
                      margin-bottom: 0.5rem; 
                      animation: fadeInUp 0.8s ease-out;
                    }
                    .welcome p { 
                      color: #666; 
                      margin: 0; 
                      animation: fadeInUp 0.8s ease-out 0.2s both;
                    }
                    .features { margin: 2rem 0; }
                    .feature { 
                      display: flex; 
                      align-items: center; 
                      margin: 1rem 0; 
                      padding: 1rem; 
                      background: #f8f9fa; 
                      border-radius: 12px; 
                      transition: all 0.3s ease;
                      animation: fadeInUp 0.8s ease-out;
                    }
                    .feature-icon { 
                      width: 40px; 
                      height: 40px; 
                      background: linear-gradient(135deg, #667eea, #764ba2); 
                      border-radius: 50%; 
                      display: flex; 
                      align-items: center; 
                      justify-content: center; 
                      color: white; 
                      margin-right: 1rem; 
                      font-weight: bold;
                      animation: iconPulse 2s ease-in-out infinite;
                    }
                    @keyframes iconPulse {
                      0%, 100% { transform: scale(1); }
                      50% { transform: scale(1.05); }
                    }
                    .feature-text { flex: 1; }
                    .feature-text h3 { margin: 0 0 0.25rem 0; color: #333; }
                    .feature-text p { margin: 0; color: #666; font-size: 0.9rem; }
                    .actions { text-align: center; margin-top: 2rem; }
                    .btn { 
                      padding: 12px 24px; 
                      border: none; 
                      border-radius: 8px; 
                      cursor: pointer; 
                      text-decoration: none; 
                      display: inline-block; 
                      margin: 0 0.5rem; 
                      font-weight: 500;
                      transition: all 0.3s ease;
                      animation: fadeInUp 0.8s ease-out 0.4s both;
                    }
                    .btn-primary { 
                      background: linear-gradient(135deg, #667eea, #764ba2); 
                      color: white; 
                    }
                    .btn-secondary { 
                      background: linear-gradient(135deg, #667eea, #764ba2); 
                      color: white; 
                    }
                    .btn:hover { 
                      transform: translateY(-2px);
                      box-shadow: 0 8px 25px rgba(0,0,0,0.2);
                    }
                    @keyframes fadeInUp {
                      from { opacity: 0; transform: translateY(20px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                  </style>
                </head>
                <body>
                  <div class="card">
                    <div class="welcome">
                      <h1>Guest Access</h1>
                      <p>You're browsing as a guest user</p>
                    </div>
                    
                    <div class="features">
                      <div class="feature">
                        <div class="feature-icon">📜</div>
                        <div class="feature-text">
                          <h3>Browse Scrolls</h3>
                          <p>View and download available scrolls without creating an account</p>
                        </div>
                      </div>
                      
                      <div class="feature">
                        <div class="feature-icon">🔍</div>
                        <div class="feature-text">
                          <h3>Search Content</h3>
                          <p>Search through the scroll collection to find what you need</p>
                        </div>
                      </div>
                      
                      <div class="feature">
                        <div class="feature-icon">📊</div>
                        <div class="feature-text">
                          <h3>Limited Access</h3>
                          <p>Some features may be restricted. Create an account for full access</p>
                        </div>
                      </div>
                    </div>
                    
                    <div class="actions">
                      <a href="/" class="btn btn-primary">Back to Login</a>
                      <a href="/browse" class="btn btn-secondary">Start Browsing</a>
                    </div>
                  </div>
                </body>
                </html>
                """;
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
