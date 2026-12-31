package com.voxic.client;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.Toast;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private LinearLayout root;
    private LinearLayout content;
    private SharedPreferences prefs;

    private final int BG = Color.rgb(10, 12, 28);
    private final int CARD = Color.rgb(21, 25, 48);
    private final int BLUE = Color.rgb(45, 125, 255);
    private final int PURPLE = Color.rgb(130, 75, 255);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(155, 165, 190);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("VOXIC_SETTINGS", MODE_PRIVATE);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        setContentView(root);
        showHome();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void setup(String title) {
        root.removeAllViews();

        TextView header = text("V  VOXIC CLIENT", 21, WHITE);
        header.setPadding(20, 24, 20, 12);
        root.addView(header);

        TextView subtitle = text(title, 14, MUTED);
        subtitle.setPadding(20, 0, 20, 18);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(16, 8, 16, 20);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                -1, 0, 1
        ));
    }

    private void showHome() {
        setup("YOUR MINECRAFT EXPERIENCE");

        TextView welcome = text("WELCOME TO VOXIC", 23, WHITE);
        welcome.setPadding(8, 20, 8, 8);
        content.addView(welcome);

        TextView description = text(
                "Customize your Minecraft Bedrock experience.",
                13, MUTED
        );
        description.setPadding(8, 0, 8, 20);
        content.addView(description);

        addCard("LAUNCH MINECRAFT",
                "Open Minecraft Bedrock",
                BLUE, this::showMinecraftSelector);

        addCard("FEATURES",
                "Customize your client features",
                PURPLE, this::showFeatures);

        addCard("SETTINGS",
                "Manage packs and preferences",
                CARD, this::showSettings);

        TextView footer = text(
                "VOXIC CLIENT  •  BEDROCK EDITION",
                11, MUTED
        );
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 25, 0, 10);
        content.addView(footer);
    }

    private void addCard(String title, String description,
                         int color, Runnable action) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackground(bg(color, 22));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
params.setMargins(0, 8, 0, 8);

        TextView heading = text(title, 17, WHITE);
        TextView detail = text(description, 12, WHITE);

        card.addView(heading);
        card.addView(detail);

        card.setOnClickListener(v -> action.run());

        content.addView(card, params);
    }

    private void showFeatures() {
        setup("VOXIC CLIENT FEATURES");

        String[] features = {
                "Custom Textures",
                "FPSx",
                "Low Resolution",
                "Clear Water",
                "Transparent Glass",
                "Custom Sky",
                "Minimal Particles",
                "Fullbright Mode",
                "Zoom Mod"
        };

        for (String feature : features) {
            addFeature(feature);
        }

        addBackButton();
    }

    private void addFeature(String name) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(16, 15, 16, 15);
        card.setBackground(bg(CARD, 18));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 6, 0, 6);

        TextView label = text(name, 15, WHITE);

        Switch toggle = new Switch(this);
        toggle.setChecked(prefs.getBoolean(name, false));

        toggle.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(name, checked).apply()
        );

        card.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(toggle);

        content.addView(card, params);
    }

    private void addBackButton() {
        addCard("BACK TO HOME",
                "Return to dashboard",
                PURPLE, this::showHome);
    }
private void showSettings() {
        setup("VOXIC CLIENT SETTINGS");

addCard("ADD MODS",
        "Import Minecraft add-ons",
        CARD, () -> openPackPicker());

addCard("ADD TEXTURE PACKS",
        "Import custom resource packs",
        CARD, () -> openPackPicker());

        addCard("MANAGE PACKS",
                "Manage your imported packs",
                CARD, () -> showMessage("Pack manager coming soon"));

        addCard("ABOUT VOXIC",
                "Information about VOXIC CLIENT",
                CARD, () -> showMessage(
                        "VOXIC CLIENT\nMinecraft Bedrock companion app"
                ));

        addCard("RESET SETTINGS",
                "Turn off all feature switches",
                CARD, () -> {
                    prefs.edit().clear().apply();
                    showMessage("Settings reset!");
                    showFeatures();
                });

        addBackButton();
    }

private void openPackPicker() {
    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
    intent.setType("*/*");
    intent.addCategory(Intent.CATEGORY_OPENABLE);

    intent.putExtra(
            Intent.EXTRA_MIME_TYPES,
            new String[]{
                    "application/zip",
                    "application/octet-stream"
            }
    );

    startActivityForResult(intent, 1001);
}

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == 1001 &&
            resultCode == RESULT_OK &&
            data != null &&
            data.getData() != null) {

        android.net.Uri uri = data.getData();

        Intent importIntent = new Intent(Intent.ACTION_VIEW);
        importIntent.setDataAndType(uri, "application/zip");
        importIntent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        try {
            startActivity(
                    Intent.createChooser(
                            importIntent,
                            "Import Minecraft Pack"
                    )
            );
        } catch (Exception e) {
            showMessage("Import failed: " + e.getMessage());
        }
    }
}

private void showMinecraftSelector() {
    String[] options = {
            "Minecraft Original",
            "Minecraft Cracked",
            "Minecraft Patched"
    };

    String[] packages = {
            "com.mojang.minecraftpe",
            "",
            ""
    };

    new android.app.AlertDialog.Builder(this)
            .setTitle("SMART MC DETECTOR")
            .setItems(options, (dialog, which) -> {
                if (packages[which].isEmpty()) {
                    showMessage(
                            "Select the installed app package first!"
                    );
                    return;
                }

                prefs.edit()
                        .putString("MC_PACKAGE", packages[which])
                        .apply();

                launchMinecraft();
            })
            .setNegativeButton("CANCEL", null)
            .show();
}

   private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

private void launchMinecraft() {

    String packageName = prefs.getString(
            "MC_PACKAGE",
            "com.mojang.minecraftpe"
    );

    Intent intent = getPackageManager()
            .getLaunchIntentForPackage(packageName);

    if (intent == null) {
        showMessage("Minecraft app not found!");
        return;
    }

    if (android.os.Build.VERSION.SDK_INT >= 23 &&
            !android.provider.Settings.canDrawOverlays(this)) {

        Intent permissionIntent = new Intent(
                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:" + getPackageName())
        );

        startActivity(permissionIntent);
        showMessage("Allow VOXIC to display over other apps!");
        return;
    }

 android.app.AppOpsManager appOps =
            (android.app.AppOpsManager) getSystemService(
                    APP_OPS_SERVICE
            );

    int mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            getPackageName()
    );

    if (mode != android.app.AppOpsManager.MODE_ALLOWED) {
        Intent usageIntent = new Intent(
                android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS
        );

        startActivity(usageIntent);
        showMessage("Allow VOXIC Usage Access, then launch again!");
        return;
    }

    Intent serviceIntent =
            new Intent(this, FloatingMenuService.class);

    if (android.os.Build.VERSION.SDK_INT >= 26) {
        startForegroundService(serviceIntent);
    } else {
        startService(serviceIntent);
    }

    startActivity(intent);
  }
}
