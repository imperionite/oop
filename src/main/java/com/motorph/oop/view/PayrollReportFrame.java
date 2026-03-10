package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Payslip;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PayrollReportFrame extends JFrame {
    private JTable reportTable;
    private final PayrollController controller = new PayrollController();

    public PayrollReportFrame(String type, String period) {
        initializeComponents(type, period);
    }

    private void initializeComponents(String type, String period) {
        setTitle("MotorPH " + type + " Payroll Summary: " + period);
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        header.setBackground(new Color(52, 73, 94));
        JLabel lbl = new JLabel(type.toUpperCase() + " PAYROLL REPORT - " + period);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(lbl);
        add(header, BorderLayout.NORTH);

        // TABLE
        String[] columns = { "Emp ID", "Name", "Hours", "Gross", "SSS", "PhilHealth", "Pag-IBIG", "Tax", "Net Pay" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        reportTable = new JTable(model);
        reportTable.setRowHeight(25);
        reportTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        reportTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        // FOOTER (placeholder - populated after data load)
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Color.DARK_GRAY));
        add(footerPanel, BorderLayout.SOUTH);

        loadReportData(model, type, period);
    }

    private void loadReportData(DefaultTableModel model, String type, String period) {
        List<Payslip> payslips = controller.generatePayrollReport(type, period);

        if (payslips.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No payroll records found for the selected period.");
            return;
        }

        for (Payslip p : payslips) {
            model.addRow(new Object[] {
                    p.getEmployeeId(),
                    p.getEmployeeName(),
                    String.format("%.1f", p.getTotalHours()),
                    formatCurrency(p.getGrossSalary()),
                    formatCurrency(p.getSssDeduction()),
                    formatCurrency(p.getPhilhealthDeduction()),
                    formatCurrency(p.getPagibigDeduction()),
                    formatCurrency(p.getTaxDeduction()),
                    formatCurrency(p.getNetPay())
            });
        }

        updateFooterTotals(model);
    }

    private String formatCurrency(java.math.BigDecimal amount) {
        return String.format("PHP %, .2f", amount);
    }

    private void updateFooterTotals(DefaultTableModel model) {
        double totalGross = 0, totalSSS = 0, totalPhil = 0, totalPag = 0, totalTax = 0, totalNet = 0;

        for (int i = 0; i < model.getRowCount(); i++) {
            totalGross += parseDouble(model.getValueAt(i, 3)); 
            totalSSS += parseDouble(model.getValueAt(i, 4));
            totalPhil += parseDouble(model.getValueAt(i, 5));
            totalPag += parseDouble(model.getValueAt(i, 6));
            totalTax += parseDouble(model.getValueAt(i, 7));
            totalNet += parseDouble(model.getValueAt(i, 8));
        }

        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        statPanel.setOpaque(false);

        // ✅ USE totalGross in display
        statPanel.add(new JLabel("Gross: " + formatCurrency(new java.math.BigDecimal(totalGross))));
        statPanel.add(new JLabel("SSS: " + formatCurrency(new java.math.BigDecimal(totalSSS))));
        statPanel.add(new JLabel("PhilHealth: " + formatCurrency(new java.math.BigDecimal(totalPhil))));
        statPanel.add(new JLabel("Pag-Ibig: " + formatCurrency(new java.math.BigDecimal(totalPag))));
        statPanel.add(new JLabel("Tax: " + formatCurrency(new java.math.BigDecimal(totalTax))));

        JPanel netPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        netPanel.setOpaque(false);
        JLabel lblNet = new JLabel("TOTAL NET PAYROLL: " + formatCurrency(new java.math.BigDecimal(totalNet)));
        lblNet.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblNet.setForeground(new Color(22, 160, 133));
        netPanel.add(lblNet);

        JPanel footerPanel = (JPanel) getContentPane().getComponent(2);
        footerPanel.removeAll();
        footerPanel.add(statPanel, BorderLayout.NORTH);
        footerPanel.add(netPanel, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    private double parseDouble(Object value) {
        if (value == null)
            return 0;
        try {
            return Double.parseDouble(value.toString().replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
