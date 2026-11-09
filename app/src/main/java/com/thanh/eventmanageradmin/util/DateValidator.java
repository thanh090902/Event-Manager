package com.thanh.eventmanageradmin.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Helper for checking that a date string is a real date in DD/MM/YYYY format.
 */
public final class DateValidator {

    /** Date pattern used everywhere in the app. */
    public static final String DATE_PATTERN = "dd/MM/yyyy";

    private DateValidator() {
    }

    /**
     * Returns true if the text matches DD/MM/YYYY exactly and is a real calendar date.
     * The regex enforces the digit layout; strict (non-lenient) parsing rejects
     * impossible dates such as 31/02/2026.
     *
     * @param text the date text to check
     */
    public static boolean isValidDate(String text) {
        if (text == null || !text.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.UK);
        format.setLenient(false);
        try {
            format.parse(text);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}
