package com.noir.dialer;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * In-call screen — shown during active calls.
 * Looks like the iOS in-call UI.
 */
public class InCallActivity extends AppCompatActivity {

    private static final int BG_COLOR = Color.parseColor("#1C1C1E");
    private static final int ACCENT_GREEN = Color.parseColor("#34C759");
    private static final int ACCENT_RED = Color.parseColor("#FF3B30");
    private static final int CIRCLE_BG = Color.parseColor("#333336");

    private TextView statusText;
    private TextView callerText;
    private TextView timerText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(BG_COLOR);
        getWindow().setNavigationBarColor(BG_COLOR);

        String number = getIntent().getStringExtra("number");
        if (number == null) number = "Unknown";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_COLOR);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setPadding(0, dp(80), 0, dp(40));

        // Caller name / number
        callerText = new TextView(this);
        callerText.setText(number);
        callerText.setTextSize(32);
        callerText.setTextColor(Color.WHITE);
        callerText.setGravity(Gravity.CENTER);
        callerText.setLetterSpacing(0.02f);
        root.addView(callerText);

        // Status
        statusText = new TextView(this);
        statusText.setText("Calling...");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.parseColor("#8E8E93"));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, dp(8), 0, 0);
        root.addView(statusText);

        // Timer
        timerText = new TextView(this);
        timerText.setText("0:00");
        timerText.setTextSize(14);
        timerText.setTextColor(Color.parseColor("#8E8E93"));
        timerText.setGravity(Gravity.CENTER);
        timerText.setPadding(0, dp(4), 0, 0);
        root.addView(timerText);

        // Spacer
        View spacer = new View(this);
        root.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        // Action buttons grid
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER);
        actions.setPadding(dp(40), 0, dp(40), 0);

        // Row 1: Mute / Keypad / Speaker
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER);
        row1.setPadding(0, 0, 0, dp(24));
        row1.addView(createActionButton("\u266A", "Mute", CIRCLE_BG, Color.WHITE));
        View spacer1 = new View(this);
        row1.addView(spacer1, new LinearLayout.LayoutParams(dp(24), 0));
        row1.addView(createActionButton("\u2328", "Keypad", CIRCLE_BG, Color.WHITE));
        View spacer2 = new View(this);
        row1.addView(spacer2, new LinearLayout.LayoutParams(dp(24), 0));
        row1.addView(createActionButton("\u266C", "Speaker", CIRCLE_BG, Color.WHITE));
        actions.addView(row1);

        // Row 2: Add Call / Video / Contacts
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER);
        row2.setPadding(0, 0, 0, dp(48));
        row2.addView(createActionButton("+", "Add Call", CIRCLE_BG, Color.WHITE));
        View spacer3 = new View(this);
        row2.addView(spacer3, new LinearLayout.LayoutParams(dp(24), 0));
        row2.addView(createActionButton("\u25B6", "Video", CIRCLE_BG, Color.WHITE));
        View spacer4 = new View(this);
        row2.addView(spacer4, new LinearLayout.LayoutParams(dp(24), 0));
        row2.addView(createActionButton("\u2607", "Contacts", CIRCLE_BG, Color.WHITE));
        actions.addView(row2);

        // End call button
        LinearLayout endWrap = new LinearLayout(this);
        endWrap.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable endBg = new android.graphics.drawable.GradientDrawable();
        endBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        endBg.setColor(ACCENT_RED);
        endWrap.setBackground(endBg);
        endWrap.setPadding(dp(28), dp(18), dp(28), dp(18));
        endWrap.setOnClickListener(v -> finish());

        TextView endIcon = new TextView(this);
        endIcon.setText("\u260E");
        endIcon.setTextSize(28);
        endIcon.setTextColor(Color.WHITE);
        endIcon.setRotation(135);
        endWrap.addView(endIcon);

        LinearLayout.LayoutParams endLp = new LinearLayout.LayoutParams(dp(72), dp(72));
        endLp.gravity = Gravity.CENTER;
        actions.addView(endWrap, endLp);

        root.addView(actions);

        setContentView(root);
    }

    private View createActionButton(String icon, String label, int bgColor, int iconColor) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER);

        LinearLayout btn = new LinearLayout(this);
        btn.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bg.setColor(bgColor);
        btn.setBackground(bg);
        btn.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView iconText = new TextView(this);
        iconText.setText(icon);
        iconText.setTextSize(22);
        iconText.setTextColor(iconColor);
        iconText.setGravity(Gravity.CENTER);
        btn.addView(iconText);

        wrap.addView(btn, new LinearLayout.LayoutParams(dp(64), dp(64)));

        TextView labelText = new TextView(this);
        labelText.setText(label);
        labelText.setTextSize(10);
        labelText.setTextColor(Color.parseColor("#8E8E93"));
        labelText.setGravity(Gravity.CENTER);
        labelText.setPadding(0, dp(6), 0, 0);
        wrap.addView(labelText);

        return wrap;
    }

    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
