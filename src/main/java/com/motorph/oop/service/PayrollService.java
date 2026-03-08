package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;

public class PayrollService {
    private final JSONObject config;
    private final PayrollCalculator calculator;
    private final EmployeeDaoInterface employeeDao; 

    // Constructor injection
    public PayrollService(EmployeeDaoInterface employeeDao) {
        this.config = loadConfig();
        this.calculator = new PayrollCalculator(config);
        this.employeeDao = employeeDao;
    }

    // Default constructor for backward compatibility
    public PayrollService() {
        this(new H2EmployeeDao()); // Default DAO
    }

    // === PAYROLL OPERATIONS ONLY ===
    public Payslip generatePayslip(String employeeNumber, double hoursWorked) {
        Employee emp = employeeDao.findById(employeeNumber);
        if (emp == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeNumber);
        }
        return calculator.calculate(emp, hoursWorked);
    }

    // BACKWARD COMPATIBILITY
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
}
