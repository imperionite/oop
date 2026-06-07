package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Payslip;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/* 
Key changes:
- Added Export PDF button
- Calls controller export method
- Keeps logic unchanged otherwise 
*/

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
        add(createFilterPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createSummaryPanel(), BorderLayout.SOUTH);

        loadReport(1, 2026);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(52, 73, 94));

        JLabel title = new JLabel("MONTHLY PAYROLL REPORT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JButton exportBtn = new JButton("Export PDF");
        exportBtn.addActionListener(e -> exportPdf());

        header.add(title);
        header.add(exportBtn);

        return header;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        yearComboBox = new JComboBox<>(new Integer[] { 2024, 2025, 2026, 2027 });
        monthComboBox = new JComboBox<>(new String[] {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        });

        JButton generateBtn = new JButton("Generate");
        generateBtn.addActionListener(e -> loadReport(monthComboBox.getSelectedIndex() + 1,
                (Integer) yearComboBox.getSelectedItem()));

        panel.add(yearComboBox);
        panel.add(monthComboBox);
        panel.add(generateBtn);

        return panel;
    }

    private JPanel createTablePanel() {
        String[] columns = {
                "Emp ID", "Name", "Position", "Status",
                "Hours", "Basic", "Gross", "SSS", "PhilHealth",
                "PagIBIG", "Tax", "Net"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);
        reportTable = new JTable(model);

        return new JPanel(new BorderLayout()) {
            {
                add(new JScrollPane(reportTable), BorderLayout.CENTER);
            }
        };
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new FlowLayout());

        totalNetPayLabel = new JLabel("TOTAL NET PAYROLL: PHP 0.00");
        panel.add(totalNetPayLabel);

        return panel;
    }

    private void exportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Monthly Payroll PDF");

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try {
            controller.exportMonthlyPayrollReportPdf(
                    monthComboBox.getSelectedIndex() + 1,
                    (Integer) yearComboBox.getSelectedItem(),
                    file.toPath());

            JOptionPane.showMessageDialog(this, "Export successful.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadReport(int month, int year) {
        DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
        model.setRowCount(0);

        List<Payslip> payslips = controller.generatePayrollReport("Monthly", String.valueOf(month));

        double net = 0;

        for (Payslip p : payslips) {
            model.addRow(new Object[] {
                    p.getEmployeeId(),
                    p.getEmployeeName(),
                    p.getPosition(),
                    p.getStatus(),
                    p.getTotalHours(),
                    p.getBasicSalary(),
                    p.getGrossSalary(),
                    p.getSssDeduction(),
                    p.getPhilhealthDeduction(),
                    p.getPagibigDeduction(),
                    p.getTaxDeduction(),
                    p.getNetPay()
            });

            net += p.getNetPay().doubleValue();
        }

        totalNetPayLabel.setText("TOTAL NET PAYROLL: PHP " + net);
    }
}