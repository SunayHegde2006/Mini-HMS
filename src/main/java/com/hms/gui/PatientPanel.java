package com.hms.gui;

import com.hms.exception.InvalidPatientDataException;
import com.hms.model.Patient;
import com.hms.model.Person;
import com.hms.service.PatientService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static com.hms.gui.StyledComponents.*;

/**
 * Patient management panel — redesigned with frosted glass cards.
 */
public class PatientPanel extends JPanel {

    private final PatientService patientService;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField nameField;
    private final JTextField ageField;
    private final JTextField phoneField;
    private final JComboBox<Person.Gender> genderCombo;
    private final JComboBox<Integer> emergencyCombo;

    public PatientPanel(PatientService patientService) {
        this.patientService = patientService;

        // Initialize table first
        String[] columns = {"ID", "Name", "Age", "Gender", "Phone", "Emergency"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = styledTable(tableModel);

        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        // ── Title ──
        add(sectionTitle("Patient Records"), BorderLayout.NORTH);

        // ── Form Card ──
        var formCard = card();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));

        nameField = textField("Full Name");
        ageField = textField("Age");
        phoneField = textField("Phone Number");
        genderCombo = comboBox(Person.Gender.values());
        emergencyCombo = comboBox(new Integer[]{1, 2, 3, 4, 5});
        emergencyCombo.setSelectedItem(5);

        formCard.add(formRow("Name", nameField));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Age", ageField));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Phone", phoneField));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Gender", genderCombo));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Emergency Lvl", emergencyCombo));
        formCard.add(Box.createVerticalStrut(20));

        // Buttons
        var btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        var addBtn = accentButton("+ Add Patient");
        var updateBtn = ghostButton("Edit");
        var deleteBtn = dangerButton("Delete");

        addBtn.addActionListener(e -> addPatient());
        updateBtn.addActionListener(e -> updatePatient());
        deleteBtn.addActionListener(e -> deletePatient());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        formCard.add(btnPanel);

        var leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(400, 0));
        leftPanel.add(formCard, BorderLayout.NORTH);

        // ── Table ──
        table.getSelectionModel().addListSelectionListener(e -> loadSelectedRow());

        var rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(tableScrollPane(table), BorderLayout.CENTER);

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(410);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(8);
        add(split, BorderLayout.CENTER);

        refreshTable();
    }

    private void addPatient() {
        try {
            var patient = buildPatientFromForm();
            patientService.addWithValidation(patient);
            refreshTable();
            clearForm();
            showSuccess(this, "Patient added: " + patient.getId());
        } catch (InvalidPatientDataException ex) {
            showError(this, ex.getMessage());
        } catch (NumberFormatException ex) {
            showError(this, "Age must be a valid number");
        }
    }

    private void updatePatient() {
        int row = table.getSelectedRow();
        if (row < 0) { showError(this, "Select a patient to update"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            var updated = buildPatientFromForm();
            patientService.update(id, updated);
            refreshTable();
            clearForm();
            showSuccess(this, "Patient updated: " + id);
        } catch (NumberFormatException ex) {
            showError(this, "Age must be a valid number");
        }
    }

    private void deletePatient() {
        int row = table.getSelectedRow();
        if (row < 0) { showError(this, "Select a patient to delete"); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        if (confirm(this, "Delete patient " + id + "?")) {
            patientService.remove(id);
            refreshTable();
            clearForm();
        }
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        nameField.setText((String) tableModel.getValueAt(row, 1));
        nameField.setForeground(TEXT_PRIMARY);
        ageField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        ageField.setForeground(TEXT_PRIMARY);
        genderCombo.setSelectedItem(Person.Gender.valueOf((String) tableModel.getValueAt(row, 3)));
        phoneField.setText((String) tableModel.getValueAt(row, 4));
        phoneField.setForeground(TEXT_PRIMARY);
        emergencyCombo.setSelectedItem(Integer.parseInt((String) tableModel.getValueAt(row, 5)));
    }

    private Patient buildPatientFromForm() {
        String name = getFieldValue(nameField, "Full Name");
        int age = Integer.parseInt(getFieldValue(ageField, "Age"));
        String phone = getFieldValue(phoneField, "Phone Number");
        var gender = (Person.Gender) genderCombo.getSelectedItem();
        int emergencyLvl = (Integer) emergencyCombo.getSelectedItem();
        var patient = new Patient(null, name, phone, gender, age);
        patient.setEmergencyLevel(emergencyLvl);
        return patient;
    }

    private String getFieldValue(JTextField field, String placeholder) {
        String val = field.getText().trim();
        return val.equals(placeholder) ? "" : val;
    }

    private void clearForm() {
        nameField.setText("Full Name"); nameField.setForeground(TEXT_TERTIARY);
        ageField.setText("Age"); ageField.setForeground(TEXT_TERTIARY);
        phoneField.setText("Phone Number"); phoneField.setForeground(TEXT_TERTIARY);
        genderCombo.setSelectedIndex(0);
        emergencyCombo.setSelectedItem(5);
        table.clearSelection();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (var p : patientService.getAll()) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getAge(),
                    p.getGender().name(), p.getPhone(),
                    String.valueOf(p.getEmergencyLevel())
            });
        }
    }
}
