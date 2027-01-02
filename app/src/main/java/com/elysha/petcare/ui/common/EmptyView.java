package com.elysha.petcare.ui.common;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
import com.google.android.material.button.MaterialButton;

/** Wraps the included layout_empty so screens can show empty or error states in one line. */
public class EmptyView {
    private final View root;
    private final ImageView icon;
    private final TextView title;
    private final TextView message;
    private final MaterialButton action;

    public EmptyView(View root) {
        this.root = root;
        icon = root.findViewById(R.id.empty_icon);
        title = root.findViewById(R.id.empty_title);
        message = root.findViewById(R.id.empty_message);
        action = root.findViewById(R.id.empty_action);
    }

    public void show(int iconRes, int titleRes, int messageRes, int actionRes, View.OnClickListener onAction) {
        boolean illustrated = iconRes == R.drawable.onboarding_all_pets || iconRes == R.drawable.onboarding_daily_care;
        int inset = illustrated ? 0 : icon.getResources().getDimensionPixelSize(R.dimen.empty_illustration_padding);
        icon.setPadding(inset, inset, inset, inset);
        icon.setBackgroundResource(illustrated ? 0 : R.drawable.bg_empty_icon);
        icon.setImageTintList(illustrated ? null : ContextCompat.getColorStateList(icon.getContext(), R.color.primary));
        icon.setImageResource(iconRes);
        title.setText(titleRes);
        message.setText(messageRes);
        if (actionRes != 0 && onAction != null) {
            action.setText(actionRes);
            action.setOnClickListener(onAction);
            action.setVisibility(View.VISIBLE);
        } else {
            action.setVisibility(View.GONE);
        }
        root.setVisibility(View.VISIBLE);
    }

    public void hide() {
        root.setVisibility(View.GONE);
    }
}
