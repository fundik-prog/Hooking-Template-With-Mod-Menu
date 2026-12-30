package com.fundik;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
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
    static {
        try { System.loadLibrary("wolve"); } catch (Throwable ignored) {}
    }

    public static native void toggleFeature(int id, boolean enable);
    public static native void actionButton(int actionId);

    public static void attach(final Activity act) {
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final FrameLayout root = (FrameLayout) act.getWindow().getDecorView();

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

                    float dp = act.getResources().getDisplayMetrics().density;
                    int size = (int) (50 * dp);
                    final FrameLayout.LayoutParams btnParams = new FrameLayout.LayoutParams(size, size);
                    btnParams.leftMargin = (int) (18 * dp);
                    btnParams.topMargin = (int) (18 * dp);
                    fmBtn.setLayoutParams(btnParams);

                    final LinearLayout panel = new LinearLayout(act);
                    panel.setOrientation(LinearLayout.VERTICAL);
                    panel.setPadding((int)(16*dp), (int)(12*dp), (int)(16*dp), (int)(14*dp));
                    panel.setVisibility(View.GONE);

                    GradientDrawable panelBg = new GradientDrawable();
                    panelBg.setCornerRadius(20 * dp);
                    panelBg.setColor(Color.parseColor("#F214141C"));
                    panelBg.setStroke((int)(2*dp), Color.parseColor("#E53935"));
                    panel.setBackground(panelBg);

                    int panelW = (int) (350 * dp);
                    int panelH = (int) (275 * dp);
                    FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(panelW, panelH);
                    panelParams.gravity = Gravity.CENTER;
                    panel.setLayoutParams(panelParams);

                    LinearLayout header = new LinearLayout(act);
                    header.setOrientation(LinearLayout.HORIZONTAL);
                    header.setGravity(Gravity.CENTER_VERTICAL);
                    header.setPadding(0, 0, 0, (int)(10*dp));

                    TextView title = new TextView(act);
                    title.setText("FUNDIK MOD | v1.3.3");
                    title.setTextColor(Color.parseColor("#FF5252"));
                    title.setTextSize(15f);
                    title.setTypeface(Typeface.DEFAULT_BOLD);
                    title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    header.addView(title);

                    TextView closeX = new TextView(act);
                    closeX.setText("✕");
                    closeX.setTextColor(Color.WHITE);
                    closeX.setTextSize(15f);
                    closeX.setTypeface(Typeface.DEFAULT_BOLD);
                    closeX.setGravity(Gravity.CENTER);
                    GradientDrawable closeBg = new GradientDrawable();
                    closeBg.setShape(GradientDrawable.OVAL);
                    closeBg.setColor(Color.parseColor("#E53935"));
                    closeX.setBackground(closeBg);
                    int closeSize = (int) (30 * dp);
                    closeX.setLayoutParams(new LinearLayout.LayoutParams(closeSize, closeSize));
                    closeX.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            panel.setVisibility(View.GONE);
                            fmBtn.setVisibility(View.VISIBLE);
                        }
                    });
                    header.addView(closeX);
                    panel.addView(header);

                    ScrollView scroll = new ScrollView(act);
                    scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    LinearLayout list = new LinearLayout(act);
                    list.setOrientation(LinearLayout.VERTICAL);
                    scroll.addView(list);
                    panel.addView(scroll);

                    addToggle(act, list, "Бессмертие (God Mode)", 0, dp);
                    addToggle(act, list, "Без скрипа полов", 1, dp);
                    addToggle(act, list, "Boost FPS (Без теней)", 2, dp);

                    addActionBtn(act, list, "+ Монеты (Нажми 5-10 раз)", "#2E7D32", 2, dp);
                    addActionBtn(act, list, "Мгновенный Рестарт", "#1565C0", 1, dp);

                    fmBtn.setOnTouchListener(new View.OnTouchListener() {
                        float dX, dY, startX, startY;
                        @Override
                        public boolean onTouch(View v, MotionEvent event) {
                            switch (event.getAction()) {
                                case MotionEvent.ACTION_DOWN:
                                    startX = event.getRawX();
                                    startY = event.getRawY();
                                    dX = btnParams.leftMargin - startX;
                                    dY = btnParams.topMargin - startY;
                                    return true;
                                case MotionEvent.ACTION_MOVE:
                                    btnParams.leftMargin = (int) (event.getRawX() + dX);
                                    btnParams.topMargin = (int) (event.getRawY() + dY);
                                    fmBtn.setLayoutParams(btnParams);
                                    return true;
                                case MotionEvent.ACTION_UP:
                                    if (Math.abs(event.getRawX() - startX) < 15 && Math.abs(event.getRawY() - startY) < 15) {
                                        fmBtn.setVisibility(View.GONE);
                                        panel.setVisibility(View.VISIBLE);
                                    }
                                    return true;
                            }
                            return false;
                        }
                    });

                    root.addView(fmBtn);
                    root.addView(panel);
                } catch (Throwable ignored) {}
            }
        });
    }

    private static void addToggle(Context ctx, LinearLayout parent, String label, final int id, float dp) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int)(4*dp), (int)(8*dp), (int)(4*dp), (int)(8*dp));

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(14f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv);

        Switch sw = new Switch(ctx);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                try { toggleFeature(id, isChecked); } catch (Throwable ignored) {}
            }
        });
        row.addView(sw);
        parent.addView(row);
    }

    private static void addActionBtn(final Context ctx, LinearLayout parent, String label, String colorHex, final int actionId, float dp) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * dp);
        bg.setColor(Color.parseColor(colorHex));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int)(38*dp));
        lp.topMargin = (int)(8*dp);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    actionButton(actionId);
                    Toast.makeText(ctx, "Выполнено!", Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            }
        });
        parent.addView(btn);
    }
}
