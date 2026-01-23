package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.BaseCsvService;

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
     * Temporary list to collect Employee objects during CSV reading.
     * This is used by handleRecord() to build the employee list.
     */
    private List<Employee> tempEmployeeList;

    /**
     * REQUIRED METHOD
     * Loads all employees from CSV.
     * 
     * Implementation:
     * - Uses getReader() from BaseCsvService
     * - Uses parseLine() for proper CSV parsing (handles quoted fields)
     * - Delegates row processing to handleRecord() abstract method
     * - Returns empty list on errors (never null)
     */
    @Override
    public List<Employee> getAllEmployees() {

        // TODO 1: Create an empty List<Employee>
        // Never return null - this is a contract requirement from IEmployeeDao
        List<Employee> employees = new ArrayList<>();
        
        // Initialize temporary list for handleRecord() to use
        tempEmployeeList = new ArrayList<>();

        // TODO 2: Use getReader(CSV_FILE) from BaseCsvService
        // This removes the need for InputStream code and centralizes file access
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
                // Use parseLine(line) from BaseCsvService - it handles quoted fields
                String[] data = parseLine(line);

                // TODO 6: Ignore malformed or empty rows
                if (data.length < 5) {
                    System.err.println("Skipping malformed row: insufficient columns");
                    continue;
                }

                // TODO 7 & 8: Convert CSV row → Employee object and add to list
                // This is now delegated to handleRecord() abstract method
                handleRecord(data);
            }
            
            // Copy from temp list to return list
            employees.addAll(tempEmployeeList);

        } catch (Exception e) {
            // TODO 9: Handle exception gracefully
            // - Print error message with details
            // - Return successfully loaded records (partial success is acceptable)
            System.err.println("Error reading employees.csv: " + e.getMessage());
            e.printStackTrace();
            // Return whatever employees we managed to load
        } finally {
            // Clean up temporary list
            tempEmployeeList = null;
        }

        return employees;
    }

    /**
     * ABSTRACT METHOD IMPLEMENTATION
     * Defines how ONE CSV ROW is interpreted and converted to an Employee object.
     *
     * This satisfies the BaseCsvService abstraction requirement and follows
     * the Template Method pattern.
     * 
     * @param data parsed CSV row (array of strings)
     */
    @Override
    protected void handleRecord(String[] data) {
        /*
         * GOAL:
         * Define how a CSV row maps to an Employee object
         *
         * STEPS:
         * 1. Validate column count
         * 2. Extract fields safely
         * 3. Populate Employee using setters
         * 4. Add to temporary employee list
         */
        
        try {
            // Step 1: Validate minimum required columns
            if (data.length < 5) {
                return; // Skip invalid rows
            }

            // Step 2 & 3: Create Employee and populate fields
            Employee employee = createEmployeeFromData(data);
            
            // Step 4: Add to list if valid
            if (employee != null && tempEmployeeList != null) {
                tempEmployeeList.add(employee);
            }
            
        } catch (Exception e) {
            // Log error but continue processing other records
            System.err.println("Error in handleRecord: " + e.getMessage());
        }
    }

    /**
     * Helper method to create an Employee object from CSV data array.
     * Maps all 19 CSV columns to Employee object fields.
     * 
     * Column Mapping (0-indexed):
     * 0  - Employee Number
     * 1  - Last Name
     * 2  - First Name
     * 3  - Birthday
     * 4  - Address (may contain commas if quoted)
     * 5  - Phone Number
     * 6  - SSS Number
     * 7  - PhilHealth Number
     * 8  - TIN Number
     * 9  - Pag-IBIG Number
     * 10 - Status
     * 11 - Position
     * 12 - Immediate Supervisor (may contain commas if quoted)
     * 13 - Basic Salary
     * 14 - Rice Subsidy
     * 15 - Phone Allowance
     * 16 - Clothing Allowance
     * 17 - Gross Semi-monthly Rate
     * 18 - Hourly Rate
     * 
     * @param data CSV row data
     * @return Employee object or null if data is invalid
     */
    private Employee createEmployeeFromData(String[] data) {
        try {
            // Validate minimum required columns
            if (data.length < 5) {
                return null;
            }

            // Create new Employee instance
            Employee employee = new Employee();
            
            // Set required fields (columns 0-4)
            employee.setEmployeeNumber(safeGetString(data, 0));
            employee.setLastName(safeGetString(data, 1));
            employee.setFirstName(safeGetString(data, 2));
            employee.setBirthday(safeGetString(data, 3));
            employee.setAddress(safeGetString(data, 4));
            
            // Set optional personal information
            if (data.length > 5) employee.setPhoneNumber(safeGetString(data, 5));
            
            // Set government ID fields
            if (data.length > 6) employee.setSssNumber(safeGetString(data, 6));
            if (data.length > 7) employee.setPhilhealthNumber(safeGetString(data, 7));
            if (data.length > 8) employee.setTinNumber(safeGetString(data, 8));
            if (data.length > 9) employee.setPagibigNumber(safeGetString(data, 9));
            
            // Set employment information
            if (data.length > 10) employee.setStatus(safeGetString(data, 10));
            if (data.length > 11) employee.setPosition(safeGetString(data, 11));
            if (data.length > 12) employee.setSupervisor(safeGetString(data, 12));
            
            // Set monetary fields (BigDecimal)
            if (data.length > 13) employee.setBasicSalary(parseBigDecimalSafe(data, 13));
            if (data.length > 14) employee.setRiceSubsidy(parseBigDecimalSafe(data, 14));
            if (data.length > 15) employee.setPhoneAllowance(parseBigDecimalSafe(data, 15));
            if (data.length > 16) employee.setClothingAllowance(parseBigDecimalSafe(data, 16));
            if (data.length > 17) employee.setGrossSemiMonthly(parseBigDecimalSafe(data, 17));
            if (data.length > 18) employee.setHourlyRate(parseBigDecimalSafe(data, 18));

            return employee;
            
        } catch (Exception e) {
            System.err.println("Error creating employee from data: " + e.getMessage());
            return null;
        }
    }

    /**
     * Safely retrieves a string value from data array by index.
     * Returns empty string if index is out of bounds or value is null.
     * Handles "NULL" literal strings from CSV.
     * 
     * @param data array of strings
     * @param index column index
     * @return trimmed value or empty string
     */
    private String safeGetString(String[] data, int index) {
        try {
            if (index >= data.length) {
                return "";
            }
            String value = data[index];
            if (value == null || value.trim().equalsIgnoreCase("NULL")) {
                return "";
            }
            return value.trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Safely parses a BigDecimal from data array by index.
     * Returns BigDecimal.ZERO if parsing fails or value is null/empty.
     * 
     * @param data array of strings
     * @param index column index
     * @return BigDecimal value or ZERO on error
     */
    private BigDecimal parseBigDecimalSafe(String[] data, int index) {
        try {
            String value = safeGetString(data, index);
            if (value.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Finds a single employee by unique employee number.
     * 
     * @param id unique employee number to search for
     * @return matching Employee object, or null if not found
     */
    @Override
    public Employee findById(String id) {
        // Validate input
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        
        String searchId = id.trim();
        
        // Search through all employees
        List<Employee> employees = getAllEmployees();
        for (Employee emp : employees) {
            if (emp.getEmployeeNumber().equals(searchId)) {
                return emp;
            }
        }
        
        return null;
    }

    /**
     * Adds a new employee to the CSV file.
     * 
     * @param emp fully populated Employee object with unique employeeNumber
     * @throws IllegalArgumentException if emp is null or employeeNumber exists
     * @throws RuntimeException if storage operation fails
     */
    @Override
    public void addEmployee(Employee emp) {
        // Validate input
        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        if (emp.getEmployeeNumber() == null || emp.getEmployeeNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee number cannot be null or empty");
        }
        
        // Check for duplicate
        if (findById(emp.getEmployeeNumber()) != null) {
            throw new IllegalArgumentException(
                "Employee with ID " + emp.getEmployeeNumber() + " already exists"
            );
        }
        
        // Append to CSV file
        try {
            File file = getCSVFileForWriting();
            
            try (FileWriter fw = new FileWriter(file, true);
                 BufferedWriter bw = new BufferedWriter(fw);
                 PrintWriter writer = new PrintWriter(bw)) {
                
                writer.println(employeeToCSVLine(emp));
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to add employee: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing employee in the CSV file.
     * 
     * @param emp Employee object with existing employeeNumber and updated fields
     * @throws IllegalArgumentException if emp is null or employeeNumber not found
     * @throws RuntimeException if storage update fails
     */
    @Override
    public void updateEmployee(Employee emp) {
        // Validate input
        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        if (emp.getEmployeeNumber() == null || emp.getEmployeeNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee number cannot be null or empty");
        }
        
        // Check if employee exists
        if (findById(emp.getEmployeeNumber()) == null) {
            throw new IllegalArgumentException(
                "Employee with ID " + emp.getEmployeeNumber() + " not found"
            );
        }
        
        // Load all employees and update the matching one
        List<Employee> employees = getAllEmployees();
        boolean updated = false;
        
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(emp.getEmployeeNumber())) {
                employees.set(i, emp);
                updated = true;
                break;
            }
        }
        
        if (!updated) {
            throw new RuntimeException("Failed to update employee");
        }
        
        // Rewrite CSV file
        rewriteCSV(employees);
    }

    /**
     * Deletes an employee from the CSV file.
     * 
     * @param id unique employee number to delete
     * @throws IllegalArgumentException if id is null or empty
     * @throws RuntimeException if storage deletion fails
     */
    @Override
    public void deleteEmployee(String id) {
        // Validate input
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be null or empty");
        }
        
        // Load all employees and remove the matching one
        List<Employee> employees = getAllEmployees();
        employees.removeIf(emp -> emp.getEmployeeNumber().equals(id.trim()));
        
        // Rewrite CSV file
        rewriteCSV(employees);
    }

    /**
     * Rewrites the entire CSV file with the provided list of employees.
     * Maintains the CSV header row.
     * 
     * @param employees list of employees to write
     * @throws RuntimeException if file operations fail
     */
    private void rewriteCSV(List<Employee> employees) {
        try {
            File file = getCSVFileForWriting();
            
            try (FileWriter fw = new FileWriter(file, false);
                 BufferedWriter bw = new BufferedWriter(fw);
                 PrintWriter writer = new PrintWriter(bw)) {
                
                // Write header
                writer.println("Employee #,Last Name,First Name,Birthday,Address,Phone Number,SSS #,Philhealth #,TIN #,Pag-ibig #,Status,Position,Immediate Supervisor,Basic Salary,Rice Subsidy,Phone Allowance,Clothing Allowance,Gross Semi-monthly Rate,Hourly Rate");
                
                // Write all employee records
                for (Employee emp : employees) {
                    writer.println(employeeToCSVLine(emp));
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to rewrite CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Converts an Employee object to a CSV line string.
     * Handles fields with commas by wrapping them in quotes.
     * 
     * @param emp Employee object to convert
     * @return CSV-formatted string
     */
    private String employeeToCSVLine(Employee emp) {
        StringBuilder sb = new StringBuilder();
        
        // Helper method to wrap fields with commas in quotes
        appendCSVField(sb, emp.getEmployeeNumber());
        appendCSVField(sb, emp.getLastName());
        appendCSVField(sb, emp.getFirstName());
        appendCSVField(sb, emp.getBirthday());
        appendCSVField(sb, emp.getAddress()); // May contain commas
        appendCSVField(sb, emp.getPhoneNumber());
        appendCSVField(sb, emp.getSssNumber());
        appendCSVField(sb, emp.getPhilhealthNumber());
        appendCSVField(sb, emp.getTinNumber());
        appendCSVField(sb, emp.getPagibigNumber());
        appendCSVField(sb, emp.getStatus());
        appendCSVField(sb, emp.getPosition());
        appendCSVField(sb, emp.getSupervisor()); // May contain commas
        appendCSVField(sb, safeBigDecimal(emp.getBasicSalary()));
        appendCSVField(sb, safeBigDecimal(emp.getRiceSubsidy()));
        appendCSVField(sb, safeBigDecimal(emp.getPhoneAllowance()));
        appendCSVField(sb, safeBigDecimal(emp.getClothingAllowance()));
        appendCSVField(sb, safeBigDecimal(emp.getGrossSemiMonthly()));
        appendCSVField(sb, safeBigDecimal(emp.getHourlyRate()));
        
        // Remove trailing comma
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
            sb.setLength(sb.length() - 1);
        }
        
        return sb.toString();
    }

    /**
     * Appends a CSV field to StringBuilder, quoting if necessary.
     * Fields containing commas or quotes are wrapped in quotes.
     * 
     * @param sb StringBuilder to append to
     * @param value field value
     */
    private void appendCSVField(StringBuilder sb, String value) {
        if (value == null) {
            value = "";
        }
        
        // Quote if contains comma or quote
        if (value.contains(",") || value.contains("\"")) {
            sb.append("\"").append(value.replace("\"", "\"\"")).append("\"");
        } else {
            sb.append(value);
        }
        sb.append(",");
    }

    /**
     * Gets the CSV file for write operations.
     * Tries src/main/resources first for persistence across builds.
     * 
     * @return File object pointing to employees.csv
     * @throws Exception if file cannot be located
     */
    private File getCSVFileForWriting() throws Exception {
        // Try src/main/resources first
        File resourceFile = new File("src/main/resources/" + CSV_FILE);
        
        if (resourceFile.exists()) {
            return resourceFile;
        }
        
        // Fallback to classpath
        URL resource = getClass().getClassLoader().getResource(CSV_FILE);
        if (resource != null) {
            resourceFile = new File(resource.toURI());
            if (resourceFile.exists()) {
                return resourceFile;
            }
        }
        
        throw new FileNotFoundException("Could not locate " + CSV_FILE + " for writing");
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
    
    /**
     * Override parseLine() to handle quoted fields with commas.
     * This ensures addresses and names with commas are parsed correctly.
     * 
     * @param line raw CSV line
     * @return parsed columns
     */
    @Override
    protected String[] parseLine(String line) {
        // Simple CSV parser that handles quoted fields
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        
        // Add last field
        result.add(current.toString());
        
        return result.toArray(new String[0]);
    }
}
