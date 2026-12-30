package com.elysha.petcare.data;

import static org.junit.Assert.*;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.*;
import com.elysha.petcare.utils.ModelCopy;

import org.junit.Test;

import java.io.*;
import java.util.ArrayList;
import java.util.Date;

public class PetHealthTest {
    @Test public void aPetSavedBeforeTheHealthListsExistedHasEmptyLists() {
        Pet old = new Pet();
        assertTrue(old.getAllergies().isEmpty() && old.getVaccinations().isEmpty() && old.getFavouriteToys().isEmpty());
        old.setAllergies(null); // what Firestore does with a null field
        old.setVaccinations(null);
        old.setFavouriteToys(null);
        assertTrue(old.getAllergies().isEmpty() && old.getVaccinations().isEmpty() && old.getFavouriteToys().isEmpty());
    }

    @Test public void editingACopyLeavesThePetInTheListAlone() {
        Pet p = new Pet();
        p.getAllergies().add(new Allergy());
        ModelCopy.of(p).getAllergies().clear();
        assertEquals(1, p.getAllergies().size());
    }

    @Test public void unknownKeysGetTheLastLabel() {
        assertEquals(R.string.allergy_food, Choices.label(Choices.ALLERGY_TYPES, Choices.ALLERGY_TYPE_LABELS, "FOOD"));
        assertEquals(R.string.severity_unknown, Choices.label(Choices.SEVERITIES, Choices.SEVERITY_LABELS, "???"));
        assertEquals(R.string.toy_other, Choices.label(Choices.TOY_CATEGORIES, Choices.TOY_CATEGORY_LABELS, null));
    }

    /** The form keeps unsaved entries in a Bundle when the screen is turned. */
    @Test public void unsavedEntriesSurviveSerialisation() throws Exception {
        Vaccination v = new Vaccination();
        v.setName("Rabies");
        v.setGivenOn(new Date(1000));
        v.setNextDue(new Date(2000));
        ArrayList<Vaccination> list = new ArrayList<>();
        list.add(v);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ObjectOutputStream(bytes).writeObject(list);
        Vaccination back = (Vaccination) ((ArrayList<?>) new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject()).get(0);
        assertEquals("Rabies", back.getName());
        assertEquals(new Date(2000), back.getNextDue());
    }
}
