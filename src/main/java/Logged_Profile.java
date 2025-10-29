public class Logged_Profile {
    public static String profilePage(Database.UserProfile profile, String successMessage, String errorMessage) {
        String success = (successMessage != null && !successMessage.isBlank())
            ? "<div class=\"alert success\">" + escape(successMessage) + "</div>"
            : "";
        String error = (errorMessage != null && !errorMessage.isBlank())
            ? "<div class=\"alert error\">" + escape(errorMessage) + "</div>"
            : "";

        String username = escape(profile.username());
        String fullName = escape(profile.name());
        String email = escape(profile.email());
        String phone = escape(profile.phone());
        String userId = String.valueOf(profile.id());

        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Profile</title>
                  <style>
                    body {
                      font-family: 'Segoe UI', Arial, sans-serif;
                      margin: 0;
                      padding: 2rem;
                      min-height: 100vh;
                      background: white;
                    }
                    .container {
                      max-width: 820px;
                      margin: 0 auto;
                      background: white;
                      border-radius: 20px;
                      padding: 2.5rem;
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
                      display: inline-block;
                      margin-bottom: 2rem;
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
                    @keyframes fadeInUp {
                      from { opacity: 0; transform: translateY(20px); }
                      to { opacity: 1; transform: translateY(0); }
                    }
                    h1 {
                      margin-top: 0;
                      color: #1f2937;
                    }
                    form {
                      display: grid;
                      gap: 1.2rem;
                    }
                    .field {
                      display: flex;
                      flex-direction: column;
                    }
                    label {
                      font-weight: 600;
                      margin-bottom: .4rem;
                      color: #374151;
                    }
                    input {
                      padding: .75rem .9rem;
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      font-size: 1rem;
                      transition: border-color .2s ease, box-shadow .2s ease;
                    }
                    input:focus {
                      outline: none;
                      border-color: #667eea;
                      box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
                    }
                    input[readonly] {
                      background: #f3f4f6;
                      cursor: not-allowed;
                    }
                    .grid {
                      display: grid;
                      gap: 1.2rem;
                      grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
                    }
                    .note {
                      font-size: .9rem;
                      color: #6b7280;
                    }
                    .actions {
                      display: flex;
                      justify-content: flex-end;
                      margin-top: 1.5rem;
                    }
                    button {
                      background: linear-gradient(135deg, #2563eb, #4f46e5);
                      color: white;
                      padding: 12px 26px;
                      border: none;
                      border-radius: 12px;
                      font-size: 1rem;
                      font-weight: 600;
                      cursor: pointer;
                      box-shadow: 0 15px 30px rgba(37, 99, 235, 0.25);
                      transition: transform 0.2s ease, box-shadow 0.2s ease;
                    }
                    button:hover {
                      transform: translateY(-2px);
                      box-shadow: 0 20px 40px rgba(37, 99, 235, 0.3);
                    }
                    .alert {
                      padding: 1rem 1.2rem;
                      border-radius: 10px;
                      margin-bottom: 1.5rem;
                      font-weight: 500;
                    }
                    .alert.success {
                      background: #ecfdf5;
                      color: #047857;
                      border: 1px solid #6ee7b7;
                    }
                    .alert.error {
                      background: #fef2f2;
                      color: #b91c1c;
                      border: 1px solid #fecaca;
                    }
                    .id-badge {
                      display: inline-flex;
                      align-items: center;
                      gap: .5rem;
                      background: #f3f4f6;
                      color: #1f2937;
                      padding: .5rem .9rem;
                      border-radius: 999px;
                      font-weight: 500;
                      margin-bottom: 1.5rem;
                    }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <a href="/dashboard" class="back-btn">← Back to Dashboard</a>
                    <div class="id-badge">User ID: %s</div>
                    <h1>My Profile</h1>
                    %s
                    %s
                    <form method="POST" action="/my-profile">
                      <fieldset class="avatar-picker" style="margin-top:1.5rem;">
                        <legend style="font-weight:600; color:#333; margin-bottom:.5rem;">Profile photo</legend>
                        <p style="margin:.25rem 0 1rem; color:#666;">Choose one of the preset avatars:</p>
                        <div class="avatar-grid" style="display:grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 1rem;">
                          <label class="avatar-card" style="border:1px solid #eee; border-radius:12px; padding:1rem; text-align:center; cursor:pointer;">
                            <input type="radio" name="avatarId" value="1" style="margin-bottom:.5rem;" />
                            <img src="/static/1.png" alt="Avatar 1" style="width:96px; height:96px; border-radius:50%%; display:block; margin:0 auto .5rem;" />
                            <div style="font-size:.9rem; color:#444;">Avatar 1</div>
                          </label>
                          <label class="avatar-card" style="border:1px solid #eee; border-radius:12px; padding:1rem; text-align:center; cursor:pointer;">
                            <input type="radio" name="avatarId" value="2" style="margin-bottom:.5rem;" />
                            <img src="/static/2.png" alt="Avatar 2" style="width:96px; height:96px; border-radius:50%%; display:block; margin:0 auto .5rem;" />
                            <div style="font-size:.9rem; color:#444;">Avatar 2</div>
                          </label>
                          <label class="avatar-card" style="border:1px solid #eee; border-radius:12px; padding:1rem; text-align:center; cursor:pointer;">
                            <input type="radio" name="avatarId" value="3" style="margin-bottom:.5rem;" />
                            <img src="/static/3.png" alt="Avatar 3" style="width:96px; height:96px; border-radius:50%%; display:block; margin:0 auto .5rem;" />
                            <div style="font-size:.9rem; color:#444;">Avatar 3</div>
                          </label>
                          <label class="avatar-card" style="border:1px solid #eee; border-radius:12px; padding:1rem; text-align:center; cursor:pointer;">
                            <input type="radio" name="avatarId" value="4" style="margin-bottom:.5rem;" />
                            <img src="/static/4.png" alt="Avatar 4" style="width:96px; height:96px; border-radius:50%%; display:block; margin:0 auto .5rem;" />
                            <div style="font-size:.9rem; color:#444;">Avatar 4</div>
                          </label>
                          <label class="avatar-card" style="border:1px solid #eee; border-radius:12px; padding:1rem; text-align:center; cursor:pointer;">
                            <input type="radio" name="avatarId" value="5" style="margin-bottom:.5rem;" />
                            <img src="/static/5.png" alt="Avatar 5" style="width:96px; height:96px; border-radius:50%%; display:block; margin:0 auto .5rem;" />
                            <div style="font-size:.9rem; color:#444;">Avatar 5</div>
                          </label>
                        </div>
                      </fieldset>
                      <div class="grid">
                        <div class="field">
                          <label for="username">Username</label>
                          <input id="username" name="username" type="text" value="%s" readonly>
                        </div>
                        <div class="field">
                          <label for="fullName">Full Name</label>
                          <!-- Move hyphen to end of the class to avoid needing a backslash escape in a Java text block -->
                          <input id="fullName" name="fullName" type="text" value="%s" required minlength="2" maxlength="100" pattern="[A-Za-z][A-Za-z '.-]{1,99}" autocomplete="name">
                        </div>
                      </div>
                      <div class="grid">
                        <div class="field">
                          <label for="email">Email</label>
                          <input id="email" name="email" type="email" value="%s" required maxlength="255" autocomplete="email">
                        </div>
                        <div class="field">
                          <label for="phone">Phone</label>
                          <input id="phone" name="phone" type="tel" value="%s" required pattern="[0-9]{10}" maxlength="10" inputmode="numeric" autocomplete="tel" title="Enter exactly 10 digits.">
                        </div>
                      </div>
                      <div class="grid">
                        <div class="field">
                          <label for="newPassword">New Password</label>
                          <input id="newPassword" name="newPassword" type="password" placeholder="Leave blank to keep current password" minlength="8" pattern="(?=.*[A-Za-z])(?=.*[0-9]).{8,}" autocomplete="new-password">
                          <div class="note">Minimum 8 characters, with at least one letter and one number. Leave blank to keep your existing password.</div>
                        </div>
                        <div class="field">
                          <label for="confirmPassword">Confirm New Password</label>
                          <input id="confirmPassword" name="confirmPassword" type="password" placeholder="Re-enter new password" autocomplete="new-password">
                        </div>
                      </div>
                      <div class="actions">
                        <button type="submit">Save Changes</button>
                      </div>
                    </form>
                  </div>
                </body>
                </html>
                """.formatted(userId, success, error, username, fullName, email, phone);
    }

    private static String escape(String input) {
        if (input == null) {
            return "";
        }
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }
}
