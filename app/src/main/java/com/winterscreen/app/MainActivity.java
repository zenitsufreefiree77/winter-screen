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

        getWindow().setStatusBarColor(0xFF071426);
        getWindow().setNavigationBarColor(0xFF071426);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF071426);

        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24, 30, 24, 30);
        scroll.addView(layout);

        TextView title = new TextView(this);
        title.setText("❄ WINTER SCREEN");
        title.setTextColor(Color.WHITE);
        title.setTextSize(29);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR PERSONAL WINTER");
        subtitle.setTextColor(0xFF70C8FF);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 25);
        layout.addView(subtitle);

        addSection("❄ SNOW SETTINGS");

        addSlider("Размер снежинок", "snow_size", 8, 1, 20);
        addSlider("Количество снега", "snow_amount", 150, 10, 300);
        addSlider("Прозрачность", "snow_alpha", 180, 10, 255);
        addSlider("Скорость снега", "snow_speed_percent", 100, 10, 200);

        Button snowStart = button("❄ START SNOW");
        Button snowStop = button("STOP SNOW");

        snowStart.setOnClickListener(v -> startEffect(SnowService.class));
        snowStop.setOnClickListener(v -> stopEffect(SnowService.class));

        addSection("🌧 RAIN SETTINGS");

        addSlider("Прозрачность дождя", "rain_alpha", 140, 10, 255);
        addSlider("Количество капель", "rain_amount", 120, 10, 300);

        Button rainStart = button("🌧 START RAIN");
        Button rainStop = button("STOP RAIN");

        rainStart.setOnClickListener(v -> startEffect(RainService.class));
        rainStop.setOnClickListener(v -> stopEffect(RainService.class));

        addSection("🔊 WINTER SOUND");

        Switch sound = new Switch(this);
        sound.setText("Звуковое сопровождение");
        sound.setTextColor(Color.WHITE);
        sound.setTextSize(16);
        sound.setChecked(prefs.getBoolean("winter_sound", false));
        sound.setPadding(0, 15, 0, 15);
        sound.setOnCheckedChangeListener((v, checked) ->
            prefs.edit().putBoolean("winter_sound", checked).apply()
        );
        layout.addView(sound);


        addSection("⭐ CREATOR & COMMUNITY");

        Button support = button("⭐ ПОДДЕРЖАТЬ АВТОРА");
        support.setOnClickListener(v ->
            openTelegram("https://t.me/winterscreen"));

        Button channel = button("📢 TELEGRAM CHANNEL");
        channel.setOnClickListener(v ->
            openTelegram("https://t.me/winterscreen"));

        Button updates = button("🔄 ОБНОВЛЕНИЯ");
        updates.setOnClickListener(v ->
            openTelegram("https://t.me/winterscreen"));

        TextView footer = new TextView(this);
        footer.setText("\nWINTER SCREEN 1.2\nSNOW • RAIN • WINTER");
        footer.setTextColor(0xFF70C8FF);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 25, 0, 10);
        layout.addView(footer);

        setContentView(scroll);
    }

    void addSection(String name) {
        TextView t = new TextView(this);
        t.setText(name);
        t.setTextColor(0xFF70C8FF);
        t.setTextSize(19);
        t.setPadding(0, 24, 0, 10);
        layout.addView(t);
    }

    void addSlider(String name, String key, int def, int min, int max) {
        TextView label = new TextView(this);
        label.setTextColor(Color.WHITE);
        label.setTextSize(14);
        label.setPadding(0, 12, 0, 0);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(prefs.getInt(key, def) - min);

        label.setText(name + ": " + prefs.getInt(key, def));

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int value, boolean user) {
                    int actual = value + min;
                    label.setText(name + ": " + actual);
                    prefs.edit().putInt(key, actual).apply();
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            }
        );

        layout.addView(label);
        layout.addView(seek);
    }

    Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        layout.addView(b);
        return b;
    }


    void openTelegram(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть Telegram", Toast.LENGTH_SHORT).show();
        }
    }

    void startEffect(Class<?> service) {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(i);
            return;
        }

        Intent i = new Intent(this, service);

        if (Build.VERSION.SDK_INT >= 26)
            startForegroundService(i);
        else
            startService(i);
    }

    void stopEffect(Class<?> service) {
        stopService(new Intent(this, service));
    }
}
