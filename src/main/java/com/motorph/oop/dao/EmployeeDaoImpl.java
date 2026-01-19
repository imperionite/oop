package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.BaseCsvService;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;

/**
 * ASSIGNED TASK: CSV-Based Employee Data Access
 *
 * Purpose:
 * - Implements dual abstraction with BaseCsvService and IEmployeeDao
 * - Reads employee data from CSV (employees.csv)
 * - Converts CSV rows to Employee objects
 *
 * Instructions:
 * 1. Implement the CRUD methods declared in IEmployeeDao.
 * 2. Read CSV using BufferedReader or Apache Commons CSV (hint: dependency is
 * included).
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
 * - All file reading/writing should use getReader() or File I/O.
 * - Use a temporary List<Employee> to manipulate data before writing.
 * - Maintain the CSV header row when rewriting.
 * 
 * - Your primary task is to implement the TODO steps in this class only.
 * - You must NOT modify other layers (UI, Service, Model, or other DAOs).
 * - If you see a better solution than the step-by-step TODO, you are allowed
 * to implement it, but it must:
 * - Work correctly
 * - Maintain the interface/contract
 * - Stay within this class
 * - Focus on correctness first, then optimization or elegance.
 */

public class EmployeeDaoImpl extends BaseCsvService implements IEmployeeDao {

    private static final String CSV_FILE = "employees.csv";

    /**
     * REQUIRED METHOD
     * Loads all employees from CSV.
     */
    @Override
    public List<Employee> getAllEmployees() {

        // TODO 1: Create an empty List<Employee>
        // Never return null

        List<Employee> employees = new ArrayList<>();

        // TODO 2: Use getReader(CSV_FILE) from BaseCsvService
        // This removes the need for InputStream code

        try (BufferedReader reader = getReader(CSV_FILE)) {

            String line;
            boolean isHeader = true;

            // TODO 3: Read CSV line by line
            while ((line = reader.readLine()) != null) {

                // TODO 4: Skip header row
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                // TODO 5: Parse CSV line into columns
                // Use parseLine(line) instead of split(",")
                String[] data = parseLine(line);

                // TODO 6: Ignore malformed or empty rows
                if (data.length < 5)
                    continue;

                // TODO 7: Convert CSV row → Employee object
                // Required minimum fields:
                // - employeeNumber
                // - firstName
                // - lastName
                // - position
                // - status

                // TODO 8: Add Employee to list
            }

        } catch (Exception e) {
            // TODO 9: Handle exception gracefully
            // - Print error
            // - Return successfully loaded records
        }

        return employees;
    }

    /**
     * ABSTRACT METHOD IMPLEMENTATION
     * Defines how ONE CSV ROW is interpreted.
     *
     * This satisfies BaseCsvService abstraction.
     */
    @Override
    protected void handleRecord(String[] data) {
        /*
         * TODO
         *
         * GOAL:
         * Define how a CSV row maps to an Employee object
         *
         * STEPS:
         * 1. Validate column count
         * 2. Extract fields safely
         * 3. Populate Employee using setters
         *
         * NOTE:
         * - This method does NOT perform file reading.
         * - HINT: Use a temporary list inside handleRecord or pass in a List reference
         * to collect Employee objects for getAllEmployees().
         */
    }

    @Override
    public Employee findById(String id) {
        /*
         * TODO:
         * - Validate id
         * - Loop through getAllEmployees()
         * - Return matching Employee or null
         */
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void addEmployee(Employee emp) {
        /*
         * TODO
         * - Validate that employeeNumber is unique before adding.
         * - Append new record to CSV file.
         */
    }

    @Override
    public void updateEmployee(Employee emp) {
        /*
         * TODO
         * - Find existing employee by employeeNumber.
         * - Replace the row with updated values.
         * - Rewrite the CSV to persist changes.
         */
    }

    @Override
    public void deleteEmployee(String id) {
        /*
         * TODO
         * - Find employee by employeeNumber.
         * - Remove the record from the CSV.
         * - Rewrite the CSV to persist changes.
         */
    }
}