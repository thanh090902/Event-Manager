package com.thanh.eventmanageradmin;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.thanh.eventmanageradmin.util.DateValidator;
import com.thanh.eventmanageradmin.util.InputValidator;

import org.junit.Test;

/**
 * Checks the date, email and phone validation rules.
 */
public class ValidatorTest {

    @Test
    public void acceptsRealDates() {
        assertTrue(DateValidator.isValidDate("20/10/2026"));
        assertTrue(DateValidator.isValidDate("29/02/2028"));
    }

    @Test
    public void rejectsBadDates() {
        assertFalse(DateValidator.isValidDate("31/02/2026"));
        assertFalse(DateValidator.isValidDate("29/02/2026"));
        assertFalse(DateValidator.isValidDate("2026-10-20"));
        assertFalse(DateValidator.isValidDate("1/1/2026"));
        assertFalse(DateValidator.isValidDate(""));
        assertFalse(DateValidator.isValidDate(null));
    }

    @Test
    public void acceptsValidEmails() {
        assertTrue(InputValidator.isValidEmail("name@example.com"));
        assertTrue(InputValidator.isValidEmail("first.last+tag@mail.gre.ac.uk"));
    }

    @Test
    public void rejectsBadEmails() {
        assertFalse(InputValidator.isValidEmail("name"));
        assertFalse(InputValidator.isValidEmail("name@"));
        assertFalse(InputValidator.isValidEmail("name@example"));
        assertFalse(InputValidator.isValidEmail("@example.com"));
        assertFalse(InputValidator.isValidEmail("na me@example.com"));
        assertFalse(InputValidator.isValidEmail(null));
    }

    @Test
    public void acceptsValidPhones() {
        assertTrue(InputValidator.isValidPhone("0912345678"));
        assertTrue(InputValidator.isValidPhone("+44 20 1234 5678"));
        assertTrue(InputValidator.isValidPhone("(020) 1234-5678"));
    }

    @Test
    public void rejectsBadPhones() {
        assertFalse(InputValidator.isValidPhone("123456"));
        assertFalse(InputValidator.isValidPhone("1234567890123456"));
        assertFalse(InputValidator.isValidPhone("12345abc"));
        assertFalse(InputValidator.isValidPhone("++441234567"));
        assertFalse(InputValidator.isValidPhone(null));
    }
}
