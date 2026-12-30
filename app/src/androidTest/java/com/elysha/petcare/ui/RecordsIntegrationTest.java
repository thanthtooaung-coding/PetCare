package com.elysha.petcare.ui;

import static com.elysha.petcare.ui.TestSupport.*;
import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.PetInBinException;
import com.elysha.petcare.bin.RetentionPolicy;
import com.elysha.petcare.data.model.Allergy;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.data.model.FavouriteToy;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Vaccination;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** The repositories against the Firestore emulator with the real security rules, without any screen. */
@RunWith(AndroidJUnit4.class)
public class RecordsIntegrationTest {
    private static final long DAY = 24 * 3600_000L;
    private final AppContainer app = PetCareApp.container(InstrumentationRegistry.getInstrumentation().getTargetContext());

    @Before public void setUp() throws Exception {
        signInFresh();
    }

    @After public void tearDown() {
        signOut();
    }

    private static DeletedItem task(String id) { return new DeletedItem(DeletedItem.Type.TASK, id, id); }
    private static DeletedItem pet(String id) { return new DeletedItem(DeletedItem.Type.PET, id, id); }

    /** The repository's own tasks finish when written locally; this waits for the server too. */
    private static void settle() throws Exception {
        await(FirebaseFirestore.getInstance().waitForPendingWrites());
    }

    // ---- Recycle Bin ----

    @Test public void aDeletedTaskIsMarkedRestoredAndMarkedAgainWithANewDate() throws Exception {
        putPet("p", "Milo", "Cat");
        putTask("t", "Feed", "p", "Milo", at(1, 8, 0), false);
        await(col("reminders").document("t").set(map("taskId", "t", "title", "Feed")));

        await(app.recycleBin.delete(task("t")));
        settle();
        DocumentSnapshot d = read("careTasks", "t");
        Date first = d.getDate("deletedAt");
        assertEquals(RetentionPolicy.expireAt(first), d.getDate("expireAt"));
        assertFalse("no reminder for a deleted task", read("reminders", "t").exists());

        await(app.recycleBin.restore(task("t")));
        settle();
        d = read("careTasks", "t");
        assertFalse("a restored record must not expire", d.contains("deletedAt") || d.contains("expireAt") || d.contains("deletedWith"));
        assertEquals("Feed", d.getString("title"));
        assertTrue("the reminder is back", read("reminders", "t").exists());

        Thread.sleep(20);
        await(app.recycleBin.delete(task("t")));
        settle();
        d = read("careTasks", "t");
        assertTrue("deleting again starts a new period", d.getDate("deletedAt").after(first));
        assertEquals(RetentionPolicy.expireAt(d.getDate("deletedAt")), d.getDate("expireAt"));
    }

    @Test public void aRoutineTaskIsSkippedWhileDeletedAndUnskippedWhenRestored() throws Exception {
        putPet("p", "Milo", "Cat");
        put("careRoutines", "r", "title", "Breakfast", "petId", "p", "petName", "Milo", "frequency", "DAILY", "hour", 8, "active", true);
        put("careTasks", "r_x", "title", "Breakfast", "petId", "p", "petName", "Milo", "dueAt", at(1, 8, 0), "completed", false, "routineId", "r");
        await(app.recycleBin.delete(task("r_x")));
        settle();
        assertEquals(1, ((List<?>) read("careRoutines", "r").get("skippedDates")).size());
        await(app.recycleBin.restore(task("r_x")));
        settle();
        assertEquals(Collections.emptyList(), read("careRoutines", "r").get("skippedDates"));
    }

    @Test public void aPetTakesItsRecordsAlongAndBringsBackOnlyThose() throws Exception {
        putPet("p", "Milo", "Cat");
        putTask("own", "Feed", "p", "Milo", at(1, 8, 0), false);
        putTask("earlier", "Walk", "p", "Milo", at(1, 9, 0), false);
        put("careRoutines", "r", "title", "Breakfast", "petId", "p", "petName", "Milo", "frequency", "DAILY", "hour", 8, "active", true);
        put("taskCompletions", "c", "taskId", "own", "petId", "p", "completedAt", at(0, 8, 0));
        putExpense("e", "Food", 500, "FOOD", at(0, 0, 0), "p", "Milo");
        await(app.recycleBin.delete(task("earlier")));
        settle();

        await(app.recycleBin.delete(pet("p")));
        settle();
        for (String[] ref : new String[][]{{"careTasks", "own"}, {"careRoutines", "r"}, {"taskCompletions", "c"}}) {
            assertEquals(ref[1], "p", read(ref[0], ref[1]).getString("deletedWith"));
        }
        assertFalse("spending is the owner's record and stays", read("expenses", "e").contains("deletedAt"));
        try {
            await(app.recycleBin.restore(task("earlier")));
            fail("a task can't come back without its pet");
        } catch (ExecutionException e) {
            assertTrue(e.getCause() instanceof PetInBinException);
        }

        await(app.recycleBin.restore(pet("p")));
        settle();
        assertFalse(read("pets", "p").contains("deletedAt"));
        assertFalse(read("careTasks", "own").contains("deletedAt"));
        assertFalse(read("taskCompletions", "c").contains("deletedAt"));
        assertTrue("deleted by the user before the pet: stays in the bin", read("careTasks", "earlier").contains("deletedAt"));
    }

    @Test public void deletingForeverRemovesThePetAndItsRecordsButNotItsExpenses() throws Exception {
        putPet("p", "Milo", "Cat");
        putTask("t", "Feed", "p", "Milo", at(1, 8, 0), false);
        putExpense("e", "Food", 500, "FOOD", at(0, 0, 0), "p", "Milo");
        await(app.recycleBin.delete(pet("p")));
        settle();
        await(app.recycleBin.deleteForever(pet("p")));
        settle();
        assertFalse(read("pets", "p").exists());
        assertFalse(read("careTasks", "t").exists());
        assertTrue(read("expenses", "e").exists());
    }

    @Test public void theCleanUpRemovesOnlyWhatIsOlderThanThirtyDays() throws Exception {
        Date now = new Date();
        putPet("live", "Live", "Cat");
        for (int age : new int[]{29, 31}) {
            Date deleted = new Date(now.getTime() - age * DAY);
            put("pets", "d" + age, "name", "Old", "species", "Cat", "deletedAt", deleted, "expireAt", RetentionPolicy.expireAt(deleted));
        }
        // One minute before and exactly at the limit, seen from "now".
        Date edge = new Date(now.getTime() - 30 * DAY);
        put("expenses", "edge", "title", "x", "amountMinor", 1L, "currency", "USD", "category", "OTHER", "date", now,
                "petIds", Collections.singletonList("live"), "petNames", Collections.singletonList("Live"), "deletedAt", edge, "expireAt", RetentionPolicy.expireAt(edge));
        Date almost = new Date(edge.getTime() + 60_000);
        put("places", "almost", "name", "Vet", "category", "VETERINARY", "latitude", 1.0, "longitude", 1.0, "associatedPetIds", Collections.emptyList(),
                "isFavorite", false, "deletedAt", almost, "expireAt", RetentionPolicy.expireAt(almost));

        assertEquals(2, (int) await(app.recycleBin.purgeExpired(now)));
        assertFalse(read("pets", "d31").exists());
        assertFalse(read("expenses", "edge").exists());
        assertTrue(read("pets", "d29").exists());
        assertTrue(read("places", "almost").exists());
        assertTrue(read("pets", "live").exists());
        assertEquals("nothing left to do", 0, (int) await(app.recycleBin.purgeExpired(now)));
    }

    // ---- Expenses ----

    @Test public void anExpenseKeepsEveryFieldAndCanBeChangedDeletedAndRestored() throws Exception {
        Expense e = new Expense();
        e.setTitle("Check-up");
        e.setAmountMinor(4550);
        e.setCurrency("USD");
        e.setCategory("VETERINARY");
        e.setDate(at(0, 0, 0));
        e.setPetIds(Arrays.asList("p1", "p2"));
        e.setPetNames(Arrays.asList("Milo", "Biscuit"));
        e.setProvider("Happy Paws");
        e.setPurpose("Yearly check");
        e.setNextDate(at(365, 0, 0));
        await(app.expenseRepository.saveExpense(e));
        DocumentSnapshot d = await(col("expenses").get()).getDocuments().get(0);
        Expense saved = d.toObject(Expense.class);
        assertEquals(4550, saved.getAmountMinor());
        assertEquals(Arrays.asList("p1", "p2"), saved.getPetIds());
        assertEquals("Happy Paws", saved.getProvider());
        assertEquals(at(365, 0, 0), saved.getNextDate());
        assertNotNull(saved.getCreatedAt());

        saved.setAmountMinor(5000);
        await(app.expenseRepository.saveExpense(saved));
        assertEquals(5000L, (long) read("expenses", d.getId()).getLong("amountMinor"));
        assertEquals("changed, not added", 1, await(col("expenses").get()).size());

        DeletedItem item = new DeletedItem(DeletedItem.Type.EXPENSE, d.getId(), "Check-up");
        await(app.recycleBin.delete(item));
        settle();
        assertTrue(read("expenses", d.getId()).contains("deletedAt"));
        await(app.recycleBin.restore(item));
        settle();
        assertFalse(read("expenses", d.getId()).contains("deletedAt"));
        await(app.recycleBin.deleteForever(item));
        settle();
        assertFalse(read("expenses", d.getId()).exists());
    }

    // ---- Pet health ----

    @Test public void healthListsAreStoredWithThePet() throws Exception {
        Pet p = new Pet();
        p.setName("Milo");
        p.setSpecies("Cat");
        Allergy a = new Allergy();
        a.setName("Chicken");
        a.setType("FOOD");
        a.setSeverity("SEVERE");
        p.getAllergies().add(a);
        Vaccination v = new Vaccination();
        v.setName("Rabies");
        v.setGivenOn(at(-10, 0, 0));
        v.setNextDue(at(355, 0, 0));
        p.getVaccinations().add(v);
        FavouriteToy t = new FavouriteToy();
        t.setName("Red ball");
        t.setCategory("BALL");
        t.setPhotoUrl("https://example.com/toy.jpg");
        t.setPhotoId("abc");
        t.setPendingPhoto("content://not-uploaded");
        p.getFavouriteToys().add(t);
        await(col("pets").document("p").set(p));
        Pet back = read("pets", "p").toObject(Pet.class);
        assertEquals("SEVERE", back.getAllergies().get(0).getSeverity());
        assertEquals(at(355, 0, 0), back.getVaccinations().get(0).getNextDue());
        assertEquals("Red ball", back.getFavouriteToys().get(0).getName());
        assertEquals("abc", back.getFavouriteToys().get(0).getPhotoId());
        java.util.Map<?, ?> stored = (java.util.Map<?, ?>) ((java.util.List<?>) read("pets", "p").get("favouriteToys")).get(0);
        assertFalse("a photo that only exists on this phone is not stored", stored.containsKey("pendingPhoto"));
    }

    @Test public void aPetFromBeforeThisVersionStillLoads() throws Exception {
        putPet("old", "Milo", "Cat");
        put("pets", "nulls", "name", "Nulls", "species", "Cat", "allergies", null, "vaccinations", null, "favouriteToys", null);
        for (String id : new String[]{"old", "nulls"}) {
            Pet p = read("pets", id).toObject(Pet.class);
            assertTrue(p.getAllergies().isEmpty() && p.getVaccinations().isEmpty() && p.getFavouriteToys().isEmpty());
        }
    }

    // ---- Users ----

    @Test public void anotherUserSeesNeitherExpensesNorTheBin() throws Exception {
        String alice = com.google.firebase.auth.FirebaseAuth.getInstance().getUid();
        putExpense("e", "Food", 500, "FOOD", at(0, 0, 0), "p", "Milo");
        putPet("p", "Milo", "Cat");
        await(app.recycleBin.delete(pet("p")));
        settle();
        signInFresh();
        for (String name : new String[]{"expenses", "pets"}) {
            try {
                await(FirebaseFirestore.getInstance().collection("users").document(alice).collection(name).get());
                fail(name + " of another user could be read");
            } catch (ExecutionException e) {
                assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, ((FirebaseFirestoreException) e.getCause()).getCode());
            }
        }
        assertEquals("the clean-up of this user touches nobody else", 0, (int) await(app.recycleBin.purgeExpired(new Date(Long.MAX_VALUE / 1_000_000))));
    }
}
