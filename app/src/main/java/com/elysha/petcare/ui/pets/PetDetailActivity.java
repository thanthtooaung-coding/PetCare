package com.elysha.petcare.ui.pets;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.common.BaseActivity;

/** Phone host for {@link PetDetailFragment}; tablets show the same fragment inside the Pets tab. */
public class PetDetailActivity extends BaseActivity {
    private static final String EXTRA_ID = "pet_id";

    public static Intent intent(Context c, String petId) {
        return new Intent(c, PetDetailActivity.class).putExtra(EXTRA_ID, petId);
    }

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_pet_detail);
        applyInsets();
        if (state == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.detail_fragment, PetDetailFragment.newInstance(getIntent().getStringExtra(EXTRA_ID), false))
                    .commit();
        }
    }
}
