package com.motorph.oop.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.motorph.oop.model.Attendance;
import com.motorph.oop.model.AttendanceReportRow;
import com.motorph.oop.model.Employee;
import com.motorph.oop.service.AttendanceReportService;
import com.motorph.oop.service.AttendanceService;
import com.motorph.oop.service.EmployeeService;

public class AttendanceController {

    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;
    private final AttendanceReportService reportService;  // NEW

    public AttendanceController() {
        this.attendanceService = new AttendanceService();
        this.employeeService = new EmployeeService();
        this.reportService = new AttendanceReportService();  // NEW
    }
    
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    public Employee getEmployeeById(String id) {
        return employeeService.findEmployeeById(id);
    }

    public String getEmployeeName(String id) {
        Employee e = employeeService.findEmployeeById(id);
        return e != null ? e.getFullName() : "Unknown";
    }

    public List<Attendance> getAttendanceHistory(String employeeId, String role) {
        return attendanceService.getAttendanceHistory(employeeId, role);
    }

    public String recordAttendance(String employeeId,
            LocalDate date,
            LocalTime timeIn,
            LocalTime timeOut) {

        return attendanceService.recordAttendance(employeeId, date, timeIn, timeOut);
    }

    public double calculateTotalHours(List<Attendance> records) {
        return attendanceService.calculateTotalHours(records);
    }

    public String getAttendanceStatus(Attendance attendance) {
        return attendanceService.getAttendanceStatus(attendance);
    }

    /**
     * @param employeeNumber Employee ID (null for all if role permits)
     * @param role User role (HR/Admin can see all)
     * @param startDate Start date filter (null = no lower bound)
     * @param endDate End date filter (null = no upper bound)
     * @return List of AttendanceReportRow objects ready for reporting
     */
    public List<AttendanceReportRow> getAttendanceReportData(
            String employeeNumber, 
            String role, 
            LocalDate startDate, 
            LocalDate endDate) {
        
        return reportService.buildReportRows(employeeNumber, role, startDate, endDate);
    }
    
    /**
     * Get attendance report data filtered by period string
     * @param employeeNumber Employee ID
     * @param role User role
     * @param period Period (YYYY for yearly, YYYY-MM for monthly)
     * @return List of AttendanceReportRow objects
     */
    public List<AttendanceReportRow> getAttendanceReportDataByPeriod(
            String employeeNumber, 
            String role, 
            String period) {
        
        return reportService.buildReportRowsByPeriod(employeeNumber, role, period);
    }
    
    /**
     * Get attendance report data for a specific month
     */
    public List<AttendanceReportRow> getAttendanceReportDataForMonth(
            String employeeNumber, 
            String role, 
            int year, 
            int month) {
        
        return reportService.buildReportRowsForMonth(employeeNumber, role, year, month);
    }
    
    /**
     * Get attendance report data for a specific year
     */
    public List<AttendanceReportRow> getAttendanceReportDataForYear(
            String employeeNumber, 
            String role, 
            int year) {
        
        return reportService.buildReportRowsForYear(employeeNumber, role, year);
    }
 
    public void exportAttendanceReportPdf(
            String employeeNumber, 
            String role, 
            LocalDate startDate, 
            LocalDate endDate, 
            java.nio.file.Path outputPath) {
        
        List<AttendanceReportRow> data = getAttendanceReportData(employeeNumber, role, startDate, endDate);
        
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("EMPLOYEE_NUMBER", employeeNumber != null ? employeeNumber : "ALL");
        params.put("START_DATE", startDate != null ? startDate.toString() : "All");
        params.put("END_DATE", endDate != null ? endDate.toString() : "All");
        params.put("GENERATED_DATE", LocalDate.now().toString());
        
        new com.motorph.oop.service.ReportExportService().exportPdf(
            "reports/attendance_summary.jrxml",
            data,
            params,
            outputPath
        );
    }
}