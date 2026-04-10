package com.hms.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe ID generator for all entities.
 * Produces prefixed sequential IDs like PAT-001, DOC-001, APT-001, BIL-001.
 */
public final class IdGenerator {

    private static final AtomicInteger patientCounter = new AtomicInteger(0);
    private static final AtomicInteger doctorCounter = new AtomicInteger(0);
    private static final AtomicInteger appointmentCounter = new AtomicInteger(0);
    private static final AtomicInteger billCounter = new AtomicInteger(0);

    private IdGenerator() {
        // Utility class — prevent instantiation
    }

    public static String nextPatientId() {
        return "PAT-%03d".formatted(patientCounter.incrementAndGet());
    }

    public static String nextDoctorId() {
        return "DOC-%03d".formatted(doctorCounter.incrementAndGet());
    }

    public static String nextAppointmentId() {
        return "APT-%03d".formatted(appointmentCounter.incrementAndGet());
    }

    public static String nextBillId() {
        return "BIL-%03d".formatted(billCounter.incrementAndGet());
    }
}
