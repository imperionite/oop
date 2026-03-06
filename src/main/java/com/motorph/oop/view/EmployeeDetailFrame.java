package com.motorph.oop.view;

import com.motorph.oop.model.*;
import com.motorph.oop.service.*;
import com.motorph.oop.dao.AttendanceDaoInterface;
import com.motorph.oop.dao.H2AttendanceDao;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class EmployeeDetailFrame extends JFrame {
    private Employee employee;
    private JTextArea resultArea;
    private JComboBox<String> monthBox;
    private String userRole;
    private String loggedInId;

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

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
        JButton btnCompute = new JButton("Generate Monthly Payslip");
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
        
        // REQUEST LEAVE BUTTON
        JButton btnRequestLeave = new JButton("Request Leave");
        styleComputeButton(btnRequestLeave);
        btnRequestLeave.setBackground(new Color(22, 160, 133)); // Teal green
        
        // CORRECTED ROLE LOGIC FOR btnRequestLeave per feedback:
        // - HR users ARE employees and CAN request leave
        // - ADMIN users are NOT employees and CANNOT request leave
        // - Regular EMPLOYEES can request leave for themselves
        if ("ADMIN".equalsIgnoreCase(userRole)) {
            // Admin is NOT an employee - cannot request leave
            btnRequestLeave.setVisible(false);
        } else if ("HR".equalsIgnoreCase(userRole) || "EMPLOYEE".equalsIgnoreCase(userRole)) {
            // HR and regular employees CAN request leave
            // But only for their own account
            if (employee.getEmployeeNumber().equals(loggedInId)) {
                btnRequestLeave.setEnabled(true);
            } else {
                btnRequestLeave.setVisible(false);
            }
        } else {
            // Other roles (e.g., PAYROLL) - hide button
            btnRequestLeave.setVisible(false);
        }
        
        btnRequestLeave.addActionListener(e -> {
            LeaveRequestFormDialog dialog = new LeaveRequestFormDialog(
                this, 
                employee.getEmployeeNumber()
            );
            dialog.setVisible(true);
            
            if (dialog.isSubmitted()) {
                JOptionPane.showMessageDialog(this,
                    "Leave request submitted successfully!\nStatus: PENDING\nYou will be notified once reviewed by HR.",
                    "Leave Request Submitted",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        calcPanel.add(btnRequestLeave);
        
        // VIEW LEAVE HISTORY BUTTON
        JButton btnViewHistory = new JButton("View Leave History");
        styleComputeButton(btnViewHistory);
        btnViewHistory.setBackground(new Color(155, 89, 182)); // Purple
        
        // ROLE LOGIC FOR btnViewHistory:
        // - All employees can view their own leave history
        // - Admin cannot (they are not employees and cannot have leave requests)
        if ("ADMIN".equalsIgnoreCase(userRole)) {
            btnViewHistory.setVisible(false);
        } else if ("HR".equalsIgnoreCase(userRole) || "EMPLOYEE".equalsIgnoreCase(userRole)) {
            // Only show for own account
            if (employee.getEmployeeNumber().equals(loggedInId)) {
                btnViewHistory.setEnabled(true);
            } else {
                btnViewHistory.setVisible(false);
            }
        } else {
            btnViewHistory.setVisible(false);
        }
        
        btnViewHistory.addActionListener(e -> {
            // Open leave history window
            JFrame historyFrame = new JFrame("My Leave Request History");
            historyFrame.setSize(900, 500);
            historyFrame.setLocationRelativeTo(this);
            historyFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            
            LeaveHistoryPanel historyPanel = new LeaveHistoryPanel(employee.getEmployeeNumber());
            historyFrame.add(historyPanel);
            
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
        AttendanceDaoInterface attDao = new H2AttendanceDao();
        AttendanceService attService = new AttendanceService();
        PayrollService payService = new PayrollService();
        int month = Integer.parseInt(((String) monthBox.getSelectedItem()).substring(0, 2));
        List<Attendance> monthlyRecords = attDao.getAllAttendance().stream()
                .filter(a -> a.getEmployeeNumber().equals(employee.getEmployeeNumber()))
                .filter(a -> a.getDate().getMonthValue() == month).toList();
        double hours = attService.calculateTotalHours(monthlyRecords);
        Payslip payslip = payService.calculateMonthlyPayroll(employee, hours);
        resultArea.setText(String.format(
                "================================================\n" +
                        "            PAYROLL SUMMARY REPORT              \n" +
                        "================================================\n" +
                        "Employee: %s [%s]\n" +
                        "Hours Worked: %.2f | Rate: %.2f\n" +
                        "------------------------------------------------\n" +
                        "GROSS SALARY:        PHP %,.2f\n" +
                        "SSS Deduction:       PHP %,.2f\n" +
                        "PhilHealth:          PHP %,.2f\n" +
                        "Pag-IBIG:            PHP %,.2f\n" +
                        "Withholding Tax:     PHP %,.2f\n" +
                        "------------------------------------------------\n" +
                        "Total Benefits:      PHP %,.2f\n" +
                        "NET PAYABLE:         PHP %,.2f\n" +
                        "================================================",
                employee.getFullName(), employee.getEmployeeNumber(),
                hours, employee.getHourlyRate().doubleValue(),
                payslip.getGrossSalary(), payslip.getSssDeduction(),
                payslip.getPhilhealthDeduction(), payslip.getPagibigDeduction(),
                payslip.getTaxDeduction(), employee.getTotalBenefits(), payslip.getNetPay()));
    }

    private void styleComputeButton(JButton btn) {
        btn.setBackground(new Color(211, 84, 0)); // Pumpkin Orange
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
