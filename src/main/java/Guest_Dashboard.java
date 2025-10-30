public class Guest_Dashboard {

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
                    .btn-primary, .btn-secondary { 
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
                          <p>View a read-only list of all scroll titles (no download, upload, edit, or add)</p>
                        </div>
                      </div>
                      
                      <div class="feature">
                        <div class="feature-icon">🔍</div>
                        <div class="feature-text">
                          <h3>Search Content</h3>
                          <p>Quickly skim the collection of titles to find what you need</p>
                        </div>
                      </div>
                      
                      <div class="feature">
                        <div class="feature-icon">📊</div>
                        <div class="feature-text">
                          <h3>Limited Access</h3>
                          <p>Create an account or sign in for additional features</p>
                        </div>
                      </div>
                    </div>
                    
                    <div class="actions">
                      <a href="/" class="btn btn-primary">Back to Login</a>
                      <a href="/guest-scrolls" class="btn btn-secondary">View All Scrolls</a>
                    </div>
                  </div>
                </body>
                </html>
                """;
    }

    public static String browsePage() {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Browse Scrolls</title>
                  <style>
                    body { 
                      font-family: 'Segoe UI', Arial, sans-serif; 
                      margin: 0; 
                      padding: 2rem;
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      min-height: 100vh;
                    }
                    .container { 
                      max-width: 1200px; 
                      margin: 0 auto; 
                      background: white; 
                      border-radius: 20px; 
                      padding: 2rem; 
                      box-shadow: 0 20px 40px rgba(0,0,0,0.1);
                    }
                    .header { 
                      text-align: center; 
                      margin-bottom: 2rem; 
                      color: #667eea; 
                    }
                    .scroll-grid { 
                      display: grid; 
                      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); 
                      gap: 1.5rem; 
                      margin: 2rem 0; 
                    }
                    .scroll-card { 
                      background: #f8f9fa; 
                      border-radius: 12px; 
                      padding: 1.5rem; 
                      border: 1px solid #e9ecef; 
                      transition: all 0.3s ease; 
                    }
                    .scroll-card:hover { 
                      transform: translateY(-2px); 
                      box-shadow: 0 8px 25px rgba(0,0,0,0.1); 
                    }
                    .scroll-title { 
                      font-size: 1.2rem; 
                      font-weight: 600; 
                      color: #333; 
                      margin-bottom: 0.5rem; 
                    }
                    .scroll-meta { 
                      color: #666; 
                      font-size: 0.9rem; 
                    }
                    .actions { 
                      text-align: center; 
                      margin-top: 2rem; 
                    }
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
                    }
                    .btn-primary { 
                      background: linear-gradient(135deg, #667eea, #764ba2); 
                      color: white; 
                    }
                    .btn:hover { 
                      transform: translateY(-2px);
                      box-shadow: 0 8px 25px rgba(0,0,0,0.2);
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <div class="header">
                      <h1>Browse Available Scrolls</h1>
                      <p>Explore the collection of scrolls available in the system</p>
                    </div>
                    
                    <div class="scroll-grid">
                      <div class="scroll-card">
                        <div class="scroll-title">Ancient Wisdom Scroll</div>
                        <div class="scroll-meta">Uploaded by: System Admin</div>
                      </div>
                      <div class="scroll-card">
                        <div class="scroll-title">Mystical Knowledge</div>
                        <div class="scroll-meta">Uploaded by: System Admin</div>
                      </div>
                      <div class="scroll-card">
                        <div class="scroll-title">Historical Records</div>
                        <div class="scroll-meta">Uploaded by: System Admin</div>
                      </div>
                    </div>
                    
                    <div class="actions">
                      <a href="/guest" class="btn btn-primary">Back to Guest Dashboard</a>
                      <a href="/guest-scrolls" class="btn btn-primary">View All Scrolls</a>
                    </div>
                  </div>
                </body>
                </html>
                """;
    }
}
