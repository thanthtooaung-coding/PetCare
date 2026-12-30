package com.elysha.petcare.ui.pets;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.data.model.FavouriteToy;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** A card with a header (title and number of entries) that opens and closes a list of entries. */
class HealthSection {
    private final View root;
    private final View body;
    private final View arrow;
    private final View header;
    private boolean open;

    HealthSection(View root, int icon, int title) {
        this.root = root;
        body = root.findViewById(R.id.health_body);
        arrow = root.findViewById(R.id.health_arrow);
        header = root.findViewById(R.id.health_header);
        ((ImageView) root.findViewById(R.id.health_icon)).setImageResource(icon);
        ((TextView) root.findViewById(R.id.health_title)).setText(title);
        header.setOnClickListener(v -> setOpen(!open));
        setOpen(false);
    }

    void setOpen(boolean open) {
        this.open = open;
        body.setVisibility(open ? View.VISIBLE : View.GONE);
        arrow.setRotation(open ? 180 : 0);
        ViewCompat.setStateDescription(header, header.getContext().getString(open ? R.string.expanded : R.string.collapsed));
    }

    boolean isOpen() { return open; }

    void setAdd(int label, View.OnClickListener onAdd) {
        TextView add = root.findViewById(R.id.health_add);
        add.setVisibility(View.VISIBLE);
        add.setText(label);
        add.setOnClickListener(onAdd);
    }

    /** Hidden when the toy has no photo; a picked photo shows before it is uploaded. */
    static void showPhoto(ImageView view, FavouriteToy toy) {
        view.setTag(R.id.image_loader_tag, null); // drops a download that is still running
        view.setVisibility(toy.getPendingPhoto() == null && toy.getPhotoUrl() == null ? View.GONE : View.VISIBLE);
        if (toy.getPendingPhoto() != null) view.setImageURI(Uri.parse(toy.getPendingPhoto()));
        else if (toy.getPhotoUrl() != null) PetCareApp.container(view.getContext()).imageLoader.load(view, toy.getPhotoUrl(), 160);
    }

    /** {@code onEdit} and {@code onRemove} are null on the details screen, which only shows the entries. */
    <T> void show(List<T> items, Function<T, String[]> text, @Nullable Consumer<T> onEdit, @Nullable Consumer<T> onRemove) {
        ViewGroup box = root.findViewById(R.id.health_items);
        box.removeAllViews();
        for (T item : items) {
            String[] t = text.apply(item);
            View row = LayoutInflater.from(box.getContext()).inflate(R.layout.item_health, box, false);
            ((TextView) row.findViewById(R.id.health_name)).setText(t[0]);
            ((TextView) row.findViewById(R.id.health_text)).setText(t[1]);
            if (item instanceof FavouriteToy) showPhoto(row.findViewById(R.id.health_photo), (FavouriteToy) item);
            if (onEdit != null) row.setOnClickListener(v -> onEdit.accept(item));
            if (onRemove != null) {
                View remove = row.findViewById(R.id.health_remove);
                remove.setVisibility(View.VISIBLE);
                remove.setContentDescription(box.getContext().getString(R.string.health_remove_cd, t[0]));
                remove.setOnClickListener(v -> onRemove.accept(item));
            }
            box.addView(row);
        }
        ((TextView) root.findViewById(R.id.health_count)).setText(items.isEmpty() ? box.getContext().getString(R.string.health_none)
                : box.getContext().getResources().getQuantityString(R.plurals.health_count, items.size(), items.size()));
        // On the details screen an empty section has nothing to open.
        boolean canOpen = onEdit != null || !items.isEmpty();
        header.setEnabled(canOpen);
        arrow.setVisibility(canOpen ? View.VISIBLE : View.INVISIBLE);
        if (!canOpen) setOpen(false);
    }
}
