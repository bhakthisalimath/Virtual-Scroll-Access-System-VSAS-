import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class Web_Server {
    private static final int PORT = 8081;
    private static final String COOKIE_NAME = "auth_user";

    public static void main(String[] args) {
        try {
            Database.init();
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                System.out.println("Server running on http://localhost:" + PORT);
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    handleClient(clientSocket);
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (clientSocket;
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), false)) {

            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                sendResponse(out, Login_Page.html(null), Collections.emptyList());
                return;
            }

            Map<String, String> headers = readHeaders(in);
            int contentLength = parseContentLength(headers);
            String body = readBody(in, contentLength);

            String method = "GET";
            String target = "/";
            String[] parts = requestLine.split(" ");
            if (parts.length > 0) {
                method = parts[0];
            }
            if (parts.length > 1) {
                target = parts[1];
            }

            String path = target;
            String query = null;
            int qIndex = target.indexOf('?');
            if (qIndex >= 0) {
                path = target.substring(0, qIndex);
                query = qIndex + 1 < target.length() ? target.substring(qIndex + 1) : "";
            }

            // Serve files from /static/<name>
            if ("GET".equalsIgnoreCase(method) && path.startsWith("/static/")) {
                serveStatic(out, clientSocket, path);
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/avatar")) {
                serveAvatar(out, clientSocket, query, headers);
                return;
            }

            if ("GET".equalsIgnoreCase(method) && path.startsWith("/scroll/") && path.endsWith("/download")) {
                Integer sid = parseScrollId(path, "/download");
                if (sid == null) {
                    sendResponse(out,
                        errorPage("Not found", "The requested scroll does not exist."),
                        java.util.Collections.emptyList());
                    return;
                }

                Database.ScrollDetails details = null;
                try {
                    details = Database.findScrollById(sid);
                } catch (java.sql.SQLException e) {
                    e.printStackTrace();
                }
                String title = (details != null && details.title() != null)
                        ? details.title()
                        : ("scroll-" + sid);

                java.nio.file.Path pdfPath = findPdfPath(sid, title);
                if (pdfPath == null || !java.nio.file.Files.exists(pdfPath)) {
                    sendResponse(out,
                        errorPage("Not found", "PDF file for this scroll was not found on the server."),
                        java.util.Collections.emptyList());
                    return;
                }
                String downloader = getCookieValue(headers, COOKIE_NAME);
                try {
                    Database.recordDownload(sid, downloader);
                } catch (java.sql.SQLException e) {
                    e.printStackTrace();
                }
                // send binary PDF download (NOT HTML)
                sendPdfDownload(clientSocket, pdfPath, title);
                return;
            }

            String currentUser = getCookieValue(headers, COOKIE_NAME);

            List<String> extraHeaders = new ArrayList<>();
            String responseBody = handleRoute(method, path, query, body, currentUser, extraHeaders);

            sendResponse(out, responseBody, extraHeaders);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void sendPdfDownload(Socket clientSocket, java.nio.file.Path pdfPath, String title) {
        try {
            byte[] data = java.nio.file.Files.readAllBytes(pdfPath);
            String safeTitle = sanitizeTitleForFilename(title == null ? "scroll" : title);
            if (safeTitle.isBlank()) {
                safeTitle = "scroll";
            }
            String filename = safeTitle + ".pdf";

            var rawOut = clientSocket.getOutputStream();
            var pw = new PrintWriter(new OutputStreamWriter(rawOut, java.nio.charset.StandardCharsets.UTF_8), false);

            pw.println("HTTP/1.1 200 OK");
            pw.println("Content-Type: application/pdf");
            pw.println("Content-Disposition: attachment; filename=\"" + filename + "\"");
            pw.println("Content-Length: " + data.length);
            pw.println("Connection: close");
            pw.println();
            pw.flush(); // flush headers

            rawOut.write(data);
            rawOut.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String normalizeSortMode(String candidate) {
        if (candidate == null || candidate.isBlank()) {
            return "date-desc";
        }
        String value = candidate.toLowerCase(Locale.ROOT);
        return switch (value) {
            case "name-asc", "name-desc",
                 "date-asc", "date-desc",
                 "uploader-asc", "uploader-desc",
                 "downloads-asc", "downloads-desc" -> value;
            default -> "date-desc";
        };
    }

    private static int parsePositiveInt(String value, int defaultVal) {
        if (value == null || value.isBlank()) {
            return defaultVal;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : defaultVal;
        } catch (NumberFormatException ignore) {
            return defaultVal;
        }
    }

    private static boolean isAdminUser(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        try {
            return Database.isAdmin(username);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String renderUserListPage(String currentUser, String flashMessage, Boolean success) {
        int adminCount = 0;
        try {
            adminCount = Database.countAdmins();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Admin_UserList.userListPage(currentUser, adminCount, flashMessage, success);
    }

    private static String redirectWithMessage(String basePath, String message, boolean success) {
        StringBuilder target = new StringBuilder(basePath);
        if (basePath.contains("?")) {
            target.append('&');
        } else {
            target.append('?');
        }
        if (message != null && !message.isBlank()) {
            target.append("msg=").append(URLEncoder.encode(message, StandardCharsets.UTF_8)).append('&');
        }
        target.append("ok=").append(success ? "1" : "0");
        return """
            <!doctype html>
            <html>
            <head>
              <meta http-equiv="refresh" content="0;url=%s">
            </head>
            <body>Redirecting...</body>
            </html>
            """.formatted(target.toString());
    }

    private static String handleRoute(String method, String path, String query, String body,
                                      String currentUser, List<String> extraHeaders) {
        Map<String, String> queryParams = parseQueryMap(query);
        String verb = method.toUpperCase(Locale.ROOT);

        if ("GET".equals(verb) && "/logout".equals(path)) {
            extraHeaders.add(buildClearCookieHeader());
            return Login_Page.html("You have been logged out.");
        }

        if ("GET".equals(verb) && "/".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html(null);
            }
            if (isAdminUser(currentUser)) {
                return Admin_Dashboard.adminPage();
            }
            try {
                String fullName = Database.getName(currentUser);
                return Logged_Dashboard.dashboardPage(fullName);
            } catch (SQLException e) {
                e.printStackTrace();
                return Logged_Dashboard.dashboardPage("X");
            }
        }

        if ("GET".equals(verb) && "/login".equals(path)) {
            if (query == null || query.isEmpty()) {
                return Login_Page.html(null);
            }
            return handleLogin(query, extraHeaders);
        }

        if ("GET".equals(verb) && "/admin-upload".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in as admin to upload scrolls.");
            }
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: admin upload is only available to admin users.");
            }
            return Admin_UploadScrolls.uploadPage();
        }

        if ("POST".equals(verb) && "/admin-upload".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in as admin to upload scrolls.");
            }
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: admin upload is only available to admin users.");
            }
            return handleUpload(body, currentUser);
        }

        if ("GET".equals(verb) && "/upload".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to upload scrolls.");
            }
            return Logged_UploadScrolls.uploadPage();
        }

        if ("POST".equals(verb) && "/upload".equals(path)) {
            return handleUpload(body, currentUser);
        }

        if ("GET".equals(verb) && "/logged-upload".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to upload scrolls.");
            }
            return Logged_UploadScrolls.uploadPage();
        }

        if ("POST".equals(verb) && "/logged-upload".equals(path)) {
            return handleUpload(body, currentUser);
        }

    
        if ("POST".equals(verb) && "/logged/delete-scroll".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to delete your scroll.");
            }
            return Logged_DeleteScroll.handle(body, currentUser);
        }

        if ("GET".equals(verb) && "/guest".equals(path)) {
            return Guest_Dashboard.guestPage();
        }

        if ("GET".equalsIgnoreCase(method) && "/guest-scrolls".equals(path)) {
            String uploaderId = queryParams.getOrDefault("uploaderId", "").trim();
            String scrollId   = queryParams.getOrDefault("scrollId", "").trim();
            String name       = queryParams.getOrDefault("name", "").trim();
            String uploadDate = queryParams.getOrDefault("uploadDate", "").trim(); // yyyy-MM-dd

            List<String> anchors;
            try {
                List<Database.ScrollListRow> rows =
                    Database.listFilteredScrolls(uploaderId, scrollId, name, uploadDate);

                anchors = new ArrayList<>();
                for (Database.ScrollListRow row : rows) {
                    String safeTitle = escapeHtml(row.title() == null ? "(untitled)" : row.title());
                    String href = "/scroll/" + row.id() + "/preview";
                    anchors.add(
                        "<a class=\"card\" href=\"" + href + "\">" +
                        "<div class=\"card-title\">" + safeTitle + "</div>" +
                        "<div class=\"meta\">" +
                            "<span>Uploader: " + escapeHtml(row.uploaderName() == null ? "Anonymous" : row.uploaderName()) + "</span>" +
                            "<span>Date: " + escapeHtml(row.createdAt() == null ? "" : row.createdAt()) + "</span>" +
                        "</div>" +
                        "</a>"
                    );
                }
            } catch (SQLException e) {
                e.printStackTrace();
                anchors = Collections.emptyList();
            }
            return Guest_ViewAllScrolls.pageWithFilters(uploaderId, scrollId, name, uploadDate, anchors);
        }


        if ("GET".equals(verb) && path.startsWith("/scroll/") && path.endsWith("/preview")) {
            Integer id = parseScrollId(path, "/preview");
            if (id == null) {
                return errorPage("Not found", "The requested scroll does not exist.");
            }

            Database.ScrollDetails details = null;
            try {
                details = Database.findScrollById(id);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            if (details == null) {
                return errorPage("Not found", "The requested scroll does not exist.");
            }

            byte[] pdfBytes = loadScrollPdfBytes(id, details.title());

            //show logged-in preview with same UI
            if (currentUser != null && !currentUser.isBlank()) {
                String displayName = currentUser;
                try {
                    String fullName = Database.getName(currentUser);
                    if (fullName != null && !fullName.isBlank()) {
                        displayName = fullName;
                    }
                } catch (SQLException e) {
                }
                return Logged_ScrollPreview.page(
                        details.title(),
                        details.uploaderName(),
                        details.createdAt(),
                        pdfBytes,
                        displayName
                );
            }
            return Guest_ScrollPreview.page(
                    details.title(),
                    details.uploaderName(),
                    details.createdAt(),
                    pdfBytes
            );
        }

        if ("GET".equals(verb) && "/browse".equals(path)) {
            return Guest_Dashboard.guestPage();
        }

        if ("GET".equals(verb) && "/dashboard".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to view your dashboard.");
            }
            if (isAdminUser(currentUser)) {
                return Admin_Dashboard.adminPage();
            }
            try {
                String fullName = Database.getName(currentUser);
                return Logged_Dashboard.dashboardPage(fullName);
            } catch (SQLException e) {
                e.printStackTrace();
                return Logged_Dashboard.dashboardPage("X");
            }
        }

        if ("GET".equals(verb) && "/admin-dashboard".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: admin dashboard is restricted to administrators.");
            }
            return Admin_Dashboard.adminPage();
        }

        if ("GET".equals(verb) && "/admin-browse-scrolls".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: please log in as an administrator.");
            }
            String uploaderId = "";
            String scrollId = "";
            String name = "";
            String uploadDate = "";
            if (query != null && !query.isBlank()) {
                for (String pair : query.split("&")) {
                    String[] kv = pair.split("=", 2);
                    if (kv.length == 2) {
                        String key = java.net.URLDecoder.decode(kv[0], java.nio.charset.StandardCharsets.UTF_8);
                        String val = java.net.URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8);
                        switch (key) {
                            case "uploaderId" -> uploaderId = val;
                            case "scrollId" -> scrollId = val;
                            case "name" -> name = val;
                            case "uploadDate" -> uploadDate = val;
                        }
                    }
                }
            }
            java.util.List<Database.ScrollListRow> rows;
            try {
                rows = Database.listFilteredScrolls(uploaderId, scrollId, name, uploadDate);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
                rows = java.util.Collections.emptyList();
            }
            java.util.List<String> anchors = new java.util.ArrayList<>();
            for (Database.ScrollListRow r : rows) {
                String title    = r.title() == null ? "(untitled)" : r.title();
                String uploader = r.uploaderName() == null ? "Anonymous" : r.uploaderName();
                String created  = r.createdAt() == null ? "" : r.createdAt();
                int id          = r.id();
                anchors.add("""
                    <div class="card scroll-card">
                    <a class="card-main" href="/scroll/%d/preview">
                        <div class="card-title">%s</div>
                        <div class="meta">
                            <span>Uploader: %s</span>
                            <span>%s</span>
                        </div>
                    </a>
                    <form class="download-form" method="GET" action="/scroll/%d/download">
                        <button type="submit" class="btn-small">Download</button>
                    </form>
                    </div>
                """.formatted(id,
                            escape(title),
                            escape(uploader),
                            escape(created),
                            id));
            }
            return Admin_BrowseScrolls.pageWithFilters(uploaderId, scrollId, name, uploadDate, anchors);
        }

        if ("GET".equals(verb) && "/logged-browse".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to browse scrolls.");
            }
            String uploaderId = "";
            String scrollId = "";
            String name = "";
            String uploadDate = "";
            if (query != null && !query.isBlank()) {
                for (String pair : query.split("&")) {
                    String[] kv = pair.split("=", 2);
                    if (kv.length == 2) {
                        String key = java.net.URLDecoder.decode(kv[0], java.nio.charset.StandardCharsets.UTF_8);
                        String val = java.net.URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8);
                        switch (key) {
                            case "uploaderId" -> uploaderId = val;
                            case "scrollId" -> scrollId = val;
                            case "name" -> name = val;
                            case "uploadDate" -> uploadDate = val;
                        }
                    }
                }
            }
            java.util.List<Database.ScrollListRow> rows;
            try {
                rows = Database.listFilteredScrolls(uploaderId, scrollId, name, uploadDate);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
                rows = java.util.Collections.emptyList();
            }
            java.util.List<String> anchors = new java.util.ArrayList<>();
            for (Database.ScrollListRow r : rows) {
                String title    = r.title() == null ? "(untitled)" : r.title();
                String uploader = r.uploaderName() == null ? "Anonymous" : r.uploaderName();
                String created  = r.createdAt() == null ? "" : r.createdAt();
                int id          = r.id();
                anchors.add("""
                    <div class="card scroll-card">
                    <a class="card-main" href="/scroll/%d/preview">
                        <div class="card-title">%s</div>
                        <div class="meta">
                            <span>Uploader: %s</span>
                            <span>%s</span>
                        </div>
                    </a>
                    <form class="download-form" method="GET" action="/scroll/%d/download">
                        <button type="submit" class="btn-small">Download</button>
                    </form>
                    </div>
                """.formatted(id,
                            escape(title),
                            escape(uploader),
                            escape(created),
                            id));
            }
            return Logged_BrowseScrolls.pageWithFilters(uploaderId, scrollId, name, uploadDate, anchors, currentUser);
        }

        if ("GET".equals(verb) && "/admin-my-scrolls".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: only administrators can view this page.");
            }
            java.util.List<Database.ScrollListRow> adminRows = java.util.Collections.emptyList();
            try {
                adminRows = Database.listScrollsForUser(currentUser);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
            return Admin_MyScrolls.myScrollsPage(adminRows, null, true);
        }

        if ("POST".equals(verb) && "/admin-my-scrolls/rename".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: only administrators can rename these scrolls.");
            }
            java.util.Map<String, String> form = parseFormEncoded(body);
            String idStr = form.getOrDefault("id", "").trim();
            String newTitle = form.getOrDefault("newTitle", "").trim();

            int scrollId = -1;
            try {
                scrollId = Integer.parseInt(idStr);
            } catch (NumberFormatException ignored) {}

            boolean ok = false;
            if (scrollId > 0 && !newTitle.isEmpty()) {
                try {
                    ok = Database.renameScrollForUser(scrollId, currentUser, newTitle);
                } catch (java.sql.SQLException e) {
                    e.printStackTrace();
                }
            }

            java.util.List<Database.ScrollListRow> adminRows;
            try {
                adminRows = Database.listScrollsForUser(currentUser);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
                adminRows = java.util.Collections.emptyList();
            }

            if (ok) {
                return Admin_MyScrolls.myScrollsPage(adminRows, "Scroll renamed successfully!", true);
            } else {
                return Admin_MyScrolls.myScrollsPage(adminRows, "Failed to rename scroll. Please try again.", false);
            }
        }

        if ("GET".equals(verb) && "/my-scrolls".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to view your scrolls.");
            }
            java.util.List<Database.ScrollListRow> myRows = java.util.Collections.emptyList();
            try {
                myRows = Database.listScrollsForUser(currentUser);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
            return Logged_MyScrolls.myScrollsPage(currentUser, myRows, null, true);
        }

        if ("POST".equals(verb) && "/my-scrolls/rename".equals(path)) {
            if (currentUser == null || currentUser.isBlank()) {
                return Login_Page.html("Please log in to rename your scroll.");
            }
            java.util.Map<String, String> form = parseFormEncoded(body);
            String idStr = form.getOrDefault("id", "").trim();
            String newTitle = form.getOrDefault("newTitle", "").trim();

            int scrollId = -1;
            try {
                scrollId = Integer.parseInt(idStr);
            } catch (NumberFormatException ignored) {}

            boolean ok = false;
            if (scrollId > 0 && !newTitle.isEmpty()) {
                try {
                    ok = Database.renameScrollForUser(scrollId, currentUser, newTitle);
                } catch (java.sql.SQLException e) {
                    e.printStackTrace();
                }
            }

            java.util.List<Database.ScrollListRow> myRows;
            try {
                myRows = Database.listScrollsForUser(currentUser);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
                myRows = java.util.Collections.emptyList();
            }

            if (ok) {
                return Logged_MyScrolls.myScrollsPage(
                        currentUser,
                        myRows,
                        "Scroll name updated.",
                        true
                );
            } else {
                return Logged_MyScrolls.myScrollsPage(
                        currentUser,
                        myRows,
                        "Could not update scroll name. Make sure the scroll is yours and the name is not empty.",
                        false
                );
            }
        }

        if ("/admin-profile".equals(path)) {
            if ("GET".equals(verb)) {
                return renderAdminProfilePage(currentUser, null, null);
            } else if ("POST".equals(verb)) {
                return handleAdminProfileUpdate(body, currentUser);
            }
        }

        if ("/my-profile".equals(path)) {
            if ("GET".equals(verb)) {
                return renderProfilePage(currentUser, null, null);
            } else if ("POST".equals(verb)) {
                return handleProfileUpdate(body, currentUser);
            }
        }

        if ("GET".equals(verb) && "/admin-user-list".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: only administrators can view the user list.");
            }
            String flash = queryParams.getOrDefault("msg", null);
            Boolean successFlag = null;
            if (flash != null && !flash.isBlank()) {
                successFlag = !"0".equals(queryParams.getOrDefault("ok", "1"));
            } else {
                flash = null;
            }
            return renderUserListPage(currentUser, flash, successFlag);
        }

        if ("GET".equals(verb) && "/admin-delete-user".equals(path)) {
            return handleDeleteUser(query, currentUser);
        }

        if ("GET".equals(verb) && "/admin-set-user-type".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Access denied: Only admin users can change roles.");
            }
            String idStr = queryParams.getOrDefault("id", "").trim();
            String toStr = queryParams.getOrDefault("to", "").trim();
            if (idStr.isEmpty() || toStr.isEmpty()) {
                return renderUserListPage(currentUser, "Missing user id or target role.", false);
            }
            try {
                int userId = Integer.parseInt(idStr);
                int target = Integer.parseInt(toStr);
                if (target != 0 && target != 1) {
                    target = 1;
                }
                Database.UserRole targetUser;
                try {
                    targetUser = Database.findUserRoleById(userId);
                } catch (SQLException e) {
                    e.printStackTrace();
                    return renderUserListPage(currentUser, "Unable to load the selected user.", false);
                }
                if (targetUser == null) {
                    return renderUserListPage(currentUser, "The selected user no longer exists.", false);
                }
                boolean isTargetAdmin = targetUser.userType() == 0;
                boolean isSelf = targetUser.username() != null &&
                        targetUser.username().equalsIgnoreCase(currentUser);
                if (isSelf) {
                    return renderUserListPage(currentUser, "You cannot change your own role from this page.", false);
                }
                if (targetUser.userType() == target) {
                    return renderUserListPage(currentUser, "No changes were made. The user already has that role.", false);
                }
                if (isTargetAdmin && target == 1) {
                    int adminCount;
                    try {
                        adminCount = Database.countAdmins();
                    } catch (SQLException e) {
                        e.printStackTrace();
                        adminCount = 1;
                    }
                    if (adminCount <= 1) {
                        return renderUserListPage(currentUser, "Cannot demote the last remaining admin.", false);
                    }
                }
                try {
                    boolean updated = Database.updateUserType(userId, target);
                    if (!updated) {
                        return renderUserListPage(currentUser, "The user role could not be updated.", false);
                    }
                    String actionMsg = target == 0
                        ? "Promoted " + targetUser.username() + " to admin."
                        : "Demoted " + targetUser.username() + " to standard user.";
                    return redirectWithMessage("/admin-user-list", actionMsg, true);
                } catch (SQLException e) {
                    e.printStackTrace();
                    return renderUserListPage(currentUser, "Failed to update user role due to a database error.", false);
                }
            } catch (NumberFormatException nfe) {
                return renderUserListPage(currentUser, "Invalid user id or target role.", false);
            }
        }

        if ("GET".equals(verb) && "/admin-scroll-statistics".equals(path)) {
            if (!isAdminUser(currentUser)) {
                return Login_Page.html("Please log in as admin to view scroll statistics.");
            }
            String sortMode = normalizeSortMode(queryParams.get("sort"));
            int pageSize = 20;
            int totalScrolls = 0;
            long totalDownloads = 0L;
            try {
                totalScrolls = Database.countAllScrolls();
                totalDownloads = Database.countAllDownloads();
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
            int totalPages = totalScrolls == 0 ? 1 : (int) Math.ceil(totalScrolls / (double) pageSize);
            int currentPage = parsePositiveInt(queryParams.get("page"), 1);
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }
            int offset = (currentPage - 1) * pageSize;

            java.util.List<Database.ScrollDownloadRow> rows;
            try {
                rows = Database.listAllScrollsWithDownloadCounts(sortMode, pageSize, offset);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
                rows = java.util.Collections.emptyList();
            }
            return Admin_ScrollStatistics.scrollStatisticsPage(
                rows,
                sortMode,
                currentPage,
                totalPages,
                totalScrolls,
                totalDownloads,
                pageSize
            );
        }

        if ("GET".equals(verb) && "/register".equals(path)) {
            return handleRegister(query);
        }

        return Login_Page.html(null);
    }

    private static String handleLogin(String query, List<String> extraHeaders) {
        Map<String, String> params = parseFormEncoded(query);
        String username = params.getOrDefault("username", "").trim();
        String password = params.getOrDefault("password", "");

        if (username.isEmpty() || password.isEmpty()) {
            return Login_Page.html("Please enter both username and password.");
        }

        try {
            boolean ok = Database.checkLogin(username, password);
            if (ok) {
                extraHeaders.add(buildSetCookieHeader(username));
                if (isAdminUser(username)) {
                    return Admin_Dashboard.adminPage();
                }
                String fullName = Database.getName(username);
                return Logged_Dashboard.dashboardPage(fullName);
            }
            return Login_Page.html("Invalid username or password");
        } catch (SQLException e) {
            e.printStackTrace();
            return Login_Page.html("Database error while logging in");
        }
    }

    private static String handleRegister(String query) {
        if (query == null || query.isEmpty()) {
            return Signup_Page.signupPage();
        }

        Map<String, String> params = parseFormEncoded(query);
        String username = params.getOrDefault("username", "").trim();
        String email = params.getOrDefault("email", "").trim();
        String phone = params.getOrDefault("phone", "").trim();
        String fullName = params.getOrDefault("fullName", "").trim();
        String password = params.getOrDefault("password", "");
        String confirm = params.getOrDefault("confirm", "");

        if (username.isEmpty() || email.isEmpty() || phone.isEmpty() ||
            fullName.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            return Signup_Page.signupPage("Please fill in all fields.");
        }

        // accepts: +614..., +1415..., +91..., 447..., 614..., etc.
        if (!phone.matches("^\\+?[1-9]\\d{7,14}$")) {
            return Signup_Page.signupPage(
                    "Invalid phone number. Please enter a valid international number (e.g. +61412345678)."
            );
        }

        if (!password.equals(confirm)) {
            return Signup_Page.signupPage("Passwords do not match.");
        }
        if (password.length() < 8) {
            return Signup_Page.signupPage("Password must be at least 8 characters.");
        }

        try {
            String hash = Password.hash(password);
            Database.registerUser(username, email, phone, fullName, hash);
            return Signup_Page.signupSuccessOverlay();
        } catch (SQLException e) {
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase(Locale.ROOT).contains("unique")) {
                return Signup_Page.signupPage("That username or email already exists.");
            }
            e.printStackTrace();
            return Signup_Page.signupPage("Database error while creating account.");
        }
    }

    private static String renderProfilePage(String currentUser, String success, String error) {
        return renderProfilePage(currentUser, success, error, null);
    }

    private static String renderProfilePage(String currentUser, String success, String error, Database.UserProfile override) {
        if (currentUser == null || currentUser.isBlank()) {
            return Login_Page.html("Please log in to view your profile.");
        }
        try {
            Database.UserProfile profile = override != null ? override : Database.getUserProfile(currentUser);
            if (profile == null) {
                return Login_Page.html("Please log in to view your profile.");
            }
            return Logged_Profile.profilePage(profile, success, error);
        } catch (SQLException e) {
            e.printStackTrace();
            return Login_Page.html("Database error while loading your profile.");
        }
    }

    private static String renderAdminProfilePage(String currentUser, String success, String error) {
        return renderAdminProfilePage(currentUser, success, error, null);
    }

    private static String renderAdminProfilePage(String currentUser, String success, String error, Database.UserProfile override) {
        if (currentUser == null || currentUser.isBlank()) {
            return Login_Page.html("Please log in to view your admin profile.");
        }
        if (!isAdminUser(currentUser)) {
            return Login_Page.html("Access denied: admin profile is only available to admin users.");
        }
        try {
            Database.UserProfile profile = override != null ? override : Database.getUserProfile(currentUser);
            if (profile == null) {
                return Login_Page.html("Please log in to view your admin profile.");
            }
            return Admin_Profile.profilePage(profile, success, error);
        } catch (SQLException e) {
            e.printStackTrace();
            return Login_Page.html("Database error while loading the admin profile.");
        }
    }

    private static String handleProfileUpdate(String body, String currentUser) {
        if (currentUser == null || currentUser.isBlank()) {
            return Login_Page.html("Please log in to update your profile.");
        }

        Map<String, String> form = parseFormEncoded(body);
        String fullName = form.getOrDefault("fullName", "").trim();
        String email = form.getOrDefault("email", "").trim();
        String phone = form.getOrDefault("phone", "").trim();
        String newPassword = form.getOrDefault("newPassword", "").trim();
        String confirmPassword = form.getOrDefault("confirmPassword", "").trim();

        String avatarIdStr = form.getOrDefault("avatarId", "").trim();
        Integer avatarId = null;
        try {
            int parsed = Integer.parseInt(avatarIdStr);
            if (parsed >= 1 && parsed <= 5) avatarId = parsed;
        } catch (NumberFormatException ignore) {}

        try {
            Database.UserProfile currentProfile = Database.getUserProfile(currentUser);
            if (currentProfile == null) {
                return Login_Page.html("Please log in again to continue.");
            }

            Database.UserProfile draftProfile = new Database.UserProfile(
                currentProfile.id(),
                currentProfile.username(),
                email.isEmpty() ? currentProfile.email() : email,
                phone.isEmpty() ? currentProfile.phone() : phone,
                fullName.isEmpty() ? currentProfile.name() : fullName
            );

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            return renderProfilePage(currentUser, null, "Please fill in all required fields.", draftProfile);
        }

        if (!phone.matches("\\d{10}")) {
            return renderProfilePage(currentUser, null, "Phone number must be exactly 10 digits.", draftProfile);
        }

        boolean changePassword = !newPassword.isEmpty() || !confirmPassword.isEmpty();
        if (changePassword) {
            if (newPassword.length() < 8) {
                return renderProfilePage(currentUser, null, "New password must be at least 8 characters long.", draftProfile);
            }
                if (!newPassword.equals(confirmPassword)) {
                    return renderProfilePage(currentUser, null, "Password confirmation does not match.", draftProfile);
                }
            }

            String passwordHash = changePassword ? Password.hash(newPassword) : null;
            Database.updateUserProfile(currentProfile.id(), email, phone, fullName, passwordHash);
            if (avatarId != null) {
                Database.setAvatarId(currentUser, avatarId.intValue());
            }

            Database.UserProfile updated = Database.getUserProfile(currentUser);
            return renderProfilePage(currentUser, "Profile updated successfully.", null, updated);
        } catch (SQLException e) {
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase(Locale.ROOT).contains("unique")) {
                try {
                    Database.UserProfile currentProfile = Database.getUserProfile(currentUser);
                    Database.UserProfile draftProfile = new Database.UserProfile(
                        currentProfile != null ? currentProfile.id() : 0,
                        currentProfile != null ? currentProfile.username() : currentUser,
                        email,
                        phone,
                        fullName
                    );
                    return renderProfilePage(currentUser, null, "That email is already associated with another account.", draftProfile);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return renderProfilePage(currentUser, null, "Database error while updating your profile.", null);
        }
    }

    private static String handleAdminProfileUpdate(String body, String currentUser) {
        if (currentUser == null || currentUser.isBlank()) {
            return Login_Page.html("Please log in to update your admin profile.");
        }
        if (!isAdminUser(currentUser)) {
            return Login_Page.html("Access denied: only admins can update the admin profile.");
        }

        Map<String, String> form = parseFormEncoded(body);
        String fullName = form.getOrDefault("fullName", "").trim();
        String email = form.getOrDefault("email", "").trim();
        String phone = form.getOrDefault("phone", "").trim();
        String newPassword = form.getOrDefault("newPassword", "").trim();
        String confirmPassword = form.getOrDefault("confirmPassword", "").trim();

        String avatarIdStr = form.getOrDefault("avatarId", "").trim();
        Integer avatarId = null;
        try {
            int parsed = Integer.parseInt(avatarIdStr);
            if (parsed >= 1 && parsed <= 5) avatarId = parsed;
        } catch (NumberFormatException ignore) {}

        try {
            Database.UserProfile currentProfile = Database.getUserProfile(currentUser);
            if (currentProfile == null) {
                return Login_Page.html("Please log in again to continue.");
            }

            Database.UserProfile draftProfile = new Database.UserProfile(
                currentProfile.id(),
                currentProfile.username(),
                email.isEmpty() ? currentProfile.email() : email,
                phone.isEmpty() ? currentProfile.phone() : phone,
                fullName.isEmpty() ? currentProfile.name() : fullName
            );

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            return renderAdminProfilePage(currentUser, null, "Please fill in all required fields.", draftProfile);
        }

        if (!phone.matches("\\d{10}")) {
            return renderAdminProfilePage(currentUser, null, "Phone number must be exactly 10 digits.", draftProfile);
        }

        boolean changePassword = !newPassword.isEmpty() || !confirmPassword.isEmpty();
        if (changePassword) {
            if (newPassword.length() < 8) {
                return renderAdminProfilePage(currentUser, null, "New password must be at least 8 characters long.", draftProfile);
                }
                if (!newPassword.equals(confirmPassword)) {
                    return renderAdminProfilePage(currentUser, null, "Password confirmation does not match.", draftProfile);
                }
            }

            String passwordHash = changePassword ? Password.hash(newPassword) : null;
            Database.updateUserProfile(currentProfile.id(), email, phone, fullName, passwordHash);
            if (avatarId != null) {
                Database.setAvatarId(currentUser, avatarId.intValue());
            }

            Database.UserProfile updated = Database.getUserProfile(currentUser);
            return renderAdminProfilePage(currentUser, "Admin profile updated successfully.", null, updated);
        } catch (SQLException e) {
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase(Locale.ROOT).contains("unique")) {
                try {
                    Database.UserProfile currentProfile = Database.getUserProfile(currentUser);
                    Database.UserProfile draftProfile = new Database.UserProfile(
                        currentProfile != null ? currentProfile.id() : 0,
                        currentProfile != null ? currentProfile.username() : currentUser,
                        email,
                        phone,
                        fullName
                    );
                    return renderAdminProfilePage(currentUser, null, "That email is already associated with another account.", draftProfile);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return renderAdminProfilePage(currentUser, null, "Database error while updating the admin profile.", null);
        }
    }
    private static void serveStatic(PrintWriter out, Socket client, String path) {
        try {
            // prevent path traversal: only allow simple filenames under /static
            String name = path.substring("/static/".length());
            int slash = name.indexOf('/');
            if (slash >= 0) name = name.substring(0, slash);
            if (name.isBlank()) name = "1.png";
            File f = new File("static", name);
            if (!f.exists() || !f.isFile()) {
                String notFound = "Not Found";
                out.print("HTTP/1.1 404 Not Found\r\n");
                out.print("Content-Type: text/plain; charset=UTF-8\r\n");
                out.print("Content-Length: " + notFound.getBytes(StandardCharsets.UTF_8).length + "\r\n");
                out.print("Connection: close\r\n\r\n");
                out.print(notFound);
                out.flush();
                return;
            }
            byte[] bytes = Files.readAllBytes(f.toPath());
            String ctype = contentTypeFor(name);
            out.print("HTTP/1.1 200 OK\r\n");
            out.print("Content-Type: " + ctype + "\r\n");
            out.print("Content-Length: " + bytes.length + "\r\n");
            out.print("Cache-Control: public, max-age=86400\r\n");
            out.print("Connection: close\r\n\r\n");
            out.flush();
            client.getOutputStream().write(bytes);
            client.getOutputStream().flush();
        } catch (IOException e) {
            String msg = "Static file error";
            out.print("HTTP/1.1 500 Internal Server Error\r\n");
            out.print("Content-Type: text/plain; charset=UTF-8\r\n");
            out.print("Content-Length: " + msg.getBytes(StandardCharsets.UTF_8).length + "\r\n");
            out.print("Connection: close\r\n\r\n");
            out.print(msg);
            out.flush();
        }
    }

    private static void serveAvatar(PrintWriter out, Socket client, String query, Map<String, String> headers) {
        try {
            int avatarId = 1;
            String usernameQ = null;
            String idQ = null;
            if (query != null && !query.isEmpty()) {
                Map<String, String> q = parseFormEncoded(query);
                usernameQ = q.get("user");
                idQ = q.get("id");
            }
            if (usernameQ != null && !usernameQ.isBlank()) {
                try {
                    avatarId = Database.getAvatarId(usernameQ);
                } catch (SQLException ignore) { avatarId = 1; }
            } else if (idQ != null && !idQ.isBlank()) {
                try { avatarId = Integer.parseInt(idQ); } catch (NumberFormatException ignore) { avatarId = 1; }
            }
            // Fallback to cookie if user is missing or blank
            if ((usernameQ == null || usernameQ.isBlank()) && headers != null) {
                String cookieUser = getCookieValue(headers, COOKIE_NAME);
                if (cookieUser != null && !cookieUser.isBlank()) {
                    try {
                        avatarId = Database.getAvatarId(cookieUser);
                    } catch (SQLException ignore) { avatarId = 1; }
                }
            }
            if (avatarId < 1 || avatarId > 5) avatarId = 1;

            File f = new File("static", avatarId + ".png");
            if (!f.exists() || !f.isFile()) {
                f = new File("static", "1.png");
            }

            byte[] bytes = Files.readAllBytes(f.toPath());
            out.print("HTTP/1.1 200 OK\r\n");
            out.print("Content-Type: image/png\r\n");
            // No cache so changes show immediately
            out.print("Cache-Control: no-store, no-cache, must-revalidate, max-age=0\r\n");
            out.print("Pragma: no-cache\r\n");
            out.print("Content-Length: " + bytes.length + "\r\n");
            out.print("Connection: close\r\n\r\n");
            out.flush();
            client.getOutputStream().write(bytes);
            client.getOutputStream().flush();
        } catch (IOException e) {
            String msg = "Avatar load error";
            out.print("HTTP/1.1 500 Internal Server Error\r\n");
            out.print("Content-Type: text/plain; charset=UTF-8\r\n");
            out.print("Content-Length: " + msg.getBytes(StandardCharsets.UTF_8).length + "\r\n");
            out.print("Connection: close\r\n\r\n");
            out.print(msg);
            out.flush();
        }
    }

    private static String contentTypeFor(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private static String handleUpload(String body, String currentUser) {
        if (currentUser == null || currentUser.isBlank()) {
            return Login_Page.html("Please log in to upload scrolls.");
        }

        Map<String, String> form = parseFormEncoded(body);
        String title = form.getOrDefault("title", "").trim();
        String filename = form.getOrDefault("filename", "").trim();
        String fileB64 = form.get("file_b64");

        if (title.isEmpty()) {
            return errorPage("Upload failed", "Please provide a title for your scroll.");
        }
        if (filename.isEmpty() || fileB64 == null || fileB64.isEmpty()) {
            return errorPage("Upload failed", "Missing file data. Please select a PDF to upload.");
        }

        String lowerName = filename.toLowerCase(Locale.ROOT);
        if (!lowerName.endsWith(".pdf")) {
            return errorPage("Upload failed", "Only PDF files are accepted.");
        }

        byte[] fileBytes;
        try {
            fileBytes = Base64.getDecoder().decode(fileB64);
        } catch (IllegalArgumentException ex) {
            return errorPage("Upload failed", "Could not decode the uploaded file.");
        }

        if (fileBytes.length < 4 || !looksLikePdf(fileBytes)) {
            return errorPage("Upload failed", "The uploaded file is not a valid PDF.");
        }

        try {
            if (Database.scrollTitleExists(title)) {
                return errorPage("Upload failed", "A scroll with that title already exists. Please choose a unique name.");
            }

            Integer userId = Database.findUserIdByUsername(currentUser);
            if (userId == null) {
                return Login_Page.html("Please log in again to continue.");
            }

            File uploadsDir = new File("uploads");
            if (!uploadsDir.exists() && !uploadsDir.mkdirs()) {
                return errorPage("Upload failed", "The server could not create the uploads directory.");
            }

            int scrollId = Database.insertScroll(title, userId);
            String storedName = resolveStoredFilename(scrollId, title, uploadsDir);
            File destination = new File(uploadsDir, storedName);

            try (FileOutputStream fos = new FileOutputStream(destination)) {
                fos.write(fileBytes);
            } catch (IOException io) {
                try {
                    Database.deleteScroll(scrollId);
                } catch (SQLException ignored) {
                    // best effort to keep DB consistent
                }
                throw io;
            }

            return successPage("Upload successful",
                "Your scroll \"" + escapeHtml(title) + "\" has been uploaded as <code>" + escapeHtml(storedName) + "</code>.");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            return errorPage("Upload failed", "A server error occurred while saving your scroll.");
        }
    }

    private static Map<String, String> readHeaders(BufferedReader in) throws IOException {
        Map<String, String> headers = new HashMap<>();
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
                String value = line.substring(colon + 1).trim();
                headers.put(name, value);
            }
        }
        return headers;
    }

    private static int parseContentLength(Map<String, String> headers) {
        String length = headers.getOrDefault("content-length", "0");
        try {
            return Integer.parseInt(length);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String readBody(BufferedReader in, int contentLength) throws IOException {
        if (contentLength <= 0) {
            return "";
        }
        char[] buffer = new char[contentLength];
        int totalRead = 0;
        while (totalRead < contentLength) {
            int r = in.read(buffer, totalRead, contentLength - totalRead);
            if (r == -1) {
                break;
            }
            totalRead += r;
        }
        return new String(buffer, 0, totalRead);
    }

    private static void sendResponse(PrintWriter out, String body, List<String> extraHeaders) {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        out.println("HTTP/1.1 200 OK");
        out.println("Content-Type: text/html; charset=UTF-8");
        for (String header : extraHeaders) {
            out.println(header);
        }
        out.println("Content-Length: " + bytes.length);
        out.println("Connection: close");
        out.println();
        out.print(body);
        out.flush();
    }

    private static Map<String, String> parseFormEncoded(String data) {
        Map<String, String> result = new HashMap<>();
        if (data == null || data.isEmpty()) {
            return result;
        }
        String[] pairs = data.split("&");
        for (String pair : pairs) {
            if (pair.isEmpty()) {
                continue;
            }
            String[] kv = pair.split("=", 2);
            String key = urlDecode(kv[0]);
            String value = kv.length > 1 ? urlDecode(kv[1]) : "";
            result.put(key, value);
        }
        return result;
    }

    private static String urlDecode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    private static String buildSetCookieHeader(String username) {
        String encoded;
        try {
            encoded = URLEncoder.encode(username, "UTF-8");
        } catch (Exception e) {
            encoded = username;
        }
        return "Set-Cookie: " + COOKIE_NAME + "=" + encoded + "; Path=/; Max-Age=3600; HttpOnly; SameSite=Lax";
    }

    private static String buildClearCookieHeader() {
        return "Set-Cookie: " + COOKIE_NAME + "=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax";
    }

    private static String getCookieValue(Map<String, String> headers, String name) {
        String raw = headers.get("cookie");
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String[] parts = raw.split(";");
        for (String part : parts) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length == 2 && kv[0].trim().equals(name)) {
                return urlDecode(kv[1].trim());
            }
        }
        return null;
    }

    private static boolean looksLikePdf(byte[] data) {
        return data.length >= 4 &&
                data[0] == '%' &&
                data[1] == 'P' &&
                data[2] == 'D' &&
                data[3] == 'F';
    }

    private static String resolveStoredFilename(int scrollId, String title, File uploadsDir) {
        String base = sanitizeTitleForFilename(title);
        String candidate = base + ".pdf";
        File fileCandidate = new File(uploadsDir, candidate);
        if (fileCandidate.exists()) {
            candidate = scrollId + "_" + candidate;
        }
        return candidate;
    }

    private static String sanitizeTitleForFilename(String title) {
        String cleaned = title.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        cleaned = cleaned.replaceAll("_+", "_");
        if (cleaned.isEmpty()) {
            cleaned = "scroll";
        }
        return cleaned;
    }

    private static String escapeHtml(String value) {
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }

    private static Integer parseScrollId(String path, String suffix) {
    // path like /scroll/123/preview ; strip suffix and parse middle segment
    try {
        String trimmed = path.substring(0, path.length() - suffix.length());
        String[] parts = trimmed.split("/");
        String idPart = parts[parts.length - 1];
        return Integer.parseInt(idPart);
    } catch (Exception e) {
        return null;
    }
}

    private static byte[] loadScrollPdfBytes(int scrollId, String title) {
        Path p = findPdfPath(scrollId, title);
        if (p == null) return null;
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(p);
            // guard: very small files likely not valid pdf
            if (bytes.length < 32) return null;
            return bytes;
        } catch (Exception e) {
            return null;
        }
    }
    private static String nullTo(String s, String fallback) {
        return (s == null) ? fallback : s;
    }

    private static java.util.Map<String,String> parseQueryParams(String uri) {
        java.util.Map<String,String> map = new java.util.HashMap<>();
        int q = uri.indexOf('?');
        if (q == -1) return map;
        String query = uri.substring(q + 1);
        for (String part : query.split("&")) {
            int eq = part.indexOf('=');
            if (eq == -1) continue;
            String key = java.net.URLDecoder.decode(part.substring(0, eq), java.nio.charset.StandardCharsets.UTF_8);
            String val = java.net.URLDecoder.decode(part.substring(eq + 1), java.nio.charset.StandardCharsets.UTF_8);
            map.put(key, val);
        }
        return map;
    }

    private static Map<String, String> parseQueryMap(String query) {
        if (query == null || query.isEmpty()) return Collections.emptyMap();
        Map<String, String> map = new HashMap<>();
        for (String part : query.split("&")) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            final String key, val;
            if (eq < 0) {
                key = URLDecoder.decode(part, StandardCharsets.UTF_8);
                val = "";
            } else {
                key = URLDecoder.decode(part.substring(0, eq), StandardCharsets.UTF_8);
                val = URLDecoder.decode(part.substring(eq + 1), StandardCharsets.UTF_8);
            }
            map.put(key, val);
        }
        return map;
    }

    private static Path findPdfPath(int scrollId, String title) {
        try {
            java.nio.file.Path uploads = java.nio.file.Path.of("uploads");
            if (!java.nio.file.Files.isDirectory(uploads)) return null;

            String base = sanitizeTitleForFilename(title == null ? "" : title);

            // ✅ NEW: try id-only first (rename-proof)
            java.util.List<java.nio.file.Path> candidates = new java.util.ArrayList<>();
            candidates.add(uploads.resolve(scrollId + ".pdf"));              // <id>.pdf
            candidates.add(uploads.resolve(scrollId + "_" + base + ".pdf")); // <id>_<title>.pdf (your old pattern)
            candidates.add(uploads.resolve(base + ".pdf"));                  // <title>.pdf

            for (java.nio.file.Path c : candidates) {
                if (java.nio.file.Files.exists(c)) return c;
            }

            // Fallback 1: any file starting with "<id>_"
            try (java.nio.file.DirectoryStream<java.nio.file.Path> ds =
                        java.nio.file.Files.newDirectoryStream(uploads, scrollId + "_*.pdf")) {
                for (java.nio.file.Path p : ds) return p;
            }

            // Fallback 2: any file containing the id anywhere
            try (java.nio.file.DirectoryStream<java.nio.file.Path> ds =
                        java.nio.file.Files.newDirectoryStream(uploads, "*" + scrollId + "*.pdf")) {
                for (java.nio.file.Path p : ds) return p;
            }

            // Fallback 3: any file starting with sanitized title
            if (!base.isBlank()) {
                try (java.nio.file.DirectoryStream<java.nio.file.Path> ds =
                            java.nio.file.Files.newDirectoryStream(uploads, base + "*.pdf")) {
                    for (java.nio.file.Path p : ds) return p;
                }
            }

            // Last resort: if there's exactly one PDF in uploads, use it.
            java.nio.file.Path single = null;
            int count = 0;
            try (java.nio.file.DirectoryStream<java.nio.file.Path> ds =
                        java.nio.file.Files.newDirectoryStream(uploads, "*.pdf")) {
                for (java.nio.file.Path p : ds) {
                    single = p;
                    count++;
                    if (count > 1) break;
                }
            }
            return (count == 1) ? single : null;

        } catch (Exception e) {
            return null;
        }
    }


    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String successPage(String heading, String message) {
        return """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <title>Upload Result</title>
              <style>
                body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; padding: 2rem; background: #f6f8fb; }
                .card { max-width: 640px; margin: 4rem auto; background: white; border-radius: 16px; padding: 2rem;
                        box-shadow: 0 16px 40px rgba(0,0,0,0.08); text-align: center; }
                h2 { color: #1a7f37; margin-bottom: 1rem; }
                p { color: #444; font-size: 1rem; line-height: 1.5; }
                a { display: inline-block; margin-top: 1.5rem; padding: 0.8rem 1.4rem; background: #2b7be4; color: white;
                    border-radius: 10px; text-decoration: none; }
                a.secondary { background: #e2e8f0; color: #1a202c; margin-left: 0.5rem; }
              </style>
            </head>
            <body>
              <div class="card">
                <h2>%s</h2>
                <p>%s</p>
                <div>
                  <a href="/my-scrolls">Go to My Scrolls</a>
                  <a class="secondary" href="/upload">Upload another</a>
                </div>
              </div>
            </body>
            </html>
            """.formatted(escapeHtml(heading), message);
    }

    private static String errorPage(String heading, String message) {
        return """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <title>Upload Error</title>
              <style>
                body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; padding: 2rem; background: #fff5f5; }
                .card { max-width: 640px; margin: 4rem auto; background: white; border-radius: 16px; padding: 2rem;
                        box-shadow: 0 16px 40px rgba(0,0,0,0.1); text-align: center; border: 1px solid #feb2b2; }
                h2 { color: #c53030; margin-bottom: 1rem; }
                p { color: #4a5568; font-size: 1rem; line-height: 1.5; }
                a { display: inline-block; margin-top: 1.5rem; padding: 0.8rem 1.4rem; background: #c53030; color: white;
                    border-radius: 10px; text-decoration: none; }
              </style>
            </head>
            <body>
              <div class="card">
                <h2>%s</h2>
                <p>%s</p>
                <div>
                  <a href="/upload">Back to upload</a>
                </div>
              </div>
            </body>
            </html>
            """.formatted(escapeHtml(heading), escapeHtml(message));
    }

    private static String handleDeleteUser(String query, String currentUser) {
        if (!isAdminUser(currentUser)) {
            return Login_Page.html("Access denied: Only admin users can delete users.");
        }

        Map<String, String> params = parseFormEncoded(query);
        String userIdStr = params.get("id");

        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            return renderUserListPage(currentUser, "No user specified for deletion.", false);
        }

        final int userId;
        try {
            userId = Integer.parseInt(userIdStr.trim());
        } catch (NumberFormatException e) {
            return renderUserListPage(currentUser, "Invalid user identifier.", false);
        }

        Database.UserRole targetUser;
        try {
            targetUser = Database.findUserRoleById(userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return renderUserListPage(currentUser, "Unable to look up the selected user.", false);
        }

        if (targetUser == null) {
            return renderUserListPage(currentUser, "The selected user no longer exists.", false);
        }

        if (targetUser.username() != null && targetUser.username().equalsIgnoreCase(currentUser)) {
            return renderUserListPage(currentUser, "You cannot delete your own account.", false);
        }

        if (targetUser.userType() == 0) { // deleting an admin
            int adminCount;
            try {
                adminCount = Database.countAdmins();
            } catch (SQLException e) {
                e.printStackTrace();
                adminCount = 1;
            }
            if (adminCount <= 1) {
                return renderUserListPage(currentUser, "Cannot delete the last remaining admin.", false);
            }
        }

        try {
            boolean deleted = Admin_UserList.deleteUser(userId);
            if (deleted) {
                return redirectWithMessage("/admin-user-list",
                        "Deleted user " + targetUser.username() + ".", true);
            } else {
                return renderUserListPage(currentUser, "The user could not be deleted.", false);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return renderUserListPage(currentUser, "Failed to delete user due to a database error.", false);
        }
    }
}
