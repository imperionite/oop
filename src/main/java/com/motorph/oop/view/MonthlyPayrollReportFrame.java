package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Payslip;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MonthlyPayrollReportFrame extends JFrame {
    private JComboBox<Integer> yearComboBox;
    private JComboBox<String> monthComboBox;
    private JTable reportTable;
    private JLabel totalNetPayLabel;
    private final PayrollController controller;

    public MonthlyPayrollReportFrame() {
        controller = new PayrollController();
        initializeComponents();
    }

    private void initializeComponents() {
        setTitle("MotorPH Monthly Payroll Report - PAYROLL/ADMIN ONLY");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createFilterPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createSummaryPanel(), BorderLayout.SOUTH);

        loadReport(1, 2026); // Default January 2026
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(0, 60));

        JLabel title = new JLabel("📊 MONTHLY PAYROLL REPORT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.add(title);
        return header;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.LIGHT_GRAY);

        JLabel yearLabel = new JLabel("Year:");
        yearComboBox = new JComboBox<>(new Integer[] { 2024, 2025, 2026, 2027 });
        yearComboBox.setSelectedItem(2026);
        yearComboBox.setPreferredSize(new Dimension(100, 30));

        JLabel monthLabel = new JLabel("Month:");
        monthComboBox = new JComboBox<>(new String[] {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        });
        monthComboBox.setSelectedIndex(0);
        monthComboBox.setPreferredSize(new Dimension(120, 30));

        JButton generateBtn = new JButton("Generate Report");
        styleButton(generateBtn, new Color(46, 204, 60));

        generateBtn.addActionListener(e -> loadReport(
                monthComboBox.getSelectedIndex() + 1,
                (Integer) yearComboBox.getSelectedItem()));

        panel.add(yearLabel);
        panel.add(yearComboBox);
        panel.add(monthLabel);
        panel.add(monthComboBox);
        panel.add(generateBtn);
        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {
                "Emp ID", "Employee Name", "Position", "Status",
                "Hours", "Basic Salary", "Gross Pay", "SSS", "PhilHealth",
                "Pag-IBIG", "Tax", "Net Pay"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(model);
        reportTable.setRowHeight(28);
        reportTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        reportTable.getColumnModel().getColumn(11).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 245, 245));

        JLabel totalEmployeesLabel = new JLabel("Total Employees: 0");
        JLabel totalGrossLabel = new JLabel("Total Gross: PHP 0.00");
        JLabel totalDeductionsLabel = new JLabel("Total Deductions: PHP 0.00");
        totalNetPayLabel = new JLabel("TOTAL NET PAYROLL: PHP 0.00");
        totalNetPayLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalNetPayLabel.setForeground(new Color(46, 204, 60));

        panel.add(totalEmployeesLabel);
        panel.add(totalGrossLabel);
        panel.add(totalDeductionsLabel);
        panel.add(totalNetPayLabel);

        return panel;
    }

    private void loadReport(int month, int year) {
        DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
        model.setRowCount(0);

        List<Payslip> payslips = controller.generatePayrollReport("Monthly", String.valueOf(month));

        double totalGross = 0, totalSSS = 0, totalPhil = 0, totalPag = 0, totalTax = 0, totalNet = 0;
        int employeeCount = 0;

        for (Payslip p : payslips) {
            model.addRow(new Object[] {
                    p.getEmployeeId(),
                    p.getEmployeeName(),
                    p.getPosition(), // Need to add this to Payslip or fetch from Employee
                    p.getStatus(),
                    String.format("%.1f", p.getTotalHours()),
                    formatCurrency(p.getBasicSalary()),
                    formatCurrency(p.getGrossSalary()),
                    formatCurrency(p.getSssDeduction()),
                    formatCurrency(p.getPhilhealthDeduction()),
                    formatCurrency(p.getPagibigDeduction()),
                    formatCurrency(p.getTaxDeduction()),
                    formatCurrency(p.getNetPay())
            });

            totalGross += p.getGrossSalary().doubleValue();
            totalSSS += p.getSssDeduction().doubleValue();
            totalPhil += p.getPhilhealthDeduction().doubleValue();
            totalPag += p.getPagibigDeduction().doubleValue();
            totalTax += p.getTaxDeduction().doubleValue();
            totalNet += p.getNetPay().doubleValue();
            employeeCount++;
        }

        updateSummary(employeeCount, totalGross, totalSSS + totalPhil + totalPag + totalTax, totalNet);
    }

    private void updateSummary(int count, double gross, double deductions, double net) {
        ((JLabel) ((JPanel) getContentPane().getComponent(3)).getComponent(0))
                .setText("Total Employees: " + count);
        ((JLabel) ((JPanel) getContentPane().getComponent(3)).getComponent(1))
                .setText("Total Gross: " + formatCurrency(new java.math.BigDecimal(gross)));
        ((JLabel) ((JPanel) getContentPane().getComponent(3)).getComponent(2))
                .setText("Total Deductions: " + formatCurrency(new java.math.BigDecimal(deductions)));
        totalNetPayLabel.setText("TOTAL NET PAYROLL: " + formatCurrency(new java.math.BigDecimal(net)));
    }

    private String formatCurrency(java.math.BigDecimal amount) {
        return String.format("PHP %, .2f", amount);
    }

    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
    }
}
