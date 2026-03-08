package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollReportService {
    private final AttendanceSummaryService attSummary;
    private final EmployeeDaoInterface empDao;
    private final PayrollService payrollService;

    public PayrollReportService() {
        this(new H2EmployeeDao(), new AttendanceSummaryService(), new PayrollService());
    }

    public PayrollReportService(EmployeeDaoInterface empDao,
            AttendanceSummaryService attSummary,
            PayrollService payrollService) {
        this.empDao = empDao;
        this.attSummary = attSummary;
        this.payrollService = payrollService;
    }

    public List<Payslip> generatePayrollReport(String type, String period) {
        List<Payslip> payslips = new ArrayList<>();
        List<Employee> employees = empDao.getAllEmployees();

        int targetYear = parseYear(period);
        int targetMonth = parseMonth(period);

        for (Employee emp : employees) {
            double totalHours = type.equalsIgnoreCase("Monthly")
                    ? attSummary.getTotalHoursForMonth(emp.getEmployeeNumber(), targetMonth)
                    : attSummary.getTotalHoursForYear(emp.getEmployeeNumber(), targetYear);

            if (totalHours > 0) {
                Payslip payslip = payrollService.generatePayslip(emp.getEmployeeNumber(), totalHours);

                // Populate additional fields for reports
                payslip.setPosition(emp.getPosition());
                payslip.setStatus(emp.getStatus());
                payslip.setBasicSalary(emp.getBasicSalary());
                payslip.setTotalHours(totalHours);

                payslips.add(payslip);
            }
        }
        return payslips;
    }

    private int parseYear(String period) {
        try {
            return Integer.parseInt(period);
        } catch (NumberFormatException e) {
            return LocalDate.now().getYear();
        }
    }

    private int parseMonth(String period) {
        try {
            return Integer.parseInt(period);
        } catch (NumberFormatException e) {
            return LocalDate.now().getMonthValue();
        }
    }
}
