package com.winterscreen.app;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class SnowService extends Service {

    private WindowManager wm;
    private SnowView snowView;

    @Override
    public void onCreate() {
        super.onCreate();

        createNotification();

        startForeground(77, new Notification.Builder(this, "winter")
            .setContentTitle("WINTER SCREEN")
            .setContentText("Snowfall is active ❄")
            .setSmallIcon(android.R.drawable.ic_menu_gallery)
            .setOngoing(true)
            .build());

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        snowView = new SnowView(this);

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            );

        wm.addView(snowView, params);
    }

    private void createNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                "winter",
                "Winter Screen",
                NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager =
                getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        if (wm != null && snowView != null) {
            wm.removeView(snowView);
            snowView = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    class SnowView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random random = new Random();
        ArrayList<Flake> flakes = new ArrayList<>();

        class Flake {
            float x, y, radius, speed, drift, phase;
            int alpha;

            Flake(int width, int height) {
                x = random.nextFloat() * width;
                y = random.nextFloat() * height;
                radius = 4 + random.nextFloat() * 12;
                speed = 1 + random.nextFloat() * 3;
                drift = 0.5f + random.nextFloat() * 1.5f;
                phase = random.nextFloat() * 6.28f;
                alpha = 130 + random.nextInt(126);
            }
        }

        SnowView(Context context) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            int width = getWidth();
            int height = getHeight();

            if (flakes.isEmpty() && width > 0) {
                for (int i = 0; i < 65; i++) {
                    flakes.add(new Flake(width, height));
                }
            }

            for (Flake f : flakes) {
                f.y += f.speed;
                f.x += (float)Math.sin(f.phase) * f.drift;
                f.phase += 0.015f;

                if (f.y > height + 30) {
                    f.y = -30;
                    f.x = random.nextFloat() * width;
                }

                if (f.x < -30) f.x = width + 30;
                if (f.x > width + 30) f.x = -30;

                drawFlake(canvas, f);
            }

            postInvalidateDelayed(25);
        }

        private void drawFlake(Canvas canvas, Flake f) {
            paint.setColor(Color.WHITE);
            paint.setAlpha(f.alpha);
            paint.setStyle(Paint.Style.FILL);

            float r = f.radius;

            // Пушистые снежные хлопья
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                float dx = (float)Math.cos(angle) * r * 0.55f;
                float dy = (float)Math.sin(angle) * r * 0.55f;

                canvas.drawCircle(
                    f.x + dx,
                    f.y + dy,
                    r * 0.55f,
                    paint
                );
            }

            canvas.drawCircle(f.x, f.y, r * 0.65f, paint);
        }
    }
}
