package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;

import net.sf.jasperreports.engine.JasperPrint;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PayrollService {

    private final JSONObject config;
    private final PayrollCalculator calculator;
    private final EmployeeDaoInterface employeeDao;
    private final AttendanceSummaryService attendanceService;
    private final ReportExportService exportService;

    public PayrollService(EmployeeDaoInterface employeeDao) {
        this.config = loadConfig();
        this.calculator = new PayrollCalculator(config);
        this.employeeDao = employeeDao;
        this.attendanceService = new AttendanceSummaryService();
        this.exportService = new ReportExportService();
    }

    public PayrollService() {
        this(new H2EmployeeDao());
    }

    public Payslip generatePayslip(String employeeNumber, double hoursWorked) {
        Employee emp = employeeDao.findById(employeeNumber);

        if (emp == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeNumber);
        }

        return calculator.calculate(emp, hoursWorked);
    }

    public Payslip generateDetailedPayslip(String employeeNumber, int month, int year) {

        Employee emp = employeeDao.findById(employeeNumber);

        if (emp == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeNumber);
        }

        double hoursWorked = attendanceService.getTotalHoursForMonth(employeeNumber, month, year);

        Payslip payslip = calculator.calculate(emp, hoursWorked);

        payslip.setPayslipNumber(
                "PS-" + year + String.format("%02d", month) + "-" + employeeNumber);

        payslip.setPayrollPeriod(month + "/" + year);
        payslip.setGeneratedDate(LocalDate.now().toString());

        payslip.setPosition(emp.getPosition());
        payslip.setStatus(emp.getStatus());
        payslip.setDepartment(resolveDepartment(emp));

        return payslip;
    }

    public void exportPayslip(String employeeNumber, int month, int year, Path outputPath) {
        Payslip payslip = generateDetailedPayslip(employeeNumber, month, year);

        Map<String, Object> params = new HashMap<>();
        params.put("COMPANY_NAME", "MotorPH");
        params.put("MONTH", month);
        params.put("YEAR", year);
        params.put("GENERATED_DATE", LocalDate.now().toString());

        exportService.exportPdf(
                "reports/payslip.jrxml",
                List.of(payslip),
                params,
                outputPath);
    }

    private JSONObject loadConfig() {
        try {
            FileReader reader = new FileReader("src/main/resources/contributions.json");
            return new JSONObject(new JSONTokener(reader));
        } catch (Exception e) {
            System.err.println("Could not load contributions.json: " + e.getMessage());
            return new JSONObject();
        }
    }

    private String resolveDepartment(Employee employee) {
        String position = employee.getPosition() == null ? "" : employee.getPosition().toLowerCase();

        if (position.contains("hr"))
            return "Human Resources";
        if (position.contains("payroll") || position.contains("finance") || position.contains("account"))
            return "Payroll and Finance";
        if (position.contains("it"))
            return "Information Technology";
        if (position.contains("admin"))
            return "Administration";

        return "Operations";
    }

    public Payslip calculateMonthlyPayroll(Employee employee, double hoursWorked) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }

        return calculator.calculate(employee, hoursWorked);
    }

    public JasperPrint generatePayslipReport(
            String employeeNumber,
            int month,
            int year) {

        Payslip payslip = generateDetailedPayslip(employeeNumber, month, year);

        Map<String, Object> params = new HashMap<>();
        params.put("MONTH", month);
        params.put("YEAR", year);

        return exportService.generateReport(
                "reports/payslip.jrxml",
                List.of(payslip),
                params);
    }
}