package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.BaseCsvService;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.math.BigDecimal;
import java.net.URL;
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
     * Expected number of columns in the CSV file.
     * Used for validation to ensure data integrity.
     */
    private static final int EXPECTED_COLUMN_COUNT = 19;
    
    /**
     * CSV column indices for mapping to Employee fields.
     * This ensures maintainable and clear column mapping.
     */
    private static final int COL_EMPLOYEE_NUMBER = 0;
    private static final int COL_LAST_NAME = 1;
    private static final int COL_FIRST_NAME = 2;
    private static final int COL_BIRTHDAY = 3;
    private static final int COL_ADDRESS = 4;
    private static final int COL_PHONE_NUMBER = 5;
    private static final int COL_SSS_NUMBER = 6;
    private static final int COL_PHILHEALTH_NUMBER = 7;
    private static final int COL_TIN_NUMBER = 8;
    private static final int COL_PAGIBIG_NUMBER = 9;
    private static final int COL_STATUS = 10;
    private static final int COL_POSITION = 11;
    private static final int COL_SUPERVISOR = 12;
    private static final int COL_BASIC_SALARY = 13;
    private static final int COL_RICE_SUBSIDY = 14;
    private static final int COL_PHONE_ALLOWANCE = 15;
    private static final int COL_CLOTHING_ALLOWANCE = 16;
    private static final int COL_GROSS_SEMI_MONTHLY = 17;
    private static final int COL_HOURLY_RATE = 18;

    /**
     * REQUIRED METHOD
     * Loads all employees from CSV.
     * 
     * Implementation Notes:
     * - Uses Apache Commons CSV for proper parsing of quoted fields
     * - Handles addresses and names that contain commas
     * - Returns empty list on errors (never null)
     * - Skips malformed rows instead of failing completely
     */
    @Override
    public List<Employee> getAllEmployees() {

        // TODO 1: Create an empty List<Employee>
        // Never return null - this is a contract requirement from IEmployeeDao
        List<Employee> employees = new ArrayList<>();

        // TODO 2: Use getReader(CSV_FILE) from BaseCsvService
        // This removes the need for InputStream code and centralizes file access
        try (BufferedReader reader = getReader(CSV_FILE)) {

            // Use Apache Commons CSV for proper parsing
            // CSVFormat.DEFAULT handles quoted fields with commas correctly
            CSVParser csvParser = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()  // Automatically skips header row
                    .withIgnoreHeaderCase()     // Case-insensitive header matching
                    .withTrim()                 // Trim whitespace from values
                    .parse(reader);

            // TODO 3: Read CSV line by line
            // CSVParser handles this automatically with proper quote handling
            for (CSVRecord record : csvParser) {

                // TODO 6: Ignore malformed or empty rows
                // Check if record has minimum required columns
                if (record.size() < 5) {
                    System.err.println("Skipping malformed row: insufficient columns");
                    continue;
                }

                // TODO 7: Convert CSV row → Employee object
                // Required minimum fields:
                // - employeeNumber
                // - firstName
                // - lastName
                // - position
                // - status
                Employee employee = createEmployeeFromRecord(record);
                
                // TODO 8: Add Employee to list
                // Only add if employee was successfully created
                if (employee != null) {
                    employees.add(employee);
                }
            }

        } catch (Exception e) {
            // TODO 9: Handle exception gracefully
            // - Print error message with details
            // - Return successfully loaded records (partial success is acceptable)
            // - Never throw exception to caller (DAO layer absorbs errors)
            System.err.println("Error reading employees.csv: " + e.getMessage());
            e.printStackTrace();
            // Return whatever employees we managed to load (could be empty list)
        }

        return employees;
    }

    /**
     * ABSTRACT METHOD IMPLEMENTATION
     * Defines how ONE CSV ROW is interpreted.
     *
     * This satisfies BaseCsvService abstraction requirement.
     * 
     * Implementation Note:
     * This is a hook method for the Template Method pattern in BaseCsvService.
     * Since we're using Apache Commons CSV in getAllEmployees(), this method
     * serves as documentation of the abstraction contract but doesn't perform
     * actual work. The real parsing logic is in createEmployeeFromRecord().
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
         * - The actual implementation is in createEmployeeFromRecord() which is
         *   called from getAllEmployees().
         * - This method exists to satisfy the abstract contract from BaseCsvService.
         */
        
        // Hook method - actual implementation is in createEmployeeFromRecord()
        // This satisfies the BaseCsvService abstraction requirement
    }

    /**
     * Helper method to create an Employee object from a CSV record.
     * Maps all 19 CSV columns to Employee object fields.
     * 
     * Column Mapping (0-indexed):
     * 0  - Employee Number
     * 1  - Last Name
     * 2  - First Name
     * 3  - Birthday
     * 4  - Address (may contain commas, handled by CSV parser)
     * 5  - Phone Number
     * 6  - SSS Number
     * 7  - PhilHealth Number
     * 8  - TIN Number
     * 9  - Pag-IBIG Number
     * 10 - Status
     * 11 - Position
     * 12 - Immediate Supervisor (may contain commas, handled by CSV parser)
     * 13 - Basic Salary
     * 14 - Rice Subsidy
     * 15 - Phone Allowance
     * 16 - Clothing Allowance
     * 17 - Gross Semi-monthly Rate
     * 18 - Hourly Rate
     * 
     * @param record CSVRecord from Apache Commons CSV parser
     * @return Employee object or null if data is invalid
     */
    private Employee createEmployeeFromRecord(CSVRecord record) {
        try {
            // Validate minimum required columns (at least 5 for basic employee info)
            if (record.size() < 5) {
                return null;
            }

            // Create new Employee instance
            // Constructor initializes BigDecimal fields to ZERO (prevents NullPointerException)
            Employee employee = new Employee();
            
            // Set REQUIRED fields (columns 0-4)
            // These must be present for a valid employee record
            employee.setEmployeeNumber(getValueOrEmpty(record, COL_EMPLOYEE_NUMBER));
            employee.setLastName(getValueOrEmpty(record, COL_LAST_NAME));
            employee.setFirstName(getValueOrEmpty(record, COL_FIRST_NAME));
            employee.setBirthday(getValueOrEmpty(record, COL_BIRTHDAY));
            employee.setAddress(getValueOrEmpty(record, COL_ADDRESS));
            
            // Set OPTIONAL personal information fields
            // Use safe getter to avoid IndexOutOfBoundsException
            if (record.size() > COL_PHONE_NUMBER) {
                employee.setPhoneNumber(getValueOrEmpty(record, COL_PHONE_NUMBER));
            }
            
            // Set government ID fields
            // These are important but not critical for basic employee record
            if (record.size() > COL_SSS_NUMBER) {
                employee.setSssNumber(getValueOrEmpty(record, COL_SSS_NUMBER));
            }
            if (record.size() > COL_PHILHEALTH_NUMBER) {
                employee.setPhilhealthNumber(getValueOrEmpty(record, COL_PHILHEALTH_NUMBER));
            }
            if (record.size() > COL_TIN_NUMBER) {
                employee.setTinNumber(getValueOrEmpty(record, COL_TIN_NUMBER));
            }
            if (record.size() > COL_PAGIBIG_NUMBER) {
                employee.setPagibigNumber(getValueOrEmpty(record, COL_PAGIBIG_NUMBER));
            }
            
            // Set employment information fields
            if (record.size() > COL_STATUS) {
                employee.setStatus(getValueOrEmpty(record, COL_STATUS));
            }
            if (record.size() > COL_POSITION) {
                employee.setPosition(getValueOrEmpty(record, COL_POSITION));
            }
            if (record.size() > COL_SUPERVISOR) {
                employee.setSupervisor(getValueOrEmpty(record, COL_SUPERVISOR));
            }
            
            // Set monetary fields (BigDecimal type)
            // Use safe parser to handle NULL, empty, or invalid values
            if (record.size() > COL_BASIC_SALARY) {
                employee.setBasicSalary(parseBigDecimalSafe(record, COL_BASIC_SALARY));
            }
            if (record.size() > COL_RICE_SUBSIDY) {
                employee.setRiceSubsidy(parseBigDecimalSafe(record, COL_RICE_SUBSIDY));
            }
            if (record.size() > COL_PHONE_ALLOWANCE) {
                employee.setPhoneAllowance(parseBigDecimalSafe(record, COL_PHONE_ALLOWANCE));
            }
            if (record.size() > COL_CLOTHING_ALLOWANCE) {
                employee.setClothingAllowance(parseBigDecimalSafe(record, COL_CLOTHING_ALLOWANCE));
            }
            if (record.size() > COL_GROSS_SEMI_MONTHLY) {
                employee.setGrossSemiMonthly(parseBigDecimalSafe(record, COL_GROSS_SEMI_MONTHLY));
            }
            if (record.size() > COL_HOURLY_RATE) {
                employee.setHourlyRate(parseBigDecimalSafe(record, COL_HOURLY_RATE));
            }

            return employee;
            
        } catch (Exception e) {
            // Log error but don't fail - return null to skip this record
            System.err.println("Error parsing employee record: " + e.getMessage());
            return null;
        }
    }

    /**
     * Safely retrieves a value from CSVRecord by index.
     * Returns empty string if index is out of bounds or value is null.
     * 
     * @param record CSVRecord to read from
     * @param index column index
     * @return trimmed value or empty string
     */
    private String getValueOrEmpty(CSVRecord record, int index) {
        try {
            String value = record.get(index);
            // Handle NULL string (literal "NULL" in CSV)
            if (value == null || value.trim().equalsIgnoreCase("NULL")) {
                return "";
            }
            return value.trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Safely parses a BigDecimal from CSVRecord by index.
     * Returns BigDecimal.ZERO if parsing fails or value is null/empty.
     * 
     * @param record CSVRecord to read from
     * @param index column index
     * @return BigDecimal value or ZERO on error
     */
    private BigDecimal parseBigDecimalSafe(CSVRecord record, int index) {
        try {
            String value = getValueOrEmpty(record, index);
            if (value.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            // Invalid number format - return zero
            return BigDecimal.ZERO;
        }
    }

    /**
     * Finds a single employee by unique employee number.
     * 
     * Implementation:
     * - Validates input (null/empty check)
     * - Delegates to getAllEmployees() (reuses parsing logic)
     * - Linear search through employee list
     * - Returns null if not found (as per interface contract)
     * 
     * @param id unique employee number to search for
     * @return matching Employee object, or null if not found
     */
    @Override
    public Employee findById(String id) {
        /*
         * TODO:
         * - Validate id
         * - Loop through getAllEmployees()
         * - Return matching Employee or null
         */
        
        // Validate input - null or empty ID is invalid
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        
        // Normalize the search ID (trim whitespace)
        String searchId = id.trim();
        
        // Search through all employees
        // Note: This reuses getAllEmployees() to maintain consistency
        List<Employee> employees = getAllEmployees();
        for (Employee emp : employees) {
            if (emp.getEmployeeNumber().equals(searchId)) {
                return emp;  // Found matching employee
            }
        }
        
        // No matching employee found - return null as per contract
        return null;
    }

    /**
     * Adds a new employee to the CSV file.
     * 
     * Implementation:
     * - Validates employee object is not null
     * - Validates employee number is not null/empty
     * - Checks for duplicate employee number (must be unique)
     * - Appends new record to CSV file
     * - Properly quotes fields containing commas
     * 
     * @param emp fully populated Employee object with unique employeeNumber
     * @throws IllegalArgumentException if emp is null or employeeNumber exists
     * @throws RuntimeException if storage operation fails
     */
    @Override
    public void addEmployee(Employee emp) {
        /*
         * TODO
         * - Validate that employeeNumber is unique before adding.
         * - Append new record to CSV file.
         */
        
        // Validate input - employee cannot be null
        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        // Validate employee number exists and is not empty
        if (emp.getEmployeeNumber() == null || emp.getEmployeeNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee number cannot be null or empty");
        }
        
        // Check for duplicate employee number
        // This is a business rule: employee numbers must be unique
        if (findById(emp.getEmployeeNumber()) != null) {
            throw new IllegalArgumentException(
                "Employee with ID " + emp.getEmployeeNumber() + " already exists"
            );
        }
        
        // Append to CSV file
        try {
            // Get the file path - tries src/main/resources first for persistence
            File file = getCSVFileForWriting();
            
            // Open file in APPEND mode (true parameter)
            try (FileWriter fw = new FileWriter(file, true);
                 BufferedWriter bw = new BufferedWriter(fw)) {
                
                // Use Apache Commons CSV for proper formatting
                // This handles quoting of fields with commas automatically
                CSVPrinter csvPrinter = new CSVPrinter(bw, CSVFormat.DEFAULT);
                
                // Write employee data as CSV record
                csvPrinter.printRecord(
                    emp.getEmployeeNumber(),
                    emp.getLastName(),
                    emp.getFirstName(),
                    emp.getBirthday(),
                    emp.getAddress(),              // May contain commas - will be quoted
                    emp.getPhoneNumber(),
                    emp.getSssNumber(),
                    emp.getPhilhealthNumber(),
                    emp.getTinNumber(),
                    emp.getPagibigNumber(),
                    emp.getStatus(),
                    emp.getPosition(),
                    emp.getSupervisor(),           // May contain commas - will be quoted
                    safeBigDecimal(emp.getBasicSalary()),
                    safeBigDecimal(emp.getRiceSubsidy()),
                    safeBigDecimal(emp.getPhoneAllowance()),
                    safeBigDecimal(emp.getClothingAllowance()),
                    safeBigDecimal(emp.getGrossSemiMonthly()),
                    safeBigDecimal(emp.getHourlyRate())
                );
                
                csvPrinter.flush();
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to add employee to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing employee in the CSV file.
     * 
     * Implementation:
     * - Validates employee object is not null
     * - Validates employee exists (by employeeNumber)
     * - Loads all employees into memory
     * - Replaces matching employee record
     * - Rewrites entire CSV file with updated data
     * - Maintains CSV header row
     * 
     * @param emp Employee object with existing employeeNumber and updated fields
     * @throws IllegalArgumentException if emp is null or employeeNumber not found
     * @throws RuntimeException if storage update fails
     */
    @Override
    public void updateEmployee(Employee emp) {
        /*
         * TODO
         * - Find existing employee by employeeNumber.
         * - Replace the row with updated values.
         * - Rewrite the CSV to persist changes.
         */
        
        // Validate input - employee cannot be null
        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        // Validate employee number exists and is not empty
        if (emp.getEmployeeNumber() == null || emp.getEmployeeNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee number cannot be null or empty");
        }
        
        // Check if employee exists in the system
        // This is a precondition: can't update what doesn't exist
        if (findById(emp.getEmployeeNumber()) == null) {
            throw new IllegalArgumentException(
                "Employee with ID " + emp.getEmployeeNumber() + " not found"
            );
        }
        
        // Load all employees into temporary list for manipulation
        List<Employee> employees = getAllEmployees();
        boolean updated = false;
        
        // Find and replace the matching employee record
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(emp.getEmployeeNumber())) {
                employees.set(i, emp);  // Replace with updated employee
                updated = true;
                break;
            }
        }
        
        // Verify update was successful
        if (!updated) {
            throw new RuntimeException("Failed to update employee in list");
        }
        
        // Rewrite the entire CSV file with updated employee list
        // This maintains data integrity by ensuring all changes are persisted
        rewriteCSV(employees);
    }

    /**
     * Deletes an employee from the CSV file.
     * 
     * Implementation:
     * - Validates ID is not null/empty
     * - Loads all employees into memory
     * - Removes matching employee (idempotent - no error if not found)
     * - Rewrites entire CSV file without deleted employee
     * - Maintains CSV header row
     * 
     * @param id unique employee number to delete
     * @throws IllegalArgumentException if id is null or empty
     * @throws RuntimeException if storage deletion fails
     */
    @Override
    public void deleteEmployee(String id) {
        /*
         * TODO
         * - Find employee by employeeNumber.
         * - Remove the record from the CSV.
         * - Rewrite the CSV to persist changes.
         */
        
        // Validate input - ID cannot be null or empty
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be null or empty");
        }
        
        // Load all employees into temporary list
        List<Employee> employees = getAllEmployees();
        
        // Remove the matching employee
        // removeIf returns true if any element was removed
        // This operation is idempotent - no error if employee doesn't exist
        employees.removeIf(emp -> emp.getEmployeeNumber().equals(id.trim()));
        
        // Rewrite the CSV file without the deleted employee
        // Even if nothing was removed, we still rewrite (idempotent operation)
        rewriteCSV(employees);
    }

    /**
     * Rewrites the entire CSV file with the provided list of employees.
     * This is used by update and delete operations to persist changes.
     * 
     * Process:
     * 1. Get file path for writing
     * 2. Open file in OVERWRITE mode
     * 3. Write CSV header row
     * 4. Write all employee records with proper quoting
     * 5. Close file
     * 
     * @param employees list of employees to write to CSV
     * @throws RuntimeException if file operations fail
     */
    private void rewriteCSV(List<Employee> employees) {
        try {
            // Get the file path for writing
            File file = getCSVFileForWriting();
            
            // Open file in OVERWRITE mode (false parameter)
            try (FileWriter fw = new FileWriter(file, false);
                 BufferedWriter bw = new BufferedWriter(fw)) {
                
                // Use Apache Commons CSV for proper formatting
                CSVPrinter csvPrinter = new CSVPrinter(bw, CSVFormat.DEFAULT);
                
                // Write CSV header row
                // Must match the exact column names from original CSV
                csvPrinter.printRecord(
                    "Employee #",
                    "Last Name",
                    "First Name",
                    "Birthday",
                    "Address",
                    "Phone Number",
                    "SSS #",
                    "Philhealth #",
                    "TIN #",
                    "Pag-ibig #",
                    "Status",
                    "Position",
                    "Immediate Supervisor",
                    "Basic Salary",
                    "Rice Subsidy",
                    "Phone Allowance",
                    "Clothing Allowance",
                    "Gross Semi-monthly Rate",
                    "Hourly Rate"
                );
                
                // Write all employee records
                for (Employee emp : employees) {
                    csvPrinter.printRecord(
                        emp.getEmployeeNumber(),
                        emp.getLastName(),
                        emp.getFirstName(),
                        emp.getBirthday(),
                        emp.getAddress(),
                        emp.getPhoneNumber(),
                        emp.getSssNumber(),
                        emp.getPhilhealthNumber(),
                        emp.getTinNumber(),
                        emp.getPagibigNumber(),
                        emp.getStatus(),
                        emp.getPosition(),
                        emp.getSupervisor(),
                        safeBigDecimal(emp.getBasicSalary()),
                        safeBigDecimal(emp.getRiceSubsidy()),
                        safeBigDecimal(emp.getPhoneAllowance()),
                        safeBigDecimal(emp.getClothingAllowance()),
                        safeBigDecimal(emp.getGrossSemiMonthly()),
                        safeBigDecimal(emp.getHourlyRate())
                    );
                }
                
                csvPrinter.flush();
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to rewrite CSV file: " + e.getMessage(), e);
        }
    }

    /**
     * Gets the CSV file for write operations.
     * 
     * Strategy:
     * 1. First tries to write to src/main/resources (for persistence across builds)
     * 2. Falls back to classpath resource (target/classes) if needed
     * 3. Throws exception if file cannot be located
     * 
     * Note: Writing to src/main/resources ensures changes persist across
     * "./mvnw clean install" commands. Writing to target/classes would
     * lose changes on rebuild.
     * 
     * @return File object pointing to employees.csv
     * @throws Exception if file cannot be located
     */
    private File getCSVFileForWriting() throws Exception {
        // Try to write to src/main/resources for persistence
        File resourceFile = new File("src/main/resources/" + CSV_FILE);
        
        if (resourceFile.exists()) {
            // Found in src/main/resources - ideal for development
            return resourceFile;
        }
        
        // Fallback: try classpath resource (target/classes)
        URL resource = getClass().getClassLoader().getResource(CSV_FILE);
        if (resource != null) {
            resourceFile = new File(resource.toURI());
            if (resourceFile.exists()) {
                return resourceFile;
            }
        }
        
        // File not found in either location
        throw new FileNotFoundException(
            "Could not locate " + CSV_FILE + " for writing. " +
            "Tried: src/main/resources/ and classpath"
        );
    }

    /**
     * Safely converts a BigDecimal to string for CSV output.
     * 
     * @param value BigDecimal value (may be null)
     * @return "0" if null, plain string representation otherwise
     */
    private String safeBigDecimal(BigDecimal value) {
        return value == null ? "0" : value.toPlainString();
    }
}
