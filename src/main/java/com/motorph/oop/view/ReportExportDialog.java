package com.motorph.oop.view;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.nio.file.Path;

/**
 * Reusable dialog for report export configuration.
 *
 * Task 2 Requirements:
 * - Report period fields
 * - Employee number when needed
 * - PDF chooser
 * - Validation
 * - Exposed getters
 */
public class ReportExportDialog extends JDialog {

    private JTextField txtStartPeriod;
    private JTextField txtEndPeriod;
    private JTextField txtEmployeeNumber;
    private JTextField txtOutputPath;

    private JLabel lblStartPeriod;
    private JLabel lblEndPeriod;
    private JLabel lblEmployeeNumber;

    private JButton btnChooseFile;
    private JButton btnExport;
    private JButton btnCancel;

    private Path outputFile;
    private boolean approved = false;

    private final boolean requiresPeriod;
    private final boolean requiresEmployee;

    public ReportExportDialog(
            Frame owner,
            String reportTitle,
            boolean requiresPeriod,
            boolean requiresEmployee) {
        super(owner, reportTitle + " Export", true);

        this.requiresPeriod = requiresPeriod;
        this.requiresEmployee = requiresEmployee;

        initializeComponents(reportTitle);
        configureFieldVisibility();
        setupListeners();
    }

    private void initializeComponents(String reportTitle) {

        setTitle(reportTitle + " Export");
        setSize(550, 330);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setLayout(new BorderLayout(15, 15));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Export " + reportTitle);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titlePanel.add(titleLabel);

        add(titlePanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Start Period
        lblStartPeriod = new JLabel("Start Period (YYYY-MM):");
        txtStartPeriod = new JTextField(18);

        // End Period
        lblEndPeriod = new JLabel("End Period (YYYY-MM):");
        txtEndPeriod = new JTextField(18);

        // Employee Number
        lblEmployeeNumber = new JLabel("Employee Number:");
        txtEmployeeNumber = new JTextField(18);

        // Output path
        JLabel lblOutput = new JLabel("PDF Output:");

        txtOutputPath = new JTextField(18);
        txtOutputPath.setEditable(false);

        btnChooseFile = new JButton("Choose File");

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lblStartPeriod, gbc);

        gbc.gridx = 1;
        formPanel.add(txtStartPeriod, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(lblEndPeriod, gbc);

        gbc.gridx = 1;
        formPanel.add(txtEndPeriod, gbc);

        // Row 3
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(lblEmployeeNumber, gbc);

        gbc.gridx = 1;
        formPanel.add(txtEmployeeNumber, gbc);

        // Row 4
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(lblOutput, gbc);

        gbc.gridx = 1;
        formPanel.add(txtOutputPath, gbc);

        gbc.gridx = 2;
        formPanel.add(btnChooseFile, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Footer buttons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnCancel = new JButton("Cancel");
        btnExport = new JButton("Export");

        footerPanel.add(btnCancel);
        footerPanel.add(btnExport);

        add(footerPanel, BorderLayout.SOUTH);
    }

    private void configureFieldVisibility() {

        // Period fields
        lblStartPeriod.setVisible(requiresPeriod);
        txtStartPeriod.setVisible(requiresPeriod);

        lblEndPeriod.setVisible(requiresPeriod);
        txtEndPeriod.setVisible(requiresPeriod);

        // Employee number field
        lblEmployeeNumber.setVisible(requiresEmployee);
        txtEmployeeNumber.setVisible(requiresEmployee);
    }

    private void setupListeners() {

        btnChooseFile.addActionListener(e -> chooseOutputFile());

        btnCancel.addActionListener(e -> dispose());

        btnExport.addActionListener(e -> validateAndApprove());
    }

    private void chooseOutputFile() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Select PDF Output File");

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "PDF Files (*.pdf)",
                        "pdf"));

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            String selectedPath = chooser.getSelectedFile().getAbsolutePath();

            // Auto append .pdf
            if (!selectedPath.toLowerCase().endsWith(".pdf")) {
                selectedPath += ".pdf";
            }

            outputFile = Path.of(selectedPath);
            txtOutputPath.setText(selectedPath);
        }
    }

    private void validateAndApprove() {

        // Validate report period
        if (requiresPeriod) {

            String start = txtStartPeriod.getText().trim();
            String end = txtEndPeriod.getText().trim();

            if (start.isEmpty() || end.isEmpty()) {
                showError("Start and End Period are required.");
                return;
            }

            if (!isValidPeriod(start) || !isValidPeriod(end)) {
                showError("Period must follow YYYY-MM format.");
                return;
            }
        }

        // Validate employee number
        if (requiresEmployee) {

            String employeeNumber = txtEmployeeNumber.getText().trim();

            if (employeeNumber.isEmpty()) {
                showError("Employee Number is required.");
                return;
            }
        }

        // Validate PDF path
        if (outputFile == null) {
            showError("Please select a PDF output file.");
            return;
        }

        approved = true;
        dispose();
    }

    private boolean isValidPeriod(String value) {
        return value.matches("^\\d{4}-(0[1-9]|1[0-2])$");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public String getStartPeriod() {
        return txtStartPeriod.getText().trim();
    }

    public String getEndPeriod() {
        return txtEndPeriod.getText().trim();
    }

    public String getEmployeeNumber() {
        return txtEmployeeNumber.getText().trim();
    }

    public Path getOutputFile() {
        return outputFile;
    }

    public boolean isApproved() {
        return approved;
    }
}
