package com.motorph.oop.view;

import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollEmployeeViewFrame extends JFrame {
    private JTable employeeTable;
    private JComboBox<String> monthComboBox;
    private JComboBox<Integer> yearComboBox;
    private final String userRole;
    private final String loggedInId;
    private DefaultTableModel tableModel;

    public PayrollEmployeeViewFrame(String userRole, String loggedInId) {
        this.userRole = userRole;
        this.loggedInId = loggedInId;
        new PayrollController();
        initializeComponents();
    }

    private void initializeComponents() {
        setTitle("MotorPH Payroll Employee View");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER
        add(createHeaderPanel(), BorderLayout.NORTH);

        // TABLE
        add(createEmployeeTablePanel(), BorderLayout.CENTER);

        // BUTTONS
        add(createButtonPanel(), BorderLayout.SOUTH);

        loadEmployeeData();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(0, 60));

        JLabel title = new JLabel("💰 PAYROLL EMPLOYEE VIEW - " + userRole);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(title);
        return header;
    }

    private JPanel createEmployeeTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Dropdowns for ALL users
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel monthLabel = new JLabel("Month:");
        monthComboBox = createMonthComboBox();
        JLabel yearLabel = new JLabel("Year:");
        yearComboBox = createYearComboBox();

        filterPanel.add(monthLabel);
        filterPanel.add(monthComboBox);
        filterPanel.add(yearLabel);
        filterPanel.add(yearComboBox);
        filterPanel.add(new JLabel(" | Click employee to calculate salary"));

        // Table
        String[] columns = {
                "Select", "Emp ID", "First Name", "Last Name", "Position",
                "Status", "Supervisor", "Basic Salary", "Hourly Rate"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; 
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : Object.class;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setRowHeight(30);
        employeeTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        employeeTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        employeeTable.getColumnModel().getColumn(0).setMaxWidth(70);

        // Double-click to open salary calculator
        employeeTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = employeeTable.rowAtPoint(evt.getPoint());
                    if (row >= 0) {
                        openSalaryCalculator(employeeTable.convertRowIndexToModel(row));
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JComboBox<String> createMonthComboBox() {
        String[] months = { "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December" };
        JComboBox<String> combo = new JComboBox<>(months);
        combo.setPreferredSize(new Dimension(120, 30));
        return combo;
    }

    private JComboBox<Integer> createYearComboBox() {
        Integer[] years = { 2024, 2025, 2026, 2027 };
        JComboBox<Integer> combo = new JComboBox<>(years);
        combo.setSelectedItem(2026);
        combo.setPreferredSize(new Dimension(100, 30));
        return combo;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton calculateBtn = new JButton("Calculate Selected Salaries");
        JButton refreshBtn = new JButton("Refresh Employee List");

        styleButton(calculateBtn, new Color(46, 204, 60));
        styleButton(refreshBtn, new Color(52, 152, 219));

        calculateBtn.addActionListener(e -> calculateSelectedEmployees());
        refreshBtn.addActionListener(e -> loadEmployeeData());

        panel.add(refreshBtn);
        panel.add(calculateBtn);
        return panel;
    }

    private void loadEmployeeData() {
        tableModel.setRowCount(0);
        H2EmployeeDao dao = new H2EmployeeDao();

        // For Payroll/Admin: Show ALL employees
        // For others: Show only self
        List<Employee> employees;
        if (isPayrollOrAdmin()) {
            employees = dao.getAllEmployees();
        } else {
            Employee self = dao.findById(loggedInId);
            employees = self != null ? List.of(self) : List.of();
        }

        for (Employee emp : employees) {
            tableModel.addRow(new Object[] {
                    false, emp.getEmployeeNumber(), emp.getFirstName(),
                    emp.getLastName(), emp.getPosition(), emp.getStatus(),
                    emp.getSupervisor(), emp.getBasicSalary(), emp.getHourlyRate()
            });
        }
    }

    private void calculateSelectedEmployees() {
        List<Integer> rowsToCalculate = getCheckedRows();

        if (rowsToCalculate.isEmpty()) {
            for (int selectedRow : employeeTable.getSelectedRows()) {
                rowsToCalculate.add(employeeTable.convertRowIndexToModel(selectedRow));
            }
        }

        if (rowsToCalculate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select one or more employees first!");
            return;
        }

        for (int row : rowsToCalculate) {
            openSalaryCalculator(row);
        }
    }

    private List<Integer> getCheckedRows() {
        List<Integer> checkedRows = new ArrayList<>();

        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (Boolean.TRUE.equals(tableModel.getValueAt(row, 0))) {
                checkedRows.add(row);
            }
        }

        return checkedRows;
    }

    private void openSalaryCalculator(int rowIndex) {
        String empId = (String) tableModel.getValueAt(rowIndex, 1);
        Employee emp = new H2EmployeeDao().findById(empId);

        if (emp != null) {
            int month = monthComboBox.getSelectedIndex() + 1;
            int year = (Integer) yearComboBox.getSelectedItem();

            new EmployeeSalaryCalculatorFrame(emp, month, year, userRole).setVisible(true);
        }
    }

    private boolean isPayrollOrAdmin() {
        return "PAYROLL".equalsIgnoreCase(userRole) || "ADMIN".equalsIgnoreCase(userRole);
    }

    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(180, 35));
    }
}
