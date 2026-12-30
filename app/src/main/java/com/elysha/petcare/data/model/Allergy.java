package com.elysha.petcare.data.model;

import java.io.Serializable;
import java.util.Date;

/** One allergy, stored inside the pet document. Type and severity are keys of {@link Choices}. */
public class Allergy implements Serializable {
    private String name;
    private String type;
    private String severity;
    private Date recordedOn;
    private String notes;

    public Allergy() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public Date getRecordedOn() { return recordedOn; }
    public void setRecordedOn(Date recordedOn) { this.recordedOn = recordedOn; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
