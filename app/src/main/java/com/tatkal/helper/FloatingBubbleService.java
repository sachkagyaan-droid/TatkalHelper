package com.tatkal.helper;

import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingBubbleService extends Service {

    private WindowManager windowManager;
    private LinearLayout floatingView;
    private LinearLayout menuLayout;
    private boolean isExpanded = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        int layoutFlag;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutFlag = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutFlag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 20;
        params.y = 200;

        // Main Floating Container
        floatingView = new LinearLayout(this);
        floatingView.setOrientation(LinearLayout.VERTICAL);

        // Chhota Gol Bubble Button
        TextView bubbleIcon = new TextView(this);
        bubbleIcon.setText("🚆");
        bubbleIcon.setTextSize(24);
        bubbleIcon.setPadding(25, 20, 25, 20);
        bubbleIcon.setBackgroundColor(Color.parseColor("#FF5722"));
        bubbleIcon.setTextColor(Color.WHITE);
        floatingView.addView(bubbleIcon);

        // Expandable Menu (Naam, Age, UPI Copy Buttons)
        menuLayout = new LinearLayout(this);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setBackgroundColor(Color.parseColor("#EE222222"));
        menuLayout.setPadding(20, 20, 20, 20);
        menuLayout.setVisibility(View.GONE);

        SharedPreferences prefs = getSharedPreferences("TatkalVault", MODE_PRIVATE);

        menuLayout.addView(createCopyButton("📋 Copy Name", prefs.getString("name", "No Name")));
        menuLayout.addView(createCopyButton("📋 Copy Age", prefs.getString("age", "25")));
        menuLayout.addView(createCopyButton("💳 Copy UPI ID", prefs.getString("upi", "No UPI")));

        // Close Bubble Button
        Button closeBtn = new Button(this);
        closeBtn.setText("❌ Close");
        closeBtn.setOnClickListener(v -> stopSelf());
        menuLayout.addView(closeBtn);

        floatingView.addView(menuLayout);

        // Tap karke menu kholne aur drag karke hilane ka logic
        bubbleIcon.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_UP:
                        int Xdiff = (int) (event.getRawX() - initialTouchX);
                        int Ydiff = (int) (event.getRawY() - initialTouchY);
                        if (Xdiff < 10 && Ydiff < 10) {
                            isExpanded = !isExpanded;
                            menuLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
                        }
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(floatingView, params);
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(floatingView, params);
    }

    private Button createCopyButton(String label, final String textToCopy) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("TatkalData", textToCopy);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getApplicationContext(), "Copied: " + textToCopy, Toast.LENGTH_SHORT).show();
            isExpanded = false;
            menuLayout.setVisibility(View.GONE);
        });
        return btn;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) windowManager.removeView(floatingView);
    }
}
