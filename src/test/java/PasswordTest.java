import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordTest {

    @Test
    public void hashAndCheckRoundTripSucceeds() {
        String raw = "Secur3Pass!";
        String hash = Password.hash(raw);

        assertNotNull("Hash should not be null", hash);
        assertNotEquals("Hash should not equal raw password", raw, hash);
        assertTrue("Password.check should return true for matching password", Password.check(raw, hash));
    }

    @Test
    public void hashAndCheckRejectsDifferentPassword() {
        String hash = Password.hash("correct-horse");

        assertFalse("Password.check should fail for different password", Password.check("battery-staple", hash));
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkThrowsForInvalidHashFormat() {
        Password.check("any", "not_a_bcrypt_hash");
    }
}
