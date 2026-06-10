package com.motorph.oop.tests;

import com.motorph.oop.model.PayrollReportRow;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.PayrollService;

import com.motorph.oop.controller.PayrollController;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PayrollReportExportTest {

    @Test
    void payrollReportServiceCanBeCreated() {
        assertNotNull(new PayrollReportService());
        assertNotNull(new PayrollService());
    }

    @Test
    void payrollReportRowCanHoldReportValues() {

        PayrollReportRow row = new PayrollReportRow(
                "10001",
                "Sample Employee",
                "Regular",
                160.0,
                new BigDecimal("50000.00"),
                new BigDecimal("5000.00"),
                new BigDecimal("3000.00"),
                new BigDecimal("48000.00")
        );

        assertEquals("10001", row.getEmployeeNumber());
        assertEquals("Sample Employee", row.getEmployeeName());
        assertEquals(new BigDecimal("48000.00"), row.getNetPay());
    }

    //ADDED: required test (row generation)
    @Test
    void payrollReportRowsCanBeGenerated() {

        PayrollReportService service = new PayrollReportService();

        List<PayrollReportRow> rows =
                service.generatePayrollReportRows("Monthly", "1");

        assertNotNull(rows);

        if (!rows.isEmpty()) {
            PayrollReportRow row = rows.get(0);

            assertNotNull(row.getEmployeeNumber());
            assertNotNull(row.getEmployeeName());
            assertNotNull(row.getNetPay());
        }
    }

    //ADDED: Controller integration check (no PDF execution)
    @Test
    void payrollControllerCanGenerateReportRows() {

        PayrollController controller = new PayrollController();

        List<PayrollReportRow> rows =
                controller.generatePayrollReportRows("Monthly", "1");

        assertNotNull(rows);
    }

    @Disabled("TODO: Enable after payroll JasperReports export method is implemented.")
    @Test
    void exportsPayrollReportPdf() {
        // No PDF execution required for Task 3
    }
}