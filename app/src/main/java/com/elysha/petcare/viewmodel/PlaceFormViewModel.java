package com.elysha.petcare.viewmodel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.PlaceRepository;
import com.elysha.petcare.geo.GeoResult;
import com.elysha.petcare.geo.GeocodingException;
import com.elysha.petcare.geo.GeocodingService;
import com.elysha.petcare.places.PlaceFormState;
import com.elysha.petcare.utils.Event;
import com.elysha.petcare.utils.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Draft of one Add/Edit Place form. It survives rotation, and an edit only reaches Firestore on Save, so cancelling
 * leaves the stored place untouched.
 */
public class PlaceFormViewModel extends ViewModel {
    public static final long SEARCH_DEBOUNCE_MS = 900;

    public enum SearchStatus { IDLE, SEARCHING, RESULTS, NONE, ERROR, RATE_LIMITED }

    public static final class SearchUi {
        public final SearchStatus status;
        public final List<GeoResult> results;

        SearchUi(SearchStatus status, List<GeoResult> results) {
            this.status = status;
            this.results = results;
        }
    }

    private final PlaceRepository repo;
    private final PetRepository petRepo;
    private final GeocodingService geocoder;
    private final ExecutorService io;
    private final Handler main = new Handler(Looper.getMainLooper());

    public final PlaceFormState form = new PlaceFormState();
    private Place original;          // the stored place when editing, null when adding
    private boolean loaded;
    private String placeId;
    private final MutableLiveData<SearchUi> search = new MutableLiveData<>(new SearchUi(SearchStatus.IDLE, new ArrayList<>()));
    private final MutableLiveData<Boolean> saving = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Integer>> saveError = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> addressFromMap = new MutableLiveData<>();
    private int searchToken;
    private int reverseToken;
    private String lastQuery = "";
    private Runnable pendingSearch;
    /** The address text currently in the field came from a map lookup, so a new pin may overwrite it. */
    private boolean addressAuto;

    public PlaceFormViewModel(PlaceRepository repo, PetRepository petRepo, GeocodingService geocoder, ExecutorService io) {
        this.repo = repo;
        this.petRepo = petRepo;
        this.geocoder = geocoder;
        this.io = io;
    }

    public LiveData<Resource<List<Place>>> getPlaces() { return repo.observePlaces(); }
    public LiveData<Resource<List<Pet>>> getPets() { return petRepo.observePets(); }
    public LiveData<SearchUi> getSearch() { return search; }
    public LiveData<Boolean> getSaving() { return saving; }
    public LiveData<Event<Integer>> getSaveError() { return saveError; }
    public LiveData<Event<Boolean>> getSaved() { return saved; }
    public LiveData<Event<String>> getAddressFromMap() { return addressFromMap; }
    public boolean isEditing() { return placeId != null; }
    public boolean isLoaded() { return loaded; }

    /** Call once per screen. For an edit the draft is filled from the stored place when it first arrives. */
    public void init(String placeIdOrNull) {
        if (loaded || this.placeId != null) return;
        this.placeId = placeIdOrNull;
        if (placeIdOrNull == null) loaded = true;
    }

    public void onPlaceLoaded(Place p) {
        if (loaded || p == null) return;
        original = p.copy();
        PlaceFormState s = PlaceFormState.from(p);
        form.name = s.name; form.category = s.category; form.address = s.address; form.latitude = s.latitude;
        form.longitude = s.longitude; form.phone = s.phone; form.notes = s.notes; form.favorite = s.favorite;
        form.petIds.clear();
        form.petIds.addAll(s.petIds);
        loaded = true;
    }

    public boolean hasUnsavedChanges() { return form.differsFrom(original); }

    // ------------------------------------------------------------ location
    public void setLocation(double lat, double lng) {
        form.latitude = lat;
        form.longitude = lng;
    }

    /** Looks the address of a chosen spot up and, if the address is still empty or was filled this way, fills it in. */
    public void reverseGeocode(double lat, double lng) {
        final int token = ++reverseToken;
        io.execute(() -> {
            try {
                GeoResult r = geocoder.reverse(lat, lng);
                main.post(() -> {
                    if (token != reverseToken || r == null) return;
                    boolean empty = form.address == null || form.address.trim().isEmpty();
                    if (empty || addressAuto) {
                        form.address = r.displayName;
                        addressAuto = true;
                        addressFromMap.setValue(new Event<>(r.displayName));
                    }
                });
            } catch (Exception ignored) {
                // The address is a convenience; the pin itself is what matters.
            }
        });
    }

    public void onAddressTyped(String text) {
        form.address = text == null ? "" : text;
        addressAuto = false;
    }

    // ------------------------------------------------------------ address search (debounced, never per keystroke)
    public void onSearchQueryChanged(String text) {
        if (pendingSearch != null) main.removeCallbacks(pendingSearch);
        String q = text == null ? "" : text.trim();
        if (q.length() < 3) {
            searchToken++;
            lastQuery = "";
            search.setValue(new SearchUi(SearchStatus.IDLE, new ArrayList<>()));
            return;
        }
        if (q.equalsIgnoreCase(lastQuery)) return;
        pendingSearch = () -> runSearch(q);
        main.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MS);
    }

    /** Runs a search right away (keyboard "search" action). */
    public void searchNow(String text) {
        if (pendingSearch != null) main.removeCallbacks(pendingSearch);
        String q = text == null ? "" : text.trim();
        if (q.length() >= 3) runSearch(q);
    }

    private void runSearch(String q) {
        lastQuery = q;
        final int token = ++searchToken;
        search.setValue(new SearchUi(SearchStatus.SEARCHING, new ArrayList<>()));
        io.execute(() -> {
            SearchUi ui;
            try {
                List<GeoResult> r = geocoder.search(q);
                ui = new SearchUi(r.isEmpty() ? SearchStatus.NONE : SearchStatus.RESULTS, r);
            } catch (GeocodingException e) {
                ui = new SearchUi(e.rateLimited ? SearchStatus.RATE_LIMITED : SearchStatus.ERROR, new ArrayList<>());
            } catch (Exception e) {
                ui = new SearchUi(SearchStatus.ERROR, new ArrayList<>());
            }
            final SearchUi result = ui;
            main.post(() -> {
                if (token == searchToken) search.setValue(result);
            });
        });
    }

    public void chooseSearchResult(GeoResult r) {
        form.latitude = r.latitude;
        form.longitude = r.longitude;
        form.address = r.displayName;
        addressAuto = true;
        searchToken++;
        lastQuery = r.displayName;
        search.setValue(new SearchUi(SearchStatus.IDLE, new ArrayList<>()));
    }

    // ------------------------------------------------------------ save
    /** Validates and saves. Returns the validation errors when the form is not valid (nothing is written then). */
    public PlaceFormState.Errors save(java.util.function.Consumer<Exception> onError) {
        PlaceFormState.Errors errors = form.validate();
        if (errors.any()) return errors;
        if (Boolean.TRUE.equals(saving.getValue())) return errors;
        Place target = original != null ? original.copy() : new Place();
        form.applyTo(target);
        saving.setValue(true);
        repo.savePlace(target).addOnCompleteListener(Runnable::run, t -> {
            saving.postValue(false);           // Firestore completes on its own thread
            if (t.isSuccessful()) saved.postValue(new Event<>(true));
            else if (t.getException() != null) onError.accept(t.getException());
        });
        return errors;
    }

    @Override
    protected void onCleared() {
        if (pendingSearch != null) main.removeCallbacks(pendingSearch);
        searchToken++;
        reverseToken++;
    }
}
