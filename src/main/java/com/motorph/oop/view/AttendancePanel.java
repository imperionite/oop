package com.motorph.oop.view;

import com.motorph.oop.controller.AttendanceController;
import com.motorph.oop.model.Attendance;
import com.motorph.oop.model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendancePanel extends JPanel {

    private final AttendanceController controller;

    private final String currentEmployeeNumber;
    private final String role;

    private JTable attendanceTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> employeeFilter;

    public AttendancePanel(String employeeNumber, String role) {

        this.currentEmployeeNumber = employeeNumber;
        this.role = role;

        this.controller = new AttendanceController();

        initializeUI();
        loadAttendanceHistory();
    }

    private void initializeUI() {

        setLayout(new BorderLayout());

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    // ---------------------------------------------------------
    // TOP PANEL
    // ---------------------------------------------------------

    private JPanel createTopPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Attendance Management");
        title.setFont(new Font("Arial", Font.BOLD, 18));

        panel.add(title, BorderLayout.WEST);

        panel.add(createFilterPanel(), BorderLayout.EAST);

        return panel;
    }

    private JPanel createFilterPanel() {

        JPanel panel = new JPanel();

        employeeFilter = new JComboBox<>();

        employeeFilter.addItem("All Employees");

        if (isAdmin()) {

            List<Employee> employees = controller.getAllEmployees();

            for (Employee e : employees) {
                employeeFilter.addItem(e.getEmployeeNumber());
            }

        } else {
            employeeFilter.addItem(currentEmployeeNumber);
        }

        JButton btnApply = new JButton("Load Attendance");

        btnApply.addActionListener(e -> loadAttendanceHistory());

        panel.add(new JLabel("Employee:"));
        panel.add(employeeFilter);
        panel.add(btnApply);

        return panel;
    }

    // ---------------------------------------------------------
    // TABLE PANEL
    // ---------------------------------------------------------

    private JScrollPane createTablePanel() {

        String[] columns = {
                "Employee",
                "Date",
                "Time In",
                "Time Out",
                "Hours",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0);

        attendanceTable = new JTable(tableModel);

        return new JScrollPane(attendanceTable);
    }

    // ---------------------------------------------------------
    // BOTTOM PANEL
    // ---------------------------------------------------------

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel();

        JButton btnAdd = new JButton("Add Attendance");
        JButton btnRefresh = new JButton("Refresh");

        btnAdd.addActionListener(e -> showAttendanceForm());
        btnRefresh.addActionListener(e -> loadAttendanceHistory());

        panel.add(btnAdd);
        panel.add(btnRefresh);

        return panel;
    }

    // ---------------------------------------------------------
    // LOAD DATA
    // ---------------------------------------------------------

    private void loadAttendanceHistory() {

        tableModel.setRowCount(0);

        String selectedEmployee = getSelectedEmployee();

        List<Attendance> records =
                controller.getAttendanceHistory(selectedEmployee, role);

        for (Attendance a : records) {

            String name = controller.getEmployeeName(a.getEmployeeNumber());

            Object[] row = {
                    name,
                    a.getDate(),
                    a.getLogIn(),
                    a.getLogOut(),
                    a.getTotalHours(),
                    controller.getAttendanceStatus(a)
            };

            tableModel.addRow(row);
        }
    }

    private String getSelectedEmployee() {

        String selected = (String) employeeFilter.getSelectedItem();

        if ("All Employees".equals(selected)) {
            return null;
        }

        return selected;
    }

    // ---------------------------------------------------------
    // ATTENDANCE FORM
    // ---------------------------------------------------------

    private void showAttendanceForm() {

        JTextField dateField = new JTextField("YYYY-MM-DD");
        JTextField timeInField = new JTextField("HH:MM");
        JTextField timeOutField = new JTextField("HH:MM");

        JPanel panel = new JPanel(new GridLayout(3, 2));

        panel.add(new JLabel("Date:"));
        panel.add(dateField);

        panel.add(new JLabel("Time In:"));
        panel.add(timeInField);

        panel.add(new JLabel("Time Out:"));
        panel.add(timeOutField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add Attendance",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            try {

                LocalDate date = LocalDate.parse(dateField.getText());
                LocalTime timeIn = LocalTime.parse(timeInField.getText());
                LocalTime timeOut = LocalTime.parse(timeOutField.getText());

                String employeeId = currentEmployeeNumber;

                String response = controller.recordAttendance(
                        employeeId,
                        date,
                        timeIn,
                        timeOut
                );

                JOptionPane.showMessageDialog(this, response);

                loadAttendanceHistory();

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid input format.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ---------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------

    private boolean isAdmin() {

        return role.equalsIgnoreCase("HR")
                || role.equalsIgnoreCase("Admin");
    }
}