package com.elysha.petcare.ui.common;

import android.content.Context;
import android.provider.Settings;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;

import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;

/**
 * Small motion helpers (PetCare-Design/Redesign/motion-system.md). Every helper is a no-op when the
 * user has turned system animations off, so state changes stay instant and nothing blocks input.
 */
public final class Motion {
    private Motion() {
    }

    public static boolean enabled(Context c) {
        return Settings.Global.getFloat(c.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
    }

    /** Spring-like pop used when a task is completed: 1 -> 1.03 -> 1 in about 350 ms. */
    public static void pop(View v) {
        if (!enabled(v.getContext())) return;
        v.animate().cancel();
        v.animate().scaleX(1.03f).scaleY(1.03f).setDuration(120)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(230)
                        .setInterpolator(new OvershootInterpolator(2f)).start())
                .start();
    }

    /** Error feedback: the field wiggles twice (6 dp). */
    public static void wiggle(View v) {
        if (!enabled(v.getContext())) return;
        float d = 6f * v.getResources().getDisplayMetrics().density;
        v.animate().cancel();
        v.animate().translationX(d).setDuration(50).withEndAction(() ->
                v.animate().translationX(-d).setDuration(80).withEndAction(() ->
                        v.animate().translationX(d / 2).setDuration(80).withEndAction(() ->
                                v.animate().translationX(0).setDuration(50).start()).start()).start()).start();
    }

    /**
     * Staggered entrance for the rows of a list: each row slides up and fades in a few milliseconds after the
     * previous one. Runs once per list view, only for the first non-empty data, and not at all when system
     * animations are off. It is a layout animation, so RecyclerView's default item animator (needed for swipe
     * snap-back) is untouched.
     */
    public static void staggerOnce(RecyclerView rv) {
        if (!enabled(rv.getContext()) || rv.getTag(R.id.stagger_done) != null) return;
        rv.setTag(R.id.stagger_done, Boolean.TRUE);
        rv.setLayoutAnimation(AnimationUtils.loadLayoutAnimation(rv.getContext(), R.anim.layout_stagger));
        rv.scheduleLayoutAnimation();
    }

    /** Logo entrance on the splash screen: scale 0.8 -> 1 with overshoot, with a fade. */
    public static void springIn(View v) {
        if (!enabled(v.getContext())) return;
        v.setScaleX(0.8f);
        v.setScaleY(0.8f);
        v.setAlpha(0f);
        v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(450)
                .setInterpolator(new OvershootInterpolator(1.6f)).start();
    }
}
