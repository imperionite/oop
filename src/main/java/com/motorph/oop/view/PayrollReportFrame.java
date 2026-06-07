package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.model.Payslip;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/*
* Key changes:
- Added Export PDF button
- Calls controller export method
- Uses JFileChoosergcz
- No Jasper logic in UI 
*
*/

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

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        header.setBackground(new Color(52, 73, 94));

        JLabel lbl = new JLabel(type.toUpperCase() + " PAYROLL REPORT - " + period);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton exportBtn = new JButton("Export PDF");
        exportBtn.addActionListener(e -> exportPdf(type, period));

        header.add(lbl);
        header.add(exportBtn);

        add(header, BorderLayout.NORTH);

        String[] columns = { "Emp ID", "Name", "Hours", "Gross", "SSS", "PhilHealth", "Pag-IBIG", "Tax", "Net Pay" };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        reportTable = new JTable(model);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        add(footerPanel, BorderLayout.SOUTH);

        loadReportData(model, type, period);
    }

    private void exportPdf(String type, String period) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Payroll Report PDF");

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try {
            controller.exportPayrollReportPdf(type, period, file.toPath());

            JOptionPane.showMessageDialog(this,
                    "Payroll report exported successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Export failed: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadReportData(DefaultTableModel model, String type, String period) {
        List<Payslip> payslips = controller.generatePayrollReport(type, period);

        for (Payslip p : payslips) {
            model.addRow(new Object[] {
                    p.getEmployeeId(),
                    p.getEmployeeName(),
                    String.format("%.1f", p.getTotalHours()),
                    p.getGrossSalary(),
                    p.getSssDeduction(),
                    p.getPhilhealthDeduction(),
                    p.getPagibigDeduction(),
                    p.getTaxDeduction(),
                    p.getNetPay()
            });
        }
    }
}