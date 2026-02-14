package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;

/**
 * Payroll computation service contract.
 */
public interface IPayrollService {

    Payslip calculateNetPay(Employee emp, double payrollHours, String selectedMonth);

    int getDaysWorked(double hours);
}
