package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

public class EmployeeValidator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Pattern EMPLOYEE_NUMBER_PATTERN = Pattern.compile("^\\d{5}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{3}-?\\d{3}-?\\d{3}$");
    private static final Pattern SSS_PATTERN = Pattern.compile("^\\d{2}-\\d{7}-\\d$");
    private static final Pattern PHILHEALTH_PATTERN = Pattern.compile("^\\d{12}$");
    private static final Pattern TIN_PATTERN = Pattern.compile("^\\d{3}-\\d{3}-\\d{3}-\\d{3}$");
    private static final Pattern PAGIBIG_PATTERN = Pattern.compile("^\\d{12}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s'-]+$");

    public static ValidationResult validateAndPopulate(String[] fieldTexts, boolean isAddMode,
            List<String> availableSupervisors) {
        String[] errors = new String[fieldTexts.length];

        // Employee Number (10001 format)
        String empNum = fieldTexts[0].trim();
        if (isAddMode && empNum.isEmpty())
            errors[0] = "Employee # required (10001)";
        if (!empNum.isEmpty() && !EMPLOYEE_NUMBER_PATTERN.matcher(empNum).matches()) {
            errors[0] = "Employee #: 5 digits (10001)";
        }

        // Names
        String lastName = fieldTexts[1].trim();
        String firstName = fieldTexts[2].trim();
        if (lastName.isEmpty())
            errors[1] = "Last name required";
        if (firstName.isEmpty())
            errors[2] = "First name required";
        if (!lastName.isEmpty() && !NAME_PATTERN.matcher(lastName).matches())
            errors[1] = "Letters only";
        if (!firstName.isEmpty() && !NAME_PATTERN.matcher(firstName).matches())
            errors[2] = "Letters only";

        // Phone, IDs (required + format)
        String phone = fieldTexts[5].trim();
        if (phone.isEmpty())
            errors[5] = "Phone required";
        else if (!PHONE_PATTERN.matcher(phone.replace("-", "")).matches())
            errors[5] = "Phone: 918-621-603";

        String sss = fieldTexts[6].trim();
        if (sss.isEmpty())
            errors[6] = "SSS required";
        else if (!SSS_PATTERN.matcher(sss).matches())
            errors[6] = "SSS: 52-0109570-6";

        String philhealth = fieldTexts[7].trim();
        if (philhealth.isEmpty())
            errors[7] = "PhilHealth required";
        else if (!PHILHEALTH_PATTERN.matcher(philhealth).matches())
            errors[7] = "PhilHealth: 12 digits";

        String tin = fieldTexts[8].trim();
        if (tin.isEmpty())
            errors[8] = "TIN required";
        else if (!TIN_PATTERN.matcher(tin).matches())
            errors[8] = "TIN: 876-809-437-000";

        String pagibig = fieldTexts[9].trim();
        if (pagibig.isEmpty())
            errors[9] = "Pag-IBIG required";
        else if (!PAGIBIG_PATTERN.matcher(pagibig).matches())
            errors[9] = "Pag-IBIG: 12 digits";

        // Status validation (Probationary/Regular only)
        String status = fieldTexts[10].trim();
        if (status.isEmpty() || (!status.equals("Probationary") && !status.equals("Regular"))) {
            errors[10] = "Status: Probationary or Regular only";
        }

        String position = fieldTexts[11].trim();
        if (position.isEmpty())
            errors[11] = "Position required";

        // Supervisor
        String supervisor = fieldTexts[12].trim();
        if (!supervisor.isEmpty() && !availableSupervisors.contains(supervisor)) {
            errors[12] = "Supervisor not found";
        }

        // Check errors
        boolean hasErrors = false;
        for (String error : errors) {
            if (error != null) {
                hasErrors = true;
                break;
            }
        }

        if (hasErrors) {
            return new ValidationResult(false, errors);
        }

        // Populate Employee and call SalaryCalculator
        Employee employee = new Employee();
        employee.setEmployeeNumber(empNum);
        employee.setLastName(lastName);
        employee.setFirstName(firstName);

        // Birthday
        try {
            String birthday = fieldTexts[3].trim();
            if (!birthday.isEmpty()) {
                employee.setBirthday(LocalDate.parse(birthday, DATE_FORMAT));
            }
        } catch (Exception e) {
            return new ValidationResult(false, new String[] { null, null, null, "Invalid date (yyyy-MM-dd)" });
        }

        employee.setAddress(fieldTexts[4].trim());
        employee.setPhoneNumber(phone);
        employee.setSssNumber(sss);
        employee.setPhilhealthNumber(philhealth);
        employee.setTinNumber(tin);
        employee.setPagibigNumber(pagibig);
        employee.setStatus(status);
        employee.setPosition(position);
        employee.setSupervisor(supervisor.isEmpty() ? null : supervisor);

        // Parse monetary fields
        employee.setBasicSalary(parseBigDecimal(fieldTexts[13]));
        employee.setRiceSubsidy(parseBigDecimal(fieldTexts[14]));
        employee.setPhoneAllowance(parseBigDecimal(fieldTexts[15]));
        employee.setClothingAllowance(parseBigDecimal(fieldTexts[16]));
        employee.setGrossSemiMonthly(parseBigDecimal(fieldTexts[17]));
        employee.setHourlyRate(parseBigDecimal(fieldTexts[18]));

        // Call EmployeeSalaryCalculator to apply defaults and calculations
        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, isAddMode);

        return new ValidationResult(true, null, employee);
    }

    private static BigDecimal parseBigDecimal(String text) {
        String clean = text.replaceAll("[^\\d.]", "");
        return clean.isEmpty() ? BigDecimal.ZERO : new BigDecimal(clean);
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String[] errors;
        private final Employee employee;

        public ValidationResult(boolean valid, String[] errors, Employee employee) {
            this.valid = valid;
            this.errors = errors;
            this.employee = employee;
        }

        public ValidationResult(boolean valid, String[] errors) {
            this(valid, errors, null);
        }

        public boolean isValid() {
            return valid;
        }

        public String[] getErrors() {
            return errors;
        }

        public Employee getEmployee() {
            return employee;
        }
    }
}
