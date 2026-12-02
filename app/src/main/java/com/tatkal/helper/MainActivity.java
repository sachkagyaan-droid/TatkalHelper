package com.tatkal.helper;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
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

    private TextView timerText, quotaAdviceText;
    private EditText nameInput, ageInput, upiInput, trainNoInput, fromStnInput, toStnInput;
    private WebView liveWebView;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 40, 30, 40);
        layout.setBackgroundColor(Color.parseColor("#F5F7FA"));

        // Header
        TextView title = new TextView(this);
        title.setText("🚆 Tatkal Master Pro");
        title.setTextSize(22);
        title.setTextColor(Color.parseColor("#1A237E"));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 15);
        layout.addView(title);

        // Live Atomic Clock
        timerText = new TextView(this);
        timerText.setTextSize(16);
        timerText.setTextColor(Color.WHITE);
        timerText.setBackgroundColor(Color.parseColor("#D32F2F"));
        timerText.setGravity(Gravity.CENTER);
        timerText.setPadding(15, 15, 15, 15);
        layout.addView(timerText);

        // SECTION 1: Train Number Route & Live Status
        addSectionTitle(layout, "1️⃣ Train Number Se Route & Stoppage Dekhein");
        trainNoInput = new EditText(this);
        trainNoInput.setHint("5-Digit Train No. (e.g. 19046 ya 12309)");
        layout.addView(trainNoInput);

        Button checkTrainBtn = createStyledButton("🔍 Check Full Route, Stoppages & Live Status", "#1976D2");
        checkTrainBtn.setOnClickListener(v -> {
            String tNo = trainNoInput.getText().toString().trim();
            if (tNo.isEmpty()) {
                Toast.makeText(this, "Pehle Train Number dalein!", Toast.LENGTH_SHORT).show();
            } else {
                searchInApp(tNo + " train schedule route live running status");
            }
        });
        layout.addView(checkTrainBtn);

        // SECTION 2: Live Seat Availability & Alternate Route Finder
        addSectionTitle(layout, "2️⃣ Live Seat, Tatkal Quota & Alternate Route");
        fromStnInput = new EditText(this);
        fromStnInput.setHint("From Station Code (e.g. PNBE ya BJU)");
        layout.addView(fromStnInput);

        toStnInput = new EditText(this);
        toStnInput.setHint("To Station Code (e.g. NDLS ya ST)");
        layout.addView(toStnInput);

        Button checkSeatBtn = createStyledButton("💺 Check Live Seats & Tatkal Quota", "#2E7D32");
        checkSeatBtn.setOnClickListener(v -> {
            String from = fromStnInput.getText().toString().trim().toUpperCase();
            String to = toStnInput.getText().toString().trim().toUpperCase();
            if (from.isEmpty() || to.isEmpty()) {
                Toast.makeText(this, "From aur To Station Code dalein!", Toast.LENGTH_SHORT).show();
            } else {
                searchInApp("trains between " + from + " to " + to + " tatkal seat availability");
            }
        });
        layout.addView(checkSeatBtn);

        Button altRouteBtn = createStyledButton("🔄 Alternate Route / Connecting Trains (Jugaad)", "#F57C00");
        altRouteBtn.setOnClickListener(v -> {
            String from = fromStnInput.getText().toString().trim().toUpperCase();
            String to = toStnInput.getText().toString().trim().toUpperCase();
            if (from.isEmpty() || to.isEmpty()) {
                Toast.makeText(this, "From aur To Station Code dalein!", Toast.LENGTH_SHORT).show();
            } else {
                searchInApp("connecting trains via alternate route from " + from + " to " + to);
            }
        });
        layout.addView(altRouteBtn);

        // In-App Live Browser View
        liveWebView = new WebView(this);
        liveWebView.setVisibility(View.GONE);
        WebSettings webSettings = liveWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        liveWebView.setWebViewClient(new WebViewClient());
        LinearLayout.LayoutParams webParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1000);
        webParams.setMargins(0, 20, 0, 20);
        liveWebView.setLayoutParams(webParams);
        layout.addView(liveWebView);

        // SECTION 3: Smart Tatkal Quota Predictor Guide
        addSectionTitle(layout, "3️⃣ Kis Quota Mein Tatkal Chance Zyada Hai?");
        quotaAdviceText = new TextView(this);
        quotaAdviceText.setText(
                "• GNWL (General Quota): Confirm hone ka sabse zyada chance (80%+).\n" +
                "• TQ (Tatkal Quota): Origin station (jahan se train chalti hai) wahan se book karein, zyada seats milti hain.\n" +
                "• PT (Premium Tatkal): Agar normal Tatkal 1 min mein full ho jaye, toh PT chunein (dynamic price par confirm seat milti hai).\n" +
                "• Alternate Tip: Direct station full ho toh 1-2 bade junction pehle se boarding daal kar check karein."
        );
        quotaAdviceText.setBackgroundColor(Color.WHITE);
        quotaAdviceText.setPadding(20, 20, 20, 20);
        quotaAdviceText.setTextColor(Color.BLACK);
        layout.addView(quotaAdviceText);

        // SECTION 4: Passenger & UPI Vault + Floating Bubble
        addSectionTitle(layout, "4️⃣ Quick-Copy Vault & Floating Bubble");
        SharedPreferences prefs = getSharedPreferences("TatkalVault", MODE_PRIVATE);

        nameInput = new EditText(this);
        nameInput.setHint("Passenger Name");
        nameInput.setText(prefs.getString("name", ""));
        layout.addView(nameInput);

        ageInput = new EditText(this);
        ageInput.setHint("Age");
        ageInput.setText(prefs.getString("age", ""));
        layout.addView(ageInput);

        upiInput = new EditText(this);
        upiInput.setHint("UPI ID (e.g. name@ybl)");
        upiInput.setText(prefs.getString("upi", ""));
        layout.addView(upiInput);

        Button saveBtn = createStyledButton("💾 Save Details", "#455A64");
        saveBtn.setOnClickListener(v -> {
            prefs.edit()
                    .putString("name", nameInput.getText().toString().trim())
                    .putString("age", ageInput.getText().toString().trim())
                    .putString("upi", upiInput.getText().toString().trim())
                    .apply();
            Toast.makeText(this, "Details Saved!", Toast.LENGTH_SHORT).show();
        });
        layout.addView(saveBtn);

        Button startBubbleBtn = createStyledButton("🚀 Start Floating Copy Bubble", "#FF5722");
        startBubbleBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, 1234);
                Toast.makeText(this, "Allow 'Display over other apps'", Toast.LENGTH_LONG).show();
            } else {
                startService(new Intent(this, FloatingBubbleService.class));
                Toast.makeText(this, "Bubble Started!", Toast.LENGTH_SHORT).show();
            }
        });
        layout.addView(startBubbleBtn);

        scrollView.addView(layout);
        setContentView(scrollView);
        startLiveClock();
    }

    private void searchInApp(String queryText) {
        liveWebView.setVisibility(View.VISIBLE);
        String cleanUrl = "https://google.com" + Uri.encode(queryText);
        liveWebView.loadUrl(cleanUrl);
        Toast.makeText(this, "Live Data Load Ho Raha Hai...", Toast.LENGTH_SHORT).show();
    }

    private void addSectionTitle(LinearLayout layout, String text) {
        TextView tv = new TextView(this);
        btnStyle(tv, text);
        layout.addView(tv);
    }

    private void btnStyle(TextView tv, String text) {
        tv.setText(text);
        tv.setTextSize(17);
        tv.setTextColor(Color.parseColor("#0D47A1"));
        tv.setPadding(0, 30, 0, 10);
    }

    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 10, 0, 10);
        btn.setLayoutParams(params);
        return btn;
    }

    private void startLiveClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                String currentTime = new SimpleDateFormat("HH:mm:ss.S", Locale.getDefault()).format(new Date());
                timerText.setText("⏱ Live Atomic Time: " + currentTime + "\nAC Tatkal: 10:00 AM | Sleeper: 11:00 AM");
                handler.postDelayed(this, 100);
            }
        });
    }
            }
                            
