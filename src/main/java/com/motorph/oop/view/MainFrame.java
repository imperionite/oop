package com.motorph.oop.view;

import com.motorph.oop.dao.IEmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.User;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.IAuthService;
import com.motorph.oop.service.AuthServiceImpl;
import com.motorph.oop.service.IPayrollService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Main dashboard for MotorPH HRIS system with Role-Based Access Control (RBAC).
 * Supports three roles: HR (full access), PAYROLL (calculate-only), EMPLOYEE
 * (read-only).
 * * UI Layout:
 * - Header: Company title + user info + logout
 * - Center: Employee table with role-based filtering
 * - Footer: Action buttons with RBAC visibility control
 */
public class MainFrame extends JFrame {

    private static final Color PRIMARY_COLOR = new Color(44, 62, 80);

    private JTable employeeTable;
    private final IEmployeeDao employeeDao;
    private final IPayrollService payrollService;
    private final User currentUser;

    // Action buttons with RBAC control
    private JButton btnUpdate, btnDelete, btnNew, btnView, btnLogout;
    private JButton btnCalculatePayroll, btnReports;

    /**
     * Constructs main dashboard with dependency injection.
     * * @param user authenticated user with role (HR/PAYROLL/EMPLOYEE)
     * 
     * @param dao     employee data access object
     * @param service payroll calculation service
     */
    public MainFrame(User user, IEmployeeDao dao, IPayrollService service) {
        this.currentUser = user;
        this.employeeDao = dao;
        this.payrollService = service;

        setupUI();
        loadData();
        applySecurity();
    }

    /**
     * Initializes complete UI structure and components.
     * Calls: initializeFrame() -> createHeaderPanel() -> createEmployeeTable()
     * -> createActionPanel() -> setupEventListeners()
     */
    private void setupUI() {
        initializeFrame();
        createHeaderPanel();
        createEmployeeTable();
        createActionPanel();
        setupEventListeners();
    }

    /**
     * Configures main window properties and layout.
     * Sets title with current user role, size 1200x700, centered.
     */
    private void initializeFrame() {
        setTitle("MotorPH HRIS | " + currentUser.getRole() + " Portal");
        setSize(1200, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    /**
     * Creates header panel with company branding and user info.
     * Layout: Title (WEST) | User Info + Logout (EAST)
     */
    private void createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("MOTORPH SYSTEM");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        String welcomeMsg = String.format(
                "<html><div style='text-align: right;'>Welcome, %s<br><small>Role: %s</small></div></html>",
                currentUser.getUsername(), currentUser.getRole());
        JLabel lblUser = new JLabel(welcomeMsg);
        lblUser.setForeground(Color.LIGHT_GRAY);

        btnLogout = new JButton("Logout");

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(lblUser);
        rightPanel.add(btnLogout);

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Creates non-editable employee table with fixed columns.
     * Columns: ID, Last Name, First Name, Position, Status
     */
    private void createEmployeeTable() {
        String[] columns = { "ID", "Last Name", "First Name", "Position", "Status" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Read-only table
            }
        };

        employeeTable = new JTable(model);
        employeeTable.setRowHeight(30);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(employeeTable), BorderLayout.CENTER);
    }

    /**
     * Creates action button panel with role-based separators.
     * Layout: View | Calculate | [VERTICAL LINE] | Add | Update | Delete | Reports
     */
    private void createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));

        btnView = new JButton("View Profile");
        btnNew = new JButton("Add New");
        btnUpdate = new JButton("Update Record");
        btnDelete = new JButton("Delete");
        btnCalculatePayroll = new JButton("Calculate Payroll");
        btnReports = new JButton("Reports");

        // Add left group: View + Calculate
        actionPanel.add(btnView);
        actionPanel.add(btnCalculatePayroll);

        // Add vertical separator (FIXED)
        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setPreferredSize(new Dimension(2, 20));
        separator.setForeground(Color.GRAY);
        actionPanel.add(separator);

        // Add right group: CRUD + Reports
        actionPanel.add(btnNew);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnDelete);
        actionPanel.add(btnReports);

        add(actionPanel, BorderLayout.SOUTH);
    }

    /**
     * Applies Role-Based Access Control (RBAC) to UI elements.
     * * HR Role: Full access except payroll reports
     * PAYROLL Role: Calculate payroll only, no employee CRUD
     * EMPLOYEE Role: Read-only own profile + personal payslip
     */
    private void applySecurity() {
        String role = currentUser.getRole().toUpperCase();

        switch (role) {
            case "HR":
                btnCalculatePayroll.setVisible(false);
                btnReports.setVisible(false);
                break;
            case "PAYROLL":
                btnNew.setVisible(false);
                btnUpdate.setVisible(false);
                btnDelete.setVisible(false);
                break;
            case "EMPLOYEE":
                btnNew.setVisible(false);
                btnUpdate.setVisible(false);
                btnDelete.setVisible(false);
                btnReports.setVisible(false);
                btnCalculatePayroll.setText("My Payslip");
                break;
        }
    }

    /**
     * Loads employee data into table with role-based filtering.
     * EMPLOYEE role: Shows only own record matching employeeId
     * HR/PAYROLL: Shows all employees
     */
    private void loadData() {
        DefaultTableModel model = (DefaultTableModel) employeeTable.getModel();
        model.setRowCount(0);

        List<Employee> allEmployees = employeeDao.getAllEmployees();

        // Safety check to prevent NullPointer if DAO returns null
        if (allEmployees == null)
            return;

        List<Employee> visibleEmployees;

        if ("EMPLOYEE".equalsIgnoreCase(currentUser.getRole())) {
            visibleEmployees = allEmployees.stream()
                    .filter(e -> e.getEmployeeNumber() != null &&
                            e.getEmployeeNumber().equals(currentUser.getEmployeeId()))
                    .collect(Collectors.toList());
        } else {
            visibleEmployees = allEmployees;
        }

        for (Employee employee : visibleEmployees) {
            model.addRow(new Object[] {
                    employee.getEmployeeNumber(),
                    employee.getLastName(),
                    employee.getFirstName(),
                    employee.getPosition(),
                    employee.getStatus()
            });
        }
    }

    /**
     * Configures all button event listeners.
     * Logout: Closes current frame and returns to Login screen.
     * Calculate: Selected employee payslip preview.
     */
    private void setupEventListeners() {
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Are you sure you want to logout?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Close the dashboard
                this.dispose();

                // Return to Login Screen (Lead Workaround)
                SwingUtilities.invokeLater(() -> {
                    IAuthService authService = new AuthServiceImpl();
                    new LoginFrame(authService, employeeDao, payrollService).setVisible(true);
                });

                System.out.println(">>> System: Session ended for " + currentUser.getUsername());
            }
        });

        btnCalculatePayroll.addActionListener(e -> calculatePayrollForSelected());
    }

    /**
     * Calculates and displays payslip for selected employee.
     * Validates row selection before processing.
     */
    private void calculatePayrollForSelected() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select an employee from the table.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String employeeId = employeeTable.getValueAt(selectedRow, 0).toString();
        Employee selectedEmployee = employeeDao.findById(employeeId);

        if (selectedEmployee == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.");
            return;
        }

        // Delegate to payroll service (Member 2 implementation)
        Payslip payslip = payrollService.calculateNetPay(selectedEmployee, 160.0);
        showPayslipDialog(payslip);
    }

    /**
     * Displays formatted payslip preview dialog.
     * * @param payslip calculated payslip data
     */
    private void showPayslipDialog(Payslip payslip) {
        String message = String.format(
                "<html><h3>Payroll Summary</h3>" +
                        "<b>Employee:</b> %s<br>" +
                        "<b>Gross Pay:</b> ₱%.2f<br>" +
                        "<b>Net Pay:</b> ₱%.2f</html>",
                payslip.getEmployeeName(),
                payslip.getGrossSalary(),
                payslip.getNetPay());

        JOptionPane.showMessageDialog(
                this, message,
                "Payslip Preview",
                JOptionPane.INFORMATION_MESSAGE);
    }
}