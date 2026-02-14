package com.motorph.oop.model;

/**
 * Immutable system user representation for role-based access control.
 */
public final class User {

    private final String username;
    private final String role;
    private final String employeeId;

    /**
     * Creates an immutable user with validated credentials and role.
     */
    public User(String username, String role, String employeeId) {
        validateNotEmpty(username, "Username");
        validateNotEmpty(employeeId, "Employee ID");
        validateRole(role);
        this.username = username.trim();
        this.role = role.trim().toUpperCase();
        this.employeeId = employeeId.trim();
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    // Role checks for RBAC
    public boolean isHR() {
        return "HR".equals(role);
    }

    public boolean isPayroll() {
        return "PAYROLL".equals(role);
    }

    public boolean isEmployee() {
        return "EMPLOYEE".equals(role);
    }

    public boolean hasAdminPrivileges() {
        return isHR() || isPayroll();
    }

    @Override
    public String toString() {
        return String.format("User[username=%s, role=%s, empId=%s]",
                username, role, employeeId);
    }

    // Ensures required string fields are not null or empty
    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }

    // Restricts role to allowed system values
    private void validateRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be null or empty");
        }
        switch (role.trim().toUpperCase()) {
            case "EMPLOYEE":
            case "HR":
            case "PAYROLL":
                return;
            default:
                throw new IllegalArgumentException(
                        "Invalid role: " + role + ". Must be EMPLOYEE, HR, or PAYROLL");
        }
    }
}
