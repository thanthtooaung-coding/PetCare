package com.elysha.petcare.ui.pets;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.ImageLoader;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

public class PetAdapter extends ListAdapter<Pet, PetAdapter.Holder> {
    public interface Listener {
        void onOpen(Pet pet);
    }

    private final Listener listener;
    private final ImageLoader images;
    private String selectedId;

    /** Highlights the row whose details are shown in the tablet detail pane. */
    public void setSelectedId(String id) {
        if (java.util.Objects.equals(id, selectedId)) return;
        selectedId = id;
        notifyDataSetChanged();
    }

    public PetAdapter(ImageLoader images, Listener listener) {
        super(new DiffUtil.ItemCallback<Pet>() {
            @Override
            public boolean areItemsTheSame(@NonNull Pet a, @NonNull Pet b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Pet a, @NonNull Pet b) {
                return Objects.equals(a.getName(), b.getName()) && Objects.equals(a.getSpecies(), b.getSpecies())
                        && Objects.equals(a.getBreed(), b.getBreed()) && Objects.equals(a.getBirthday(), b.getBirthday())
                        && Objects.equals(a.getPhotoPath(), b.getPhotoPath());
            }
        });
        this.images = images;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pet, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Pet p = getItem(position);
        Context c = h.itemView.getContext();
        h.name.setText(p.getName());
        String breed = p.getBreed() == null || p.getBreed().trim().isEmpty() ? "" : " · " + p.getBreed();
        h.species.setText((p.getSpecies() == null ? "" : p.getSpecies()) + breed);
        String age = DateUtils.ageText(p.getBirthday(), LocalDate.now(), ZoneId.systemDefault());
        h.age.setText(age == null || age.isEmpty() ? c.getString(R.string.age_unknown) : age);
        h.photo.setImageResource(R.drawable.ic_pet_placeholder);
        images.load(h.photo, p.getPhotoPath(), 160);
        h.itemView.setOnClickListener(v -> listener.onOpen(p));
        if (h.itemView instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) h.itemView;
            card.setCheckable(true);
            card.setCheckedIcon(null);
            card.setChecked(p.getId().equals(selectedId));
        }
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final TextView name;
        final TextView species;
        final TextView age;

        Holder(View v) {
            super(v);
            photo = v.findViewById(R.id.pet_photo);
            name = v.findViewById(R.id.pet_name);
            species = v.findViewById(R.id.pet_species);
            age = v.findViewById(R.id.pet_age);
        }
    }
}
