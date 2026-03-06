package com.motorph.oop.view;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveRequestService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.time.format.DateTimeFormatter;

/**
 * Panel for HR/Admin to view all leave requests and approve/reject them.
 * Enforces role-based access control.
 */
public class LeaveApprovalPanel extends JPanel {
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private LeaveRequestService leaveService;
    private String currentUsername;
    private String userRole;
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    
    public LeaveApprovalPanel(String username, String role) {
        this.currentUsername = username;
        this.userRole = role;
        this.leaveService = new LeaveRequestService();
        setupUI();
        loadLeaveRequests();
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        // Top panel with title and filter
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Leave Request Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 73, 94));
        topPanel.add(titleLabel, BorderLayout.WEST);
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.add(new JLabel("Filter by Status:"));
        
        String[] statuses = {"ALL", "PENDING", "APPROVED", "REJECTED"};
        statusFilter = new JComboBox<>(statuses);
        statusFilter.setSelectedItem("PENDING"); // Default to pending
        statusFilter.addActionListener(e -> loadLeaveRequests());
        filterPanel.add(statusFilter);
        
        topPanel.add(filterPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        
        // Table
        String[] columnNames = {"ID", "Employee #", "Start Date", "End Date", "Days", "Reason", "Status", "Submitted"};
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
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths
        requestsTable.getColumnModel().getColumn(0).setPreferredWidth(40);  // ID
        requestsTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Employee #
        requestsTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Start Date
        requestsTable.getColumnModel().getColumn(3).setPreferredWidth(100); // End Date
        requestsTable.getColumnModel().getColumn(4).setPreferredWidth(50);  // Days
        requestsTable.getColumnModel().getColumn(5).setPreferredWidth(200); // Reason
        requestsTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // Status
        requestsTable.getColumnModel().getColumn(7).setPreferredWidth(120); // Submitted
        
        JScrollPane scrollPane = new JScrollPane(requestsTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        // Only HR can approve/reject (not regular Admin)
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
            requests = leaveService.getAllLeaves();
        } else {
            requests = leaveService.getPendingLeaves();
            // Filter by selected status
            if (!"PENDING".equals(selectedStatus)) {
                requests = leaveService.getAllLeaves().stream()
                    .filter(leave -> leave.getStatus().equalsIgnoreCase(selectedStatus))
                    .toList();
            }
        }
        
        for (LeaveRequest leave : requests) {
            Object[] row = new Object[8];
            row[0] = leave.getId();
            row[1] = leave.getEmployeeNumber();
            row[2] = leave.getStartDate().format(DATE_FORMAT);
            row[3] = leave.getEndDate().format(DATE_FORMAT);
            row[4] = leave.getDaysCount();
            row[5] = leave.getReason();
            row[6] = leave.getStatus();
            row[7] = leave.getSubmittedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            
            tableModel.addRow(row);
        }
        
        if (requests.isEmpty()) {
            String message = "ALL".equals(selectedStatus) ? 
                "No leave requests found." : 
                "No " + selectedStatus + " requests found.";
            JOptionPane.showMessageDialog(this, message, "No Records", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void approveSelected() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a leave request to approve.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int leaveId = (int) tableModel.getValueAt(selectedRow, 0);
        String employeeNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);
        
        // Check if already processed
        if (!"PENDING".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                "This request has already been " + currentStatus + ".",
                "Already Processed",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Confirm approval
        int confirm = JOptionPane.showConfirmDialog(this,
            "Approve leave request for Employee #" + employeeNumber + "?",
            "Confirm Approval",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            leaveService.approveLeave(leaveId, currentUsername);
            JOptionPane.showMessageDialog(this,
                "Leave request approved successfully!",
                "Approved",
                JOptionPane.INFORMATION_MESSAGE);
            loadLeaveRequests(); // Refresh table
        }
    }
    
    private void rejectSelected() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a leave request to reject.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int leaveId = (int) tableModel.getValueAt(selectedRow, 0);
        String employeeNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);
        
        // Check if already processed
        if (!"PENDING".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                "This request has already been " + currentStatus + ".",
                "Already Processed",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Confirm rejection
        int confirm = JOptionPane.showConfirmDialog(this,
            "Reject leave request for Employee #" + employeeNumber + "?",
            "Confirm Rejection",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            leaveService.rejectLeave(leaveId, currentUsername);
            JOptionPane.showMessageDialog(this,
                "Leave request rejected.",
                "Rejected",
                JOptionPane.INFORMATION_MESSAGE);
            loadLeaveRequests(); // Refresh table
        }
    }
    
    public void refresh() {
        loadLeaveRequests();
    }
}
