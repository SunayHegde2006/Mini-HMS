package com.hms.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an invoice for a patient visit.
 * Demonstrates: Composition (contains list of Billable items),
 *               Stream API for total calculation,
 *               Record for immutable line items.
 */
public class Bill {

    private String id;
    private Patient patient;
    private Appointment appointment;
    private List<Billable> lineItems;
    private LocalDateTime createdAt;
    private boolean paid;

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    // ───────────────────────── Constructors ─────────────────────────

    public Bill() {
        this.lineItems = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.paid = false;
    }

    public Bill(String id, Patient patient, Appointment appointment) {
        this.id = id;
        this.patient = patient;
        this.appointment = appointment;
        this.lineItems = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.paid = false;
    }

    // ───────────────────────── Domain Methods ─────────────────────────

    /**
     * Adds a billable item to this invoice.
     */
    public void addItem(Billable item) {
        if (item != null) {
            lineItems.add(item);
        }
    }

    /**
     * Removes a billable item by index.
     */
    public void removeItem(int index) {
        if (index >= 0 && index < lineItems.size()) {
            lineItems.remove(index);
        }
    }

    /**
     * Returns the number of line items.
     */
    public int getItemCount() {
        return lineItems.size();
    }

    /**
     * Calculates the total cost using Stream API.
     * Demonstrates: Functional programming with streams.
     */
    public double getTotal() {
        return lineItems.stream()
                .mapToDouble(Billable::cost)
                .sum();
    }

    /**
     * Returns an itemized breakdown string.
     * Demonstrates: Pattern matching with sealed interface in switch (Java 21+).
     */
    public String getItemizedBreakdown() {
        var sb = new StringBuilder();
        sb.append("===========================================\n");
        sb.append("  INVOICE #%s\n".formatted(id));
        sb.append("  Patient: %s\n".formatted(patient.getName()));
        sb.append("  Date: %s\n".formatted(createdAt.format(DISPLAY_FORMAT)));
        sb.append("===========================================\n");

        for (var item : lineItems) {
            String category = switch (item) {
                case Billable.Consultation c -> "CONSULT";
                case Billable.LabTest l      -> "LAB";
                case Billable.Medication m   -> "PHARMA";
                case Billable.RoomCharge r   -> "ROOM";
            };
            sb.append("  [%s] %-30s Rs.%.2f\n".formatted(category, item.description(), item.cost()));
        }

        sb.append("-------------------------------------------\n");
        sb.append("  TOTAL: Rs.%.2f\n".formatted(getTotal()));
        sb.append("  STATUS: %s\n".formatted(paid ? "PAID" : "UNPAID"));
        sb.append("===========================================\n");
        return sb.toString();
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public List<Billable> getLineItems() { return new ArrayList<>(lineItems); }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
}
