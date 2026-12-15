package com.example.adminapp.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.adminapp.controllers.AdminFirebaseController;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Ultra100CommandSuiteActivity extends AppCompatActivity {

    public static final String EXTRA_DEVICE_ID = "extra_device_id";
    private String deviceId = "";
    private String selectedCategory = "ALL";
    private String searchQuery = "";

    private TextView tvDeviceBadge, tvMetricBattery, tvMetricNet, tvMetricScreen, tvMetricTemp, tvAckBanner;
    private LinearLayout chipRow;
    private GridLayout gridControls;

    private static class CmdItem {
        final String cat;
        final String title;
        final String action;
        final String hexColor;
        final boolean needsInput;
        final String hint;
        final Class<?> openActivity;
        final String extraMode;

        CmdItem(String cat, String title, String action, String hexColor, boolean needsInput, String hint, Class<?> openActivity, String extraMode) {
            this.cat = cat;
            this.title = title;
            this.action = action;
            this.hexColor = hexColor;
            this.needsInput = needsInput;
            this.hint = hint;
            this.openActivity = openActivity;
            this.extraMode = extraMode;
        }
    }

    private final List<CmdItem> items = new ArrayList<>();
    private final String[] categories = {"ALL", "LOCATION", "APPS", "SOCIAL", "CALLS", "WEB", "CAMERA", "HARDWARE", "HEALTH", "SOS"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        deviceId = getIntent().getStringExtra(EXTRA_DEVICE_ID);
        if (TextUtils.isEmpty(deviceId)) {
            deviceId = getSharedPreferences("admin_command_prefs", MODE_PRIVATE).getString("saved_child_gmail", "");
        }
        deviceId = AdminFirebaseController.gmailToDeviceId(deviceId);
        populate100Commands();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#050811"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 48);
        scroll.addView(root);

        // === CYBER-GLASS HERO HEADER ===
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(32, 30, 32, 30);
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#1D4ED8"), Color.parseColor("#6D28D9"), Color.parseColor("#BE185D")});
        heroBg.setCornerRadius(34f);
        hero.setBackground(heroBg);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("CYBER-GLASS 100 SUITE");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        topRow.addView(tvTitle);

        MaterialButton btnSwitchChild = new MaterialButton(this);
        btnSwitchChild.setText("Switch Child");
        btnSwitchChild.setTextSize(11f);
        btnSwitchChild.setTextColor(Color.WHITE);
        btnSwitchChild.setBackgroundColor(Color.parseColor("#33FFFFFF"));
        btnSwitchChild.setCornerRadius(20);
        btnSwitchChild.setOnClickListener(v -> showChildDevicePicker());
        topRow.addView(btnSwitchChild);
        hero.addView(topRow);

        tvDeviceBadge = new TextView(this);
        tvDeviceBadge.setText("Active Device: " + (TextUtils.isEmpty(deviceId) ? "Tap Switch Child" : deviceId));
        tvDeviceBadge.setTextColor(Color.parseColor("#E2E8F0"));
        tvDeviceBadge.setTextSize(12.5f);
        tvDeviceBadge.setPadding(0, 8, 0, 16);
        hero.addView(tvDeviceBadge);

        // 4 Live Status Metric Cards Row
        LinearLayout metricsRow = new LinearLayout(this);
        metricsRow.setOrientation(LinearLayout.HORIZONTAL);
        tvMetricBattery = makeMetricPill(metricsRow, "BAT\n--%");
        tvMetricNet = makeMetricPill(metricsRow, "NET\n--");
        tvMetricScreen = makeMetricPill(metricsRow, "TIME\n0m");
        tvMetricTemp = makeMetricPill(metricsRow, "TEMP\n--C");
        hero.addView(metricsRow);

        tvAckBanner = new TextView(this);
        tvAckBanner.setText("Ready: 100 Live Controls Active");
        tvAckBanner.setTextColor(Color.parseColor("#A7F3D0"));
        tvAckBanner.setTextSize(11.5f);
        tvAckBanner.setPadding(0, 14, 0, 0);
        hero.addView(tvAckBanner);
        root.addView(hero);

        // Search Box
        EditText etSearch = new EditText(this);
        etSearch.setHint("Search 100 features (GPS, Exam, TTS, Vault, Torch)...");
        etSearch.setHintTextColor(Color.parseColor("#94A3B8"));
        etSearch.setTextColor(Color.WHITE);
        etSearch.setPadding(28, 22, 28, 22);
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(Color.parseColor("#0F172A"));
        sBg.setCornerRadius(22f);
        sBg.setStroke(2, Color.parseColor("#1E293B"));
        etSearch.setBackground(sBg);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(-1, -2);
        sLp.setMargins(0, 20, 0, 14);
        etSearch.setLayoutParams(sLp);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                searchQuery = s != null ? s.toString() : "";
                renderGrid();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        root.addView(etSearch);

        // Category Filter Tabs
        HorizontalScrollView hScroll = new HorizontalScrollView(this);
        hScroll.setHorizontalScrollBarEnabled(false);
        chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        hScroll.addView(chipRow);
        root.addView(hScroll);

        gridControls = new GridLayout(this);
        gridControls.setColumnCount(2);
        LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(-1, -2);
        gLp.setMargins(0, 14, 0, 0);
        gridControls.setLayoutParams(gLp);
        root.addView(gridControls);

        setContentView(scroll);
        renderCategoryChips();
        renderGrid();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            FirebaseAuth.getInstance().signInAnonymously().addOnCompleteListener(t -> initDeviceAndListen());
        } else {
            initDeviceAndListen();
        }
    }

    private TextView makeMetricPill(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11.5f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(8, 14, 8, 14);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#26000000"));
        bg.setCornerRadius(18f);
        tv.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.setMargins(5, 0, 5, 0);
        tv.setLayoutParams(lp);
        parent.addView(tv);
        return tv;
    }

    private void renderCategoryChips() {
        chipRow.removeAllViews();
        for (String cat : categories) {
            MaterialButton b = new MaterialButton(this);
            b.setText(cat);
            b.setTextSize(11f);
            b.setCornerRadius(20);
            boolean active = cat.equals(selectedCategory);
            b.setBackgroundColor(Color.parseColor(active ? "#7C3AED" : "#1E293B"));
            b.setTextColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMargins(0, 0, 10, 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                selectedCategory = cat;
                renderCategoryChips();
                renderGrid();
            });
            chipRow.addView(b);
        }
    }

    private void populate100Commands() {
        // 1-10: LOCATION
        items.add(new CmdItem("LOCATION", "1. Live GPS Refresh", "GPS_LIVE_REFRESH", "#047857", false, null, LocationMapActivity.class, null));
        items.add(new CmdItem("LOCATION", "2. Set Home SafeZone", "SAFEZONE_HOME", "#065F46", false, null, null, null));
        items.add(new CmdItem("LOCATION", "3. Set School SafeZone", "SAFEZONE_SCHOOL", "#065F46", false, null, null, null));
        items.add(new CmdItem("LOCATION", "4. Danger Zone Alert", "DANGER_ZONE_ALERT", "#991B1B", false, null, null, null));
        items.add(new CmdItem("LOCATION", "5. Adaptive GPS ON", "GPS_ADAPTIVE_ON", "#0F766E", false, null, null, null));
        items.add(new CmdItem("LOCATION", "6. Open Live Map", "GPS_LIVE_REFRESH", "#1D4ED8", false, null, LocationMapActivity.class, null));
        items.add(new CmdItem("LOCATION", "7. Check Fake GPS", "CHECK_FAKE_GPS", "#4338CA", false, null, null, null));
        items.add(new CmdItem("LOCATION", "8. Low-Bat Pin Beacon", "LOW_BAT_BEACON", "#7C2D12", false, null, null, null));
        items.add(new CmdItem("LOCATION", "9. Route History Map", "GPS_LIVE_REFRESH", "#1E3A8A", false, null, LocationMapActivity.class, null));
        items.add(new CmdItem("LOCATION", "10. School Check-In Ping", "GPS_LIVE_REFRESH", "#047857", false, null, null, null));

        // 11-25: APPS & TIME-BANK
        items.add(new CmdItem("APPS", "11. Block Social Apps", "BLOCK_SOCIAL_ALL", "#881337", false, null, null, null));
        items.add(new CmdItem("APPS", "12. Unblock Social Apps", "UNBLOCK_SOCIAL_ALL", "#065F46", false, null, null, null));
        items.add(new CmdItem("APPS", "13. Block All Games", "BLOCK_GAMES_ALL", "#991B1B", false, null, null, null));
        items.add(new CmdItem("APPS", "14. Assign Study Task", "ASSIGN_STUDY_TASK", "#4F46E5", true, "Task title (e.g. Read 20 pages)...", null, null));
        items.add(new CmdItem("APPS", "15. Time-Bank +15m", "REWARD_TIME_BANK_15", "#047857", false, null, null, null));
        items.add(new CmdItem("APPS", "16. Time-Bank +30m", "REWARD_TIME_BANK_30", "#047857", false, null, null, null));
        items.add(new CmdItem("APPS", "17. Exam Focus ON", "EXAM_FOCUS_ON", "#0F766E", false, null, null, null));
        items.add(new CmdItem("APPS", "18. Exam Focus OFF", "EXAM_FOCUS_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("APPS", "19. Eye-Rest Break Lock", "EYE_REST_BREAK", "#6D28D9", false, null, null, null));
        items.add(new CmdItem("APPS", "20. Bedtime Lock NOW", "BEDTIME_NOW", "#3B0764", false, null, null, null));
        items.add(new CmdItem("APPS", "21. Bedtime Lock OFF", "BEDTIME_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("APPS", "22. Quarantine New Apps", "QUARANTINE_NEW_APPS", "#7C2D12", false, null, null, null));
        items.add(new CmdItem("APPS", "23. Anti-Uninstall ON", "ANTI_UNINSTALL_ON", "#9F1239", false, null, null, null));
        items.add(new CmdItem("APPS", "24. Anti-Uninstall OFF", "ANTI_UNINSTALL_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("APPS", "25. Reset Screen Time", "RESET_SCREEN_TIME", "#1D4ED8", false, null, null, null));

        // 26-40: SOCIAL, CALLS & SMS
        items.add(new CmdItem("SOCIAL", "26. Open Chat Monitor", "SYNC_ALL_CHATS_CALLS_SMS", "#2563EB", false, null, ChatMonitorActivity.class, null));
        items.add(new CmdItem("SOCIAL", "27. Add Watch Keyword", "WATCH_KEYWORD_ADD", "#6D28D9", true, "Word to watch...", null, null));
        items.add(new CmdItem("SOCIAL", "28. Social Alerts Log", "SYNC_ALL_CHATS_CALLS_SMS", "#BE185D", false, null, SocialAlertsActivity.class, null));
        items.add(new CmdItem("SOCIAL", "29. All Notifications", "SYNC_ALL_CHATS_CALLS_SMS", "#312E81", false, null, NotificationsMonitorActivity.class, null));
        items.add(new CmdItem("SOCIAL", "30. Sync All Chats", "SYNC_ALL_CHATS_CALLS_SMS", "#0F766E", false, null, null, null));
        items.add(new CmdItem("CALLS", "31. View 3M Call List", "SYNC_ALL_CHATS_CALLS_SMS", "#047857", false, null, SyncedDataViewerActivity.class, "CALLS"));
        items.add(new CmdItem("CALLS", "32. View 3M SMS List", "SYNC_ALL_CHATS_CALLS_SMS", "#1D4ED8", false, null, SyncedDataViewerActivity.class, "SMS"));
        items.add(new CmdItem("CALLS", "33. Block Unknown Calls", "BLOCK_UNKNOWN_CALLS_ON", "#991B1B", false, null, null, null));
        items.add(new CmdItem("CALLS", "34. Allow Unknown Calls", "BLOCK_UNKNOWN_CALLS_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("CALLS", "35. Call Monitor Log", "SYNC_ALL_CHATS_CALLS_SMS", "#1E3A8A", false, null, CallMonitorActivity.class, null));

        // 41-50: WEB & YOUTUBE
        items.add(new CmdItem("WEB", "41. Block YT Shorts", "YT_SHORTS_BLOCK", "#B91C1C", false, null, null, null));
        items.add(new CmdItem("WEB", "42. YT Shorts 15m Limit", "YT_SHORTS_15M", "#1E293B", false, null, null, null));
        items.add(new CmdItem("WEB", "43. YouTube Watch Log", "SYNC_ALL_CHATS_CALLS_SMS", "#DC2626", false, null, YoutubeMonitorActivity.class, null));
        items.add(new CmdItem("WEB", "44. Adult Web Block ON", "WEB_ADULT_BLOCK", "#7F1D1D", false, null, null, null));
        items.add(new CmdItem("WEB", "45. Edu Whitelist ON", "WEB_WHITELIST_ON", "#312E81", false, null, null, null));
        items.add(new CmdItem("WEB", "46. Edu Whitelist OFF", "WEB_WHITELIST_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("WEB", "47. Browser 30m Limit", "WEB_LIMIT_30M", "#1E3A8A", false, null, null, null));
        items.add(new CmdItem("WEB", "48. Browser Unlimited", "WEB_UNLIMITED", "#1E293B", false, null, null, null));
        items.add(new CmdItem("WEB", "49. Push Study URL", "PUSH_STUDY_URL", "#2563EB", true, "https://khanacademy.org", null, null));
        items.add(new CmdItem("WEB", "50. Web Safety Rules", "WEB_ADULT_BLOCK", "#4338CA", false, null, WebSafetyActivity.class, null));

        // 51-60: CAMERA, AUDIO & SCREEN
        items.add(new CmdItem("CAMERA", "51. Back Cam Live", "CAM_BACK_LIVE", "#1D4ED8", false, null, RemoteCameraActivity.class, null));
        items.add(new CmdItem("CAMERA", "52. Front Cam Live", "CAM_FRONT_LIVE", "#1D4ED8", false, null, RemoteCameraActivity.class, null));
        items.add(new CmdItem("CAMERA", "53. Stop Live Camera", "CAM_STOP", "#1E293B", false, null, null, null));
        items.add(new CmdItem("CAMERA", "54. Screen Mirror ON", "SCREEN_MIRROR_ON", "#6D28D9", false, null, ScreenMirrorActivity.class, null));
        items.add(new CmdItem("CAMERA", "55. Screen Mirror OFF", "SCREEN_MIRROR_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("CAMERA", "56. Live Mic Listen ON", "AUDIO_LISTEN_ON", "#BE185D", false, null, OneWayAudioActivity.class, null));
        items.add(new CmdItem("CAMERA", "57. Live Mic Listen OFF", "AUDIO_LISTEN_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("CAMERA", "58. Ambient Noise (dB)", "MEASURE_AMBIENT_DB", "#4338CA", false, null, null, null));

        // 61-75: HARDWARE CONTROLS
        items.add(new CmdItem("HARDWARE", "61. Lock Screen NOW", "LOCK_SCREEN_NOW", "#7F1D1D", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "62. Freeze Device ON", "FREEZE_DEVICE_ON", "#881337", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "63. Freeze Device OFF", "FREEZE_DEVICE_OFF", "#065F46", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "64. Ring Lost Siren", "SIREN_START", "#991B1B", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "65. Stop Lost Siren", "SIREN_STOP", "#1E293B", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "66. Flashlight ON", "TORCH_ON", "#1E293B", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "67. Flashlight OFF", "TORCH_OFF", "#1E293B", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "68. Strobe SOS Light", "TORCH_STROBE", "#312E81", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "69. Mute Media (0%)", "VOL_MUTE", "#374151", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "70. Max Media (100%)", "VOL_MAX", "#374151", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "71. Ringer: Silent", "RINGER_SILENT", "#374151", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "72. Ringer: Vibrate", "RINGER_VIBRATE", "#374151", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "73. Ringer: Normal", "RINGER_NORMAL", "#065F46", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "74. TTS Voice Speak", "TTS_ANNOUNCE", "#6D28D9", true, "Message child phone will speak aloud...", null, null));
        items.add(new CmdItem("HARDWARE", "75. Full-Screen Popup", "OVERLAY_POPUP", "#4338CA", true, "Urgent message text...", null, null));
        items.add(new CmdItem("HARDWARE", "76. Vibrate Alert", "VIBRATE_NOW", "#334155", false, null, null, null));
        items.add(new CmdItem("HARDWARE", "77. Wake Display Light", "WAKE_DISPLAY", "#1E3A8A", false, null, null, null));

        // 78-100: HEALTH, VAULT SCAN, GALLERY & SOS
        items.add(new CmdItem("HEALTH", "78. Full Health & Wi-Fi", "TELEMETRY_HEALTH_FULL", "#0F766E", false, null, null, null));
        items.add(new CmdItem("HEALTH", "79. Scan Vault/VPN Apps", "SCAN_HIDDEN_VAULTS", "#9F1239", false, null, null, null));
        items.add(new CmdItem("HEALTH", "80. Gallery Photos View", "SYNC_GALLERY_PHOTOS", "#7C3AED", false, null, SyncedDataViewerActivity.class, "GALLERY"));
        items.add(new CmdItem("HEALTH", "81. Flagged Images AI", "SYNC_GALLERY_PHOTOS", "#BE185D", false, null, FlaggedImagesActivity.class, null));
        items.add(new CmdItem("HEALTH", "82. Sync Installed Apps", "SYNC_INSTALLED_APPS", "#0F766E", false, null, null, null));
        items.add(new CmdItem("HEALTH", "83. Today's Events Log", "TELEMETRY_HEALTH_FULL", "#1D4ED8", false, null, TodaysEventsActivity.class, null));
        items.add(new CmdItem("HEALTH", "84. Flush Offline Queue", "FLUSH_OFFLINE_QUEUE", "#334155", false, null, null, null));
        items.add(new CmdItem("SOS", "91. Emergency SOS Beacon", "LOW_BAT_BEACON", "#DC2626", false, null, null, null));
        items.add(new CmdItem("SOS", "93. Stealth Hide Icon", "STEALTH_ICON_ON", "#4C1D95", false, null, null, null));
        items.add(new CmdItem("SOS", "94. Restore App Icon", "STEALTH_ICON_OFF", "#065F46", false, null, null, null));
        items.add(new CmdItem("SOS", "98. Revoke PIN Bypasses", "REVOKE_ALL_BYPASS", "#991B1B", false, null, null, null));
        items.add(new CmdItem("SOS", "99. Remote Change PIN", "REMOTE_PIN_CHANGE", "#4338CA", true, "Enter new 4-digit PIN...", null, null));
        items.add(new CmdItem("SOS", "100. Full Sync All 100", "SYNC_ALL_CHATS_CALLS_SMS", "#2563EB", false, null, null, null));
    }

    private void renderGrid() {
        gridControls.removeAllViews();
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        for (CmdItem item : items) {
            if (!"ALL".equals(selectedCategory) && !item.cat.equals(selectedCategory)) continue;
            if (!TextUtils.isEmpty(q) && !item.title.toLowerCase(Locale.ROOT).contains(q)) continue;

            MaterialButton btn = new MaterialButton(this);
            btn.setText(item.title);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(11.5f);
            btn.setAllCaps(false);
            btn.setCornerRadius(22);
            btn.setBackgroundColor(Color.parseColor(item.hexColor));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = 142;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(7, 7, 7, 7);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> onCmdClick(item));
            gridControls.addView(btn);
        }
    }

    private void onCmdClick(CmdItem item) {
        if (TextUtils.isEmpty(deviceId)) {
            Toast.makeText(this, "Tap 'Switch Child' at top to select a device first!", Toast.LENGTH_SHORT).show();
            showChildDevicePicker();
            return;
        }
        if (item.needsInput) {
            EditText et = new EditText(this);
            et.setHint(item.hint);
            new AlertDialog.Builder(this)
                    .setTitle(item.title)
                    .setView(et)
                    .setPositiveButton("Send", (d, w) -> {
                        String val = et.getText().toString().trim();
                        if (!TextUtils.isEmpty(val)) dispatchUltra100(item.action, val);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }
        dispatchUltra100(item.action, "");
        if (item.openActivity != null) {
            Intent i = new Intent(this, item.openActivity);
            i.putExtra("extra_device_id", deviceId);
            if (!TextUtils.isEmpty(item.extraMode)) i.putExtra("extra_mode", item.extraMode);
            startActivity(i);
        }
    }

    private void dispatchUltra100(String action, String param) {
        Map<String, Object> cmd = new HashMap<>();
        cmd.put("action", action);
        cmd.put("param", param);
        cmd.put("ts", ServerValue.TIMESTAMP);
        FirebaseDatabase.getInstance().getReference("commands").child(deviceId).child("ultra100").setValue(cmd)
                .addOnSuccessListener(v -> Toast.makeText(this, "Sent: " + action, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showChildDevicePicker() {
        FirebaseDatabase.getInstance().getReference("devices").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                List<String> labels = new ArrayList<>();
                List<String> ids = new ArrayList<>();
                for (DataSnapshot c : s.getChildren()) {
                    if (c.getKey() == null) continue;
                    String email = String.valueOf(c.child("childEmail").getValue());
                    String name = String.valueOf(c.child("deviceName").getValue());
                    labels.add((!"null".equals(email) ? email : c.getKey()) + " (" + (!"null".equals(name) ? name : "Child") + ")");
                    ids.add(c.getKey());
                }
                if (ids.isEmpty()) {
                    Toast.makeText(Ultra100CommandSuiteActivity.this, "No Child Devices found in Firebase!", Toast.LENGTH_SHORT).show();
                    return;
                }
                new AlertDialog.Builder(Ultra100CommandSuiteActivity.this)
                        .setTitle("Select Child Device")
                        .setItems(labels.toArray(new String[0]), (d, w) -> {
                            deviceId = ids.get(w);
                            getSharedPreferences("admin_command_prefs", MODE_PRIVATE).edit().putString("saved_child_gmail", deviceId).apply();
                            tvDeviceBadge.setText("Active Device: " + deviceId);
                            attachTelemetryListener();
                        })
                        .show();
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void initDeviceAndListen() {
        if (TextUtils.isEmpty(deviceId)) {
            FirebaseDatabase.getInstance().getReference("devices").limitToFirst(1)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot s) {
                            for (DataSnapshot c : s.getChildren()) {
                                if (c.getKey() != null) {
                                    deviceId = c.getKey();
                                    tvDeviceBadge.setText("Active Device: " + deviceId);
                                    attachTelemetryListener();
                                    break;
                                }
                            }
                        }
                        @Override public void onCancelled(@NonNull DatabaseError e) {}
                    });
        } else {
            attachTelemetryListener();
        }
    }

    private void attachTelemetryListener() {
        if (TextUtils.isEmpty(deviceId)) return;
        DatabaseReference devRef = FirebaseDatabase.getInstance().getReference("devices").child(deviceId);
        devRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                if (!s.exists()) return;
                DataSnapshot hr = s.child("healthReport");
                Object bat = hr.child("battery").getValue();
                Object net = hr.child("network").getValue();
                Object wifi = hr.child("wifiSsid").getValue();
                Object min = hr.child("todayMin").getValue();
                Object tmp = hr.child("batteryTempC").getValue();
                Object db = hr.child("ambientDb").getValue();
                Object ack = s.child("ultra100Ack").child("lastAction").getValue();

                tvMetricBattery.setText("BAT\n" + (bat != null ? bat + "%" : "--%"));
                tvMetricNet.setText("NET\n" + (wifi != null && !"N/A".equals(String.valueOf(wifi)) ? wifi : (net != null ? net : "--")));
                tvMetricScreen.setText("TIME\n" + (min != null ? min + "m" : "0m"));
                tvMetricTemp.setText("TEMP\n" + (tmp != null ? tmp + "C" : "--C"));

                String extraInfo = db != null ? " | Ambient Noise: " + db + " dB" : "";
                if (ack != null) {
                    tvAckBanner.setText("Last Executed: " + ack + extraInfo);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }
}
