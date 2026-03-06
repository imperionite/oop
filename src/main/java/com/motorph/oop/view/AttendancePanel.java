package com.motorph.oop.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Attendance;
import com.motorph.oop.model.Employee;
import com.motorph.oop.service.AttendanceService;

public class AttendancePanel extends JPanel {
    
    private AttendanceService attendanceService;
    private EmployeeDaoInterface employeeDao;
    private String currentEmployeeNumber;
    private String userRole;
    private boolean isAdmin;
    
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JLabel lblStatus;
    private JLabel lblEmployeeName;
    private JButton btnAddAttendance;
    private JButton btnRefresh;
    private JButton btnShowSummary;
    
    // Filter components
    private JComboBox<String> monthFilter;
    private JComboBox<String> yearFilter;
    private JComboBox<String> employeeFilter;
    private JButton btnApplyFilter;
    
    // Formatters
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter DISPLAY_TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    // Colors
    private static final Color COLOR_PRIMARY = new Color(52, 152, 219);
    private static final Color COLOR_SUCCESS = new Color(46, 204, 113);
    private static final Color COLOR_WARNING = new Color(243, 156, 18);
    private static final Color COLOR_DANGER = new Color(192, 57, 43);
    private static final Color COLOR_PURPLE = new Color(155, 89, 182);
    private static final Color COLOR_BACKGROUND = new Color(240, 248, 255);
    
    public AttendancePanel(String employeeNumber, String role) {
        this.currentEmployeeNumber = employeeNumber;
        this.userRole = role;
        this.isAdmin = "ADMIN".equalsIgnoreCase(role);
        this.attendanceService = new AttendanceService();
        this.employeeDao = new H2EmployeeDao();
        
        initializePanel();
        loadEmployeeName();
        loadAttendanceHistory();
        updateButtonStates();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(COLOR_BACKGROUND);
        
        // Create a center panel that contains both filter and table
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(createFilterPanel(), BorderLayout.NORTH);  // Filter at top
        centerPanel.add(createTablePanel(), BorderLayout.CENTER);  // Table below filter
        
        // Add all components to main panel
        add(createTopPanel(), BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        // Welcome panel with employee info
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        welcomePanel.setOpaque(false);
        
        lblEmployeeName = new JLabel();
        lblEmployeeName.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblEmployeeName.setForeground(COLOR_PRIMARY);
        
        welcomePanel.add(new JLabel("👤 "));
        welcomePanel.add(lblEmployeeName);
        
        // Add role badge
        JLabel roleBadge = new JLabel(" [" + userRole + "]");
        roleBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        roleBadge.setForeground(getRoleColor(userRole));
        welcomePanel.add(roleBadge);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.setOpaque(false);
        
        // Only non-admin employees can add attendance
        if (!isAdmin) {
            btnAddAttendance = createStyledButton("➕ ADD ATTENDANCE", COLOR_SUCCESS);
            btnAddAttendance.addActionListener(e -> showAttendanceForm());
            buttonPanel.add(btnAddAttendance);
        }
        
        btnShowSummary = createStyledButton("📊 SUMMARY", COLOR_PURPLE);
        btnShowSummary.addActionListener(e -> showAttendanceSummary());
        buttonPanel.add(btnShowSummary);
        
        btnRefresh = createStyledButton("🔄 REFRESH", COLOR_PRIMARY);
        btnRefresh.addActionListener(e -> loadAttendanceHistory());
        buttonPanel.add(btnRefresh);
        
        // Time display panel
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        timePanel.setOpaque(false);
        
        JLabel lblCurrentTime = new JLabel();
        lblCurrentTime.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        Timer timer = new Timer(1000, e -> {
            lblCurrentTime.setText(LocalTime.now().format(DISPLAY_TIME_FORMATTER));
        });
        timer.start();
        
        timePanel.add(new JLabel("🕐 "));
        timePanel.add(lblCurrentTime);
        
        topPanel.add(welcomePanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        topPanel.add(timePanel, BorderLayout.EAST);
        
        return topPanel;
    }
    
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            "Filter Attendance Records",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12)
        ));
        filterPanel.setBackground(Color.WHITE);
        
        // Month filter
        filterPanel.add(new JLabel("Month:"));
        String[] months = {"All", "January", "February", "March", "April", "May", "June", 
                           "July", "August", "September", "October", "November", "December"};
        monthFilter = new JComboBox<>(months);
        monthFilter.setPreferredSize(new Dimension(120, 30));
        monthFilter.addActionListener(e -> loadAttendanceHistory());
        filterPanel.add(monthFilter);
        
        // Year filter
        filterPanel.add(new JLabel("Year:"));
        String[] years = {"All", "2023", "2024", "2025", "2026"};
        yearFilter = new JComboBox<>(years);
        yearFilter.setPreferredSize(new Dimension(80, 30));
        yearFilter.addActionListener(e -> loadAttendanceHistory());
        filterPanel.add(yearFilter);
        
        // Employee filter for HR, PAYROLL, and ADMIN
        if (isHRorPayroll() || isAdmin) {
            filterPanel.add(new JLabel("Employee:"));
            employeeFilter = new JComboBox<>();
            employeeFilter.addItem("All Employees");
            
            List<Employee> employees = employeeDao.getAllEmployees();
            for (Employee emp : employees) {
                employeeFilter.addItem(emp.getEmployeeNumber() + " - " + emp.getFullName());
            }
            employeeFilter.setPreferredSize(new Dimension(200, 30));
            employeeFilter.addActionListener(e -> loadAttendanceHistory());
            filterPanel.add(employeeFilter);  // Make sure this is added!
        }
        
        btnApplyFilter = createStyledButton("APPLY FILTER", COLOR_PRIMARY);
        btnApplyFilter.setPreferredSize(new Dimension(120, 30));
        btnApplyFilter.addActionListener(e -> loadAttendanceHistory());
        
        JButton btnClearFilter = createStyledButton("CLEAR", COLOR_WARNING);
        btnClearFilter.setPreferredSize(new Dimension(80, 30));
        btnClearFilter.addActionListener(e -> clearFilters());
        
        filterPanel.add(btnApplyFilter);
        filterPanel.add(btnClearFilter);
        
        return filterPanel;
    }
    
    private JScrollPane createTablePanel() {
        // Define columns based on user role
        String[] columns;
        if (isHRorPayroll() || isAdmin) {
            columns = new String[]{"Employee #", "Employee Name", "Date", "Time In", "Time Out", "Hours", "Status"};
        } else {
            columns = new String[]{"Date", "Time In", "Time Out", "Hours", "Status"};
        }
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(30);
        historyTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        historyTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        
        // Set preferred column widths
        if (isHRorPayroll() || isAdmin) {
            historyTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Employee #
            historyTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Name
            historyTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Date
            historyTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Time In
            historyTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Time Out
            historyTable.getColumnModel().getColumn(5).setPreferredWidth(60);  // Hours
            historyTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // Status
        } else {
            historyTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Date
            historyTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Time In
            historyTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Time Out
            historyTable.getColumnModel().getColumn(3).setPreferredWidth(60);  // Hours
            historyTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Status
        }
        
        // Center align certain columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (isHRorPayroll() || isAdmin) {
            historyTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); // Time In
            historyTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // Time Out
            historyTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); // Hours
        } else {
            historyTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer); // Time In
            historyTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Time Out
            historyTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); // Hours
        }
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(800, 350));
        
        return scrollPane;
    }
    
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        lblStatus = new JLabel("● Ready");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblStatus.setForeground(COLOR_SUCCESS);
        
        bottomPanel.add(lblStatus, BorderLayout.WEST);
        
        return bottomPanel;
    }
    
    private void showAttendanceForm() {
        // Create dialog for attendance entry
        JDialog dialog = new JDialog();
        dialog.setTitle("Record Attendance");
        dialog.setModal(true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Employee info (read-only)
        Employee emp = employeeDao.findById(currentEmployeeNumber);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Employee:"), gbc);
        
        gbc.gridx = 1;
        JTextField txtEmployee = new JTextField(emp.getFullName() + " (" + currentEmployeeNumber + ")", 20);
        txtEmployee.setEditable(false);
        txtEmployee.setBackground(new Color(240, 240, 240));
        formPanel.add(txtEmployee, gbc);
        
        // Date field
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        
        gbc.gridx = 1;
        JTextField txtDate = new JTextField(LocalDate.now().format(DATE_FORMATTER), 20);
        formPanel.add(txtDate, gbc);
        
        // Time In field
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Time In (HH:MM):"), gbc);
        
        gbc.gridx = 1;
        JTextField txtTimeIn = new JTextField("09:00", 20);
        formPanel.add(txtTimeIn, gbc);
        
        // Time Out field
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Time Out (HH:MM):"), gbc);
        
        gbc.gridx = 1;
        JTextField txtTimeOut = new JTextField("18:00", 20);
        formPanel.add(txtTimeOut, gbc);
        
        // Info label
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><small>Time format: 24-hour (e.g., 09:00, 17:30)<br>Minimum 1-hour work duration required</small></html>");
        infoLabel.setForeground(Color.GRAY);
        formPanel.add(infoLabel, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnSave = createStyledButton("SAVE", COLOR_SUCCESS);
        JButton btnCancel = createStyledButton("CANCEL", COLOR_WARNING);
        
        btnSave.addActionListener(e -> {
            try {
                // Parse input
                LocalDate date = LocalDate.parse(txtDate.getText().trim(), DATE_FORMATTER);
                LocalTime timeIn = LocalTime.parse(txtTimeIn.getText().trim(), TIME_FORMATTER);
                LocalTime timeOut = LocalTime.parse(txtTimeOut.getText().trim(), TIME_FORMATTER);
                
                // Validate through service
                String result = attendanceService.recordAttendance(
                    currentEmployeeNumber, date, timeIn, timeOut);
                
                if (result.startsWith("SUCCESS")) {
                    JOptionPane.showMessageDialog(dialog, result, "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadAttendanceHistory();
                } else {
                    JOptionPane.showMessageDialog(dialog, result, "Validation Error", JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Invalid date/time format.\n\n" +
                    "Date format: YYYY-MM-DD (e.g., 2024-01-15)\n" +
                    "Time format: HH:MM (e.g., 09:00, 17:30)",
                    "Format Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void showAttendanceSummary() {
        String selectedMonth = (String) monthFilter.getSelectedItem();
        String selectedYear = (String) yearFilter.getSelectedItem();
        
        int month = selectedMonth != null && !"All".equals(selectedMonth) ? 
                    monthFilter.getSelectedIndex() : 0;
        int year = selectedYear != null && !"All".equals(selectedYear) ? 
                   Integer.parseInt(selectedYear) : 0;
        
        StringBuilder summary = new StringBuilder();
        summary.append("📊 ATTENDANCE SUMMARY\n");
        summary.append("=====================\n\n");
        
        if (isAdmin || isHRorPayroll()) {
            if (employeeFilter != null && employeeFilter.getSelectedIndex() > 0) {
                String selected = (String) employeeFilter.getSelectedItem();
                String empId = selected.split(" - ")[0];
                Employee emp = employeeDao.findById(empId);
                
                AttendanceService.AttendanceSummary empSummary = 
                    attendanceService.getMonthlySummary(empId, month, year);
                
                summary.append("Employee: ").append(emp.getFullName()).append("\n");
                summary.append("Period: ");
                if (month > 0) summary.append(selectedMonth).append(" ");
                if (year > 0) summary.append(selectedYear);
                if (month == 0 && year == 0) summary.append("All Time");
                summary.append("\n\n");
                summary.append(empSummary.toString());
            } else {
                // Summary for all employees
                List<Employee> allEmployees = employeeDao.getAllEmployees();
                double totalHoursAll = 0;
                int totalRecords = 0;
                
                for (Employee emp : allEmployees) {
                    List<Attendance> records;
                    if (month > 0 && year > 0) {
                        records = attendanceService.getAttendanceByMonthYear(emp.getEmployeeNumber(), month, year);
                    } else if (month > 0) {
                        records = attendanceService.getAttendanceByMonthYear(emp.getEmployeeNumber(), month, null);
                    } else if (year > 0) {
                        records = attendanceService.getAttendanceByMonthYear(emp.getEmployeeNumber(), null, year);
                    } else {
                        records = attendanceService.getAttendanceHistory(emp.getEmployeeNumber(), "HR");
                    }
                    
                    totalRecords += records.size();
                    totalHoursAll += attendanceService.calculateTotalHours(records);
                }
                
                summary.append("Total Employees: ").append(allEmployees.size()).append("\n");
                summary.append("Total Records: ").append(totalRecords).append("\n");
                summary.append("Total Hours: ").append(String.format("%.2f", totalHoursAll)).append("\n");
            }
        } else {
            // Regular employee summary
            AttendanceService.AttendanceSummary empSummary = 
                attendanceService.getMonthlySummary(currentEmployeeNumber, month, year);
            
            summary.append("Period: ");
            if (month > 0) summary.append(selectedMonth).append(" ");
            if (year > 0) summary.append(selectedYear);
            if (month == 0 && year == 0) summary.append("All Time");
            summary.append("\n\n");
            summary.append(empSummary.toString());
        }
        
        // Create and show the summary in a scrollable text area
        JTextArea textArea = new JTextArea(summary.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), 
            "Attendance Summary", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void loadEmployeeName() {
        Employee emp = employeeDao.findById(currentEmployeeNumber);
        if (emp != null) {
            lblEmployeeName.setText(emp.getFullName());
        } else {
            lblEmployeeName.setText("Employee #" + currentEmployeeNumber);
        }
    }
    
    public void loadAttendanceHistory() {
        tableModel.setRowCount(0);
        
        // Get all records based on role
        List<Attendance> allRecords;
        if (isAdmin || isHRorPayroll()) {
            allRecords = attendanceService.getAllAttendanceRecords();
        } else {
            allRecords = attendanceService.getAttendanceHistory(currentEmployeeNumber, userRole);
        }
        
        // Apply filters
        List<Attendance> filteredRecords = applyFilters(allRecords);
        
        // Sort records by date descending (newest first)
        filteredRecords.sort((a1, a2) -> a2.getDate().compareTo(a1.getDate()));
        
        // Add to table
        for (Attendance a : filteredRecords) {
            if (isAdmin || isHRorPayroll()) {
                Employee emp = employeeDao.findById(a.getEmployeeNumber());
                String empName = emp != null ? emp.getFullName() : "Unknown";
                
                tableModel.addRow(new Object[]{
                    a.getEmployeeNumber(),
                    empName,
                    a.getDate().format(DISPLAY_DATE_FORMATTER),
                    a.getLogIn() != null ? a.getLogIn().format(DISPLAY_TIME_FORMATTER) : "-",
                    a.getLogOut() != null ? a.getLogOut().format(DISPLAY_TIME_FORMATTER) : "-",
                    a.isComplete() ? String.format("%.2f", a.getTotalHours()) : "-",
                    getStatusText(a)
                });
            } else {
                tableModel.addRow(new Object[]{
                    a.getDate().format(DISPLAY_DATE_FORMATTER),
                    a.getLogIn() != null ? a.getLogIn().format(DISPLAY_TIME_FORMATTER) : "-",
                    a.getLogOut() != null ? a.getLogOut().format(DISPLAY_TIME_FORMATTER) : "-",
                    a.isComplete() ? String.format("%.2f", a.getTotalHours()) : "-",
                    getStatusText(a)
                });
            }
        }
        
        // Update status
        lblStatus.setText("● Showing " + filteredRecords.size() + " records");
    }
    
    private List<Attendance> applyFilters(List<Attendance> records) {
        String selectedMonth = (String) monthFilter.getSelectedItem();
        String selectedYear = (String) yearFilter.getSelectedItem();
        
        return records.stream()
            .filter(a -> {
                boolean match = true;
                
                // Apply month filter
                if (selectedMonth != null && !"All".equals(selectedMonth)) {
                    int monthIndex = monthFilter.getSelectedIndex(); // 1-based for months
                    match = match && (a.getDate().getMonthValue() == monthIndex);
                }
                
                // Apply year filter
                if (selectedYear != null && !"All".equals(selectedYear)) {
                    int year = Integer.parseInt(selectedYear);
                    match = match && (a.getDate().getYear() == year);
                }
                
                // Apply employee filter (for HR/PAYROLL/ADMIN)
                if ((isAdmin || isHRorPayroll()) && employeeFilter != null) {
                    String selected = (String) employeeFilter.getSelectedItem();
                    if (selected != null && !"All Employees".equals(selected)) {
                        String filterEmployee = selected.split(" - ")[0];
                        match = match && a.getEmployeeNumber().equals(filterEmployee);
                    }
                }
                
                return match;
            })
            .collect(Collectors.toList());
    }
    
    private void clearFilters() {
        monthFilter.setSelectedIndex(0);
        yearFilter.setSelectedIndex(0);
        if (employeeFilter != null) {
            employeeFilter.setSelectedIndex(0);
        }
        loadAttendanceHistory();
    }
    
    private String getStatusText(Attendance attendance) {
        if (!attendance.isComplete()) {
            return "⏳ Incomplete";
        }
        
        double hours = attendance.getTotalHours();
        if (hours > 8.0) {
            return "✅ Overtime";
        } else if (hours >= 8.0) {
            return "✅ Regular";
        } else {
            return "🔴 Undertime";
        }
    }
    
    private void updateButtonStates() {
        if (btnAddAttendance != null) {
            // Admin cannot add attendance
            btnAddAttendance.setEnabled(!isAdmin);
        }
    }
    
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(130, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });
        
        return button;
    }
    
    private Color getRoleColor(String role) {
        if ("ADMIN".equalsIgnoreCase(role)) return COLOR_DANGER;
        if ("HR".equalsIgnoreCase(role)) return COLOR_PURPLE;
        if ("PAYROLL".equalsIgnoreCase(role)) return COLOR_PRIMARY;
        return Color.GRAY;
    }
    
    private boolean isHRorPayroll() {
        // Debug line to verify role detection
        System.out.println("Checking role: " + userRole + " | Result: " + 
                          (userRole != null && 
                           (userRole.equalsIgnoreCase("HR") || 
                            userRole.equalsIgnoreCase("PAYROLL"))));
        
        return userRole != null && 
               (userRole.equalsIgnoreCase("HR") || 
                userRole.equalsIgnoreCase("PAYROLL"));
    }
}