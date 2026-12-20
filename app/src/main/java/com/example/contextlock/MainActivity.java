package com.example.contextlock;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {
    private static final int GREEN = Color.rgb(17, 112, 75);
    private static final int RED = Color.rgb(163, 57, 48);
    private static final String[] LABELS = {
        "Battery password", "Charging cable connected", "Airplane mode enabled",
        "System dark mode enabled", "Media volume muted",
        "Phone lying face up"
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final TextView[] indicators = new TextView[AccessPolicy.CONDITION_COUNT];
    private final TextView[] details = new TextView[AccessPolicy.CONDITION_COUNT];
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private AudioManager audioManager;
    private EditText password;
    private TextView progress, result;
    private ProgressBar progressBar;
    private long lastSensorTime;
    private float x, y, z;

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            renderChecks(readChecks());
            handler.postDelayed(this, 350);
        }
    };

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        sensorManager = getSystemService(SensorManager.class);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        audioManager = getSystemService(AudioManager.class);
        password = findViewById(R.id.password);
        progress = findViewById(R.id.progress);
        progressBar = findViewById(R.id.progress_bar);
        result = findViewById(R.id.result);
        LinearLayout conditions = findViewById(R.id.conditions);
        for (int i = 0; i < LABELS.length; i++) {
            addConditionRow(conditions, i);
        }
        password.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                result.setText("");
                renderChecks(readChecks());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        findViewById(R.id.login).setOnClickListener(view -> attemptLogin());
        password.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void addConditionRow(LinearLayout parent, int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(12));
        row.setBackground(background);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(7);
        parent.addView(row, params);
        indicators[index] = new TextView(this);
        indicators[index].setTextSize(15);
        indicators[index].setTypeface(null, Typeface.BOLD);
        row.addView(indicators[index]);
        details[index] = new TextView(this);
        details[index].setTextSize(13);
        details[index].setTextColor(Color.rgb(82, 98, 123));
        row.addView(details[index]);
    }

    @Override protected void onResume() {
        super.onResume();
        lastSensorTime = 0;
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
        handler.post(refresh);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(refresh);
        sensorManager.unregisterListener(this);
        lastSensorTime = 0;
        super.onPause();
    }

    @Override public void onSensorChanged(SensorEvent event) {
        x = event.values[0];
        y = event.values[1];
        z = event.values[2];
        lastSensorTime = SystemClock.elapsedRealtime();
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private boolean[] readChecks() {
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int percentage = level >= 0 && scale > 0 ? Math.round(level * 100f / scale) : -1;
        boolean plugged = battery != null && battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        boolean airplane = Settings.Global.getInt(getContentResolver(), Settings.Global.AIRPLANE_MODE_ON, 0) == 1;
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        boolean sensorReady = lastSensorTime > 0 && SystemClock.elapsedRealtime() - lastSensorTime < 2000;
        boolean faceUp = sensorReady && AccessPolicy.isFaceUp(x, y, z);

        details[0].setText(percentage < 0 ? "Battery reading unavailable" : "Enter the current battery percentage (0–100).");
        details[1].setText(plugged ? "External power connected" : "Connect the charger");
        details[2].setText(airplane ? "Airplane mode is on" : "Enable airplane mode in Quick Settings");
        details[3].setText(dark ? "Dark mode is on" : "Enable dark mode in Display settings");
        details[4].setText("Media volume: " + volume + " · Required: 0");
        details[5].setText(accelerometer == null ? "Accelerometer unavailable"
                : sensorReady ? String.format(Locale.US, "Acceleration Z: %.1f m/s² · Place screen upward", z)
                : "Waiting for accelerometer");
        return new boolean[] {
            AccessPolicy.passwordMatches(password.getText().toString(), percentage),
            plugged, airplane, dark, volume == 0, faceUp
        };
    }

    private void renderChecks(boolean[] checks) {
        for (int i = 0; i < checks.length; i++) {
            indicators[i].setText((checks[i] ? "✓  " : "✗  ") + LABELS[i]);
            indicators[i].setTextColor(checks[i] ? GREEN : RED);
        }
        int passed = AccessPolicy.countPassed(checks);
        progress.setText(passed + " of " + AccessPolicy.CONDITION_COUNT + " conditions met");
        progressBar.setProgress(passed);
    }

    private void attemptLogin() {
        boolean[] checks = readChecks();
        renderChecks(checks);
        if (!AccessPolicy.allowsEntry(checks)) {
            result.setTextColor(RED);
            result.setText("Access denied. Complete all six conditions.");
            return;
        }
        result.setTextColor(GREEN);
        result.setText("Access granted.");
        new AlertDialog.Builder(this)
                .setTitle("Access granted")
                .setMessage("All six device conditions were verified. Welcome!")
                .setPositiveButton("Sign out", (dialog, which) -> {})
                .setOnDismissListener(dialog -> {
                    password.setText("");
                    result.setText("");
                })
                .show();
    }
}
