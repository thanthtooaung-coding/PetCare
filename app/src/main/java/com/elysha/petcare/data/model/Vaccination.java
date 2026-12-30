package com.elysha.petcare.data.model;

import java.io.Serializable;
import java.util.Date;

/** One vaccination that was given, stored inside the pet document. */
public class Vaccination implements Serializable {
    private String name;
    private Date givenOn;
    private Date nextDue;
    private String clinic;
    private String notes;

    public Vaccination() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Date getGivenOn() { return givenOn; }
    public void setGivenOn(Date givenOn) { this.givenOn = givenOn; }
    public Date getNextDue() { return nextDue; }
    public void setNextDue(Date nextDue) { this.nextDue = nextDue; }
    public String getClinic() { return clinic; }
    public void setClinic(String clinic) { this.clinic = clinic; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
