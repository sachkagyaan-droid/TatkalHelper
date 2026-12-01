package com.tatkal.helper;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextView timerText;
    private EditText nameInput, ageInput, upiInput;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 50, 40, 50);

        // Title
        TextView title = new TextView(this);
        title.setText("🚆 Tatkal Speed Helper");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 30);
        layout.addView(title);

        // Live Atomic Clock
        timerText = new TextView(this);
        timerText.setTextSize(20);
        timerText.setGravity(Gravity.CENTER);
        timerText.setPadding(20, 20, 20, 30);
        layout.addView(timerText);

        // Saved Details Load Karein
        SharedPreferences prefs = getSharedPreferences("TatkalVault", MODE_PRIVATE);

        nameInput = new EditText(this);
        nameInput.setHint("Passenger Full Name (e.g. Rahul Kumar)");
        nameInput.setText(prefs.getString("name", ""));
        layout.addView(nameInput);

        ageInput = new EditText(this);
        ageInput.setHint("Age (e.g. 28)");
        ageInput.setText(prefs.getString("age", ""));
        layout.addView(ageInput);

        upiInput = new EditText(this);
        upiInput.setHint("UPI ID (e.g. rahul@ybl)");
        upiInput.setText(prefs.getString("upi", ""));
        layout.addView(upiInput);

        // Save Button
        Button saveBtn = new Button(this);
        saveBtn.setText("💾 Save Details in Vault");
        saveBtn.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("name", nameInput.getText().toString().trim());
            editor.putString("age", ageInput.getText().toString().trim());
            editor.putString("upi", upiInput.getText().toString().trim());
            editor.apply();
            Toast.makeText(this, "Details Saved Successfully!", Toast.LENGTH_SHORT).show();
        });
        layout.addView(saveBtn);

        // Start Floating Bubble Button
        Button startBubbleBtn = new Button(this);
        startBubbleBtn.setText("🚀 Start Quick-Copy Bubble");
        startBubbleBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, 1234);
                Toast.makeText(this, "Please allow 'Display over other apps' permission", Toast.LENGTH_LONG).show();
            } else {
                startService(new Intent(this, FloatingBubbleService.class));
                Toast.makeText(this, "Bubble Started! Now open IRCTC App", Toast.LENGTH_LONG).show();
            }
        });
        layout.addView(startBubbleBtn);

        scrollView.addView(layout);
        setContentView(scrollView);

        startLiveClock();
    }

    private void startLiveClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                String currentTime = new SimpleDateFormat("HH:mm:ss.S", Locale.getDefault()).format(new Date());
                timerText.setText("⏱ Live Time: " + currentTime + "\n(AC: 10:00 AM | SL: 11:00 AM)");
                handler.postDelayed(this, 100);
            }
        });
    }
  }
          
