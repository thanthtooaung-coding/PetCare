package com.elysha.petcare.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

/**
 * One finished task. The document id equals the task id, so completing twice never duplicates
 * history. Stored at users/{uid}/taskCompletions/{taskId}.
 */
public class TaskCompletion {
    @DocumentId
    private String id;
    private String ownerUid;
    private String taskId;
    private String routineId;
    private String petId;
    private String petName;
    private String title;
    private Date dueAt;
    @ServerTimestamp
    private Date completedAt;

    public TaskCompletion() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getRoutineId() { return routineId; }
    public void setRoutineId(String routineId) { this.routineId = routineId; }
    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Date getDueAt() { return dueAt; }
    public void setDueAt(Date dueAt) { this.dueAt = dueAt; }
    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }
}
