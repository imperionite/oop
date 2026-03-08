package com.motorph.oop.controller;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeService;

import java.util.List;

public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController() {
        this.service = new EmployeeService();
    }

    public List<Employee> getAllEmployees() {
        return service.getAllEmployees();
    }

    public Employee findEmployeeById(String id) {
        return service.findEmployeeById(id);
    }

    public void addEmployee(Employee employee) {
        service.addEmployee(employee);
    }

    public void updateEmployee(Employee employee) {
        service.updateEmployee(employee);
    }

    public void deleteEmployee(String employeeNumber) {
        service.deleteEmployee(employeeNumber);
    }
}