package com.motorph.oop.app;

import com.motorph.oop.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the application.
 * Sets system UI and launches LoginFrame.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true); // Show login window
        });

        System.out.println(">>> MotorPH Employee & Payroll System Started Successfully.");
    }
}
