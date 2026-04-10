package com.hms.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a scheduled appointment between a Patient and a Doctor.
 * Demonstrates: Association (composition of Patient and Doctor), Enum for status management.
 */
public class Appointment {

    private String id;
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;
    private int durationMinutes;
    private Status status;

    /** Appointment lifecycle states */
    public enum Status {
        SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW
    }

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    // ───────────────────────── Constructors ─────────────────────────

    public Appointment() {
        this.status = Status.SCHEDULED;
        this.durationMinutes = 30; // Default 30-minute appointment
    }

    public Appointment(String id, Patient patient, Doctor doctor,
                       LocalDateTime dateTime, int durationMinutes) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
        this.durationMinutes = durationMinutes;
        this.status = Status.SCHEDULED;
    }

    // ───────────────────────── Domain Methods ─────────────────────────

    /**
     * Returns the end time of this appointment.
     */
    public LocalDateTime getEndTime() {
        return dateTime.plusMinutes(durationMinutes);
    }

    /**
     * Checks if this appointment's time window overlaps with another.
     * Used by AppointmentService for clash detection.
     */
    public boolean clashesWith(Appointment other) {
        if (other == null) return false;
        // Same doctor, overlapping time range
        if (!this.doctor.getId().equals(other.doctor.getId())) return false;
        return this.dateTime.isBefore(other.getEndTime())
                && other.dateTime.isBefore(this.getEndTime());
    }

    /**
     * Returns a formatted display string of the appointment date/time.
     */
    public String getFormattedDateTime() {
        return dateTime != null ? dateTime.format(DISPLAY_FORMAT) : "N/A";
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return "[%s] %s → Dr. %s on %s (%s)"
                .formatted(id, patient.getName(), doctor.getName(),
                        getFormattedDateTime(), status);
    }
}
