import org.mindrot.jbcrypt.BCrypt;

public class Password {
    public static String hash(String raw) {
        return BCrypt.hashpw(raw, BCrypt.gensalt(12)); 
    }

    public static boolean check(String raw, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("$2a$")) {
            throw new IllegalArgumentException("Invalid hash format");
        }
        return BCrypt.checkpw(raw, storedHash);
    }
}