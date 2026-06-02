package com.motorph.oop.tests;

import com.motorph.oop.model.PayrollReportRow;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.PayrollService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
                new BigDecimal("48000.00"));

        assertEquals("10001", row.getEmployeeNumber());
        assertEquals(new BigDecimal("48000.00"), row.getNetPay());
    }

    @Disabled("TODO: Enable after payroll JasperReports export method is implemented.")
    @Test
    void exportsPayrollReportPdf() {
        // TODO: Call the final PayrollReportService export method.
    }
}
