package com.elysha.petcare.places;

import static org.junit.Assert.*;

import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Place;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PlaceLinksTest {
    private static Place place(String id, String name) {
        Place p = new Place();
        p.setId(id);
        p.setName(name);
        return p;
    }

    private final List<Place> places = Arrays.asList(place("a", "Vet"), place("b", "Park"));

    @Test public void findsAPlaceById() {
        assertEquals("Park", PlaceLinks.nameFor(places, "b"));
        assertEquals(1, PlaceLinks.indexOf(places, "b"));
    }

    @Test public void missingOrDeletedPlacesResolveToNothing() {
        assertNull(PlaceLinks.find(places, "zzz"));
        assertNull(PlaceLinks.nameFor(places, null));
        assertNull(PlaceLinks.nameFor(places, ""));
        assertNull(PlaceLinks.nameFor(null, "a"));
        assertEquals(-1, PlaceLinks.indexOf(places, "zzz"));
    }

    @Test public void oldAppointmentsWithoutAPlaceStillWork() {
        CareTask t = new CareTask();   // as read from a document written before places existed
        assertNull(t.getPlaceId());
        assertNull(PlaceLinks.nameFor(places, t.getPlaceId()));
    }

    @Test public void appointmentKeepsItsPlaceWhenCopied() {
        CareTask t = new CareTask();
        t.setPlaceId("a");
        CareTask copy = com.elysha.petcare.utils.ModelCopy.of(t);
        assertEquals("a", copy.getPlaceId());
    }
}
