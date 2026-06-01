package com.motorph.oop.view;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Central entry point for JasperReports-based exports.
 *
 * TODO: Wire buttons to controller/service export methods once each report
 * service is implemented.
 */
public class ReportCenterFrame extends JFrame {

    public ReportCenterFrame() {
        setTitle("MotorPH Report Center");
        setSize(700, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(new JLabel("MotorPH JasperReports Export Center", JLabel.CENTER), BorderLayout.NORTH);
        add(createReportButtons(), BorderLayout.CENTER);
    }

    private JPanel createReportButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));

        panel.add(new JButton("Employee Directory"));
        panel.add(new JButton("Attendance Summary"));
        panel.add(new JButton("Leave Summary"));
        panel.add(new JButton("Payroll Summary"));
        panel.add(new JButton("Payslip"));

        return panel;
    }
}
