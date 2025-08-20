package com.example.countdownwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class CountdownWidget extends AppWidgetProvider {
    private static final String START_DATE = "2022-06-17 13:34:00";
    private static final String ACTION_TOGGLE = "com.example.countdownwidget.ACTION_TOGGLE";


    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, false);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TOGGLE.equals(intent.getAction())) {
            int appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            boolean showDetails = intent.getBooleanExtra("showDetails", false);
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            updateAppWidget(context, appWidgetManager, appWidgetId, showDetails);
        }
    }

    private void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId, boolean showDetails) {
        final RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.countdown_widget);
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getDefault());
            Date start = sdf.parse(START_DATE);
            long diff = System.currentTimeMillis() - start.getTime();

            long days = diff / (1000 * 60 * 60 * 24);
            long hours = (diff / (1000 * 60 * 60)); // total hours
            long minutes = (diff / (1000 * 60));   // total minutes

            String text;
            if (showDetails) {
                text = hours + " hours\n" + minutes + " minutes";
            } else {
                text = String.valueOf(days);
            }
            views.setTextViewText(R.id.countdownText, text);

            // Set up toggle intent
            Intent intent = new Intent(context, CountdownWidget.class);
            intent.setAction(ACTION_TOGGLE);
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            intent.putExtra("showDetails", !showDetails);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, appWidgetId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.countdownText, pendingIntent);

            appWidgetManager.updateAppWidget(appWidgetId, views);
        } catch (Exception e) {
            views.setTextViewText(R.id.countdownText, "Error");
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
