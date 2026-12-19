package com.elysha.petcare.viewmodel;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.data.local.PhotoStorage;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.PetFilter;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class PetViewModel extends ViewModel {
    private final PetRepository repo;
    private final PhotoStorage photos;
    private final ExecutorService io;
    private final ErrorSink errors;

    private final LiveData<Resource<List<Pet>>> pets;
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MediatorLiveData<Resource<List<Pet>>> filtered = new MediatorLiveData<>();
    private final MutableLiveData<Resource<Boolean>> saveState = new MutableLiveData<>();

    public PetViewModel(PetRepository repo, AuthRepository auth, PhotoStorage photos, ExecutorService io, ErrorSink errors) {
        this.repo = repo;
        this.photos = photos;
        this.io = io;
        this.errors = errors;
        this.pets = repo.observePets();
        filtered.addSource(pets, r -> recompute());
        filtered.addSource(query, q -> recompute());
    }

    private void recompute() {
        Resource<List<Pet>> r = pets.getValue();
        if (r == null) return;
        if (!r.isSuccess()) {
            filtered.setValue(r);
            return;
        }
        filtered.setValue(Resource.success(PetFilter.search(r.data, query.getValue())));
    }

    public LiveData<Resource<List<Pet>>> getPets() { return pets; }
    public LiveData<Resource<List<Pet>>> getFilteredPets() { return filtered; }
    public LiveData<Resource<Boolean>> getSaveState() { return saveState; }
    public String getQuery() { return query.getValue() == null ? "" : query.getValue(); }
    public void setQuery(String q) { query.setValue(q == null ? "" : q); }

    public Pet getPetById(String id) {
        Resource<List<Pet>> r = pets.getValue();
        if (r == null || !r.isSuccess() || id == null) return null;
        for (Pet p : r.data) if (id.equals(p.getId())) return p;
        return null;
    }

    public FormErrors validate(String name, String species, String weightText, Date birthday, ZoneId zone, LocalDate today) {
        FormErrors e = new FormErrors();
        e.name = Validators.name(name);
        e.species = Validators.isBlank(species) ? Validators.EMPTY : Validators.OK;
        e.weight = Validators.weight(weightText);
        if (birthday != null && DateUtils.toLocalDate(birthday, zone).isAfter(today)) {
            e.date = Validators.IN_FUTURE;
        }
        return e;
    }

    /**
     * Saves the pet. A newly picked photo is first copied into private storage. The screen can
     * close as soon as the write is queued; Firestore delivers it when the device is online.
     */
    public void savePet(Pet pet, Uri newPhoto, boolean removePhoto, String oldPhotoPath) {
        saveState.setValue(Resource.loading());
        io.execute(() -> {
            try {
                String path = pet.getPhotoPath();
                if (newPhoto != null) {
                    path = photos.importPhoto(newPhoto);
                } else if (removePhoto) {
                    path = null;
                }
                pet.setPhotoPath(path);
                repo.savePet(pet).addOnFailureListener(Runnable::run, errors::report);
                if (oldPhotoPath != null && !oldPhotoPath.equals(path)) photos.delete(oldPhotoPath);
                saveState.postValue(Resource.success(true));
            } catch (Exception e) {
                saveState.postValue(Resource.error(e));
            }
        });
    }

    public void deletePet(Pet pet) {
        repo.deletePet(pet).addOnFailureListener(Runnable::run, errors::report);
    }
}
