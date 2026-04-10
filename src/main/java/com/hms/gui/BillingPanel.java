package com.hms.gui;

import com.hms.model.Appointment;
import com.hms.model.Billable;
import com.hms.service.AppointmentService;
import com.hms.service.BillingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import static com.hms.gui.StyledComponents.*;

/**
 * Billing panel — redesigned with invoice preview.
 */
public class BillingPanel extends JPanel {

    private final BillingService billingService;
    private final AppointmentService appointmentService;
    private final DefaultTableModel tableModel;
    private final JTable billTable;
    private final JTextArea invoiceArea;

    private JComboBox<String> appointmentCombo;

    public BillingPanel(BillingService billingService, AppointmentService appointmentService) {
        this.billingService = billingService;
        this.appointmentService = appointmentService;

        String[] cols = {"Bill ID", "Patient", "Total (Rs.)", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        billTable = styledTable(tableModel);

        invoiceArea = new JTextArea();
        invoiceArea.setFont(FONT_MONO);
        invoiceArea.setForeground(ACCENT);
        invoiceArea.setBackground(BG_CARD);
        invoiceArea.setEditable(false);
        invoiceArea.setBorder(new EmptyBorder(20, 20, 20, 20));
        invoiceArea.setText("  Select a bill to preview invoice...");

        setOpaque(false);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        add(sectionTitle("Billing System"), BorderLayout.NORTH);

        // ── Form ──
        var genCard = card();
        genCard.setLayout(new BoxLayout(genCard, BoxLayout.Y_AXIS));

        appointmentCombo = comboBox(new String[]{});
        var itemTypeCombo = comboBox(new String[]{"Lab Test", "Medication", "Room Charge"});
        var itemNameField = textField("Item Name");
        var itemCostField = textField("Unit Cost (Rs.)");
        var itemQtyField = textField("1");

        genCard.add(formRow("Appointment", appointmentCombo));
        genCard.add(Box.createVerticalStrut(10));
        genCard.add(formRow("Item Type", itemTypeCombo));
        genCard.add(Box.createVerticalStrut(10));
        genCard.add(formRow("Item Name", itemNameField));
        genCard.add(Box.createVerticalStrut(10));
        genCard.add(formRow("Unit Cost", itemCostField));
        genCard.add(Box.createVerticalStrut(10));
        genCard.add(formRow("Quantity", itemQtyField));
        genCard.add(Box.createVerticalStrut(20));

        var genBtn = accentButton("Generate Bill");
        var addItemBtn = ghostButton("+ Add Item");
        var payBtn = ghostButton("Mark Paid");
        var refreshBtn = ghostButton("Refresh");

        genBtn.addActionListener(e -> generateBill());
        addItemBtn.addActionListener(e -> {
            int row = billTable.getSelectedRow();
            if (row < 0) { showError(this, "Select a bill first"); return; }
            String billId = (String) tableModel.getValueAt(row, 0);
            String type = (String) itemTypeCombo.getSelectedItem();
            String name = getVal(itemNameField, "Item Name");
            String costStr = getVal(itemCostField, "Unit Cost (Rs.)");
            String qtyStr = itemQtyField.getText().trim();
            if (name.isBlank()) { showError(this, "Fill in item name"); return; }
            try {
                double unitCost = costStr.isBlank() ? 0 : Double.parseDouble(costStr);
                int qty = qtyStr.isBlank() || qtyStr.equals("1") ? 1 : Integer.parseInt(qtyStr);
                Billable item = switch (type) {
                    case "Lab Test"    -> new Billable.LabTest(
                            qty > 1 ? name + " (x" + qty + ")" : name, unitCost * qty);
                    case "Medication"  -> new Billable.Medication(name, qty, unitCost);
                    case "Room Charge" -> new Billable.RoomCharge(name, qty, unitCost);
                    default            -> new Billable.LabTest(name, unitCost * qty);
                };
                billingService.addItemToBill(billId, item);
                refreshTable(); showInvoice(billId);
            } catch (NumberFormatException ex) { showError(this, "Cost and Quantity must be valid numbers"); }
        });

        payBtn.addActionListener(e -> {
            int row = billTable.getSelectedRow();
            if (row < 0) { showError(this, "Select a bill"); return; }
            String billId = (String) tableModel.getValueAt(row, 0);
            billingService.markPaid(billId);
            refreshTable(); showInvoice(billId);
            showSuccess(this, "Bill " + billId + " marked as PAID");
        });

        var removeItemBtn = dangerButton("- Remove Item");
        removeItemBtn.addActionListener(e -> {
            int row = billTable.getSelectedRow();
            if (row < 0) { showError(this, "Select a bill first"); return; }
            String billId = (String) tableModel.getValueAt(row, 0);
            var bill = billingService.findById(billId).orElse(null);
            if (bill == null) return;
            if (bill.getItemCount() == 0) { showError(this, "This bill has no items to remove"); return; }

            // Show item list to user
            var items = bill.getLineItems();
            var options = new String[items.size()];
            for (int i = 0; i < items.size(); i++) {
                options[i] = (i + 1) + ". " + items.get(i).description() + "  —  Rs." + String.format("%.2f", items.get(i).cost());
            }
            String selected = (String) JOptionPane.showInputDialog(this,
                    "Select item to remove:", "Remove Item",
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (selected != null) {
                int idx = Integer.parseInt(selected.split("\\.")[0]) - 1;
                billingService.removeItemFromBill(billId, idx);
                refreshTable(); showInvoice(billId);
                showSuccess(this, "Item removed from bill " + billId);
            }
        });

        refreshBtn.addActionListener(e -> refreshAppointmentCombo());

        var btnRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow1.setOpaque(false);
        btnRow1.add(genBtn); btnRow1.add(addItemBtn); btnRow1.add(removeItemBtn);

        var btnRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow2.setOpaque(false);
        btnRow2.add(payBtn); btnRow2.add(refreshBtn);

        var btnContainer = new JPanel();
        btnContainer.setOpaque(false);
        btnContainer.setLayout(new BoxLayout(btnContainer, BoxLayout.Y_AXIS));
        btnContainer.add(btnRow1);
        btnContainer.add(Box.createVerticalStrut(8));
        btnContainer.add(btnRow2);
        genCard.add(btnContainer);

        billTable.getSelectionModel().addListSelectionListener(e -> {
            int row = billTable.getSelectedRow();
            if (row >= 0) showInvoice((String) tableModel.getValueAt(row, 0));
        });

        var leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setOpaque(false);
        leftPanel.add(genCard, BorderLayout.NORTH);
        leftPanel.add(tableScrollPane(billTable), BorderLayout.CENTER);

        // Invoice preview
        var invoiceScroll = new JScrollPane(invoiceArea);
        invoiceScroll.setBackground(BG_CARD);
        invoiceScroll.getViewport().setBackground(BG_CARD);
        invoiceScroll.setBorder(new RoundedBorder(12, BORDER, 0));

        var invoiceLabel = label("Invoice Preview");
        invoiceLabel.setFont(FONT_HEADER);
        invoiceLabel.setForeground(TEXT_SECONDARY);
        invoiceLabel.setBorder(new EmptyBorder(0, 4, 8, 0));

        var rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(invoiceLabel, BorderLayout.NORTH);
        rightPanel.add(invoiceScroll, BorderLayout.CENTER);

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(480); split.setOpaque(false); split.setBorder(null); split.setDividerSize(8);
        add(split, BorderLayout.CENTER);

        refreshAppointmentCombo(); refreshTable();
    }

    private void generateBill() {
        String sel = (String) appointmentCombo.getSelectedItem();
        if (sel == null) { showError(this, "No completed appointments."); return; }
        String aptId = sel.split(" - ")[0];
        var apt = appointmentService.findById(aptId).orElse(null);
        if (apt == null) { showError(this, "Appointment not found"); return; }
        var bill = billingService.createBill(apt);
        refreshTable(); showInvoice(bill.getId());
        showSuccess(this, "Bill generated: " + bill.getId());
    }

    private void showInvoice(String billId) {
        billingService.findById(billId).ifPresent(bill -> invoiceArea.setText(bill.getItemizedBreakdown()));
    }

    public void refreshAppointmentCombo() {
        appointmentCombo.removeAllItems();
        for (var a : appointmentService.getAll()) {
            if (a.getStatus() == Appointment.Status.COMPLETED) {
                appointmentCombo.addItem(a.getId() + " - " + a.getPatient().getName() + " > Dr. " + a.getDoctor().getName());
            }
        }
    }

    private String getVal(JTextField f, String placeholder) {
        String v = f.getText().trim(); return v.equals(placeholder) ? "" : v;
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (var b : billingService.getAll()) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getPatient().getName(),
                    "Rs.%.2f".formatted(b.getTotal()),
                    b.isPaid() ? "PAID" : "UNPAID"
            });
        }
    }
}
