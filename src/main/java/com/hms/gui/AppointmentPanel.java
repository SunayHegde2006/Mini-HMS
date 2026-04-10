package com.hms.gui;

import com.hms.exception.AppointmentClashException;
import com.hms.model.Appointment;
import com.hms.model.Doctor;
import com.hms.model.Patient;
import com.hms.service.AppointmentService;
import com.hms.service.DoctorService;
import com.hms.service.PatientService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import static com.hms.gui.StyledComponents.*;

/**
 * Appointment scheduling panel — redesigned.
 */
public class AppointmentPanel extends JPanel {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private JComboBox<String> patientCombo;
    private JComboBox<String> doctorCombo;
    private JTextField dateField;
    private JTextField durationField;

    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public AppointmentPanel(AppointmentService appointmentService, PatientService patientService, DoctorService doctorService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;

        String[] cols = {"ID", "Patient", "Doctor", "Date/Time", "Duration", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = styledTable(tableModel);

        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        add(sectionTitle("Appointments"), BorderLayout.NORTH);

        var formCard = card();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));

        patientCombo = comboBox(new String[]{});
        doctorCombo = comboBox(new String[]{});
        dateField = textField("dd-MM-yyyy HH:mm");
        durationField = textField("30");

        formCard.add(formRow("Patient", patientCombo));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Doctor", doctorCombo));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Date & Time", dateField));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Duration (min)", durationField));
        formCard.add(Box.createVerticalStrut(20));

        var btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        var bookBtn = accentButton("+ Book");
        var completeBtn = ghostButton("Complete");
        var cancelBtn = dangerButton("Cancel");
        var refreshBtn = ghostButton("Refresh");

        bookBtn.addActionListener(e -> bookAppointment());
        cancelBtn.addActionListener(e -> cancelAppointment());
        completeBtn.addActionListener(e -> completeAppointment());
        refreshBtn.addActionListener(e -> refreshCombos());

        btnPanel.add(bookBtn); btnPanel.add(completeBtn); btnPanel.add(cancelBtn); btnPanel.add(refreshBtn);
        formCard.add(btnPanel);

        var leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(410, 0));
        leftPanel.add(formCard, BorderLayout.NORTH);

        var rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(tableScrollPane(table), BorderLayout.CENTER);

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(420); split.setOpaque(false); split.setBorder(null); split.setDividerSize(8);
        add(split, BorderLayout.CENTER);

        refreshCombos(); refreshTable();
    }

    private void bookAppointment() {
        try {
            Patient patient = getSelectedPatient();
            Doctor doctor = getSelectedDoctor();
            if (patient == null || doctor == null) { showError(this, "Select a patient and doctor first."); return; }

            String dateStr = getVal(dateField, "dd-MM-yyyy HH:mm");
            if (dateStr.isBlank()) { showError(this, "Enter a date in dd-MM-yyyy HH:mm format"); return; }

            LocalDateTime dateTime = LocalDateTime.parse(dateStr, INPUT_FORMAT);
            String durStr = getVal(durationField, "30");
            int duration = durStr.isBlank() ? 30 : Integer.parseInt(durStr);

            var apt = new Appointment(null, patient, doctor, dateTime, duration);
            appointmentService.add(apt);
            refreshTable();
            showSuccess(this, "Appointment booked: " + apt.getId());
        } catch (AppointmentClashException ex) {
            showError(this, "CLASH DETECTED!\n" + ex.getMessage());
        } catch (DateTimeParseException ex) {
            showError(this, "Invalid date format. Use: dd-MM-yyyy HH:mm");
        } catch (NumberFormatException ex) {
            showError(this, "Duration must be a number");
        }
    }

    private void cancelAppointment() {
        int row = table.getSelectedRow();
        if (row < 0) { showError(this, "Select an appointment"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        if (confirm(this, "Cancel appointment " + id + "?")) { appointmentService.cancel(id); refreshTable(); }
    }

    private void completeAppointment() {
        int row = table.getSelectedRow();
        if (row < 0) { showError(this, "Select an appointment"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        appointmentService.complete(id);
        refreshTable();
        showSuccess(this, "Appointment " + id + " marked as completed");
    }

    public void refreshCombos() {
        patientCombo.removeAllItems();
        for (var p : patientService.getAll()) patientCombo.addItem(p.getId() + " - " + p.getName());
        doctorCombo.removeAllItems();
        for (var d : doctorService.getAll()) doctorCombo.addItem(d.getId() + " - Dr. " + d.getName() + " (" + d.getSpecialization() + ")");
    }

    private Patient getSelectedPatient() {
        String sel = (String) patientCombo.getSelectedItem();
        if (sel == null) return null;
        return patientService.findById(sel.split(" - ")[0]).orElse(null);
    }

    private Doctor getSelectedDoctor() {
        String sel = (String) doctorCombo.getSelectedItem();
        if (sel == null) return null;
        return doctorService.findById(sel.split(" - ")[0]).orElse(null);
    }

    private String getVal(JTextField f, String placeholder) {
        String v = f.getText().trim(); return v.equals(placeholder) ? "" : v;
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (var a : appointmentService.getAll()) {
            tableModel.addRow(new Object[]{
                    a.getId(), a.getPatient().getName(), "Dr. " + a.getDoctor().getName(),
                    a.getFormattedDateTime(), a.getDurationMinutes() + " min", a.getStatus().name()
            });
        }
    }
}
