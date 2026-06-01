package com.motorph.oop.service;

import com.motorph.oop.model.Employee;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Builds and exports employee directory report data.
 */
public class EmployeeReportService {

    private static final String TEMPLATE = "reports/employee_directory.jrxml";

    private final EmployeeService employeeService;
    private final ReportExportService exportService;

    public EmployeeReportService() {
        this(new EmployeeService(), new ReportExportService());
    }

    public EmployeeReportService(EmployeeService employeeService,
                                 ReportExportService exportService) {
        this.employeeService = employeeService;
        this.exportService = exportService;
    }

    public List<Employee> buildRows() {
        return employeeService.getAllEmployees();
    }

    public void exportDirectoryPdf(Path outputFile) {
        exportService.exportPdf(TEMPLATE, buildRows(), Map.of(), outputFile);
    }
}
