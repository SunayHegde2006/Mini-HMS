package com.hms.gui;

import com.hms.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static com.hms.gui.StyledComponents.*;

/**
 * Dashboard panel — overview stats + quick actions.
 * The "home" screen of the command center.
 */
public class DashboardPanel extends JPanel {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final BillingService billingService;
    private final EmergencyQueueService emergencyQueueService;

    private JPanel statsPanel;

    public DashboardPanel(PatientService patientService,
                          DoctorService doctorService,
                          AppointmentService appointmentService,
                          BillingService billingService,
                          EmergencyQueueService emergencyQueueService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.billingService = billingService;
        this.emergencyQueueService = emergencyQueueService;

        setOpaque(false);
        setLayout(new BorderLayout(0, 24));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        // ── Welcome Header ──
        var headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        var welcomeLabel = new JLabel("Dashboard");
        welcomeLabel.setFont(FONT_DISPLAY);
        welcomeLabel.setForeground(TEXT_PRIMARY);

        var descLabel = new JLabel("Overview of hospital operations");
        descLabel.setFont(FONT_BODY);
        descLabel.setForeground(TEXT_TERTIARY);

        var headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(welcomeLabel);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(descLabel);

        headerPanel.add(headerText, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // ── Stats Cards ──
        statsPanel = new JPanel(new GridLayout(1, 5, 16, 0));
        statsPanel.setOpaque(false);
        buildStatCards();

        // ── Info Panel ──
        var infoCard = card();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));

        addInfoRow(infoCard, "PROJECT",    "OOPJ Mini Hospital Management System");
        addInfoRow(infoCard, "JAVA",       "Java 25 (Records, Sealed Types, Pattern Matching)");
        addInfoRow(infoCard, "GUI",        "Swing + FlatLaf Dark Theme");
        addInfoRow(infoCard, "PATTERNS",   "Abstract Class, Inheritance, Polymorphism, Generics");
        addInfoRow(infoCard, "DATA",       "ArrayList, PriorityQueue, Stream API, Optional");
        addInfoRow(infoCard, "EXCEPTIONS", "Custom Checked + Unchecked Exceptions");

        var centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(infoCard, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void addInfoRow(JPanel parent, String key, String value) {
        var row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        var keyLabel = new JLabel(key);
        keyLabel.setFont(new Font("Consolas", Font.BOLD, 11));
        keyLabel.setForeground(ACCENT);
        keyLabel.setPreferredSize(new Dimension(100, 20));

        var valLabel = new JLabel(value);
        valLabel.setFont(FONT_BODY);
        valLabel.setForeground(TEXT_SECONDARY);

        row.add(keyLabel);
        row.add(valLabel);
        parent.add(row);
    }

    private void buildStatCards() {
        statsPanel.removeAll();

        int patients = patientService.getAll().size();
        int doctors = doctorService.getAll().size();
        int appointments = appointmentService.getAll().size();
        int bills = billingService.getAll().size();
        int emergency = emergencyQueueService.size();

        statsPanel.add(statCard("PATIENTS",     String.valueOf(patients),     ACCENT));
        statsPanel.add(statCard("DOCTORS",      String.valueOf(doctors),      INFO));
        statsPanel.add(statCard("APPOINTMENTS", String.valueOf(appointments), WARNING));
        statsPanel.add(statCard("BILLS",        String.valueOf(bills),        SUCCESS));
        statsPanel.add(statCard("EMERGENCY",    String.valueOf(emergency),    DANGER));
    }

    public void refresh() {
        buildStatCards();
        statsPanel.revalidate();
        statsPanel.repaint();
    }
}
