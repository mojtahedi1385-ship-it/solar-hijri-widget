package com.example.solarhijri;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.time.LocalDate;

public class SolarHijriWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        updateAll(context, manager, appWidgetIds);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent == null) return;

        String action = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_LOCALE_CHANGED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, SolarHijriWidgetProvider.class));
            updateAll(context, manager, ids);
        }
    }

    private static void updateAll(Context context, AppWidgetManager manager, int[] ids) {
        LocalDate today = LocalDate.now();
        JalaliCalendar.PersianDate persian = JalaliCalendar.fromGregorian(today);
        String weekday = JalaliCalendar.weekdayName(today);
        String day = JalaliCalendar.toPersianDigits(persian.day);
        String monthYear = JalaliCalendar.monthName(persian.month)
                + " " + JalaliCalendar.toPersianDigits(persian.year);

        for (int appWidgetId : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_calendar);
            views.setTextViewText(R.id.widget_weekday, weekday);
            views.setTextViewText(R.id.widget_day_number, day);
            views.setTextViewText(R.id.widget_month_year, monthYear);

            Intent openCalendar = new Intent(context, CalendarActivity.class);
            openCalendar.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    appWidgetId,
                    openCalendar,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);
            manager.updateAppWidget(appWidgetId, views);
        }
    }
}
