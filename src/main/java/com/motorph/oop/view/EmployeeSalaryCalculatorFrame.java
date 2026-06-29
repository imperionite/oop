package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.AttendanceSummaryService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

/* 
Key changes:
- Added Export PDF button
- Calls controller.exportPayslipPdf(...)
- Removed Jasper/print logic dependency 
*/

public class EmployeeSalaryCalculatorFrame extends JFrame {
    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat HOURS_FORMAT = new DecimalFormat("#,##0.00");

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
        setLocationRelativeTo(null);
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
        add(new JScrollPane(createPayslipPanel(payslip, hours)), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JPanel createPayslipPanel(Payslip payslip, double hours) {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        content.add(createSection("Employee Information", new String[][] {
                { "Employee Number", employee.getEmployeeNumber() },
                { "Employee Name", employee.getFullName() },
                { "Position", text(employee.getPosition()) },
                { "Status", text(employee.getStatus()) },
                { "Payroll Period", formatPeriod() }
        }));
        content.add(Box.createRigidArea(new Dimension(0, 14)));

        content.add(createSection("Earnings", new String[][] {
                { "Hours Worked", HOURS_FORMAT.format(hours) },
                { "Basic Salary", formatAmount(employee.getBasicSalary()) },
                { "Hourly Rate", formatAmount(employee.getHourlyRate()) },
                { "Gross Salary", formatAmount(payslip.getGrossSalary()) },
                { "Total Benefits", formatAmount(employee.getTotalBenefits()) }
        }));
        content.add(Box.createRigidArea(new Dimension(0, 14)));

        content.add(createSection("Deductions", new String[][] {
                { "SSS", formatAmount(payslip.getSssDeduction()) },
                { "PhilHealth", formatAmount(payslip.getPhilhealthDeduction()) },
                { "Pag-IBIG", formatAmount(payslip.getPagibigDeduction()) },
                { "Withholding Tax", formatAmount(payslip.getTaxDeduction()) },
                { "Total Deductions", formatAmount(totalDeductions(payslip)) }
        }));
        content.add(Box.createRigidArea(new Dimension(0, 18)));

        JLabel netPayLabel = new JLabel("Net Pay: " + formatAmount(payslip.getNetPay()));
        netPayLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        netPayLabel.setOpaque(true);
        netPayLabel.setBackground(new Color(52, 73, 94));
        netPayLabel.setForeground(Color.WHITE);
        netPayLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        netPayLabel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        content.add(netPayLabel);

        return content;
    }

    private JPanel createSection(String title, String[][] rows) {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220)),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(44, 62, 80));
        section.add(titleLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 8));
        grid.setBackground(Color.WHITE);

        for (String[] row : rows) {
            JLabel label = new JLabel(row[0] + ":");
            label.setForeground(new Color(90, 100, 110));
            grid.add(label);

            JLabel value = new JLabel(row[1]);
            value.setFont(new Font("SansSerif", Font.BOLD, 12));
            grid.add(value);
        }

        section.add(grid, BorderLayout.CENTER);
        return section;
    }

    private BigDecimal totalDeductions(Payslip payslip) {
        return payslip.getSssDeduction()
                .add(payslip.getPhilhealthDeduction())
                .add(payslip.getPagibigDeduction())
                .add(payslip.getTaxDeduction());
    }

    private String formatAmount(BigDecimal amount) {
        BigDecimal safeAmount = amount != null ? amount : BigDecimal.ZERO;
        return "PHP " + MONEY_FORMAT.format(safeAmount);
    }

    private String formatPeriod() {
        String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return monthName + " " + year;
    }

    private String text(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }

    private void exportPdf(PayrollController controller) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Payslip PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        try {
            controller.exportPayslipPdf(employee.getEmployeeNumber(), month, year, file.toPath());

            JOptionPane.showMessageDialog(this, "Payslip exported successfully.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
