package com.elysha.petcare.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Money spent on one or more pets. Stored at users/{uid}/expenses/{expenseId}. The fields after {@code notes} are only
 * filled for the categories that use them (see {@code ExpenseCategory}).
 */
public class Expense {
    @DocumentId
    private String id;
    private String ownerUid;
    private String title;
    /** In the currency's smallest unit (cents), so sums never have rounding errors. */
    private long amountMinor;
    /** ISO 4217 code. Amounts in different currencies are never added up. */
    private String currency;
    private String category;
    private Date date;
    /** A purchase for several pets is split equally between them. */
    private List<String> petIds = new ArrayList<>();
    /** The names at the time of saving, in the order of petIds; still readable after a pet was deleted. */
    private List<String> petNames = new ArrayList<>();
    private String notes;
    /** Optional care task (for example the vet appointment) this expense belongs to. */
    private String careTaskId;

    /** Food product or medication name. */
    private String product;
    /** Reason for the vet visit, purpose of the medication, or grooming service. */
    private String purpose;
    /** Clinic, groomer or prescriber. */
    private String provider;
    private String dosage;
    private Date startDate;
    private Date endDate;
    /** The next visit the user has in mind. Not a confirmed appointment. */
    private Date nextDate;

    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;

    public Expense() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public long getAmountMinor() { return amountMinor; }
    public void setAmountMinor(long amountMinor) { this.amountMinor = amountMinor; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public List<String> getPetIds() { return petIds; }
    public void setPetIds(List<String> petIds) { this.petIds = petIds == null ? new ArrayList<>() : petIds; }
    public List<String> getPetNames() { return petNames; }
    public void setPetNames(List<String> petNames) { this.petNames = petNames == null ? new ArrayList<>() : petNames; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getCareTaskId() { return careTaskId; }
    public void setCareTaskId(String careTaskId) { this.careTaskId = careTaskId; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    public Date getNextDate() { return nextDate; }
    public void setNextDate(Date nextDate) { this.nextDate = nextDate; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
