package com.winterscreen.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(35, 60, 35, 35);
        layout.setBackgroundColor(0xFF101827);

        TextView title = new TextView(this);
        title.setText("❄ WINTER SCREEN");
        title.setTextColor(-1);
        title.setTextSize(30);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("BIG FLUFFY SNOW");
        subtitle.setTextColor(0xFFB8DFFF);
        subtitle.setTextSize(16);
        layout.addView(subtitle);

        Button start = new Button(this);
        start.setText("START SNOWFALL ❄");
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("STOP SNOWFALL");
        layout.addView(stop);

        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            } else {
                startForegroundService(
                    new Intent(this, SnowService.class)
                );
            }
        });

        stop.setOnClickListener(v -> {
            stopService(new Intent(this, SnowService.class));
        });

        setContentView(layout);
    }
}
