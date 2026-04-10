package com.hms;

import com.formdev.flatlaf.FlatDarkLaf;
import com.hms.gui.MainFrame;
import com.hms.gui.StyledComponents;
import com.hms.service.*;

import javax.swing.*;
import java.awt.*;

/**
 * Application entry point.
 * Installs FlatLaf dark theme with "Medical Command Center" overrides.
 */
public class Main {

    public static void main(String[] args) {

        // ── 1. Install FlatLaf Dark + Custom Palette ──
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());

            // Global overrides for the medical command center aesthetic
            UIManager.put("Panel.background",               StyledComponents.BG_PRIMARY);
            UIManager.put("OptionPane.background",           StyledComponents.BG_CARD);
            UIManager.put("OptionPane.messageForeground",    StyledComponents.TEXT_PRIMARY);
            UIManager.put("Button.arc",                      10);
            UIManager.put("Component.arc",                   8);
            UIManager.put("TextComponent.arc",               8);
            UIManager.put("ScrollBar.width",                 8);
            UIManager.put("ScrollBar.track",                 StyledComponents.BG_PRIMARY);
            UIManager.put("ScrollBar.thumb",                 StyledComponents.BG_ELEVATED);
            UIManager.put("SplitPane.background",            StyledComponents.BG_PRIMARY);
            UIManager.put("SplitPaneDivider.draggingColor",  StyledComponents.ACCENT_DIM);
            UIManager.put("ComboBox.background",             StyledComponents.BG_ELEVATED);
            UIManager.put("ComboBox.buttonBackground",       StyledComponents.BG_ELEVATED);
            UIManager.put("TextField.background",            StyledComponents.BG_ELEVATED);

        } catch (UnsupportedLookAndFeelException e) {
            System.err.println("FlatLaf not available, using system L&F");
        }

        // ── 2. Create Services ──
        var patientService     = new PatientService();
        var doctorService      = new DoctorService();
        var appointmentService = new AppointmentService();
        var billingService     = new BillingService();
        var emergencyQueue     = new EmergencyQueueService();

        // ── 3. Launch GUI (Event Dispatch Thread) ──
        SwingUtilities.invokeLater(() -> {
            var frame = new MainFrame(
                    patientService, doctorService,
                    appointmentService, billingService, emergencyQueue
            );
            frame.setVisible(true);
        });
    }
}
