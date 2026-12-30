package com.fundik;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MenuView {
    static { try { System.loadLibrary("wolve"); } catch (Throwable ignored) {} }
    public static native void toggleFeature(int id, boolean enable);
    public static native void actionButton(int actionId);

    public static void attach(final Activity act) {
        act.runOnUiThread(() -> {
            try {
                final FrameLayout root = (FrameLayout) act.getWindow().getDecorView();
                float dp = act.getResources().getDisplayMetrics().density;

                final TextView fmBtn = new TextView(act);
                fmBtn.setText("FM");
                fmBtn.setTextColor(Color.WHITE);
                fmBtn.setTextSize(15f);
                fmBtn.setTypeface(Typeface.DEFAULT_BOLD);
                fmBtn.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(Color.parseColor("#E53935"));
                circle.setStroke(4, Color.WHITE);
                fmBtn.setBackground(circle);
                int sz = (int)(50 * dp);
                final FrameLayout.LayoutParams btnP = new FrameLayout.LayoutParams(sz, sz);
                btnP.leftMargin = (int)(18 * dp); btnP.topMargin = (int)(18 * dp);
                fmBtn.setLayoutParams(btnP);

                final LinearLayout panel = new LinearLayout(act);
                panel.setOrientation(LinearLayout.VERTICAL);
                panel.setPadding((int)(16*dp), (int)(12*dp), (int)(16*dp), (int)(14*dp));
                panel.setVisibility(View.GONE);
                GradientDrawable pBg = new GradientDrawable();
                pBg.setCornerRadius(20 * dp);
                pBg.setColor(Color.parseColor("#F214141C"));
                pBg.setStroke((int)(2*dp), Color.parseColor("#E53935"));
                panel.setBackground(pBg);
                FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams((int)(350*dp), (int)(275*dp));
                pLp.gravity = Gravity.CENTER;
                panel.setLayoutParams(pLp);

                LinearLayout header = new LinearLayout(act);
                header.setGravity(Gravity.CENTER_VERTICAL);
                header.setPadding(0, 0, 0, (int)(10*dp));
                TextView title = new TextView(act);
                title.setText("FUNDIK MOD | v1.3.3");
                title.setTextColor(Color.parseColor("#FF5252"));
                title.setTextSize(15f);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
                header.addView(title);

                TextView closeX = new TextView(act);
                closeX.setText("✕");
                closeX.setTextColor(Color.WHITE);
                closeX.setTextSize(15f);
                closeX.setTypeface(Typeface.DEFAULT_BOLD);
                closeX.setGravity(Gravity.CENTER);
                GradientDrawable cBg = new GradientDrawable();
                cBg.setShape(GradientDrawable.OVAL);
                cBg.setColor(Color.parseColor("#E53935"));
                closeX.setBackground(cBg);
                closeX.setLayoutParams(new LinearLayout.LayoutParams((int)(30*dp), (int)(30*dp)));
                closeX.setOnClickListener(v -> { panel.setVisibility(View.GONE); fmBtn.setVisibility(View.VISIBLE); });
                header.addView(closeX);
                panel.addView(header);

                ScrollView scroll = new ScrollView(act);
                scroll.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
                LinearLayout list = new LinearLayout(act);
                list.setOrientation(LinearLayout.VERTICAL);
                scroll.addView(list);
                panel.addView(scroll);

                addToggle(act, list, "Бессмертие (God Mode)", 0, dp);
                addToggle(act, list, "Без скрипа полов", 1, dp);
                addToggle(act, list, "Boost FPS (Без теней)", 2, dp);
                addBtn(act, list, "+ Монеты (Нажми 5-10 раз)", "#2E7D32", dp, v -> {
                    actionButton(2);
                    Toast.makeText(act, "+ Монеты!", Toast.LENGTH_SHORT).show();
                });
                addBtn(act, list, "Мгновенный Рестарт игры", "#1565C0", dp, v -> {
                    Intent i = act.getPackageManager().getLaunchIntentForPackage(act.getPackageName());
                    if (i != null) { i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); act.startActivity(i); act.finish(); Runtime.getRuntime().exit(0); }
                });

                fmBtn.setOnTouchListener(new View.OnTouchListener() {
                    float dX, dY, sX, sY;
                    public boolean onTouch(View v, MotionEvent e) {
                        if (e.getAction() == MotionEvent.ACTION_DOWN) { sX = e.getRawX(); sY = e.getRawY(); dX = btnP.leftMargin - sX; dY = btnP.topMargin - sY; return true; }
                        if (e.getAction() == MotionEvent.ACTION_MOVE) { btnP.leftMargin = (int)(e.getRawX() + dX); btnP.topMargin = (int)(e.getRawY() + dY); fmBtn.setLayoutParams(btnP); return true; }
                        if (e.getAction() == MotionEvent.ACTION_UP) { if (Math.abs(e.getRawX() - sX) < 15 && Math.abs(e.getRawY() - sY) < 15) { fmBtn.setVisibility(View.GONE); panel.setVisibility(View.VISIBLE); } return true; }
                        return false;
                    }
                });
                root.addView(fmBtn);
                root.addView(panel);
            } catch (Throwable ignored) {}
        });
    }

    private static void addToggle(Context ctx, LinearLayout p, String txt, int id, float dp) {
        LinearLayout row = new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int)(4*dp), (int)(8*dp), (int)(4*dp), (int)(8*dp));
        TextView tv = new TextView(ctx);
        tv.setText(txt); tv.setTextColor(Color.WHITE); tv.setTextSize(14f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        Switch sw = new Switch(ctx);
        sw.setOnCheckedChangeListener((b, on) -> { try { toggleFeature(id, on); } catch (Throwable ignored) {} });
        row.addView(tv); row.addView(sw); p.addView(row);
    }

    private static void addBtn(Context ctx, LinearLayout p, String txt, String col, float dp, View.OnClickListener l) {
        Button b = new Button(ctx);
        b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(13f); b.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * dp); bg.setColor(Color.parseColor(col));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int)(38*dp));
        lp.topMargin = (int)(8*dp); b.setLayoutParams(lp);
        b.setOnClickListener(l); p.addView(b);
    }
}
