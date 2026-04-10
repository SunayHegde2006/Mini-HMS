package com.hms.service;

import com.hms.model.Appointment;
import com.hms.model.Bill;
import com.hms.model.Billable;
import com.hms.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for creating and managing bills.
 * Demonstrates: Pattern matching with sealed types, Stream aggregation.
 */
public class BillingService {

    private final List<Bill> bills = new ArrayList<>();

    /**
     * Creates a new bill for a completed appointment with auto-generated consultation charge.
     */
    public Bill createBill(Appointment appointment) {
        var bill = new Bill(
                IdGenerator.nextBillId(),
                appointment.getPatient(),
                appointment
        );

        // Auto-add consultation charge based on doctor's specialization
        double consultFee = getConsultationFee(appointment.getDoctor().getSpecialization());
        bill.addItem(new Billable.Consultation(
                appointment.getDoctor().getName(),
                appointment.getDoctor().getSpecialization(),
                consultFee
        ));

        bills.add(bill);
        return bill;
    }

    /**
     * Adds a billable item to an existing bill.
     */
    public void addItemToBill(String billId, Billable item) {
        var bill = findById(billId).orElseThrow(
                () -> new RuntimeException("Bill not found: " + billId));
        bill.addItem(item);
    }

    /**
     * Removes a billable item from an existing bill by index.
     */
    public void removeItemFromBill(String billId, int itemIndex) {
        var bill = findById(billId).orElseThrow(
                () -> new RuntimeException("Bill not found: " + billId));
        bill.removeItem(itemIndex);
    }

    /**
     * Marks a bill as paid.
     */
    public void markPaid(String billId) {
        var bill = findById(billId).orElseThrow(
                () -> new RuntimeException("Bill not found: " + billId));
        bill.setPaid(true);
    }

    public Optional<Bill> findById(String id) {
        return bills.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst();
    }

    public List<Bill> getAll() {
        return new ArrayList<>(bills);
    }

    public List<Bill> getByPatientId(String patientId) {
        return bills.stream()
                .filter(b -> b.getPatient().getId().equals(patientId))
                .toList();
    }

    /**
     * Returns total revenue from paid bills.
     * Demonstrates: Stream API chaining with mapToDouble.
     */
    public double getTotalRevenue() {
        return bills.stream()
                .filter(Bill::isPaid)
                .mapToDouble(Bill::getTotal)
                .sum();
    }

    // ───────────────────────── Private Helpers ─────────────────────────

    /**
     * Consultation fee varies by specialization.
     * Demonstrates: Enhanced switch expression.
     */
    private double getConsultationFee(String specialization) {
        return switch (specialization.toLowerCase()) {
            case "cardiology", "neurology", "oncology" -> 1500.0;
            case "orthopedics", "dermatology"          -> 1000.0;
            case "pediatrics", "ent"                   -> 700.0;
            case "general medicine"                    -> 500.0;
            default                                    -> 600.0;
        };
    }
}
