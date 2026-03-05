package com.motorph.oop.view;

import javax.swing.*;
import java.awt.*;

/**
 * Dedicated frame for HR/Admin to manage leave requests.
 * Opens as a separate window with the LeaveApprovalPanel.
 */
public class LeaveManagementFrame extends JFrame {
    
    private String currentUsername;
    private String userRole;
    
    public LeaveManagementFrame(String username, String role) {
        this.currentUsername = username;
        this.userRole = role;
        setupUI();
    }
    
    private void setupUI() {
        setTitle("Leave Request Management - " + userRole);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Don't exit app, just close this window
        
        // Add the approval panel
        LeaveApprovalPanel approvalPanel = new LeaveApprovalPanel(currentUsername, userRole);
        add(approvalPanel, BorderLayout.CENTER);
        
        // Info label at bottom
        JLabel infoLabel = new JLabel("  Logged in as: " + currentUsername + " (" + userRole + ")");
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        infoLabel.setForeground(Color.GRAY);
        add(infoLabel, BorderLayout.SOUTH);
    }
}
