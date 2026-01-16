package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * ASSIGNED TASK: CSV-Based Employee Data Access
 *
 * Purpose:
 * - Implements IEmployeeDao
 * - Reads employee data from CSV (employees.csv)
 * - Converts CSV rows to Employee objects
 *
 * Team Member Instructions:
 * 1. Implement the CRUD methods declared in IEmployeeDao.
 * 2. Read CSV using BufferedReader or Apache Commons CSV (hint: dependency is included).
 * 3. Return Employee objects, never raw strings.
 *
 * Allowed Calls:
 * - Employee constructors/getters/setters
 * - File I/O for employees.csv only
 * - CSV parsing library (commons-csv)
 *
 * Forbidden Calls:
 * - UI classes
 * - Payroll calculations
 * - Authentication logic
 * 
 * IMPORTANT:
 * - Do NOT perform payroll calculations
 * - Do NOT filter by role
 * - DAO returns RAW data only
 */
public class EmployeeDaoImpl implements IEmployeeDao {

    private static final String CSV_FILE = "employees.csv";

    @Override
    public List<Employee> getAllEmployees() {

        // TODO 1: Create empty employee list (never return null)

        // TODO 2: Load CSV using getResourceAsStream
        // Hint: CSV is inside src/main/resources

        // TODO 3: Read file line by line
        // - Skip header row
        // - Handle empty lines safely

        // TODO 4: Parse CSV columns
        // Hint:
        // - Some fields may contain commas inside quotes
        // - Be careful with index positions

        // TODO 5: Map CSV data → Employee object
        // Required minimum fields:
        // - employeeNumber
        // - firstName
        // - lastName
        // - position
        // - status

        // TODO 6: Add Employee to list

        // TODO 7: Handle exceptions gracefully
        // - Print stack trace
        // - Return what was successfully loaded

        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public Employee findById(String id) {

        // TODO:
        // - Validate id
        // - Search employee list
        // - Return matching Employee or null

        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void addEmployee(Employee emp) {
        // OPTIONAL / ADVANCED
        // - Validate unique employeeNumber
        // - Append to CSV
    }

    @Override
    public void updateEmployee(Employee emp) {
        // OPTIONAL / ADVANCED
        // - Replace existing record in CSV
    }

    @Override
    public void deleteEmployee(String id) {
        // OPTIONAL / ADVANCED
        // - Remove employee row from CSV
    }
}
