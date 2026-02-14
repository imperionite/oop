package com.motorph.oop.service;

import com.motorph.oop.model.User;

/**
 * RBAC Authorization contract for role-based access control.
 * Centralizes all permission checks across the application.
 */
public interface IAuthorizationService {
    
    /**
     * Checks if current user can perform CRUD on employees.
     */
    boolean canManageEmployees(User user);
    
    /**
     * Checks if user can calculate payroll for specific employee.
     */
    boolean canCalculatePayrollFor(User user, String targetEmployeeId);
    
    /**
     * Checks if user can view employee profile.
     */
    boolean canViewEmployee(User user, String targetEmployeeId);
    
    /**
     * Checks if user can view all employees list.
     */
    boolean canViewAllEmployees(User user);
}
