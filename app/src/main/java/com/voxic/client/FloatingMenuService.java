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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;

public class FloatingMenuService extends Service {

    private WindowManager windowManager;
    private View bubble;
    private View popup;
    private boolean isOpen = false;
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
}
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private WindowManager.LayoutParams params(int width, int height) {
        return new WindowManager.LayoutParams(
                width,
                height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
    }

    private void showBubble() {
        TextView icon = new TextView(this);
        icon.setText("V");
        icon.setTextSize(22);
        icon.setTextColor(Color.WHITE);
        icon.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(bg(Color.rgb(45, 125, 255), 100));

        bubble = icon;

        WindowManager.LayoutParams p =
                params(58, 58);

        p.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        p.x = 12;

        windowManager.addView(bubble, p);

        bubble.setOnClickListener(v -> {
            if (isOpen) {
                closePopup();
            } else {
                showPopup();
            }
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

    @Override
    public void onDestroy() {
        super.onDestroy();

        closePopup();

        if (bubble != null) {
            windowManager.removeView(bubble);
            bubble = null;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
