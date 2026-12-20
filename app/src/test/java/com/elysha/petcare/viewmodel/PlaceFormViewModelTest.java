package com.elysha.petcare.viewmodel;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.PlaceRepository;
import com.elysha.petcare.geo.GeoResult;
import com.elysha.petcare.geo.GeocodingService;
import com.elysha.petcare.places.PlaceFormState;
import com.google.android.gms.tasks.Tasks;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.concurrent.ExecutorService;

public class PlaceFormViewModelTest {
    @Rule public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    private PlaceRepository repo;
    private PlaceFormViewModel vm;

    @Before public void setUp() {
        repo = mock(PlaceRepository.class);
        when(repo.savePlace(any())).thenReturn(Tasks.forResult(null));
        vm = new PlaceFormViewModel(repo, mock(PetRepository.class), mock(GeocodingService.class), mock(ExecutorService.class));
        vm.init(null);
    }

    @Test public void invalidFormWritesNothing() {
        PlaceFormState.Errors e = vm.save(ex -> fail());
        assertTrue(e.any());
        verify(repo, never()).savePlace(any());
    }

    @Test public void placeCanBeSavedWithoutAnyLocationPermission() {
        vm.form.name = "Happy Paws";
        vm.form.category = "VETERINARY";
        vm.setLocation(16.84, 96.17);       // as chosen from search or the map picker
        PlaceFormState.Errors e = vm.save(ex -> fail());
        assertFalse(e.any());
        org.mockito.ArgumentCaptor<Place> cap = org.mockito.ArgumentCaptor.forClass(Place.class);
        verify(repo).savePlace(cap.capture());
        assertEquals("Happy Paws", cap.getValue().getName());
        assertEquals(96.17, cap.getValue().getLongitude(), 0.0);
    }

    @Test public void searchResultFillsLocationAndAddress() {
        vm.chooseSearchResult(new GeoResult("1 Main St, Yangon", 16.8, 96.1));
        assertEquals(Double.valueOf(16.8), vm.form.latitude);
        assertEquals("1 Main St, Yangon", vm.form.address);
    }

    @Test public void editingStartsFromTheStoredPlaceAndOnlyWritesOnSave() {
        Place stored = new Place();
        stored.setId("pl1");
        stored.setName("Old");
        stored.setCategory("GROOMING");
        stored.setLatitude(1);
        stored.setLongitude(2);
        vm.init(null);
        PlaceFormViewModel edit = new PlaceFormViewModel(repo, mock(PetRepository.class), mock(GeocodingService.class), mock(ExecutorService.class));
        edit.init("pl1");
        edit.onPlaceLoaded(stored);
        edit.form.name = "New";
        assertTrue(edit.hasUnsavedChanges());
        verify(repo, never()).savePlace(any());          // cancelling here leaves the original alone
        assertEquals("Old", stored.getName());
        edit.save(ex -> fail());
        org.mockito.ArgumentCaptor<Place> cap = org.mockito.ArgumentCaptor.forClass(Place.class);
        verify(repo).savePlace(cap.capture());
        assertEquals("pl1", cap.getValue().getId());
        assertEquals("New", cap.getValue().getName());
    }

    @Test public void shortSearchTextNeverReachesTheGeocoder() {
        GeocodingService g = mock(GeocodingService.class);
        PlaceFormViewModel v = new PlaceFormViewModel(repo, mock(PetRepository.class), g, mock(ExecutorService.class));
        v.onSearchQueryChanged("ab");
        v.searchNow("ab");
        verifyNoInteractions(g);
    }
}
