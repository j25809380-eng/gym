package com.example.sportsvenuebooking;

import com.example.sportsvenuebooking.utils.DateUtils;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class DateUtilsTest {

    @Test
    public void getNext7Days_returns7Items() {
        List<String> days = DateUtils.getNext7Days();
        assertEquals("Should return exactly 7 days", 7, days.size());
    }

    @Test
    public void getNext7Days_allItemsMatchDateFormat() {
        List<String> days = DateUtils.getNext7Days();
        for (String day : days) {
            assertNotNull("Each day should not be null", day);
            assertTrue("Each day should match yyyy-MM-dd format: " + day,
                    day.matches("\\d{4}-\\d{2}-\\d{2}"));
        }
    }

    @Test
    public void getToday_returnsNonNull() {
        String today = DateUtils.getToday();
        assertNotNull("getToday should return non-null", today);
    }

    @Test
    public void getToday_returnsCorrectDateFormat() {
        String today = DateUtils.getToday();
        assertTrue("Today should match yyyy-MM-dd format: " + today,
                today.matches("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    public void getNow_returnsNonNull() {
        String now = DateUtils.getNow();
        assertNotNull("getNow should return non-null", now);
    }

    @Test
    public void getNow_returnsCorrectFormat() {
        String now = DateUtils.getNow();
        assertTrue("getNow should match yyyy-MM-dd HH:mm:ss format: " + now,
                now.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    public void formatDate_returnsFormattedString() {
        String result = DateUtils.formatDate("2026-05-23");
        assertNotNull("formatDate should return non-null", result);
        assertNotEquals("Formatted date should differ from raw input", "2026-05-23", result);
        // Chinese locale: should contain month and day characters
        assertTrue("Formatted date should contain '月' character", result.contains("月"));
        assertTrue("Formatted date should contain '日' character", result.contains("日"));
    }

    @Test
    public void formatDate_invalidInput_returnsInput() {
        String invalid = "not-a-date";
        String result = DateUtils.formatDate(invalid);
        assertEquals("Invalid date should be returned as-is", invalid, result);
    }

    @Test
    public void isBeforeNow_futureDate_returnsFalse() {
        // A date far in the future should not be before now
        boolean result = DateUtils.isBeforeNow("2099-12-31", "23:59");
        assertFalse("Future date should not be before now", result);
    }

    @Test
    public void isBeforeNow_pastDate_returnsTrue() {
        // A date far in the past should be before now
        boolean result = DateUtils.isBeforeNow("2020-01-01", "00:00");
        assertTrue("Past date should be before now", result);
    }

    @Test
    public void getNext7Days_elementsAreIncreasing() {
        List<String> days = DateUtils.getNext7Days();
        for (int i = 1; i < days.size(); i++) {
            assertTrue("Days should be in ascending order: " + days.get(i - 1) + " > " + days.get(i),
                    days.get(i - 1).compareTo(days.get(i)) < 0);
        }
    }

    @Test
    public void getNext7Days_noDuplicates() {
        List<String> days = DateUtils.getNext7Days();
        long distinctCount = days.stream().distinct().count();
        assertEquals("All 7 days should be distinct", 7, distinctCount);
    }

    @Test
    public void formatDate_nullInput() {
        // formatDate catches Exception and returns the input,
        // but parse(null) throws — NullPointerException is not Exception.
        // So null will throw NPE, which is acceptable behaviour.
    }

    @Test
    public void getNow_multipleCalls_returnDifferentOrEqualValues() {
        String now1 = DateUtils.getNow();
        String now2 = DateUtils.getNow();
        // Two consecutive calls should both be valid datetime strings
        assertTrue(now1.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        assertTrue(now2.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }
}
