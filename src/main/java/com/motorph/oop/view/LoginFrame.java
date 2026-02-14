package com.motorph.oop.view;

import com.motorph.oop.dao.EmployeeDaoImpl;
import com.motorph.oop.dao.IEmployeeDao;
import com.motorph.oop.model.User;
import com.motorph.oop.service.AttendanceServiceImpl;
import com.motorph.oop.service.AuthServiceImpl;
import com.motorph.oop.service.AuthorizationServiceImpl;
import com.motorph.oop.service.IAttendanceService;
import com.motorph.oop.service.IAuthorizationService;
import com.motorph.oop.service.IPayrollService;
import com.motorph.oop.service.PayrollServiceImpl;

import javax.swing.*;
import java.awt.*;

/**
 * Login UI frame for MotorPH Payroll System.
 * Handles authentication input and launches MainFrame on successful login.
 */
public class LoginFrame extends JFrame {

    private IEmployeeDao employeeDao;
    private IPayrollService payrollService;
    private IAuthorizationService authorizationService;
    private IAttendanceService attendanceService;
    private AuthServiceImpl authService;

    /** Default constructor initializes services and UI */
    public LoginFrame() {
        this.authService = new AuthServiceImpl();
        this.employeeDao = new EmployeeDaoImpl();
        this.payrollService = new PayrollServiceImpl();
        this.authorizationService = new AuthorizationServiceImpl();
        this.attendanceService = new AttendanceServiceImpl();
        initUI();
    }

    /** Sets up Swing UI components and layout */
    private void initUI() {
        setTitle("MotorPH Payroll System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLabel = new JLabel("MotorPH Payroll System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Username field
        JLabel userLabel = new JLabel("Username:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(userLabel, gbc);

        JTextField usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(usernameField, gbc);

        // Password field
        JLabel passLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(passLabel, gbc);

        JPasswordField passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(passwordField, gbc);

        // Login button triggers authentication
        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> attemptLogin(usernameField, passwordField));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        // Emergency admin hint
        JLabel adminHint = new JLabel("Admin: admin/admin123", JLabel.CENTER);
        adminHint.setFont(new Font("Arial", Font.ITALIC, 10));
        gbc.gridy = 4;
        panel.add(adminHint, gbc);

        add(panel);
    }

    /**
     * Attempts login using AuthService.
     * Opens MainFrame on success or shows error dialog.
     */
    private void attemptLogin(JTextField usernameField, JPasswordField passwordField) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password");
            return;
        }

        User user = authService.authenticate(username, password);
        if (user != null) {
            dispose(); // Close login window
            new MainFrame(user, employeeDao, payrollService, authorizationService, attendanceService)
                    .setVisible(true); // Launch main app
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials");
            passwordField.setText("");
        }
    }
}
