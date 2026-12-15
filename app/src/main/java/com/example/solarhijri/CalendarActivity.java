package com.example.solarhijri;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.LocalDate;

public class CalendarActivity extends Activity {
    private static final int COLOR_BACKGROUND = Color.rgb(245, 244, 239);
    private static final int COLOR_PRIMARY = Color.rgb(23, 107, 89);
    private static final int COLOR_TEXT = Color.rgb(35, 48, 45);
    private static final int COLOR_MUTED = Color.rgb(112, 124, 118);
    private static final int COLOR_FRIDAY = Color.rgb(191, 82, 75);
    private static final int COLOR_CELL = Color.WHITE;

    private final String[] weekdays = {
            "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    };

    private LocalDate today;
    private JalaliCalendar.PersianDate todayPersian;
    private int displayedYear;
    private int displayedMonth;
    private LinearLayout calendarRows;
    private TextView monthTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        today = LocalDate.now();
        todayPersian = JalaliCalendar.fromGregorian(today);
        displayedYear = todayPersian.year;
        displayedMonth = todayPersian.month;

        Window window = getWindow();
        window.setStatusBarColor(COLOR_BACKGROUND);
        window.setNavigationBarColor(COLOR_BACKGROUND);
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(COLOR_BACKGROUND);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(20), dp(18), dp(22));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(page, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView appTitle = text("تقویم شمسی", 23, COLOR_TEXT, true);
        appTitle.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        page.addView(appTitle, matchWrap());

        TextView todayLine = text("امروز: " + JalaliCalendar.formatDate(todayPersian), 14, COLOR_MUTED, false);
        todayLine.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams todayParams = matchWrap();
        todayParams.topMargin = dp(5);
        page.addView(todayLine, todayParams);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout.LayoutParams navParams = matchWrap();
        navParams.topMargin = dp(24);
        navParams.bottomMargin = dp(12);
        page.addView(nav, navParams);

        TextView previous = navButton("‹");
        previous.setContentDescription("ماه قبل");
        previous.setOnClickListener(v -> moveMonth(-1));
        nav.addView(previous, new LinearLayout.LayoutParams(dp(48), dp(44)));

        monthTitle = text("", 19, COLOR_TEXT, true);
        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        nav.addView(monthTitle, new LinearLayout.LayoutParams(0, dp(44), 1f));

        TextView next = navButton("›");
        next.setContentDescription("ماه بعد");
        next.setOnClickListener(v -> moveMonth(1));
        nav.addView(next, new LinearLayout.LayoutParams(dp(48), dp(44)));

        LinearLayout weekdayHeader = makeRow();
        for (String weekday : weekdays) {
            TextView label = text(weekday, 11, COLOR_MUTED, true);
            label.setGravity(Gravity.CENTER);
            weekdayHeader.addView(label, new LinearLayout.LayoutParams(0, dp(38), 1f));
        }
        LinearLayout.LayoutParams weekdaysParams = matchWrap();
        weekdaysParams.bottomMargin = dp(5);
        page.addView(weekdayHeader, weekdaysParams);

        calendarRows = new LinearLayout(this);
        calendarRows.setOrientation(LinearLayout.VERTICAL);
        calendarRows.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        page.addView(calendarRows, matchWrap());

        TextView footer = text("هفته از شنبه آغاز می‌شود؛ جمعه با رنگ قرمز مشخص شده است.", 12, COLOR_MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        LinearLayout.LayoutParams footerParams = matchWrap();
        footerParams.topMargin = dp(16);
        page.addView(footer, footerParams);

        setContentView(scroll);
        renderMonth();
    }

    private void moveMonth(int delta) {
        displayedMonth += delta;
        if (displayedMonth < 1) {
            displayedMonth = 12;
            displayedYear--;
        } else if (displayedMonth > 12) {
            displayedMonth = 1;
            displayedYear++;
        }
        renderMonth();
    }

    private void renderMonth() {
        monthTitle.setText(JalaliCalendar.monthName(displayedMonth)
                + " " + JalaliCalendar.toPersianDigits(displayedYear));
        calendarRows.removeAllViews();

        LocalDate firstDay = JalaliCalendar.toGregorian(displayedYear, displayedMonth, 1);
        int offset = JalaliCalendar.weekdayIndex(firstDay);
        int days = JalaliCalendar.daysInMonth(displayedYear, displayedMonth);
        int rowCount = (offset + days + 6) / 7;
        int dayNumber = 1;

        for (int row = 0; row < rowCount; row++) {
            LinearLayout weekRow = makeRow();
            for (int column = 0; column < 7; column++) {
                int gridPosition = row * 7 + column;
                if (gridPosition < offset || dayNumber > days) {
                    TextView empty = new TextView(this);
                    weekRow.addView(empty, cellParams());
                } else {
                    weekRow.addView(createDayCell(dayNumber, column), cellParams());
                    dayNumber++;
                }
            }
            LinearLayout.LayoutParams rowParams = matchWrap();
            rowParams.bottomMargin = dp(4);
            calendarRows.addView(weekRow, rowParams);
        }
    }

    private TextView createDayCell(int day, int weekdayColumn) {
        TextView cell = text(JalaliCalendar.toPersianDigits(day), 16, COLOR_TEXT, false);
        cell.setGravity(Gravity.CENTER);
        cell.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        cell.setIncludeFontPadding(false);

        boolean isToday = displayedYear == todayPersian.year
                && displayedMonth == todayPersian.month
                && day == todayPersian.day;

        if (isToday) {
            cell.setTextColor(Color.WHITE);
            cell.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            cell.setBackground(roundRect(COLOR_PRIMARY, 13));
        } else if (weekdayColumn == 6) {
            cell.setTextColor(COLOR_FRIDAY);
            cell.setBackground(roundRect(COLOR_CELL, 13));
        } else {
            cell.setBackground(roundRect(COLOR_CELL, 13));
        }
        return cell;
    }

    private LinearLayout makeRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return row;
    }

    private TextView navButton(String value) {
        TextView button = text(value, 27, COLOR_PRIMARY, true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(roundRect(Color.WHITE, 14));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private LinearLayout.LayoutParams cellParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(46), 1f);
        params.leftMargin = dp(2);
        params.rightMargin = dp(2);
        return params;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
