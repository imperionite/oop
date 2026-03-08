package com.motorph.oop.view;

import com.motorph.oop.controller.LeaveRequestController;
import com.motorph.oop.model.LeaveRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class LeaveApprovalPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LeaveRequestController controller;
    private final String currentUsername;
    private final String userRole;
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;

    public LeaveApprovalPanel(String username, String role, LeaveRequestController controller) {
        this.currentUsername = username;
        this.userRole = role;
        this.controller = controller;
        setupUI();
        loadLeaveRequests();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("Leave Request Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 73, 94));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.add(new JLabel("Filter by Status:"));
        statusFilter = new JComboBox<>(new String[] { "ALL", "PENDING", "APPROVED", "REJECTED" });
        statusFilter.setSelectedItem("PENDING");
        statusFilter.addActionListener(e -> loadLeaveRequests());
        filterPanel.add(statusFilter);
        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = { "ID", "Employee #", "Start Date", "End Date", "Days", "Reason", "Status",
                "Submitted" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        requestsTable = new JTable(tableModel);
        requestsTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        requestsTable.setRowHeight(25);
        requestsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        requestsTable.getTableHeader().setBackground(new Color(46, 204, 113));
        requestsTable.getTableHeader().setForeground(Color.WHITE);

        // Column widths
        requestsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        requestsTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        requestsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        requestsTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        requestsTable.getColumnModel().getColumn(4).setPreferredWidth(50);
        requestsTable.getColumnModel().getColumn(5).setPreferredWidth(200);
        requestsTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        requestsTable.getColumnModel().getColumn(7).setPreferredWidth(120);

        add(new JScrollPane(requestsTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        if ("HR".equalsIgnoreCase(userRole)) {
            JButton approveButton = new JButton("✅ Approve Selected");
            styleButton(approveButton, new Color(46, 204, 113));
            approveButton.addActionListener(e -> approveSelected());
            buttonPanel.add(approveButton);

            JButton rejectButton = new JButton("❌ Reject Selected");
            styleButton(rejectButton, new Color(231, 76, 60));
            rejectButton.addActionListener(e -> rejectSelected());
            buttonPanel.add(rejectButton);
        }

        JButton refreshButton = new JButton("🔄 Refresh");
        styleButton(refreshButton, new Color(52, 152, 219));
        refreshButton.addActionListener(e -> loadLeaveRequests());
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 35));
    }

    private void loadLeaveRequests() {
        tableModel.setRowCount(0);
        String selectedStatus = (String) statusFilter.getSelectedItem();
        List<LeaveRequest> requests;

        if ("ALL".equals(selectedStatus)) {
            requests = controller.getAllLeaves();
        } else {
            requests = controller.getPendingLeaves();
        }

        for (LeaveRequest leave : requests) {
            tableModel.addRow(new Object[] {
                    leave.getId(),
                    leave.getEmployeeNumber(),
                    leave.getStartDate().format(DATE_FORMAT),
                    leave.getEndDate().format(DATE_FORMAT),
                    controller.calculateDays(leave.getStartDate(), leave.getEndDate()),
                    leave.getReason(),
                    leave.getStatus(),
                    leave.getSubmittedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            });
        }
    }

    private void approveSelected() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a leave request.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int leaveId = (int) tableModel.getValueAt(selectedRow, 0);
        String employeeNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);

        if (!"PENDING".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "Already " + currentStatus + ".", "Already Processed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Approve leave for #" + employeeNumber + "?",
                "Confirm Approval", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controller.approveLeave(leaveId, currentUsername);
            JOptionPane.showMessageDialog(this, "Leave approved!", "Approved", JOptionPane.INFORMATION_MESSAGE);
            loadLeaveRequests();
        }
    }

    private void rejectSelected() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a leave request.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int leaveId = (int) tableModel.getValueAt(selectedRow, 0);
        String employeeNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);

        if (!"PENDING".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "Already " + currentStatus + ".", "Already Processed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Reject leave for #" + employeeNumber + "?",
                "Confirm Rejection", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controller.rejectLeave(leaveId, currentUsername);
            JOptionPane.showMessageDialog(this, "Leave rejected.", "Rejected", JOptionPane.INFORMATION_MESSAGE);
            loadLeaveRequests();
        }
    }

    public void refresh() {
        loadLeaveRequests();
    }
}
