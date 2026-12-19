package com.elysha.petcare.utils;

import com.elysha.petcare.data.model.Pet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Search over pets by name, species or breed. */
public final class PetFilter {
    private PetFilter() {
    }

    public static List<Pet> search(List<Pet> pets, String query) {
        List<Pet> out = new ArrayList<>();
        if (pets == null) return out;
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        for (Pet p : pets) {
            if (q.isEmpty() || has(p.getName(), q) || has(p.getSpecies(), q) || has(p.getBreed(), q)) out.add(p);
        }
        return out;
    }

    private static boolean has(String s, String q) {
        return s != null && s.toLowerCase(Locale.ROOT).contains(q);
    }
}
