package com.example.solarhijri;

import java.time.LocalDate;

/**
 * Small, dependency-free Solar Hijri (Jalaali) date converter.
 * Uses the Borkowski/Jalaali break-year algorithm for modern calendar dates.
 */
public final class JalaliCalendar {
    private static final int[] BREAKS = {
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    };

    private static final String[] MONTH_NAMES = {
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    };

    private static final String[] WEEKDAY_NAMES = {
            "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    };

    private JalaliCalendar() {
    }

    public static final class PersianDate {
        public final int year;
        public final int month;
        public final int day;

        public PersianDate(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }
    }

    private static final class JalCalResult {
        final int leap;
        final int gy;
        final int march;

        JalCalResult(int leap, int gy, int march) {
            this.leap = leap;
            this.gy = gy;
            this.march = march;
        }
    }

    public static PersianDate fromGregorian(LocalDate date) {
        long julianDay = date.toEpochDay() + 2440588L;
        return fromJulianDay(julianDay);
    }

    public static LocalDate toGregorian(int jy, int jm, int jd) {
        long julianDay = toJulianDay(jy, jm, jd);
        return LocalDate.ofEpochDay(julianDay - 2440588L);
    }

    public static int daysInMonth(int year, int month) {
        if (month >= 1 && month <= 6) return 31;
        if (month >= 7 && month <= 11) return 30;
        if (month == 12) return isLeapYear(year) ? 30 : 29;
        throw new IllegalArgumentException("Month must be between 1 and 12");
    }

    public static boolean isLeapYear(int year) {
        return jalCal(year).leap == 0;
    }

    public static int weekdayIndex(LocalDate date) {
        // Calendar order: Saturday=0, Sunday=1, ..., Friday=6.
        return (date.getDayOfWeek().getValue() + 1) % 7;
    }

    public static String weekdayName(LocalDate date) {
        return WEEKDAY_NAMES[weekdayIndex(date)];
    }

    public static String monthName(int month) {
        if (month < 1 || month > 12) throw new IllegalArgumentException("Invalid month");
        return MONTH_NAMES[month - 1];
    }

    public static String formatDate(PersianDate date) {
        return WEEKDAY_NAMES[weekdayIndex(toGregorian(date.year, date.month, date.day))]
                + "، " + toPersianDigits(date.day)
                + " " + monthName(date.month)
                + " " + toPersianDigits(date.year);
    }

    public static String toPersianDigits(int value) {
        return toPersianDigits(Integer.toString(value));
    }

    public static String toPersianDigits(String value) {
        char[] digits = {'۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'};
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch >= '0' && ch <= '9') result.append(digits[ch - '0']);
            else result.append(ch);
        }
        return result.toString();
    }

    private static PersianDate fromJulianDay(long jdn) {
        LocalDate gregorian = LocalDate.ofEpochDay(jdn - 2440588L);
        int gy = gregorian.getYear();
        int jy = gy - 621;
        JalCalResult r = jalCal(jy);
        long jdn1f = gregorianToJulianDay(gy, 3, r.march);
        long k = jdn - jdn1f;

        int jm;
        int jd;
        if (k >= 0) {
            if (k <= 185) {
                jm = 1 + (int) (k / 31);
                jd = 1 + (int) (k % 31);
                return new PersianDate(jy, jm, jd);
            }
            k -= 186;
        } else {
            jy -= 1;
            k += 179;
            if (r.leap == 1) k += 1;
        }

        jm = 7 + (int) (k / 30);
        jd = 1 + (int) (k % 30);
        return new PersianDate(jy, jm, jd);
    }

    private static long toJulianDay(int jy, int jm, int jd) {
        if (jm < 1 || jm > 12) throw new IllegalArgumentException("Invalid Solar Hijri month");
        if (jd < 1 || jd > daysInMonth(jy, jm)) throw new IllegalArgumentException("Invalid Solar Hijri day");
        JalCalResult r = jalCal(jy);
        return gregorianToJulianDay(r.gy, 3, r.march)
                + (long) (jm - 1) * 31
                - (long) (jm / 7) * (jm - 7)
                + jd - 1;
    }

    private static JalCalResult jalCal(int jy) {
        int bl = BREAKS.length;
        int gy = jy + 621;
        int leapJ = -14;
        int jp = BREAKS[0];
        int jm = 0;
        int jump = 0;

        if (jy < BREAKS[0] || jy >= BREAKS[bl - 1]) {
            throw new IllegalArgumentException("Solar Hijri year out of supported range: " + jy);
        }

        for (int i = 1; i < bl; i++) {
            jm = BREAKS[i];
            jump = jm - jp;
            if (jy < jm) break;
            leapJ += (jump / 33) * 8 + (jump % 33) / 4;
            jp = jm;
        }

        int n = jy - jp;
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4;
        if ((jump % 33) == 4 && (jump - n) == 4) leapJ += 1;

        int leapG = gy / 4 - (((gy / 100) + 1) * 3) / 4 - 150;
        int march = 20 + leapJ - leapG;

        if (jump - n < 6) {
            n = n - jump + ((jump + 4) / 33) * 33;
        }

        int leap = Math.floorMod(Math.floorMod(n + 1, 33) - 1, 4);
        if (leap == -1) leap = 4;
        return new JalCalResult(leap, gy, march);
    }

    private static long gregorianToJulianDay(int gy, int gm, int gd) {
        int a = (14 - gm) / 12;
        int y = gy + 4800 - a;
        int m = gm + 12 * a - 3;
        return gd
                + (153L * m + 2) / 5
                + 365L * y
                + y / 4
                - y / 100
                + y / 400
                - 32045;
    }
}
