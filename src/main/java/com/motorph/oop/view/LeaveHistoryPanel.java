package com.motorph.oop.view;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveRequestService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.time.format.DateTimeFormatter;

/**
 * Panel for employees to view their own leave request history.
 * Shows all submitted requests with their current status.
 */
public class LeaveHistoryPanel extends JPanel {
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private LeaveRequestService leaveService;
    private String employeeNumber;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    
    public LeaveHistoryPanel(String employeeNumber) {
        this.employeeNumber = employeeNumber;
        this.leaveService = new LeaveRequestService();
        setupUI();
        loadLeaveHistory();
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        // Title
        JLabel titleLabel = new JLabel("My Leave Request History");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(new Color(52, 73, 94));
        add(titleLabel, BorderLayout.NORTH);
        
        // Table
        String[] columnNames = {"ID", "Start Date", "End Date", "Days", "Reason", "Status", "Submitted", "Reviewed By"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only table
            }
        };
        
        historyTable = new JTable(tableModel);
        historyTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        historyTable.setRowHeight(25);
        historyTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        historyTable.getTableHeader().setBackground(new Color(52, 152, 219));
        historyTable.getTableHeader().setForeground(Color.WHITE);
        
        // Set column widths
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(40);  // ID
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Start Date
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(100); // End Date
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(50);  // Days
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(200); // Reason
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Status
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(120); // Submitted
        historyTable.getColumnModel().getColumn(7).setPreferredWidth(100); // Reviewed By
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Refresh button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> loadLeaveHistory());
        
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadLeaveHistory() {
        // Clear existing rows
        tableModel.setRowCount(0);
        
        // Get leave history for this employee
        List<LeaveRequest> leaveHistory = leaveService.getEmployeeLeaves(employeeNumber);
        
        // Populate table
        for (LeaveRequest leave : leaveHistory) {
            Object[] row = new Object[8];
            row[0] = leave.getId();
            row[1] = leave.getStartDate().format(DATE_FORMAT);
            row[2] = leave.getEndDate().format(DATE_FORMAT);
            row[3] = leave.getDaysCount();
            row[4] = leave.getReason();
            row[5] = getStatusDisplay(leave.getStatus());
            row[6] = leave.getSubmittedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            row[7] = leave.getReviewedBy() != null ? leave.getReviewedBy() : "-";
            
            tableModel.addRow(row);
        }
        
        // Show message if no records
        if (leaveHistory.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No leave requests found.\nSubmit your first leave request to see it here!",
                "No Records",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private String getStatusDisplay(String status) {
        // Add visual indicators for status
        switch (status.toUpperCase()) {
            case "PENDING":
                return "⏳ PENDING";
            case "APPROVED":
                return "✅ APPROVED";
            case "REJECTED":
                return "❌ REJECTED";
            default:
                return status;
        }
    }
    
    public void refresh() {
        loadLeaveHistory();
    }
}
