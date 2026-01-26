package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.BaseCsvService;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple CSV-Based Employee Data Access Implementation
 * Student-level approach - straightforward and easy to understand
 */
public class EmployeeDaoImpl extends BaseCsvService implements IEmployeeDao {

    private static final String CSV_FILE = "employees.csv";
    
    // Temporary list used by handleRecord()
    private List<Employee> employeeList;

    @Override
    public List<Employee> getAllEmployees() {
        // Initialize empty list
        employeeList = new ArrayList<>();

        try (BufferedReader reader = getReader(CSV_FILE)) {
            String line;
            boolean isHeader = true;

            // Read line by line
            while ((line = reader.readLine()) != null) {
                // Skip header
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                // Parse the line
                String[] data = parseLine(line);
                
                // Process the record
                handleRecord(data);
            }

        } catch (Exception e) {
            System.err.println("Error reading CSV: " + e.getMessage());
        }

        return employeeList;
    }

    @Override
    protected void handleRecord(String[] data) {
        // Check if we have enough columns
        if (data.length < 5) {
            return;
        }

        try {
            // Create new employee
            Employee emp = new Employee();
            
            // Set all fields from CSV columns (0-18)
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
            emp.setSupervisor(data[12].trim());
            
            // Parse money fields
            emp.setBasicSalary(new BigDecimal(data[13]));
            emp.setRiceSubsidy(new BigDecimal(data[14]));
            emp.setPhoneAllowance(new BigDecimal(data[15]));
            emp.setClothingAllowance(new BigDecimal(data[16]));
            emp.setGrossSemiMonthly(new BigDecimal(data[17]));
            emp.setHourlyRate(new BigDecimal(data[18]));
            
            // Add to list
            employeeList.add(emp);
            
        } catch (Exception e) {
            System.err.println("Error processing row: " + e.getMessage());
        }
    }

    @Override
    public Employee findById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        
        List<Employee> employees = getAllEmployees();
        for (Employee emp : employees) {
            if (emp.getEmployeeNumber().equals(id)) {
                return emp;
            }
        }
        return null;
    }

    @Override
    public void addEmployee(Employee emp) {
        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        // Check if already exists
        if (findById(emp.getEmployeeNumber()) != null) {
            throw new IllegalArgumentException("Employee already exists");
        }
        
        // Append to file
        try {
            File file = getFile();
            FileWriter fw = new FileWriter(file, true);
            PrintWriter writer = new PrintWriter(fw);
            
            writer.println(toCSVLine(emp));
            
            writer.close();
            fw.close();
        } catch (Exception e) {
            throw new RuntimeException("Error adding employee: " + e.getMessage());
        }
    }

    @Override
    public void updateEmployee(Employee emp) {
        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        List<Employee> employees = getAllEmployees();
        boolean found = false;
        
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(emp.getEmployeeNumber())) {
                employees.set(i, emp);
                found = true;
                break;
            }
        }
        
        if (!found) {
            throw new IllegalArgumentException("Employee not found");
        }
        
        writeAllEmployees(employees);
    }

    @Override
    public void deleteEmployee(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty");
        }
        
        List<Employee> employees = getAllEmployees();
        employees.removeIf(emp -> emp.getEmployeeNumber().equals(id));
        
        writeAllEmployees(employees);
    }

    // Helper: Convert Employee to CSV line
    private String toCSVLine(Employee emp) {
        return emp.getEmployeeNumber() + "," +
               emp.getLastName() + "," +
               emp.getFirstName() + "," +
               emp.getBirthday() + "," +
               quote(emp.getAddress()) + "," +
               emp.getPhoneNumber() + "," +
               emp.getSssNumber() + "," +
               emp.getPhilhealthNumber() + "," +
               emp.getTinNumber() + "," +
               emp.getPagibigNumber() + "," +
               emp.getStatus() + "," +
               emp.getPosition() + "," +
               quote(emp.getSupervisor()) + "," +
               emp.getBasicSalary() + "," +
               emp.getRiceSubsidy() + "," +
               emp.getPhoneAllowance() + "," +
               emp.getClothingAllowance() + "," +
               emp.getGrossSemiMonthly() + "," +
               emp.getHourlyRate();
    }
    
    // Helper: Add quotes if field contains comma
    private String quote(String value) {
        if (value != null && value.contains(",")) {
            return "\"" + value + "\"";
        }
        return value;
    }

    // Helper: Write all employees to file
    private void writeAllEmployees(List<Employee> employees) {
        try {
            File file = getFile();
            FileWriter fw = new FileWriter(file);
            PrintWriter writer = new PrintWriter(fw);
            
            // Write header
            writer.println("Employee #,Last Name,First Name,Birthday,Address,Phone Number,SSS #,Philhealth #,TIN #,Pag-ibig #,Status,Position,Immediate Supervisor,Basic Salary,Rice Subsidy,Phone Allowance,Clothing Allowance,Gross Semi-monthly Rate,Hourly Rate");
            
            // Write all employees
            for (Employee emp : employees) {
                writer.println(toCSVLine(emp));
            }
            
            writer.close();
            fw.close();
        } catch (Exception e) {
            throw new RuntimeException("Error writing file: " + e.getMessage());
        }
    }

    // Helper: Get the CSV file
    private File getFile() throws Exception {
        File file = new File("src/main/resources/" + CSV_FILE);
        if (file.exists()) {
            return file;
        }
        
        // Try classpath
        String path = getClass().getClassLoader().getResource(CSV_FILE).toURI().getPath();
        return new File(path);
    }
    
    // Override parseLine to handle quoted fields
    @Override
    protected String[] parseLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        
        return result.toArray(new String[0]);
    }
}
