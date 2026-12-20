package com.elysha.petcare.ui.places;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Objects;

/** Card list of places; also binds the single preview card on the map. */
public class PlaceAdapter extends ListAdapter<Place, PlaceAdapter.Holder> {
    public interface Callbacks {
        void onOpen(Place p);

        void onFavorite(Place p);

        void onDirections(Place p);
    }

    private final Callbacks callbacks;
    private List<Pet> pets = new java.util.ArrayList<>();
    private String selectedId;

    public PlaceAdapter(Callbacks callbacks) {
        super(new DiffUtil.ItemCallback<Place>() {
            @Override
            public boolean areItemsTheSame(@NonNull Place a, @NonNull Place b) { return Objects.equals(a.getId(), b.getId()); }

            @Override
            public boolean areContentsTheSame(@NonNull Place a, @NonNull Place b) {
                return Objects.equals(a.getName(), b.getName()) && Objects.equals(a.getCategory(), b.getCategory())
                        && Objects.equals(a.getAddress(), b.getAddress()) && a.isFavorite() == b.isFavorite()
                        && Objects.equals(a.getAssociatedPetIds(), b.getAssociatedPetIds())
                        && Objects.equals(a.getPhone(), b.getPhone());
            }
        });
        this.callbacks = callbacks;
    }

    public void setPets(List<Pet> pets) {
        this.pets = pets;
        notifyDataSetChanged();
    }

    public void setSelectedId(String id) {
        this.selectedId = id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_place, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Place p = getItem(position);
        bind(h, p, p.getId() != null && p.getId().equals(selectedId), false, pets, callbacks);
    }

    /** Fills one card view. {@code withDirections} adds the directions button used on the map preview. */
    public static void bind(Holder h, Place p, boolean selected, boolean withDirections, List<Pet> pets, Callbacks cb) {
        PlaceCategory cat = p.categoryEnum();
        android.content.Context c = h.itemView.getContext();
        h.name.setText(p.getName());
        h.category.setText(cat.label);
        String address = p.getAddress();
        h.address.setText(address == null || address.isEmpty() ? c.getString(R.string.place_unnamed_address) : address);
        h.iconBg.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(c, cat.color)));
        h.icon.setImageResource(cat.icon);
        String petNames = petNames(p, pets);
        h.extra.setVisibility(petNames.isEmpty() ? View.GONE : View.VISIBLE);
        h.extra.setText(c.getString(R.string.place_pets_line, petNames));
        h.favorite.setIconResource(p.isFavorite() ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        h.favorite.setContentDescription(c.getString(R.string.place_favorite_cd));
        h.favorite.setIconTint(android.content.res.ColorStateList.valueOf(com.google.android.material.color.MaterialColors.getColor(
                h.itemView, p.isFavorite() ? androidx.appcompat.R.attr.colorPrimary : com.google.android.material.R.attr.colorOnSurfaceVariant)));
        h.favorite.setSelected(p.isFavorite());
        h.favorite.setOnClickListener(v -> cb.onFavorite(p));
        h.directions.setVisibility(withDirections ? View.VISIBLE : View.GONE);
        h.directions.setOnClickListener(v -> cb.onDirections(p));
        h.card.setChecked(selected);
        h.itemView.setOnClickListener(v -> cb.onOpen(p));
    }

    static String petNames(Place p, List<Pet> pets) {
        StringBuilder sb = new StringBuilder();
        for (String id : p.getAssociatedPetIds()) {
            for (Pet pet : pets) {
                if (id.equals(pet.getId())) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(pet.getName());
                }
            }
        }
        return sb.toString();
    }

    public static class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final View iconBg;
        final android.widget.ImageView icon;
        final TextView name;
        final TextView category;
        final TextView address;
        final TextView extra;
        final MaterialButton favorite;
        final MaterialButton directions;

        public Holder(@NonNull View v) {
            super(v);
            card = v.findViewById(R.id.card);
            iconBg = v.findViewById(R.id.icon_bg);
            icon = v.findViewById(R.id.icon);
            name = v.findViewById(R.id.name);
            category = v.findViewById(R.id.category);
            address = v.findViewById(R.id.address);
            extra = v.findViewById(R.id.extra);
            favorite = v.findViewById(R.id.favorite);
            directions = v.findViewById(R.id.directions);
            card.setCheckable(true);
        }
    }
}
