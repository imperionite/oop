package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import java.util.List;

/**
 * Data Access Object (DAO) interface for Employee CRUD operations.
 * Defines the contract for persistent storage and retrieval of Employee data.
 * Implementations handle CSV, database, or other storage backends
 * transparently.
 * 
 * This interface enables Dependency Inversion in the View layer (MainFrame,
 * LoginFrame).
 * MainFrame depends on this abstraction, not concrete CSV or database
 * implementations.
 * 
 * Expected usage by MainFrame:
 * - getAllEmployees() populates JTable display
 * - findById() loads EmployeeDetailFrame
 * - addEmployee(), updateEmployee(), deleteEmployee() handle CRUD operations
 */
public interface IEmployeeDao {

    /**
     * Retrieves all employees from persistent storage for table display.
     * Called by MainFrame to populate JTable with employee roster.
     * 
     * Expected behavior:
     * - Returns complete list for HR/PAYROLL roles (all columns)
     * - Never returns null (empty list on no data or errors)
     * - Filters applied in View layer, not DAO
     * 
     * @return List of all Employee objects, never null (empty list if no data)
     */
    List<Employee> getAllEmployees();

    /**
     * Finds single employee by unique employee number.
     * Used by EmployeeDetailFrame to load selected employee for view/edit.
     * 
     * Expected behavior:
     * - Exact match on employeeNumber field
     * - Returns null if no employee found with given ID
     * - Single responsibility: ID lookup only
     * 
     * @param id unique employee number (emp001, emp002, etc.)
     * @return matching Employee object, or null if not found
     */
    Employee findById(String id);

    /**
     * Creates new employee record in persistent storage.
     * Called by MainFrame after EmployeeFormDialog confirms new registration.
     * 
     * Expected behavior:
     * - Validates employeeNumber is unique before persisting
     * - Throws exception if duplicate ID detected
     * - Persists ALL Employee fields (salary, allowances, government IDs)
     * 
     * @param emp fully populated Employee object with unique employeeNumber
     * @throws IllegalArgumentException if emp is null or employeeNumber exists
     * @throws RuntimeException         if storage operation fails (disk full, etc.)
     */
    void addEmployee(Employee emp);

    /**
     * Updates existing employee record with new data.
     * Called by MainFrame after EmployeeFormDialog confirms modifications.
     * 
     * Expected behavior:
     * - Matches by employeeNumber (ID never changes)
     * - Replaces ALL fields with updated values
     * - employeeNumber field must remain unchanged
     * 
     * @param emp Employee object with existing employeeNumber and updated fields
     * @throws IllegalArgumentException if emp is null or employeeNumber not found
     * @throws RuntimeException         if storage update fails
     */
    void updateEmployee(Employee emp);

    /**
     * Permanently removes employee record by unique ID.
     * Called by MainFrame after HR confirmation dialog.
     * 
     * Expected behavior:
     * - Hard delete from persistent storage
     * - No undo functionality at DAO level
     * - Success even if employee ID doesn't exist (idempotent)
     * 
     * @param id unique employee number to delete
     * @throws IllegalArgumentException if id is null or empty
     * @throws RuntimeException         if storage deletion fails
     */
    void deleteEmployee(String id);
}
