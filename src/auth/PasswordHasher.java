package auth;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Creates and verifies password records. Callers should clear their password arrays after use. */
public final class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final String RECORD_PREFIX = "pbkdf2-sha256$" + ITERATIONS + "$";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern RECORD_FORMAT = Pattern.compile(Pattern.quote(RECORD_PREFIX)
            + "[0-9a-fA-F]{" + SALT_BYTES * 2 + "}\\$[0-9a-fA-F]{" + HASH_BYTES * 2 + "}");

    private PasswordHasher() {
    }

    /** Returns a record containing the algorithm, iteration count, random salt, and derived hash. */
    public static String hash(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password must not be empty.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt);
        try {
            return RECORD_PREFIX + toHex(salt) + "$" + toHex(derived);
        } finally {
            Arrays.fill(derived, (byte) 0);
        }
    }

    /** Returns false for a wrong password or an invalid or unsupported record. */
    public static boolean verify(char[] password, String record) {
        if (password == null || password.length == 0 || !isEncodedRecord(record)) {
            return false;
        }

        int saltStart = RECORD_PREFIX.length();
        int separator = saltStart + SALT_BYTES * 2;
        int hashStart = separator + 1;
        byte[] salt = fromHex(record, saltStart, separator);
        byte[] expected = fromHex(record, hashStart, record.length());

        try {
            byte[] actual = derive(password, salt);
            try {
                return MessageDigest.isEqual(expected, actual);
            } finally {
                Arrays.fill(actual, (byte) 0);
            }
        } finally {
            Arrays.fill(expected, (byte) 0);
        }
    }

    static boolean isEncodedRecord(String record) {
        return record != null && RECORD_FORMAT.matcher(record).matches();
    }

    private static byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BYTES * Byte.SIZE);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is unavailable.", e);
        } finally {
            spec.clearPassword();
        }
    }

    // Small hex helpers instead of java.util.HexFormat, which older Android versions do not have.
    private static String toHex(byte[] bytes) {
        StringBuilder text = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            text.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return text.toString();
    }

    private static byte[] fromHex(String text, int start, int end) {
        byte[] bytes = new byte[(end - start) / 2];
        for (int i = 0; i < bytes.length; i++) {
            int high = Character.digit(text.charAt(start + 2 * i), 16);
            int low = Character.digit(text.charAt(start + 2 * i + 1), 16);
            bytes[i] = (byte) ((high << 4) | low);
        }
        return bytes;
    }
}
