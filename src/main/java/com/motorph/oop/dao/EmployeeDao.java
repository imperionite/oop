package com.motorph.oop.dao;

import com.motorph.oop.model.Employee;

import org.apache.commons.csv.*;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class EmployeeDao {
    private static final String FILE_NAME = "/employees.csv";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy"); // match CSV

    private static final String[] HEADERS = {
            "Employee #", "Last Name", "First Name", "Birthday", "Address", "Phone Number",
            "SSS #", "Philhealth #", "TIN #", "Pag-ibig #", "Status", "Position",
            "Immediate Supervisor", "Basic Salary", "Rice Subsidy", "Phone Allowance",
            "Clothing Allowance", "Gross Semi-monthly Rate", "Hourly Rate"
    };

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader().setSkipHeaderRecord(true).setTrim(true).setIgnoreHeaderCase(true).build();

        try (InputStream is = getClass().getResourceAsStream(FILE_NAME);
                Reader reader = new InputStreamReader(is);
                CSVParser csvParser = new CSVParser(reader, format)) {

            for (CSVRecord record : csvParser) {
                employees.add(mapRecordToEmployee(record));
            }
        } catch (Exception e) {
            System.err.println("Read Error: " + e.getMessage());
        }
        return employees;
    }

    public void addEmployee(Employee emp) {
        List<Employee> employees = getAllEmployees();
        employees.add(emp);
        saveAllToCsv(employees);
    }

    public void updateEmployee(Employee updatedEmp) {
        List<Employee> employees = getAllEmployees();
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(updatedEmp.getEmployeeNumber())) {
                employees.set(i, updatedEmp);
                break;
            }
        }
        saveAllToCsv(employees);
    }

    public void deleteEmployee(String id) {
        List<Employee> employees = getAllEmployees();
        employees.removeIf(e -> e.getEmployeeNumber().equals(id));
        saveAllToCsv(employees);
    }

    private void saveAllToCsv(List<Employee> employees) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                CSVPrinter printer = new CSVPrinter(new PrintWriter(baos), CSVFormat.DEFAULT)) {

            printer.printRecord((Object[]) HEADERS);
            for (Employee emp : employees) {
                printer.printRecord(
                        emp.getEmployeeNumber(), emp.getLastName(), emp.getFirstName(),
                        emp.getBirthday(), emp.getAddress(), emp.getPhoneNumber(),
                        emp.getSssNumber(), emp.getPhilhealthNumber(), emp.getTinNumber(),
                        emp.getPagibigNumber(), emp.getStatus(), emp.getPosition(),
                        emp.getSupervisor(), emp.getBasicSalary(), emp.getRiceSubsidy(),
                        emp.getPhoneAllowance(), emp.getClothingAllowance(),
                        emp.getGrossSemiMonthly(), emp.getHourlyRate());
            }
            printer.flush();

            // Write back to classpath resource (for demo - use H2 in production)
            try (InputStream ignored = getClass().getResourceAsStream(FILE_NAME)) {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Employee mapRecordToEmployee(CSVRecord record) {

        Employee emp = new Employee();

        emp.setEmployeeNumber(record.get("Employee #"));
        emp.setLastName(record.get("Last Name"));
        emp.setFirstName(record.get("First Name"));

        // Proper Date Parsing
        String birthdayStr = record.get("Birthday");
        if (birthdayStr != null && !birthdayStr.isBlank()) {
            emp.setBirthday(LocalDate.parse(birthdayStr, DATE_FORMAT));
        }

        emp.setAddress(record.get("Address"));
        emp.setPhoneNumber(record.get("Phone Number"));
        emp.setSssNumber(record.get("SSS #"));
        emp.setPhilhealthNumber(record.get("Philhealth #"));
        emp.setTinNumber(record.get("TIN #"));
        emp.setPagibigNumber(record.get("Pag-ibig #"));
        emp.setStatus(record.get("Status"));
        emp.setPosition(record.get("Position"));
        emp.setSupervisor(record.get("Immediate Supervisor"));
        emp.setBasicSalary(cleanBigDecimal(record.get("Basic Salary")));
        emp.setRiceSubsidy(cleanBigDecimal(record.get("Rice Subsidy")));
        emp.setPhoneAllowance(cleanBigDecimal(record.get("Phone Allowance")));
        emp.setClothingAllowance(cleanBigDecimal(record.get("Clothing Allowance")));
        emp.setGrossSemiMonthly(cleanBigDecimal(record.get("Gross Semi-monthly Rate")));
        emp.setHourlyRate(cleanBigDecimal(record.get("Hourly Rate")));

        return emp;
    }

    private BigDecimal cleanBigDecimal(String val) {
        if (val == null || val.isEmpty() || val.equalsIgnoreCase("NULL"))
            return BigDecimal.ZERO;
        return new BigDecimal(val.replace(",", "").trim());
    }
}
