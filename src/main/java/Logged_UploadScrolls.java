import java.net.URLEncoder;

public class Logged_UploadScrolls {
    public static String uploadPage() {
        // Simple upload form. We convert the selected file to base64 on the client
        // and submit as application/x-www-form-urlencoded so the existing server
        // (which reads text bodies) can handle it without a full multipart parser.
        return """
                <!doctype html>
                <html lang=\"en\"> 
                <head>
                  <meta charset=\"utf-8\"> 
                  <meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"> 
                  <title>Upload Scroll</title>
                  <style>
                    body{font-family:Segoe UI,Arial,sans-serif;margin:0;padding:24px;background:#f6f8fb}
                    .card{max-width:760px;margin:32px auto;padding:20px;background:white;border-radius:12px;box-shadow:0 8px 30px rgba(0,0,0,0.06)}
                    .actions{display:flex;justify-content:flex-start;margin-bottom:16px}
                    .return-btn{background:linear-gradient(135deg,#667eea,#764ba2);color:white;padding:10px 18px;border-radius:8px;text-decoration:none;font-weight:600;display:inline-flex;align-items:center;gap:6px;box-shadow:0 4px 15px rgba(102,126,234,0.25);transition:transform .2s ease,box-shadow .2s ease}
                    .return-btn:hover{transform:translateY(-2px);box-shadow:0 8px 24px rgba(102,126,234,0.35)}
                    label{display:block;margin-bottom:6px;font-weight:600}
                    .row{display:flex;gap:12px}
                    .col{flex:1}
                    button{background:#2b7be4;color:white;border:none;padding:10px 14px;border-radius:8px;cursor:pointer}
                  </style>
                </head>
                <body>
                  <div class=\"card\">
                    <div class=\"actions\">
                      <a class=\"return-btn\" href=\"/my-scrolls\">← Back to My Scrolls</a>
                    </div>
                    <h2>Upload a PDF Scroll</h2>
                    <form id=\"uploadForm\" method=\"POST\" action=\"/upload\">
                      <div style=\"margin:12px 0\">
                        <label for=\"title\">Scroll Title</label>
                        <input id=\"title\" name=\"title\" required style=\"width:100%;padding:8px;border-radius:6px;border:1px solid #ddd\"> 
                      </div>
                      <div style=\"margin:12px 0\">
                        <label for=\"fileInput\">Select PDF file</label>
                        <input id=\"fileInput\" type=\"file\" accept=\"application/pdf\" required />
                      </div>
                      <!-- hidden fields to carry base64 and filename -->
                      <input type=\"hidden\" name=\"file_b64\" id=\"file_b64\" />
                      <input type=\"hidden\" name=\"filename\" id=\"filename\" />
                      <div style=\"margin-top:18px\"> 
                        <button type=\"submit\">Upload</button>
                      </div>
                    </form>
                    <p style=\"color:#666;margin-top:12px;font-size:0.95rem\">The file is read in your browser, encoded to base64, and sent to the server (no external uploads).</p>
                  </div>

                  <script>
                    const form = document.getElementById('uploadForm');
                    const fileInput = document.getElementById('fileInput');
                    const fileB64 = document.getElementById('file_b64');
                    const filenameField = document.getElementById('filename');

                    form.addEventListener('submit', async (e)=>{
                      e.preventDefault();
                      const f = fileInput.files[0];
                      if(!f){ alert('Please choose a PDF file'); return; }
                      if(f.type !== 'application/pdf'){
                        alert('Only PDF files are allowed'); return;
                      }
                      const reader = new FileReader();
                      reader.onload = function(){
                        // reader.result is like: data:application/pdf;base64,AAAA...
                        const res = reader.result;
                        const idx = res.indexOf(',');
                        const b64 = idx >=0 ? res.substring(idx+1) : res;
                        fileB64.value = b64;
                        filenameField.value = f.name;
                        // submit as application/x-www-form-urlencoded
                        form.submit();
                      };
                      reader.readAsDataURL(f);
                    });
                  </script>
                </body>
                </html>
                """;
    }
}
