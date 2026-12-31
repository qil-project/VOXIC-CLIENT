package com.voxic.client;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.View;
import android.app.usage.UsageStatsManager;
import android.app.usage.UsageEvents;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;

public class FloatingMenuService extends Service {

    private WindowManager windowManager;
    private View bubble;
    private View popup;
    private boolean isOpen = false;
private Handler monitorHandler = new Handler(Looper.getMainLooper());

private Runnable monitorRunnable;
private boolean bubbleVisible = false;
private long lastCheckTime;
private String lastForegroundPackage;
@Override
public void onCreate() {
    super.onCreate();

    if (android.os.Build.VERSION.SDK_INT >= 26) {
        android.app.NotificationChannel channel =
                new android.app.NotificationChannel(
                        "VOXIC_FLOATING",
                        "VOXIC Floating Menu",
                        android.app.NotificationManager.IMPORTANCE_LOW
                );

        android.app.NotificationManager manager =
                getSystemService(android.app.NotificationManager.class);

        manager.createNotificationChannel(channel);
    }

android.app.Notification.Builder builder;

if (android.os.Build.VERSION.SDK_INT >= 26) {
    builder = new android.app.Notification.Builder(
            this, "VOXIC_FLOATING"
    );
} else {
    builder = new android.app.Notification.Builder(this);
}

android.app.Notification notification = builder
        .setContentTitle("VOXIC CLIENT")
        .setContentText("Floating menu is active")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .build();

    startForeground(1, notification);

    windowManager = (WindowManager)
            getSystemService(WINDOW_SERVICE);
showBubble();
startMinecraftMonitor();
}

private void startMinecraftMonitor() {
    lastCheckTime = System.currentTimeMillis();

    monitorRunnable = new Runnable() {
        @Override
        public void run() {
            UsageStatsManager usageStats =
                    (UsageStatsManager) getSystemService(
                            USAGE_STATS_SERVICE
                    );

            long now = System.currentTimeMillis();

            if (usageStats != null) {
                UsageEvents events = usageStats.queryEvents(
                        lastCheckTime,
                        now
                );

                UsageEvents.Event event =
                        new UsageEvents.Event();

                while (events != null && events.hasNextEvent()) {
                    events.getNextEvent(event);

                    int eventType = event.getEventType();

                    if (eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                            (android.os.Build.VERSION.SDK_INT >= 29 &&
                            eventType == UsageEvents.Event.ACTIVITY_RESUMED)) {

                        lastForegroundPackage = event.getPackageName();
                    }
                }
            }

            lastCheckTime = now;

            if (lastForegroundPackage != null) {
                String minecraftPackage =
                        getSharedPreferences(
                                "VOXIC_SETTINGS",
                                MODE_PRIVATE
                        ).getString(
                                "MC_PACKAGE",
                                "com.mojang.minecraftpe"
                        );

                boolean minecraftOpen =
                        lastForegroundPackage.equals(minecraftPackage);

                if (minecraftOpen && !bubbleVisible) {
                    showBubble();
                }

                if (!minecraftOpen && bubbleVisible) {
                    closePopup();

                    if (bubble != null) {
                        windowManager.removeView(bubble);
                        bubble = null;
                    }

                    bubbleVisible = false;
                }
            }

            monitorHandler.postDelayed(this, 1000);
        }
    };

    monitorHandler.post(monitorRunnable);
}

private void showBubble() {
    if (bubble != null) return;

    TextView icon = new TextView(this);
    icon.setText("V");
    icon.setTextSize(22);
    icon.setTextColor(Color.WHITE);
    icon.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    icon.setGravity(Gravity.CENTER);
    icon.setBackground(bg(Color.rgb(45, 125, 255), 100));

    bubble = icon;

    WindowManager.LayoutParams p = params(58, 58);
    p.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
    p.x = 12;

    windowManager.addView(bubble, p);
    bubbleVisible = true;

    final float[] startX = new float[1];
    final float[] startY = new float[1];
    final int[] initialX = new int[1];
    final int[] initialY = new int[1];

    bubble.setOnTouchListener((view, event) -> {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX[0] = event.getRawX();
                startY[0] = event.getRawY();
                initialX[0] = p.x;
                initialY[0] = p.y;
                return true;

            case MotionEvent.ACTION_MOVE:
                p.x = initialX[0] +
                        (int) (startX[0] - event.getRawX());
                p.y = initialY[0] +
                        (int) (event.getRawY() - startY[0]);

                windowManager.updateViewLayout(bubble, p);
                return true;

            case MotionEvent.ACTION_UP:
                float dx = Math.abs(event.getRawX() - startX[0]);
                float dy = Math.abs(event.getRawY() - startY[0]);

                if (dx < 10 && dy < 10) {
                    if (isOpen) {
                        closePopup();
                    } else {
                        showPopup();
                    }
                }
                return true;
        }

        return false;
    });
}

    private void showPopup() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(18, 18, 18, 18);
        layout.setBackground(bg(Color.rgb(21, 25, 48), 22));

        TextView title = new TextView(this);
        title.setText("VOXIC FEATURES");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);

        layout.addView(title);

        String[] features = {
                "FPSx",
                "Clear Water",
                "Transparent Glass",
                "Custom Sky",
                "Minimal Particles",
                "Fullbright Mode",
                "Zoom Mod"
        };

        android.content.SharedPreferences prefs =
                getSharedPreferences("VOXIC_SETTINGS", MODE_PRIVATE);

        for (String feature : features) {
            Switch toggle = new Switch(this);
            toggle.setText(feature);
            toggle.setTextColor(Color.WHITE);
            toggle.setChecked(prefs.getBoolean(feature, false));

            toggle.setOnCheckedChangeListener((button, checked) ->
                    prefs.edit().putBoolean(feature, checked).apply()
            );

            layout.addView(toggle);
        }

        TextView close = new TextView(this);
        close.setText("CLOSE");
        close.setTextColor(Color.WHITE);
        close.setGravity(Gravity.CENTER);
        close.setPadding(12, 16, 12, 8);
        layout.addView(close);

        popup = layout;

        WindowManager.LayoutParams p =
                params(270, -2);

        p.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        p.x = 12;

        windowManager.addView(popup, p);

        close.setOnClickListener(v -> closePopup());

        isOpen = true;
    }

    private void closePopup() {
        if (popup != null) {
            windowManager.removeView(popup);
            popup = null;
        }

        isOpen = false;
    }

private android.graphics.drawable.GradientDrawable bg(int color, int radius) {
    android.graphics.drawable.GradientDrawable drawable =
            new android.graphics.drawable.GradientDrawable();
    drawable.setColor(color);
    drawable.setCornerRadius(radius);
    return drawable;
}

private WindowManager.LayoutParams params(int width, int height) {
    return new WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            android.graphics.PixelFormat.TRANSLUCENT
    );
}

   @Override
public void onDestroy() {
    super.onDestroy();

    if (monitorHandler != null && monitorRunnable != null) {
        monitorHandler.removeCallbacks(monitorRunnable);
    }

    closePopup();

    if (bubble != null) {
        windowManager.removeView(bubble);
        bubble = null;
    }

    bubbleVisible = false;
}

   @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
