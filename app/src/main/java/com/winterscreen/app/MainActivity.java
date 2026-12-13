

package com.winterscreen.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.Color;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout layout;
    SharedPreferences prefs;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences("winter_settings", 0);

        getWindow().setStatusBarColor(0xFF081426);
        getWindow().setNavigationBarColor(0xFF081426);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF081426);

        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(28, 35, 28, 35);
        scroll.addView(layout);

        TextView title = new TextView(this);
        title.setText("❄ WINTER SCREEN");
        title.setTextColor(Color.WHITE);
        title.setTextSize(29);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 5);
        layout.addView(title);

        TextView sub = new TextView(this);
        sub.setText("YOUR WEATHER ATMOSPHERE");
        sub.setTextColor(0xFF8CCFFF);
        sub.setTextSize(12);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 30);
        layout.addView(sub);

        addSection(
            "❄ SNOWFALL",
            SnowService.class,
            "snow_alpha",
            "snow_amount",
            180,
            100
        );

        addSection(
            "🌧 RAIN",
            RainService.class,
            "rain_alpha",
            "rain_amount",
            140,
            120
        );

        TextView footer = new TextView(this);
        footer.setText("\nWINTER SCREEN 2.0\nSNOW • RAIN • NATURE");
        footer.setTextColor(0xFF8CCFFF);
        footer.setTextSize(13);
        footer.setGravity(Gravity.CENTER);
        layout.addView(footer);

        setContentView(scroll);
    }

    private void addSection(
        String name,
        Class<?> service,
        String alphaKey,
        String amountKey,
        int defaultAlpha,
        int defaultAmount
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(1);
        card.setPadding(20, 20, 20, 20);
        card.setBackgroundColor(0xFF142944);

        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, 10, 0, 15);
        layout.addView(card, cp);

        TextView heading = new TextView(this);
        heading.setText(name);
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(23);
        card.addView(heading);

        addSlider(card, "Transparency", alphaKey,
            defaultAlpha, 255);

        addSlider(card, "Effect amount", amountKey,
            defaultAmount, 200);

        Button start = new Button(this);
        start.setText("START EFFECT");
        card.addView(start);

        Button stop = new Button(this);
        stop.setText("STOP EFFECT");
        card.addView(stop);

        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
                return;
            }

            Intent i = new Intent(this, service);

            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(i);
            } else {
                startService(i);
            }
        });

        stop.setOnClickListener(v -> {
            stopService(new Intent(this, service));
        });
    }

    private void addSlider(
        LinearLayout card,
        String label,
        String key,
        int defaultValue,
        int max
    ) {

        TextView text = new TextView(this);
        text.setText(label + ": " +
            prefs.getInt(key, defaultValue));
        text.setTextColor(0xFFB9D9FF);
        text.setTextSize(14);
        text.setPadding(0, 15, 0, 0);
        card.addView(text);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max);
        seek.setProgress(prefs.getInt(key, defaultValue));
        card.addView(seek);

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(
                    SeekBar bar, int value, boolean user
                ) {
                    text.setText(label + ": " + value);
                    prefs.edit().putInt(key, value).apply();
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {}

                @Override
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );
    }
}
