package com.hms.gui;

import com.hms.model.Patient;
import com.hms.service.EmergencyQueueService;
import com.hms.service.PatientService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static com.hms.gui.StyledComponents.*;

/**
 * Emergency queue dashboard — redesigned with live status cards.
 */
public class EmergencyPanel extends JPanel {

    private final EmergencyQueueService emergencyQueue;
    private final PatientService patientService;
    private final DefaultTableModel tableModel;
    private final JLabel queueSizeLabel;
    private final JLabel nextPatientLabel;

    private JComboBox<String> patientCombo;

    public EmergencyPanel(EmergencyQueueService emergencyQueue, PatientService patientService) {
        this.emergencyQueue = emergencyQueue;
        this.patientService = patientService;

        String[] cols = {"Priority", "Triage", "Patient ID", "Name", "Age", "Phone"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        add(sectionTitle("Emergency Queue"), BorderLayout.NORTH);

        // ── Status Dashboard (two stat cards side by side) ──
        var statusPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        statusPanel.setOpaque(false);

        // Queue size card
        var sizeCard = card();
        sizeCard.setLayout(new BorderLayout());
        var sizeTitle = new JLabel("QUEUE SIZE");
        sizeTitle.setFont(FONT_SMALL);
        sizeTitle.setForeground(TEXT_TERTIARY);
        queueSizeLabel = new JLabel("0");
        queueSizeLabel.setFont(FONT_DISPLAY);
        queueSizeLabel.setForeground(WARNING);
        sizeCard.add(sizeTitle, BorderLayout.NORTH);
        sizeCard.add(queueSizeLabel, BorderLayout.CENTER);

        // Next patient card
        var nextCard = card();
        nextCard.setLayout(new BorderLayout());
        var nextTitle = new JLabel("NEXT PATIENT");
        nextTitle.setFont(FONT_SMALL);
        nextTitle.setForeground(TEXT_TERTIARY);
        nextPatientLabel = new JLabel("-- (empty)");
        nextPatientLabel.setFont(FONT_TITLE);
        nextPatientLabel.setForeground(TEXT_PRIMARY);
        nextCard.add(nextTitle, BorderLayout.NORTH);
        nextCard.add(nextPatientLabel, BorderLayout.CENTER);

        statusPanel.add(sizeCard);
        statusPanel.add(nextCard);

        // ── Controls ──
        var controlCard = card();
        controlCard.setLayout(new BoxLayout(controlCard, BoxLayout.Y_AXIS));

        patientCombo = comboBox(new String[]{});
        controlCard.add(formRow("Patient", patientCombo));
        controlCard.add(Box.createVerticalStrut(16));

        var btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        var enqueueBtn = dangerButton("Enqueue");
        var dequeueBtn = accentButton("Dequeue Next");
        var refreshBtn = ghostButton("Refresh");

        enqueueBtn.addActionListener(e -> enqueuePatient());
        dequeueBtn.addActionListener(e -> dequeuePatient());
        refreshBtn.addActionListener(e -> refreshPatientCombo());

        btnPanel.add(enqueueBtn); btnPanel.add(dequeueBtn); btnPanel.add(refreshBtn);
        controlCard.add(btnPanel);

        var topPanel = new JPanel(new BorderLayout(0, 16));
        topPanel.setOpaque(false);
        topPanel.add(statusPanel, BorderLayout.NORTH);
        topPanel.add(controlCard, BorderLayout.CENTER);

        // ── Queue Table ──
        var table = styledTable(tableModel);
        var mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setOpaque(false);
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane(table), BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        refreshPatientCombo(); refreshQueue();
    }

    private void enqueuePatient() {
        String sel = (String) patientCombo.getSelectedItem();
        if (sel == null) { showError(this, "No patients available. Add patients first."); return; }
        String id = sel.split(" - ")[0];
        var patient = patientService.findById(id).orElse(null);
        if (patient == null) { showError(this, "Patient not found"); return; }
        emergencyQueue.enqueue(patient);
        refreshQueue();
        showSuccess(this, patient.getName() + " added to queue (" + patient.getTriageLabel() + ")");
    }

    private void dequeuePatient() {
        if (emergencyQueue.isEmpty()) { showError(this, "Emergency queue is empty"); return; }
        var patient = emergencyQueue.dequeue();
        refreshQueue();
        showSuccess(this, "Now seeing: " + patient.getName() + " " + patient.getTriageLabel());
    }

    public void refreshPatientCombo() {
        patientCombo.removeAllItems();
        for (var p : patientService.getAll()) {
            patientCombo.addItem(p.getId() + " - " + p.getName() + " [Lvl " + p.getEmergencyLevel() + "]");
        }
    }

    private void refreshQueue() {
        queueSizeLabel.setText(String.valueOf(emergencyQueue.size()));

        var next = emergencyQueue.peekNext();
        if (next != null) {
            nextPatientLabel.setText(next.getName() + "  " + next.getTriageLabel());
            nextPatientLabel.setForeground(switch (next.getEmergencyLevel()) {
                case 1 -> DANGER;
                case 2 -> WARNING;
                case 3 -> new Color(245, 158, 11);
                default -> SUCCESS;
            });
        } else {
            nextPatientLabel.setText("-- (empty)");
            nextPatientLabel.setForeground(TEXT_TERTIARY);
        }

        tableModel.setRowCount(0);
        int rank = 1;
        for (var p : emergencyQueue.getOrderedSnapshot()) {
            tableModel.addRow(new Object[]{ rank++, p.getTriageLabel(), p.getId(), p.getName(), p.getAge(), p.getPhone() });
        }
    }
}
