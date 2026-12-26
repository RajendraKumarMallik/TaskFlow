package com.taskflow.android.utils;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilsTest {

    @Test
    public void getGreeting_returnsNonNull() {
        String greeting = DateUtils.getGreeting();
        assertNotNull(greeting);
        assertTrue(greeting.startsWith("Good"));
    }

    @Test
    public void getTodayDateFormatted_returnsNonEmpty() {
        String today = DateUtils.getTodayDateFormatted();
        assertNotNull(today);
        assertFalse(today.isEmpty());
    }

    @Test
    public void getTodayDateString_returnsCorrectFormat() {
        String today = DateUtils.getTodayDateString();
        assertNotNull(today);
        // Should match yyyy-MM-dd
        assertTrue(today.matches("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    public void isToday_withToday_returnsTrue() {
        assertTrue(DateUtils.isToday(new Date()));
    }

    @Test
    public void isToday_withNull_returnsFalse() {
        assertFalse(DateUtils.isToday(null));
    }

    @Test
    public void isOverdue_pastDate_returnsTrue() {
        assertTrue(DateUtils.isOverdue("2020-01-01"));
    }

    @Test
    public void isOverdue_futureDate_returnsFalse() {
        assertFalse(DateUtils.isOverdue("2099-12-31"));
    }

    @Test
    public void isOverdue_null_returnsFalse() {
        assertFalse(DateUtils.isOverdue((String) null));
        assertFalse(DateUtils.isOverdue(""));
    }

    @Test
    public void formatDate_null_returnsEmptyString() {
        assertEquals("", DateUtils.formatDate(null));
    }

    @Test
    public void formatDate_validDate_returnsFormattedString() {
        Date date = new Date();
        String formatted = DateUtils.formatDate(date);
        assertNotNull(formatted);
        assertFalse(formatted.isEmpty());
    }

    @Test
    public void formatDisplayDate_validDate_returnsReadable() {
        String result = DateUtils.formatDisplayDate("2026-11-25");
        assertNotNull(result);
        assertFalse(result.isEmpty());
        // Should contain a day name
        assertTrue(result.contains(","));
    }

    @Test
    public void formatDisplayDate_null_returnsEmpty() {
        assertEquals("", DateUtils.formatDisplayDate(null));
        assertEquals("", DateUtils.formatDisplayDate(""));
    }

    @Test
    public void getRelativeTime_null_returnsEmpty() {
        assertEquals("", DateUtils.getRelativeTime(null));
    }

    @Test
    public void getStartOfDay_setsTimeTo0000() {
        Date date = new Date();
        Date startOfDay = DateUtils.getStartOfDay(date);
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(startOfDay);
        assertEquals(0, cal.get(java.util.Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(java.util.Calendar.MINUTE));
        assertEquals(0, cal.get(java.util.Calendar.SECOND));
    }

    @Test
    public void getEndOfDay_setsTimeTo2359() {
        Date date = new Date();
        Date endOfDay = DateUtils.getEndOfDay(date);
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(endOfDay);
        assertEquals(23, cal.get(java.util.Calendar.HOUR_OF_DAY));
        assertEquals(59, cal.get(java.util.Calendar.MINUTE));
        assertEquals(59, cal.get(java.util.Calendar.SECOND));
    }
}
