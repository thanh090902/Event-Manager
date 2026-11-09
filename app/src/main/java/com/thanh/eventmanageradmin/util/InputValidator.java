package com.thanh.eventmanageradmin.util;

/**
 * Format checks for the optional contact fields. Kept free of Android classes
 * so the rules can be checked with plain JUnit tests.
 */
public final class InputValidator {

    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";
    private static final String PHONE_CHARS_REGEX = "^\\+?[0-9 ()-]+$";
    private static final int PHONE_MIN_DIGITS = 7;
    private static final int PHONE_MAX_DIGITS = 15;

    private InputValidator() {
    }

    /**
     * Returns true if the text looks like an email address, e.g. name@example.com.
     */
    public static boolean isValidEmail(String text) {
        return text != null && text.matches(EMAIL_REGEX);
    }

    /**
     * Returns true if the text is a phone number of 7 to 15 digits. A leading +,
     * spaces, brackets and dashes are allowed.
     */
    public static boolean isValidPhone(String text) {
        if (text == null || !text.matches(PHONE_CHARS_REGEX)) {
            return false;
        }
        int digits = text.replaceAll("[^0-9]", "").length();
        return digits >= PHONE_MIN_DIGITS && digits <= PHONE_MAX_DIGITS;
    }
}
