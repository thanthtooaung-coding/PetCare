package com.elysha.petcare.places;

import static org.junit.Assert.*;

import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class PlaceFilterTest {
    private static Place place(String id, String name, PlaceCategory c, String address, boolean fav, long created) {
        Place p = new Place();
        p.setId(id);
        p.setName(name);
        p.setCategory(c.name());
        p.setAddress(address);
        p.setFavorite(fav);
        p.setCreatedAt(new Date(created));
        return p;
    }

    private final List<Place> all = Arrays.asList(
            place("1", "Happy Paws Vet", PlaceCategory.VETERINARY, "1 Main St", false, 300),
            place("2", "Bark Park", PlaceCategory.DOG_PARK, "River Road", true, 100),
            place("3", "Fluffy Grooming", PlaceCategory.GROOMING, "2 Main St", true, 200));

    private static List<String> ids(List<Place> l) {
        List<String> out = new ArrayList<>();
        for (Place p : l) out.add(p.getId());
        return out;
    }

    @Test public void allCategoriesSortedByName() {
        assertEquals(Arrays.asList("2", "3", "1"), ids(PlaceFilter.apply(all, "", null, PlaceFilter.Sort.NAME)));
    }

    @Test public void categoryFilterKeepsOnlyThatCategory() {
        assertEquals(Arrays.asList("2"), ids(PlaceFilter.apply(all, "", PlaceCategory.DOG_PARK, PlaceFilter.Sort.NAME)));
        assertTrue(PlaceFilter.apply(all, "", PlaceCategory.SHELTER, PlaceFilter.Sort.NAME).isEmpty());
    }

    @Test public void searchMatchesNameAddressAndNotesIgnoringCase() {
        assertEquals(Arrays.asList("3", "1"), ids(PlaceFilter.apply(all, "main", null, PlaceFilter.Sort.NAME)));
        assertEquals(Arrays.asList("2"), ids(PlaceFilter.apply(all, "  BARK ", null, PlaceFilter.Sort.NAME)));
        all.get(0).setNotes("Ask for Dr Aye");
        assertEquals(Arrays.asList("1"), ids(PlaceFilter.apply(all, "dr aye", null, PlaceFilter.Sort.NAME)));
    }

    @Test public void searchAndCategoryCombine() {
        assertEquals(Arrays.asList("3"), ids(PlaceFilter.apply(all, "main", PlaceCategory.GROOMING, PlaceFilter.Sort.NAME)));
    }

    @Test public void newestFirstAndFavouritesFirst() {
        assertEquals(Arrays.asList("1", "3", "2"), ids(PlaceFilter.apply(all, "", null, PlaceFilter.Sort.NEWEST)));
        assertEquals(Arrays.asList("2", "3", "1"), ids(PlaceFilter.apply(all, "", null, PlaceFilter.Sort.FAVORITES_FIRST)));
    }

    @Test public void nullListAndNullQueryAreSafe() {
        assertTrue(PlaceFilter.apply(null, null, null, null).isEmpty());
        assertEquals(3, PlaceFilter.apply(all, null, null, null).size());
    }
}
