package com.elysha.petcare.ui.common;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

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
