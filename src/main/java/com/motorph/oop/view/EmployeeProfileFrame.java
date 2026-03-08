package com.motorph.oop.view;

import javax.swing.*;
import java.awt.*;

public class EmployeeProfileFrame extends JFrame {
    public EmployeeProfileFrame(String employeeId) {
        setTitle("Employee Profile - " + employeeId);
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel label = new JLabel("Employee Profile View for: " + employeeId);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));

        add(label);
    }
}
