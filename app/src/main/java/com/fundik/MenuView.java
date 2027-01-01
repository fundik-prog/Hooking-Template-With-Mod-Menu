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
import android.widget.TextView;
import android.widget.Toast;

public class MenuView {
    static { try { System.loadLibrary("wolve"); } catch (Throwable ignored) {} }
    public static native boolean toggleFeature(int id, boolean enable);
    public static native void actionButton(int actionId);

    public static void attach(final Activity act) {
        act.runOnUiThread(() -> {
            try {
                final FrameLayout root = (FrameLayout) act.getWindow().getDecorView();
                float dp = act.getResources().getDisplayMetrics().density;

                final TextView fmBtn = new TextView(act);
                fmBtn.setText("FM"); fmBtn.setTextColor(Color.WHITE); fmBtn.setTextSize(13f);
                fmBtn.setTypeface(Typeface.DEFAULT_BOLD); fmBtn.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.parseColor("#8E24AA"), Color.parseColor("#F06292")});
                circle.setShape(GradientDrawable.OVAL);
                circle.setStroke((int)(1.5f*dp), Color.parseColor("#F8BBD0"));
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
                pBg.setCornerRadius(18 * dp); pBg.setColor(Color.parseColor("#F2151320"));
                pBg.setStroke((int)(1.5f*dp), Color.parseColor("#CE93D8"));
                panel.setBackground(pBg);
                FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams((int)(305*dp), (int)(240*dp));
                pLp.gravity = Gravity.CENTER; panel.setLayoutParams(pLp);

                LinearLayout header = new LinearLayout(act);
                header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(0, 0, 0, (int)(6*dp));
                TextView title = new TextView(act);
                title.setText("✦ FUNDIK MOD • v1.3.3"); title.setTextColor(Color.parseColor("#F3E5F5"));
                title.setTextSize(13f); title.setTypeface(Typeface.DEFAULT_BOLD); title.setSingleLine(true);
                title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
                header.addView(title);

                TextView closeX = new TextView(act);
                closeX.setText("✕"); closeX.setTextColor(Color.parseColor("#F8BBD0"));
                closeX.setTextSize(12f); closeX.setTypeface(Typeface.DEFAULT_BOLD); closeX.setGravity(Gravity.CENTER);
                GradientDrawable cBg = new GradientDrawable();
                cBg.setShape(GradientDrawable.OVAL); cBg.setColor(Color.parseColor("#2AFFFFFF"));
                closeX.setBackground(cBg);
                closeX.setLayoutParams(new LinearLayout.LayoutParams((int)(24*dp), (int)(24*dp)));
                closeX.setOnClickListener(v -> { panel.setVisibility(View.GONE); fmBtn.setVisibility(View.VISIBLE); });
                header.addView(closeX); panel.addView(header);
                final LinearLayout tabPlayer = new LinearLayout(act); tabPlayer.setOrientation(LinearLayout.VERTICAL);
                final LinearLayout tabEscapes = new LinearLayout(act); tabEscapes.setOrientation(LinearLayout.VERTICAL); tabEscapes.setVisibility(View.GONE);
                final LinearLayout tabMisc = new LinearLayout(act); tabMisc.setOrientation(LinearLayout.VERTICAL); tabMisc.setVisibility(View.GONE);

                LinearLayout tabsBar = new LinearLayout(act); tabsBar.setPadding(0, 0, 0, (int)(8*dp));
                final TextView t1 = makeTab(act, "Игрок", true, dp);
                final TextView t2 = makeTab(act, "Побеги", false, dp);
                final TextView t3 = makeTab(act, "Разное", false, dp);
                tabsBar.addView(t1); tabsBar.addView(t2); tabsBar.addView(t3);
                panel.addView(tabsBar);

                View.OnClickListener tabClick = v -> {
                    styleTab(t1, v == t1, dp); styleTab(t2, v == t2, dp); styleTab(t3, v == t3, dp);
                    tabPlayer.setVisibility(v == t1 ? View.VISIBLE : View.GONE);
                    tabEscapes.setVisibility(v == t2 ? View.VISIBLE : View.GONE);
                    tabMisc.setVisibility(v == t3 ? View.VISIBLE : View.GONE);
                };
                t1.setOnClickListener(tabClick); t2.setOnClickListener(tabClick); t3.setOnClickListener(tabClick);

                ScrollView scroll = new ScrollView(act); scroll.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
                LinearLayout container = new LinearLayout(act); container.setOrientation(LinearLayout.VERTICAL);
                container.addView(tabPlayer); container.addView(tabEscapes); container.addView(tabMisc);
                scroll.addView(container); panel.addView(scroll);

                addPillToggle(act, tabPlayer, "Бессмертие (DisableCaught)", 0, dp);
                addBtn(act, tabPlayer, "В главное меню (Рестарт)", "#AD1457", dp, v -> actionButton(1));
                addBtn(act, tabEscapes, "Побег: Труба / Канализация", "#00838F", dp, v -> { actionButton(4); Toast.makeText(act, "Побег через трубу!", Toast.LENGTH_SHORT).show(); });
                addBtn(act, tabEscapes, "Побег: Машина (Гараж)", "#2E7D32", dp, v -> { actionButton(3); Toast.makeText(act, "Побег на машине!", Toast.LENGTH_SHORT).show(); });
                addBtn(act, tabEscapes, "Побег: Робот (Лифт)", "#4527A0", dp, v -> { actionButton(5); Toast.makeText(act, "Побег на роботе!", Toast.LENGTH_SHORT).show(); });
                addBtn(act, tabMisc, "+ Монеты (Нажми 5-10 раз)", "#6A1B9A", dp, v -> { actionButton(2); Toast.makeText(act, "+ Монеты!", Toast.LENGTH_SHORT).show(); });

                fmBtn.setOnTouchListener(new View.OnTouchListener() {
                    float dX, dY, sX, sY;
                    public boolean onTouch(View v, MotionEvent e) {
                        if (e.getAction() == MotionEvent.ACTION_DOWN) { sX = e.getRawX(); sY = e.getRawY(); dX = btnP.leftMargin - sX; dY = btnP.topMargin - sY; return true; }
                        if (e.getAction() == MotionEvent.ACTION_MOVE) { btnP.leftMargin = (int)(e.getRawX() + dX); btnP.topMargin = (int)(e.getRawY() + dY); fmBtn.setLayoutParams(btnP); return true; }
                        if (e.getAction() == MotionEvent.ACTION_UP) { if (Math.abs(e.getRawX() - sX) < 15 && Math.abs(e.getRawY() - sY) < 15) { fmBtn.setVisibility(View.GONE); panel.setVisibility(View.VISIBLE); } return true; }
                        return false;
                    }
                });
                root.addView(fmBtn); root.addView(panel);
            } catch (Throwable ignored) {}
        });
    }

    private static TextView makeTab(Context ctx, String txt, boolean active, float dp) {
        TextView t = new TextView(ctx); t.setText(txt); t.setTextSize(11.5f); t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER); t.setSingleLine(true); t.setPadding(0, (int)(5*dp), 0, (int)(5*dp));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = (int)(3*dp); lp.rightMargin = (int)(3*dp); t.setLayoutParams(lp);
        styleTab(t, active, dp); return t;
    }

    private static void styleTab(TextView t, boolean active, float dp) {
        GradientDrawable bg = new GradientDrawable(); bg.setCornerRadius(8 * dp);
        bg.setColor(Color.parseColor(active ? "#7B1FA2" : "#1FFFFFFF"));
        t.setBackground(bg); t.setTextColor(active ? Color.WHITE : Color.parseColor("#CE93D8"));
    }

    private static void addPillToggle(Context ctx, LinearLayout p, String txt, int id, float dp) {
        LinearLayout row = new LinearLayout(ctx); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int)(10*dp), (int)(7*dp), (int)(8*dp), (int)(7*dp));
        GradientDrawable rBg = new GradientDrawable(); rBg.setCornerRadius(10 * dp); rBg.setColor(Color.parseColor("#18FFFFFF"));
        row.setBackground(rBg);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2); rLp.bottomMargin = (int)(6 * dp); row.setLayoutParams(rLp);

        TextView tv = new TextView(ctx); tv.setText(txt); tv.setTextColor(Color.parseColor("#F3E5F5"));
        tv.setTextSize(12f); tv.setSingleLine(true); tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView badge = new TextView(ctx); badge.setText("ВЫКЛ"); badge.setTextColor(Color.WHITE);
        badge.setTextSize(10f); badge.setTypeface(Typeface.DEFAULT_BOLD); badge.setGravity(Gravity.CENTER);
        badge.setPadding((int)(9*dp), (int)(3*dp), (int)(9*dp), (int)(3*dp));
        final GradientDrawable bBg = new GradientDrawable(); bBg.setCornerRadius(8 * dp); bBg.setColor(Color.parseColor("#424242"));
        badge.setBackground(bBg);

        final boolean[] state = {false};
        row.setOnClickListener(v -> {
            state[0] = !state[0];
            try { toggleFeature(id, state[0]); } catch (Throwable ignored) {}
            badge.setText(state[0] ? "ВКЛ" : "ВЫКЛ");
            bBg.setColor(Color.parseColor(state[0] ? "#9C27B0" : "#424242"));
        });
        row.addView(tv); row.addView(badge); p.addView(row);
    }

    private static void addBtn(Context ctx, LinearLayout p, String txt, String col, float dp, View.OnClickListener l) {
        Button b = new Button(ctx); b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(12f);
        b.setAllCaps(false); b.setSingleLine(true); b.setPadding(0, 0, 0, 0);
        GradientDrawable bg = new GradientDrawable(); bg.setCornerRadius(10 * dp); bg.setColor(Color.parseColor(col));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int)(34*dp)); lp.bottomMargin = (int)(6*dp);
        b.setLayoutParams(lp); b.setOnClickListener(l); p.addView(b);
    }
}
