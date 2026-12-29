package com.regenoff.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

/** Lets the owner pick the regen level that is applied now and at every start. */
public class MainActivity extends Activity {
    private TextView status;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);
        findViewById(R.id.btnOff).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { choose(0); } });
        findViewById(R.id.btnNormal).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { choose(1); } });
        findViewById(R.id.btnHigh).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { choose(2); } });
        findViewById(R.id.btnRefresh).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { refresh(); } });
        refresh();
    }

    private void choose(final int level) {
        getSharedPreferences(RegenService.PREFS, MODE_PRIVATE).edit()
                .putInt(RegenService.KEY_LEVEL, level).apply();
        new Thread(new Runnable() {
            @Override public void run() {
                final boolean ok = Bridge.setRegen(level);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        Toast.makeText(MainActivity.this,
                                ok ? "Sent - saved as start default" : "Bridge not reachable (is Driftwood running?)",
                                Toast.LENGTH_SHORT).show();
                        refresh();
                    }
                });
            }
        }).start();
    }

    private void refresh() {
        new Thread(new Runnable() {
            @Override public void run() {
                final int fb = Bridge.readRegenFeedback();
                final int saved = getSharedPreferences(RegenService.PREFS, MODE_PRIVATE)
                        .getInt(RegenService.KEY_LEVEL, RegenService.DEFAULT_LEVEL);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        status.setText("Applied at start: " + name(saved)
                                + "\nCar now: " + (fb < 0 ? "- (bridge not reachable)" : name(fb)));
                    }
                });
            }
        }).start();
    }

    private static String name(int l) {
        switch (l) {
            case 0: return "Off / Low";
            case 1: return "Normal";
            case 2: return "High";
            default: return String.valueOf(l);
        }
    }
}
