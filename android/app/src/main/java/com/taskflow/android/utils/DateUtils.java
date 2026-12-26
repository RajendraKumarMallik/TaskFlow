package com.taskflow.android.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateUtils {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static final SimpleDateFormat TIME_FORMAT =
            new SimpleDateFormat("HH:mm", Locale.getDefault());
    private static final SimpleDateFormat DISPLAY_DATE_FORMAT =
            new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private static final SimpleDateFormat DISPLAY_TIME_FORMAT =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private static final SimpleDateFormat FULL_FORMAT =
            new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
    private static final SimpleDateFormat DAY_MONTH_FORMAT =
            new SimpleDateFormat("EEE, MMM dd", Locale.getDefault());

    private DateUtils() {
        // Utility class
    }

    public static String formatDate(Date date) {
        if (date == null) return "";
        return DISPLAY_DATE_FORMAT.format(date);
    }

    public static String formatTime(Date date) {
        if (date == null) return "";
        return DISPLAY_TIME_FORMAT.format(date);
    }

    public static String formatDateTime(Date date) {
        if (date == null) return "";
        return FULL_FORMAT.format(date);
    }

    public static String formatDayMonth(Date date) {
        if (date == null) return "";
        return DAY_MONTH_FORMAT.format(date);
    }

    public static String formatDateForApi(Date date) {
        if (date == null) return null;
        return DATE_FORMAT.format(date);
    }

    public static String formatTimeForApi(Date date) {
        if (date == null) return null;
        return TIME_FORMAT.format(date);
    }

    public static String getRelativeTime(Date date) {
        if (date == null) return "";

        long now = System.currentTimeMillis();
        long time = date.getTime();
        long diff = now - time;

        if (diff < 0) {
            // Future date
            long absDiff = Math.abs(diff);
            if (absDiff < TimeUnit.HOURS.toMillis(1)) {
                long minutes = TimeUnit.MILLISECONDS.toMinutes(absDiff);
                return "in " + minutes + (minutes == 1 ? " minute" : " minutes");
            } else if (absDiff < TimeUnit.DAYS.toMillis(1)) {
                long hours = TimeUnit.MILLISECONDS.toHours(absDiff);
                return "in " + hours + (hours == 1 ? " hour" : " hours");
            } else if (absDiff < TimeUnit.DAYS.toMillis(2)) {
                return "Tomorrow";
            } else if (absDiff < TimeUnit.DAYS.toMillis(7)) {
                long days = TimeUnit.MILLISECONDS.toDays(absDiff);
                return "in " + days + " days";
            } else {
                return formatDate(date);
            }
        } else {
            // Past date
            if (diff < TimeUnit.MINUTES.toMillis(1)) {
                return "Just now";
            } else if (diff < TimeUnit.HOURS.toMillis(1)) {
                long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
                return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
            } else if (diff < TimeUnit.DAYS.toMillis(1)) {
                long hours = TimeUnit.MILLISECONDS.toHours(diff);
                return hours + (hours == 1 ? " hour ago" : " hours ago");
            } else if (diff < TimeUnit.DAYS.toMillis(2)) {
                return "Yesterday";
            } else if (diff < TimeUnit.DAYS.toMillis(7)) {
                long days = TimeUnit.MILLISECONDS.toDays(diff);
                return days + " days ago";
            } else {
                return formatDate(date);
            }
        }
    }

    public static String getGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour >= 5 && hour < 12) {
            return "Good Morning";
        } else if (hour >= 12 && hour < 17) {
            return "Good Afternoon";
        } else if (hour >= 17 && hour < 21) {
            return "Good Evening";
        } else {
            return "Good Night";
        }
    }

    public static String getTodayDateFormatted() {
        return DAY_MONTH_FORMAT.format(new Date());
    }

    public static boolean isToday(Date date) {
        if (date == null) return false;
        Calendar today = Calendar.getInstance();
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return today.get(Calendar.YEAR) == cal.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR);
    }

    public static boolean isOverdue(Date dueDate) {
        if (dueDate == null) return false;
        return dueDate.before(new Date());
    }

    public static boolean isOverdue(String dueDateStr) {
        if (dueDateStr == null || dueDateStr.isEmpty()) return false;
        try {
            Date dueDate = DATE_FORMAT.parse(dueDateStr);
            return dueDate != null && dueDate.before(getStartOfDay(new Date()));
        } catch (Exception e) {
            return false;
        }
    }

    public static Date getStartOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static Date getEndOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    public static String getTodayDateString() {
        return DATE_FORMAT.format(new Date());
    }

    /**
     * Formats "yyyy-MM-dd" to a user-friendly display like "Tuesday, Nov 25".
     */
    public static String formatDisplayDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "";
        try {
            Date date = DATE_FORMAT.parse(dateStr);
            if (date == null) return dateStr;
            SimpleDateFormat displayFmt = new SimpleDateFormat("EEEE, MMM dd", Locale.getDefault());
            return displayFmt.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }
}
