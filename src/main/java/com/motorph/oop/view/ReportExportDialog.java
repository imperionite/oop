package com.motorph.oop.view;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.nio.file.Path;

/**
 * Reusable dialog for report export options.
 *
 * TODO: Expand this with report-specific fields when the JasperReports services
 * are implemented.
 */
public class ReportExportDialog extends JDialog {

    private final JTextField periodField = new JTextField(12);
    private Path outputFile;
    private boolean approved;

    public ReportExportDialog(Frame owner, String title) {
        super(owner, title, true);
        setSize(520, 180);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.add(new JLabel("Period:"));
        form.add(periodField);

        JButton chooseFileButton = new JButton("Choose PDF File");
        chooseFileButton.addActionListener(event -> chooseOutputFile());
        form.add(chooseFileButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelButton = new JButton("Cancel");
        JButton exportButton = new JButton("Export");
        cancelButton.addActionListener(event -> dispose());
        exportButton.addActionListener(event -> {
            approved = true;
            dispose();
        });
        actions.add(cancelButton);
        actions.add(exportButton);

        add(form, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public String getReportPeriod() {
        return periodField.getText().trim();
    }

    public Path getOutputFile() {
        return outputFile;
    }

    public boolean isApproved() {
        return approved;
    }

    private void chooseOutputFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            outputFile = chooser.getSelectedFile().toPath();
        }
    }
}
