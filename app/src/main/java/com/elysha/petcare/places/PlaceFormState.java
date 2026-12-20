package com.elysha.petcare.places;

import com.elysha.petcare.data.model.Place;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** The editable draft behind the Add/Edit Place form. Pure Java, so validation and mapping are unit-tested. */
public class PlaceFormState {
    public static final class Errors {
        public int name;
        public int category;
        public int location;
        public int phone;

        public boolean any() { return name != 0 || category != 0 || location != 0 || phone != 0; }
    }

    public String name = "";
    public String category;          // PlaceCategory name, null until chosen
    public String address = "";
    public Double latitude;
    public Double longitude;
    public String phone = "";
    public String notes = "";
    public final Set<String> petIds = new LinkedHashSet<>();
    public boolean favorite;

    public static PlaceFormState from(Place p) {
        PlaceFormState s = new PlaceFormState();
        s.name = nz(p.getName());
        s.category = p.getCategory();
        s.address = nz(p.getAddress());
        s.latitude = p.getLatitude();
        s.longitude = p.getLongitude();
        s.phone = nz(p.getPhone());
        s.notes = nz(p.getNotes());
        s.petIds.addAll(p.getAssociatedPetIds());
        s.favorite = p.isFavorite();
        return s;
    }

    public Errors validate() {
        Errors e = new Errors();
        e.name = PlaceValidator.nameError(name);
        e.category = PlaceValidator.categoryError(category);
        e.location = PlaceValidator.locationError(latitude, longitude);
        e.phone = PlaceValidator.phoneError(phone);
        return e;
    }

    /** Copies the (validated) draft onto a place. Blank optional fields become null so they are not stored empty. */
    public Place applyTo(Place target) {
        target.setName(name.trim());
        target.setCategory(category);
        target.setAddress(blankToNull(address, PlaceValidator.ADDRESS_MAX));
        target.setLatitude(latitude);
        target.setLongitude(longitude);
        target.setPhone(blankToNull(phone, PlaceValidator.PHONE_MAX));
        target.setNotes(blankToNull(notes, PlaceValidator.NOTES_MAX));
        target.setAssociatedPetIds(new ArrayList<>(petIds));
        target.setFavorite(favorite);
        return target;
    }

    /** True when the draft differs from the saved place (used for the "discard changes?" prompt). */
    public boolean differsFrom(Place original) {
        if (original == null) return !isBlank();
        PlaceFormState o = from(original);
        return !Objects.equals(name.trim(), o.name.trim()) || !Objects.equals(category, o.category)
                || !Objects.equals(address.trim(), o.address.trim()) || !Objects.equals(latitude, o.latitude)
                || !Objects.equals(longitude, o.longitude) || !Objects.equals(phone.trim(), o.phone.trim())
                || !Objects.equals(notes.trim(), o.notes.trim()) || !petIds.equals(o.petIds) || favorite != o.favorite;
    }

    /** True when nothing was entered at all. */
    public boolean isBlank() {
        return name.trim().isEmpty() && category == null && address.trim().isEmpty() && latitude == null && longitude == null
                && phone.trim().isEmpty() && notes.trim().isEmpty() && petIds.isEmpty() && !favorite;
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static String blankToNull(String s, int max) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) return null;
        return t.length() > max ? t.substring(0, max) : t;
    }
}
