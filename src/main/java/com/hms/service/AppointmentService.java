package com.hms.service;

import com.hms.exception.AppointmentClashException;
import com.hms.exception.RecordNotFoundException;
import com.hms.model.Appointment;
import com.hms.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for scheduling appointments with clash detection.
 * Demonstrates: Exception-driven control flow, Stream filtering, business rule enforcement.
 */
public class AppointmentService implements HospitalService<Appointment> {

    private final List<Appointment> appointments = new ArrayList<>();

    /**
     * Schedules an appointment after verifying no clash exists.
     * Demonstrates: Custom RuntimeException thrown when business rules are violated.
     *
     * @throws AppointmentClashException if the new appointment overlaps with an existing one
     */
    @Override
    public void add(Appointment appointment) {
        if (appointment.getId() == null || appointment.getId().isBlank()) {
            appointment.setId(IdGenerator.nextAppointmentId());
        }

        // ── Clash detection ──
        for (var existing : appointments) {
            if (existing.getStatus() == Appointment.Status.CANCELLED) continue;
            if (appointment.clashesWith(existing)) {
                throw new AppointmentClashException(existing);
            }
        }

        appointments.add(appointment);
    }

    @Override
    public void update(String id, Appointment updated) {
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getId().equals(id)) {
                updated.setId(id);
                appointments.set(i, updated);
                return;
            }
        }
        throw new RecordNotFoundException("Appointment", id);
    }

    @Override
    public boolean remove(String id) {
        return appointments.removeIf(a -> a.getId().equals(id));
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return appointments.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Appointment> getAll() {
        return new ArrayList<>(appointments);
    }

    // ───────────────────────── Domain Queries ─────────────────────────

    /**
     * Returns all active (non-cancelled) appointments for a given doctor.
     */
    public List<Appointment> getByDoctorId(String doctorId) {
        return appointments.stream()
                .filter(a -> a.getDoctor().getId().equals(doctorId))
                .filter(a -> a.getStatus() != Appointment.Status.CANCELLED)
                .toList();
    }

    /**
     * Returns all appointments for a given patient.
     */
    public List<Appointment> getByPatientId(String patientId) {
        return appointments.stream()
                .filter(a -> a.getPatient().getId().equals(patientId))
                .toList();
    }

    /**
     * Cancels an appointment by ID.
     */
    public void cancel(String id) {
        var apt = findById(id).orElseThrow(
                () -> new RecordNotFoundException("Appointment", id));
        apt.setStatus(Appointment.Status.CANCELLED);
    }

    /**
     * Marks an appointment as completed.
     */
    public void complete(String id) {
        var apt = findById(id).orElseThrow(
                () -> new RecordNotFoundException("Appointment", id));
        apt.setStatus(Appointment.Status.COMPLETED);
    }
}
