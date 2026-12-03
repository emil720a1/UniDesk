package ua.edu.duit.passwordvault.password;

import java.security.SecureRandom;

public final class PasswordGenerator {
    private static final String LOWER = "abcdefghijkmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "!@#$%&*+-_=.?";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordGenerator() {
    }

    public static String generate(int length) {
        if (length < 12 || length > 64) {
            throw new IllegalArgumentException("Довжина пароля має бути від 12 до 64 символів.");
        }
        String all = LOWER + UPPER + DIGITS + SYMBOLS;
        char[] result = new char[length];
        result[0] = pick(LOWER);
        result[1] = pick(UPPER);
        result[2] = pick(DIGITS);
        result[3] = pick(SYMBOLS);
        for (int i = 4; i < length; i++) {
            result[i] = pick(all);
        }
        for (int i = result.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char current = result[i];
            result[i] = result[j];
            result[j] = current;
        }
        return new String(result);
    }

    private static char pick(String characters) {
        return characters.charAt(RANDOM.nextInt(characters.length()));
    }
}
