package com.elysha.petcare.data.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/** One favourite toy, stored inside the pet document. */
public class FavouriteToy implements Serializable {
    private String name;
    private String category;
    private String notes;
    /** https link to the optional photo on Cloudinary, and its id there (needed to delete it). */
    private String photoUrl;
    private String photoId;
    /** A photo that was picked but not uploaded yet. Never written to Firestore. */
    private String pendingPhoto;

    public FavouriteToy() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getPhotoId() { return photoId; }
    public void setPhotoId(String photoId) { this.photoId = photoId; }
    @Exclude
    public String getPendingPhoto() { return pendingPhoto; }
    @Exclude
    public void setPendingPhoto(String pendingPhoto) { this.pendingPhoto = pendingPhoto; }
}
