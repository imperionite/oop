package com.motorph.oop.view;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveRequestService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Dialog for employees to submit leave requests.
 * Follows the same pattern as EmployeeFormDialog.
 */
public class LeaveRequestFormDialog extends JDialog {
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private LeaveRequestService leaveService;
    private String employeeNumber;
    private boolean submitted = false;
    
    private JTextField txtStartDate;
    private JTextField txtEndDate;
    private JTextArea txtReason;
    private JLabel lblDaysCount;
    
    public LeaveRequestFormDialog(Frame parent, String employeeNumber) {
        super(parent, "Submit Leave Request", true);
        this.employeeNumber = employeeNumber;
        this.leaveService = new LeaveRequestService();
        setupUI();
    }
    
    private void setupUI() {
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel container = new JPanel(new GridLayout(4, 2, 15, 15));
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        container.setBackground(Color.WHITE);
        
        // Start Date
        JLabel lblStart = new JLabel("Start Date (yyyy-MM-dd):");
        lblStart.setFont(new Font("SansSerif", Font.BOLD, 12));
        container.add(lblStart);
        
        txtStartDate = new JTextField();
        txtStartDate.setToolTipText("Example: 2026-03-15");
        txtStartDate.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateDaysCount();
            }
        });
        container.add(txtStartDate);
        
        // End Date
        JLabel lblEnd = new JLabel("End Date (yyyy-MM-dd):");
        lblEnd.setFont(new Font("SansSerif", Font.BOLD, 12));
        container.add(lblEnd);
        
        txtEndDate = new JTextField();
        txtEndDate.setToolTipText("Example: 2026-03-17");
        txtEndDate.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateDaysCount();
            }
        });
        container.add(txtEndDate);
        
        // Days Count (calculated)
        JLabel lblDays = new JLabel("Number of Days:");
        lblDays.setFont(new Font("SansSerif", Font.BOLD, 12));
        container.add(lblDays);
        
        lblDaysCount = new JLabel("0 days");
        lblDaysCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDaysCount.setForeground(new Color(52, 152, 219));
        container.add(lblDaysCount);
        
        // Reason
        JLabel lblReason = new JLabel("Reason:");
        lblReason.setFont(new Font("SansSerif", Font.BOLD, 12));
        container.add(lblReason);
        
        txtReason = new JTextArea(4, 20);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JScrollPane scrollPane = new JScrollPane(txtReason);
        container.add(scrollPane);
        
        // Footer buttons
        JPanel footer = new JPanel(new GridLayout(1, 2, 10, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        footer.setBackground(Color.WHITE);
        
        JButton btnCancel = new JButton("Cancel");
        styleButton(btnCancel, new Color(149, 165, 166));
        btnCancel.addActionListener(e -> dispose());
        
        JButton btnSubmit = new JButton("Submit Request");
        styleButton(btnSubmit, new Color(22, 160, 133));
        btnSubmit.addActionListener(e -> submitLeaveRequest());
        
        footer.add(btnCancel);
        footer.add(btnSubmit);
        
        add(container, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        
        setSize(500, 400);
        setLocationRelativeTo(getOwner());
    }
    
    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(0, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    private void updateDaysCount() {
        try {
            String startStr = txtStartDate.getText().trim();
            String endStr = txtEndDate.getText().trim();
            
            if (!startStr.isEmpty() && !endStr.isEmpty()) {
                LocalDate start = LocalDate.parse(startStr, DATE_FORMAT);
                LocalDate end = LocalDate.parse(endStr, DATE_FORMAT);
                
                long days = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1;
                lblDaysCount.setText(days + " day" + (days != 1 ? "s" : ""));
            }
        } catch (Exception e) {
            lblDaysCount.setText("Invalid dates");
        }
    }
    
    private void submitLeaveRequest() {
        try {
            // Validate inputs
            String startStr = txtStartDate.getText().trim();
            String endStr = txtEndDate.getText().trim();
            String reason = txtReason.getText().trim();
            
            if (startStr.isEmpty() || endStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter both start and end dates.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (reason.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please provide a reason for your leave request.",
                        "Missing Reason",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Parse dates
            LocalDate start = LocalDate.parse(startStr, DATE_FORMAT);
            LocalDate end = LocalDate.parse(endStr, DATE_FORMAT);
            
            // Create leave request
            LeaveRequest leave = new LeaveRequest(employeeNumber, start, end, reason);
            
            // Submit through service (includes validation)
            boolean success = leaveService.submitLeaveRequest(leave);
            
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Leave request submitted successfully!\nStatus: PENDING",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                submitted = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to submit leave request.\nCheck console for validation errors.",
                        "Submission Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format. Please use yyyy-MM-dd\nExample: 2026-03-15",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public boolean isSubmitted() {
        return submitted;
    }
}
