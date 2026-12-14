
package com.winterscreen.app;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.media.MediaPlayer;
import java.util.*;

public class SnowService extends Service {

    static final String PREF = "winter_settings";
    WindowManager wm;
    SnowView snowView;
    MediaPlayer soundPlayer;

    @Override
    public void onCreate() {
        super.onCreate();

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                "winter", "Winter Screen",
                NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }

        Notification n = new Notification.Builder(this, "winter")
            .setContentTitle("WINTER SCREEN")
            .setContentText("Snowfall is active ❄")
            .setSmallIcon(android.R.drawable.ic_menu_gallery)
            .setOngoing(true).build();

        startForeground(77, n);

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        snowView = new SnowView(this);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            -1, -1,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);

        wm.addView(snowView, p);
    }

    void syncSound(boolean enabled) {
        if (enabled) {
            if (soundPlayer == null) {
                soundPlayer = MediaPlayer.create(this, R.raw.winter_wind);
                if (soundPlayer != null) {
                    soundPlayer.setLooping(true);
                    soundPlayer.setVolume(0.35f, 0.35f);
                    soundPlayer.start();
                }
            }
        } else if (soundPlayer != null) {
            soundPlayer.release();
            soundPlayer = null;
        }
    }

    @Override
    public void onDestroy() {
        if (soundPlayer != null) {
            soundPlayer.release();
            soundPlayer = null;
        }
        if (wm != null && snowView != null) {
            wm.removeView(snowView);
            snowView = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    class SnowView extends View {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random random = new Random();
        ArrayList<Flake> flakes = new ArrayList<>();

        int alpha = 180;
        int amount = 100;
        float speedMultiplier = 1f;

        class Flake {
            float x, y, r, speed, drift, phase;

            Flake(int w, int h) {
                x = random.nextFloat() * w;
                y = random.nextFloat() * h;
                r = 1 + random.nextFloat() * 19;
                speed = 1 + random.nextFloat() * 3;
                drift = random.nextFloat() * 2;
                phase = random.nextFloat() * 6.28f;
            }
        }

        SnowView(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            int w = getWidth(), h = getHeight();
            android.content.SharedPreferences pref =
                getSharedPreferences(PREF, 0);

            alpha = pref.getInt("snow_alpha", 180);
            amount = pref.getInt("snow_amount", 100);
            speedMultiplier = pref.getInt("snow_speed_percent", 100) / 100f;
            SnowService.this.syncSound(pref.getBoolean("winter_sound", false));

            while (flakes.size() < amount && w > 0)
                flakes.add(new Flake(w, h));

            while (flakes.size() > amount)
                flakes.remove(flakes.size() - 1);

            for (Flake f : flakes) {
                f.y += f.speed * speedMultiplier;
                f.x += (float)Math.sin(f.phase) * f.drift;
                f.phase += 0.015f;

                if (f.y > h + 30) {
                    f.y = -30;
                    f.x = random.nextFloat() * w;
                }

                paint.setColor(Color.WHITE);
                paint.setAlpha(alpha);
                paint.setStyle(Paint.Style.FILL);

                float r = f.r * pref.getInt("snow_size", 8) / 8f;
                for (int j = 0; j < 8; j++) {
                    double a = j * Math.PI / 4;
                    c.drawCircle(
                        f.x + (float)Math.cos(a) * r * .55f,
                        f.y + (float)Math.sin(a) * r * .55f,
                        r * .55f, paint);
                }
                c.drawCircle(f.x, f.y, r * .65f, paint);
            }

            postInvalidateDelayed(25);
        }
    }
}







