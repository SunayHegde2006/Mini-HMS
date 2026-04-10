package com.hms.service;

import com.hms.exception.InvalidPatientDataException;
import com.hms.exception.RecordNotFoundException;
import com.hms.model.Patient;
import com.hms.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Patient CRUD operations.
 * Demonstrates: ArrayList-backed storage, custom exception handling, input validation.
 */
public class PatientService implements HospitalService<Patient> {

    private final List<Patient> patients = new ArrayList<>();

    // ───────────────────────── CRUD Operations ─────────────────────────

    @Override
    public void add(Patient patient) {
        if (patient.getId() == null || patient.getId().isBlank()) {
            patient.setId(IdGenerator.nextPatientId());
        }
        patients.add(patient);
    }

    /**
     * Adds a patient with full validation.
     * Demonstrates: Checked exception handling for business rule enforcement.
     */
    public void addWithValidation(Patient patient) throws InvalidPatientDataException {
        validate(patient);
        add(patient);
    }

    @Override
    public void update(String id, Patient updated) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId().equals(id)) {
                updated.setId(id); // Preserve original ID
                patients.set(i, updated);
                return;
            }
        }
        throw new RecordNotFoundException("Patient", id);
    }

    @Override
    public boolean remove(String id) {
        return patients.removeIf(p -> p.getId().equals(id));
    }

    @Override
    public Optional<Patient> findById(String id) {
        return patients.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Patient> getAll() {
        return new ArrayList<>(patients);
    }

    // ───────────────────────── Search ─────────────────────────

    /**
     * Search patients by name (case-insensitive partial match).
     */
    public List<Patient> searchByName(String query) {
        String lower = query.toLowerCase();
        return patients.stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .toList();
    }

    // ───────────────────────── Validation ─────────────────────────

    private void validate(Patient patient) throws InvalidPatientDataException {
        if (patient.getName() == null || patient.getName().isBlank()) {
            throw new InvalidPatientDataException("name", "Name cannot be blank");
        }
        if (patient.getAge() <= 0 || patient.getAge() > 150) {
            throw new InvalidPatientDataException("age", "Age must be between 1 and 150");
        }
        if (patient.getPhone() == null || patient.getPhone().isBlank()) {
            throw new InvalidPatientDataException("phone", "Phone number is required");
        }
        if (patient.getGender() == null) {
            throw new InvalidPatientDataException("gender", "Gender must be specified");
        }
    }
}
