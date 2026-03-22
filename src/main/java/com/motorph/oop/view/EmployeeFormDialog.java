package com.motorph.oop.view;

import com.motorph.oop.controller.EmployeeController;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeValidator;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeFormDialog extends JDialog {
    private static final String[] LABELS = {
            "Emp # *", "Last Name *", "First Name *", "Birthday", "Address",
            "Phone *", "SSS # *", "Philhealth # *", "TIN *", "Pag-Ibig # *",
            "Status *", "Position *", "Supervisor", "Basic Salary", "Rice Subsidy",
            "Phone Allowance", "Clothing Allowance", "Gross Semi-monthly", "Hourly Rate"
    };

    private static final String[] ADD_PLACEHOLDERS = {
            "10040", "Cruz", "Juan", "1965-02-14", "",
            "", "", "", "", "",
            "Probationary", "", "", "85000.00", "500", "500", "500", "Auto-calc", "Auto-calc"
    };

    // Status options for dropdown
    private static final String[] STATUS_OPTIONS = { "Probationary", "Regular" };

    private Employee employee;
    private boolean confirmed = false;
    private EmployeeController controller;
    private boolean isEdit;
    private JComponent[] inputComponents = new JComponent[19];
    private JLabel[] errorLabels = new JLabel[19];
    private List<String> availableSupervisors;

    public EmployeeFormDialog(Frame parent, Employee emp, String title, EmployeeController controller) {
        super(parent, title, true);
        this.employee = (emp == null) ? new Employee() : emp;
        this.controller = controller;
        this.isEdit = emp != null;
        loadSupervisors();
        setupUI(isEdit);
    }

    private void loadSupervisors() {
        availableSupervisors = new ArrayList<>();
        availableSupervisors.add("");
        try {
            H2EmployeeDao dao = new H2EmployeeDao();
            List<Employee> employees = dao.getAllEmployees();
            for (Employee e : employees) {
                String fullName = String.format("%s, %s", e.getLastName(), e.getFirstName());
                availableSupervisors.add(fullName);
            }
        } catch (Exception e) {
            System.err.println("Failed to load supervisors: " + e.getMessage());
        }
    }

    private void setupUI(boolean isEdit) {

        setTitle(isEdit ? "Edit Employee Record" : "Register New Employee");
        setLayout(new BorderLayout());

        JPanel container = new JPanel(new GridLayout(0, 3, 10, 8));
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        container.setBackground(Color.WHITE);

        for (int i = 0; i < LABELS.length; i++) {

            JLabel lbl = new JLabel(LABELS[i]);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            container.add(lbl);

            // STATUS COMBOBOX
            if (i == 10) {

                JComboBox<String> statusCombo = new JComboBox<>(STATUS_OPTIONS);
                statusCombo.setPreferredSize(new Dimension(200, 25));

                inputComponents[i] = statusCombo;
                container.add(statusCombo);

            }

            // SUPERVISOR COMBOBOX
            else if (i == 12) {

                JComboBox<String> supervisorCombo = new JComboBox<>(availableSupervisors.toArray(new String[0]));

                supervisorCombo.setPreferredSize(new Dimension(200, 25));

                inputComponents[i] = supervisorCombo;
                container.add(supervisorCombo);

            }

            // TEXT FIELDS
            else {

                JTextField field = new JTextField();
                field.setBackground(Color.WHITE);

                // Placeholder setup for ADD mode
                if (!isEdit) {
                    field.setText(ADD_PLACEHOLDERS[i]);
                    field.setForeground(Color.GRAY);
                    setupPlaceholder(field, ADD_PLACEHOLDERS[i]);
                }

                inputComponents[i] = field;
                if (isMoneyField(i)) {
                    ((AbstractDocument) field.getDocument()).setDocumentFilter(new DecimalDocumentFilter());
                }
                container.add(field);
            }

            // Error label column
            errorLabels[i] = new JLabel("");
            errorLabels[i].setForeground(Color.RED);
            errorLabels[i].setFont(new Font("SansSerif", Font.PLAIN, 10));

            container.add(errorLabels[i]);
        }

        /*
         * Make calculated fields non-editable
         * Gross Semi-monthly (index 17)
         * Hourly Rate (index 18)
         */
        ((JTextField) inputComponents[17]).setEditable(false);
        ((JTextField) inputComponents[18]).setEditable(false);

        if (isEdit) {
            populateFields();
        } else {
            setDefaultValues();
        }

        JPanel footer = createFooter();

        add(new JScrollPane(container), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        setSize(750, 850);
        setLocationRelativeTo(getOwner());
    }

    private void setupPlaceholder(JTextField field, String placeholderText) {
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholderText)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setForeground(Color.GRAY);
                    field.setText(placeholderText);
                }
            }
        });
    }

    private void setDefaultValues() {
        JTextField riceField = (JTextField) inputComponents[14];
        JTextField phoneField = (JTextField) inputComponents[15];
        JTextField clothingField = (JTextField) inputComponents[16];

        riceField.setText("500");
        riceField.setForeground(Color.BLACK);
        phoneField.setText("500");
        phoneField.setForeground(Color.BLACK);
        clothingField.setText("500");
        clothingField.setForeground(Color.BLACK);
    }

    private JPanel createFooter() {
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
        return footer;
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

    @SuppressWarnings("unchecked")
    private void populateFields() {
        ((JTextField) inputComponents[0]).setText(employee.getEmployeeNumber());
        ((JTextField) inputComponents[0]).setEditable(false);
        ((JTextField) inputComponents[1]).setText(employee.getLastName());
        ((JTextField) inputComponents[2]).setText(employee.getFirstName());

        if (employee.getBirthday() != null) {
            ((JTextField) inputComponents[3]).setText(employee.getBirthday().toString());
        }

        ((JTextField) inputComponents[4]).setText(employee.getAddress());
        ((JTextField) inputComponents[5]).setText(employee.getPhoneNumber());
        ((JTextField) inputComponents[6]).setText(employee.getSssNumber());
        ((JTextField) inputComponents[7]).setText(employee.getPhilhealthNumber());
        ((JTextField) inputComponents[8]).setText(employee.getTinNumber());
        ((JTextField) inputComponents[9]).setText(employee.getPagibigNumber());

        // Status dropdown
        ((JComboBox<String>) inputComponents[10]).setSelectedItem(employee.getStatus());

        ((JTextField) inputComponents[11]).setText(employee.getPosition());

        // Supervisor dropdown
        String supervisor = employee.getSupervisor();
        if (supervisor != null && !supervisor.isEmpty()) {
            ((JComboBox<String>) inputComponents[12]).setSelectedItem(supervisor);
        }

        ((JTextField) inputComponents[13]).setText(employee.getBasicSalary().toString());
        ((JTextField) inputComponents[14]).setText(employee.getRiceSubsidy().toString());
        ((JTextField) inputComponents[15]).setText(employee.getPhoneAllowance().toString());
        ((JTextField) inputComponents[16]).setText(employee.getClothingAllowance().toString());
        ((JTextField) inputComponents[17]).setText(employee.getGrossSemiMonthly().toString());
        ((JTextField) inputComponents[18]).setText(employee.getHourlyRate().toString());
    }

    private void attemptSave() {
        for (JLabel errorLabel : errorLabels) {
            errorLabel.setText("");
        }

        String[] fieldTexts = extractFieldTexts();
        EmployeeValidator.ValidationResult result = EmployeeValidator.validateAndPopulate(fieldTexts, !isEdit,
                availableSupervisors);

        if (!result.isValid()) {
            String[] errors = result.getErrors();
            for (int i = 0; i < errors.length && i < errorLabels.length; i++) {
                if (errors[i] != null) {
                    errorLabels[i].setText(errors[i]);
                }
            }
            return;
        }

        this.employee = result.getEmployee();

        try {
            if (isEdit) {
                controller.updateEmployee(employee);
            } else {
                controller.addEmployee(employee);
            }
            confirmed = true;
            JOptionPane.showMessageDialog(this, "Employee saved successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (RuntimeException ex) {
            if (!showDatabaseErrorNearField(ex.getMessage())) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private String[] extractFieldTexts() {

        String[] fieldTexts = new String[19];

        for (int i = 0; i < 19; i++) {

            if (i == 10) { // Status
                fieldTexts[i] = (String) ((JComboBox<String>) inputComponents[i]).getSelectedItem();

            } else if (i == 12) { // Supervisor
                fieldTexts[i] = (String) ((JComboBox<String>) inputComponents[i]).getSelectedItem();

            } else {

                JTextField field = (JTextField) inputComponents[i];
                String text = field.getText().trim();

                // Detect placeholder using color
                if (!isEdit && field.getForeground().equals(Color.GRAY)) {
                    fieldTexts[i] = "";
                } else {
                    fieldTexts[i] = text;
                }
            }
        }

        return fieldTexts;
    }

    public Employee getEmployee() {
        return employee;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private boolean isMoneyField(int index) {
        return index >= 13 && index <= 16;
    }

    private boolean showDatabaseErrorNearField(String message) {
        int fieldIndex = mapErrorToField(message);
        if (fieldIndex < 0) {
            return false;
        }

        errorLabels[fieldIndex].setText(message);
        inputComponents[fieldIndex].requestFocusInWindow();
        return true;
    }

    private int mapErrorToField(String message) {
        if (message == null) {
            return -1;
        }
        if (message.contains("Employee ID")) {
            return 0;
        }
        if (message.contains("Phone number")) {
            return 5;
        }
        if (message.contains("SSS number")) {
            return 6;
        }
        if (message.contains("PhilHealth number")) {
            return 7;
        }
        if (message.contains("TIN")) {
            return 8;
        }
        if (message.contains("Pag-IBIG")) {
            return 9;
        }
        return -1;
    }

    private static class DecimalDocumentFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            String incoming = text == null ? "" : text;
            String current = fb.getDocument().getText(0, fb.getDocument().getLength());
            String next = current.substring(0, offset) + incoming + current.substring(offset + length);

            if (next.isEmpty() || next.matches("\\d*(\\.\\d{0,2})?")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }
}
