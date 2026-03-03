package com.motorph.oop.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.motorph.oop.dao.EmployeeDao;
import com.motorph.oop.model.Employee;

public class MainFrame extends JFrame {
    private JTable employeeTable;
    private EmployeeDao dao = new EmployeeDao();
    private JButton btnUpdate, btnDelete, btnNew, btnView, btnLogout;
    private JButton btnMonthlyReport, btnYearlyReport; // Payroll specific
    private String userRole;
    private String loggedInId;

    public MainFrame(String role, String empId) {
        this.userRole = role;
        this.loggedInId = empId;
        setupUI();
        loadData();
        applySecurity();
    }

    private void setupUI() {
        setTitle("MotorPH Dashboard | Role: " + userRole);
        setSize(1200, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setPreferredSize(new Dimension(0, 70));

        JLabel lblTitle = new JLabel("  MOTORPH HRIS | USER ID: " + loggedInId);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        btnLogout = new JButton("Logout");
        styleButton(btnLogout, new Color(149, 165, 166));
        btnLogout.setPreferredSize(new Dimension(100, 35));

        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        logoutWrapper.setOpaque(false);
        logoutWrapper.add(btnLogout);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(logoutWrapper, BorderLayout.EAST);

        // --- CREATE TABBED PANE ---
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));

        // ===== TAB 1: Employee Records =====
        String[] cols;
        if ("EMPLOYEE".equalsIgnoreCase(userRole)) {
            cols = new String[] { "Last Name", "First Name", "Position", "Supervisor", "Status" };
        } else {
            cols = new String[] { "ID", "Last Name", "First Name", "SSS #", "PhilHealth #", "Position", "Status" };
        }

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        employeeTable = new JTable(model);
        employeeTable.setRowHeight(30);
        employeeTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JScrollPane employeeScrollPane = new JScrollPane(employeeTable);
        tabbedPane.addTab("👥 Employee Records", employeeScrollPane);

        // ===== TAB 2: Attendance Tracking (YOUR FEATURE) =====
        try {
            AttendancePanel attendancePanel = new AttendancePanel(loggedInId, userRole);
            tabbedPane.addTab("⏰ Attendance Tracking", attendancePanel);
        } catch (Exception e) {
            System.err.println("Could not load Attendance Panel: " + e.getMessage());
            JPanel errorPanel = new JPanel();
            errorPanel.add(new JLabel("Attendance feature temporarily unavailable"));
            tabbedPane.addTab("⏰ Attendance", errorPanel);
        }

                // ===== TAB 3: Payroll Reports (for appropriate roles) =====
        if ("PAYROLL".equalsIgnoreCase(userRole) || "HR".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole)) {
            JPanel payrollPlaceholder = new JPanel(new BorderLayout());
            payrollPlaceholder.add(new JLabel("Payroll Reports - Coming Soon", SwingConstants.CENTER), BorderLayout.CENTER);
            tabbedPane.addTab("💰 Payroll Reports", payrollPlaceholder);
        }
        // --- BUTTONS ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));

        btnNew = new JButton("Add New Employee");
        btnUpdate = new JButton("Update Record");
        btnDelete = new JButton("Delete Record");
        btnMonthlyReport = new JButton("Monthly Report");
        btnYearlyReport = new JButton("Yearly Report");

        String viewText = "EMPLOYEE".equalsIgnoreCase(userRole) ? "View My Profile" : "View Full Profile";
        btnView = new JButton(viewText);

        // Styling
        styleButton(btnNew, new Color(39, 174, 96)); // Green
        styleButton(btnView, new Color(142, 68, 173)); // Purple
        styleButton(btnUpdate, new Color(41, 128, 185)); // Blue
        styleButton(btnDelete, new Color(192, 57, 43)); // Red
        styleButton(btnMonthlyReport, new Color(52, 73, 94)); // Dark Blue
        styleButton(btnYearlyReport, new Color(22, 160, 133)); // Teal

        actionPanel.add(btnNew);
        actionPanel.add(btnView);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnMonthlyReport);
        actionPanel.add(btnYearlyReport);

        // Add everything to frame
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        // --- LISTENERS (all your existing listeners remain exactly the same) ---
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        btnView.addActionListener(e -> {
            if ("EMPLOYEE".equalsIgnoreCase(userRole)) {
                int selectedRow = employeeTable.getSelectedRow();
                if (selectedRow == -1) {
                    new EmployeeDetailFrame(findEmployeeById(loggedInId), userRole, loggedInId).setVisible(true);
                } else {
                    Employee selected = getSelectedEmployee();
                    if (selected.getEmployeeNumber().equals(loggedInId)) {
                        new EmployeeDetailFrame(selected, userRole, loggedInId).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, "Access Denied: You can only view your own profile.",
                                "Security", JOptionPane.WARNING_MESSAGE);
                    }
                }
            } else {
                Employee selected = getSelectedEmployee();
                if (selected != null)
                    new EmployeeDetailFrame(selected, userRole, loggedInId).setVisible(true);
                else
                    JOptionPane.showMessageDialog(this, "Please select an employee first.");
            }
        });

        btnNew.addActionListener(e -> {
            EmployeeFormDialog dialog = new EmployeeFormDialog(this, null, "Register New Employee");
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                dao.addEmployee(dialog.getEmployee());
                loadData();
            }
        });

        btnUpdate.addActionListener(e -> {
            Employee selected = getSelectedEmployee();
            if (selected != null) {
                EmployeeFormDialog dialog = new EmployeeFormDialog(this, selected, "Update Employee Record");
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    dao.updateEmployee(dialog.getEmployee());
                    loadData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select an employee to update.");
            }
        });

        btnDelete.addActionListener(e -> {
            Employee selected = getSelectedEmployee();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete " + selected.getFullName() + "?", "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dao.deleteEmployee(selected.getEmployeeNumber());
                    loadData();
                }
            }
        });

        btnMonthlyReport.addActionListener(e -> {
            String m = JOptionPane.showInputDialog(this, "Enter Month (01-12):");
            if (m != null && m.matches("\\d{2}"))
                new PayrollReportFrame("Monthly", m).setVisible(true);
        });

        btnYearlyReport.addActionListener(e -> {
            String yearStr = JOptionPane.showInputDialog(this,
                    "Enter Year to Report (e.g., 2024, 2025):",
                    LocalDate.now().getYear());

            if (yearStr != null && yearStr.matches("\\d{4}")) {
                new PayrollReportFrame("Yearly", yearStr).setVisible(true);
            }
        });
    }

    private void applySecurity() {
        boolean isHR = "HR".equalsIgnoreCase(userRole);
        boolean isPayroll = "PAYROLL".equalsIgnoreCase(userRole);

        btnNew.setVisible(isHR);
        btnUpdate.setVisible(isHR);
        btnDelete.setVisible(isHR);
        btnMonthlyReport.setVisible(isPayroll);
        btnYearlyReport.setVisible(isPayroll);
        btnView.setVisible(true); // Always visible
    }

    private void loadData() {
        DefaultTableModel model = (DefaultTableModel) employeeTable.getModel();
        model.setRowCount(0);
        for (Employee e : dao.getAllEmployees()) {
            if ("EMPLOYEE".equalsIgnoreCase(userRole)) {
                model.addRow(new Object[] { e.getLastName(), e.getFirstName(), e.getPosition(), e.getSupervisor(),
                        e.getStatus() });
            } else {
                model.addRow(new Object[] { e.getEmployeeNumber(), e.getLastName(), e.getFirstName(), e.getSssNumber(),
                        e.getPhilhealthNumber(), e.getPosition(), e.getStatus() });
            }
        }
    }

    private Employee findEmployeeById(String id) {
        return dao.getAllEmployees().stream().filter(e -> e.getEmployeeNumber().equals(id)).findFirst().orElse(null);
    }

    private Employee getSelectedEmployee() {
        int row = employeeTable.getSelectedRow();
        if (row == -1)
            return null;
        if ("EMPLOYEE".equalsIgnoreCase(userRole)) {
            String lName = (String) employeeTable.getValueAt(row, 0);
            String fName = (String) employeeTable.getValueAt(row, 1);
            return dao.getAllEmployees().stream()
                    .filter(e -> e.getLastName().equals(lName) && e.getFirstName().equals(fName)).findFirst()
                    .orElse(null);
        }
        return findEmployeeById((String) employeeTable.getValueAt(row, 0));
    }

    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        if (btn != btnLogout)
            btn.setPreferredSize(new Dimension(160, 40));
    }
}