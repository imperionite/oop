package com.motorph.oop.view;

import com.motorph.oop.service.PayrollReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Vector;

public class PayrollReportFrame extends JFrame {
    private JTable reportTable;
    private PayrollReportService reportService = new PayrollReportService();

    public PayrollReportFrame(String type, String period) {
        setTitle("WageCore " + type + " Payroll Summary: " + period);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- HEADER ---
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        header.setBackground(new Color(52, 73, 94));
        JLabel lbl = new JLabel(type.toUpperCase() + " STATUTORY & PAYROLL REPORT - " + period);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(lbl);

        // --- TABLE SETUP ---
        String[] columns = { "Emp ID", "Name", "Gross Pay", "SSS", "PhilHealth", "Pag-IBIG", "Tax", "Net Pay" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        reportTable = new JTable(model);
        reportTable.setRowHeight(25);
        reportTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        reportTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        loadReportData(model, type, period);

        // --- FOOTER SUMMARY LOGIC ---
        JPanel footerPanel = new JPanel(new GridLayout(2, 1));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Color.DARK_GRAY));

        // Calculate Totals from Table Model
        double totalSSS = 0, totalPhil = 0, totalPag = 0, totalTax = 0, totalNet = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            totalSSS += parseValue(model.getValueAt(i, 3));
            totalPhil += parseValue(model.getValueAt(i, 4));
            totalPag += parseValue(model.getValueAt(i, 5));
            totalTax += parseValue(model.getValueAt(i, 6));
            totalNet += parseValue(model.getValueAt(i, 7));
        }

        // Summary Row 1: Statutory Contributions
        JPanel statPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 10));
        statPanel.setOpaque(false);
        statPanel.add(new JLabel("<html><b>Total SSS:</b> PHP " + String.format("%,.2f", totalSSS) + "</html>"));
        statPanel
                .add(new JLabel("<html><b>Total PhilHealth:</b> PHP " + String.format("%,.2f", totalPhil) + "</html>"));
        statPanel.add(new JLabel("<html><b>Total Pag-Ibig:</b> PHP " + String.format("%,.2f", totalPag) + "</html>"));
        statPanel.add(
                new JLabel("<html><b>Total Withholding Tax:</b> PHP " + String.format("%,.2f", totalTax) + "</html>"));

        // Summary Row 2: Net Disbursement
        JPanel netPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 10));
        netPanel.setOpaque(false);
        JLabel lblNet = new JLabel("TOTAL NET DISBURSEMENT: PHP " + String.format("%,.2f", totalNet));
        lblNet.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblNet.setForeground(new Color(22, 160, 133));
        netPanel.add(lblNet);

        footerPanel.add(statPanel);
        footerPanel.add(netPanel);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void loadReportData(DefaultTableModel model, String type, String period) {
        java.util.List<Vector<Object>> data = reportService.generateReport(type, period);
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No records found for the selected period.", "Report Empty",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        for (Vector<Object> row : data) {
            model.addRow(row);
        }
    }

    private double parseValue(Object obj) {
        if (obj == null)
            return 0;
        try {
            return Double.parseDouble(obj.toString().replace(",", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}