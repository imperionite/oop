package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.RegularEmployee;
import com.motorph.oop.service.BaseCsvService;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

/**
 * Concrete DAO implementation that stores Employee data in a CSV file.
 * 
 * Responsibilities:
 * - Read employee records from CSV
 * - Convert CSV rows into Employee objects
 * - Perform CRUD operations
 * - Persist changes back to the CSV file
 */
public class EmployeeDaoImpl extends BaseCsvService implements IEmployeeDao {

    /**
     * Name of the CSV file used as the data source.
     */
    private static final String CSV_FILE = "employees.csv";
    
    /**
     * CSV headers from the actual file.
     */
    private static final String[] CSV_HEADERS = {
        "Employee #", "Last Name", "First Name", "Birthday", "Address", 
        "Phone Number", "SSS #", "Philhealth #", "TIN #", "Pag-ibig #", 
        "Status", "Position", "Immediate Supervisor", "Basic Salary", 
        "Rice Subsidy", "Phone Allowance", "Clothing Allowance", 
        "Gross Semi-monthly Rate", "Hourly Rate"
    };

    /**
     * Temporary buffer for collecting parsed employees.
     */
    private List<Employee> employeeBuffer;

    /**
     * Cache for employee data to minimize file reads.
     */
    private List<Employee> employeesCache = null;

    /**
     * Retrieves all employee records from the CSV file.
     * 
     * @return List of all Employee objects
     */
    @Override
    public List<Employee> getAllEmployees() {
        if (employeesCache != null) {
            return new ArrayList<>(employeesCache);
        }

        employeeBuffer = new ArrayList<>();

        try {
            BufferedReader reader = getReader(CSV_FILE);
            
            CSVParser parser = CSVFormat.RFC4180
                .withHeader(CSV_HEADERS)
                .withFirstRecordAsHeader()
                .withTrim()
                .withIgnoreHeaderCase()
                .parse(reader);

            for (CSVRecord record : parser) {
                String[] data = new String[CSV_HEADERS.length];
                for (int i = 0; i < CSV_HEADERS.length; i++) {
                    data[i] = record.get(CSV_HEADERS[i]);
                }
                handleRecord(data);
            }

            parser.close();
            
            employeesCache = new ArrayList<>(employeeBuffer);
            return new ArrayList<>(employeeBuffer);

        } catch (Exception e) {
            System.err.println("Error loading employees: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Finds an employee by their employee number.
     * 
     * @param id Employee number to search for
     * @return Employee object if found, null otherwise
     */
    @Override
    public Employee findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        String searchId = id.trim();
        List<Employee> employees = getAllEmployees();
        
        for (Employee emp : employees) {
            if (emp.getEmployeeNumber().equals(searchId)) {
                return emp;
            }
        }
        
        return null;
    }

    /**
     * Adds a new employee to the system.
     * 
     * @param emp Employee object to add
     * @throws IllegalArgumentException if employee number already exists
     */
    @Override
    public void addEmployee(Employee emp) {
        if (findById(emp.getEmployeeNumber()) != null) {
            throw new IllegalArgumentException(
                "Employee with number " + emp.getEmployeeNumber() + " already exists"
            );
        }

        List<Employee> employees = getAllEmployees();
        employees.add(emp);
        saveAll(employees);
        
        employeesCache = null;
    }

    /**
     * Updates an existing employee's information.
     * 
     * @param emp Updated Employee object
     * @throws IllegalArgumentException if employee not found
     */
    @Override
    public void updateEmployee(Employee emp) {
        List<Employee> employees = getAllEmployees();
        String targetId = emp.getEmployeeNumber();
        boolean found = false;

        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(targetId)) {
                employees.set(i, emp);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Employee not found: " + targetId);
        }

        saveAll(employees);
        employeesCache = null;
    }

    /**
     * Removes an employee from the system.
     * 
     * @param id Employee number to delete
     */
    @Override
    public void deleteEmployee(String id) {
        Employee toDelete = findById(id);
        if (toDelete == null) {
            return;
        }

        List<Employee> employees = getAllEmployees();
        employees.removeIf(emp -> emp.getEmployeeNumber().equals(id));
        
        saveAll(employees);
        employeesCache = null;
    }

    /**
     * Validates whether a supervisor ID exists in the system.
     * 
     * @param supervisorId Employee number to validate
     * @return true if supervisor exists, false otherwise
     */
    @Override
    public boolean isValidSupervisor(String supervisorId) {
        if (supervisorId == null || supervisorId.trim().isEmpty()) {
            return false;
        }
        
        if (supervisorId.equalsIgnoreCase("NULL")) {
            return true;
        }
        
        return findById(supervisorId) != null;
    }

    /**
     * Returns a list of employee names eligible to be supervisors.
     * 
     * @return List of supervisor full names
     */
    @Override
    public List<String> getSupervisorNames() {
        List<String> supervisorNames = new ArrayList<>();
        List<Employee> employees = getAllEmployees();

        for (Employee emp : employees) {
            String supervisor = emp.getSupervisor();
            if (supervisor != null && !supervisor.equalsIgnoreCase("NULL")) {
                if (!supervisorNames.contains(supervisor)) {
                    supervisorNames.add(supervisor);
                }
            }
        }
        
        return supervisorNames;
    }

    /**
     * Persists all employees to the CSV file.
     * 
     * @param employees List of employees to save
     */
    private void saveAll(List<Employee> employees) {
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            java.net.URL resourceUrl = classLoader.getResource(CSV_FILE);
            
            if (resourceUrl == null) {
                throw new FileNotFoundException("CSV file not found: " + CSV_FILE);
            }
            
            String filePath = resourceUrl.getPath();
            
            Writer writer = Files.newBufferedWriter(Paths.get(filePath));
            CSVPrinter printer = CSVFormat.RFC4180
                .withHeader(CSV_HEADERS)
                .print(writer);

            for (Employee emp : employees) {
                printer.printRecord(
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
                    emp.getBasicSalary(),
                    emp.getRiceSubsidy(),
                    emp.getPhoneAllowance(),
                    emp.getClothingAllowance(),
                    emp.getGrossSemiMonthly(),
                    emp.getHourlyRate()
                );
            }

            printer.flush();
            printer.close();

        } catch (Exception e) {
            System.err.println("Error saving employees: " + e.getMessage());
            throw new RuntimeException("Failed to save employee data", e);
        }
    }

    /**
     * Converts a CSV record into an Employee object.
     * 
     * @param data Array of CSV column values
     */
    @Override
    protected void handleRecord(String[] data) {
        if (data == null || data.length < CSV_HEADERS.length) {
            return;
        }

        try {
            RegularEmployee emp = new RegularEmployee();
            
            emp.setEmployeeNumber(data[0].trim());
            emp.setLastName(data[1].trim());
            emp.setFirstName(data[2].trim());
            emp.setBirthday(data[3].trim());
            emp.setAddress(data[4].trim());
            emp.setPhoneNumber(data[5].trim());
            emp.setSssNumber(data[6].trim());
            emp.setPhilhealthNumber(data[7].trim());
            emp.setTinNumber(data[8].trim());
            emp.setPagibigNumber(data[9].trim());
            emp.setStatus(data[10].trim());
            emp.setPosition(data[11].trim());
            
            String supervisor = data[12].trim();
            emp.setSupervisor(supervisor.equalsIgnoreCase("NULL") ? null : supervisor);
            
            emp.setBasicSalary(parseBigDecimal(data[13]));
            emp.setRiceSubsidy(parseBigDecimal(data[14]));
            emp.setPhoneAllowance(parseBigDecimal(data[15]));
            emp.setClothingAllowance(parseBigDecimal(data[16]));
            emp.setGrossSemiMonthly(parseBigDecimal(data[17]));
            emp.setHourlyRate(parseBigDecimal(data[18]));

            if (emp.getEmployeeNumber() != null && !emp.getEmployeeNumber().isEmpty()) {
                if (employeeBuffer == null) {
                    employeeBuffer = new ArrayList<>();
                }
                employeeBuffer.add(emp);
            }

        } catch (Exception e) {
            System.err.println("Skipping invalid record: " + e.getMessage());
        }
    }

    /**
     * Helper method to parse BigDecimal values from CSV strings.
     * 
     * @param value String value to parse
     * @return BigDecimal value, or BigDecimal.ZERO if invalid
     */
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        try {
            String cleanValue = value.trim().replaceAll("[^\\d.-]", "");
            if (cleanValue.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(cleanValue);
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format: " + value);
            return BigDecimal.ZERO;
        }
    }
}