package com.hms.model;

/**
 * Sealed interface for billable items.
 * Demonstrates: Sealed interfaces (Java 17+) — only permitted subclasses can implement this.
 * This enables exhaustive pattern matching in switch expressions.
 */
public sealed interface Billable
        permits Billable.Consultation, Billable.LabTest, Billable.Medication, Billable.RoomCharge {

    /** Returns the display name of this billable item */
    String description();

    /** Returns the cost in currency units */
    double cost();

    // ───────────────── Permitted Implementations (Records) ─────────────────

    /**
     * A doctor consultation charge.
     */
    record Consultation(String doctorName, String specialization, double cost) implements Billable {
        @Override
        public String description() {
            return "Consultation — Dr. %s (%s)".formatted(doctorName, specialization);
        }
    }

    /**
     * A laboratory test charge.
     */
    record LabTest(String testName, double cost) implements Billable {
        @Override
        public String description() {
            return "Lab Test — %s".formatted(testName);
        }
    }

    /**
     * A medication/pharmacy charge.
     */
    record Medication(String drugName, int quantity, double unitPrice) implements Billable {
        @Override
        public double cost() {
            return quantity * unitPrice;
        }

        @Override
        public String description() {
            return "Medication — %s (×%d)".formatted(drugName, quantity);
        }
    }

    /**
     * A room/bed charge per day.
     */
    record RoomCharge(String roomType, int days, double ratePerDay) implements Billable {
        @Override
        public double cost() {
            return days * ratePerDay;
        }

        @Override
        public String description() {
            return "Room — %s (%d days)".formatted(roomType, days);
        }
    }
}
