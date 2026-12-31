package com.fundik;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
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
                fmBtn.setTextSize(13f);
                fmBtn.setTypeface(Typeface.DEFAULT_BOLD);
                fmBtn.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.parseColor("#9C6ADE"), Color.parseColor("#EC6F9E")});
                circle.setShape(GradientDrawable.OVAL);
                circle.setStroke((int)(1.5f*dp), Color.parseColor("#F3E5F5"));
                fmBtn.setBackground(circle);
                int sz = (int)(42 * dp);
                final FrameLayout.LayoutParams btnP = new FrameLayout.LayoutParams(sz, sz);
                btnP.leftMargin = (int)(16 * dp); btnP.topMargin = (int)(16 * dp);
                fmBtn.setLayoutParams(btnP);

                final LinearLayout panel = new LinearLayout(act);
                panel.setOrientation(LinearLayout.VERTICAL);
                panel.setPadding((int)(14*dp), (int)(10*dp), (int)(14*dp), (int)(12*dp));
                panel.setVisibility(View.GONE);
                GradientDrawable pBg = new GradientDrawable();
                pBg.setCornerRadius(18 * dp);
                pBg.setColor(Color.parseColor("#EB181624"));
                pBg.setStroke((int)(1.5f*dp), Color.parseColor("#B388FF"));
                panel.setBackground(pBg);
                FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams((int)(275*dp), (int)(225*dp));
                pLp.gravity = Gravity.CENTER;
                panel.setLayoutParams(pLp);

                LinearLayout header = new LinearLayout(act);
                header.setGravity(Gravity.CENTER_VERTICAL);
                header.setPadding(0, 0, 0, (int)(8*dp));
                TextView title = new TextView(act);
                title.setText("✦ FUNDIK MOD");
                title.setTextColor(Color.parseColor("#E1BEE7"));
                title.setTextSize(13.5f);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
                header.addView(title);

                TextView closeX = new TextView(act);
                closeX.setText("✕");
                closeX.setTextColor(Color.parseColor("#F8BBD0"));
                closeX.setTextSize(12f);
                closeX.setTypeface(Typeface.DEFAULT_BOLD);
                closeX.setGravity(Gravity.CENTER);
                GradientDrawable cBg = new GradientDrawable();
                cBg.setShape(GradientDrawable.OVAL);
                cBg.setColor(Color.parseColor("#33FFFFFF"));
                closeX.setBackground(cBg);
                closeX.setLayoutParams(new LinearLayout.LayoutParams((int)(24*dp), (int)(24*dp)));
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
                addToggle(act, list, "Тихие шаги (Без скрипа)", 1, dp);
                addToggle(act, list, "Boost FPS (Без теней)", 2, dp);
                addBtn(act, list, "+ Монеты (Нажми 5-10 раз)", "#5E35B1", dp, v -> {
                    actionButton(2);
                    Toast.makeText(act, "+ Монеты!", Toast.LENGTH_SHORT).show();
                });
                addBtn(act, list, "Перезагрузить экран", "#AD1457", dp, v -> act.recreate());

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
        row.setPadding((int)(10*dp), (int)(5*dp), (int)(8*dp), (int)(5*dp));
        GradientDrawable rBg = new GradientDrawable();
        rBg.setCornerRadius(10 * dp);
        rBg.setColor(Color.parseColor("#18FFFFFF"));
        row.setBackground(rBg);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
        rLp.bottomMargin = (int)(5 * dp);
        row.setLayoutParams(rLp);

        TextView tv = new TextView(ctx);
        tv.setText(txt); tv.setTextColor(Color.parseColor("#F3E5F5")); tv.setTextSize(12.5f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        Switch sw = new Switch(ctx);
        sw.setScaleX(0.85f); sw.setScaleY(0.85f);
        sw.setOnCheckedChangeListener((b, on) -> { try { toggleFeature(id, on); } catch (Throwable ignored) {} });
        row.addView(tv); row.addView(sw); p.addView(row);
    }

    private static void addBtn(Context ctx, LinearLayout p, String txt, String col, float dp, View.OnClickListener l) {
        Button b = new Button(ctx);
        b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(12f); b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(10 * dp); bg.setColor(Color.parseColor(col));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int)(32*dp));
        lp.topMargin = (int)(4*dp); b.setLayoutParams(lp);
        b.setOnClickListener(l); p.addView(b);
    }
}
