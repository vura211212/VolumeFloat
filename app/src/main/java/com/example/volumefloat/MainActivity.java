package com.example.volumefloat;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQ = 77;
    private static final String PREFS = "volume_float_settings";
    private static final String THEME_KEY = "theme_color";
    private static final String BUBBLE_KEY = "bubble_color";
    private static final int[] COLORS = {
        Color.rgb(235,238,244), Color.rgb(86,156,255), Color.rgb(177,119,255),
        Color.rgb(73,205,145), Color.rgb(255,160,75), Color.rgb(255,105,135)
    };
    private static final String[] COLOR_NAMES = {"Белый", "Синий", "Фиолетовый", "Зелёный", "Оранжевый", "Розовый"};
    private int bg = Color.rgb(12,14,18), card = Color.rgb(24,27,33), muted = Color.rgb(151,158,170), accent;
    private SharedPreferences prefs;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL)); return t;
    }
    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }
    private void loadColors() {
        accent = prefs.getInt(THEME_KEY, COLORS[0]);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadColors();
        showHome();
    }
    private LinearLayout makeRoot() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL); root.setPadding(dp(24), dp(30), dp(24), dp(18));
        root.setBackgroundColor(bg); return root;
    }
    private TextView heading(LinearLayout root, String value, int size) {
        TextView t = text(value, size, accent, true); LinearLayout.LayoutParams p = lp(-2,-2); p.topMargin = dp(9); root.addView(t,p); return t;
    }
    private void showHome() {
        loadColors(); getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        LinearLayout root = makeRoot();
        TextView eyebrow = text("AUDIO CONTROL",11,muted,true); eyebrow.setLetterSpacing(0.16f); root.addView(eyebrow);
        heading(root,"Volume Float",32);
        TextView subtitle = text("Управление мультимедийной громкостью",13,muted,false);
        LinearLayout.LayoutParams subLp=lp(-2,-2); subLp.topMargin=dp(7); root.addView(subtitle,subLp);
        Button settings = new Button(this); settings.setText("Настройки цвета"); settings.setAllCaps(false); settings.setTextColor(accent);
        settings.setBackground(shape(card,18)); LinearLayout.LayoutParams settingsLp=lp(190,44); settingsLp.topMargin=dp(18); root.addView(settings,settingsLp);
        root.addView(new View(this),new LinearLayout.LayoutParams(1,0,1f));
        LinearLayout action=new LinearLayout(this); action.setOrientation(LinearLayout.VERTICAL); action.setGravity(Gravity.CENTER_HORIZONTAL);
        action.setPadding(dp(18),dp(20),dp(18),dp(20)); action.setBackground(shape(card,22)); root.addView(action,lp(-1,-2));
        action.addView(text("Плавающая кнопка",17,accent,true));
        TextView detail=text("Перетаскивай значок по экрану и нажимай на него, чтобы изменить громкость игр, музыки и видео.",13,muted,false);
        detail.setGravity(Gravity.CENTER); detail.setLineSpacing(dp(3),1f); LinearLayout.LayoutParams detailLp=lp(-1,-2); detailLp.topMargin=dp(9); action.addView(detail,detailLp);
        Button start=new Button(this); start.setText("Включить"); start.setAllCaps(false); start.setTextSize(16); start.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        start.setTextColor(Color.rgb(18,20,24)); GradientDrawable circle=new GradientDrawable(); circle.setShape(GradientDrawable.OVAL); circle.setColor(accent);
        start.setBackground(circle); start.setGravity(Gravity.CENTER); start.setPadding(dp(8),dp(8),dp(8),dp(8));
        LinearLayout.LayoutParams startLp=lp(124,124); startLp.gravity=Gravity.CENTER_HORIZONTAL; startLp.topMargin=dp(22); action.addView(start,startLp);
        Button stop=new Button(this); stop.setText("Выключить"); stop.setAllCaps(false); stop.setTextSize(14); stop.setTextColor(accent); stop.setBackground(shape(Color.rgb(39,43,51),16));
        LinearLayout.LayoutParams stopLp=lp(160,48); stopLp.gravity=Gravity.CENTER_HORIZONTAL; stopLp.topMargin=dp(12); action.addView(stop,stopLp);
        root.addView(new View(this),new LinearLayout.LayoutParams(1,0,1f));
        TextView note=text("Звонки и будильник не затрагиваются",11,muted,false); note.setGravity(Gravity.CENTER); root.addView(note,lp(-1,-2));
        TextView by=text("by vovka",12,muted,true); by.setLetterSpacing(0.12f); by.setGravity(Gravity.CENTER); LinearLayout.LayoutParams byLp=lp(-1,-2); byLp.topMargin=dp(12); root.addView(by,byLp);
        setContentView(root);
        settings.setOnClickListener(v -> showSettings());
        start.setOnClickListener(v -> { if(Build.VERSION.SDK_INT>=23 && !Settings.canDrawOverlays(this)) {
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())); startActivityForResult(i,OVERLAY_REQ);
        } else startFloat(); });
        stop.setOnClickListener(v -> stopService(new Intent(this,FloatService.class)));
    }
    private void showSettings() {
        loadColors(); LinearLayout root=makeRoot();
        TextView back=text("‹  Назад",16,accent,true); back.setGravity(Gravity.CENTER_VERTICAL); root.addView(back,lp(-1,42)); back.setOnClickListener(v -> showHome());
        heading(root,"Настройки",30);
        TextView intro=text("Выбери оформление приложения и цвет плавающей кнопки.",14,muted,false);
        intro.setGravity(Gravity.CENTER); LinearLayout.LayoutParams introLp=lp(-1,-2); introLp.topMargin=dp(10); root.addView(intro,introLp);
        addPalette(root,"Цвет приложения",THEME_KEY,prefs.getInt(THEME_KEY,COLORS[0]));
        addPalette(root,"Цвет кнопки громкости",BUBBLE_KEY,prefs.getInt(BUBBLE_KEY,Color.rgb(37,42,51)));
        TextView hint=text("Изменения сохраняются автоматически. Если плавающая кнопка уже включена, выключи и включи её снова.",12,muted,false);
        hint.setGravity(Gravity.CENTER); LinearLayout.LayoutParams hintLp=lp(-1,-2); hintLp.topMargin=dp(26); root.addView(hint,hintLp);
        root.addView(new View(this),new LinearLayout.LayoutParams(1,0,1f));
        TextView by=text("by vovka",12,muted,true); by.setGravity(Gravity.CENTER); by.setLetterSpacing(0.12f); root.addView(by,lp(-1,-2));
        setContentView(root);
    }
    private void addPalette(LinearLayout root,String label,String key,int selected) {
        TextView title=text(label,17,accent,true); LinearLayout.LayoutParams titleLp=lp(-1,-2); titleLp.topMargin=dp(28); root.addView(title,titleLp);
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL); LinearLayout.LayoutParams rowLp=lp(-1,58); rowLp.topMargin=dp(12); root.addView(row,rowLp);
        int[] palette = key.equals(THEME_KEY) ? COLORS : new int[]{Color.rgb(37,42,51),Color.rgb(54,126,230),Color.rgb(133,82,210),Color.rgb(35,160,105),Color.rgb(220,126,45),Color.rgb(220,75,110)};
        for(int color:palette) {
            TextView swatch=new TextView(this); swatch.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{color,color}));
            GradientDrawable oval=new GradientDrawable(); oval.setShape(GradientDrawable.OVAL); oval.setColor(color); oval.setStroke(dp(color==selected?3:1),color==selected?Color.WHITE:Color.rgb(75,80,90)); swatch.setBackground(oval);
            LinearLayout.LayoutParams swatchLp=lp(38,38); swatchLp.rightMargin=dp(9); row.addView(swatch,swatchLp);
            swatch.setOnClickListener(v -> { prefs.edit().putInt(key,color).apply(); showSettings(); });
        }
    }
    private void startFloat() { Intent i=new Intent(this,FloatService.class); if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i); }
    @Override protected void onActivityResult(int req,int res,Intent data) { super.onActivityResult(req,res,data); if(req==OVERLAY_REQ && Settings.canDrawOverlays(this)) startFloat(); }
}
