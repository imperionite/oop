package com.motorph.oop.service;

import com.motorph.oop.model.Employee;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
        this.employeeService = Objects.requireNonNull(employeeService, "employeeService must not be null");
        this.exportService = Objects.requireNonNull(exportService, "exportService must not be null");
    }

    public List<EmployeeDirectoryRow> buildRows() {
        return employeeService.getAllEmployees().stream()
                .map(this::toDirectoryRow)
                .toList();
    }

    public void exportDirectoryPdf(Path outputFile) {
        exportService.exportPdf(TEMPLATE, buildRows(), Map.of(), outputFile);
    }

    private EmployeeDirectoryRow toDirectoryRow(Employee employee) {
        return new EmployeeDirectoryRow(
                text(employee.getEmployeeNumber()),
                fullName(employee),
                text(employee.getPosition()),
                text(employee.getStatus()),
                text(employee.getSupervisor()),
                text(employee.getAddress()),
                text(employee.getPhoneNumber()));
    }

    private String fullName(Employee employee) {
        String firstName = text(employee.getFirstName());
        String lastName = text(employee.getLastName());
        return (firstName + " " + lastName).trim();
    }

    private String text(String value) {
        return value == null ? "" : value;
    }

    /**
     * Jasper-friendly row for the employee directory report.
     */
    public static class EmployeeDirectoryRow {
        private final String employeeNumber;
        private final String fullName;
        private final String position;
        private final String status;
        private final String supervisor;
        private final String address;
        private final String phoneNumber;

        public EmployeeDirectoryRow(String employeeNumber,
                                    String fullName,
                                    String position,
                                    String status,
                                    String supervisor,
                                    String address,
                                    String phoneNumber) {
            this.employeeNumber = employeeNumber;
            this.fullName = fullName;
            this.position = position;
            this.status = status;
            this.supervisor = supervisor;
            this.address = address;
            this.phoneNumber = phoneNumber;
        }

        public String getEmployeeNumber() {
            return employeeNumber;
        }

        public String getFullName() {
            return fullName;
        }

        public String getPosition() {
            return position;
        }

        public String getStatus() {
            return status;
        }

        public String getSupervisor() {
            return supervisor;
        }

        public String getAddress() {
            return address;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }
    }
}
