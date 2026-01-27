package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import java.util.List;

/**
 * Data Access contract for Employee entities.
 * Defines CRUD operations and supervisor-related validations.
 */
public interface IEmployeeDao {

    // Retrieves all employee records
    List<Employee> getAllEmployees();

    // Finds a single employee by employee number
    Employee findById(String id);

    // Adds a new employee record
    void addEmployee(Employee emp);

    // Updates an existing employee record
    void updateEmployee(Employee emp);

    // Removes an employee record by employee number
    void deleteEmployee(String id);

    /**
     * Validates whether the given supervisor ID exists.
     *
     * @param supervisorId employee number of the proposed supervisor
     * @return true if the supervisor exists
     */
    boolean isValidSupervisor(String supervisorId);

    // Returns a list of employee names eligible to be supervisors
    List<String> getSupervisorNames();
}
