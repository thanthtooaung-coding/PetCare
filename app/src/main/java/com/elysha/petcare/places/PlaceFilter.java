package com.elysha.petcare.places;

import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Search, category filter and sort for the Places map and list. Pure Java. */
public final class PlaceFilter {
    public enum Sort { NAME, NEWEST, FAVORITES_FIRST }

    private PlaceFilter() {
    }

    /** category == null means "All". The query matches name, address and notes, case-insensitively. */
    public static List<Place> apply(List<Place> all, String query, PlaceCategory category, Sort sort) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Place> out = new ArrayList<>();
        if (all == null) return out;
        for (Place p : all) {
            if (category != null && p.categoryEnum() != category) continue;
            if (!q.isEmpty() && !matches(p, q)) continue;
            out.add(p);
        }
        Comparator<Place> byName = (a, b) -> lower(a.getName()).compareTo(lower(b.getName()));
        switch (sort == null ? Sort.NAME : sort) {
            case NEWEST:
                out.sort((a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return byName.compare(a, b);
                    if (a.getCreatedAt() == null) return -1; // just written, not yet stamped by the server
                    if (b.getCreatedAt() == null) return 1;
                    int c = b.getCreatedAt().compareTo(a.getCreatedAt());
                    return c != 0 ? c : byName.compare(a, b);
                });
                break;
            case FAVORITES_FIRST:
                out.sort((a, b) -> a.isFavorite() != b.isFavorite() ? (a.isFavorite() ? -1 : 1) : byName.compare(a, b));
                break;
            default:
                out.sort(byName);
        }
        return out;
    }

    private static boolean matches(Place p, String q) {
        return lower(p.getName()).contains(q) || lower(p.getAddress()).contains(q) || lower(p.getNotes()).contains(q);
    }

    private static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
