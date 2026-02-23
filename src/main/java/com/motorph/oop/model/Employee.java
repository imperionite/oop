package com.motorph.oop.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Employee extends Person implements Payable {
    private String employeeNumber;
    private BigDecimal basicSalary = BigDecimal.ZERO;
    private BigDecimal riceSubsidy = BigDecimal.ZERO;
    private BigDecimal phoneAllowance = BigDecimal.ZERO;
    private BigDecimal clothingAllowance = BigDecimal.ZERO;
    private BigDecimal hourlyRate = BigDecimal.ZERO;

    private String sssNumber;
    private String philhealthNumber;
    private String tinNumber;
    private String pagibigNumber;

    // private EmploymentStatus status;
    private String position;
    private String supervisor;
    private BigDecimal grossSemiMonthly;

    private String status = "Probationary";

    public Employee() {
        super();
    }

    public Employee(String firstName, String lastName, LocalDate birthday,
            String address, String phoneNumber, String position) {
        super(firstName, lastName, birthday, address, phoneNumber);
        this.position = position;
    }

    // Dynamic Role Computation (Core OOP Part)
    @Override
    public String getRole() {
        return determineRole().name();
    }

    public Role determineRole() {

        if (position == null) {
            return Role.EMPLOYEE;
        }

        String pos = position.toLowerCase();

        if (pos.contains("hr")) {
            return Role.HR;
        }

        if (pos.contains("payroll")
                || pos.contains("accounting") || pos.contains("account")
                || pos.contains("finance")) {
            return Role.PAYROLL;
        }

        if (pos.contains("it")) {
            return Role.IT;
        }

        return Role.EMPLOYEE;
    }

    // Business logic
    public BigDecimal getTotalBenefits() {
        return riceSubsidy
                .add(phoneAllowance)
                .add(clothingAllowance);
    }

    // INTERFACE IMPLEMENTATION
    @Override
    public String getEmployeeType() {
        return getStatus();
    }

    @Override
    public boolean isFixedSalary() {
        return "Regular".equalsIgnoreCase(getStatus());
    }

    // OVERLOADING
    public String getEmployeeType(String format) {
        return format.equals("short") ? (isFixedSalary() ? "REG" : "PROB") : getStatus();
    }

    // getters and setters...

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

    public BigDecimal getGrossSemiMonthly() {
        return grossSemiMonthly;
    }

    public void setGrossSemiMonthly(BigDecimal grossSemiMonthly) {
        this.grossSemiMonthly = grossSemiMonthly;
    }

    // --- Getters & Setters ---

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(BigDecimal basicSalary) {
        this.basicSalary = basicSalary;
    }

    public BigDecimal getRiceSubsidy() {
        return riceSubsidy;
    }

    public void setRiceSubsidy(BigDecimal riceSubsidy) {
        this.riceSubsidy = riceSubsidy;
    }

    public BigDecimal getPhoneAllowance() {
        return phoneAllowance;
    }

    public void setPhoneAllowance(BigDecimal phoneAllowance) {
        this.phoneAllowance = phoneAllowance;
    }

    public BigDecimal getClothingAllowance() {
        return clothingAllowance;
    }

    public void setClothingAllowance(BigDecimal clothingAllowance) {
        this.clothingAllowance = clothingAllowance;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public boolean isRegularEmployee() {
        return "Regular".equalsIgnoreCase(status);
    }
}