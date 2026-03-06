package com.motorph.oop.controller;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.PayrollService;

import java.util.List;

public class PayrollController {
    private PayrollService payrollService;

    public PayrollController() {
        this.payrollService = new PayrollService();
    }

    // =============================
    // Employee Retrieval Methods
    // =============================
    
    /**
     * Gets all employees from the database
     * @return List of all employees
     */
    public List<Employee> getEmployeeList() {
        return payrollService.getAllEmployees();
    }

    /**
     * Finds an employee by their employee number
     * @param employeeNumber the employee number to search for
     * @return the Employee object or null if not found
     */
    public Employee getEmployeeById(String employeeNumber) {
        return payrollService.findEmployeeById(employeeNumber);
    }

    // =============================
    // Employee CRUD Operations
    // =============================
    
    /**
     * Adds a new employee to the database
     * @param employee the Employee object to add
     */
    public void addEmployee(Employee employee) {
        payrollService.addEmployee(employee);
    }

    /**
     * Updates an existing employee record in the database
     * @param employee the Employee object with updated information
     */
    public void updateEmployee(Employee employee) {
        payrollService.updateEmployee(employee);
    }

    /**
     * Deletes an employee from the database
     * @param employeeNumber the employee number to delete
     */
    public void deleteEmployee(String employeeNumber) {
        payrollService.deleteEmployee(employeeNumber);
    }
}