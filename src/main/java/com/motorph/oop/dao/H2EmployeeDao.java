package com.motorph.oop.dao;

import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.model.Employee;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class H2EmployeeDao implements EmployeeDaoInterface {

    @Override
    public List<Employee> getAllEmployees() {

        List<Employee> employees = new ArrayList<>();

        String sql = "SELECT * FROM employees ORDER BY employee_number";

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch employees: " + e.getMessage(), e);
        }

        return employees;
    }

    @Override
    public void addEmployee(Employee emp) {

        String sql = """
                MERGE INTO employees (
                    employee_number, last_name, first_name, birthday, address, phone_number,
                    sss_number, philhealth_number, tin_number, pagibig_number, status,
                    position, supervisor, basic_salary, rice_subsidy, phone_allowance,
                    clothing_allowance, gross_semi_monthly, hourly_rate
                ) KEY (employee_number)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setEmployeeParams(pstmt, emp);

            int rows = pstmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("Employee insertion failed: no rows affected.");
            }

        } catch (SQLException e) {
            throw new RuntimeException(mapEmployeeConstraintError(e, "add"), e);
        }
    }

    @Override
    public void updateEmployee(Employee emp) {

        String sql = """
                UPDATE employees SET
                    last_name = ?, first_name = ?, birthday = ?, address = ?, phone_number = ?,
                    sss_number = ?, philhealth_number = ?, tin_number = ?, pagibig_number = ?,
                    status = ?, position = ?, supervisor = ?, basic_salary = ?,
                    rice_subsidy = ?, phone_allowance = ?, clothing_allowance = ?,
                    gross_semi_monthly = ?, hourly_rate = ?
                WHERE employee_number = ?
                """;

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int index = 1;

            pstmt.setString(index++, emp.getLastName());
            pstmt.setString(index++, emp.getFirstName());

            if (emp.getBirthday() != null)
                pstmt.setDate(index++, Date.valueOf(emp.getBirthday()));
            else
                pstmt.setNull(index++, Types.DATE);

            pstmt.setString(index++, emp.getAddress());
            pstmt.setString(index++, emp.getPhoneNumber());
            pstmt.setString(index++, emp.getSssNumber());
            pstmt.setString(index++, emp.getPhilhealthNumber());
            pstmt.setString(index++, emp.getTinNumber());
            pstmt.setString(index++, emp.getPagibigNumber());
            pstmt.setString(index++, emp.getStatus());
            pstmt.setString(index++, emp.getPosition());
            pstmt.setString(index++, emp.getSupervisor());
            pstmt.setBigDecimal(index++, emp.getBasicSalary());
            pstmt.setBigDecimal(index++, emp.getRiceSubsidy());
            pstmt.setBigDecimal(index++, emp.getPhoneAllowance());
            pstmt.setBigDecimal(index++, emp.getClothingAllowance());
            pstmt.setBigDecimal(index++, emp.getGrossSemiMonthly());
            pstmt.setBigDecimal(index++, emp.getHourlyRate());

            pstmt.setString(index, emp.getEmployeeNumber());

            int rows = pstmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("Update failed: employee not found -> " + emp.getEmployeeNumber());
            }

        } catch (SQLException e) {
            throw new RuntimeException(mapEmployeeConstraintError(e, "update"), e);
        }
    }

    @Override
    public void deleteEmployee(String id) {

        String sql = "DELETE FROM employees WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);

            int rows = pstmt.executeUpdate();

            if (rows == 0) {
                throw new RuntimeException("Employee not found: " + id);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete employee: " + e.getMessage(), e);
        }
    }
    

    @Override
    public Employee findById(String id) {

        String sql = "SELECT * FROM employees WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToEmployee(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find employee: " + e.getMessage(), e);
        }

        return null;
    }

    private void setEmployeeParams(PreparedStatement pstmt, Employee emp) throws SQLException {

        int index = 1;

        pstmt.setString(index++, emp.getEmployeeNumber());
        pstmt.setString(index++, emp.getLastName());
        pstmt.setString(index++, emp.getFirstName());

        if (emp.getBirthday() != null)
            pstmt.setDate(index++, Date.valueOf(emp.getBirthday()));
        else
            pstmt.setNull(index++, Types.DATE);

        pstmt.setString(index++, emp.getAddress());
        pstmt.setString(index++, emp.getPhoneNumber());
        pstmt.setString(index++, emp.getSssNumber());
        pstmt.setString(index++, emp.getPhilhealthNumber());
        pstmt.setString(index++, emp.getTinNumber());
        pstmt.setString(index++, emp.getPagibigNumber());
        pstmt.setString(index++, emp.getStatus());
        pstmt.setString(index++, emp.getPosition());
        pstmt.setString(index++, emp.getSupervisor());
        pstmt.setBigDecimal(index++, emp.getBasicSalary());
        pstmt.setBigDecimal(index++, emp.getRiceSubsidy());
        pstmt.setBigDecimal(index++, emp.getPhoneAllowance());
        pstmt.setBigDecimal(index++, emp.getClothingAllowance());
        pstmt.setBigDecimal(index++, emp.getGrossSemiMonthly());
        pstmt.setBigDecimal(index++, emp.getHourlyRate());
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {

        Employee emp = new Employee();

        emp.setEmployeeNumber(rs.getString("employee_number"));
        emp.setLastName(rs.getString("last_name"));
        emp.setFirstName(rs.getString("first_name"));

        Date sqlDate = rs.getDate("birthday");
        if (sqlDate != null)
            emp.setBirthday(sqlDate.toLocalDate());

        emp.setAddress(rs.getString("address"));
        emp.setPhoneNumber(rs.getString("phone_number"));
        emp.setSssNumber(rs.getString("sss_number"));
        emp.setPhilhealthNumber(rs.getString("philhealth_number"));
        emp.setTinNumber(rs.getString("tin_number"));
        emp.setPagibigNumber(rs.getString("pagibig_number"));
        emp.setStatus(rs.getString("status"));
        emp.setPosition(rs.getString("position"));
        emp.setSupervisor(rs.getString("supervisor"));

        emp.setBasicSalary(getBigDecimal(rs, "basic_salary"));
        emp.setRiceSubsidy(getBigDecimal(rs, "rice_subsidy"));
        emp.setPhoneAllowance(getBigDecimal(rs, "phone_allowance"));
        emp.setClothingAllowance(getBigDecimal(rs, "clothing_allowance"));
        emp.setGrossSemiMonthly(getBigDecimal(rs, "gross_semi_monthly"));
        emp.setHourlyRate(getBigDecimal(rs, "hourly_rate"));

        return emp;
    }

    private BigDecimal getBigDecimal(ResultSet rs, String column) throws SQLException {
        BigDecimal value = rs.getBigDecimal(column);
        return value != null ? value : BigDecimal.ZERO;
    }

    private String mapEmployeeConstraintError(SQLException e, String action) {
        String message = e.getMessage();

        if (message != null && message.contains("23505")) {
            if (message.contains("PHONE_NUMBER")) {
                return "Phone number already exists";
            }
            if (message.contains("SSS_NUMBER")) {
                return "SSS number already exists";
            }
            if (message.contains("PHILHEALTH_NUMBER")) {
                return "PhilHealth number already exists";
            }
            if (message.contains("TIN_NUMBER")) {
                return "TIN already exists";
            }
            if (message.contains("PAGIBIG_NUMBER")) {
                return "Pag-IBIG number already exists";
            }
            if (message.contains("PRIMARY_KEY") || message.contains("EMPLOYEE_NUMBER")) {
                return "Employee ID already exists";
            }
        }

        return "Failed to " + action + " employee";
    }
}
