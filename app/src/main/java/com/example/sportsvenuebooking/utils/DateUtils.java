package com.example.sportsvenuebooking.utils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DateUtils {
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
    private static final SimpleDateFormat DATETIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);

    public static List<String> getNext7Days() {
        List<String> days = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 7; i++) {
            days.add(DATE_FMT.format(cal.getTime()));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return days;
    }

    public static String getToday() {
        return DATE_FMT.format(new Date());
    }

    public static String getNow() {
        return DATETIME_FMT.format(new Date());
    }

    public static String formatDate(String dateStr) {
        try {
            Date date = DATE_FMT.parse(dateStr);
            SimpleDateFormat fmt = new SimpleDateFormat("MM月dd日 EEEE", Locale.CHINA);
            return fmt.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }

    public static boolean isBeforeNow(String date, String time) {
        String now = DATETIME_FMT.format(new Date());
        String target = date + " " + time + ":00";
        return target.compareTo(now) < 0;
    }
}
