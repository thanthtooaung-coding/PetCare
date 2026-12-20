package com.elysha.petcare.places;

import android.os.Handler;
import android.os.Looper;

/** Runs the latest posted action after a quiet period. Main thread only. */
public final class Debouncer {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final long delayMs;
    private Runnable pending;

    public Debouncer(long delayMs) {
        this.delayMs = delayMs;
    }

    public void post(Runnable action) {
        cancel();
        pending = action;
        handler.postDelayed(action, delayMs);
    }

    public void cancel() {
        if (pending != null) handler.removeCallbacks(pending);
        pending = null;
    }
}
