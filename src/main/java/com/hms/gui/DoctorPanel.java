package com.hms.gui;

import com.hms.model.Doctor;
import com.hms.model.Person;
import com.hms.service.DoctorService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static com.hms.gui.StyledComponents.*;

/**
 * Doctor management panel — redesigned.
 */
public class DoctorPanel extends JPanel {

    private final DoctorService doctorService;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField nameField;
    private final JTextField phoneField;
    private final JComboBox<Person.Gender> genderCombo;

    private static final String[] SPECIALIZATIONS = {
            "General Medicine", "Cardiology", "Neurology", "Orthopedics",
            "Pediatrics", "Dermatology", "ENT", "Oncology"
    };

    public DoctorPanel(DoctorService doctorService) {
        this.doctorService = doctorService;

        String[] cols = {"ID", "Name", "Gender", "Specialization", "Phone"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = styledTable(tableModel);

        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        add(sectionTitle("Doctor Records"), BorderLayout.NORTH);

        var formCard = card();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));

        nameField = textField("Full Name");
        phoneField = textField("Phone Number");
        genderCombo = comboBox(Person.Gender.values());
        var specCombo = comboBox(SPECIALIZATIONS);
        specCombo.setEditable(true);

        formCard.add(formRow("Name", nameField));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Phone", phoneField));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Gender", genderCombo));
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(formRow("Specialization", specCombo));
        formCard.add(Box.createVerticalStrut(20));

        var btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        var addBtn = accentButton("+ Add Doctor");
        var updateBtn = ghostButton("Edit");
        var deleteBtn = dangerButton("Delete");

        addBtn.addActionListener(e -> {
            String name = getVal(nameField, "Full Name");
            String phone = getVal(phoneField, "Phone Number");
            var gender = (Person.Gender) genderCombo.getSelectedItem();
            String spec = (String) specCombo.getSelectedItem();
            if (name.isBlank() || phone.isBlank()) { showError(this, "Name and Phone are required"); return; }
            var doc = new Doctor(null, name, phone, gender, spec);
            doctorService.add(doc);
            refreshTable(); clearForm(specCombo);
            showSuccess(this, "Doctor added: " + doc.getId());
        });

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError(this, "Select a doctor"); return; }
            String id = (String) tableModel.getValueAt(row, 0);
            var doc = new Doctor(id, getVal(nameField, "Full Name"), getVal(phoneField, "Phone Number"),
                    (Person.Gender) genderCombo.getSelectedItem(), (String) specCombo.getSelectedItem());
            doctorService.update(id, doc);
            refreshTable(); clearForm(specCombo);
            showSuccess(this, "Doctor updated: " + id);
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError(this, "Select a doctor"); return; }
            String id = (String) tableModel.getValueAt(row, 0);
            if (confirm(this, "Delete doctor " + id + "?")) {
                doctorService.remove(id); refreshTable(); clearForm(specCombo);
            }
        });

        btnPanel.add(addBtn); btnPanel.add(updateBtn); btnPanel.add(deleteBtn);
        formCard.add(btnPanel);

        var leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(400, 0));
        leftPanel.add(formCard, BorderLayout.NORTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            nameField.setText((String) tableModel.getValueAt(row, 1)); nameField.setForeground(TEXT_PRIMARY);
            genderCombo.setSelectedItem(Person.Gender.valueOf((String) tableModel.getValueAt(row, 2)));
            specCombo.setSelectedItem(tableModel.getValueAt(row, 3));
            phoneField.setText((String) tableModel.getValueAt(row, 4)); phoneField.setForeground(TEXT_PRIMARY);
        });

        var rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(tableScrollPane(table), BorderLayout.CENTER);

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(410); split.setOpaque(false); split.setBorder(null); split.setDividerSize(8);
        add(split, BorderLayout.CENTER);

        refreshTable();
    }

    private String getVal(JTextField f, String placeholder) {
        String v = f.getText().trim(); return v.equals(placeholder) ? "" : v;
    }

    private void clearForm(JComboBox<?> specCombo) {
        nameField.setText("Full Name"); nameField.setForeground(TEXT_TERTIARY);
        phoneField.setText("Phone Number"); phoneField.setForeground(TEXT_TERTIARY);
        genderCombo.setSelectedIndex(0); specCombo.setSelectedIndex(0); table.clearSelection();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (var d : doctorService.getAll()) {
            tableModel.addRow(new Object[]{ d.getId(), d.getName(), d.getGender().name(), d.getSpecialization(), d.getPhone() });
        }
    }
}
