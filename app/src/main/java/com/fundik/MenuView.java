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
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MenuView {
    static {
        try { System.loadLibrary("wolve"); } catch (Throwable ignored) {}
    }

    public static native void toggleFeature(int id, boolean enable);

    public static void attach(final Activity act) {
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final FrameLayout root = (FrameLayout) act.getWindow().getDecorView();

                    final TextView fmBtn = new TextView(act);
                    fmBtn.setText("FM");
                    fmBtn.setTextColor(Color.WHITE);
                    fmBtn.setTextSize(16f);
                    fmBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    fmBtn.setGravity(Gravity.CENTER);

                    GradientDrawable circle = new GradientDrawable();
                    circle.setShape(GradientDrawable.OVAL);
                    circle.setColor(Color.parseColor("#E53935"));
                    circle.setStroke(4, Color.WHITE);
                    fmBtn.setBackground(circle);

                    int size = (int) (54 * act.getResources().getDisplayMetrics().density);
                    final FrameLayout.LayoutParams btnParams = new FrameLayout.LayoutParams(size, size);
                    btnParams.leftMargin = 35;
                    btnParams.topMargin = 35;
                    fmBtn.setLayoutParams(btnParams);

                    final LinearLayout panel = new LinearLayout(act);
                    panel.setOrientation(LinearLayout.VERTICAL);
                    panel.setPadding(32, 24, 32, 24);
                    panel.setVisibility(View.GONE);

                    GradientDrawable panelBg = new GradientDrawable();
                    panelBg.setCornerRadius(28f);
                    panelBg.setColor(Color.parseColor("#E616161E"));
                    panelBg.setStroke(3, Color.parseColor("#E53935"));
                    panel.setBackground(panelBg);

                    int panelW = (int) (290 * act.getResources().getDisplayMetrics().density);
                    FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(panelW, ViewGroup.LayoutParams.WRAP_CONTENT);
                    panelParams.gravity = Gravity.CENTER;
                    panel.setLayoutParams(panelParams);

                    TextView title = new TextView(act);
                    title.setText("FUNDIK MOD | Granny Legacy");
                    title.setTextColor(Color.parseColor("#FF5252"));
                    title.setTextSize(16f);
                    title.setTypeface(Typeface.DEFAULT_BOLD);
                    title.setGravity(Gravity.CENTER);
                    title.setPadding(0, 0, 0, 18);
                    panel.addView(title);

                    Button unlockBtn = new Button(act);
                    unlockBtn.setText("99999 монет + Все скины + Ачивки");
                    unlockBtn.setTextColor(Color.WHITE);
                    unlockBtn.setAllCaps(false);
                    GradientDrawable btnBg = new GradientDrawable();
                    btnBg.setCornerRadius(16f);
                    btnBg.setColor(Color.parseColor("#2E7D32"));
                    unlockBtn.setBackground(btnBg);
                    unlockBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String pkg = act.getPackageName() + ".v2.playerprefs";
                            SharedPreferences prefs = act.getSharedPreferences(pkg, Context.MODE_PRIVATE);
                            SharedPreferences.Editor ed = prefs.edit();
                            ed.putInt("Coins", 99999);
                            ed.putInt("coins", 99999);
                            ed.putInt("Money", 99999);
                            for (int i = 0; i < 60; i++) {
                                ed.putInt("Skin" + i, 1);
                                ed.putInt("skin" + i, 1);
                                ed.putInt("SkinUnlocked" + i, 1);
                                ed.putInt("Trophy" + i, 1);
                                ed.putInt("Achievement" + i, 1);
                            }
                            ed.apply();
                            Toast.makeText(act, "Готово! Перезайди в Shop или игру", Toast.LENGTH_SHORT).show();
                        }
                    });
                    panel.addView(unlockBtn);

                    addToggle(act, panel, "Бессмертие (God Mode)", 0);
                    addToggle(act, panel, "Без скрипа полов (No Creak)", 1);
                    addToggle(act, panel, "Boost FPS (Без теней)", 2);

                    Button closeBtn = new Button(act);
                    closeBtn.setText("Свернуть меню");
                    closeBtn.setTextColor(Color.LTGRAY);
                    closeBtn.setBackgroundColor(Color.TRANSPARENT);
                    closeBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            panel.setVisibility(View.GONE);
                            fmBtn.setVisibility(View.VISIBLE);
                        }
                    });
                    panel.addView(closeBtn);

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

    private static void addToggle(Context ctx, LinearLayout parent, String label, final int id) {
        Switch sw = new Switch(ctx);
        sw.setText(label);
        sw.setTextColor(Color.WHITE);
        sw.setTextSize(14f);
        sw.setPadding(0, 18, 0, 18);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                try { toggleFeature(id, isChecked); } catch (Throwable ignored) {}
            }
        });
        parent.addView(sw);
    }
}
