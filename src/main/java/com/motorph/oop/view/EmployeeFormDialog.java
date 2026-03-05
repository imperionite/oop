package com.motorph.oop.view;

import com.motorph.oop.model.Employee;
import com.motorph.oop.dao.EmployeeDaoInterface;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class EmployeeFormDialog extends JDialog {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private Employee employee;
    private boolean confirmed = false;
    private EmployeeDaoInterface dao;
    private boolean isEdit;

    // Using 19 fields to match all attributes
    private JTextField[] fields = new JTextField[19];
    private String[] labels = {
            "Emp #", "Last Name", "First Name", "Birthday", "Address", "Phone",
            "SSS #", "Philhealth #", "TIN #", "Pag-Ibig #", "Status", "Position",
            "Supervisor", "Basic Salary", "Rice Subsidy", "Phone Allowance",
            "Clothing Allowance", "Gross Semi-monthly", "Hourly Rate"
    };

    public EmployeeFormDialog(Frame parent, Employee emp, String title, EmployeeDaoInterface dao) {
        super(parent, title, true);
        this.employee = (emp == null) ? new Employee() : emp;
        this.dao = dao;
        this.isEdit = emp != null;
        setupUI(isEdit);
    }

    private void setupUI(boolean isEdit) {
        setTitle(isEdit ? "Edit Employee Record" : "Register New Employee");
        setLayout(new BorderLayout());

        // Use a scrollable panel with a 2-column grid
        JPanel container = new JPanel(new GridLayout(0, 2, 15, 8));
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        container.setBackground(Color.WHITE);

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i] + ":");
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            container.add(lbl);

            fields[i] = new JTextField();
            container.add(fields[i]);
        }

        if (isEdit)
            populateFields();

        // Footer Action Panel
        JPanel footer = new JPanel(new GridLayout(1, 2, 10, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        footer.setBackground(Color.WHITE);

        JButton btnCancel = new JButton("Cancel");
        styleButton(btnCancel, new Color(149, 165, 166));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Save Record");
        styleButton(btnSave, new Color(22, 160, 133));
        btnSave.addActionListener(e -> attemptSave());

        footer.add(btnCancel);
        footer.add(btnSave);

        add(new JScrollPane(container), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        setSize(500, 750);
        setLocationRelativeTo(getOwner());
    }

    private void styleButton(JButton btn, Color color) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(0, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void populateFields() {
        fields[0].setText(employee.getEmployeeNumber());
        fields[0].setEditable(false);
        fields[1].setText(employee.getLastName());
        fields[2].setText(employee.getFirstName());
        if (employee.getBirthday() != null) {
            fields[3].setText(employee.getBirthday().format(DATE_FORMAT));
        }
        fields[4].setText(employee.getAddress());
        fields[5].setText(employee.getPhoneNumber());
        fields[6].setText(employee.getSssNumber());
        fields[7].setText(employee.getPhilhealthNumber());
        fields[8].setText(employee.getTinNumber());
        fields[9].setText(employee.getPagibigNumber());
        fields[10].setText(employee.getStatus());
        fields[11].setText(employee.getPosition());
        fields[12].setText(employee.getSupervisor());
        fields[13].setText(employee.getBasicSalary().toString());
        fields[14].setText(employee.getRiceSubsidy().toString());
        fields[15].setText(employee.getPhoneAllowance().toString());
        fields[16].setText(employee.getClothingAllowance().toString());
        fields[17].setText(employee.getGrossSemiMonthly().toString());
        fields[18].setText(employee.getHourlyRate().toString());
    }

    private boolean mapFieldsToModel() {
        String birthdayText = fields[3].getText().trim();
        try {
            // Textual fields
            employee.setEmployeeNumber(fields[0].getText().trim());
            employee.setLastName(fields[1].getText().trim());
            employee.setFirstName(fields[2].getText().trim());
            // employee.setBirthday(fields[3].getText().trim());
            if (!birthdayText.isEmpty()) {
                employee.setBirthday(LocalDate.parse(birthdayText, DATE_FORMAT));
            } else {
                employee.setBirthday(null);
            }
            employee.setAddress(fields[4].getText().trim());
            employee.setPhoneNumber(fields[5].getText().trim());
            employee.setSssNumber(fields[6].getText().trim());
            employee.setPhilhealthNumber(fields[7].getText().trim());
            employee.setTinNumber(fields[8].getText().trim());
            employee.setPagibigNumber(fields[9].getText().trim());
            employee.setStatus(fields[10].getText().trim());
            employee.setPosition(fields[11].getText().trim());
            employee.setSupervisor(fields[12].getText().trim());

            // Financial Parsing
            BigDecimal basic = parseBigDecimal(fields[13].getText());
            employee.setBasicSalary(basic);
            employee.setRiceSubsidy(parseBigDecimal(fields[14].getText()));
            employee.setPhoneAllowance(parseBigDecimal(fields[15].getText()));
            employee.setClothingAllowance(parseBigDecimal(fields[16].getText()));

            // Gross Semi-monthly and Hourly Rate: User input or auto-calculate
            String grossSemiInput = fields[17].getText().trim();
            String hourlyInput = fields[18].getText().trim();

            // Auto-calculate only if empty
            if (grossSemiInput.isEmpty()) {
                // Semi-monthly: Basic / 2
                employee.setGrossSemiMonthly(basic.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP));
            } else {
                employee.setGrossSemiMonthly(parseBigDecimal(grossSemiInput));
            }

            if (hourlyInput.isEmpty()) {
                // Hourly: Basic / 160 (assuming 160 working hours per month)
                employee.setHourlyRate(basic.divide(new BigDecimal("160"), 2, RoundingMode.HALF_UP));
            } else {
                employee.setHourlyRate(parseBigDecimal(hourlyInput));
            }

            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid entry in numeric fields. Please use numbers only.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private BigDecimal parseBigDecimal(String text) {
        String clean = text.replaceAll("[^\\d.]", "");
        return clean.isEmpty() ? BigDecimal.ZERO : new BigDecimal(clean);
    }

    public Employee getEmployee() {
        return employee;
    }

    // =============================
    // Handle save with DB validation
    // =============================
    private void attemptSave() {
        // First validate form field format
        if (!mapFieldsToModel()) {
            return; // mapFieldsToModel shows its own error
        }

        try {
            // Try to save to database (validates uniqueness)
            if (isEdit) {
                dao.updateEmployee(employee);
            } else {
                dao.addEmployee(employee);
            }

            // Success - close dialog
            confirmed = true;
            dispose();

            // Show success message after dialog closes
            SwingUtilities.invokeLater(() -> {
                String action = isEdit ? "updated" : "added";
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    "Employee " + employee.getEmployeeNumber() + " " + action + " successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
            });

        } catch (RuntimeException ex) {
            // Database validation failed (duplicate records, etc.)
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Duplicate Record Error",
                JOptionPane.ERROR_MESSAGE
            );
            // Dialog stays open - user can fix the data and retry
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}