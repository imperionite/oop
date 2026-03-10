package com.motorph.oop.view;

import com.motorph.oop.controller.LeaveRequestController;

import javax.swing.*;
import java.awt.*;

public class LeaveManagementFrame extends JFrame {
    
    public LeaveManagementFrame(String username, String role) {
        LeaveRequestController controller = new LeaveRequestController();
        setupUI(username, role, controller);
    }
    
    private void setupUI(String username, String role, LeaveRequestController controller) {
        setTitle("Leave Request Management - " + role);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        LeaveApprovalPanel approvalPanel = controller.createLeaveApprovalPanel(username, role);
        add(approvalPanel, BorderLayout.CENTER);
        
        JLabel infoLabel = new JLabel("  Logged in as: " + username + " (" + role + ")");
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        infoLabel.setForeground(Color.GRAY);
        add(infoLabel, BorderLayout.SOUTH);
    }
}
