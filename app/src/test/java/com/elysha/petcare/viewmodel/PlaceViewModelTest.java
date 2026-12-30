package com.elysha.petcare.viewmodel;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.PlaceRepository;
import com.elysha.petcare.places.PlaceFilter;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Tasks;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PlaceViewModelTest {
    @Rule public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    private PlaceRepository repo;
    private final MutableLiveData<Resource<List<Place>>> places = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Pet>>> pets = new MutableLiveData<>();
    private final List<Exception> reported = new ArrayList<>();
    private PlaceViewModel vm;

    private static Place place(String id, String name, PlaceCategory c) {
        Place p = new Place();
        p.setId(id);
        p.setName(name);
        p.setCategory(c.name());
        return p;
    }

    private final com.elysha.petcare.bin.RecycleBinRepository bin = mock(com.elysha.petcare.bin.RecycleBinRepository.class);

    @Before public void setUp() {
        repo = mock(PlaceRepository.class);
        PetRepository petRepo = mock(PetRepository.class);
        when(repo.observePlaces()).thenReturn(places);
        when(petRepo.observePets()).thenReturn(pets);
        when(repo.savePlace(any())).thenReturn(Tasks.forResult(null));
        when(bin.delete(any())).thenReturn(Tasks.forResult(null));
        vm = new PlaceViewModel(repo, petRepo, bin, reported::add);
        vm.getFilteredPlaces().observeForever(r -> { });
        places.setValue(Resource.success(Arrays.asList(
                place("1", "Happy Paws", PlaceCategory.VETERINARY), place("2", "Bark Park", PlaceCategory.DOG_PARK))));
    }

    private int shown() { return vm.getFilteredPlaces().getValue().data.size(); }

    @Test public void startsWithEverythingOnTheMap() {
        assertEquals(2, shown());
        assertTrue(vm.getMapMode().getValue());
    }

    @Test public void categoryAndSearchNarrowTheSameListMapAndListShare() {
        vm.setCategory(PlaceCategory.DOG_PARK);
        assertEquals(1, shown());
        vm.setCategory(null);
        vm.setQuery("happy");
        assertEquals(1, shown());
        assertEquals("1", vm.getFilteredPlaces().getValue().data.get(0).getId());
    }

    @Test public void switchingViewKeepsFilterAndSelection() {
        vm.setCategory(PlaceCategory.VETERINARY);
        vm.select("1");
        vm.setMapMode(false);
        vm.setMapMode(true);
        assertEquals(PlaceCategory.VETERINARY, vm.getCategory());
        assertEquals("1", vm.getSelectedId().getValue());
        assertEquals(1, shown());
    }

    @Test public void selectionIsClearedWhenTheFilterHidesThePlace() {
        vm.select("2");
        vm.setCategory(PlaceCategory.VETERINARY);
        assertNull(vm.getSelectedId().getValue());
    }

    @Test public void selectionIsClearedWhenThePlaceIsDeletedElsewhere() {
        vm.select("1");
        places.setValue(Resource.success(Arrays.asList(place("2", "Bark Park", PlaceCategory.DOG_PARK))));
        assertNull(vm.getSelectedId().getValue());
    }

    @Test public void errorsFromTheRepositoryPassThrough() {
        places.setValue(Resource.error(new RuntimeException("boom")));
        assertTrue(vm.getFilteredPlaces().getValue().isError());
    }

    @Test public void favouriteToggleSavesACopyNotTheListItem() {
        Place p = place("1", "Happy Paws", PlaceCategory.VETERINARY);
        vm.toggleFavorite(p);
        org.mockito.ArgumentCaptor<Place> cap = org.mockito.ArgumentCaptor.forClass(Place.class);
        verify(repo).savePlace(cap.capture());
        assertTrue(cap.getValue().isFavorite());
        assertFalse("the object on screen is untouched until Firestore confirms", p.isFavorite());
    }

    @Test public void deleteCallsTheRepositoryAndAnnouncesIt() {
        vm.delete(place("1", "Happy Paws", PlaceCategory.VETERINARY));
        verify(bin).delete(org.mockito.ArgumentMatchers.argThat(i -> i.id.equals("1") && i.name.equals("Happy Paws")));
        assertEquals("1", vm.getDeleted().getValue().peek());
    }

    @Test public void sortChoiceIsKept() {
        vm.setSort(PlaceFilter.Sort.FAVORITES_FIRST);
        assertEquals(PlaceFilter.Sort.FAVORITES_FIRST, vm.getSort().getValue());
    }
}
