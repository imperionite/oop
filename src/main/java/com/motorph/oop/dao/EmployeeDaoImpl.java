package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.RegularEmployee;
import com.motorph.oop.service.BaseCsvService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for managing Employee data using a CSV file as storage.
 * Handles CRUD operations and CSV parsing.
 */
public class EmployeeDaoImpl extends BaseCsvService implements IEmployeeDao {

    // CSV file name used as the data source
    private static final String CSV_FILE = "employees.csv";

    // Temporary buffer used while parsing CSV records
    private List<Employee> employeeBuffer;

    // Cache to avoid repeated file reads
    private List<Employee> employeesCache = null;

    @Override
    public List<Employee> getAllEmployees() {
        // Reset cache to ensure fresh data is always read
        employeesCache = null;
        employeeBuffer = new ArrayList<>();

        try (BufferedReader reader = getReader(CSV_FILE)) {
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build();

            CSVParser parser = format.parse(reader);

            // Process each CSV record and convert to Employee
            for (CSVRecord record : parser) {
                if (record.size() >= 19) {
                    String[] data = record.toList().toArray(new String[0]);
                    handleRecord(data);
                }
            }
        } catch (Exception ignored) {
            // Fallback to empty list if file read or parsing fails
            employeeBuffer = new ArrayList<>();
        }

        // Cache the loaded employees
        employeesCache = new ArrayList<>(employeeBuffer);
        return new ArrayList<>(employeesCache);
    }

    @Override
    public Employee findById(String id) {
        if (id == null || id.trim().isEmpty())
            return null;

        // Always reload data to ensure accuracy
        List<Employee> employees = getAllEmployees();
        return employees.stream()
                .filter(emp -> id.equals(emp.getEmployeeNumber()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void addEmployee(Employee emp) {
        // Prevent duplicate employee IDs
        if (findById(emp.getEmployeeNumber()) != null) {
            throw new IllegalArgumentException("Employee ID already exists");
        }

        List<Employee> employees = getAllEmployees();
        employees.add(emp);
        saveAll(employees);

        // Clear cache after data mutation
        employeesCache = null;
    }

    @Override
    public void updateEmployee(Employee employee) {
        List<Employee> employees = getAllEmployees();
        boolean found = false;

        // Replace existing employee record
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(employee.getEmployeeNumber())) {
                employees.set(i, employee);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Employee not found: " + employee.getEmployeeNumber());
        }

        saveAll(employees);
        employeesCache = null;
        System.out.println("Updated employee: " + employee.getEmployeeNumber());
    }

    @Override
    public void deleteEmployee(String id) {
        Employee emp = findById(id);
        if (emp == null)
            return;

        List<Employee> employees = getAllEmployees();
        employees.removeIf(e -> e.getEmployeeNumber().equals(id));
        saveAll(employees);

        // Invalidate cache after deletion
        employeesCache = null;
    }

    @Override
    public boolean isValidSupervisor(String supervisorId) {
        // Placeholder implementation
        return true;
    }

    /**
     * Writes all employees back to the CSV file.
     */
    private void saveAll(List<Employee> employees) {
        try (Writer writer = new StringWriter();
                CSVPrinter printer = new CSVPrinter(writer,
                        CSVFormat.DEFAULT.builder()
                                .setHeader(
                                        "Employee #", "Last Name", "First Name", "Birthday", "Address",
                                        "Phone Number", "SSS #", "Philhealth #", "TIN #", "Pag-ibig #",
                                        "Status", "Position", "Immediate Supervisor", "Basic Salary",
                                        "Rice Subsidy", "Phone Allowance", "Clothing Allowance",
                                        "Gross Semi-monthly Rate", "Hourly Rate")
                                .build())) {

            // Convert each Employee into a CSV record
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
                        emp.getHourlyRate());
            }

            String filePath = "src/main/resources/" + CSV_FILE;
            try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(filePath))) {
                fileWriter.write(writer.toString());
            }

            System.out.println("Saved " + employees.size() + " employees to " + filePath);
        } catch (Exception e) {
            System.err.println("Error saving employees: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public List<String> getSupervisorNames() {
        // Not yet implemented
        return new ArrayList<>();
    }

    /**
     * Converts raw CSV data into a RegularEmployee object.
     */
    @Override
    protected void handleRecord(String[] data) {
        if (data.length < 19) {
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
            emp.setSupervisor(data[12].trim());
            emp.setBasicSalary(new BigDecimal(data[13].trim()));
            emp.setRiceSubsidy(new BigDecimal(data[14].trim()));
            emp.setPhoneAllowance(new BigDecimal(data[15].trim()));
            emp.setClothingAllowance(new BigDecimal(data[16].trim()));
            emp.setGrossSemiMonthly(new BigDecimal(data[17].trim()));
            emp.setHourlyRate(new BigDecimal(data[18].trim()));

            if (employeeBuffer == null)
                employeeBuffer = new ArrayList<>();

            employeeBuffer.add(emp);
        } catch (Exception ignored) {
            // Invalid record is skipped silently
        }
    }
}
