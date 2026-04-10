package com.hms.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a doctor in the hospital.
 * Demonstrates: Inheritance (extends Person), Collections (List of available time slots).
 */
public class Doctor extends Person {

    private String specialization;
    private List<TimeSlot> availableSlots;

    /**
     * A time slot represented as a record (Java 16+).
     * Demonstrates: Record classes for immutable value objects.
     */
    public record TimeSlot(String day, LocalTime startTime, LocalTime endTime) {

        /**
         * Checks if this slot overlaps with another slot on the same day.
         */
        public boolean overlapsWith(TimeSlot other) {
            if (!this.day.equalsIgnoreCase(other.day)) return false;
            return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
        }

        @Override
        public String toString() {
            return "%s %s–%s".formatted(day, startTime, endTime);
        }
    }

    // ───────────────────────── Constructors ─────────────────────────

    public Doctor() {
        this.availableSlots = new ArrayList<>();
    }

    public Doctor(String id, String name, String phone, Gender gender, String specialization) {
        super(id, name, phone, gender);
        this.specialization = specialization;
        this.availableSlots = new ArrayList<>();
    }

    // ───────────────────────── Polymorphic Override ─────────────────────────

    @Override
    public String getRoleSummary() {
        return "Dr. %s — %s (%d slots available)"
                .formatted(getName(), specialization, availableSlots.size());
    }

    // ───────────────────────── Domain Methods ─────────────────────────

    public void addSlot(TimeSlot slot) {
        if (slot != null) {
            availableSlots.add(slot);
        }
    }

    public void removeSlot(TimeSlot slot) {
        availableSlots.remove(slot);
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public List<TimeSlot> getAvailableSlots() { return new ArrayList<>(availableSlots); }
}
