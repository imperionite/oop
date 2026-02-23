
package com.motorph.oop.controller;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;

import java.util.List;

public class PayrollController {
 private EmployeeDaoInterface employeeDao = new H2EmployeeDao(); 

    public PayrollController() {
        this.employeeDao = new H2EmployeeDao();
    }

    public List<Employee> getEmployeeList() {
        return employeeDao.getAllEmployees();
    }
}