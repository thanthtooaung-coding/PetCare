package com.elysha.petcare.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** A pet owned by one user. Stored at users/{uid}/pets/{petId}. */
public class Pet {
    @DocumentId
    private String id;
    private String ownerUid;
    private String name;
    private String species;
    private String breed;
    private String gender;
    private Date birthday;
    private Double weight;
    private String description;
    /** https link to the photo on Cloudinary. */
    private String photoUrl;
    /** Never null, also for pets saved before these lists existed. */
    private List<Allergy> allergies = new ArrayList<>();
    private List<Vaccination> vaccinations = new ArrayList<>();
    private List<FavouriteToy> favouriteToys = new ArrayList<>();
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;

    public Pet() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Date getBirthday() { return birthday; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public List<Allergy> getAllergies() { return allergies; }
    public void setAllergies(List<Allergy> allergies) { this.allergies = allergies == null ? new ArrayList<>() : allergies; }
    public List<Vaccination> getVaccinations() { return vaccinations; }
    public void setVaccinations(List<Vaccination> vaccinations) { this.vaccinations = vaccinations == null ? new ArrayList<>() : vaccinations; }
    public List<FavouriteToy> getFavouriteToys() { return favouriteToys; }
    public void setFavouriteToys(List<FavouriteToy> favouriteToys) { this.favouriteToys = favouriteToys == null ? new ArrayList<>() : favouriteToys; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
