package com.example.volumefloat;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.media.AudioManager;

public class FloatService extends Service {
    private WindowManager wm;
    private View bubble, panel;
    private WindowManager.LayoutParams bubbleParams, panelParams;
    private AudioManager audio;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate() {
        super.onCreate();
        audio = (AudioManager)getSystemService(AUDIO_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("volume_float", "Volume Float", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
            Notification n = new Notification.Builder(this, "volume_float")
                .setContentTitle("Volume Float работает")
                .setContentText("Плавающая кнопка управления громкостью активна")
                .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off).build();
            startForeground(1, n);
        }
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        showBubble();
    }
    private int overlayType() {
        return Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
    }
    private void showBubble() {
        TextView b = new TextView(this);
        b.setText("♫");
        b.setTextSize(26);
        b.setTextColor(0xffffffff);
        b.setGravity(Gravity.CENTER);
        b.setBackground(makeBg(0xff2767d8));
        bubble = b;
        bubbleParams = new WindowManager.LayoutParams(dp(58), dp(58), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = dp(18); bubbleParams.y = dp(180);
        wm.addView(bubble, bubbleParams);
        final int[] start = new int[4];
        b.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                start[0] = bubbleParams.x; start[1] = bubbleParams.y;
                start[2] = (int)e.getRawX(); start[3] = (int)e.getRawY(); return true;
            }
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                bubbleParams.x = start[0] + (int)e.getRawX() - start[2];
                bubbleParams.y = start[1] + (int)e.getRawY() - start[3];
                wm.updateViewLayout(bubble, bubbleParams); return true;
            }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                int dx = Math.abs((int)e.getRawX()-start[2]), dy = Math.abs((int)e.getRawY()-start[3]);
                if (dx < dp(8) && dy < dp(8)) togglePanel();
                return true;
            }
            return true;
        });
    }
    private android.graphics.drawable.GradientDrawable makeBg(int color) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(40)); return d;
    }
    private void togglePanel() {
        if (panel != null) { wm.removeView(panel); panel = null; return; }
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(12), dp(16), dp(10));
        layout.setBackground(makeBg(0xee20242c));
        TextView label = new TextView(this);
        label.setTextColor(0xffffffff); label.setTextSize(16); label.setText("Мультимедийная громкость");
        layout.addView(label);
        SeekBar seek = new SeekBar(this);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        seek.setMax(max);
        seek.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        layout.addView(seek);
        TextView percent = new TextView(this);
        percent.setTextColor(0xffffffff);
        layout.addView(percent);
        updatePercent(percent, seek.getProgress(), max);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, p, 0);
                updatePercent(percent, p, max);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        panel = layout;
        panelParams = new WindowManager.LayoutParams(dp(260), WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(), WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = bubbleParams.x; panelParams.y = bubbleParams.y + dp(64);
        wm.addView(panel, panelParams);
    }
    private void updatePercent(TextView t, int p, int max) {
        t.setText(max == 0 ? "0%" : (p * 100 / max) + "%");
    }
    @Override public int onStartCommand(Intent i, int flags, int id) { return START_STICKY; }
    @Override public void onDestroy() {
        if (panel != null) wm.removeView(panel);
        if (bubble != null) wm.removeView(bubble);
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
