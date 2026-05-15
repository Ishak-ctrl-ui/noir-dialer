package com.noir.dialer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 1001;

    private TextView numberDisplay;
    private StringBuilder numberBuffer = new StringBuilder();
    private TextView deleteBtn;

    // Colors matching iOS dialer on dark background
    private static final int BG_COLOR = Color.parseColor("#1C1C1E");
    private static final int DISPLAY_COLOR = Color.parseColor("#FFFFFF");
    private static final int KEY_BG = Color.parseColor("#333336");
    private static final int KEY_TEXT = Color.parseColor("#FFFFFF");
    private static final int KEY_SUB = Color.parseColor("#8E8E93");
    private static final int CALL_GREEN = Color.parseColor("#34C759");
    private static final int DELETE_COLOR = Color.parseColor("#8E8E93");
    private static final int ACCENT_BLUE = Color.parseColor("#0A84FF");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Full screen dark
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(BG_COLOR);
        getWindow().setNavigationBarColor(BG_COLOR);

        // Build the UI programmatically (iOS-style)
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_COLOR);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        int pad = dp(24);
        root.setPadding(pad, dp(60), pad, dp(20));

        // ── Number Display ──
        numberDisplay = new TextView(this);
        numberDisplay.setTextSize(36);
        numberDisplay.setTextColor(DISPLAY_COLOR);
        numberDisplay.setGravity(Gravity.CENTER | Gravity.BOTTOM);
        numberDisplay.setSingleLine(true);
        numberDisplay.setMinHeight(dp(60));
        numberDisplay.setLetterSpacing(0.05f);
        LinearLayout.LayoutParams displayLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(80));
        displayLp.bottomMargin = dp(16);
        root.addView(numberDisplay, displayLp);

        // ── Dialpad Grid ──
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        grid.setRowCount(4);
        grid.setUseDefaultMargins(false);

        String[][] keys = {
                {"1", ""}, {"2", "ABC"}, {"3", "DEF"},
                {"4", "GHI"}, {"5", "JKL"}, {"6", "MNO"},
                {"7", "PQRS"}, {"8", "TUV"}, {"9", "WXYZ"},
                {"*", ""}, {"0", "+"}, {"#", ""}
        };

        for (int i = 0; i < 12; i++) {
            View keyBtn = createKeyButton(keys[i][0], keys[i][1]);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.height = dp(72);
            glp.columnSpec = GridLayout.spec(i % 3, 1f);
            glp.rowSpec = GridLayout.spec(i / 3, 1f);
            glp.setMargins(dp(8), dp(6), dp(8), dp(6));
            grid.addView(keyBtn, glp);
        }

        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        gridLp.topMargin = dp(8);
        root.addView(grid, gridLp);

        // ── Bottom Row: Delete / Call / History ──
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER);
        bottomRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bottomRow.setPadding(0, dp(10), 0, dp(10));

        // Delete button
        deleteBtn = new TextView(this);
        deleteBtn.setText("\u232B");
        deleteBtn.setTextSize(22);
        deleteBtn.setTextColor(DELETE_COLOR);
        deleteBtn.setGravity(Gravity.CENTER);
        deleteBtn.setPadding(dp(20), dp(10), dp(20), dp(10));
        deleteBtn.setOnClickListener(v -> deleteDigit());
        deleteBtn.setOnLongClickListener(v -> {
            numberBuffer.setLength(0);
            updateDisplay();
            return true;
        });
        bottomRow.addView(deleteBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Call button (green circle)
        LinearLayout callWrap = new LinearLayout(this);
        callWrap.setGravity(Gravity.CENTER);
        callWrap.setBackgroundColor(CALL_GREEN);
        callWrap.setPadding(dp(24), dp(14), dp(24), dp(14));
        // Make it round-ish
        callWrap.setBackgroundResource(android.R.drawable.btn_default);
        callWrap.getBackground().setTint(CALL_GREEN);
        callWrap.setOnClickListener(v -> makeCall());

        TextView callIcon = new TextView(this);
        callIcon.setText("\u260E");
        callIcon.setTextSize(24);
        callIcon.setTextColor(Color.WHITE);
        callIcon.setGravity(Gravity.CENTER);
        callWrap.addView(callIcon);

        LinearLayout.LayoutParams callLp = new LinearLayout.LayoutParams(
                dp(180), ViewGroup.LayoutParams.WRAP_CONTENT);
        callLp.gravity = Gravity.CENTER;
        bottomRow.addView(callWrap, callLp);

        // History button
        TextView historyBtn = new TextView(this);
        historyBtn.setText("\u2630");
        historyBtn.setTextSize(20);
        historyBtn.setTextColor(DELETE_COLOR);
        historyBtn.setGravity(Gravity.CENTER);
        historyBtn.setPadding(dp(20), dp(10), dp(20), dp(10));
        historyBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, CallLogActivity.class);
            startActivity(intent);
        });
        bottomRow.addView(historyBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(bottomRow);

        setContentView(root);

        // Request permissions
        requestPermissions();

        // Handle tel: intent
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && intent.getData() != null) {
            String scheme = intent.getData().getScheme();
            if ("tel".equals(scheme)) {
                String number = intent.getData().getSchemeSpecificPart();
                if (number != null) {
                    numberBuffer.setLength(0);
                    numberBuffer.append(number.replace(" ", "").replace("-", ""));
                    updateDisplay();
                }
            }
        }
    }

    private View createKeyButton(String main, String sub) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.setBackgroundColor(KEY_BG);

        // Round corners using gradient drawable
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(36));
        bg.setColor(KEY_BG);
        container.setBackground(bg);

        container.setClickable(true);
        container.setFocusable(true);

        TextView mainText = new TextView(this);
        mainText.setText(main);
        mainText.setTextSize(28);
        mainText.setTextColor(KEY_TEXT);
        mainText.setGravity(Gravity.CENTER);
        if (sub.isEmpty()) {
            // For * 0 #, center vertically
            mainText.setPadding(0, dp(8), 0, dp(8));
        }
        container.addView(mainText);

        if (!sub.isEmpty()) {
            TextView subText = new TextView(this);
            subText.setText(sub);
            subText.setTextSize(10);
            subText.setTextColor(KEY_SUB);
            subText.setGravity(Gravity.CENTER);
            subText.setLetterSpacing(0.25f);
            container.addView(subText, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        container.setOnClickListener(v -> addDigit(main));

        // Ripple effect
        android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(Color.parseColor("#22FFFFFF")),
                container.getBackground(), null);
        container.setBackground(ripple);

        return container;
    }

    private void addDigit(String digit) {
        if (numberBuffer.length() < 15) {
            numberBuffer.append(digit);
            updateDisplay();
        }
    }

    private void deleteDigit() {
        if (numberBuffer.length() > 0) {
            numberBuffer.deleteCharAt(numberBuffer.length() - 1);
            updateDisplay();
        }
    }

    private void updateDisplay() {
        String raw = numberBuffer.toString();
        String formatted = formatPhoneNumber(raw);
        numberDisplay.setText(formatted);
        deleteBtn.setVisibility(raw.length() > 0 ? View.VISIBLE : View.INVISIBLE);
    }

    private String formatPhoneNumber(String number) {
        if (number.length() <= 3) return number;
        if (number.length() <= 6) return number.substring(0, 3) + " " + number.substring(3);
        if (number.length() <= 10) {
            return number.substring(0, 3) + " " + number.substring(3, 6) + " " + number.substring(6);
        }
        return number.substring(0, 3) + " " + number.substring(3, 6) + " " + number.substring(6, 10) + " " + number.substring(10);
    }

    private void makeCall() {
        String number = numberBuffer.toString().trim();
        if (number.isEmpty()) {
            Toast.makeText(this, "Enter a number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Phone permission required", Toast.LENGTH_SHORT).show();
            requestPermissions();
            return;
        }

        try {
            // Try to use TelecomManager to place the call through our service
            TelecomManager telecomManager = getSystemService(TelecomManager.class);
            if (telecomManager != null) {
                Uri numberUri = Uri.parse("tel:" + number);
                Bundle extras = new Bundle();
                telecomManager.placeCall(numberUri, extras);
            } else {
                // Fallback to ACTION_CALL intent
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + number));
                startActivity(callIntent);
            }
        } catch (SecurityException e) {
            // Fallback if we don't have the default dialer role
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + number));
            startActivity(callIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot make call: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void requestPermissions() {
        String[] permissions = {
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.ANSWER_PHONE_CALLS,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.PROCESS_OUTGOING_CALLS
        };

        List<String> needed = new ArrayList<>();
        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                needed.add(p);
            }
        }

        if (!needed.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    needed.toArray(new String[0]), PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            // Check if we should ask to be default dialer
            requestDefaultDialer();
        }
    }

    private void requestDefaultDialer() {
        try {
            TelecomManager telecomManager = getSystemService(TelecomManager.class);
            if (telecomManager != null && !getPackageName().equals(telecomManager.getDefaultDialerPackage())) {
                Intent intent = new Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER);
                intent.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, getPackageName());
                startActivity(intent);
            }
        } catch (Exception e) {
            // Silently fail — user can set it manually
        }
    }

    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
