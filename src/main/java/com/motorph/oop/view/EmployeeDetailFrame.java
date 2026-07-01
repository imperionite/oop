package com.motorph.oop.view;

import com.motorph.oop.model.*;
import com.motorph.oop.service.*;
import com.motorph.oop.controller.LeaveRequestController;

import javax.swing.*;
import java.awt.*;

import java.time.format.DateTimeFormatter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class EmployeeDetailFrame extends JFrame {
    private Employee employee;
    private JTextArea resultArea;
    private JComboBox<String> monthBox;
    private String userRole;
    private String loggedInId;

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
    private LeaveRequestController leaveController = new LeaveRequestController();

    public EmployeeDetailFrame(Employee employee, String role, String loggedInId) {
        this.employee = employee;
        this.userRole = role;
        this.loggedInId = loggedInId;
        setupUI();
    }

    private void setupUI() {
        setTitle("Employee Master File: " + employee.getFullName());
        setSize(850, 950);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 242, 245));
        setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.setOpaque(false);

        // Personal, Employment, Government, and Financial cards
        content.add(createDataCard("Personal Information", new String[][] {
                { "Employee #", employee.getEmployeeNumber() }, { "Full Name", employee.getFullName() },
                { "Birthday", formatDate(employee.getBirthday()) }, { "Contact", employee.getPhoneNumber() },
                { "Address", employee.getAddress() }
        }, new Color(52, 152, 219)));
        content.add(Box.createRigidArea(new Dimension(0, 15)));

        content.add(createDataCard("Employment Status", new String[][] {
                { "Position", employee.getPosition() }, { "Status", employee.getStatus() },
                { "Supervisor", employee.getSupervisor() }
        }, new Color(155, 89, 182)));
        content.add(Box.createRigidArea(new Dimension(0, 15)));

        content.add(createDataCard("Statutory Identifiers", new String[][] {
                { "SSS #", employee.getSssNumber() },
                { "PhilHealth #", employee.getPhilhealthNumber() },
                { "TIN #", employee.getTinNumber() }, { "Pag-Ibig #", employee.getPagibigNumber() }
        }, new Color(46, 204, 113)));
        content.add(Box.createRigidArea(new Dimension(0, 15)));

        content.add(createDataCard("Compensation (Monthly)", new String[][] {
                { "Basic Salary", "PHP " + employee.getBasicSalary() },
                { "Hourly Rate", "PHP " + employee.getHourlyRate() },
                { "Rice Subsidy", "PHP " + employee.getRiceSubsidy() },
                { "Phone Allowance", "PHP " + employee.getPhoneAllowance() },
                { "Clothing Allowance", "PHP " + employee.getClothingAllowance() }
        }, new Color(230, 126, 34)));
        content.add(Box.createRigidArea(new Dimension(0, 15)));

        // Calculation Control logic
        JPanel calcPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        calcPanel.setBackground(Color.WHITE);
        calcPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        String[] months = { "01 - Jan", "02 - Feb", "03 - Mar", "04 - Apr", "05 - May", "06 - Jun", "07 - Jul",
                "08 - Aug", "09 - Sep", "10 - Oct", "11 - Nov", "12 - Dec" };
        monthBox = new JComboBox<>(months);
        JButton btnCompute = new JButton("Generate Payslip");
        styleComputeButton(btnCompute);

        // ROLE LOGIC FOR btnCompute
        if ("HR".equalsIgnoreCase(userRole)) {
            if (!employee.getEmployeeNumber().equals(loggedInId)) {
                btnCompute.setVisible(false);
            }
        } else if ("EMPLOYEE".equalsIgnoreCase(userRole)) {
            if (!employee.getEmployeeNumber().equals(loggedInId)) {
                btnCompute.setEnabled(false);
            }
        } else if ("PAYROLL".equalsIgnoreCase(userRole)) {
            btnCompute.setEnabled(true);
        }

        calcPanel.add(new JLabel("Payroll Period: "));
        calcPanel.add(monthBox);
        calcPanel.add(btnCompute);

        // EQUEST LEAVE BUTTON - ALL employees can request for THEMSELVES
        JButton btnRequestLeave = new JButton("Request Leave");
        styleComputeButton(btnRequestLeave);
        btnRequestLeave.setBackground(new Color(22, 160, 133));

        boolean canRequestLeave = !"ADMIN".equalsIgnoreCase(userRole) &&
                employee.getEmployeeNumber().equals(loggedInId);
        btnRequestLeave.setVisible(canRequestLeave);
        btnRequestLeave.setEnabled(canRequestLeave);

        btnRequestLeave.addActionListener(e -> {
            LeaveRequestFormDialog dialog = leaveController.createLeaveRequestDialog(this,
                    employee.getEmployeeNumber());
            dialog.setVisible(true);

            if (dialog.isSubmitted()) {
                JOptionPane.showMessageDialog(this,
                        "✅ Leave request submitted successfully!\nStatus: PENDING\nYou will be notified once reviewed by HR.",
                        "Leave Request Submitted", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        calcPanel.add(btnRequestLeave);

        // VIEW LEAVE HISTORY BUTTON - ALL employees can view THEIR OWN history
        JButton btnViewHistory = new JButton("View Leave History");
        styleComputeButton(btnViewHistory);
        btnViewHistory.setBackground(new Color(155, 89, 182));

        // Include PAYROLL/IT - ALL non-Admin employees see OWN history
        boolean canViewHistory = !"ADMIN".equalsIgnoreCase(userRole) &&
                employee.getEmployeeNumber().equals(loggedInId);

        btnViewHistory.setVisible(canViewHistory);
        btnViewHistory.setEnabled(canViewHistory);

        btnViewHistory.addActionListener(e -> {
            LeaveHistoryPanel historyPanel = leaveController.createLeaveHistoryPanel(employee.getEmployeeNumber());
            JFrame historyFrame = new JFrame("Leave Request History - " + employee.getFullName());
            historyFrame.setSize(900, 500);
            historyFrame.setLocationRelativeTo(this);
            historyFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            historyFrame.getContentPane().setLayout(new BorderLayout());
            historyFrame.add(new JScrollPane(historyPanel), BorderLayout.CENTER);
            historyFrame.setVisible(true);
        });
        calcPanel.add(btnViewHistory);

        content.add(calcPanel);

        add(new JScrollPane(content), BorderLayout.CENTER);
        resultArea = new JTextArea(12, 50);
        resultArea.setFont(new Font("Monospaced", Font.BOLD, 13));
        resultArea.setBackground(Color.BLACK);
        resultArea.setForeground(Color.CYAN);
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea), BorderLayout.SOUTH);

        btnCompute.addActionListener(e -> runComputation());
    }

    private JPanel createDataCard(String title, String[][] data, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 10, 0, 0, color),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitle.setForeground(color);
        card.add(lblTitle, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 5));
        grid.setOpaque(false);
        for (String[] row : data) {
            grid.add(new JLabel(row[0] + ":"));
            JLabel val = new JLabel(row[1]);
            val.setFont(new Font("SansSerif", Font.BOLD, 12));
            grid.add(val);
        }
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private void runComputation() {
        try {
            PayrollService payService = new PayrollService();

            int month = Integer.parseInt(
                    ((String) monthBox.getSelectedItem()).substring(0, 2));

            int year = java.time.LocalDate.now().getYear();

            JasperPrint jasperPrint = payService.generatePayslipReport(
                    employee.getEmployeeNumber(),
                    month,
                    year);

            JasperViewer viewer = new JasperViewer(jasperPrint, false);
            viewer.setTitle("Payslip Preview - " + employee.getFullName());
            viewer.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error generating payslip:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

            ex.printStackTrace();
        }
    }

    private void styleComputeButton(JButton btn) {
        btn.setBackground(new Color(211, 84, 0));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 35));
    }

    private String formatDate(java.time.LocalDate date) {
        return date != null ? date.format(DISPLAY_DATE_FORMAT) : "";
    }
}
