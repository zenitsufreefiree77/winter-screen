
package com.winterscreen.app;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import java.util.*;

public class RainService extends Service {

    WindowManager wm;
    RainView rainView;

    @Override
    public void onCreate() {
        super.onCreate();

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "winter", "Winter Screen",
                NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class)
                .createNotificationChannel(ch);
        }

        Notification n = new Notification.Builder(this, "winter")
            .setContentTitle("WINTER SCREEN")
            .setContentText("Rain is active 🌧")
            .setSmallIcon(android.R.drawable.ic_menu_gallery)
            .setOngoing(true).build();

        startForeground(78, n);

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        rainView = new RainView(this);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            -1, -1,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);

        wm.addView(rainView, p);
    }

    @Override
    public void onDestroy() {
        if (wm != null && rainView != null) {
            wm.removeView(rainView);
            rainView = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    class RainView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random random = new Random();
        ArrayList<Drop> drops = new ArrayList<>();

        class Drop {
            float x, y, speed, length;

            Drop(int w, int h) {
                x = random.nextFloat() * w;
                y = random.nextFloat() * h;
                speed = 12 + random.nextFloat() * 15;
                length = 15 + random.nextFloat() * 25;
            }
        }

        RainView(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            int w = getWidth();
            int h = getHeight();

            android.content.SharedPreferences pref =
                getSharedPreferences("winter_settings", 0);

            int alpha = pref.getInt("rain_alpha", 140);
            int amount = pref.getInt("rain_amount", 120);

            while (drops.size() < amount && w > 0)
                drops.add(new Drop(w, h));

            while (drops.size() > amount)
                drops.remove(drops.size() - 1);

            paint.setColor(Color.rgb(170, 210, 255));
            paint.setAlpha(alpha);
            paint.setStrokeWidth(2);
            paint.setStrokeCap(Paint.Cap.ROUND);

            for (Drop d : drops) {
                d.y += d.speed;
                d.x -= 2;

                if (d.y > h) {
                    d.y = -d.length;
                    d.x = random.nextFloat() * w;
                }

                if (d.x < 0) d.x = w;

                canvas.drawLine(
                    d.x, d.y,
                    d.x - 3, d.y + d.length,
                    paint);
            }

            postInvalidateDelayed(25);
        }
    }
}
