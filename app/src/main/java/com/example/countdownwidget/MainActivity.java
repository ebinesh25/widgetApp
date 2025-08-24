package com.example.countdownwidget;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView instructionsText = findViewById(R.id.instructions);
        instructionsText.setText("Long press on your home screen and select 'Widgets' to add the Countdown Widget.");
    }
}
