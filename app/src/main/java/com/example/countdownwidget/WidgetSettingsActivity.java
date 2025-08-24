package com.example.countdownwidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.SeekBar;
import android.widget.TextView;
import android.view.View;

public class WidgetSettingsActivity extends Activity {
    private static final String PREF_OPACITY = "widget_bg_opacity";
    private int mAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_settings);

        // Set the result to CANCELED. Will be RESULT_OK if user clicks Apply
        setResult(RESULT_CANCELED);

        // Find the widget id from the intent
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null) {
            mAppWidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        // If they gave us an intent without the widget id, just bail
        if (mAppWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        SeekBar opacitySeekBar = findViewById(R.id.opacitySeekBar);
        TextView opacityValue = findViewById(R.id.opacityValue);

        // Set initial value
        int currentOpacity = prefs.getInt(PREF_OPACITY, 180);
        opacitySeekBar.setProgress(currentOpacity);
        opacityValue.setText(String.valueOf(currentOpacity));

        opacitySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                opacityValue.setText(String.valueOf(progress));
                // Save the value
                prefs.edit().putInt(PREF_OPACITY, progress).apply();
                
                // Update widget
                Intent updateIntent = new Intent(WidgetSettingsActivity.this, CountdownWidget.class);
                updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, new int[]{mAppWidgetId});
                sendBroadcast(updateIntent);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }
}
