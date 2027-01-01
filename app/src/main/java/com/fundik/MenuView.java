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
    public static native void giveItemByIndex(int index);
    private static int itemCursor = 0;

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
                FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams((int)(320*dp), (int)(250*dp));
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

                final LinearLayout t1Box = new LinearLayout(act); t1Box.setOrientation(LinearLayout.VERTICAL);
                final LinearLayout t2Box = new LinearLayout(act); t2Box.setOrientation(LinearLayout.VERTICAL); t2Box.setVisibility(View.GONE);
                final LinearLayout t3Box = new LinearLayout(act); t3Box.setOrientation(LinearLayout.VERTICAL); t3Box.setVisibility(View.GONE);
                final LinearLayout t4Box = new LinearLayout(act); t4Box.setOrientation(LinearLayout.VERTICAL); t4Box.setVisibility(View.GONE);

                LinearLayout tabs = new LinearLayout(act); tabs.setPadding(0, 0, 0, (int)(8*dp));
                final TextView b1 = makeTab(act, "Игрок", true, dp);
                final TextView b2 = makeTab(act, "Предметы", false, dp);
                final TextView b3 = makeTab(act, "Побеги", false, dp);
                final TextView b4 = makeTab(act, "Разное", false, dp);
                tabs.addView(b1); tabs.addView(b2); tabs.addView(b3); tabs.addView(b4);
                panel.addView(tabs);

                View.OnClickListener tc = v -> {
                    styleTab(b1, v == b1, dp); styleTab(b2, v == b2, dp); styleTab(b3, v == b3, dp); styleTab(b4, v == b4, dp);
                    t1Box.setVisibility(v == b1 ? View.VISIBLE : View.GONE);
                    t2Box.setVisibility(v == b2 ? View.VISIBLE : View.GONE);
                    t3Box.setVisibility(v == b3 ? View.VISIBLE : View.GONE);
                    t4Box.setVisibility(v == b4 ? View.VISIBLE : View.GONE);
                };
                b1.setOnClickListener(tc); b2.setOnClickListener(tc); b3.setOnClickListener(tc); b4.setOnClickListener(tc);

                ScrollView sc = new ScrollView(act); sc.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
                LinearLayout box = new LinearLayout(act); box.setOrientation(LinearLayout.VERTICAL);
                box.addView(t1Box); box.addView(t2Box); box.addView(t3Box); box.addView(t4Box);
                sc.addView(box); panel.addView(sc);

                addToggle(act, t1Box, "Отключить Бабку (Бессмертие)", 0, dp);
                addBtn(act, t1Box, "В главное меню (Рестарт)", "#AD1457", dp, v -> actionButton(1));

                addBtn(act, t2Box, "Выдать следующий предмет (+1)", "#6A1B9A", dp, v -> {
                    giveItemByIndex(itemCursor++);
                    Toast.makeText(act, "Предмет #" + itemCursor + " в руках!", Toast.LENGTH_SHORT).show();
                });
                addBtn(act, t2Box, "Сбросить список предметов на #1", "#37474F", dp, v -> {
                    itemCursor = 0;
                    Toast.makeText(act, "Список сброшен", Toast.LENGTH_SHORT).show();
                });

                addBtn(act, t3Box, "Побег: Труба / Канализация", "#00838F", dp, v -> actionButton(4));
                addBtn(act, t3Box, "Побег: Главная дверь", "#1565C0", dp, v -> actionButton(6));
                addBtn(act, t3Box, "Побег: Машина (Гараж)", "#2E7D32", dp, v -> actionButton(3));
                addBtn(act, t3Box, "Побег: Робот (Лифт)", "#4527A0", dp, v -> actionButton(5));

                addBtn(act, t4Box, "+ Монеты (Нажми 5-10 раз)", "#7B1FA2", dp, v -> { actionButton(2); Toast.makeText(act, "+ Монеты!", Toast.LENGTH_SHORT).show(); });
                addBtn(act, t4Box, "Скрыть меню в иконку FM", "#455A64", dp, v -> { panel.setVisibility(View.GONE); fmBtn.setVisibility(View.VISIBLE); });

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

    private static TextView makeTab(Context ctx, String txt, boolean act, float dp) {
        TextView t = new TextView(ctx); t.setText(txt); t.setTextSize(11f); t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER); t.setSingleLine(true); t.setPadding(0, (int)(5*dp), 0, (int)(5*dp));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = (int)(2*dp); lp.rightMargin = (int)(2*dp); t.setLayoutParams(lp);
        styleTab(t, act, dp); return t;
    }

    private static void styleTab(TextView t, boolean act, float dp) {
        GradientDrawable bg = new GradientDrawable(); bg.setCornerRadius(8 * dp);
        bg.setColor(Color.parseColor(act ? "#7B1FA2" : "#1FFFFFFF"));
        t.setBackground(bg); t.setTextColor(act ? Color.WHITE : Color.parseColor("#CE93D8"));
    }

    private static void addToggle(Context ctx, LinearLayout p, String txt, int id, float dp) {
        LinearLayout r = new LinearLayout(ctx); r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding((int)(10*dp), (int)(7*dp), (int)(8*dp), (int)(7*dp));
        GradientDrawable rBg = new GradientDrawable(); rBg.setCornerRadius(10 * dp); rBg.setColor(Color.parseColor("#18FFFFFF"));
        r.setBackground(rBg);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2); rLp.bottomMargin = (int)(6 * dp); r.setLayoutParams(rLp);

        TextView tv = new TextView(ctx); tv.setText(txt); tv.setTextColor(Color.parseColor("#F3E5F5"));
        tv.setTextSize(12f); tv.setSingleLine(true); tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView b = new TextView(ctx); b.setText("ВЫКЛ"); b.setTextColor(Color.WHITE);
        b.setTextSize(10f); b.setTypeface(Typeface.DEFAULT_BOLD); b.setGravity(Gravity.CENTER);
        b.setPadding((int)(9*dp), (int)(3*dp), (int)(9*dp), (int)(3*dp));
        final GradientDrawable bBg = new GradientDrawable(); bBg.setCornerRadius(8 * dp); bBg.setColor(Color.parseColor("#424242"));
        b.setBackground(bBg);

        final boolean[] st = {false};
        r.setOnClickListener(v -> {
            st[0] = !st[0];
            try { toggleFeature(id, st[0]); } catch (Throwable ignored) {}
            b.setText(st[0] ? "ВКЛ" : "ВЫКЛ");
            bBg.setColor(Color.parseColor(st[0] ? "#9C27B0" : "#424242"));
        });
        r.addView(tv); r.addView(b); p.addView(r);
    }

    private static void addBtn(Context ctx, LinearLayout p, String txt, String col, float dp, View.OnClickListener l) {
        Button b = new Button(ctx); b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(12f);
        b.setAllCaps(false); b.setSingleLine(true); b.setPadding(0, 0, 0, 0);
        GradientDrawable bg = new GradientDrawable(); bg.setCornerRadius(10 * dp); bg.setColor(Color.parseColor(col));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int)(33*dp)); lp.bottomMargin = (int)(5*dp);
        b.setLayoutParams(lp); b.setOnClickListener(l); p.addView(b);
    }
}

