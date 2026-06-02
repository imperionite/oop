package com.motorph.oop.service;

import com.motorph.oop.model.Attendance;
import com.motorph.oop.model.AttendanceReportRow;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Builds and exports attendance report data.
 */
public class AttendanceReportService {

    private static final String TEMPLATE = "reports/attendance_summary.jrxml";

    private final AttendanceService attendanceService;
    private final ReportExportService exportService;

    public AttendanceReportService() {
        this(new AttendanceService(), new ReportExportService());
    }

    public AttendanceReportService(AttendanceService attendanceService,
                                   ReportExportService exportService) {
        this.attendanceService = attendanceService;
        this.exportService = exportService;
    }

    public List<AttendanceReportRow> buildRows(String employeeNumber, String role) {
        return attendanceService.getAttendanceHistory(employeeNumber, role).stream()
                .map(this::toReportRow)
                .toList();
    }

    public void exportPdf(String employeeNumber, String role, Path outputFile) {
        exportService.exportPdf(TEMPLATE, buildRows(employeeNumber, role), Map.of(), outputFile);
    }

    private AttendanceReportRow toReportRow(Attendance attendance) {
        return new AttendanceReportRow(
                attendance.getEmployeeNumber(),
                attendance.getDate(),
                attendance.getLogIn(),
                attendance.getLogOut(),
                attendance.getTotalHours(),
                attendanceService.getAttendanceStatus(attendance));
    }
}
