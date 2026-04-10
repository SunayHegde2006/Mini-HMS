package com.hms.exception;

import com.hms.model.Appointment;

/**
 * Thrown when an appointment overlaps with an existing one for the same doctor.
 * Demonstrates: Custom unchecked exception carrying context (the conflicting appointment).
 */
public class AppointmentClashException extends RuntimeException {

    private final Appointment existingAppointment;

    public AppointmentClashException(Appointment existingAppointment) {
        super("Appointment clashes with existing: %s".formatted(existingAppointment));
        this.existingAppointment = existingAppointment;
    }

    public Appointment getExistingAppointment() {
        return existingAppointment;
    }
}
