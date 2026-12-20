package com.elysha.petcare.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** A saved pet-friendly place. Stored at users/{uid}/places/{placeId}. */
public class Place {
    @DocumentId
    private String id;
    /** Same value as the document id, stored so the field list matches the documented schema. */
    private String placeId;
    private String ownerUid;
    private String name;
    private String category;
    private String address;
    private double latitude;
    private double longitude;
    private String phone;
    private String notes;
    private List<String> associatedPetIds = new ArrayList<>();
    private boolean favorite;
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;

    public Place() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<String> getAssociatedPetIds() { return associatedPetIds; }
    public void setAssociatedPetIds(List<String> ids) { this.associatedPetIds = ids == null ? new ArrayList<>() : ids; }
    @PropertyName("isFavorite")
    public boolean isFavorite() { return favorite; }
    @PropertyName("isFavorite")
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    @Exclude
    public PlaceCategory categoryEnum() { return PlaceCategory.fromStored(category); }

    @Exclude
    public Place copy() {
        Place p = new Place();
        p.id = id; p.placeId = placeId; p.ownerUid = ownerUid; p.name = name; p.category = category; p.address = address;
        p.latitude = latitude; p.longitude = longitude; p.phone = phone; p.notes = notes;
        p.associatedPetIds = new ArrayList<>(associatedPetIds);
        p.favorite = favorite; p.createdAt = createdAt; p.updatedAt = updatedAt;
        return p;
    }
}
