package com.elysha.petcare.ui.common;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import com.elysha.petcare.R;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/** Bottom sheet with the photo actions: pick from the system picker, remove, or cancel. */
public final class PhotoSheet {
    private PhotoSheet() {
    }

    public static void show(Activity a, int titleRes, boolean hasPhoto, Runnable onChoose, Runnable onRemove) {
        BottomSheetDialog sheet = new BottomSheetDialog(a);
        View content = a.getLayoutInflater().inflate(R.layout.sheet_photo, null);
        ((TextView) content.findViewById(R.id.sheet_title)).setText(titleRes);
        content.findViewById(R.id.sheet_remove).setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        content.findViewById(R.id.sheet_choose).setOnClickListener(v -> {
            sheet.dismiss();
            onChoose.run();
        });
        content.findViewById(R.id.sheet_remove).setOnClickListener(v -> {
            sheet.dismiss();
            onRemove.run();
        });
        content.findViewById(R.id.sheet_cancel).setOnClickListener(v -> sheet.dismiss());
        sheet.setContentView(content);
        // Landscape tablets would otherwise open it half-collapsed with the actions off screen.
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.show();
    }
}
