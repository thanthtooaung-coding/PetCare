package com.elysha.petcare.ui.onboarding;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.utils.AppPreferences;
import com.google.android.material.button.MaterialButton;

/**
 * Three-page first-launch introduction. Finishing, skipping or tapping the login link records completion in
 * {@link AppPreferences} and opens {@link LoginActivity}; the screen is never shown again afterwards.
 */
public class OnboardingActivity extends AppCompatActivity {
    private static final int PAGES = 3;

    private ViewPager2 pager;
    private MaterialButton next;
    private LinearLayout dots;
    private AppPreferences prefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.elysha.petcare.ui.common.BaseActivity.matchSystemBarsToTheme(this);
        setContentView(R.layout.activity_onboarding);
        prefs = PetCareApp.container(this).prefs;

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        pager = findViewById(R.id.pager);
        next = findViewById(R.id.next);
        dots = findViewById(R.id.dots);
        pager.setAdapter(new OnboardingAdapter());
        pager.setPageTransformer(OnboardingActivity::transform);
        buildDots();

        findViewById(R.id.skip).setOnClickListener(v -> finishOnboarding());
        findViewById(R.id.have_account).setOnClickListener(v -> finishOnboarding());
        next.setOnClickListener(v -> {
            int page = pager.getCurrentItem();
            if (page >= PAGES - 1) finishOnboarding(); // never moves past the last page
            else pager.setCurrentItem(page + 1, Motion.enabled(this));
        });

        OnBackPressedCallback back = new OnBackPressedCallback(false) {
            @Override public void handleOnBackPressed() {
                pager.setCurrentItem(pager.getCurrentItem() - 1, Motion.enabled(OnboardingActivity.this));
            }
        };
        getOnBackPressedDispatcher().addCallback(this, back);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                render(position, true);
                back.setEnabled(position > 0); // first page: back leaves the app as usual
            }
        });
        int start = pager.getCurrentItem();
        render(start, false);
        back.setEnabled(start > 0);
    }

    /** Fade and slight parallax so pages cross-fade instead of just sliding. */
    private static void transform(@NonNull View page, float position) {
        float abs = Math.abs(position);
        page.setAlpha(1f - Math.min(1f, abs));
        View image = page.findViewById(R.id.image);
        if (image != null) image.setTranslationX(-position * page.getWidth() * 0.25f);
    }

    private void buildDots() {
        int d = getResources().getDimensionPixelSize(R.dimen.onboarding_dot);
        for (int i = 0; i < PAGES; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(d, d);
            lp.setMarginStart(i == 0 ? 0 : d);
            dot.setLayoutParams(lp);
            dot.setBackgroundResource(R.drawable.bg_onboarding_dot);
            dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            dots.addView(dot);
        }
        dots.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    private void render(int page, boolean animate) {
        int small = getResources().getDimensionPixelSize(R.dimen.onboarding_dot);
        int wide = getResources().getDimensionPixelSize(R.dimen.onboarding_dot_selected);
        for (int i = 0; i < dots.getChildCount(); i++) {
            View dot = dots.getChildAt(i);
            boolean selected = i == page;
            dot.setSelected(selected);
            resize(dot, selected ? wide : small, animate && Motion.enabled(this));
        }
        dots.setContentDescription(getString(R.string.onboarding_page_of, page + 1, PAGES));
        next.setText(page == PAGES - 1 ? R.string.onboarding_get_started : R.string.onboarding_next);
    }

    private static void resize(View v, int width, boolean animate) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (!animate || lp.width == width) {
            lp.width = width;
            v.setLayoutParams(lp);
            return;
        }
        ValueAnimator a = ValueAnimator.ofInt(lp.width, width);
        a.setDuration(220);
        a.addUpdateListener(an -> {
            lp.width = (int) an.getAnimatedValue();
            v.setLayoutParams(lp);
        });
        a.start();
    }

    private void finishOnboarding() {
        prefs.setOnboardingDone(true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

}
