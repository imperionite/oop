package com.motorph.oop.app;

import javax.swing.SwingUtilities;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.UIManager;

/**
 * Entry point for the application.
 *
 */
public class Main {

    public static void main(String[] args) {

        // Set system look-and-feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Failed to set system look and feel: " + e.getMessage());
        }

        // Launch GUI in the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            JFrame placeholderFrame = new JFrame("MotorPH Employee & Payroll System");
            placeholderFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            placeholderFrame.setSize(400, 200);
            placeholderFrame.add(new JLabel("LoginFrame placeholder", JLabel.CENTER));
            placeholderFrame.setLocationRelativeTo(null); // Center on screen
            placeholderFrame.setVisible(true);

        });

        System.out.println(">>> MotorPH Employee & Payroll System Started Successfully.");
    }
}
