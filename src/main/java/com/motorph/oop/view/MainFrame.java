package com.motorph.oop.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Cursor;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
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
import javax.swing.ListSelectionModel;

import com.motorph.oop.controller.EmployeeController;
import com.motorph.oop.controller.LeaveRequestController;
import com.motorph.oop.model.Employee;

public class MainFrame extends JFrame {

    private JTable employeeTable;
    // private EmployeeDao dao = new EmployeeDao();
    private EmployeeController controller = new EmployeeController();

    private JButton btnUpdate, btnDelete, btnNew, btnView, btnLogout;
    private JButton btnMonthlyReport, btnYearlyReport;
    private JButton btnManageLeaves, btnSubmitLeave;
    private JButton btnReports;

    private String userRole;
    private String loggedInId;
    private LeaveRequestController leaveController = new LeaveRequestController();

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

        JPanel headerPanel = createHeaderPanel();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));

        // RBAC: Employee Table - HR/Admin ONLY
        if (hasFullEmployeeAccess()) {
            setupEmployeeTable();
            JScrollPane employeeScrollPane = new JScrollPane(employeeTable);
            tabbedPane.addTab("👥 Employee Records", employeeScrollPane);
        }

        // IT Audit Tab - IT/Admin ONLY
        if (hasITAccess()) {
            JPanel itAuditPanel = createITAuditPanel();
            tabbedPane.addTab("🔧 IT Audit", itAuditPanel);
        }

        addAttendanceTab(tabbedPane);
        addLeaveHistoryTab(tabbedPane);
        addPayrollTab(tabbedPane);

        JPanel actionPanel = createButtonPanel();

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        setupListeners();
    }

    // IT/Admin access check
    private boolean hasITAccess() {
        return "IT".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);
    }

    // Audit Placeholder Panel
    private JPanel createITAuditPanel() {
        JPanel itPanel = new JPanel(new BorderLayout(20, 20));
        itPanel.setBackground(Color.WHITE);
        itPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("🔧 IT Audit Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(new Color(52, 152, 219));
        itPanel.add(titleLabel, BorderLayout.NORTH);

        // Content area
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel infoLabel = new JLabel(
                "<html><h2>IT Audit Module</h2>" +
                        "<p>✅ <b>Accessible for IT users</b> and Admin only</p>" +
                        "<p>🔍 System audit logs, security monitoring, and IT compliance tools " +
                        "will be available here.</p>" +
                        "<p>⚠️ <i>Coming Soon - Under Development</i></p></html>",
                SwingConstants.CENTER);
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        infoLabel.setForeground(new Color(52, 73, 94));
        contentPanel.add(infoLabel);

        itPanel.add(contentPanel, BorderLayout.CENTER);

        // IT Audit Button (placeholder)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);

        JButton btnITAudit = new JButton("🚀 IT Audit");
        styleButton(btnITAudit, new Color(231, 76, 60)); // Red theme for IT
        btnITAudit.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnITAudit.setPreferredSize(new Dimension(200, 50));

        btnITAudit.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                    this,
                    "🔧 IT Audit Module\n\n" +
                            "• System Log Analysis\n" +
                            "• Security Audit Reports\n" +
                            "• User Activity Monitoring\n" +
                            "• Compliance Checks\n\n" +
                            "👤 Current User: " + userRole + " (" + loggedInId + ")\n" +
                            "⏳ Feature coming soon!",
                    "IT Audit - Under Development",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        buttonPanel.add(btnITAudit);
        itPanel.add(buttonPanel, BorderLayout.SOUTH);

        return itPanel;
    }

    // RBAC: HR/Admin only see full employee table
    private boolean hasFullEmployeeAccess() {
        return "HR".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);
    }

    private void addLeaveHistoryTab(JTabbedPane tabbedPane) {
        // ALL except ADMIN can access leave requests
        if (!"ADMIN".equalsIgnoreCase(userRole)) {
            LeaveHistoryPanel historyPanel = leaveController.createLeaveHistoryPanel(loggedInId);
            String tabTitle = isLimitedAccessUser() ? "📋 My Leave History" : "📋 Leave Requests";
            tabbedPane.addTab(tabTitle, historyPanel);
        }
    }

    // Check if limited access user (Employee/IT only)
    private boolean isLimitedAccessUser() {
        return "EMPLOYEE".equalsIgnoreCase(userRole) || "IT".equalsIgnoreCase(userRole);
    }

    // ALL employees (incl HR/Payroll/IT) can submit leaves
    private boolean canSubmitLeave() {
        return !"ADMIN".equalsIgnoreCase(userRole);
    }

    private JPanel createHeaderPanel() {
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

        return headerPanel;
    }

    private void setupEmployeeTable() {
        String[] cols = {
                "ID", "Last Name", "First Name", "SSS #",
                "PhilHealth #", "Position", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        employeeTable = new JTable(model);
        employeeTable.setRowHeight(30);
        employeeTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void addAttendanceTab(JTabbedPane tabbedPane) {
        try {
            AttendancePanel attendancePanel = new AttendancePanel(loggedInId, userRole);
            tabbedPane.addTab("⏰ Attendance Tracking", attendancePanel);
        } catch (Exception e) {
            JPanel errorPanel = new JPanel();
            errorPanel.add(new JLabel("Attendance feature temporarily unavailable"));
            tabbedPane.addTab("⏰ Attendance", errorPanel);
        }
    }

    private void addPayrollTab(JTabbedPane tabbedPane) {
        boolean canViewPayroll = "PAYROLL".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);

        if (canViewPayroll) {
            JPanel payrollPanel = new JPanel(new BorderLayout());
            payrollPanel.add(
                    new JLabel("Payroll Reports - Coming Soon", SwingConstants.CENTER),
                    BorderLayout.CENTER);
            tabbedPane.addTab("💰 Payroll Reports", payrollPanel);
        }
    }

    private JPanel createButtonPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));

        btnNew = new JButton("Add Employee");
        btnUpdate = new JButton("Update Record");
        btnDelete = new JButton("Delete Record");

        JButton btnPayrollView = new JButton("View Payroll");
        styleButton(btnPayrollView, new Color(155, 89, 182));
        btnPayrollView.addActionListener(e -> new PayrollEmployeeViewFrame(userRole, loggedInId).setVisible(true));
        actionPanel.add(btnPayrollView);

        btnMonthlyReport = new JButton("Monthly Report");
        btnYearlyReport = new JButton("Yearly Report");

        btnReports = new JButton("Reports");
        styleButton(btnReports, new Color(52, 152, 219));

        String viewText = getProfileButtonText();
        btnView = new JButton(viewText);

        btnManageLeaves = new JButton("Manage Leaves");
        btnSubmitLeave = new JButton("Leave Request");

        styleButton(btnNew, new Color(39, 174, 96));
        styleButton(btnView, new Color(142, 68, 173));
        styleButton(btnUpdate, new Color(41, 128, 185));
        styleButton(btnDelete, new Color(192, 57, 43));
        styleButton(btnMonthlyReport, new Color(52, 73, 94));
        styleButton(btnYearlyReport, new Color(22, 160, 133));
        styleButton(btnManageLeaves, new Color(230, 126, 34));
        styleButton(btnSubmitLeave, new Color(46, 204, 113));

        actionPanel.add(btnNew);
        actionPanel.add(btnView);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnMonthlyReport);
        actionPanel.add(btnYearlyReport);
        actionPanel.add(btnReports);
        actionPanel.add(btnManageLeaves);
        actionPanel.add(btnSubmitLeave);

        return actionPanel;
    }

    private String getProfileButtonText() {
        return switch (userRole.toUpperCase()) {
            case "EMPLOYEE", "IT" -> "My Profile";
            // case "PAYROLL" -> "💰 View Payroll Profiles";
            case "HR", "ADMIN" -> "Profiles";
            default -> "Profile";
        };
    }

    private void setupListeners() {
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        btnView.addActionListener(e -> handleViewAction());
        btnNew.addActionListener(e -> handleNewAction());
        btnUpdate.addActionListener(e -> handleUpdateAction());
        btnDelete.addActionListener(e -> handleDeleteAction());

        btnMonthlyReport.addActionListener(e -> handleMonthlyReportAction());
        btnYearlyReport.addActionListener(e -> handleYearlyReportAction());

        btnReports.addActionListener(e -> new ReportCenterFrame().setVisible(true));

        btnManageLeaves.addActionListener(e -> {
            new LeaveManagementFrame(loggedInId, userRole).setVisible(true);
        });

        btnSubmitLeave.addActionListener(e -> handleSubmitLeaveAction());
    }

    private void handleSubmitLeaveAction() {
        if (canSubmitLeave()) {
            LeaveRequestFormDialog dialog = leaveController.createLeaveRequestDialog(this, loggedInId);
            dialog.setVisible(true);
            if (dialog.isSubmitted()) {
                JOptionPane.showMessageDialog(this, "✅ Leave request submitted successfully!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Admin users cannot submit leave requests.",
                    "Access Denied", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleViewAction() {
        if (isLimitedAccessUser()) {
            // EMPLOYEE/IT: Own profile only
            Employee myProfile = controller.findEmployeeById(loggedInId);
            if (myProfile != null) {
                new EmployeeDetailFrame(myProfile, userRole, loggedInId).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Profile not found.");
            }
        } else if ("PAYROLL".equalsIgnoreCase(userRole)) {
            // PAYROLL: Select from table for payroll view
            Employee selected = getSelectedEmployee();
            if (selected != null) {
                new EmployeeDetailFrame(selected, userRole, loggedInId).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an employee from payroll view.");
            }
        } else {
            // HR/ADMIN: Full employee management
            Employee selected = getSelectedEmployee();
            if (selected != null) {
                new EmployeeDetailFrame(selected, userRole, loggedInId).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an employee.");
            }
        }
    }

    private void handleNewAction() {

        EmployeeFormDialog dialog = new EmployeeFormDialog(this, null,
                "Register New Employee", controller);

        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            loadData();
            JOptionPane.showMessageDialog(this,
                    "New employee added successfully!");
        }
    }

    private void handleUpdateAction() {

        Employee selected = getSelectedEmployee();

        if (selected != null) {

            EmployeeFormDialog dialog = new EmployeeFormDialog(
                    this,
                    selected,
                    "Update Employee Record",
                    controller);

            dialog.setVisible(true);

            if (dialog.isConfirmed()) {

                loadData();

                JOptionPane.showMessageDialog(this,
                        "Employee record updated successfully!");
            }
        }
    }

    private void handleDeleteAction() {

        Employee selected = getSelectedEmployee();

        if (selected != null) {

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete " + selected.getFullName() + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {

                controller.deleteEmployee(
                        selected.getEmployeeNumber());

                loadData();
            }
        }
    }

    private void handleMonthlyReportAction() {
        String m = JOptionPane.showInputDialog(this, "Enter Month (01-12):");
        if (m != null && m.matches("\\d{2}")) {
            new PayrollReportFrame("Monthly", m).setVisible(true);
        }
    }

    private void handleYearlyReportAction() {
        String yearStr = JOptionPane.showInputDialog(
                this, "Enter Year:", LocalDate.now().getYear());
        if (yearStr != null && yearStr.matches("\\d{4}")) {
            new PayrollReportFrame("Yearly", yearStr).setVisible(true);
        }
    }

    // Admin gets HR + Payroll capabilities
    private void applySecurity() {
        boolean isHRorAdmin = "HR".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);
        boolean isPayrollOrAdmin = "PAYROLL".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);

        // Employee CRUD: HR/Admin ONLY
        btnNew.setVisible(isHRorAdmin);
        btnUpdate.setVisible(isHRorAdmin);
        btnDelete.setVisible(isHRorAdmin);

        // Payroll reports: Payroll/Admin ONLY
        btnMonthlyReport.setVisible(isPayrollOrAdmin);
        btnYearlyReport.setVisible(isPayrollOrAdmin);

        // Leave Management: HR/Admin ONLY
        btnManageLeaves.setVisible(isHRorAdmin);

        // Submit Leave: ALL employees (HR/Payroll/IT/Employee) - NOT Admin
        btnSubmitLeave.setVisible(canSubmitLeave());

        // Profile: Always visible (RBAC in handleViewAction)
        btnView.setVisible(true);
    }

    private void loadData() {

        if (employeeTable == null)
            return;

        DefaultTableModel model = (DefaultTableModel) employeeTable.getModel();

        model.setRowCount(0);

        for (Employee e : controller.getAllEmployees()) {

            model.addRow(new Object[] {
                    e.getEmployeeNumber(),
                    e.getLastName(),
                    e.getFirstName(),
                    e.getSssNumber(),
                    e.getPhilhealthNumber(),
                    e.getPosition(),
                    e.getStatus()
            });
        }
    }

    private Employee findEmployeeById(String id) {
        return controller.findEmployeeById(id);
    }

    private Employee getSelectedEmployee() {
        if (employeeTable == null)
            return null;

        int row = employeeTable.getSelectedRow();
        if (row == -1)
            return null;

        String empId = (String) employeeTable.getValueAt(row, 0);
        return findEmployeeById(empId);
    }

    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (btn != btnLogout) {
            btn.setPreferredSize(new Dimension(160, 40));
        }
    }
}
