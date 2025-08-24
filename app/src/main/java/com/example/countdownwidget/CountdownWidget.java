package com.example.countdownwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import android.graphics.Color;
import android.preference.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import com.example.countdownwidget.R;

public class CountdownWidget extends AppWidgetProvider {
    private static final String START_DATE = "2022-06-17 13:34:00";
    private static final String ACTION_TOGGLE = "com.example.countdownwidget.ACTION_TOGGLE";
    private static final String EXTRA_VIEW_MODE = "viewMode";
    private static final String PREF_OPACITY = "widget_bg_opacity";
    // 0 = days, 1 = hours, 2 = minutes, 3 = seconds, 4 = image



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

    private void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId, int viewMode) {
        final RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.countdown_widget);
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getDefault());
            Date start = sdf.parse(START_DATE);
            long diff = System.currentTimeMillis() - start.getTime();

            long days = diff / (1000 * 60 * 60 * 24);
            long hours = diff / (1000 * 60 * 60);
            long minutes = diff / (1000 * 60);
            long seconds = diff / 1000;

            String value = "";
            String label = "";
            boolean showImage = false;
            switch (viewMode) {
                case 0:
                    value = String.valueOf(days);
                    label = "DAYS";
                    break;
                case 1:
                    value = String.valueOf(hours);
                    label = "HOURS";
                    break;
                case 2:
                    value = String.valueOf(minutes);
                    label = "MINUTES";
                    break;
                case 3:
                    value = String.valueOf(seconds);
                    label = "SECONDS";
                    break;
                case 4:
                    showImage = true;
                    break;
            }

            // Get opacity preference
            int opacity = PreferenceManager.getDefaultSharedPreferences(context).getInt(PREF_OPACITY, 180);
            int bgColor = Color.argb(opacity, 0, 0, 0); // Black with user alpha
            views.setInt(R.id.widgetRoot, "setBackgroundColor", bgColor);

            if (showImage) {
                views.setViewVisibility(R.id.countdownValue, View.GONE);
                views.setViewVisibility(R.id.countdownLabel, View.GONE);
                views.setViewVisibility(R.id.specialImage, View.VISIBLE);
                views.setImageViewResource(R.id.specialImage, R.drawable.beepo);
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
            // find which widget
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            // find which mode it is in
            intent.putExtra(EXTRA_VIEW_MODE, viewMode);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, appWidgetId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.countdownValue, pendingIntent);
            views.setOnClickPendingIntent(R.id.countdownLabel, pendingIntent);
            views.setOnClickPendingIntent(R.id.specialImage, pendingIntent);

            appWidgetManager.updateAppWidget(appWidgetId, views);
        } catch (Exception e) {
            views.setTextViewText(R.id.countdownValue, "Error");
            views.setTextViewText(R.id.countdownLabel, "");
            views.setViewVisibility(R.id.specialImage, View.GONE);
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }
    }
}
