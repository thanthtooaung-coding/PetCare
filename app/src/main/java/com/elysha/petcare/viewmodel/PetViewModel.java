package com.elysha.petcare.viewmodel;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.elysha.petcare.data.cloud.PhotoCodec;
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
    private final AuthRepository auth;
    private final CloudinaryClient cloud;
    private final android.content.Context context;
    private final ExecutorService io;
    private final ErrorSink errors;

    private final LiveData<Resource<List<Pet>>> pets;
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MediatorLiveData<Resource<List<Pet>>> filtered = new MediatorLiveData<>();
    private final MutableLiveData<Resource<Boolean>> saveState = new MutableLiveData<>();

    public PetViewModel(PetRepository repo, AuthRepository auth, CloudinaryClient cloud, android.content.Context context, ExecutorService io, ErrorSink errors) {
        this.repo = repo;
        this.auth = auth;
        this.cloud = cloud;
        this.context = context;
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
     * Saves the pet. A newly picked photo is scaled down and uploaded to Cloudinary first; the Firestore write
     * only happens when that worked, so a pet never points at a photo that does not exist. Needs a connection
     * when the photo changes.
     */
    public void savePet(Pet pet, Uri newPhoto, boolean removePhoto, String oldPhotoUrl) {
        saveState.setValue(Resource.loading());
        io.execute(() -> {
            try {
                String uid = auth.uid();
                if (uid == null) throw new IllegalStateException("Not signed in");
                if (newPhoto != null) {
                    if (pet.getId() == null) pet.setId(repo.newId());
                    byte[] jpeg = PhotoCodec.toUploadJpeg(context, newPhoto);
                    pet.setPhotoUrl(cloud.upload(jpeg, CloudinaryClient.publicId(uid, pet.getId())));
                } else if (removePhoto) {
                    if (oldPhotoUrl != null && pet.getId() != null) cloud.deleteImage(CloudinaryClient.publicId(uid, pet.getId()));
                    pet.setPhotoUrl(null);
                }
                repo.savePet(pet).addOnFailureListener(Runnable::run, errors::report);
                saveState.postValue(Resource.success(true));
            } catch (Exception e) {
                saveState.postValue(Resource.error(e));
            }
        });
    }

    public void deletePet(Pet pet) {
        String uid = auth.uid();
        repo.deletePet(pet).addOnFailureListener(Runnable::run, errors::report).addOnSuccessListener(Runnable::run, routinesWithImage -> {
            if (uid == null || !cloud.isConfigured()) return;
            io.execute(() -> {
                try {
                    if (pet.getPhotoUrl() != null) cloud.deleteImage(CloudinaryClient.publicId(uid, pet.getId()));
                    for (String id : routinesWithImage) cloud.deleteImage(CloudinaryClient.routinePublicId(uid, id));
                } catch (java.io.IOException e) {
                    errors.report(e);
                }
            });
        });
    }
}
