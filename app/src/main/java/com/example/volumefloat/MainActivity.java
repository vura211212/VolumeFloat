package com.example.volumefloat;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQ = 77;
    private final int bg = Color.rgb(12, 14, 18);
    private final int card = Color.rgb(24, 27, 33);
    private final int muted = Color.rgb(151, 158, 170);
    private final int accent = Color.rgb(235, 238, 244);

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }
    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(30), dp(24), dp(18));
        root.setBackgroundColor(bg);

        TextView eyebrow = text("AUDIO CONTROL", 11, muted, true);
        eyebrow.setLetterSpacing(0.16f);
        root.addView(eyebrow);

        TextView title = text("Volume Float", 32, accent, true);
        LinearLayout.LayoutParams titleLp = lp(-2, -2);
        titleLp.topMargin = dp(9);
        root.addView(title, titleLp);

        TextView subtitle = text("Управление мультимедийной громкостью", 13, muted, false);
        LinearLayout.LayoutParams subLp = lp(-2, -2);
        subLp.topMargin = dp(7);
        root.addView(subtitle, subLp);

        // Flexible space keeps the primary action around the middle of the screen.
        root.addView(new android.view.View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        LinearLayout action = new LinearLayout(this);
        action.setOrientation(LinearLayout.VERTICAL);
        action.setGravity(Gravity.CENTER_HORIZONTAL);
        action.setPadding(dp(18), dp(20), dp(18), dp(20));
        action.setBackground(shape(card, 22));
        root.addView(action, lp(-1, -2));

        TextView section = text("Плавающая кнопка", 17, accent, true);
        action.addView(section);

        TextView detail = text("Перетаскивай значок по экрану и нажимай на него, чтобы изменить громкость игр, музыки и видео.", 13, muted, false);
        detail.setGravity(Gravity.CENTER);
        detail.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams detailLp = lp(-1, -2);
        detailLp.topMargin = dp(9);
        action.addView(detail, detailLp);

        Button start = new Button(this);
        start.setText("Включить");
        start.setAllCaps(false);
        start.setTextSize(16);
        start.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        start.setTextColor(Color.rgb(18, 20, 24));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(accent);
        start.setBackground(circle);
        start.setGravity(Gravity.CENTER);
        start.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams startLp = lp(124, 124);
        startLp.gravity = Gravity.CENTER_HORIZONTAL;
        startLp.topMargin = dp(22);
        action.addView(start, startLp);

        Button stop = new Button(this);
        stop.setText("Выключить");
        stop.setAllCaps(false);
        stop.setTextSize(14);
        stop.setTextColor(accent);
        stop.setBackground(shape(Color.rgb(39, 43, 51), 16));
        LinearLayout.LayoutParams stopLp = lp(160, 48);
        stopLp.gravity = Gravity.CENTER_HORIZONTAL;
        stopLp.topMargin = dp(12);
        action.addView(stop, stopLp);

        root.addView(new android.view.View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        TextView note = text("Звонки и будильник не затрагиваются", 11, muted, false);
        note.setGravity(Gravity.CENTER);
        root.addView(note, lp(-1, -2));

        TextView by = text("by vovka", 12, muted, true);
        by.setLetterSpacing(0.12f);
        by.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams byLp = lp(-1, -2);
        byLp.topMargin = dp(12);
        root.addView(by, byLp);

        setContentView(root);

        start.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivityForResult(i, OVERLAY_REQ);
            } else startFloat();
        });
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatService.class)));
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == OVERLAY_REQ && Settings.canDrawOverlays(this)) startFloat();
    }
    private void startFloat() {
        Intent i = new Intent(this, FloatService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
    }
}
