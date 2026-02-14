package com.motorph.oop.service;

import com.motorph.oop.model.User;

/**
 * Implements RBAC checks for employee access and payroll operations.
 */
public class AuthorizationServiceImpl implements IAuthorizationService {

    @Override
    public boolean canManageEmployees(User user) {
        return user.isHR(); // HR can manage employees
    }

    @Override
    public boolean canCalculatePayrollFor(User user, String targetEmployeeId) {
        // Payroll users can calculate any; HR only their own; employees only self
        if (user.isPayroll())
            return true;
        if (user.isEmployee() || user.isHR())
            return user.getEmployeeId().equals(targetEmployeeId);
        return false;
    }

    @Override
    public boolean canViewEmployee(User user, String targetEmployeeId) {
        // HR and Payroll can view anyone; employees can view self
        return user.isHR() || user.isPayroll() || user.getEmployeeId().equals(targetEmployeeId);
    }

    @Override
    public boolean canViewAllEmployees(User user) {
        // Only HR and Payroll can see all employees
        return user.isHR() || user.isPayroll();
    }
}
