package com.elysha.petcare.places;

import com.elysha.petcare.data.model.Place;

import java.util.List;

/** Helpers for appointments (care tasks) that point at a saved place by id. */
public final class PlaceLinks {
    private PlaceLinks() {
    }

    /** The place with this id, or null when the id is empty or the place was deleted (a dangling reference). */
    public static Place find(List<Place> places, String placeId) {
        if (placeId == null || placeId.isEmpty() || places == null) return null;
        for (Place p : places) if (placeId.equals(p.getId())) return p;
        return null;
    }

    /** Display name for a task's place; null when there is none, so the UI simply shows "No location". */
    public static String nameFor(List<Place> places, String placeId) {
        Place p = find(places, placeId);
        return p == null ? null : p.getName();
    }

    /** Index in {@code places} of the place to preselect in a dropdown, or -1. */
    public static int indexOf(List<Place> places, String placeId) {
        if (placeId == null || places == null) return -1;
        for (int i = 0; i < places.size(); i++) if (placeId.equals(places.get(i).getId())) return i;
        return -1;
    }
}
