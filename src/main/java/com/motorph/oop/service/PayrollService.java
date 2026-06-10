package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import com.motorph.oop.service.AttendanceSummaryService;
import com.motorph.oop.service.ReportExportService;

public class PayrollService {
    private final JSONObject config;
    private final PayrollCalculator calculator;
    private final EmployeeDaoInterface employeeDao;

    // Reuse services instead of creating new instances inside methods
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

    public Payslip calculateMonthlyPayroll(Employee employee, double hoursWorked) {
        return calculator.calculate(employee, hoursWorked);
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

    // === TASK 2 EXPORT METHOD ===
    public void exportPayslip(String employeeNumber, int month, int year, Path outputPath) {

        double hoursWorked = attendanceService.getTotalHoursForMonth(employeeNumber, month);

        Payslip payslip = generatePayslip(employeeNumber, hoursWorked);

        Map<String, Object> params = new HashMap<>();
        params.put("EMPLOYEE_ID", employeeNumber);
        params.put("MONTH", month);
        params.put("YEAR", year);

        exportService.exportPdf(
                "reports/payslip.jrxml",
                List.of(payslip),
                params,
                outputPath
        );
    }
}