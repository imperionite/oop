package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.model.PayrollReportRow;

import java.math.BigDecimal;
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

    // KEEP EXISTING METHOD (unchanged)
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

                payslip.setPosition(emp.getPosition());
                payslip.setStatus(emp.getStatus());
                payslip.setBasicSalary(emp.getBasicSalary());
                payslip.setTotalHours(totalHours);

                payslips.add(payslip);
            }
        }
        return payslips;
    }

    // NEW TASK (REPORT ROWS)
    public List<PayrollReportRow> generatePayrollReportRows(String type, String period) {
        List<PayrollReportRow> rows = new ArrayList<>();
        List<Employee> employees = empDao.getAllEmployees();

        int targetYear = parseYear(period);
        int targetMonth = parseMonth(period);

        for (Employee emp : employees) {

            double totalHours = type.equalsIgnoreCase("Monthly")
                    ? attSummary.getTotalHoursForMonth(emp.getEmployeeNumber(), targetMonth)
                    : attSummary.getTotalHoursForYear(emp.getEmployeeNumber(), targetYear);

            if (totalHours > 0) {

                Payslip payslip = payrollService.generatePayslip(emp.getEmployeeNumber(), totalHours);

                // SAFE deduction calculation (based on your Payslip fields)
                BigDecimal totalDeductions = payslip.getSssDeduction()
                        .add(payslip.getPhilhealthDeduction())
                        .add(payslip.getPagibigDeduction())
                        .add(payslip.getTaxDeduction());

                PayrollReportRow row = new PayrollReportRow(
                        emp.getEmployeeNumber(),
                        emp.getFirstName() + " " + emp.getLastName(),
                        emp.getStatus(),
                        totalHours,
                        payslip.getGrossSalary(),
                        totalDeductions,
                        BigDecimal.ZERO, // benefits not defined in Payslip
                        payslip.getNetPay()
                );

                rows.add(row);
            }
        }

        return rows;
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