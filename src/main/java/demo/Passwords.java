package demo;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Passwords {
    private static final SecureRandom RANDOM = new SecureRandom();

    private static byte[] derive(String password, byte[] salt) {
        var spec = new PBEKeySpec(password.toCharArray(), salt, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    // Local practice accounts receive per-launch passwords. No fallback password is shared.
    static String practice(String username) {
        String value = System.getenv("DEMO_" + username.toUpperCase(java.util.Locale.ROOT));
        if (value != null && !value.isBlank()) return value;
        byte[] random = new byte[15];
        RANDOM.nextBytes(random);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }

    static String hash(String password) {
        if (password == null || password.length() < 10 || password.length() > 128)
            throw new IllegalArgumentException("Use a password with 10 to 128 characters.");
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        var encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + "." + encoder.encodeToString(derive(password, salt));
    }

    static boolean matches(String password, String stored) {
        if (password == null || password.length() > 128) return false;
        if (stored == null) {
            derive(password, new byte[16]);
            return false;
        }
        String[] parts = stored.split("\\.");
        var decoder = Base64.getDecoder();
        return MessageDigest.isEqual(decoder.decode(parts[1]), derive(password, decoder.decode(parts[0])));
    }
}
