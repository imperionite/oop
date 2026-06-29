package com.motorph.oop.controller;

import com.motorph.oop.model.Payslip;
import com.motorph.oop.model.PayrollReportRow;
import com.motorph.oop.model.DepartmentPayrollReportRow;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.PayrollService;
import com.motorph.oop.service.ReportExportService;
import com.motorph.oop.service.AttendanceSummaryService;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* UI → Controller → Service → ExportService (JasperReports) */
public class PayrollController {

    private final PayrollReportService reportService;
    private final PayrollService payrollService;
    private final ReportExportService exportService;

    public PayrollController() {
        this.reportService = new PayrollReportService();
        this.payrollService = new PayrollService();
        this.exportService = new ReportExportService();
    }

    // REPORT GENERATION (UI LIST)
    public List<Payslip> generatePayrollReport(String type, String period) {
        return reportService.generatePayrollReport(type, period);
    }

    public List<PayrollReportRow> generatePayrollReportRows(String type, String period) {
        return reportService.generatePayrollReportRows(type, period);
    }

    public List<PayrollReportRow> generateMonthlyPayrollReportRows(int month, int year) {
        return reportService.generateMonthlyPayrollReportRows(month, year);
    }

    public List<DepartmentPayrollReportRow> generateDepartmentPayrollReportRows(int month, int year) {
        return reportService.generateDepartmentPayrollReportRows(month, year);
    }

    public Payslip generatePayslip(String employeeNumber, double hoursWorked) {
        return payrollService.generatePayslip(employeeNumber, hoursWorked);
    }

    public Payslip calculateMonthlyPayroll(String employeeNumber, double hoursWorked) {
        return payrollService.generatePayslip(employeeNumber, hoursWorked);
    }

    // EXPORT: PAYROLL REPORT
    public void exportPayrollReportPdf(String type, String period, Path outputPath) {

        List<PayrollReportRow> data = reportService.generatePayrollReportRows(type, period);

        Map<String, Object> params = new HashMap<>();
        params.put("REPORT_TYPE", type);
        params.put("PERIOD", period);

        exportService.exportPdf(
                "reports/payroll_summary.jrxml",
                data,
                params,
                outputPath);
    }

    // EXPORT: MONTHLY REPORT
    public void exportMonthlyPayrollReportPdf(int month, int year, Path outputPath) {

        List<PayrollReportRow> data = reportService.generateMonthlyPayrollReportRows(month, year);

        Map<String, Object> params = new HashMap<>();
        params.put("REPORT_TYPE", "Monthly");
        params.put("MONTH", month);
        params.put("YEAR", year);
        params.put("PERIOD", String.format("%04d-%02d", year, month));

        exportService.exportPdf(
                "reports/payroll_summary.jrxml",
                data,
                params,
                outputPath);
    }

    public void exportDepartmentPayrollReportPdf(int month, int year, Path outputPath) {

        List<DepartmentPayrollReportRow> data = reportService.generateDepartmentPayrollReportRows(month, year);

        Map<String, Object> params = new HashMap<>();
        params.put("MONTH", month);
        params.put("YEAR", year);
        params.put("PERIOD", String.format("%04d-%02d", year, month));

        exportService.exportPdf(
                "reports/department_payroll_summary.jrxml",
                data,
                params,
                outputPath);
    }

    // EXPORT: PAYSLIP (FIXED)
    public void exportPayslipPdf(String employeeNumber, int month, int year, Path outputPath) {

        AttendanceSummaryService attendanceService = new AttendanceSummaryService();

        double hoursWorked = attendanceService.getTotalHoursForMonth(employeeNumber, month);

        Payslip payslip = payrollService.generatePayslip(employeeNumber, hoursWorked);

        Map<String, Object> params = new HashMap<>();
        params.put("EMPLOYEE_ID", employeeNumber);
        params.put("MONTH", month);
        params.put("YEAR", year);

        exportService.exportPdf(
                "reports/payslip.jrxml",
                List.of(payslip),
                params,
                outputPath);
    }
}
