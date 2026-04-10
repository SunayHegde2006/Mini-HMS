package com.hms.gui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Premium design system for the HMS dark medical command center.
 *
 * Aesthetic: Clinical-luxury — deep dark backgrounds, cyan/teal medical accents,
 * frosted glass cards, gradient headers, and glowing interactive elements.
 */
public final class StyledComponents {

    // ───────────────── Color Palette: "Medical Command" ─────────────────

    // Backgrounds — layered depth
    public static final Color BG_DEEP      = new Color(12, 14, 20);      // Deepest background
    public static final Color BG_PRIMARY   = new Color(16, 18, 27);      // Main background
    public static final Color BG_CARD      = new Color(22, 25, 38);      // Card/panel surfaces
    public static final Color BG_ELEVATED  = new Color(30, 34, 50);      // Elevated elements (inputs)
    public static final Color BG_HOVER     = new Color(38, 42, 62);      // Hover/selection states

    // Accent: Medical Teal/Cyan
    public static final Color ACCENT       = new Color(0, 210, 190);     // Primary teal
    public static final Color ACCENT_GLOW  = new Color(0, 210, 190, 60); // Subtle glow
    public static final Color ACCENT_DIM   = new Color(0, 150, 136);     // Muted teal
    public static final Color ACCENT_BG    = new Color(0, 210, 190, 15); // Very subtle teal tint

    // Status colors
    public static final Color SUCCESS      = new Color(16, 185, 129);    // Emerald green
    public static final Color DANGER       = new Color(244, 63, 94);     // Rose red
    public static final Color WARNING      = new Color(245, 158, 11);    // Amber
    public static final Color INFO         = new Color(59, 130, 246);    // Blue

    // Text hierarchy
    public static final Color TEXT_PRIMARY  = new Color(237, 242, 247);  // Bright white
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // Muted gray
    public static final Color TEXT_TERTIARY = new Color(100, 116, 139);  // Very muted
    public static final Color TEXT_ACCENT   = ACCENT;                    // Teal highlight text

    // Borders & dividers
    public static final Color BORDER       = new Color(40, 45, 65);      // Subtle border
    public static final Color BORDER_FOCUS = ACCENT;                     // Active border

    // ───────────────── Typography ─────────────────

    public static final Font FONT_DISPLAY = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADER  = new Font("Segoe UI Semibold", Font.BOLD, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON  = new Font("Segoe UI Semibold", Font.BOLD, 12);

    private StyledComponents() {}

    // ───────────────── Rounded Border ─────────────────

    /**
     * Custom border with rounded corners and optional glow color.
     */
    public static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        private final int padding;

        public RoundedBorder(int radius, Color color, int padding) {
            this.radius = radius;
            this.color = color;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(padding, padding, padding, padding);
        }
    }

    // ───────────────── Gradient Panel ─────────────────

    /**
     * Panel with a gradient background (top-to-bottom).
     */
    public static class GradientPanel extends JPanel {
        private final Color topColor;
        private final Color bottomColor;

        public GradientPanel(Color topColor, Color bottomColor) {
            this.topColor = topColor;
            this.bottomColor = bottomColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            var gp = new GradientPaint(0, 0, topColor, 0, getHeight(), bottomColor);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ───────────────── Factory Methods ─────────────────

    /** Creates a premium accent button with glow hover effect */
    public static JButton accentButton(String text) {
        var btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(BG_DEEP);
        btn.setBackground(ACCENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 34));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(0, 235, 215));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(ACCENT);
            }
        });
        return btn;
    }

    /** Creates a danger button (rose-red, rounded) */
    public static JButton dangerButton(String text) {
        var btn = accentButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(DANGER.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(DANGER);
            }
        });
        return btn;
    }

    /** Creates a subtle ghost button (outline only) */
    public static JButton ghostButton(String text) {
        var btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(BG_CARD);
        btn.setFocusPainted(false);
        btn.setBorder(new RoundedBorder(10, BORDER, 8));
        btn.setContentAreaFilled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 34));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(BG_ELEVATED);
                btn.setForeground(TEXT_PRIMARY);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(BG_CARD);
                btn.setForeground(TEXT_SECONDARY);
            }
        });
        return btn;
    }

    /** Creates a styled text field with dark background and cyan focus border */
    public static JTextField textField(String placeholder) {
        var field = new JTextField(20);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_ELEVATED);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, BORDER, 0),
                new EmptyBorder(8, 12, 8, 12)
        ));

        // Placeholder
        field.setText(placeholder);
        field.setForeground(TEXT_TERTIARY);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, ACCENT, 0),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_TERTIARY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, BORDER, 0),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
        return field;
    }

    /** Creates a styled combo box */
    public static <T> JComboBox<T> comboBox(T[] items) {
        var combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(BG_ELEVATED);
        combo.setBorder(new RoundedBorder(8, BORDER, 4));
        return combo;
    }

    /** Label with primary text */
    public static JLabel label(String text) {
        var lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    /** Section title with accent line */
    public static JPanel sectionTitle(String text) {
        var panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 16, 0));

        var lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(TEXT_PRIMARY);

        // Accent underline
        var line = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                var gp = new GradientPaint(0, 0, ACCENT, getWidth(), 0, new Color(0, 210, 190, 0));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        line.setPreferredSize(new Dimension(0, 3));
        line.setOpaque(false);

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(line, BorderLayout.SOUTH);
        return panel;
    }

    /** Frosted glass card panel with rounded border */
    public static JPanel card() {
        var panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        return panel;
    }

    /** Stat card — used on the dashboard */
    public static JPanel statCard(String title, String value, Color accentColor) {
        var panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Card background
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Top accent bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);

                // Border
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 20, 16, 20));
        panel.setPreferredSize(new Dimension(200, 100));

        var titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SMALL);
        titleLbl.setForeground(TEXT_TERTIARY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        var valueLbl = new JLabel(value);
        valueLbl.setFont(FONT_DISPLAY);
        valueLbl.setForeground(accentColor);
        valueLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titleLbl);
        panel.add(Box.createVerticalStrut(8));
        panel.add(valueLbl);
        return panel;
    }

    /** Creates form row: label + component with consistent layout */
    public static JPanel formRow(String labelText, JComponent component) {
        var row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        var lbl = label(labelText);
        lbl.setPreferredSize(new Dimension(110, 34));
        row.add(lbl, BorderLayout.WEST);
        row.add(component, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return row;
    }

    /** Styled dark-themed JTable */
    public static JTable styledTable(DefaultTableModel model) {
        var table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_CARD);
        table.setGridColor(new Color(40, 45, 65, 80));
        table.setRowHeight(36);
        table.setSelectionBackground(new Color(0, 210, 190, 30));
        table.setSelectionForeground(ACCENT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_ELEVATED);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_DIM));

        // Center-align
        var renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        renderer.setBackground(BG_CARD);
        renderer.setForeground(TEXT_PRIMARY);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        return table;
    }

    /** Dark themed scroll pane */
    public static JScrollPane tableScrollPane(JTable table) {
        var scroll = new JScrollPane(table);
        scroll.setBackground(BG_CARD);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(new RoundedBorder(12, BORDER, 0));
        return scroll;
    }

    // ── Dialogs ──

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
