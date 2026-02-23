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
            System.err.println("H2EmployeeDao.getAllEmployees error: " + e.getMessage());
        }
        return employees;
    }

    @Override
    public void addEmployee(Employee emp) {
        // FIXED: H2 MERGE syntax (replaces ON DUPLICATE KEY UPDATE)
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

            setEmployeeParams(pstmt, emp, 1);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("H2EmployeeDao.addEmployee error: " + e.getMessage());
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

            setEmployeeParams(pstmt, emp, 1);
            pstmt.setString(18, emp.getEmployeeNumber());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("H2EmployeeDao.updateEmployee error: " + e.getMessage());
        }
    }

    @Override
    public void deleteEmployee(String id) {
        String sql = "DELETE FROM employees WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("H2EmployeeDao.deleteEmployee error: " + e.getMessage());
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
            System.err.println("H2EmployeeDao.findById error: " + e.getMessage());
        }
        return null;
    }

    private void setEmployeeParams(PreparedStatement pstmt, Employee emp, int startIndex)
            throws SQLException {
        pstmt.setString(startIndex++, emp.getEmployeeNumber());
        pstmt.setString(startIndex++, emp.getLastName());
        pstmt.setString(startIndex++, emp.getFirstName());
        // pstmt.setString(startIndex++, emp.getBirthday());
        if (emp.getBirthday() != null) {
            pstmt.setDate(startIndex++, Date.valueOf(emp.getBirthday()));
        } else {
            pstmt.setNull(startIndex++, Types.DATE);
        }
        pstmt.setString(startIndex++, emp.getAddress());
        pstmt.setString(startIndex++, emp.getPhoneNumber());
        pstmt.setString(startIndex++, emp.getSssNumber());
        pstmt.setString(startIndex++, emp.getPhilhealthNumber());
        pstmt.setString(startIndex++, emp.getTinNumber());
        pstmt.setString(startIndex++, emp.getPagibigNumber());
        pstmt.setString(startIndex++, emp.getStatus());
        pstmt.setString(startIndex++, emp.getPosition());
        pstmt.setString(startIndex++, emp.getSupervisor());
        pstmt.setBigDecimal(startIndex++, emp.getBasicSalary());
        pstmt.setBigDecimal(startIndex++, emp.getRiceSubsidy());
        pstmt.setBigDecimal(startIndex++, emp.getPhoneAllowance());
        pstmt.setBigDecimal(startIndex++, emp.getClothingAllowance());
        pstmt.setBigDecimal(startIndex++, emp.getGrossSemiMonthly());
        pstmt.setBigDecimal(startIndex++, emp.getHourlyRate());
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setEmployeeNumber(rs.getString("employee_number"));
        emp.setLastName(rs.getString("last_name"));
        emp.setFirstName(rs.getString("first_name"));
        // emp.setBirthday(rs.getString("birthday"));
        
        Date sqlDate = rs.getDate("birthday");
        if (sqlDate != null) {
            emp.setBirthday(sqlDate.toLocalDate());
        }
        emp.setAddress(rs.getString("address"));
        emp.setPhoneNumber(rs.getString("phone_number"));
        emp.setSssNumber(rs.getString("sss_number"));
        emp.setPhilhealthNumber(rs.getString("philhealth_number"));
        emp.setTinNumber(rs.getString("tin_number"));
        emp.setPagibigNumber(rs.getString("pagibig_number"));
        emp.setStatus(rs.getString("status"));
        emp.setPosition(rs.getString("position"));
        emp.setSupervisor(rs.getString("supervisor"));

        BigDecimal basicSalary = rs.getBigDecimal("basic_salary");
        emp.setBasicSalary(basicSalary != null ? basicSalary : BigDecimal.ZERO);

        emp.setRiceSubsidy(
                rs.getBigDecimal("rice_subsidy") != null ? rs.getBigDecimal("rice_subsidy") : BigDecimal.ZERO);
        emp.setPhoneAllowance(
                rs.getBigDecimal("phone_allowance") != null ? rs.getBigDecimal("phone_allowance") : BigDecimal.ZERO);
        emp.setClothingAllowance(rs.getBigDecimal("clothing_allowance") != null ? rs.getBigDecimal("clothing_allowance")
                : BigDecimal.ZERO);
        emp.setGrossSemiMonthly(rs.getBigDecimal("gross_semi_monthly") != null ? rs.getBigDecimal("gross_semi_monthly")
                : BigDecimal.ZERO);
        emp.setHourlyRate(rs.getBigDecimal("hourly_rate") != null ? rs.getBigDecimal("hourly_rate") : BigDecimal.ZERO);

        return emp;
    }
}
