package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import java.util.List;

public interface EmployeeDaoInterface {
    List<Employee> getAllEmployees();
    Employee findById(String id);
    void addEmployee(Employee emp);
    void updateEmployee(Employee emp);
    void deleteEmployee(String id);
}
