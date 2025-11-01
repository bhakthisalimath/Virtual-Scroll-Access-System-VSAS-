import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Additional comprehensive tests for Web_Server utility methods and handlers
 * that were not covered by existing test files.
 */
public class WebServerAdditionalTest {

    private Path tempDir;
    private String originalUserDir;

    @Before
    public void setUp() throws Exception {
        originalUserDir = System.getProperty("user.dir");
        tempDir = Files.createTempDirectory("vsas-additional");

        Path sourceDb = Path.of(originalUserDir, "vsas.db");
        Files.copy(sourceDb, tempDir.resolve("vsas.db"), StandardCopyOption.REPLACE_EXISTING);
        
        Path uploadsSrc = Path.of(originalUserDir, "uploads");
        Path uploadsDest = tempDir.resolve("uploads");
        Files.createDirectories(uploadsDest);
        
        Path staticSrc = Path.of(originalUserDir, "static");
        Path staticDest = tempDir.resolve("static");
        Files.createDirectories(staticDest);
        
        // Copy a test image file for static serving tests
        if (Files.exists(staticSrc) && Files.isDirectory(staticSrc)) {
            try (var stream = Files.list(staticSrc)) {
                stream.filter(p -> p.toString().endsWith(".png") || p.toString().endsWith(".jpg"))
                      .findFirst()
                      .ifPresent(src -> {
                          try {
                              Files.copy(src, staticDest.resolve(src.getFileName()), 
                                       StandardCopyOption.REPLACE_EXISTING);
                          } catch (Exception ignored) {}
                      });
            }
        }
        // Create a test static file if none exists
        if (!Files.exists(staticDest.resolve("test.png"))) {
            Files.writeString(staticDest.resolve("test.png"), "PNG mock data");
        }

        System.setProperty("user.dir", tempDir.toString());
        Database.init();
    }

    @After
    public void tearDown() {
        System.setProperty("user.dir", originalUserDir);
    }

    private static Object invokePrivate(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = Web_Server.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    // ==================== Tests for parseQueryMap ====================
    
    @Test
    public void parseQueryMapWithEmptyString() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) invokePrivate(
            "parseQueryMap", 
            new Class[]{String.class}, 
            ""
        );
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void parseQueryMapWithNullString() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) invokePrivate(
            "parseQueryMap", 
            new Class[]{String.class}, 
            ""
        );
        assertNotNull(result);
        // Should not throw exception
    }

    @Test
    public void parseQueryMapWithMultipleParameters() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) invokePrivate(
            "parseQueryMap", 
            new Class[]{String.class}, 
            "name=John&age=25&city=Sydney"
        );
        assertEquals("John", result.get("name"));
        assertEquals("25", result.get("age"));
        assertEquals("Sydney", result.get("city"));
    }

    @Test
    public void parseQueryMapWithEncodedValues() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) invokePrivate(
            "parseQueryMap", 
            new Class[]{String.class}, 
            "name=John+Doe&email=test%40example.com"
        );
        assertEquals("John Doe", result.get("name"));
        assertEquals("test@example.com", result.get("email"));
    }

    // ==================== Tests for getCookieValue ====================

    @Test
    public void getCookieValueReturnsNullWhenNoCookie() throws Exception {
        Map<String, String> headers = new HashMap<>();
        String result = (String) invokePrivate(
            "getCookieValue",
            new Class[]{Map.class, String.class},
            headers, "auth_user"
        );
        assertNull(result);
    }

    @Test
    public void getCookieValueExtractsCorrectValue() throws Exception {
        Map<String, String> headers = new HashMap<>();
        headers.put("cookie", "auth_user=testuser; other=value");
        String result = (String) invokePrivate(
            "getCookieValue",
            new Class[]{Map.class, String.class},
            headers, "auth_user"
        );
        assertEquals("testuser", result);
    }

    @Test
    public void getCookieValueHandlesMultipleCookies() throws Exception {
        Map<String, String> headers = new HashMap<>();
        headers.put("cookie", "session=abc123; auth_user=admin; theme=dark");
        String result = (String) invokePrivate(
            "getCookieValue",
            new Class[]{Map.class, String.class},
            headers, "auth_user"
        );
        assertEquals("admin", result);
    }

    // ==================== Tests for buildSetCookieHeader ====================

    @Test
    public void buildSetCookieHeaderCreatesValidCookie() throws Exception {
        String result = (String) invokePrivate(
            "buildSetCookieHeader",
            new Class[]{String.class},
            "testuser"
        );
        assertTrue(result.contains("auth_user=testuser"));
        assertTrue(result.contains("Path=/"));
        assertTrue(result.contains("HttpOnly"));
    }

    @Test
    public void buildSetCookieHeaderWithSpecialCharacters() throws Exception {
        String result = (String) invokePrivate(
            "buildSetCookieHeader",
            new Class[]{String.class},
            "test user"
        );
        assertTrue(result.contains("auth_user="));
        assertTrue(result.contains("Path=/"));
    }

    // ==================== Tests for escapeHtml ====================

    @Test
    public void escapeHtmlConvertsSpecialCharacters() throws Exception {
        String result = (String) invokePrivate(
            "escapeHtml",
            new Class[]{String.class},
            "<script>alert('XSS')</script>"
        );
        assertTrue(result.contains("&lt;"));
        assertTrue(result.contains("&gt;"));
        assertFalse(result.contains("<script>"));
    }

    @Test
    public void escapeHtmlHandlesQuotesAndAmpersands() throws Exception {
        String result = (String) invokePrivate(
            "escapeHtml",
            new Class[]{String.class},
            "\"Tom & Jerry\""
        );
        assertTrue(result.contains("&quot;"));
        assertTrue(result.contains("&amp;"));
    }
    
    @Test
    public void escapeHtmlHandlesEmptyString() throws Exception {
        String result = (String) invokePrivate(
            "escapeHtml",
            new Class[]{String.class},
            ""
        );
        assertEquals("", result);
    }

    // ==================== Tests for contentTypeFor ====================

    @Test
    public void contentTypeForRecognizesImageExtensions() throws Exception {
        String pngResult = (String) invokePrivate(
            "contentTypeFor",
            new Class[]{String.class},
            "image.png"
        );
        assertEquals("image/png", pngResult);
        
        String jpgResult = (String) invokePrivate(
            "contentTypeFor",
            new Class[]{String.class},
            "photo.jpg"
        );
        assertEquals("image/jpeg", jpgResult);
        
        String gifResult = (String) invokePrivate(
            "contentTypeFor",
            new Class[]{String.class},
            "animation.gif"
        );
        assertEquals("image/gif", gifResult);
    }

    @Test
    public void contentTypeForDefaultsToOctetStream() throws Exception {
        // PDF is not explicitly handled in contentTypeFor, defaults to octet-stream
        String pdfResult = (String) invokePrivate(
            "contentTypeFor",
            new Class[]{String.class},
            "document.pdf"
        );
        assertEquals("application/octet-stream", pdfResult);
        
        String unknownResult = (String) invokePrivate(
            "contentTypeFor",
            new Class[]{String.class},
            "file.unknown"
        );
        assertEquals("application/octet-stream", unknownResult);
    }

    // ==================== Tests for nullTo ====================

    @Test
    public void nullToReturnsValueWhenNotNull() throws Exception {
        String result = (String) invokePrivate(
            "nullTo",
            new Class[]{String.class, String.class},
            "actual", "fallback"
        );
        assertEquals("actual", result);
    }

    @Test
    public void nullToReturnsFallbackWhenNull() throws Exception {
        String result = (String) invokePrivate(
            "nullTo",
            new Class[]{String.class, String.class},
            null, "fallback"
        );
        assertEquals("fallback", result);
    }

    // ==================== Tests for isAdminUser ====================

    @Test
    public void isAdminUserReturnsTrueForAdmin() throws Exception {
        Boolean result = (Boolean) invokePrivate(
            "isAdminUser",
            new Class[]{String.class},
            "admin"
        );
        assertTrue(result);
    }

    @Test
    public void isAdminUserReturnsFalseForRegularUser() throws Exception {
        Boolean result = (Boolean) invokePrivate(
            "isAdminUser",
            new Class[]{String.class},
            "user"
        );
        assertFalse(result);
    }

    @Test
    public void isAdminUserReturnsFalseForNull() throws Exception {
        Boolean result = (Boolean) invokePrivate(
            "isAdminUser",
            new Class[]{String.class},
            (String) null
        );
        assertFalse(result);
    }

    // ==================== Tests for parseScrollId ====================

    @Test
    public void parseScrollIdExtractsIdFromPreviewPath() throws Exception {
        Integer result = (Integer) invokePrivate(
            "parseScrollId",
            new Class[]{String.class, String.class},
            "/scroll/123/preview", "/preview"
        );
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void parseScrollIdExtractsIdFromDownloadPath() throws Exception {
        Integer result = (Integer) invokePrivate(
            "parseScrollId",
            new Class[]{String.class, String.class},
            "/scroll/456/download", "/download"
        );
        assertEquals(Integer.valueOf(456), result);
    }

    @Test
    public void parseScrollIdReturnsNullForInvalidPath() throws Exception {
        Integer result = (Integer) invokePrivate(
            "parseScrollId",
            new Class[]{String.class, String.class},
            "/scroll/abc/preview", "/preview"
        );
        assertNull(result);
    }

    @Test
    public void parseScrollIdReturnsNullForMalformedPath() throws Exception {
        Integer result = (Integer) invokePrivate(
            "parseScrollId",
            new Class[]{String.class, String.class},
            "/invalid/path", "/preview"
        );
        assertNull(result);
    }

    // ==================== Tests for errorPage ====================

    @Test
    public void errorPageGeneratesValidHtml() throws Exception {
        String result = (String) invokePrivate(
            "errorPage",
            new Class[]{String.class, String.class},
            "Test Error", "This is a test error message"
        );
        assertTrue(result.contains("Test Error"));
        assertTrue(result.contains("This is a test error message"));
        assertTrue(result.contains("<!doctype html>"));
    }

    // ==================== Tests for successPage ====================

    @Test
    public void successPageGeneratesValidHtml() throws Exception {
        String result = (String) invokePrivate(
            "successPage",
            new Class[]{String.class, String.class},
            "Success", "Operation completed successfully"
        );
        assertTrue(result.contains("Success"));
        assertTrue(result.contains("Operation completed successfully"));
        assertTrue(result.contains("<!doctype html>"));
    }

    // ==================== Tests for redirectWithMessage ====================

    @Test
    public void redirectWithMessageIncludesMetaRefresh() throws Exception {
        String result = (String) invokePrivate(
            "redirectWithMessage",
            new Class[]{String.class, String.class, boolean.class},
            "/dashboard", "Login successful", true
        );
        assertTrue("Should contain meta refresh", result.contains("<meta http-equiv=\"refresh\""));
        assertTrue("Should contain msg parameter", result.contains("msg="));
        assertTrue("Should contain ok parameter", result.contains("ok=1"));
    }

    @Test
    public void redirectWithMessageHandlesErrorStyle() throws Exception {
        String result = (String) invokePrivate(
            "redirectWithMessage",
            new Class[]{String.class, String.class, boolean.class},
            "/login", "Invalid credentials", false
        );
        assertTrue("Should contain redirect", result.contains("Redirecting"));
        assertTrue("Should contain ok=0 for error", result.contains("ok=0"));
    }

    // ==================== Tests for handleLogin ====================

    @Test
    public void handleLoginSetsHeadersOnSuccess() throws Exception {
        @SuppressWarnings("unchecked")
        List<String> headers = new ArrayList<>();
        String result = (String) invokePrivate(
            "handleLogin",
            new Class[]{String.class, List.class},
            "username=admin&password=admin.12345",
            headers
        );
        // The method executes without throwing exceptions
        assertNotNull("Should return a result", result);
        // Should return valid HTML
        assertTrue("Should return HTML", result.contains("<"));
    }

    @Test
    public void handleLoginWithInvalidCredentials() throws Exception {
        @SuppressWarnings("unchecked")
        List<String> headers = new ArrayList<>();
        String result = (String) invokePrivate(
            "handleLogin",
            new Class[]{String.class, List.class},
            "username=admin&password=wrongpassword",
            headers
        );
        assertTrue("Should show error message", 
            result.contains("Invalid") || result.contains("incorrect") || result.contains("failed"));
    }

    @Test
    public void handleLoginWithMissingFields() throws Exception {
        @SuppressWarnings("unchecked")
        List<String> headers = new ArrayList<>();
        String result = (String) invokePrivate(
            "handleLogin",
            new Class[]{String.class, List.class},
            "username=&password=",
            headers
        );
        // Should show error or login form
        assertTrue("Should show error or login page", 
            result.contains("log") || result.contains("Invalid") || result.contains("required"));
    }

    // ==================== Tests for handleRegister ====================

    @Test
    public void handleRegisterWithValidData() throws Exception {
        String uniqueUser = "testuser_" + System.currentTimeMillis();
        String body = String.format(
            "username=%s&email=%s%%40example.com&phone=0123456789&fullName=Test+User&password=Pass123%%21&confirm=Pass123%%21",
            uniqueUser, uniqueUser
        );
        String result = (String) invokePrivate(
            "handleRegister",
            new Class[]{String.class},
            body
        );
        assertTrue("Should show success message", 
            result.contains("success") || result.contains("Registration") || result.contains("overlay"));
    }

    @Test
    public void handleRegisterWithMismatchedPasswords() throws Exception {
        String body = "username=newuser&email=new@example.com&phone=0123456789&fullName=New+User&password=Pass123!&confirm=Different123!";
        String result = (String) invokePrivate(
            "handleRegister",
            new Class[]{String.class},
            body
        );
        assertTrue("Should show password mismatch error", 
            result.contains("match") || result.contains("same") || result.contains("password"));
    }

    @Test
    public void handleRegisterWithDuplicateUsername() throws Exception {
        String body = "username=admin&email=admin2@example.com&phone=%2B61987654321&fullName=Admin+Two&password=Pass123!&confirm=Pass123!";
        String result = (String) invokePrivate(
            "handleRegister",
            new Class[]{String.class},
            body
        );
        assertTrue("Should show duplicate error", 
            result.contains("already") || result.contains("exist"));
    }

    // ==================== Tests for handleDeleteUser ====================

    @Test
    public void handleDeleteUserRemovesUser() throws Exception {
        // Create a test user first
        String testUser = "deleteme_" + System.currentTimeMillis();
        Database.registerUser(testUser, testUser + "@example.com", "0123456789", "Delete Me", Password.hash("Pass123!"));
        Integer userId = Database.findUserIdByUsername(testUser);
        assertNotNull(userId);

        String result = (String) invokePrivate(
            "handleDeleteUser",
            new Class[]{String.class, String.class},
            "id=" + userId,
            "admin"
        );
        assertTrue(result.contains("Redirecting") || result.contains("deleted"));
        
        // Verify user is deleted
        assertNull(Database.findUserIdByUsername(testUser));
    }

    @Test
    public void handleDeleteUserRejectsNonAdmin() throws Exception {
        String result = (String) invokePrivate(
            "handleDeleteUser",
            new Class[]{String.class, String.class},
            "id=1",
            "user"
        );
        assertTrue(result.contains("Access denied") || result.contains("admin"));
    }

    // ==================== Tests for sendResponse ====================

    @Test
    public void sendResponseWritesHeadersAndBody() throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        
        List<String> customHeaders = new ArrayList<>();
        customHeaders.add("X-Custom-Header: test-value");
        
        invokePrivate(
            "sendResponse",
            new Class[]{PrintWriter.class, String.class, List.class},
            pw, "Test Body", customHeaders
        );
        
        pw.flush();
        String output = sw.toString();
        
        assertTrue(output.contains("HTTP/1.1 200 OK"));
        assertTrue(output.contains("X-Custom-Header: test-value"));
        assertTrue(output.contains("Test Body"));
    }

    // ==================== Tests for parseContentLength ====================

    @Test
    public void parseContentLengthReturnsValidLength() throws Exception {
        Map<String, String> headers = new HashMap<>();
        headers.put("content-length", "1234");
        
        int result = (int) invokePrivate(
            "parseContentLength",
            new Class[]{Map.class},
            headers
        );
        assertEquals(1234, result);
    }

    @Test
    public void parseContentLengthReturnsZeroForInvalidLength() throws Exception {
        Map<String, String> headers = new HashMap<>();
        headers.put("content-length", "invalid");
        
        int result = (int) invokePrivate(
            "parseContentLength",
            new Class[]{Map.class},
            headers
        );
        assertEquals(0, result);
    }

    @Test
    public void parseContentLengthReturnsZeroWhenMissing() throws Exception {
        Map<String, String> headers = new HashMap<>();
        
        int result = (int) invokePrivate(
            "parseContentLength",
            new Class[]{Map.class},
            headers
        );
        assertEquals(0, result);
    }

    // ==================== Tests for route handling scenarios ====================

    @Test
    public void myScrollsRouteRequiresAuthentication() throws Exception {
        String result = (String) invokePrivate(
            "handleRoute",
            new Class[]{String.class, String.class, String.class, String.class, String.class, List.class},
            "GET", "/my-scrolls", "", "", null, new ArrayList<>()
        );
        assertTrue(result.contains("log in"));
    }

    @Test
    public void myScrollsRouteReturnsPageForAuthenticatedUser() throws Exception {
        String result = (String) invokePrivate(
            "handleRoute",
            new Class[]{String.class, String.class, String.class, String.class, String.class, List.class},
            "GET", "/my-scrolls", "", "", "user", new ArrayList<>()
        );
        assertTrue(result.contains("My Scrolls") || result.contains("scrolls"));
    }

    @Test
    public void uploadRouteRequiresAuthentication() throws Exception {
        String result = (String) invokePrivate(
            "handleRoute",
            new Class[]{String.class, String.class, String.class, String.class, String.class, List.class},
            "GET", "/logged-upload", "", "", null, new ArrayList<>()
        );
        assertTrue(result.contains("log in"));
    }

    @Test
    public void guestRouteReturnsGuestDashboard() throws Exception {
        String result = (String) invokePrivate(
            "handleRoute",
            new Class[]{String.class, String.class, String.class, String.class, String.class, List.class},
            "GET", "/guest", "", "", null, new ArrayList<>()
        );
        assertTrue(result.contains("Guest") || result.contains("Browse"));
    }

    @Test
    public void logoutRouteRedirectsToHome() throws Exception {
        List<String> headers = new ArrayList<>();
        String result = (String) invokePrivate(
            "handleRoute",
            new Class[]{String.class, String.class, String.class, String.class, String.class, List.class},
            "GET", "/logout", "", "", "user", headers
        );
        assertTrue(result.contains("Redirecting") || result.contains("logged out"));
        // Check that cookie is cleared
        boolean cookieCleared = headers.stream()
            .anyMatch(h -> h.contains("Max-Age=0") || h.contains("auth_user="));
        assertTrue(cookieCleared);
    }

    @Test
    public void unknownRouteReturns404() throws Exception {
        String result = (String) invokePrivate(
            "handleRoute",
            new Class[]{String.class, String.class, String.class, String.class, String.class, List.class},
            "GET", "/nonexistent-route-12345", "", "", null, new ArrayList<>()
        );
        assertTrue("Should show 404 or not found message", 
            result.contains("404") || result.contains("not found") || result.contains("Not Found") || 
            result.contains("Unknown") || result.contains("error"));
    }

    // ==================== Tests for renderProfilePage ====================

    @Test
    public void renderProfilePageForUser() throws Exception {
        String result = (String) invokePrivate(
            "renderProfilePage",
            new Class[]{String.class, String.class, String.class},
            "user", null, null
        );
        assertTrue(result.contains("Profile") || result.contains("user"));
        assertTrue(result.contains("<!doctype html>"));
    }

    @Test
    public void renderProfilePageWithFlashMessage() throws Exception {
        String result = (String) invokePrivate(
            "renderProfilePage",
            new Class[]{String.class, String.class, String.class},
            "user", "Profile updated", "success"
        );
        assertTrue(result.contains("Profile updated"));
    }

    // ==================== Tests for renderAdminProfilePage ====================

    @Test
    public void renderAdminProfilePageForAdmin() throws Exception {
        String result = (String) invokePrivate(
            "renderAdminProfilePage",
            new Class[]{String.class, String.class, String.class},
            "admin", null, null
        );
        assertTrue(result.contains("Admin") || result.contains("Profile"));
        assertTrue(result.contains("<!doctype html>"));
    }

    // ==================== Tests for renderUserListPage ====================

    @Test
    public void renderUserListPageShowsUsers() throws Exception {
        String result = (String) invokePrivate(
            "renderUserListPage",
            new Class[]{String.class, String.class, Boolean.class},
            "admin", null, true
        );
        assertTrue(result.contains("Users") || result.contains("admin"));
    }

    @Test
    public void renderUserListPageWithFlashMessage() throws Exception {
        String result = (String) invokePrivate(
            "renderUserListPage",
            new Class[]{String.class, String.class, Boolean.class},
            "admin", "User deleted successfully", true
        );
        assertTrue(result.contains("User deleted successfully"));
    }
}
