package com.taskflow.android.utils;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class ValidationUtilsTest {

    @Test
    public void isValidEmail_validEmail_returnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("test.email+tag@domain.co.uk"));
    }

    @Test
    public void isValidEmail_invalidEmail_returnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail("notanemail"));
        assertFalse(ValidationUtils.isValidEmail("missing@"));
        assertFalse(ValidationUtils.isValidEmail("@domain.com"));
    }

    @Test
    public void isValidPassword_validPassword_returnsTrue() {
        assertTrue(ValidationUtils.isValidPassword("Password1"));
        assertTrue(ValidationUtils.isValidPassword("MyP4ssWord!"));
    }

    @Test
    public void isValidPassword_invalidPassword_returnsFalse() {
        assertFalse(ValidationUtils.isValidPassword(null));
        assertFalse(ValidationUtils.isValidPassword(""));
        assertFalse(ValidationUtils.isValidPassword("short1A")); // < 8 chars
        assertFalse(ValidationUtils.isValidPassword("nouppercase1")); // no uppercase
        assertFalse(ValidationUtils.isValidPassword("NONUMBER")); // no digit
    }

    @Test
    public void isValidName_validName_returnsTrue() {
        assertTrue(ValidationUtils.isValidName("John"));
        assertTrue(ValidationUtils.isValidName("Jane Doe"));
    }

    @Test
    public void isValidName_invalidName_returnsFalse() {
        assertFalse(ValidationUtils.isValidName(null));
        assertFalse(ValidationUtils.isValidName(""));
        assertFalse(ValidationUtils.isValidName("   "));
    }
}
