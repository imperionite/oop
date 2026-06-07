package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.AttendanceSummaryService;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/* 
Key changes:
- Added Export PDF button
- Calls controller.exportPayslipPdf(...)
- Removed Jasper/print logic dependency 
*/

public class EmployeeSalaryCalculatorFrame extends JFrame {
    private final Employee employee;
    private final int month;
    private final int year;

    public EmployeeSalaryCalculatorFrame(Employee employee, int month, int year, String userRole) {
        this.employee = employee;
        this.month = month;
        this.year = year;
        initializeComponents();
    }

    private void initializeComponents() {
        setTitle(employee.getFullName() + " - Payslip");
        setSize(800, 600);
        setLayout(new BorderLayout());

        AttendanceSummaryService attService = new AttendanceSummaryService();
        double hours = attService.getTotalHoursForMonth(employee.getEmployeeNumber(), month);

        PayrollController controller = new PayrollController();
        Payslip payslip = controller.generatePayslip(employee.getEmployeeNumber(), hours);

        JPanel header = new JPanel();
        header.add(new JLabel("PAYSLIP"));

        JButton exportBtn = new JButton("Export PDF");
        exportBtn.addActionListener(e -> exportPdf(controller));

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.add(exportBtn);
        btnPanel.add(closeBtn);

        add(header, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void exportPdf(PayrollController controller) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Payslip PDF");

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        try {
            controller.exportPayslipPdf(employee.getEmployeeNumber(), month, year, file.toPath());

            JOptionPane.showMessageDialog(this, "Payslip exported successfully.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}