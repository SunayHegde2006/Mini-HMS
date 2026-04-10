package com.hms.gui;

import com.hms.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static com.hms.gui.StyledComponents.*;

/**
 * Premium main frame with custom icon sidebar and gradient header.
 * Aesthetic: Dark Medical Command Center.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final PatientPanel patientPanel;
    private final DoctorPanel doctorPanel;
    private final AppointmentPanel appointmentPanel;
    private final BillingPanel billingPanel;
    private final EmergencyPanel emergencyPanel;
    private final DashboardPanel dashboardPanel;

    private JPanel activeNavBtn = null;

    public MainFrame(PatientService patientService,
                     DoctorService doctorService,
                     AppointmentService appointmentService,
                     BillingService billingService,
                     EmergencyQueueService emergencyQueueService) {

        setTitle("Mini Hospital Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);

        var root = new JPanel(new BorderLayout());
        root.setBackground(BG_PRIMARY);

        // ═══════════════════ HEADER (Gradient) ═══════════════════
        var header = new GradientPanel(new Color(18, 20, 32), new Color(12, 14, 20));
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(14, 24, 14, 24));
        header.setPreferredSize(new Dimension(0, 60));

        var titleLabel = new JLabel("MINI HMS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(ACCENT);

        var dotSeparator = new JLabel("  //  ");
        dotSeparator.setFont(FONT_SMALL);
        dotSeparator.setForeground(TEXT_TERTIARY);

        var subtitleLabel = new JLabel("Hospital Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);

        var headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerLeft.setOpaque(false);
        headerLeft.add(titleLabel);
        headerLeft.add(dotSeparator);
        headerLeft.add(subtitleLabel);

        // Status indicator
        var statusDot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SUCCESS);
                g2.fillOval(2, 6, 10, 10);
                g2.dispose();
            }
        };
        statusDot.setOpaque(false);
        statusDot.setPreferredSize(new Dimension(16, 22));

        var statusLabel = new JLabel(" System Online");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(SUCCESS);

        var headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        headerRight.setOpaque(false);
        headerRight.add(statusDot);
        headerRight.add(statusLabel);

        header.add(headerLeft, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        // Bottom accent line
        var headerLine = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                var gp = new GradientPaint(0, 0, ACCENT, getWidth(), 0, new Color(0, 210, 190, 0));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        headerLine.setPreferredSize(new Dimension(0, 2));
        headerLine.setOpaque(false);

        var headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setOpaque(false);
        headerWrapper.add(header, BorderLayout.CENTER);
        headerWrapper.add(headerLine, BorderLayout.SOUTH);

        root.add(headerWrapper, BorderLayout.NORTH);

        // ═══════════════════ SIDEBAR (Custom Navigation) ═══════════════════
        var sidebar = new JPanel();
        sidebar.setBackground(BG_DEEP);
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(12, 0, 12, 0));

        // Create panels
        dashboardPanel   = new DashboardPanel(patientService, doctorService, appointmentService, billingService, emergencyQueueService);
        patientPanel     = new PatientPanel(patientService);
        doctorPanel      = new DoctorPanel(doctorService);
        appointmentPanel = new AppointmentPanel(appointmentService, patientService, doctorService);
        billingPanel     = new BillingPanel(billingService, appointmentService);
        emergencyPanel   = new EmergencyPanel(emergencyQueueService, patientService);

        contentPanel.setOpaque(false);
        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(patientPanel, "patients");
        contentPanel.add(doctorPanel, "doctors");
        contentPanel.add(appointmentPanel, "appointments");
        contentPanel.add(billingPanel, "billing");
        contentPanel.add(emergencyPanel, "emergency");

        // Navigation buttons
        var navDash   = createNavButton("Dashboard",     "HOME", "dashboard");
        var navPat    = createNavButton("Patients",      "PAT",  "patients");
        var navDoc    = createNavButton("Doctors",       "DOC",  "doctors");
        var navApt    = createNavButton("Appointments",  "APT",  "appointments");
        var navBill   = createNavButton("Billing",       "BIL",  "billing");
        var navEmerg  = createNavButton("Emergency",     "SOS",  "emergency");

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navDash);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navPat);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navDoc);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navApt);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navBill);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navEmerg);
        sidebar.add(Box.createVerticalGlue());

        // Version label at bottom
        var versionLabel = new JLabel("v1.0", SwingConstants.CENTER);
        versionLabel.setFont(FONT_SMALL);
        versionLabel.setForeground(TEXT_TERTIARY);
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        versionLabel.setMaximumSize(new Dimension(180, 30));
        sidebar.add(versionLabel);

        // Sidebar right border
        var sidebarWrapper = new JPanel(new BorderLayout());
        sidebarWrapper.setOpaque(false);
        sidebarWrapper.add(sidebar, BorderLayout.CENTER);

        var sidebarLine = new JPanel();
        sidebarLine.setBackground(BORDER);
        sidebarLine.setPreferredSize(new Dimension(1, 0));
        sidebarWrapper.add(sidebarLine, BorderLayout.EAST);

        root.add(sidebarWrapper, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);

        // Select dashboard by default
        setActiveNav(navDash, "dashboard");
    }

    /**
     * Creates a sidebar nav button with an icon badge and label.
     */
    private JPanel createNavButton(String text, String iconText, String cardName) {
        var btn = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(4, 0, getWidth() - 8, getHeight(), 10, 10);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setBackground(BG_DEEP);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 12));
        btn.setMaximumSize(new Dimension(180, 44));

        // Icon badge
        var icon = new JLabel(iconText, SwingConstants.CENTER);
        icon.setFont(new Font("Consolas", Font.BOLD, 10));
        icon.setForeground(ACCENT);
        icon.setPreferredSize(new Dimension(36, 24));
        icon.setOpaque(true);
        icon.setBackground(new Color(0, 210, 190, 20));
        icon.setBorder(new RoundedBorder(6, new Color(0, 210, 190, 40), 2));

        var label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);

        // Active indicator (left bar)
        var indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(3, 0));
        indicator.setOpaque(false);

        btn.add(indicator, BorderLayout.WEST);
        btn.add(icon, BorderLayout.CENTER);
        btn.add(label, BorderLayout.EAST);

        // Fix layout for label to take remaining space
        btn.removeAll();
        btn.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btn.setBorder(new EmptyBorder(10, 12, 10, 12));
        btn.add(icon);
        btn.add(label);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                setActiveNav(btn, cardName);
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(BG_HOVER);
                }
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(BG_DEEP);
                }
            }
        });

        return btn;
    }

    private void setActiveNav(JPanel btn, String cardName) {
        // Deactivate previous
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(BG_DEEP);
            for (var c : activeNavBtn.getComponents()) {
                if (c instanceof JLabel lbl && !lbl.getFont().equals(new Font("Consolas", Font.BOLD, 10))) {
                    lbl.setForeground(TEXT_SECONDARY);
                }
            }
        }

        // Activate current
        activeNavBtn = btn;
        btn.setBackground(new Color(0, 210, 190, 15));
        for (var c : btn.getComponents()) {
            if (c instanceof JLabel lbl && !lbl.getFont().equals(new Font("Consolas", Font.BOLD, 10))) {
                lbl.setForeground(TEXT_PRIMARY);
            }
        }

        // Switch view
        cardLayout.show(contentPanel, cardName);

        // Refresh data on tab switch
        switch (cardName) {
            case "dashboard" -> dashboardPanel.refresh();
            case "appointments" -> appointmentPanel.refreshCombos();
            case "billing" -> {
                billingPanel.refreshAppointmentCombo();
                billingPanel.refreshTable();
            }
            case "emergency" -> emergencyPanel.refreshPatientCombo();
        }
    }
}
