package com.elysha.petcare.data.model;

import com.google.firebase.firestore.DocumentId;

import java.util.Date;

/** A scheduled notification for a task. Stored at users/{uid}/reminders/{taskId}. */
public class Reminder {
    @DocumentId
    private String id;
    private String ownerUid;
    private String taskId;
    private String petName;
    private String title;
    private Date dueAt;
    private Date triggerAt;
    private int leadMinutes;

    public Reminder() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Date getDueAt() { return dueAt; }
    public void setDueAt(Date dueAt) { this.dueAt = dueAt; }
    public Date getTriggerAt() { return triggerAt; }
    public void setTriggerAt(Date triggerAt) { this.triggerAt = triggerAt; }
    public int getLeadMinutes() { return leadMinutes; }
    public void setLeadMinutes(int leadMinutes) { this.leadMinutes = leadMinutes; }
}
