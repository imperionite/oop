package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.User;
import java.util.List;

/**
 * RBAC-aware employee profile management contract.
 */
public interface IProfileService {

    List<Employee> viewProfiles(User user);

    void addEmployee(User user, Employee employee);

    void updateEmployee(User user, Employee employee);

    void deleteEmployee(User user, String employeeId);

    com.motorph.oop.model.Payslip calculatePayslip(
            User user, String employeeId, double hoursWorked);
}
