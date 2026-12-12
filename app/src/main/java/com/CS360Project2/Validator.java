package com.CS360Project2;

public final class Validator {

    public static final int MIN_PASSWORD_LENGTH = 8;

    private Validator() {}

    /** Returns the quantity, or null if the text isn't a non-negative whole number that fits in an int. */
    public static Integer parseQuantity(String raw) {
        if (raw == null) return null;
        String text = raw.trim();
        if (text.isEmpty()) return null;
        try {
            int value = Integer.parseInt(text);
            return value >= 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }
}