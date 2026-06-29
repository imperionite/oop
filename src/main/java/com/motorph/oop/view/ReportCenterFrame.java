package com.motorph.oop.view;

import com.motorph.oop.controller.AttendanceController;
import com.motorph.oop.controller.EmployeeController;
import com.motorph.oop.controller.LeaveRequestController;
import com.motorph.oop.controller.PayrollController;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Central report launcher.
 */
public class ReportCenterFrame extends JFrame {

    private JButton btnEmployeeDirectory;
    private JButton btnAttendanceSummary;
    private JButton btnLeaveSummary;
    private JButton btnPayrollSummary;
    private JButton btnDepartmentPayroll;
    private JButton btnPayslip;

    private final EmployeeController employeeController = new EmployeeController();
    private final AttendanceController attendanceController = new AttendanceController();
    private final LeaveRequestController leaveController = new LeaveRequestController();
    private final PayrollController payrollController = new PayrollController();

    public ReportCenterFrame() {
        initializeUI();
        setupListeners();
    }

    private void initializeUI() {
        setTitle("MotorPH Report Center");
        setSize(760, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JLabel titleLabel = new JLabel("MotorPH JasperReports Export Center", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        add(titleLabel, BorderLayout.NORTH);
        add(createButtonsPanel(), BorderLayout.CENTER);
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));

        btnEmployeeDirectory = new JButton("Employee Directory");
        btnAttendanceSummary = new JButton("Attendance Summary");
        btnLeaveSummary = new JButton("Leave Summary");
        btnPayrollSummary = new JButton("Payroll Summary");
        btnDepartmentPayroll = new JButton("Department Payroll");
        btnPayslip = new JButton("Payslip");

        styleButton(btnEmployeeDirectory);
        styleButton(btnAttendanceSummary);
        styleButton(btnLeaveSummary);
        styleButton(btnPayrollSummary);
        styleButton(btnDepartmentPayroll);
        styleButton(btnPayslip);

        panel.add(btnEmployeeDirectory);
        panel.add(btnAttendanceSummary);
        panel.add(btnLeaveSummary);
        panel.add(btnPayrollSummary);
        panel.add(btnDepartmentPayroll);
        panel.add(btnPayslip);

        return panel;
    }

    private void setupListeners() {
        btnEmployeeDirectory.addActionListener(e -> openExportDialog("Employee Directory", false, false));
        btnAttendanceSummary.addActionListener(e -> openExportDialog("Attendance Summary", true, false));
        btnLeaveSummary.addActionListener(e -> openExportDialog("Leave Summary", true, false));
        btnPayrollSummary.addActionListener(e -> openExportDialog("Payroll Summary", true, false));
        btnDepartmentPayroll.addActionListener(e -> openExportDialog("Department Payroll", true, false));
        btnPayslip.addActionListener(e -> openExportDialog("Payslip", true, true));
    }

    private void openExportDialog(String reportName, boolean requiresPeriod, boolean requiresEmployee) {
        ReportExportDialog dialog = new ReportExportDialog(this, reportName, requiresPeriod, requiresEmployee);
        dialog.setVisible(true);

        if (dialog.isApproved()) {
            exportReport(reportName, dialog);
        }
    }

    private void exportReport(String reportName, ReportExportDialog dialog) {
        try {
            switch (reportName) {
                case "Employee Directory" -> employeeController.exportEmployeeDirectoryReport(dialog.getOutputFile());
                case "Attendance Summary" -> attendanceController.exportAttendanceReportPdf(
                        null,
                        "ADMIN",
                        startDate(dialog.getStartPeriod()),
                        endDate(dialog.getEndPeriod()),
                        dialog.getOutputFile());
                case "Leave Summary" -> leaveController.exportLeaveSummaryReportPdf(
                        startDate(dialog.getStartPeriod()),
                        endDate(dialog.getEndPeriod()),
                        dialog.getOutputFile());
                case "Payroll Summary" -> {
                    YearMonth period = YearMonth.parse(dialog.getStartPeriod());
                    payrollController.exportMonthlyPayrollReportPdf(
                            period.getMonthValue(),
                            period.getYear(),
                            dialog.getOutputFile());
                }
                case "Department Payroll" -> {
                    YearMonth period = YearMonth.parse(dialog.getStartPeriod());
                    payrollController.exportDepartmentPayrollReportPdf(
                            period.getMonthValue(),
                            period.getYear(),
                            dialog.getOutputFile());
                }
                case "Payslip" -> {
                    YearMonth period = YearMonth.parse(dialog.getStartPeriod());
                    payrollController.exportPayslipPdf(
                            dialog.getEmployeeNumber(),
                            period.getMonthValue(),
                            period.getYear(),
                            dialog.getOutputFile());
                }
                default -> throw new IllegalArgumentException("Unsupported report: " + reportName);
            }

            JOptionPane.showMessageDialog(
                    this,
                    reportName + " exported successfully.",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Export failed: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate startDate(String period) {
        return YearMonth.parse(period).atDay(1);
    }

    private LocalDate endDate(String period) {
        return YearMonth.parse(period).atEndOfMonth();
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
    }
}
