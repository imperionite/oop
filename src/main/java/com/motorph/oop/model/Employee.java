package com.motorph.oop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.motorph.oop.service.IPayrollContract;
import com.motorph.oop.util.TaxConstants;

/**
 * Abstract base class representing an employee record loaded from
 * employees.csv.
 * Encapsulates employee data and provides default payroll computation behavior.
 */
public abstract class Employee implements IPayrollContract {

    // === PERSONAL INFORMATION ===
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private String birthday;
    private String address;
    private String phoneNumber;

    // === GOVERNMENT IDENTIFIERS ===
    private String sssNumber;
    private String philhealthNumber;
    private String tinNumber;
    private String pagibigNumber;

    // === EMPLOYMENT DETAILS ===
    private String status;
    private String position;
    private String supervisor;

    // === COMPENSATION DETAILS ===
    private BigDecimal basicSalary;
    private BigDecimal riceSubsidy;
    private BigDecimal phoneAllowance;
    private BigDecimal clothingAllowance;
    private BigDecimal hourlyRate;
    private BigDecimal grossSemiMonthly;

    /**
     * Initializes all monetary fields to zero to ensure safe arithmetic operations.
     */
    public Employee() {
        this.basicSalary = BigDecimal.ZERO;
        this.riceSubsidy = BigDecimal.ZERO;
        this.phoneAllowance = BigDecimal.ZERO;
        this.clothingAllowance = BigDecimal.ZERO;
        this.hourlyRate = BigDecimal.ZERO;
        this.grossSemiMonthly = BigDecimal.ZERO;
    }

    /**
     * Returns the employee's full name.
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Calculates total non-salary benefits.
     */
    public BigDecimal getTotalBenefits() {
        return riceSubsidy.add(phoneAllowance).add(clothingAllowance);
    }

    // === GETTERS & SETTERS ===

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    /**
     * Enforces non-null, non-empty employee numbers.
     */
    public void setEmployeeNumber(String employeeNumber) {
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee number cannot be null or empty");
        }
        this.employeeNumber = employeeNumber.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    /**
     * Validates first name before assignment.
     */
    public void setFirstName(String firstName) {
        validateNotEmpty(firstName, "First name");
        this.firstName = firstName.trim();
    }

    public String getLastName() {
        return lastName;
    }

    /**
     * Validates last name before assignment.
     */
    public void setLastName(String lastName) {
        validateNotEmpty(lastName, "Last name");
        this.lastName = lastName.trim();
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // === GOVERNMENT IDs ===

    public String getSssNumber() {
        return sssNumber;
    }

    public void setSssNumber(String sssNumber) {
        this.sssNumber = sssNumber;
    }

    public String getPhilhealthNumber() {
        return philhealthNumber;
    }

    public void setPhilhealthNumber(String philhealthNumber) {
        this.philhealthNumber = philhealthNumber;
    }

    public String getTinNumber() {
        return tinNumber;
    }

    public void setTinNumber(String tinNumber) {
        this.tinNumber = tinNumber;
    }

    public String getPagibigNumber() {
        return pagibigNumber;
    }

    public void setPagibigNumber(String pagibigNumber) {
        this.pagibigNumber = pagibigNumber;
    }

    // === EMPLOYMENT INFO ===

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(String supervisor) {
        this.supervisor = supervisor;
    }

    // === COMPENSATION ===

    public BigDecimal getBasicSalary() {
        return basicSalary;
    }

    /**
     * Prevents negative salary assignment.
     */
    public void setBasicSalary(BigDecimal basicSalary) {
        if (basicSalary != null && basicSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Basic salary cannot be negative");
        }
        this.basicSalary = basicSalary != null ? basicSalary : BigDecimal.ZERO;
    }

    public BigDecimal getRiceSubsidy() {
        return riceSubsidy;
    }

    public BigDecimal getPhoneAllowance() {
        return phoneAllowance;
    }

    public BigDecimal getClothingAllowance() {
        return clothingAllowance;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public BigDecimal getGrossSemiMonthly() {
        return grossSemiMonthly;
    }

    public void setGrossSemiMonthly(BigDecimal grossSemiMonthly) {
        this.grossSemiMonthly = grossSemiMonthly != null ? grossSemiMonthly : BigDecimal.ZERO;
    }

    // Allowance setters enforce null safety
    public void setRiceSubsidy(BigDecimal riceSubsidy) {
        this.riceSubsidy = riceSubsidy != null ? riceSubsidy : BigDecimal.ZERO;
    }

    public void setPhoneAllowance(BigDecimal phoneAllowance) {
        this.phoneAllowance = phoneAllowance != null ? phoneAllowance : BigDecimal.ZERO;
    }

    public void setClothingAllowance(BigDecimal clothingAllowance) {
        this.clothingAllowance = clothingAllowance != null ? clothingAllowance : BigDecimal.ZERO;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate != null ? hourlyRate : BigDecimal.ZERO;
    }

    /**
     * Shared validation helper for string fields.
     */
    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }

    // === DEFAULT PAYROLL LOGIC IMPLEMENTATION ===

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double hours) {
        return emp.getHourlyRate().multiply(BigDecimal.valueOf(hours));
    }

    @Override
    public BigDecimal calculateDeductions(Employee emp) {
        BigDecimal gross = emp.getBasicSalary(); 
        return TaxConstants.calculateSSS(gross)
                .add(TaxConstants.calculatePhilHealth(gross))
                .add(TaxConstants.calculatePagIBIG(gross))
                .add(TaxConstants.calculateTax(gross));
    }

    @Override
    public BigDecimal calculateNetPay(Employee emp, double hours, String month) {
        BigDecimal gross = calculateGrossSalary(emp, hours);
        BigDecimal deductions = calculateDeductions(emp);
        BigDecimal benefits = emp.getTotalBenefits();
        return gross.subtract(deductions).add(benefits);
    }

    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        return emp.getBasicSalary()
                .divide(BigDecimal.valueOf(TaxConstants.WORK_DAYS_PER_MONTH), 2, RoundingMode.HALF_UP);

    }

    @Override
    public int getDaysWorked(double payrollHours) {
        return (int) (payrollHours / TaxConstants.HOURS_PER_DAY);
    }
}
