package com.elysha.petcare.map;

import android.content.Intent;
import android.net.Uri;
import android.widget.TextView;

import com.elysha.petcare.R;

/** The visible OpenStreetMap credit that has to stay on every map (opens the copyright page). */
public final class MapAttribution {
    private MapAttribution() {
    }

    public static void bind(TextView view) {
        view.setText(MapStyleProvider.attributionText());
        view.setOnClickListener(v -> {
            try {
                v.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright")));
            } catch (Exception ignored) {
                // No browser: the credit is still visible.
            }
        });
        view.setContentDescription(view.getContext().getString(R.string.map_attribution_cd));
    }
}
