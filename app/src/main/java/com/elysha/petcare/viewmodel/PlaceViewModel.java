package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.PlaceRepository;
import com.elysha.petcare.places.PlaceFilter;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Event;
import com.elysha.petcare.utils.Resource;

import java.util.ArrayList;
import java.util.List;

/**
 * State of the Places screen. Map and list read the same filtered list and the same selection, so switching views
 * (or rotating) never reloads data or loses the filter and the selected place.
 */
public class PlaceViewModel extends ViewModel {
    private final PlaceRepository repo;
    private final RecycleBinRepository bin;
    private final ErrorSink errors;
    private final LiveData<Resource<List<Place>>> places;
    private final LiveData<Resource<List<Pet>>> pets;
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MutableLiveData<PlaceCategory> category = new MutableLiveData<>(null);
    private final MutableLiveData<PlaceFilter.Sort> sort = new MutableLiveData<>(PlaceFilter.Sort.NAME);
    private final MutableLiveData<String> selectedId = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> mapMode = new MutableLiveData<>(true);
    private final MutableLiveData<Event<String>> deleted = new MutableLiveData<>();
    private final MediatorLiveData<Resource<List<Place>>> filtered = new MediatorLiveData<>();

    public PlaceViewModel(PlaceRepository repo, PetRepository petRepo, RecycleBinRepository bin, ErrorSink errors) {
        this.bin = bin;
        this.repo = repo;
        this.errors = errors;
        this.places = repo.observePlaces();
        this.pets = petRepo.observePets();
        filtered.addSource(places, r -> recompute());
        filtered.addSource(query, q -> recompute());
        filtered.addSource(category, c -> recompute());
        filtered.addSource(sort, s -> recompute());
    }

    private void recompute() {
        Resource<List<Place>> r = places.getValue();
        if (r == null) return;
        if (!r.isSuccess()) {
            filtered.setValue(r);
            return;
        }
        List<Place> list = PlaceFilter.apply(r.data, query.getValue(), category.getValue(), sort.getValue());
        filtered.setValue(Resource.success(list));
        String sel = selectedId.getValue();
        if (sel != null && !containsId(list, sel)) selectedId.setValue(null); // filtered out or deleted
    }

    private static boolean containsId(List<Place> list, String id) {
        for (Place p : list) if (id.equals(p.getId())) return true;
        return false;
    }

    public LiveData<Resource<List<Place>>> getAllPlaces() { return places; }
    public LiveData<Resource<List<Place>>> getFilteredPlaces() { return filtered; }
    public LiveData<Resource<List<Pet>>> getPets() { return pets; }
    public LiveData<String> getSelectedId() { return selectedId; }
    public LiveData<Boolean> getMapMode() { return mapMode; }
    public LiveData<PlaceFilter.Sort> getSort() { return sort; }
    public PlaceCategory getCategory() { return category.getValue(); }
    public String getQuery() { return query.getValue() == null ? "" : query.getValue(); }

    public void setQuery(String q) { String v = q == null ? "" : q; if (!v.equals(query.getValue())) query.setValue(v); }
    public void setCategory(PlaceCategory c) { if (c != category.getValue()) category.setValue(c); }
    public void setSort(PlaceFilter.Sort s) { sort.setValue(s); }
    public void select(String id) { if (id == null ? selectedId.getValue() != null : !id.equals(selectedId.getValue())) selectedId.setValue(id); }
    public void setMapMode(boolean map) { if (mapMode.getValue() == null || mapMode.getValue() != map) mapMode.setValue(map); }

    public Place find(String id) {
        Resource<List<Place>> r = places.getValue();
        if (r == null || !r.isSuccess() || id == null) return null;
        for (Place p : r.data) if (id.equals(p.getId())) return p;
        return null;
    }

    public List<Pet> petsNow() {
        Resource<List<Pet>> r = pets.getValue();
        return r != null && r.isSuccess() ? r.data : new ArrayList<>();
    }

    /** Moves the place to the Recycle Bin. Appointments keep its id, so the link is back when the place is restored. */
    public void delete(Place p) {
        bin.delete(new DeletedItem(DeletedItem.Type.PLACE, p.getId(), p.getName())).addOnCompleteListener(Runnable::run, t -> {
            // Firestore completes on its own thread, so post instead of set.
            if (t.isSuccessful()) deleted.postValue(new Event<>(p.getId()));
            else if (t.getException() != null) errors.report(t.getException());
        });
    }

    public LiveData<Event<String>> getDeleted() { return deleted; }

    public void toggleFavorite(Place p) {
        Place copy = p.copy();
        copy.setFavorite(!p.isFavorite());
        repo.savePlace(copy).addOnFailureListener(Runnable::run, errors::report);
    }
}
