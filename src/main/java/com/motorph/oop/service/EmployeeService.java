package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;

import java.util.List;

public class EmployeeService {

    private final EmployeeDaoInterface employeeDao;

    public EmployeeService() {
        this.employeeDao = new H2EmployeeDao();
    }

    public List<Employee> getAllEmployees() {
        return employeeDao.getAllEmployees();
    }

    public Employee findEmployeeById(String id) {
        return employeeDao.findById(id);
    }
}