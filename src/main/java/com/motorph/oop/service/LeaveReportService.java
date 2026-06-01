package com.motorph.oop.service;

import com.motorph.oop.model.LeaveRequest;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Builds and exports leave request report data.
 */
public class LeaveReportService {

    private static final String TEMPLATE = "reports/leave_summary.jrxml";

    private final LeaveRequestService leaveRequestService;
    private final ReportExportService exportService;

    public LeaveReportService() {
        this(new LeaveRequestService(), new ReportExportService());
    }

    public LeaveReportService(LeaveRequestService leaveRequestService,
                              ReportExportService exportService) {
        this.leaveRequestService = leaveRequestService;
        this.exportService = exportService;
    }

    public List<LeaveRequest> buildRowsForEmployee(String employeeNumber) {
        return leaveRequestService.getEmployeeLeaves(employeeNumber);
    }

    public void exportEmployeeLeavePdf(String employeeNumber, Path outputFile) {
        exportService.exportPdf(TEMPLATE, buildRowsForEmployee(employeeNumber), Map.of(), outputFile);
    }
}
