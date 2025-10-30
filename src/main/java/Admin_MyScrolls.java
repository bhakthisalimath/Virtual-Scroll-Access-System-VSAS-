public class Admin_MyScrolls {
    public static String myScrollsPage() {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Admin - My Scrolls</title>
                  <style>
                    body { 
                      font-family: 'Segoe UI', Arial, sans-serif; 
                      margin: 0; 
                      padding: 2rem;
                      min-height: 100vh;
                      background: white;
                    }
                    .container {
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
                    .back-btn {
                      background: linear-gradient(135deg, #667eea, #764ba2);
                      color: white;
                      padding: 14px 32px;
                      border: none;
                      border-radius: 12px;
                      cursor: pointer;
                      text-decoration: none;
                      display: inline-flex;
                      align-items: center;
                      margin-bottom: 0;
                      font-weight: 600;
                      font-size: 16px;
                      transition: all 0.3s ease;
                      box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
                      animation: fadeInUp 0.8s ease-out 0.2s both;
                    }
                    .back-btn:hover {
                      transform: translateY(-3px);
                      box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
                      background: linear-gradient(135deg, #5a6fd8, #6a4190);
                    }
                    .actions {
                      display: flex;
                      align-items: center;
                      gap: 1rem;
                      flex-wrap: nowrap;
                    }
                    .upload-btn {
                      background: linear-gradient(135deg, #16a34a, #22c55e);
                      color: white;
                      padding: 14px 32px;
                      border: none;
                      border-radius: 12px;
                      cursor: pointer;
                      text-decoration: none;
                      display: inline-flex;
                      align-items: center;
                      gap: 8px;
                      font-weight: 600;
                      font-size: 16px;
                      transition: all 0.3s ease;
                      box-shadow: 0 4px 15px rgba(34, 197, 94, 0.25);
                      animation: fadeInUp 0.8s ease-out 0.3s both;
                    }
                    .upload-btn:hover {
                      transform: translateY(-3px);
                      box-shadow: 0 8px 25px rgba(34, 197, 94, 0.4);
                      background: linear-gradient(135deg, #15803d, #16a34a);
                    }
                    @keyframes fadeInUp {
                      from { opacity: 0; transform: translateY(20px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <div class="actions">
                      <a href="/admin-dashboard" class="back-btn">← Back to Dashboard</a>
                      <a href="/admin-upload" class="upload-btn">➕ Upload New Scroll</a>
                    </div>
                  </div>
                </body>
                </html>
                """;
    }
}
