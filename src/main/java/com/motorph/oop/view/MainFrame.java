package com.motorph.oop.view;

import com.motorph.oop.dao.IEmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.HRUser;
import com.motorph.oop.model.PayrollUser;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.model.RegularEmployee;
import com.motorph.oop.model.User;
import com.motorph.oop.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.awt.*;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application frame for the MotorPH Payroll System.
 * Handles role-based UI for Employee, HR, and Payroll users.
 * Provides employee management, payslip generation, and profile viewing.
 */
public class MainFrame extends JFrame {

    // Core application services
    private User currentUser;
    private IEmployeeDao employeeDao;
    private IPayrollService payrollService;
    private IAttendanceService attendanceService;

    // UI state management
    private boolean isUpdatingTable = false;

    // UI Components
    private JTabbedPane tabbedPane;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // Formatting utilities
    private static final DecimalFormat DF = new DecimalFormat("##,##0.00");

    /**
     * Constructor - Initializes the main frame with dependency injection.
     * Sets up UI, role-based tabs, and loads employee data.
     */
    public MainFrame(User user, IEmployeeDao employeeDao, IPayrollService payrollService,
            IAuthorizationService authService, IAttendanceService attendanceService) {
        this.currentUser = user;
        this.employeeDao = employeeDao;
        this.payrollService = payrollService;
        this.attendanceService = attendanceService;
        initUI();
        setupRoleBasedUI();
        loadAllEmployees();

        // Auto-detect user type from employee position
        Employee emp = employeeDao.findById(currentUser.getEmployeeId());
        if (emp != null) {
            String role = emp.getPosition().toLowerCase().contains("hr") ? "HR"
                    : emp.getPosition().toLowerCase().contains("payroll") ? "PAYROLL" : "EMPLOYEE";
            System.out.println("Detected User Role: " + role + " (Position: " + emp.getPosition() + ")");
        }
    }

    // ========================================
    // UI INITIALIZATION METHODS
    // ========================================

    /**
     * Initializes the main UI components including title, size, and toolbar.
     */
    private void initUI() {
        setTitle("MotorPH Payroll System - " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // TOP TOOLBAR with LOGOUT
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JLabel userLabel = new JLabel("Logged in as: " + currentUser.getUsername());
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        toolbar.add(userLabel);
        toolbar.add(Box.createHorizontalGlue());
        toolbar.add(logoutBtn);

        tabbedPane = new JTabbedPane();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(toolbar, BorderLayout.NORTH);
        getContentPane().add(tabbedPane, BorderLayout.CENTER);
    }

    /**
     * Configures tabs based on user role (Employee/HR/Payroll).
     */
    private void setupRoleBasedUI() {
        // ALL USERS get Profile tab FIRST
        addProfileTab();

        // EMPLOYEE role - simple payslip only
        if (currentUser.isEmployee()) {
            addEmployeeTab();
        }
        // HR role - Employee management + own payslip
        else if (currentUser.isHR()) {
            addHRTabs();
        }
        // PAYROLL role - Full access
        else if (currentUser.isPayroll()) {
            addPayrollTabs();
        }
    }

    /**
     * Adds the user's profile tab showing complete employee information.
     */
    private void addProfileTab() {
        if (employeeDao == null) {
            System.err.println("employeeDao is null - services not injected");
            return;
        }

        Employee emp = employeeDao.findById(currentUser.getEmployeeId());
        JPanel profilePanel = new JPanel(new BorderLayout());
        JTextArea profileText = new JTextArea();
        profileText.setEditable(false);
        profileText.setFont(new Font("Monospaced", Font.PLAIN, 12));

        profileText.append("=== EMPLOYEE FULL PROFILE ===\n\n");

        if (emp == null) {
            profileText.append("   Profile not found: " + currentUser.getEmployeeId() + "\n");
            profileText.append("   Contact HR to add your employee record\n");
            profileText.append("   Current User: " + currentUser.getUsername() + "\n");
            profileText.append("   Employee ID: " + currentUser.getEmployeeId() + "\n");
        } else {
            // SHOW ALL 19 FIELDS
            profileText.append("Employee #: " + emp.getEmployeeNumber() + "\n");
            profileText.append("Name: " + emp.getLastName() + ", " + emp.getFirstName() + "\n");
            profileText.append("Birthday: " + emp.getBirthday() + "\n");
            profileText.append("Address: " + emp.getAddress() + "\n");
            profileText.append("Phone: " + emp.getPhoneNumber() + "\n");
            profileText.append("SSS #: " + emp.getSssNumber() + "\n");
            profileText.append("PhilHealth #: " + emp.getPhilhealthNumber() + "\n");
            profileText.append("TIN #: " + emp.getTinNumber() + "\n");
            profileText.append("Pag-IBIG #: " + emp.getPagibigNumber() + "\n");
            profileText.append("Status: " + emp.getStatus() + "\n");
            profileText.append("Position: " + emp.getPosition() + "\n");
            profileText.append("Supervisor: " + emp.getSupervisor() + "\n");
            profileText.append("Basic Salary: ₱" + DF.format(emp.getBasicSalary()) + "\n");
            profileText.append("Rice Subsidy: ₱" + DF.format(emp.getRiceSubsidy()) + "\n");
            profileText.append("Phone Allowance: ₱" + DF.format(emp.getPhoneAllowance()) + "\n");
            profileText.append("Clothing Allowance: ₱" + DF.format(emp.getClothingAllowance()) + "\n");
            profileText.append("Gross Semi-monthly: ₱" + DF.format(emp.getGrossSemiMonthly()) + "\n");
            profileText.append("Hourly Rate: ₱" + DF.format(emp.getHourlyRate()) + "\n");
            profileText.append("Total Benefits: ₱" + DF.format(emp.getTotalBenefits()) + "\n");
        }

        profilePanel.add(new JScrollPane(profileText), BorderLayout.CENTER);
        tabbedPane.addTab("My Profile", profilePanel);
    }

    /**
     * Adds payslip calculation tab for regular employees.
     */
    private void addEmployeeTab() {
        JPanel empPanel = new JPanel(new BorderLayout());
        JButton calcPayslipBtn = new JButton("Calculate My Payslip");
        calcPayslipBtn.addActionListener(e -> showMonthlyPayslipDialog(currentUser.getEmployeeId()));
        empPanel.add(calcPayslipBtn, BorderLayout.CENTER);
        tabbedPane.addTab("My Payslip", empPanel);
    }

    /**
     * Adds HR-specific tabs: Employee List + personal payslip.
     */
    private void addHRTabs() {
        JPanel listPanel = createEmployeeListPanel();
        tabbedPane.addTab("Employee List", listPanel);

        JPanel hrPayslipPanel = new JPanel(new BorderLayout());
        JButton myPayslipBtn = new JButton("Calculate My Payslip");
        myPayslipBtn.addActionListener(e -> showMonthlyPayslipDialog(currentUser.getEmployeeId()));
        hrPayslipPanel.add(myPayslipBtn, BorderLayout.CENTER);
        tabbedPane.addTab("My Payslip", hrPayslipPanel);
    }

    /**
     * Adds full Payroll tabs: Employee List + batch payslip calculation.
     */
    private void addPayrollTabs() {
        JPanel listPanel = createEmployeeListPanel();
        tabbedPane.addTab("Employee List", listPanel);

        JPanel payrollPanel = new JPanel(new BorderLayout());
        JButton calcAllBtn = new JButton("Calculate Selected Payslip");
        calcAllBtn.addActionListener(e -> calculateSelectedPayslip());
        payrollPanel.add(calcAllBtn, BorderLayout.CENTER);
        tabbedPane.addTab("Payroll", payrollPanel);
    }

    // ========================================
    // EMPLOYEE LIST PANEL METHODS
    // ========================================

    /**
     * Creates the employee list panel with search and CRUD operations (HR only).
     */
    private JPanel createEmployeeListPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel();
        searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> filterEmployees());

        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);

        // HR CRUD buttons
        if (currentUser.isHR()) {
            JButton addBtn = new JButton("Add Employee");
            JButton editBtn = new JButton("Edit Selected");
            JButton deleteBtn = new JButton("Delete Selected");

            addBtn.addActionListener(e -> showAddEmployeeDialog());
            editBtn.addActionListener(e -> showEditEmployeeDialog());
            deleteBtn.addActionListener(e -> showDeleteEmployeeDialog());

            topPanel.add(addBtn);
            topPanel.add(editBtn);
            topPanel.add(deleteBtn);
        }

        tableModel = new DefaultTableModel(
                new String[] { "ID", "Name", "Position", "Status", "Salary" }, 0);
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !isUpdatingTable) { // PREVENT DURING REFRESH
                int row = employeeTable.getSelectedRow();
                if (row >= 0) {
                    String empId = (String) tableModel.getValueAt(row, 0);
                    showEmployeeProfile(empId);
                }
            }
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Loads all employees into the table with formatted salary display.
     */
    private void loadAllEmployees() {
        if (tableModel == null)
            return;

        isUpdatingTable = true; // PREVENT PROFILE POPUP

        // Clear table
        while (tableModel.getRowCount() > 0) {
            tableModel.removeRow(0);
        }

        List<Employee> employees = employeeDao.getAllEmployees();
        System.out.println("Loaded " + employees.size() + " employees");

        for (Employee emp : employees) {
            tableModel.addRow(new Object[] {
                    emp.getEmployeeNumber(),
                    emp.getFullName(),
                    emp.getPosition(),
                    emp.getStatus(),
                    DF.format(emp.getBasicSalary())
            });
        }

        tableModel.fireTableDataChanged();
        employeeTable.revalidate();
        employeeTable.repaint();

        isUpdatingTable = false; // RE-ENABLE
        System.out.println("Table refreshed: " + tableModel.getRowCount() + " rows");
    }

    /**
     * Filters employees by name or employee number.
     */
    private void filterEmployees() {
        if (tableModel == null)
            return;

        tableModel.setRowCount(0);

        String search = searchField.getText().toLowerCase();
        List<Employee> employees = employeeDao.getAllEmployees();

        for (Employee emp : employees) {
            if (emp.getFullName().toLowerCase().contains(search) ||
                    emp.getEmployeeNumber().toLowerCase().contains(search)) {
                tableModel.addRow(new Object[] {
                        emp.getEmployeeNumber(),
                        emp.getFullName(),
                        emp.getPosition(),
                        emp.getStatus(),
                        DF.format(emp.getBasicSalary())
                });
            }
        }

        tableModel.fireTableDataChanged();
    }

    // ========================================
    // PAYSIP GENERATION METHODS
    // ========================================

    /**
     * Shows month selection dialog for payslip calculation.
     */
    private void showMonthlyPayslipDialog(String empId) {
        String[] months = {
                "January 2024", "February 2024", "March 2024", "April 2024", "May 2024", "June 2024",
                "July 2024", "August 2024", "September 2024", "October 2024", "November 2024", "December 2024"
        };

        JComboBox<String> monthCombo = new JComboBox<>(months);
        monthCombo.setSelectedIndex(0);

        Object[] fields = { "Select Month:", monthCombo };

        if (JOptionPane.showConfirmDialog(this, fields, "Calculate Payslip",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String selectedMonth = (String) monthCombo.getSelectedItem();
            showProfessionalPayslip(empId, selectedMonth);
        }
    }

    /**
     * Generates and displays professional formatted payslip.
     */
    private void showProfessionalPayslip(String empId, String selectedMonth) {
        try {
            Employee emp = employeeDao.findById(empId);
            if (emp == null) {
                JOptionPane.showMessageDialog(this, "Employee not found");
                return;
            }

            double payrollHours = getPayrollHours(emp, selectedMonth);
            IPayrollContract userType = createUserType(emp);
            int daysWorked = userType.getDaysWorked(payrollHours);

            Payslip slip = payrollService.calculateNetPay(emp, payrollHours, selectedMonth);

            String[] period = parsePayPeriod(selectedMonth);
            BigDecimal dailyRate = calculateDailyRate(emp);

            String note = (payrollHours == 0.0 && !emp.getStatus().toLowerCase().contains("regular"))
                    ? "Note: No work recorded for this period → No pay, no deductions, no benefits.%n%n"
                    : "";

            String payslipText = String.format(
                    "═══════════════════════════════════════════════════════════════%n" +
                            "                           P A Y S L I P%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "%n" +
                            "Payslip No:           31-%s%n" +
                            "Period Start:         %s%n" +
                            "Period End:           %s%n" +
                            "Employee ID:          %s%n" +
                            "Employee Name:        %s%n" +
                            "Position:             %s%n" +
                            "Payroll Type:         Semi-Monthly%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "%n" +
                            "                    E A R N I N G S%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "Hours Worked          %.1f%n" +
                            "Monthly Rate          ₱%s%n" +
                            "Daily Rate            ₱%s%n" +
                            "Days Worked           %d%n" +
                            "GROSS INCOME          ₱%s%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "%n" +
                            "%s" + // Insert note here
                            "                    B E N E F I T S%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "Rice Subsidy          ₱%s%n" +
                            "Phone Allowance       ₱%s%n" +
                            "Clothing Allowance    ₱%s%n" +
                            "────────────────────────────────%n" +
                            "TOTAL BENEFITS        ₱%s%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "%n" +
                            "                    D E D U C T I O N S%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "SSS Contribution      ₱%s%n" +
                            "PhilHealth            ₱%s%n" +
                            "Pag-IBIG              ₱%s%n" +
                            "Withholding Tax       ₱%s%n" +
                            "────────────────────────────────%n" +
                            "TOTAL DEDUCTIONS      ₱%s%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "%n" +
                            "                    S U M M A R Y%n" +
                            "═══════════════════════════════════════════════════════════════%n" +
                            "Gross Income          ₱%s%n" +
                            "Plus: Benefits        ₱%s%n" +
                            "Less: Deductions      ₱%s%n" +
                            "────────────────────────────────%n" +
                            "TAKE HOME PAY         ₱%s%n" +
                            "═══════════════════════════════════════════════════════════════",
                    selectedMonth.replace(" ", "-"),
                    period[0], period[1],
                    emp.getEmployeeNumber(),
                    emp.getLastName() + ", " + emp.getFirstName(),
                    emp.getPosition(),
                    payrollHours,
                    DF.format(emp.getBasicSalary()),
                    DF.format(dailyRate),
                    daysWorked,
                    DF.format(slip.getGrossSalary()),
                    note,
                    DF.format(emp.getRiceSubsidy()),
                    DF.format(emp.getPhoneAllowance()),
                    DF.format(emp.getClothingAllowance()),
                    DF.format(emp.getTotalBenefits()),
                    DF.format(slip.getSssDeduction()),
                    DF.format(slip.getPhilhealthDeduction()),
                    DF.format(slip.getPagibigDeduction()),
                    DF.format(slip.getTaxDeduction()),
                    DF.format(slip.getTotalDeductions()),
                    DF.format(slip.getGrossSalary()),
                    DF.format(emp.getTotalBenefits()),
                    DF.format(slip.getTotalDeductions()),
                    DF.format(slip.getNetPay()));

            JTextArea area = new JTextArea(payslipText);
            area.setEditable(false);
            area.setFont(new Font("Courier New", Font.BOLD, 13));
            area.setForeground(Color.BLACK);
            area.setBackground(Color.WHITE);
            area.setLineWrap(false);
            area.setWrapStyleWord(false);

            JScrollPane scroll = new JScrollPane(area);
            scroll.setPreferredSize(new Dimension(580, 620));
            scroll.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));

            JOptionPane.showMessageDialog(this, scroll,
                    "Payslip: " + emp.getFullName() + " - " + selectedMonth,
                    JOptionPane.PLAIN_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error generating payslip: " + e.getMessage(),
                    "Payslip Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Calculates payslip for currently selected employee.
     */
    private void calculateSelectedPayslip() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee");
            return;
        }
        String empId = (String) tableModel.getValueAt(row, 0);

        showMonthlyPayslipDialog(empId);
    }

    // ========================================
    // EMPLOYEE CRUD OPERATIONS (HR ONLY)
    // ========================================

    /**
     * Shows detailed employee profile in a non-modal dialog.
     */
    private void showEmployeeProfile(String empId) {
        Employee emp = employeeDao.findById(empId);
        if (emp == null)
            return;

        StringBuilder sb = new StringBuilder("=== FULL EMPLOYEE PROFILE ===\n\n");
        sb.append("Employee #: ").append(emp.getEmployeeNumber()).append("\n");
        sb.append("Name: ").append(emp.getFullName()).append("\n");
        sb.append("Birthday: ").append(emp.getBirthday()).append("\n");
        sb.append("Address: ").append(emp.getAddress()).append("\n");
        sb.append("Phone: ").append(emp.getPhoneNumber()).append("\n");
        sb.append("SSS #: ").append(emp.getSssNumber()).append("\n");
        sb.append("PhilHealth #: ").append(emp.getPhilhealthNumber()).append("\n");
        sb.append("TIN #: ").append(emp.getTinNumber()).append("\n");
        sb.append("Pag-IBIG #: ").append(emp.getPagibigNumber()).append("\n");
        sb.append("Status: ").append(emp.getStatus()).append("\n");
        sb.append("Position: ").append(emp.getPosition()).append("\n");
        sb.append("Supervisor: ").append(emp.getSupervisor()).append("\n");
        sb.append("Basic Salary: ₱").append(DF.format(emp.getBasicSalary())).append("\n");
        sb.append("Rice Subsidy: ₱").append(DF.format(emp.getRiceSubsidy())).append("\n");
        sb.append("Phone Allowance: ₱").append(DF.format(emp.getPhoneAllowance())).append("\n");
        sb.append("Clothing Allowance: ₱").append(DF.format(emp.getClothingAllowance())).append("\n");
        sb.append("Gross Semi-monthly: ₱").append(DF.format(emp.getGrossSemiMonthly())).append("\n");
        sb.append("Hourly Rate: ₱").append(DF.format(emp.getHourlyRate())).append("\n");

        // NON-MODAL DIALOG - Closes when clicked away
        JDialog profileDialog = new JDialog(this, "Employee Profile", false); // false = NON-MODAL
        profileDialog.setSize(450, 500);
        profileDialog.setLocationRelativeTo(this);

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> profileDialog.dispose());

        profileDialog.getContentPane().setLayout(new BorderLayout());
        profileDialog.getContentPane().add(new JScrollPane(textArea), BorderLayout.CENTER);
        profileDialog.getContentPane().add(closeBtn, BorderLayout.SOUTH);

        profileDialog.setVisible(true);
    }

    /**
     * Shows add employee dialog with 19-field form.
     * Automatically creates user account upon successful addition.
     */
    private void showAddEmployeeDialog() {
        JTextField employeeNumberField = new JTextField();
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField birthdayField = new JTextField("2000-01-01");
        JTextField addressField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField sssField = new JTextField();
        JTextField philhealthField = new JTextField();
        JTextField tinField = new JTextField();
        JTextField pagibigField = new JTextField();
        JTextField statusField = new JTextField("Probationary");
        JTextField positionField = new JTextField();
        JTextField supervisorField = new JTextField("");
        JTextField basicSalaryField = new JTextField("25000");
        JTextField riceSubsidyField = new JTextField("1500");
        JTextField phoneAllowanceField = new JTextField("2000");
        JTextField clothingAllowanceField = new JTextField("1000");
        JTextField grossSemiMonthlyField = new JTextField("27500");
        JTextField hourlyRateField = new JTextField("150");

        // Scrollable panel for 19 fields
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Employee Number *"));
        panel.add(employeeNumberField);
        panel.add(new JLabel("First Name *"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name *"));
        panel.add(lastNameField);
        panel.add(new JLabel("Birthday:"));
        panel.add(birthdayField);
        panel.add(new JLabel("Address:"));
        panel.add(addressField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("SSS #:"));
        panel.add(sssField);
        panel.add(new JLabel("PhilHealth #:"));
        panel.add(philhealthField);
        panel.add(new JLabel("TIN #:"));
        panel.add(tinField);
        panel.add(new JLabel("Pag-IBIG #:"));
        panel.add(pagibigField);
        panel.add(new JLabel("Status:"));
        panel.add(statusField);
        panel.add(new JLabel("Position *"));
        panel.add(positionField);
        panel.add(new JLabel("Supervisor:"));
        panel.add(supervisorField);
        panel.add(new JLabel("Basic Salary *"));
        panel.add(basicSalaryField);
        panel.add(new JLabel("Rice Subsidy:"));
        panel.add(riceSubsidyField);
        panel.add(new JLabel("Phone Allowance:"));
        panel.add(phoneAllowanceField);
        panel.add(new JLabel("Clothing Allowance:"));
        panel.add(clothingAllowanceField);
        panel.add(new JLabel("Gross Semi-Monthly:"));
        panel.add(grossSemiMonthlyField);
        panel.add(new JLabel("Hourly Rate:"));
        panel.add(hourlyRateField);

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setPreferredSize(new Dimension(500, 450));

        if (JOptionPane.showConfirmDialog(this, scroll, "Add Employee (All * required)",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            // ONLY 4 REQUIRED FIELDS - NO SUPERVISOR CHECK
            if (employeeNumberField.getText().trim().isEmpty() ||
                    firstNameField.getText().trim().isEmpty() ||
                    lastNameField.getText().trim().isEmpty() ||
                    positionField.getText().trim().isEmpty() ||
                    basicSalaryField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID, Name, Position, Salary REQUIRED!");
                return;
            }

            try {
                RegularEmployee emp = new RegularEmployee();
                emp.setEmployeeNumber(employeeNumberField.getText().trim());
                emp.setFirstName(firstNameField.getText().trim());
                emp.setLastName(lastNameField.getText().trim());
                emp.setBirthday(birthdayField.getText().trim());
                emp.setAddress(addressField.getText().trim());
                emp.setPhoneNumber(phoneField.getText().trim());
                emp.setSssNumber(sssField.getText().trim());
                emp.setPhilhealthNumber(philhealthField.getText().trim());
                emp.setTinNumber(tinField.getText().trim());
                emp.setPagibigNumber(pagibigField.getText().trim());
                emp.setStatus(statusField.getText().trim());
                emp.setPosition(positionField.getText().trim());
                emp.setSupervisor(supervisorField.getText().trim()); // ANY TEXT OK
                emp.setBasicSalary(new BigDecimal(basicSalaryField.getText().trim()));
                emp.setRiceSubsidy(new BigDecimal(riceSubsidyField.getText().trim()));
                emp.setPhoneAllowance(new BigDecimal(phoneAllowanceField.getText().trim()));
                emp.setClothingAllowance(new BigDecimal(clothingAllowanceField.getText().trim()));
                emp.setGrossSemiMonthly(new BigDecimal(grossSemiMonthlyField.getText().trim()));
                emp.setHourlyRate(new BigDecimal(hourlyRateField.getText().trim()));

                if (employeeDao.findById(emp.getEmployeeNumber()) != null) {
                    JOptionPane.showMessageDialog(this, "Employee ID already exists!");
                    return;
                }

                // After employeeDao.addEmployee(emp);
                employeeDao.addEmployee(emp);
                loadAllEmployees();

                // CREATE USER ACCOUNT DIRECTLY
                createUserAccount(emp.getEmployeeNumber(), emp.getFirstName(), emp.getLastName());

                JOptionPane.showMessageDialog(this,
                        "SUCCESS!\n" +
                                "Employee ID: " + emp.getEmployeeNumber() + "\n" +
                                "Username: user-" + emp.getEmployeeNumber() + "\n" +
                                "Password: password123\n" +
                                "User account created in credentials.csv!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "ERROR: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Shows edit employee dialog with pre-filled current values.
     */
    private void showEditEmployeeDialog() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee first");
            return;
        }

        String empId = (String) tableModel.getValueAt(row, 0);
        Employee emp = employeeDao.findById(empId);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Employee not found");
            return;
        }

        JTextField firstNameField = new JTextField(emp.getFirstName() != null ? emp.getFirstName() : "");
        JTextField lastNameField = new JTextField(emp.getLastName() != null ? emp.getLastName() : "");
        JTextField positionField = new JTextField(emp.getPosition() != null ? emp.getPosition() : "");
        JTextField statusField = new JTextField(emp.getStatus() != null ? emp.getStatus() : "Regular");
        JTextField supervisorField = new JTextField(emp.getSupervisor() != null ? emp.getSupervisor() : "");
        JTextField phoneField = new JTextField(emp.getPhoneNumber() != null ? emp.getPhoneNumber() : "");
        JTextField addressField = new JTextField(emp.getAddress() != null ? emp.getAddress() : "");
        JTextField birthdayField = new JTextField(emp.getBirthday() != null ? emp.getBirthday() : "");
        JTextField basicSalaryField = new JTextField(emp.getBasicSalary().toPlainString());
        JTextField hourlyRateField = new JTextField(emp.getHourlyRate().toPlainString());

        Object[] fields = {
                "First Name *:", firstNameField,
                "Last Name *:", lastNameField,
                "Position *:", positionField,
                "Status:", statusField,
                "Supervisor:", supervisorField,
                "Phone:", phoneField,
                "Address:", addressField,
                "Birthday:", birthdayField,
                "Basic Salary:", basicSalaryField,
                "Hourly Rate:", hourlyRateField
        };

        if (JOptionPane.showConfirmDialog(this, fields, "Edit Employee",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty()
                    || positionField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "First Name, Last Name, Position REQUIRED!");
                return;
            }

            try {
                emp.setFirstName(firstNameField.getText().trim());
                emp.setLastName(lastNameField.getText().trim());
                emp.setPosition(positionField.getText().trim());
                emp.setStatus(statusField.getText().trim());
                emp.setSupervisor(supervisorField.getText().trim());
                emp.setPhoneNumber(phoneField.getText().trim());
                emp.setAddress(addressField.getText().trim());
                emp.setBirthday(birthdayField.getText().trim());
                emp.setBasicSalary(safeParseBigDecimal(basicSalaryField.getText().trim(), emp.getBasicSalary()));
                emp.setHourlyRate(safeParseBigDecimal(hourlyRateField.getText().trim(), emp.getHourlyRate()));

                // Replace the entire try block ENDING:
                employeeDao.updateEmployee(emp);

                // BULLETPROOF REFRESH + SELECT ROW
                loadAllEmployees();

                // Find and select updated row
                int updatedRow = -1;
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    if (tableModel.getValueAt(i, 0).equals(emp.getEmployeeNumber())) {
                        updatedRow = i;
                        break;
                    }
                }
                if (updatedRow >= 0) {
                    employeeTable.setRowSelectionInterval(updatedRow, updatedRow);
                    employeeTable.scrollRectToVisible(employeeTable.getCellRect(updatedRow, 0, true));
                }

                JOptionPane.showMessageDialog(this, "Employee updated successfully!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Shows confirmation dialog and deletes selected employee + user account.
     */
    private void showDeleteEmployeeDialog() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee!");
            return;
        }

        String employeeId = tableModel.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete employee " + employeeId + "?\nThis will remove BOTH employee record AND user account.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // 1. Delete from employees.csv
            employeeDao.deleteEmployee(employeeId);

            // 2. Delete from credentials.csv
            deleteUserAccount(employeeId);

            // 3. Refresh table
            loadAllEmployees();

            JOptionPane.showMessageDialog(this, "Employee and user account deleted!");
        }
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    /**
     * Safely parses BigDecimal from text input with fallback to default value.
     */
    private BigDecimal safeParseBigDecimal(String text, BigDecimal defaultValue) {
        if (text == null || text.trim().isEmpty())
            return defaultValue;
        String clean = text.trim().replaceAll("[^0-9.-]", "");
        if (clean.isEmpty())
            return defaultValue;
        try {
            return new BigDecimal(clean);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Calculates daily rate from basic salary (divided by 22 working days).
     */
    private BigDecimal calculateDailyRate(Employee emp) {
        return emp.getBasicSalary().divide(BigDecimal.valueOf(22), 2, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Parses selected month string into semi-monthly pay period dates.
     */
    private String[] parsePayPeriod(String monthYear) {
        String[] parts = monthYear.split(" ");
        String monthNum = switch (parts[0]) {
            case "January" -> "01";
            case "February" -> "02";
            case "March" -> "03";
            case "April" -> "04";
            case "May" -> "05";
            case "June" -> "06";
            case "July" -> "07";
            case "August" -> "08";
            case "September" -> "09";
            case "October" -> "10";
            case "November" -> "11";
            default -> "12";
        };
        String year = parts[1];
        // 1st to 15th (semi-monthly 1st cut-off)
        return new String[] { monthNum + "/01/" + year, monthNum + "/15/" + year };
    }

    /**
     * Logs out user and returns to login screen.
     */
    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Logout and return to login?", "Logout",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame()
                    .setVisible(true); // Uses default constructor
        }
    }

    /**
     * Creates default user account in credentials.csv for new employees.
     */
    private void createUserAccount(String employeeId, String firstName, String lastName) {
        try (CSVPrinter printer = new CSVPrinter(
                new FileWriter("src/main/resources/credentials.csv", true),
                CSVFormat.DEFAULT)) {

            printer.printRecord(
                    "user-" + employeeId,
                    "ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f",
                    "EMPLOYEE",
                    employeeId);
            System.out.println("Created user: user-" + employeeId);
        } catch (Exception e) {
            System.err.println("User creation failed: " + e.getMessage());
        }
    }

    /**
     * Deletes user account from credentials.csv by employee ID.
     */
    private void deleteUserAccount(String employeeId) {
        try {
            List<String[]> allLines = new ArrayList<>();
            try (java.io.Reader reader = Files.newBufferedReader(
                    Paths.get("src/main/resources/credentials.csv"))) {
                org.apache.commons.csv.CSVParser csvParser = CSVFormat.DEFAULT.parse(reader);
                for (org.apache.commons.csv.CSVRecord record : csvParser) {
                    if (record.size() >= 4 && !record.get(3).equals(employeeId)) {
                        String[] fields = new String[record.size()];
                        for (int i = 0; i < record.size(); i++) {
                            fields[i] = record.get(i);
                        }
                        allLines.add(fields);
                    }
                }
            }

            try (CSVPrinter printer = new CSVPrinter(
                    new FileWriter("src/main/resources/credentials.csv"),
                    CSVFormat.DEFAULT.builder().setHeader("username", "password", "role", "employeeId").build())) {
                for (String[] line : allLines) {
                    printer.printRecord((Object[]) line);
                }
            }
            System.out.println("Deleted user for employee: " + employeeId);
        } catch (Exception e) {
            System.err.println("Failed to delete user: " + e.getMessage());
        }
    }

    /**
     * Gets payroll hours from attendance records for specified period.
     */
    private double getPayrollHours(Employee emp, String selectedMonth) {
        // Always get actual hours from attendance.csv for transparency
        double actualHours = getActualAttendanceHours(emp.getEmployeeNumber(), selectedMonth);

        // For Regular employees, salary is fixed, but hours are still from attendance
        return actualHours;
    }

    /**
     * Retrieves actual attendance hours from attendance service.
     */
    private double getActualAttendanceHours(String empId, String selectedMonth) {
        try {
            return attendanceService.getTotalHoursForMonth(empId, selectedMonth);
        } catch (Exception e) {
            System.out.println("No attendance data for " + empId + " → 0 hours");
            return 0.0;
        }
    }

    /**
     * Creates appropriate payroll contract based on employee position.
     */
    private IPayrollContract createUserType(Employee emp) {
        String position = emp.getPosition().toLowerCase();

        if (position.contains("hr")) {
            return new HRUser();
        } else if (position.contains("payroll")) {
            return new PayrollUser();
        } else {
            return new RegularEmployee(); // Default: 90% of users
        }
    }
}
