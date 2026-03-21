package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public class EmployeeValidator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final LocalDate MIN_BIRTHDAY = LocalDate.of(1900, 1, 1);
    private static final int MIN_EMPLOYEE_AGE = 18;

    private static final Pattern EMPLOYEE_NUMBER_PATTERN = Pattern.compile("^\\d{5}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{9}$"); // Fixed
    private static final Pattern SSS_PATTERN = Pattern.compile("^\\d{2}-\\d{7}-\\d$");
    private static final Pattern PHILHEALTH_PATTERN = Pattern.compile("^\\d{12}$");
    private static final Pattern TIN_PATTERN = Pattern.compile("^\\d{3}-\\d{3}-\\d{3}-\\d{3}$");
    private static final Pattern PAGIBIG_PATTERN = Pattern.compile("^\\d{12}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s'-]+$");

    public static ValidationResult validateAndPopulate(String[] fieldTexts, boolean isAddMode,
            List<String> availableSupervisors) {

        String[] errors = new String[fieldTexts.length];

        // Employee Number
        String empNum = fieldTexts[0].trim();
        if (isAddMode && empNum.isEmpty()) {
            errors[0] = "Required";
        } else if (!empNum.isEmpty() && !EMPLOYEE_NUMBER_PATTERN.matcher(empNum).matches()) {
            errors[0] = "Use 5 digits";
        }

        // Names
        String lastName = fieldTexts[1].trim();
        String firstName = fieldTexts[2].trim();

        if (lastName.isEmpty()) {
            errors[1] = "Required";
        } else if (!NAME_PATTERN.matcher(lastName).matches()) {
            errors[1] = "Letters only";
        }

        if (firstName.isEmpty()) {
            errors[2] = "Required";
        } else if (!NAME_PATTERN.matcher(firstName).matches()) {
            errors[2] = "Letters only";
        }

        // Phone
        String phone = fieldTexts[5].trim();
        if (phone.isEmpty()) {
            errors[5] = "Required";
        } else if (!PHONE_PATTERN.matcher(phone.replace("-", "")).matches()) {
            errors[5] = "Use 918-621-603";
        }

        // SSS
        String sss = fieldTexts[6].trim();
        if (sss.isEmpty()) {
            errors[6] = "Required";
        } else if (!SSS_PATTERN.matcher(sss).matches()) {
            errors[6] = "Use 52-0109570-6";
        }

        // PhilHealth
        String philhealth = fieldTexts[7].trim();
        if (philhealth.isEmpty()) {
            errors[7] = "Required";
        } else if (!PHILHEALTH_PATTERN.matcher(philhealth).matches()) {
            errors[7] = "Use 12 digits";
        }

        // TIN
        String tin = fieldTexts[8].trim();
        if (tin.isEmpty()) {
            errors[8] = "Required";
        } else if (!TIN_PATTERN.matcher(tin).matches()) {
            errors[8] = "Use 000-000-000-000";
        }

        // Pag-IBIG
        String pagibig = fieldTexts[9].trim();
        if (pagibig.isEmpty()) {
            errors[9] = "Required";
        } else if (!PAGIBIG_PATTERN.matcher(pagibig).matches()) {
            errors[9] = "Use 12 digits";
        }

        // Status
        String status = fieldTexts[10].trim();
        if (status.isEmpty() || (!status.equals("Probationary") && !status.equals("Regular"))) {
            errors[10] = "Status: Probationary or Regular only";
        }

        // Position
        String position = fieldTexts[11].trim();
        if (position.isEmpty()) {
            errors[11] = "Required";
        }

        // Supervisor
        String supervisor = fieldTexts[12].trim();
        if (!supervisor.isEmpty() && !availableSupervisors.contains(supervisor)) {
            errors[12] = "Supervisor not found";
        }

        // Birthday validation
        LocalDate birthday = null;
        try {
            String birthdayText = fieldTexts[3].trim();
            if (!birthdayText.isEmpty()) {
                birthday = LocalDate.parse(birthdayText, DATE_FORMAT);
                if (birthday.isAfter(LocalDate.now())) {
                    errors[3] = "Invalid date of birth";
                } else if (birthday.isBefore(MIN_BIRTHDAY)) {
                    errors[3] = "Invalid date of birth";
                } else if (birthday.isAfter(LocalDate.now().minusYears(MIN_EMPLOYEE_AGE))) {
                    errors[3] = "Employee must be at least 18 years old";
                }
            }
        } catch (DateTimeParseException e) {
            errors[3] = "Invalid date of birth";
        }

        BigDecimal basicSalary = parseMoneyField(fieldTexts[13], true, errors, 13);
        BigDecimal riceSubsidy = parseMoneyField(fieldTexts[14], false, errors, 14);
        BigDecimal phoneAllowance = parseMoneyField(fieldTexts[15], false, errors, 15);
        BigDecimal clothingAllowance = parseMoneyField(fieldTexts[16], false, errors, 16);

        // Check for errors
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

        // Populate Employee
        Employee employee = new Employee();

        employee.setEmployeeNumber(empNum);
        employee.setLastName(lastName);
        employee.setFirstName(firstName);
        employee.setBirthday(birthday);

        employee.setAddress(fieldTexts[4].trim());
        employee.setPhoneNumber(phone);
        employee.setSssNumber(sss);
        employee.setPhilhealthNumber(philhealth);
        employee.setTinNumber(tin);
        employee.setPagibigNumber(pagibig);
        employee.setStatus(status);
        employee.setPosition(position);
        employee.setSupervisor(supervisor.isEmpty() ? null : supervisor);

        employee.setBasicSalary(basicSalary);
        employee.setRiceSubsidy(riceSubsidy);
        employee.setPhoneAllowance(phoneAllowance);
        employee.setClothingAllowance(clothingAllowance);
        employee.setGrossSemiMonthly(parseCalculatedBigDecimal(fieldTexts[17]));
        employee.setHourlyRate(parseCalculatedBigDecimal(fieldTexts[18]));

        // Apply salary calculations
        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, isAddMode);

        return new ValidationResult(true, null, employee);
    }

    private static BigDecimal parseMoneyField(String text, boolean mustBePositive, String[] errors, int errorIndex) {
        String value = text == null ? "" : text.trim();

        if (value.isEmpty()) {
            errors[errorIndex] = mustBePositive ? "Required" : null;
            return BigDecimal.ZERO;
        }

        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                errors[errorIndex] = "Use numbers only";
            } else if (mustBePositive && amount.compareTo(BigDecimal.ZERO) == 0) {
                errors[errorIndex] = "Must be greater than 0";
            }
            return amount;
        } catch (NumberFormatException e) {
            errors[errorIndex] = "Use numbers only";
            return BigDecimal.ZERO;
        }
    }

    private static BigDecimal parseCalculatedBigDecimal(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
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
