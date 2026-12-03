package ua.edu.duit.passwordvault.password;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PinSecurityHelper {
    private static final String PREFS = "vault_auth";
    private static final String KEY_SALT = "pin_salt";
    private static final String KEY_HASH = "pin_hash";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    private PinSecurityHelper() {
    }

    public static boolean isConfigured(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return preferences.contains(KEY_SALT) && preferences.contains(KEY_HASH);
    }

    public static boolean isValidPin(String pin) {
        return pin != null && pin.matches("[0-9]{4,8}");
    }

    public static void setPin(Context context, String pin) throws GeneralSecurityException {
        if (!isValidPin(pin)) {
            throw new IllegalArgumentException("PIN має містити від 4 до 8 цифр.");
        }
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derive(pin.toCharArray(), salt);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
                .apply();
        Arrays.fill(hash, (byte) 0);
    }

    public static boolean verifyPin(Context context, String pin) throws GeneralSecurityException {
        if (!isValidPin(pin)) {
            return false;
        }
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String encodedSalt = preferences.getString(KEY_SALT, null);
        String encodedHash = preferences.getString(KEY_HASH, null);
        if (encodedSalt == null || encodedHash == null) {
            return false;
        }
        byte[] salt = Base64.decode(encodedSalt, Base64.NO_WRAP);
        byte[] expected = Base64.decode(encodedHash, Base64.NO_WRAP);
        byte[] actual = derive(pin.toCharArray(), salt);
        boolean matches = MessageDigest.isEqual(expected, actual);
        Arrays.fill(actual, (byte) 0);
        return matches;
    }

    private static byte[] derive(char[] pin, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(pin, salt, ITERATIONS, KEY_BITS);
        Arrays.fill(pin, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
