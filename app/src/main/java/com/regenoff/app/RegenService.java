package com.regenoff.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

/**
 * Foreground service started at boot. Waits for the Driftwood bridge to come up,
 * then applies the saved regen level a few times over ~30 s to beat whatever sets
 * regen back to High at startup, then stops.
 */
public class RegenService extends Service {
    public static final String PREFS = "regenoff";
    public static final String KEY_LEVEL = "level";   // 0 Off/Low, 1 Normal, 2 High
    public static final int DEFAULT_LEVEL = 0;
    private static final String CH = "regenoff";

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, notification("Applying regen setting after start..."));
        final int level = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(KEY_LEVEL, DEFAULT_LEVEL);
        new Thread(new Runnable() {
            @Override public void run() {
                try { apply(level); } finally { stopSelf(); }
            }
        }, "regen-apply").start();
        return START_NOT_STICKY;
    }

    private void apply(int level) {
        boolean up = false;
        for (int i = 0; i < 60 && !up; i++) {       // wait up to ~2 min for the bridge
            if (Bridge.setRegen(level)) up = true; else sleep(2000);
        }
        if (!up) return;
        for (int i = 0; i < 10; i++) {              // re-apply for ~30 s to win against the boot-time reset
            Bridge.setRegen(level);
            sleep(3000);
        }
    }

    private static void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) {} }

    private Notification notification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(new NotificationChannel(CH, "Regen Off", NotificationManager.IMPORTANCE_MIN));
        }
        Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this, CH) : new Notification.Builder(this);
        return b.setContentTitle("Regen Off")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_stat)
                .build();
    }

    public static void start(Context ctx) {
        Intent i = new Intent(ctx, RegenService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ctx.startForegroundService(i); else ctx.startService(i);
    }
}
