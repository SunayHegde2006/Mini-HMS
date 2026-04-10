package com.hms.service;

import com.hms.exception.RecordNotFoundException;
import com.hms.model.Doctor;
import com.hms.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Doctor CRUD operations.
 * Demonstrates: Implementing generic interface, ArrayList-backed storage.
 */
public class DoctorService implements HospitalService<Doctor> {

    private final List<Doctor> doctors = new ArrayList<>();

    @Override
    public void add(Doctor doctor) {
        if (doctor.getId() == null || doctor.getId().isBlank()) {
            doctor.setId(IdGenerator.nextDoctorId());
        }
        doctors.add(doctor);
    }

    @Override
    public void update(String id, Doctor updated) {
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId().equals(id)) {
                updated.setId(id);
                doctors.set(i, updated);
                return;
            }
        }
        throw new RecordNotFoundException("Doctor", id);
    }

    @Override
    public boolean remove(String id) {
        return doctors.removeIf(d -> d.getId().equals(id));
    }

    @Override
    public Optional<Doctor> findById(String id) {
        return doctors.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Doctor> getAll() {
        return new ArrayList<>(doctors);
    }

    /**
     * Find doctors by specialization.
     */
    public List<Doctor> findBySpecialization(String specialization) {
        return doctors.stream()
                .filter(d -> d.getSpecialization().equalsIgnoreCase(specialization))
                .toList();
    }
}
