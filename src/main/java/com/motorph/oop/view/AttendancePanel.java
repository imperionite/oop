package com.motorph.oop.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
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
    
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JLabel lblStatus;
    private JLabel lblEmployeeName;
    private JButton btnTimeIn;
    private JButton btnTimeOut;
    private JButton btnRefresh;
    
    private JComboBox<String> employeeFilter;
    private JTextField txtDateFilter;
    private JButton btnApplyFilter;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter DISPLAY_TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");
    
    private static final Color COLOR_PRIMARY = new Color(52, 152, 219);
    private static final Color COLOR_SUCCESS = new Color(46, 204, 113);
    private static final Color COLOR_WARNING = new Color(243, 156, 18);
    private static final Color COLOR_PURPLE = new Color(155, 89, 182);
    private static final Color COLOR_BACKGROUND = new Color(240, 248, 255);
    
    public AttendancePanel(String employeeNumber, String role) {
        this.currentEmployeeNumber = employeeNumber;
        this.userRole = role;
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
        
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        welcomePanel.setOpaque(false);
        
        lblEmployeeName = new JLabel();
        lblEmployeeName.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblEmployeeName.setForeground(COLOR_PRIMARY);
        
        welcomePanel.add(new JLabel("👤 "));
        welcomePanel.add(lblEmployeeName);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setOpaque(false);
        
        btnTimeIn = createStyledButton("🕒 TIME IN", COLOR_SUCCESS);
        btnTimeOut = createStyledButton("⏰ TIME OUT", COLOR_PURPLE);
        btnRefresh = createStyledButton("🔄 Refresh", COLOR_PRIMARY);
        
        btnTimeIn.addActionListener(e -> handleTimeIn());
        btnTimeOut.addActionListener(e -> handleTimeOut());
        btnRefresh.addActionListener(e -> {
            loadAttendanceHistory();
            updateButtonStates();
        });
        
        buttonPanel.add(btnTimeIn);
        buttonPanel.add(btnTimeOut);
        buttonPanel.add(btnRefresh);
        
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
        
        if (isHRorPayroll()) {
            topPanel.add(createFilterPanel(), BorderLayout.SOUTH);
        }
        
        return topPanel;
    }
    
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            "Filters",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12)
        ));
        filterPanel.setBackground(Color.WHITE);
        
        filterPanel.add(new JLabel("Employee:"));
        employeeFilter = new JComboBox<>();
        employeeFilter.addItem("All Employees");
        
        List<Employee> employees = employeeDao.getAllEmployees();
        for (Employee emp : employees) {
            employeeFilter.addItem(emp.getEmployeeNumber() + " - " + emp.getFullName());
        }
        employeeFilter.setPreferredSize(new Dimension(200, 30));
        
        filterPanel.add(new JLabel("Date:"));
        txtDateFilter = new JTextField(10);
        txtDateFilter.setText(LocalDate.now().format(DATE_FORMATTER));
        txtDateFilter.setPreferredSize(new Dimension(100, 30));
        
        btnApplyFilter = new JButton("Apply Filter");
        btnApplyFilter.setPreferredSize(new Dimension(120, 30));
        btnApplyFilter.addActionListener(e -> loadAttendanceHistory());
        
        JButton btnClearFilter = new JButton("Clear");
        btnClearFilter.setPreferredSize(new Dimension(80, 30));
        btnClearFilter.addActionListener(e -> {
            employeeFilter.setSelectedIndex(0);
            txtDateFilter.setText(LocalDate.now().format(DATE_FORMATTER));
            loadAttendanceHistory();
        });
        
        filterPanel.add(employeeFilter);
        filterPanel.add(txtDateFilter);
        filterPanel.add(btnApplyFilter);
        filterPanel.add(btnClearFilter);
        
        return filterPanel;
    }
    
    private JScrollPane createTablePanel() {
        String[] columns;
        if (isHRorPayroll()) {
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
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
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
        
        bottomPanel.add(lblStatus, BorderLayout.WEST);
        
        return bottomPanel;
    }
    
    private void loadEmployeeName() {
        Employee emp = employeeDao.findById(currentEmployeeNumber);
        if (emp != null) {
            lblEmployeeName.setText(emp.getFullName() + " (" + emp.getPosition() + ")");
        } else {
            lblEmployeeName.setText("Employee #" + currentEmployeeNumber);
        }
    }
    
public void loadAttendanceHistory() {
    // Clear the table first
    tableModel.setRowCount(0);
    
    // Get records from service
    List<Attendance> records = attendanceService.getAttendanceHistory(currentEmployeeNumber, userRole);
    
    // Debug: Print to console to see if records are found
    System.out.println("Loading attendance history for employee: " + currentEmployeeNumber);
    System.out.println("Records found: " + records.size());
    
    // Apply date filter if present
    LocalDate filterDate = null;
    if (txtDateFilter != null && !txtDateFilter.getText().trim().isEmpty()) {
        try {
            filterDate = LocalDate.parse(txtDateFilter.getText().trim(), DATE_FORMATTER);
        } catch (Exception e) {
        
        }
    }
    
        
        // Apply employee filter if HR and filter is selected
        String filterEmployee = null;
        if (isHRorPayroll() && employeeFilter != null && employeeFilter.getSelectedIndex() > 0) {
            String selected = (String) employeeFilter.getSelectedItem();
            filterEmployee = selected.split(" - ")[0];
        }
        
        // Loop through records and add to table
        for (Attendance a : records) {
            // Apply employee filter
            if (filterEmployee != null && !a.getEmployeeNumber().equals(filterEmployee)) {
                continue;
            }
            
            // Apply date filter
            if (filterDate != null && !a.getDate().equals(filterDate)) {
                continue;
            }
            
            if (isHRorPayroll()) {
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
        
        // Update bottom panel with record count
        System.out.println("Rows added to table: " + tableModel.getRowCount());
    }
    
    private String getStatusText(Attendance attendance) {
        if (attendance.getLogIn() == null) {
            return "No Record";
        } else if (attendance.getLogOut() == null) {
            return "⏳ Timed In";
        } else {
            return "✅ Completed";
        }
    }
    
    private void handleTimeIn() {
        String result = attendanceService.timeIn(currentEmployeeNumber);
        JOptionPane.showMessageDialog(this, result);
        loadAttendanceHistory();  // Refresh the table
        updateButtonStates();
    }
    
    private void handleTimeOut() {
        String result = attendanceService.timeOut(currentEmployeeNumber);
        JOptionPane.showMessageDialog(this, result);
        loadAttendanceHistory();  // Refresh the table
        updateButtonStates();
    }
    
    private void updateButtonStates() {
        String status = attendanceService.getTodayStatus(currentEmployeeNumber);
        
        if (status.contains("Not Timed In")) {
            btnTimeIn.setEnabled(true);
            btnTimeOut.setEnabled(false);
            lblStatus.setText("● Ready for Time In");
            lblStatus.setForeground(COLOR_SUCCESS);
        } else if (status.contains("Timed In at")) {
            btnTimeIn.setEnabled(false);
            btnTimeOut.setEnabled(true);
            lblStatus.setText("● " + status);
            lblStatus.setForeground(COLOR_WARNING);
        } else {
            btnTimeIn.setEnabled(false);
            btnTimeOut.setEnabled(false);
            lblStatus.setText("● Completed for today");
            lblStatus.setForeground(Color.GRAY);
        }
    }
    
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(130, 40));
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
    
    private boolean isHRorPayroll() {
        return userRole != null && 
               (userRole.equalsIgnoreCase("HR") || 
                userRole.equalsIgnoreCase("PAYROLL") || 
                userRole.equalsIgnoreCase("ADMIN"));
    }
}