package com.motorph.oop.view;

import javax.swing.*;
import java.awt.*;

/**
 * Central report launcher.
 *
 * Task 2:
 * Uses one consistent export dialog.
 * No DAO access from UI.
 * Ready for Jasper integration.
 */
public class ReportCenterFrame extends JFrame {

    private JButton btnEmployeeDirectory;
    private JButton btnAttendanceSummary;
    private JButton btnLeaveSummary;
    private JButton btnPayrollSummary;
    private JButton btnPayslip;

    public ReportCenterFrame() {
        initializeUI();
        setupListeners();
    }

    private void initializeUI() {

        setTitle("MotorPH Report Center");
        setSize(700, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JLabel titleLabel = new JLabel(
                "MotorPH JasperReports Export Center",
                SwingConstants.CENTER);

        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10));

        add(titleLabel, BorderLayout.NORTH);
        add(createButtonsPanel(), BorderLayout.CENTER);
    }

    private JPanel createButtonsPanel() {

        JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 25, 25));

        btnEmployeeDirectory = new JButton("Employee Directory");

        btnAttendanceSummary = new JButton("Attendance Summary");

        btnLeaveSummary = new JButton("Leave Summary");

        btnPayrollSummary = new JButton("Payroll Summary");

        btnPayslip = new JButton("Payslip");

        styleButton(btnEmployeeDirectory);
        styleButton(btnAttendanceSummary);
        styleButton(btnLeaveSummary);
        styleButton(btnPayrollSummary);
        styleButton(btnPayslip);

        panel.add(btnEmployeeDirectory);
        panel.add(btnAttendanceSummary);
        panel.add(btnLeaveSummary);
        panel.add(btnPayrollSummary);
        panel.add(btnPayslip);

        return panel;
    }

    private void setupListeners() {

        btnEmployeeDirectory.addActionListener(e -> openExportDialog(
                "Employee Directory",
                false,
                false));

        btnAttendanceSummary.addActionListener(e -> openExportDialog(
                "Attendance Summary",
                true,
                false));

        btnLeaveSummary.addActionListener(e -> openExportDialog(
                "Leave Summary",
                true,
                false));

        btnPayrollSummary.addActionListener(e -> openExportDialog(
                "Payroll Summary",
                true,
                false));

        btnPayslip.addActionListener(e -> openExportDialog(
                "Payslip",
                true,
                true));
    }

    /**
     * Task 2 placeholder workflow.
     *
     * Task 3 will connect these to
     * controller/service export methods.
     */
    private void openExportDialog(
            String reportName,
            boolean requiresPeriod,
            boolean requiresEmployee) {

        ReportExportDialog dialog = new ReportExportDialog(
                this,
                reportName,
                requiresPeriod,
                requiresEmployee);

        dialog.setVisible(true);

        if (dialog.isApproved()) {

            JOptionPane.showMessageDialog(
                    this,
                    reportName +
                            " export initialized.\n\n" +
                            "Start Period: " +
                            dialog.getStartPeriod() +
                            "\nEnd Period: " +
                            dialog.getEndPeriod() +
                            "\nEmployee #: " +
                            dialog.getEmployeeNumber() +
                            "\nOutput: " +
                            dialog.getOutputFile(),
                    "Export Ready",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void styleButton(JButton button) {

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        button.setFocusPainted(false);
    }
}
