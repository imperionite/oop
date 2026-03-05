package com.motorph.oop.dao;

// Handles database connection (H2)
import com.motorph.oop.infrastructure.H2DatabaseManager;

// Employee model
import com.motorph.oop.model.Employee;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * EmployeeDao
 * -----------
 * This class is responsible for all database operations
 * related to Employee records (CRUD).
 */
public class EmployeeDao implements EmployeeDaoInterface {

    // =============================
    // READ: Get all employees
    // =============================
    @Override
    public List<Employee> getAllEmployees() {

        // SQL query to get all employees sorted by employee number
        String sql = "SELECT * FROM employees ORDER BY employee_number";

        // List to store employees from the database
        List<Employee> employees = new ArrayList<>();

        // Try-with-resources ensures DB resources are closed properly
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Loop through each row in the result set
            while (rs.next()) {
                // Convert DB row to Employee object
                employees.add(mapRowToEmployee(rs));
            }

            // Return list of employees
            return employees;

        } catch (SQLException e) {
            // Error if database read fails
            throw new RuntimeException("Failed to load employees from DB.", e);
        }
    }

    // =============================
    // READ: Find employee by ID
    // =============================
    @Override
    public Employee findById(String id) {

        // SQL query using employee number
        String sql = "SELECT * FROM employees WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set employee number value
            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                // If record exists, return mapped Employee
                if (rs.next()) return mapRowToEmployee(rs);

                // If no record found, return null
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find employee: " + id, e);
        }
    }

    // =============================
    // CREATE: Add new employee
    // =============================
    @Override
    public void addEmployee(Employee emp) {

        // Validate uniqueness for phone number and government IDs
        validateUniqueness(emp);

        // SQL insert statement (all required columns)
        String sql = """
            INSERT INTO employees (
                employee_number,
                last_name,
                first_name,
                birthday,
                address,
                phone_number,
                sss_number,
                philhealth_number,
                tin_number,
                pagibig_number,
                status,
                position,
                supervisor,
                basic_salary,
                rice_subsidy,
                phone_allowance,
                clothing_allowance,
                gross_semi_monthly,
                hourly_rate
            ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Fill all insert values from Employee object
            fillInsert(ps, emp);

            // Execute insert
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                "Failed to add employee: " + safe(emp.getEmployeeNumber()), e
            );
        }
    }

    // =============================
    // UPDATE: Update employee info
    // =============================
    @Override
    public void updateEmployee(Employee emp) {

        /*
         * Employee number is NOT updated.
         * It is only used in WHERE clause.
         */
        String sql = """
            UPDATE employees SET
                last_name=?,
                first_name=?,
                birthday=?,
                address=?,
                phone_number=?,
                sss_number=?,
                philhealth_number=?,
                tin_number=?,
                pagibig_number=?,
                status=?,
                position=?,
                supervisor=?,
                basic_salary=?,
                rice_subsidy=?,
                phone_allowance=?,
                clothing_allowance=?,
                gross_semi_monthly=?,
                hourly_rate=?
            WHERE employee_number=?
            """;

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Fill update values
            fillUpdate(ps, emp);

            // Execute update and get affected rows
            int updated = ps.executeUpdate();

            // If no rows updated, employee does not exist
            if (updated == 0) {
                throw new RuntimeException(
                    "Employee not found: " + safe(emp.getEmployeeNumber())
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Failed to update employee: " + safe(emp.getEmployeeNumber()), e
            );
        }
    }

    // =============================
    // DELETE: Remove employee
    // =============================
    @Override
    public void deleteEmployee(String id) {

        /*
         * Deletion order matters due to foreign key constraints:
         * 1. Delete attendance records (depends on employees)
         * 2. Delete user records (linked to employee)
         * 3. Delete employee record
         */
        String deleteAttendanceSql = "DELETE FROM attendance WHERE employee_number = ?";
        String deleteUserSql = "DELETE FROM users WHERE username = ?";
        String deleteEmployeeSql = "DELETE FROM employees WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection()) {

            // Step 1: Delete all attendance records for the employee
            try (PreparedStatement deleteAttendance = conn.prepareStatement(deleteAttendanceSql)) {
                deleteAttendance.setString(1, id);
                deleteAttendance.executeUpdate();
            }

            // Step 2: Delete user record linked to the employee
            // The username is typically the employee_number
            try (PreparedStatement deleteUser = conn.prepareStatement(deleteUserSql)) {
                deleteUser.setString(1, id);
                deleteUser.executeUpdate();
            }

            // Step 3: Delete the employee record
            try (PreparedStatement deleteEmployee = conn.prepareStatement(deleteEmployeeSql)) {
                deleteEmployee.setString(1, id);

                // If no rows deleted, employee not found
                if (deleteEmployee.executeUpdate() == 0) {
                    throw new RuntimeException("Employee not found: " + id);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete employee: " + id, e);
        }
    }

    // =============================
    // Helper: Validate uniqueness
    // =============================
    private void validateUniqueness(Employee emp) {

        try (Connection conn = H2DatabaseManager.getConnection()) {

            // Check phone number
            if (emp.getPhoneNumber() != null && !emp.getPhoneNumber().isEmpty()) {
                if (existsValue(conn, "phone_number", emp.getPhoneNumber())) {
                    throw new RuntimeException(
                        "Phone number already exists: " + emp.getPhoneNumber()
                    );
                }
            }

            // Check SSS number
            if (emp.getSssNumber() != null && !emp.getSssNumber().isEmpty()) {
                if (existsValue(conn, "sss_number", emp.getSssNumber())) {
                    throw new RuntimeException(
                        "SSS number already exists: " + emp.getSssNumber()
                    );
                }
            }

            // Check PhilHealth number
            if (emp.getPhilhealthNumber() != null && !emp.getPhilhealthNumber().isEmpty()) {
                if (existsValue(conn, "philhealth_number", emp.getPhilhealthNumber())) {
                    throw new RuntimeException(
                        "PhilHealth number already exists: " + emp.getPhilhealthNumber()
                    );
                }
            }

            // Check TIN number
            if (emp.getTinNumber() != null && !emp.getTinNumber().isEmpty()) {
                if (existsValue(conn, "tin_number", emp.getTinNumber())) {
                    throw new RuntimeException(
                        "TIN number already exists: " + emp.getTinNumber()
                    );
                }
            }

            // Check Pag-IBIG number
            if (emp.getPagibigNumber() != null && !emp.getPagibigNumber().isEmpty()) {
                if (existsValue(conn, "pagibig_number", emp.getPagibigNumber())) {
                    throw new RuntimeException(
                        "Pag-IBIG number already exists: " + emp.getPagibigNumber()
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error during uniqueness validation", e);
        }
    }

    // Helper: Check if a value exists in a column
    private boolean existsValue(Connection conn, String columnName, String value) throws SQLException {

        String sql = "SELECT COUNT(*) FROM employees WHERE " + columnName + " = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // =============================
    // Helper: Convert DB row to Employee
    // =============================
    private Employee mapRowToEmployee(ResultSet rs) throws SQLException {

        Employee e = new Employee();

        // Basic info
        e.setEmployeeNumber(rs.getString("employee_number"));
        e.setLastName(rs.getString("last_name"));
        e.setFirstName(rs.getString("first_name"));

        // Convert SQL Date to LocalDate
        Date bday = rs.getDate("birthday");
        e.setBirthday(bday != null ? bday.toLocalDate() : null);

        // Contact info
        e.setAddress(rs.getString("address"));
        e.setPhoneNumber(rs.getString("phone_number"));

        // Government numbers
        e.setSssNumber(rs.getString("sss_number"));
        e.setPhilhealthNumber(rs.getString("philhealth_number"));
        e.setTinNumber(rs.getString("tin_number"));
        e.setPagibigNumber(rs.getString("pagibig_number"));

        // Job info
        e.setStatus(rs.getString("status"));
        e.setPosition(rs.getString("position"));
        e.setSupervisor(rs.getString("supervisor"));

        // Salary values (null-safe)
        e.setBasicSalary(nz(rs.getBigDecimal("basic_salary")));
        e.setRiceSubsidy(nz(rs.getBigDecimal("rice_subsidy")));
        e.setPhoneAllowance(nz(rs.getBigDecimal("phone_allowance")));
        e.setClothingAllowance(nz(rs.getBigDecimal("clothing_allowance")));
        e.setGrossSemiMonthly(nz(rs.getBigDecimal("gross_semi_monthly")));
        e.setHourlyRate(nz(rs.getBigDecimal("hourly_rate")));

        return e;
    }

    // =============================
    // Helper: Fill INSERT values
    // =============================
    private void fillInsert(PreparedStatement ps, Employee e) throws SQLException {

        // Assign values in correct order for INSERT
        ps.setString(1, e.getEmployeeNumber());
        ps.setString(2, e.getLastName());
        ps.setString(3, e.getFirstName());
        ps.setDate(4, toSqlDate(e.getBirthday()));
        ps.setString(5, e.getAddress());
        ps.setString(6, e.getPhoneNumber());
        ps.setString(7, e.getSssNumber());
        ps.setString(8, e.getPhilhealthNumber());
        ps.setString(9, e.getTinNumber());
        ps.setString(10, e.getPagibigNumber());
        ps.setString(11, e.getStatus());
        ps.setString(12, e.getPosition());
        ps.setString(13, e.getSupervisor());
        ps.setBigDecimal(14, nz(e.getBasicSalary()));
        ps.setBigDecimal(15, nz(e.getRiceSubsidy()));
        ps.setBigDecimal(16, nz(e.getPhoneAllowance()));
        ps.setBigDecimal(17, nz(e.getClothingAllowance()));
        ps.setBigDecimal(18, nz(e.getGrossSemiMonthly()));
        ps.setBigDecimal(19, nz(e.getHourlyRate()));
    }

    // =============================
    // Helper: Fill UPDATE values
    // =============================
    private void fillUpdate(PreparedStatement ps, Employee e) throws SQLException {

        // Same as insert but WITHOUT employee number until WHERE
        ps.setString(1, e.getLastName());
        ps.setString(2, e.getFirstName());
        ps.setDate(3, toSqlDate(e.getBirthday()));
        ps.setString(4, e.getAddress());
        ps.setString(5, e.getPhoneNumber());
        ps.setString(6, e.getSssNumber());
        ps.setString(7, e.getPhilhealthNumber());
        ps.setString(8, e.getTinNumber());
        ps.setString(9, e.getPagibigNumber());
        ps.setString(10, e.getStatus());
        ps.setString(11, e.getPosition());
        ps.setString(12, e.getSupervisor());
        ps.setBigDecimal(13, nz(e.getBasicSalary()));
        ps.setBigDecimal(14, nz(e.getRiceSubsidy()));
        ps.setBigDecimal(15, nz(e.getPhoneAllowance()));
        ps.setBigDecimal(16, nz(e.getClothingAllowance()));
        ps.setBigDecimal(17, nz(e.getGrossSemiMonthly()));
        ps.setBigDecimal(18, nz(e.getHourlyRate()));

        // WHERE clause value
        ps.setString(19, e.getEmployeeNumber());
    }

    // =============================
    // Utility helpers
    // =============================

    // Convert LocalDate to SQL Date
    private static Date toSqlDate(LocalDate d) {
        return d == null ? null : Date.valueOf(d);
    }

    // Replace null BigDecimal with ZERO
    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    // Safe string for error messages
    private static String safe(String s) {
        return s == null ? "" : s;
    }
}