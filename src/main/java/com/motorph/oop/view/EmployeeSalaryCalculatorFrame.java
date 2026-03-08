package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.AttendanceSummaryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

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
        setTitle(employee.getFirstName() + " " + employee.getLastName() + " - Salary Calculation");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        AttendanceSummaryService attService = new AttendanceSummaryService();
        double totalHours = attService.getTotalHoursForMonth(employee.getEmployeeNumber(), month);
        
        PayrollController controller = new PayrollController();
        Payslip payslip = controller.generatePayslip(employee.getEmployeeNumber(), totalHours);

        // Header
        JPanel header = createHeaderPanel();
        add(header, BorderLayout.NORTH);

        // Details Table
        JPanel detailsPanel = createDetailsPanel(payslip, totalHours);
        add(detailsPanel, BorderLayout.CENTER);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton printBtn = new JButton("Print Payslip");
        JButton closeBtn = new JButton("Close");
        
        styleButton(printBtn, new Color(52, 152, 219));
        styleButton(closeBtn, new Color(231, 76, 60));
        
        printBtn.addActionListener(e -> printPayslip(payslip));
        closeBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(printBtn);
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3));
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("PAYSLIP CALCULATION - " + getMonthName(month));
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel period = new JLabel("Month: " + getMonthName(month) + " " + year);
        period.setForeground(Color.WHITE);
        period.setFont(new Font("SansSerif", Font.BOLD, 16));
        period.setHorizontalAlignment(SwingConstants.CENTER);
        
        panel.add(title);
        panel.add(new JLabel());
        panel.add(period);
        return panel;
    }

    private JPanel createDetailsPanel(Payslip payslip, double totalHours) {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Employee Info
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Employee Information"));
        
        infoPanel.add(new JLabel("Employee ID:"));
        infoPanel.add(new JLabel(employee.getEmployeeNumber()));
        infoPanel.add(new JLabel("Name:"));
        infoPanel.add(new JLabel(employee.getFullName()));
        infoPanel.add(new JLabel("Position:"));
        infoPanel.add(new JLabel(employee.getPosition()));
        infoPanel.add(new JLabel("Status:"));
        infoPanel.add(new JLabel(employee.getStatus()));
        
        // Payslip Breakdown
        String[] columns = {"Description", "Amount"};
        Object[][] data = {
            {"Total Hours Worked", String.format("%.2f", totalHours)},
            {"Basic Salary", formatCurrency(employee.getBasicSalary())},
            {"Gross Pay", formatCurrency(payslip.getGrossSalary())},
            {"SSS Deduction", formatCurrency(payslip.getSssDeduction())},
            {"PhilHealth", formatCurrency(payslip.getPhilhealthDeduction())},
            {"Pag-IBIG", formatCurrency(payslip.getPagibigDeduction())},
            {"Withholding Tax", formatCurrency(payslip.getTaxDeduction())},
            {"SUB TOTAL", formatCurrency(payslip.getGrossSalary().subtract(
                payslip.getSssDeduction().add(payslip.getPhilhealthDeduction())
                    .add(payslip.getPagibigDeduction()).add(payslip.getTaxDeduction())))}
        };
        
        DefaultTableModel model = new DefaultTableModel(data, columns);
        JTable table = new JTable(model);
        table.setEnabled(false);
        table.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        
        JPanel payslipPanel = new JPanel(new BorderLayout());
        payslipPanel.setBorder(BorderFactory.createTitledBorder("Payslip Breakdown"));
        payslipPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Net Pay Highlight
        JPanel netPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel netLabel = new JLabel("NET PAY: " + formatCurrency(payslip.getNetPay()));
        netLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        netLabel.setForeground(new Color(46, 204, 60));
        netPanel.add(netLabel);
        
        panel.add(infoPanel, BorderLayout.NORTH);
        panel.add(payslipPanel, BorderLayout.CENTER);
        panel.add(netPanel, BorderLayout.SOUTH);
        return panel;
    }

    private String getMonthName(int month) {
        return new java.text.DateFormatSymbols().getMonths()[month - 1];
    }

    private String formatCurrency(java.math.BigDecimal amount) {
        return String.format("PHP %, .2f", amount);
    }

    private void printPayslip(Payslip payslip) {
        JOptionPane.showMessageDialog(this, 
            "Print functionality would generate PDF/export here.\n" +
            "Net Pay: " + formatCurrency(payslip.getNetPay()));
    }

    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 35));
    }
}
