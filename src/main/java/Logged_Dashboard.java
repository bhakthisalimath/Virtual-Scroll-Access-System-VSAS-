public class Logged_Dashboard {
    public static String dashboardPage(String name) {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>User Dashboard</title>
                  <style>
                    body { 
                      font-family: 'Segoe UI', Arial, sans-serif; 
                      margin: 0; 
                      padding: 2rem;
                      min-height: 100vh;
                      background: white;
                    }
                    .container {
                      position: relative;
                      max-width: 1200px;
                      margin: 0 auto;
                      background: white;
                      border-radius: 20px;
                      padding: 2rem;
                      box-shadow: 0 20px 40px rgba(0,0,0,0.1);
                      animation: cardSlideIn 0.6s ease-out;
                    }
                    @keyframes cardSlideIn {
                      from { opacity: 0; transform: translateY(30px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    h1 {
                      color: #667eea;
                      text-align: center;
                      margin-bottom: 2rem;
                      animation: fadeInUp 0.8s ease-out;
                    }
                    @keyframes fadeInUp {
                      from { opacity: 0; transform: translateY(20px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    .logout-btn {
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      color: white;
                      padding: 14px 32px;
                      border: none;
                      border-radius: 12px;
                      cursor: pointer;
                      text-decoration: none;
                      display: inline-block;
                      margin-bottom: 2rem;
                      font-weight: 600;
                      font-size: 16px;
                      transition: all 0.3s ease;
                      box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
                      animation: fadeInUp 0.8s ease-out 0.2s both;
                    }
                    .logout-btn:hover {
                      transform: translateY(-3px);
                      box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
                      background: linear-gradient(135deg, #5a6fd8, #6a4190);
                    }
                    .content {
                      text-align: center;
                      color: #666;
                      animation: fadeInUp 0.8s ease-out 0.4s both;
                    }
                    .feature-grid {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
                      gap: 2rem;
                      margin: 3rem 0;
                      animation: fadeInUp 0.8s ease-out 0.6s both;
                    }
                    .feature-card {
                      background: white;
                      border-radius: 16px;
                      padding: 2rem;
                      box-shadow: 0 8px 25px rgba(0,0,0,0.1);
                      transition: all 0.3s ease;
                      border: 1px solid #f0f0f0;
                      text-align: center;
                      text-decoration: none;
                      color: inherit;
                      display: block;
                    }
                    .feature-card:hover {
                      transform: translateY(-5px);
                      box-shadow: 0 15px 35px rgba(0,0,0,0.15);
                    }
                    .feature-icon {
                      width: 60px;
                      height: 60px;
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      border-radius: 50%%;
                      display: flex;
                      align-items: center;
                      justify-content: center;
                      margin: 0 auto 1.5rem;
                      font-size: 24px;
                      color: white;
                    }
                    .feature-title {
                      font-size: 1.25rem;
                      font-weight: 600;
                      color: #333;
                      margin-bottom: 0.5rem;
                    }
                    .feature-description {
                      color: #666;
                      font-size: 0.9rem;
                      line-height: 1.5;
                    }
                    .avatar-spot {
                      position: absolute;
                      top: 16px;
                      right: 20px;
                      display: flex;
                      align-items: center;
                      gap: 10px;
                    }
                    .avatar-spot img {
                      width: 40px;
                      height: 40px;
                      border-radius: 50%%;
                      box-shadow: 0 2px 8px rgba(0,0,0,.15);
                      display: block;
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <div class="avatar-spot">
                      <img id="avatarImg" src="/static/1.png" alt="Profile">
                    </div>
                    <a href="/logout" class="logout-btn">Logout</a>
                    <h1>User Dashboard</h1>
                    <div class="content">
                      <p>Welcome %s! Choose an option below to get started.</p>
                    </div>
                    
                    <div class="feature-grid">
                      <a href="/browse-scrolls" class="feature-card">
                        <div class="feature-icon">📜</div>
                        <div class="feature-title">Browse Scrolls</div>
                        <div class="feature-description">Explore and download available scrolls from our collection</div>
                      </a>
                      
                      <a href="/my-scrolls" class="feature-card">
                        <div class="feature-icon">📁</div>
                        <div class="feature-title">My Scrolls</div>
                        <div class="feature-description">View and manage your uploaded scrolls</div>
                      </a>
                      
                      <a href="/my-profile" class="feature-card">
                        <div class="feature-icon">👤</div>
                        <div class="feature-title">Profile</div>
                        <div class="feature-description">Manage your account settings and preferences</div>
                      </a>
                    </div>
                  </div>
               <script>
                (function(){
                  var img = document.getElementById('avatarImg');
                  if (img) {
                    img.src = '/avatar?_=' + Date.now(); // cache-bust
                  }
                })();
              </script>
                </body>
                </html>
                """.formatted(name);
    }
}
