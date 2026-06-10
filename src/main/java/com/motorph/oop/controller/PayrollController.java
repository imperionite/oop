package com.motorph.oop.controller;

import com.motorph.oop.model.Payslip;
import com.motorph.oop.model.PayrollReportRow;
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

    public Payslip generatePayslip(String employeeNumber, double hoursWorked) {
        return payrollService.generatePayslip(employeeNumber, hoursWorked);
    }

    public Payslip calculateMonthlyPayroll(String employeeNumber, double hoursWorked) {
        return payrollService.generatePayslip(employeeNumber, hoursWorked);
    }

    // EXPORT: PAYROLL REPORT
    public void exportPayrollReportPdf(String type, String period, Path outputPath) {

        List<Payslip> data = reportService.generatePayrollReport(type, period);

        Map<String, Object> params = new HashMap<>();
        params.put("REPORT_TYPE", type);
        params.put("PERIOD", period);

        exportService.exportPdf(
                "reports/payroll_report.jrxml",
                data,
                params,
                outputPath);
    }

    // EXPORT: MONTHLY REPORT
    public void exportMonthlyPayrollReportPdf(int month, int year, Path outputPath) {

        List<Payslip> data = reportService.generatePayrollReport("Monthly", String.valueOf(month));

        Map<String, Object> params = new HashMap<>();
        params.put("MONTH", month);
        params.put("YEAR", year);

        exportService.exportPdf(
                "reports/monthly_payroll_report.jrxml",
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