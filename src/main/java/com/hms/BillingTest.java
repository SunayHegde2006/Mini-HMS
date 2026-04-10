package com.hms;

import com.hms.model.*;
import com.hms.service.*;

/**
 * Quick integration test to verify Billing features.
 */
public class BillingTest {

    public static void main(String[] args) {
        var patientService = new PatientService();
        var doctorService = new DoctorService();
        var appointmentService = new AppointmentService();
        var billingService = new BillingService();

        // Setup: create patient, doctor, appointment
        var patient = new Patient(null, "John Doe", "9876543210", Person.Gender.MALE, 30);
        patientService.add(patient);

        var doctor = new Doctor(null, "Smith", "1234567890", Person.Gender.MALE, "Cardiology");
        doctorService.add(doctor);

        var apt = new Appointment(null, patient, doctor,
                java.time.LocalDateTime.now(), 30);
        appointmentService.add(apt);
        appointmentService.complete(apt.getId());

        // Generate bill
        var bill = billingService.createBill(apt);
        System.out.println("=== TEST 1: Bill generated ===");
        System.out.println("Bill ID: " + bill.getId());
        System.out.println("Items: " + bill.getItemCount());
        System.out.println("Total: Rs." + bill.getTotal());
        System.out.println(bill.getItemizedBreakdown());

        // TEST 2: Add Medication with quantity
        System.out.println("=== TEST 2: Add Medication qty=10, unitCost=50 ===");
        billingService.addItemToBill(bill.getId(), new Billable.Medication("Paracetamol", 10, 50.0));
        System.out.println("Items: " + bill.getItemCount());
        System.out.println("Total: Rs." + bill.getTotal());
        System.out.println("Expected total: 1500 (consult) + 500 (10 x 50) = 2000.0");
        System.out.println("PASS: " + (bill.getTotal() == 2000.0));
        System.out.println(bill.getItemizedBreakdown());

        // TEST 3: Add Room Charge with quantity
        System.out.println("=== TEST 3: Add Room qty=3, ratePerDay=2000 ===");
        billingService.addItemToBill(bill.getId(), new Billable.RoomCharge("ICU", 3, 2000.0));
        System.out.println("Items: " + bill.getItemCount());
        System.out.println("Total: Rs." + bill.getTotal());
        System.out.println("Expected: 2000 + 6000 = 8000.0");
        System.out.println("PASS: " + (bill.getTotal() == 8000.0));

        // TEST 4: Remove item (index 1 = Medication)
        System.out.println("\n=== TEST 4: Remove item at index 1 (Medication) ===");
        System.out.println("Before remove - Items: " + bill.getItemCount());
        billingService.removeItemFromBill(bill.getId(), 1);
        System.out.println("After remove  - Items: " + bill.getItemCount());
        System.out.println("Expected total: 1500 + 6000 = 7500.0");
        System.out.println("Actual total:   " + bill.getTotal());
        System.out.println("PASS: " + (bill.getTotal() == 7500.0));
        System.out.println(bill.getItemizedBreakdown());

        // TEST 5: Remove last item (Room)
        System.out.println("=== TEST 5: Remove item at index 1 (Room) ===");
        billingService.removeItemFromBill(bill.getId(), 1);
        System.out.println("Items: " + bill.getItemCount());
        System.out.println("Expected total: 1500.0 (only consult left)");
        System.out.println("Actual total:   " + bill.getTotal());
        System.out.println("PASS: " + (bill.getTotal() == 1500.0));

        System.out.println("\n=== ALL TESTS COMPLETE ===");
    }
}
