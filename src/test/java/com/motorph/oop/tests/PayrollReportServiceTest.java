package com.motorph.oop.tests;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.model.PayrollReportRow;
import com.motorph.oop.service.AttendanceSummaryService;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.PayrollService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PayrollReportServiceTest {

    @Mock
    private EmployeeDaoInterface empDao;

    @Mock
    private AttendanceSummaryService attSummary;

    @Mock
    private PayrollService payrollService;

    @InjectMocks
    private PayrollReportService reportService;

    @Test
    void shouldIncludeEmployeeWhenHasHours() {

        Employee emp = new Employee();
        emp.setEmployeeNumber("10001");
        emp.setFirstName("Juan");
        emp.setLastName("Dela Cruz");

        Payslip payslip = new Payslip("10001", "Juan Dela Cruz");

        when(empDao.getAllEmployees()).thenReturn(List.of(emp));
        when(attSummary.getTotalHoursForMonth("10001", 1)).thenReturn(160.0);
        when(payrollService.generatePayslip("10001", 160.0)).thenReturn(payslip);

        List<Payslip> result = reportService.generatePayrollReport("Monthly", "1");

        assertEquals(1, result.size());
        assertEquals("10001", result.get(0).getEmployeeId());
    }
}