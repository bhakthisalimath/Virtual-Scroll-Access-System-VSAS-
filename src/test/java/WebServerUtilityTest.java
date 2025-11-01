import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class WebServerUtilityTest {

    private static Object invoke(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = Web_Server.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void sanitizeTitleProducesSafeNames() throws Exception {
        String sanitized = (String) invoke("sanitizeTitleForFilename", new Class[]{String.class}, "Hello World!* PDF");
        assertEquals("Hello_World_PDF", sanitized);
    }

    @Test
    public void resolveStoredFilenameAddsIdWhenCollision() throws Exception {
        Path tempDir = Files.createTempDirectory("uploads");
        File uploads = tempDir.toFile();
        Files.writeString(tempDir.resolve("sample.pdf"), "data");

        String name1 = (String) invoke("resolveStoredFilename", new Class[]{int.class, String.class, File.class}, 5, "sample", uploads);
        assertEquals("5_sample.pdf", name1);

        String name2 = (String) invoke("resolveStoredFilename", new Class[]{int.class, String.class, File.class}, 6, "unique", uploads);
        assertEquals("unique.pdf", name2);
    }

    @Test
    public void parsePositiveIntHandlesDefaults() throws Exception {
        int value = (int) invoke("parsePositiveInt", new Class[]{String.class, int.class}, "12", 3);
        assertEquals(12, value);

        int fallback = (int) invoke("parsePositiveInt", new Class[]{String.class, int.class}, "-7", 9);
        assertEquals(9, fallback);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void parseQueryMapDecodesValues() throws Exception {
        Map<String, String> map = (Map<String, String>) invoke("parseQueryMap", new Class[]{String.class}, "a=1&b=c%20d");
        assertEquals("1", map.get("a"));
        assertEquals("c d", map.get("b"));
    }

    @Test
    public void normalizeSortModeDefaultsUnknownValues() throws Exception {
        String sort1 = (String) invoke("normalizeSortMode", new Class[]{String.class}, "downloads-desc");
        assertEquals("downloads-desc", sort1);

        String fallback = (String) invoke("normalizeSortMode", new Class[]{String.class}, "unknown");
        assertEquals("date-desc", fallback);
    }

    @Test
    public void looksLikePdfRecognizesHeader() throws Exception {
        byte[] pdf = new byte[]{'%', 'P', 'D', 'F', 0x10};
        boolean result = (boolean) invoke("looksLikePdf", new Class[]{byte[].class}, (Object) pdf);
        assertTrue(result);

        byte[] other = new byte[]{'P', 'D', 'F'};
        boolean nonPdf = (boolean) invoke("looksLikePdf", new Class[]{byte[].class}, (Object) other);
        assertFalse(nonPdf);
    }
}
