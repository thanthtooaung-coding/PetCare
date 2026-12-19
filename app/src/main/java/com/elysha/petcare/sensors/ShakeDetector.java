package com.elysha.petcare.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Detects a deliberate shake from accelerometer samples. The threshold, the number of
 * strong movements and the cooldown are design decisions that can be tuned here.
 */
public class ShakeDetector implements SensorEventListener {
    public interface OnShakeListener {
        void onShake();
    }

    public static final float THRESHOLD_G = 2.7f;
    public static final int REQUIRED_JERKS = 3;
    public static final long JERK_WINDOW_MS = 1200;
    public static final long MIN_JERK_GAP_MS = 120;
    public static final long COOLDOWN_MS = 3000;

    private static final float GRAVITY = 9.80665f;

    private final OnShakeListener listener;
    private SensorManager sensorManager;
    private int jerks;
    private long firstJerkAt;
    private long lastJerkAt;
    private long lastShakeAt = -COOLDOWN_MS;

    public ShakeDetector(OnShakeListener listener) {
        this.listener = listener;
    }

    /** Starts listening. Call from onResume and pair with {@link #stop()} in onPause. */
    public boolean start(SensorManager manager) {
        stop();
        if (manager == null) return false;
        Sensor accel = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (accel == null) return false;
        sensorManager = manager;
        reset();
        return manager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI);
    }

    public void stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
            sensorManager = null;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.values == null || event.values.length < 3) return;
        long nowMs = event.timestamp / 1_000_000L;
        onSample(event.values[0], event.values[1], event.values[2], nowMs);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    /** Feeds one sample (m/s²). Returns true when a shake was reported to the listener. */
    public boolean onSample(float x, float y, float z, long nowMs) {
        float g = (float) Math.sqrt(x * x + y * y + z * z) / GRAVITY;
        if (g < THRESHOLD_G) return false;
        if (nowMs - lastShakeAt < COOLDOWN_MS) return false;
        if (nowMs - lastJerkAt < MIN_JERK_GAP_MS) return false;
        if (jerks == 0 || nowMs - firstJerkAt > JERK_WINDOW_MS) {
            jerks = 0;
            firstJerkAt = nowMs;
        }
        jerks++;
        lastJerkAt = nowMs;
        if (jerks >= REQUIRED_JERKS) {
            jerks = 0;
            lastShakeAt = nowMs;
            if (listener != null) listener.onShake();
            return true;
        }
        return false;
    }

    public void reset() {
        jerks = 0;
        lastJerkAt = 0;
        firstJerkAt = 0;
    }
}
