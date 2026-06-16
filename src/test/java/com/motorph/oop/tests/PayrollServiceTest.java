package com.motorph.oop.tests;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.PayrollService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PayrollServiceTest {

    @Mock
    private EmployeeDaoInterface employeeDao;

    @InjectMocks
    private PayrollService payrollService;

    @Test
    void shouldGeneratePayslipWhenEmployeeExists() {

        Employee emp = new Employee();
        emp.setEmployeeNumber("10001");
        emp.setFirstName("Juan");
        emp.setLastName("Dela Cruz");
        emp.setPosition("Developer");
        emp.setStatus("Regular");
        emp.setBasicSalary(new BigDecimal("50000"));

        when(employeeDao.findById("10001")).thenReturn(emp);

        Payslip payslip = payrollService.generatePayslip("10001", 160);

        assertNotNull(payslip);
        assertEquals("10001", payslip.getEmployeeId());
        assertEquals("Juan Dela Cruz", payslip.getEmployeeName());

        verify(employeeDao).findById("10001");
    }

    @Test
    void shouldThrowExceptionWhenEmployeeNotFound() {

        when(employeeDao.findById("99999")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            payrollService.generatePayslip("99999", 160);
        });

        verify(employeeDao).findById("99999");
    }
}