package com.motorph.oop.controller;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.EmployeeReportService.EmployeeDirectoryRow;
import com.motorph.oop.service.EmployeeService;
import com.motorph.oop.service.ReportExportService;

import java.nio.file.Path;
import java.util.List;

public class EmployeeController {

    private final EmployeeService service;
    private final EmployeeReportService reportService;

    public EmployeeController() {
        this.service = new EmployeeService();
        this.reportService = new EmployeeReportService(service, new ReportExportService());
    }

    public List<Employee> getAllEmployees() {
        return service.getAllEmployees();
    }

    public Employee findEmployeeById(String id) {
        return service.findEmployeeById(id);
    }

    public void addEmployee(Employee employee) {
        service.addEmployee(employee);
    }

    public void updateEmployee(Employee employee) {
        service.updateEmployee(employee);
    }

    public void deleteEmployee(String employeeNumber) {
        service.deleteEmployee(employeeNumber);
    }

    public List<EmployeeDirectoryRow> getEmployeeDirectoryReportRows() {
        return reportService.buildRows();
    }

    public void exportEmployeeDirectoryReport(Path outputFile) {
        reportService.exportDirectoryPdf(outputFile);
    }
}
