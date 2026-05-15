package com.noir.dialer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Call log — shows recent calls in a clean iOS-style list.
 */
public class CallLogActivity extends AppCompatActivity {

    private static final int BG_COLOR = Color.parseColor("#1C1C1E");
    private static final int CARD_BG = Color.parseColor("#2C2C2E");
    private static final int ACCENT_BLUE = Color.parseColor("#0A84FF");
    private static final int ACCENT_GREEN = Color.parseColor("#34C759");
    private static final int ACCENT_RED = Color.parseColor("#FF3B30");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(BG_COLOR);
        getWindow().setNavigationBarColor(BG_COLOR);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_COLOR);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), dp(50), dp(20), dp(16));

        TextView backBtn = new TextView(this);
        backBtn.setText("\u2190");
        backBtn.setTextSize(24);
        backBtn.setTextColor(ACCENT_BLUE);
        backBtn.setPadding(dp(8), dp(8), dp(16), dp(8));
        backBtn.setOnClickListener(v -> finish());
        header.addView(backBtn);

        TextView title = new TextView(this);
        title.setText("Recents");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title);

        root.addView(header);

        // Call log list
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), 0, dp(16), dp(16));

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                == PackageManager.PERMISSION_GRANTED) {
            loadCallLog(list);
        } else {
            TextView noPerm = new TextView(this);
            noPerm.setText("Call log permission required");
            noPerm.setTextColor(Color.parseColor("#8E8E93"));
            noPerm.setTextSize(14);
            noPerm.setGravity(Gravity.CENTER);
            noPerm.setPadding(0, dp(60), 0, 0);
            list.addView(noPerm);
        }

        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        setContentView(root);
    }

    private void loadCallLog(LinearLayout list) {
        String[] projection = {
                CallLog.Calls.NUMBER,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION,
                CallLog.Calls.CACHED_NAME
        };

        try (Cursor cursor = getContentResolver().query(
                CallLog.Calls.CONTENT_URI, projection, null, null,
                CallLog.Calls.DATE + " DESC")) {

            if (cursor == null || cursor.getCount() == 0) {
                TextView empty = new TextView(this);
                empty.setText("No recent calls");
                empty.setTextColor(Color.parseColor("#8E8E93"));
                empty.setTextSize(14);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, dp(60), 0, 0);
                list.addView(empty);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());
            int count = 0;

            while (cursor.moveToNext() && count < 50) {
                String number = cursor.getString(0);
                int type = cursor.getInt(1);
                long date = cursor.getLong(2);
                long duration = cursor.getLong(3);
                String name = cursor.getString(4);

                String displayName = (name != null && !name.isEmpty()) ? name : number;
                String typeLabel;
                int typeColor;

                switch (type) {
                    case CallLog.Calls.INCOMING_TYPE:
                        typeLabel = "Incoming";
                        typeColor = ACCENT_GREEN;
                        break;
                    case CallLog.Calls.OUTGOING_TYPE:
                        typeLabel = "Outgoing";
                        typeColor = ACCENT_BLUE;
                        break;
                    case CallLog.Calls.MISSED_TYPE:
                        typeLabel = "Missed";
                        typeColor = ACCENT_RED;
                        break;
                    default:
                        typeLabel = "Unknown";
                        typeColor = Color.parseColor("#8E8E93");
                        break;
                }

                // Call item card
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setBackgroundColor(CARD_BG);
                card.setPadding(dp(16), dp(14), dp(16), dp(14));
                android.graphics.drawable.GradientDrawable cardBg = new android.graphics.drawable.GradientDrawable();
                cardBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
                cardBg.setCornerRadius(dp(12));
                cardBg.setColor(CARD_BG);
                card.setBackground(cardBg);

                // Call type indicator
                LinearLayout indicator = new LinearLayout(this);
                android.graphics.drawable.GradientDrawable indBg = new android.graphics.drawable.GradientDrawable();
                indBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                indBg.setColor(typeColor);
                indicator.setBackground(indBg);
                indicator.setPadding(dp(4), dp(4), dp(4), dp(4));
                card.addView(indicator, new LinearLayout.LayoutParams(dp(10), dp(10)));

                // Info
                LinearLayout info = new LinearLayout(this);
                info.setOrientation(LinearLayout.VERTICAL);
                info.setPadding(dp(12), 0, 0, 0);
                LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                info.setLayoutParams(infoLp);

                TextView nameText = new TextView(this);
                nameText.setText(displayName);
                nameText.setTextSize(16);
                nameText.setTextColor(Color.WHITE);
                nameText.setMaxLines(1);
                info.addView(nameText);

                TextView detailText = new TextView(this);
                String durationStr = duration > 0 ? formatDuration(duration) : typeLabel;
                detailText.setText(typeLabel + " \u00B7 " + sdf.format(new Date(date)) + (duration > 0 ? " \u00B7 " + durationStr : ""));
                detailText.setTextSize(12);
                detailText.setTextColor(Color.parseColor("#8E8E93"));
                detailText.setPadding(0, dp(2), 0, 0);
                info.addView(detailText);

                card.addView(info);

                // Call button
                TextView callBtn = new TextView(this);
                callBtn.setText("\u260E");
                callBtn.setTextSize(18);
                callBtn.setTextColor(ACCENT_BLUE);
                callBtn.setPadding(dp(12), dp(8), dp(8), dp(8));
                callBtn.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_CALL);
                    intent.setData(Uri.parse("tel:" + number));
                    startActivity(intent);
                });
                card.addView(callBtn);

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = dp(8);
                list.addView(card, cardLp);

                count++;
            }
        }
    }

    private String formatDuration(long seconds) {
        if (seconds < 60) return seconds + "s";
        long m = seconds / 60;
        long s = seconds % 60;
        return m + ":" + String.format(Locale.getDefault(), "%02d", s);
    }

    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
