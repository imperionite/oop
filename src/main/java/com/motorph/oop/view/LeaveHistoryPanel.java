package com.motorph.oop.view;

import com.motorph.oop.controller.LeaveRequestController;
import com.motorph.oop.model.LeaveRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LeaveHistoryPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LeaveRequestController controller;
    private final String employeeNumber;
    private JTable historyTable;
    private DefaultTableModel tableModel;

    // ✅ FIXED: Only controller constructor
    public LeaveHistoryPanel(String employeeNumber, LeaveRequestController controller) {
        this.employeeNumber = employeeNumber;
        this.controller = controller;
        setupUI();
        loadLeaveHistory();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("My Leave Request History");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 73, 94));
        add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = { "ID", "Start Date", "End Date", "Days", "Reason", "Status", "Submitted", "Reviewed By" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        historyTable.setRowHeight(25);
        historyTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        historyTable.getTableHeader().setBackground(new Color(52, 152, 219));
        historyTable.getTableHeader().setForeground(Color.WHITE);

        // Column widths
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        historyTable.getColumnModel().getColumn(7).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton refreshButton = new JButton("🔄 Refresh");
        styleButton(refreshButton);
        refreshButton.addActionListener(e -> loadLeaveHistory());
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    // ✅ FIXED: Use getEmployeeLeaves() instead of getLeaveHistory()
    private void loadLeaveHistory() {
        tableModel.setRowCount(0);

        try {
            // ✅ CORRECT METHOD: getEmployeeLeaves() exists in controller
            List<LeaveRequest> leaveHistory = controller.getEmployeeLeaves(employeeNumber);

            for (LeaveRequest leave : leaveHistory) {
                tableModel.addRow(new Object[] {
                    leave.getId(),
                    leave.getStartDate().format(DATE_FORMAT),
                    leave.getEndDate().format(DATE_FORMAT),
                    controller.calculateDays(leave.getStartDate(), leave.getEndDate()),
                    leave.getReason(),
                    getStatusDisplay(leave.getStatus()),
                    leave.getSubmittedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    leave.getReviewedBy() != null ? leave.getReviewedBy() : "-"
                });
            }

            // ✅ FIXED: Better empty state handling
            if (leaveHistory.isEmpty()) {
                tableModel.addRow(new Object[]{
                    "-", "No records", "found", "-", "Submit your", "first leave", "-", "-"
                });
            }
        } catch (Exception e) {
            // ✅ BETTER ERROR HANDLING: Show actual error for debugging
            tableModel.addRow(new Object[]{
                "ERROR", e.getClass().getSimpleName(), e.getMessage(), 
                "-", "Check console", "for details", "-", "-"
            });
            e.printStackTrace(); // Log full stack trace
            JOptionPane.showMessageDialog(this,
                "Error loading leave history:\n" + e.getMessage() + "\n\nCheck console for details.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getStatusDisplay(String status) {
        return switch (status.toUpperCase()) {
            case "PENDING" -> "⏳ PENDING";
            case "APPROVED" -> "✅ APPROVED";
            case "REJECTED" -> "❌ REJECTED";
            default -> status;
        };
    }

    public void refresh() {
        loadLeaveHistory();
    }
}
