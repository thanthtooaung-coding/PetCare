package com.elysha.petcare.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** A daily or weekly recurring activity. Stored at users/{uid}/careRoutines/{routineId}. */
public class CareRoutine {
    public static final String DAILY = "DAILY";
    public static final String WEEKLY = "WEEKLY";

    @DocumentId
    private String id;
    private String ownerUid;
    private String petId;
    private String petName;
    private String title;
    /** What is needed for the activity, for example "Lead, bags, treats". */
    private String supplies;
    /** Notes. */
    private String description;
    private String imageUrl;
    private String category;
    private String priority;
    private String frequency = DAILY;
    /** ISO day numbers: Monday = 1 … Sunday = 7. Only used for WEEKLY. */
    private List<Long> daysOfWeek = new ArrayList<>();
    private int hour = 8;
    private int minute = 0;
    private boolean active = true;
    private boolean reminderEnabled = true;
    /** Dates (yyyy-MM-dd) the user deleted, so they are not generated again. */
    private List<String> skippedDates = new ArrayList<>();
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;

    public CareRoutine() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSupplies() { return supplies; }
    public void setSupplies(String supplies) { this.supplies = supplies; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public List<Long> getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(List<Long> daysOfWeek) { this.daysOfWeek = daysOfWeek == null ? new ArrayList<>() : daysOfWeek; }
    public int getHour() { return hour; }
    public void setHour(int hour) { this.hour = hour; }
    public int getMinute() { return minute; }
    public void setMinute(int minute) { this.minute = minute; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isReminderEnabled() { return reminderEnabled; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }
    public List<String> getSkippedDates() { return skippedDates; }
    public void setSkippedDates(List<String> skippedDates) { this.skippedDates = skippedDates == null ? new ArrayList<>() : skippedDates; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
