package com.motorph.oop.view;

import com.motorph.oop.dao.H2UserDao;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private H2UserDao userDao = new H2UserDao();

    public LoginFrame() {
        setupUI();
    }

    private void setupUI() {
        setTitle("MotorPH Security Portal");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        header.setPreferredSize(new Dimension(0, 100));
        JLabel lblTitle = new JLabel("MotorPH Payroll & HRIS AUTH");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        header.add(lblTitle);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsername = new JTextField(15);
        txtPassword = new JPasswordField(15);
        JButton btnLogin = new JButton("Login to Dashboard");

        btnLogin.setBackground(new Color(52, 152, 219));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.setOpaque(true);
        btnLogin.setBorderPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridy = 1;
        form.add(txtUsername, gbc);
        gbc.gridy = 2;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridy = 3;
        form.add(txtPassword, gbc);
        gbc.gridy = 4;
        gbc.insets = new Insets(30, 10, 10, 10);
        form.add(btnLogin, gbc);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String role = userDao.authenticate(user, pass);

        if (role != null) {
            // Extract the Employee ID from the username (e.g., "user-1001" -> "1001")
            String empId = "";
            if (user.contains("-")) {
                empId = user.split("-")[1];
            } else {
                empId = user; // fallback
            }

            JOptionPane.showMessageDialog(this, "Login Successful! Role: " + role);
            this.dispose();

            // Pass BOTH role and ID to the MainFrame
            new MainFrame(role, empId).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Credentials.", "Security Alert", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}