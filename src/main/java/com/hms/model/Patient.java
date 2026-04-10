package com.hms.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a patient in the hospital.
 * Demonstrates: Inheritance (extends Person), Encapsulation, Collections (ArrayList for history).
 */
public class Patient extends Person {

    private int age;
    private List<String> medicalHistory;
    private int emergencyLevel; // 1 (Critical) → 5 (Routine)

    // ───────────────────────── Constructors ─────────────────────────

    public Patient() {
        this.medicalHistory = new ArrayList<>();
        this.emergencyLevel = 5; // Default: Routine
    }

    public Patient(String id, String name, String phone, Gender gender, int age) {
        super(id, name, phone, gender);
        this.age = age;
        this.medicalHistory = new ArrayList<>();
        this.emergencyLevel = 5;
    }

    // ───────────────────────── Polymorphic Override ─────────────────────────

    @Override
    public String getRoleSummary() {
        return "Patient: %s, Age: %d, Emergency Level: %d, History: %d entries"
                .formatted(getName(), age, emergencyLevel, medicalHistory.size());
    }

    // ───────────────────────── Domain Methods ─────────────────────────

    /**
     * Adds a medical record entry to the patient's history.
     */
    public void addMedicalRecord(String record) {
        if (record != null && !record.isBlank()) {
            medicalHistory.add(record);
        }
    }

    /**
     * Returns a human-readable triage label based on emergency level.
     * Demonstrates: Enhanced switch expression (Java 14+).
     */
    public String getTriageLabel() {
        return switch (emergencyLevel) {
            case 1 -> "[!!!] CRITICAL";
            case 2 -> "[!!]  URGENT";
            case 3 -> "[!]   SEMI-URGENT";
            case 4 -> "[.]   STANDARD";
            case 5 -> "[-]   ROUTINE";
            default -> "[?]   UNKNOWN";
        };
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public List<String> getMedicalHistory() { return new ArrayList<>(medicalHistory); }

    public int getEmergencyLevel() { return emergencyLevel; }
    public void setEmergencyLevel(int emergencyLevel) {
        if (emergencyLevel < 1 || emergencyLevel > 5) {
            throw new IllegalArgumentException("Emergency level must be 1–5, got: " + emergencyLevel);
        }
        this.emergencyLevel = emergencyLevel;
    }
}
