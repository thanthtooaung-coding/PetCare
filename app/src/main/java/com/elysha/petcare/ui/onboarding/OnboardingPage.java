package com.elysha.petcare.ui.onboarding;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.elysha.petcare.R;

/** One onboarding screen: its illustration (packaged in the APK) and copy. */
public final class OnboardingPage {
    public final @DrawableRes int image;
    public final @StringRes int imageDescription;
    public final @StringRes int title;
    public final @StringRes int text;

    OnboardingPage(int image, int imageDescription, int title, int text) {
        this.image = image;
        this.imageDescription = imageDescription;
        this.title = title;
        this.text = text;
    }

    public static OnboardingPage[] all() {
        return new OnboardingPage[] {
                new OnboardingPage(R.drawable.onboarding_welcome, R.string.onboarding_1_image, R.string.onboarding_1_title, R.string.onboarding_1_text),
                new OnboardingPage(R.drawable.onboarding_daily_care, R.string.onboarding_2_image, R.string.onboarding_2_title, R.string.onboarding_2_text),
                new OnboardingPage(R.drawable.onboarding_all_pets, R.string.onboarding_3_image, R.string.onboarding_3_title, R.string.onboarding_3_text),
        };
    }
}
