package com.example.countdownwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class CountdownWidget extends AppWidgetProvider {
    private static final String ACTION_TOGGLE = "com.example.countdownwidget.ACTION_TOGGLE";
    private static final String EXTRA_VIEW_MODE = "viewMode";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, 0);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TOGGLE.equals(intent.getAction())) {
            int appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            int viewMode = intent.getIntExtra(EXTRA_VIEW_MODE, 0);
            viewMode = (viewMode + 1) % 5; // cycle through 0-4
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            updateAppWidget(context, appWidgetManager, appWidgetId, viewMode);
        }
    }

    public static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId, int viewMode) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.countdown_widget);
        try {
            // Get widget preferences
            SharedPreferences prefs = context.getSharedPreferences("WidgetPrefs", Context.MODE_PRIVATE);
            String targetDate = prefs.getString("target_date_" + appWidgetId, null);
            String backgroundImage = prefs.getString("background_image_" + appWidgetId, null);

            if (targetDate == null) {
                views.setTextViewText(R.id.countdownValue, "Configure");
                views.setTextViewText(R.id.countdownLabel, "Widget");
                views.setViewVisibility(R.id.specialImage, View.GONE);
                appWidgetManager.updateAppWidget(appWidgetId, views);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getDefault());
            Date target = sdf.parse(targetDate);
            long diff = target.getTime() - System.currentTimeMillis();

            long days = diff / (1000 * 60 * 60 * 24);
            long hours = (diff / (1000 * 60 * 60)) % 24;
            long minutes = (diff / (1000 * 60)) % 60;
            long seconds = (diff / 1000) % 60;

            String value = "";
            String label = "";
            boolean showImage = false;
            switch (viewMode) {
                case 0:
                    value = String.valueOf(Math.abs(days));
                    label = days < 0 ? "DAYS AGO" : "DAYS LEFT";
                    break;
                case 1:
                    value = String.valueOf(Math.abs(hours));
                    label = "HOURS";
                    break;
                case 2:
                    value = String.valueOf(Math.abs(minutes));
                    label = "MINUTES";
                    break;
                case 3:
                    value = String.valueOf(Math.abs(seconds));
                    label = "SECONDS";
                    break;
                case 4:
                    showImage = true;
                    break;
            }

            if (showImage && backgroundImage != null) {
                views.setViewVisibility(R.id.countdownValue, View.GONE);
                views.setViewVisibility(R.id.countdownLabel, View.GONE);
                views.setViewVisibility(R.id.specialImage, View.VISIBLE);
                views.setImageViewUri(R.id.specialImage, Uri.parse(backgroundImage));
            } else {
                views.setViewVisibility(R.id.countdownValue, View.VISIBLE);
                views.setViewVisibility(R.id.countdownLabel, View.VISIBLE);
                views.setViewVisibility(R.id.specialImage, View.GONE);
                views.setTextViewText(R.id.countdownValue, value);
                views.setTextViewText(R.id.countdownLabel, label);
            }

            // Set up toggle intent
            Intent intent = new Intent(context, CountdownWidget.class);
            intent.setAction(ACTION_TOGGLE);
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            intent.putExtra(EXTRA_VIEW_MODE, viewMode);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, appWidgetId, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent);

            appWidgetManager.updateAppWidget(appWidgetId, views);
        } catch (Exception e) {
            views.setTextViewText(R.id.countdownValue, "Error");
            views.setTextViewText(R.id.countdownLabel, "");
            views.setViewVisibility(R.id.specialImage, View.GONE);
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
