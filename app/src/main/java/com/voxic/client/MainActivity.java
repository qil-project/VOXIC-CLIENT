package com.voxic.client;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

int background = Color.rgb(12, 14, 25);
int card = Color.rgb(25, 29, 48);
int blue = Color.rgb(90, 140, 255);
int white = Color.WHITE;

LinearLayout layout;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(24, 35, 24, 24);
    layout.setBackgroundColor(background);

    TextView logo = new TextView(this);
    logo.setText("V");
    logo.setTextColor(blue);
    logo.setTextSize(42);
    logo.setTypeface(Typeface.DEFAULT_BOLD);
    logo.setGravity(Gravity.CENTER);

    TextView title = new TextView(this);
    title.setText("VOXIC CLIENT");
    title.setTextColor(white);
    title.setTextSize(27);
    title.setTypeface(Typeface.DEFAULT_BOLD);
    title.setGravity(Gravity.CENTER);

    TextView subtitle = new TextView(this);
    subtitle.setText("LIGHTWEIGHT BEDROCK EXPERIENCE");
    subtitle.setTextColor(Color.LTGRAY);
    subtitle.setTextSize(11);
    subtitle.setGravity(Gravity.CENTER);

    layout.addView(logo);
    layout.addView(title);
    layout.addView(subtitle);

    addSpace(35);

    TextView status = new TextView(this);
    status.setText("  ●  VOXIC SYSTEM READY");
    status.setTextColor(Color.rgb(80, 220, 150));
    status.setTextSize(13);
    layout.addView(status);

    addSpace(25);

    TextView launch = createButton("LAUNCH MINECRAFT");
    launch.setBackgroundColor(blue);
    launch.setTextColor(white);

    launch.setOnClickListener(v -> launchMinecraft());

    layout.addView(launch);

    addSpace(18);

    TextView features = createButton("FEATURES     →");
    features.setOnClickListener(v ->
        Toast.makeText(this, "Features menu coming soon!", Toast.LENGTH_SHORT).show()
    );
    layout.addView(features);

    addSpace(12);

    TextView settings = createButton("SETTINGS     →");
    settings.setOnClickListener(v ->
        Toast.makeText(this, "Settings menu coming soon!", Toast.LENGTH_SHORT).show()
    );
    layout.addView(settings);

    addSpace(35);

    TextView version = new TextView(this);
    version.setText("VOXIC CLIENT  •  VERSION 1.0");
    version.setTextColor(Color.GRAY);
    version.setTextSize(11);
    version.setGravity(Gravity.CENTER);

    layout.addView(version);

    setContentView(layout);
}

private TextView createButton(String text) {
    TextView button = new TextView(this);
    button.setText(text);
    button.setTextColor(white);
    button.setTextSize(15);
    button.setTypeface(Typeface.DEFAULT_BOLD);
    button.setGravity(Gravity.CENTER);
    button.setPadding(15, 20, 15, 20);
    button.setBackgroundColor(card);
    return button;
}

private void addSpace(int height) {
    View space = new View(this);
    layout.addView(space, new LinearLayout.LayoutParams(
        1, height
    ));
}

private void launchMinecraft() {
    Intent intent = getPackageManager()
        .getLaunchIntentForPackage("com.mojang.minecraftpe");

    if (intent != null) {
        startActivity(intent);
    } else {
        Toast.makeText(this,
            "Minecraft Bedrock not found!",
            Toast.LENGTH_LONG).show();
    }
}

}
