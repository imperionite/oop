package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.DepartmentPayrollReportRow;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.model.PayrollReportRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
            double totalHours = resolvePayrollHours(type, period, emp.getEmployeeNumber(), targetMonth, targetYear);

            if (totalHours > 0) {
                Payslip payslip = payrollService.generateDetailedPayslip(
                        emp.getEmployeeNumber(),
                        targetMonth,
                        targetYear);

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

            double totalHours = resolvePayrollHours(type, period, emp.getEmployeeNumber(), targetMonth, targetYear);

            if (totalHours > 0) {

                Payslip payslip = payrollService.generateDetailedPayslip(
                        emp.getEmployeeNumber(),
                        targetMonth,
                        targetYear);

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
                        emp.getTotalBenefits(),
                        payslip.getNetPay());

                rows.add(row);
            }
        }

        return rows;
    }

    private double resolvePayrollHours(String type,
            String period,
            String employeeNumber,
            int targetMonth,
            int targetYear) {
        if (type.equalsIgnoreCase("Monthly")) {
            if (period != null && period.matches("\\d{4}-\\d{2}")) {
                return attSummary.getTotalHoursForMonth(employeeNumber, targetMonth, targetYear);
            }
            return attSummary.getTotalHoursForMonth(employeeNumber, targetMonth);
        }

        return attSummary.getTotalHoursForYear(employeeNumber, targetYear);
    }

    public List<PayrollReportRow> generateMonthlyPayrollReportRows(int month, int year) {
        List<PayrollReportRow> rows = new ArrayList<>();

        for (Employee emp : empDao.getAllEmployees()) {
            double totalHours = attSummary.getTotalHoursForMonth(
                    emp.getEmployeeNumber(),
                    month,
                    year);

            if (totalHours <= 0 && !emp.isRegularEmployee()) {
                continue;
            }

            Payslip payslip = payrollService.generateDetailedPayslip(
                    emp.getEmployeeNumber(),
                    month,
                    year);

            BigDecimal totalDeductions = totalDeductions(payslip);

            rows.add(new PayrollReportRow(
                    emp.getEmployeeNumber(),
                    emp.getFullName(),
                    emp.getStatus(),
                    totalHours,
                    payslip.getGrossSalary(),
                    totalDeductions,
                    emp.getTotalBenefits(),
                    payslip.getNetPay()));
        }

        return rows;
    }

    public List<DepartmentPayrollReportRow> generateDepartmentPayrollReportRows(int month, int year) {
        Map<String, DepartmentTotals> totalsByDepartment = new LinkedHashMap<>();

        for (Employee emp : empDao.getAllEmployees()) {
            double totalHours = attSummary.getTotalHoursForMonth(
                    emp.getEmployeeNumber(),
                    month,
                    year);

            if (totalHours <= 0 && !emp.isRegularEmployee()) {
                continue;
            }

            Payslip payslip = payrollService.generateDetailedPayslip(
                    emp.getEmployeeNumber(),
                    month,
                    year);

            String department = deriveDepartment(emp);

            DepartmentTotals totals = totalsByDepartment.computeIfAbsent(
                    department,
                    key -> new DepartmentTotals());

            totals.employeeCount++;
            totals.totalHours += totalHours;
            totals.grossPay = totals.grossPay.add(payslip.getGrossSalary());
            totals.totalDeductions = totals.totalDeductions.add(totalDeductions(payslip));
            totals.totalBenefits = totals.totalBenefits.add(emp.getTotalBenefits());
            totals.netPay = totals.netPay.add(payslip.getNetPay());
        }

        return totalsByDepartment.entrySet().stream()
                .map(entry -> new DepartmentPayrollReportRow(
                        entry.getKey(),
                        entry.getValue().employeeCount,
                        entry.getValue().totalHours,
                        entry.getValue().grossPay,
                        entry.getValue().totalDeductions,
                        entry.getValue().totalBenefits,
                        entry.getValue().netPay))
                .toList();
    }

    private BigDecimal totalDeductions(Payslip payslip) {
        return payslip.getSssDeduction()
                .add(payslip.getPhilhealthDeduction())
                .add(payslip.getPagibigDeduction())
                .add(payslip.getTaxDeduction());
    }

    private String deriveDepartment(Employee employee) {
        String position = employee.getPosition() == null ? "" : employee.getPosition().toLowerCase();

        if (position.contains("hr")) {
            return "Human Resources";
        }
        if (position.contains("payroll")
                || position.contains("accounting")
                || position.contains("account")
                || position.contains("finance")) {
            return "Payroll and Finance";
        }
        if (position.contains("it")
                || position.contains("network")
                || position.contains("technical")) {
            return "Information Technology";
        }
        if (position.contains("chief")
                || position.contains("ceo")
                || position.contains("coo")
                || position.contains("vp")
                || position.contains("president")) {
            return "Executive";
        }
        if (position.contains("admin")) {
            return "Administration";
        }

        return "Operations";
    }

    private int parseYear(String period) {
        if (period == null || period.isBlank()) {
            return LocalDate.now().getYear();
        }
        try {
            if (period.matches("\\d{4}-\\d{2}")) {
                return Integer.parseInt(period.substring(0, 4));
            }
            return Integer.parseInt(period);
        } catch (NumberFormatException e) {
            return LocalDate.now().getYear();
        }
    }

    private int parseMonth(String period) {
        if (period == null || period.isBlank()) {
            return LocalDate.now().getMonthValue();
        }
        try {
            if (period.matches("\\d{4}-\\d{2}")) {
                return Integer.parseInt(period.substring(5, 7));
            }
            return Integer.parseInt(period);
        } catch (NumberFormatException e) {
            return LocalDate.now().getMonthValue();
        }
    }

    private static class DepartmentTotals {
        private int employeeCount;
        private double totalHours;
        private BigDecimal grossPay = BigDecimal.ZERO;
        private BigDecimal totalDeductions = BigDecimal.ZERO;
        private BigDecimal totalBenefits = BigDecimal.ZERO;
        private BigDecimal netPay = BigDecimal.ZERO;
    }
}
