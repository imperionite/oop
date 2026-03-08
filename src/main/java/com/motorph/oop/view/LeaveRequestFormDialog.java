package com.motorph.oop.view;

import com.motorph.oop.controller.LeaveRequestController;
import com.motorph.oop.model.LeaveRequest;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LeaveRequestFormDialog extends JDialog {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LeaveRequestController controller;
    private final String employeeNumber;
    private boolean submitted = false;

    private JTextField txtStartDate, txtEndDate;
    private JTextArea txtReason;
    private JLabel lblDaysCount;

    public LeaveRequestFormDialog(javax.swing.JFrame parent, String employeeNumber, LeaveRequestController controller) {
        super(parent, "Submit Leave Request", true);
        this.employeeNumber = employeeNumber;
        this.controller = controller;
        setupUI();
    }

    private void setupUI() {
        setLayout(new BorderLayout());
        JPanel container = new JPanel(new GridLayout(4, 2, 15, 15));
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        container.setBackground(Color.WHITE);

        // Start Date
        container.add(new JLabel("Start Date (yyyy-MM-dd):"));
        txtStartDate = new JTextField();
        txtStartDate.setToolTipText("Example: 2026-03-15");
        txtStartDate.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateDaysCount();
            }
        });
        container.add(txtStartDate);

        // End Date
        container.add(new JLabel("End Date (yyyy-MM-dd):"));
        txtEndDate = new JTextField();
        txtEndDate.setToolTipText("Example: 2026-03-17");
        txtEndDate.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateDaysCount();
            }
        });
        container.add(txtEndDate);

        // Days Count
        container.add(new JLabel("Number of Days:"));
        lblDaysCount = new JLabel("0 days");
        lblDaysCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDaysCount.setForeground(new Color(52, 152, 219));
        container.add(lblDaysCount);

        // Reason
        container.add(new JLabel("Reason:"));
        txtReason = new JTextArea(4, 20);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        container.add(new JScrollPane(txtReason));

        // Footer
        JPanel footer = new JPanel(new GridLayout(1, 2, 10, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        footer.setBackground(Color.WHITE);

        JButton btnCancel = new JButton("Cancel");
        styleButton(btnCancel, new Color(149, 165, 166));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSubmit = new JButton("Submit Request");
        styleButton(btnSubmit, new Color(22, 160, 133));
        btnSubmit.addActionListener(e -> submitLeaveRequest());

        footer.add(btnCancel);
        footer.add(btnSubmit);

        add(container, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        setSize(500, 400);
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

    private void updateDaysCount() {
        try {
            String startStr = txtStartDate.getText().trim();
            String endStr = txtEndDate.getText().trim();
            if (!startStr.isEmpty() && !endStr.isEmpty()) {
                LocalDate start = LocalDate.parse(startStr, DATE_FORMAT);
                LocalDate end = LocalDate.parse(endStr, DATE_FORMAT);
                long days = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1;
                lblDaysCount.setText(days + " day" + (days != 1 ? "s" : ""));
            }
        } catch (Exception e) {
            lblDaysCount.setText("Invalid dates");
        }
    }

    private void submitLeaveRequest() {
        try {
            String startStr = txtStartDate.getText().trim();
            String endStr = txtEndDate.getText().trim();
            String reason = txtReason.getText().trim();

            if (startStr.isEmpty() || endStr.isEmpty() || reason.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate start = LocalDate.parse(startStr, DATE_FORMAT);
            LocalDate end = LocalDate.parse(endStr, DATE_FORMAT);

            LeaveRequest leave = new LeaveRequest();
            leave.setStartDate(start);
            leave.setEndDate(end);
            leave.setReason(reason);

            boolean success = controller.submitLeaveRequest(employeeNumber, leave);

            if (success) {
                JOptionPane.showMessageDialog(this, "Leave request submitted successfully!\nStatus: PENDING",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                submitted = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to submit. Check validation errors.",
                        "Submission Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use yyyy-MM-dd",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSubmitted() {
        return submitted;
    }
}
