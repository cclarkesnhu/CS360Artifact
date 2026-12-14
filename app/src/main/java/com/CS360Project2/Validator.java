package com.CS360Project2;

import java.util.regex.Pattern;

public final class Validator {

    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_ID_LENGTH = 20;
    public static final int MAX_TEXT_LENGTH = 100;

    private static final Pattern PRODUCT_ID = Pattern.compile("[A-Z0-9_-]{1," + MAX_ID_LENGTH + "}");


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

    /** Expects an id that has already been trimmed and uppercased. */
    public static boolean isValidProductId(String id) {
        return id != null && PRODUCT_ID.matcher(id).matches();
    }

    public static boolean isValidText(String text, int maxLength) {
        if (text == null) return false;
        String trimmed = text.trim();
        return !trimmed.isEmpty() && trimmed.length() <= maxLength;
    }
}