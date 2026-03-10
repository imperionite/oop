package com.motorph.oop.view;

import javax.swing.*;
import java.awt.*;

public class EmployeeManagementFrame extends JFrame {
    public EmployeeManagementFrame(String loggedInId) {
        setTitle("Employee Management - ADMIN/HR");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel label = new JLabel("<html><h2>👥 Employee Management</h2><br/>"
                + "<p>Full CRUD operations for employees<br/>"
                + "• Add/Edit/Delete Employees<br/>"
                + "• Manage Positions & Salaries</p></html>");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setBorder(BorderFactory.createEmptyBorder(50, 20, 50, 20));

        add(label);
    }
}
