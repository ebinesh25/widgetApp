package com.example.countdownwidget;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class WidgetConfigActivity extends Activity {
    private static final int PICK_IMAGE = 1;
    private int mAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private Calendar selectedDateTime = Calendar.getInstance();
    private Uri selectedImageUri = null;
    private TextView dateTimeText;
    private ImageView imagePreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_config);

        // Set the result to CANCELED. Will be RESULT_OK if user clicks Create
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

        dateTimeText = findViewById(R.id.selectedDateTime);
        imagePreview = findViewById(R.id.selectedImage);
        updateDateTimeText();

        Button datePickerButton = findViewById(R.id.datePickerButton);
        datePickerButton.setOnClickListener(v -> showDatePicker());

        Button timePickerButton = findViewById(R.id.timePickerButton);
        timePickerButton.setOnClickListener(v -> showTimePicker());

        Button imagePickerButton = findViewById(R.id.imagePickerButton);
        imagePickerButton.setOnClickListener(v -> pickImage());

        Button createButton = findViewById(R.id.createWidgetButton);
        createButton.setOnClickListener(v -> createWidget());
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDateTime.set(Calendar.YEAR, year);
            selectedDateTime.set(Calendar.MONTH, month);
            selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeText();
        }, selectedDateTime.get(Calendar.YEAR),
           selectedDateTime.get(Calendar.MONTH),
           selectedDateTime.get(Calendar.DAY_OF_MONTH))
        .show();
    }

    private void showTimePicker() {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedDateTime.set(Calendar.MINUTE, minute);
            selectedDateTime.set(Calendar.SECOND, 0);
            updateDateTimeText();
        }, selectedDateTime.get(Calendar.HOUR_OF_DAY),
           selectedDateTime.get(Calendar.MINUTE),
           true)
        .show();
    }

    private void updateDateTimeText() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        dateTimeText.setText(sdf.format(selectedDateTime.getTime()));
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            // Take persist URI permission
            getContentResolver().takePersistableUriPermission(selectedImageUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION);
            imagePreview.setImageURI(selectedImageUri);
        }
    }

    private void createWidget() {
        try {
            // Save widget configuration
            SharedPreferences.Editor prefs = getSharedPreferences("WidgetPrefs", MODE_PRIVATE).edit();
            String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(selectedDateTime.getTime());
            prefs.putString("target_date_" + mAppWidgetId, dateTime);
            if (selectedImageUri != null) {
                prefs.putString("background_image_" + mAppWidgetId, selectedImageUri.toString());
            }
            prefs.apply();

            // Force an update of the widget
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
            CountdownWidget.updateAppWidget(this, appWidgetManager, mAppWidgetId, 0);

            // Make sure to broadcast the update
            Intent updateIntent = new Intent(this, CountdownWidget.class);
            updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mAppWidgetId);
            sendBroadcast(updateIntent);

            // Set the result to return to the home screen
            Intent resultValue = new Intent();
            resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mAppWidgetId);
            setResult(RESULT_OK, resultValue);
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Error creating widget: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
