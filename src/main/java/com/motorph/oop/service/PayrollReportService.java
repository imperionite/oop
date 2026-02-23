package com.motorph.oop.service;

import com.motorph.oop.dao.AttendanceDaoInterface;
import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2AttendanceDao;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class PayrollReportService {
    private final EmployeeDaoInterface empDao = new H2EmployeeDao();  
    private final AttendanceDaoInterface attDao = new H2AttendanceDao(); 
    private final AttendanceService attService = new AttendanceService();
    private final PayrollService payService = new PayrollService();

    public List<Vector<Object>> generateReport(String type, String period) {
        List<Vector<Object>> reportData = new ArrayList<>();
        List<Employee> allEmployees = empDao.getAllEmployees();
        List<Attendance> allAttendance = attDao.getAllAttendance();

        // Determine target year (defaults to current year, e.g., 2026, or specified period)
        int targetYear;
        try {
            targetYear = Integer.parseInt(period);
        } catch (NumberFormatException e) {
            targetYear = LocalDate.now().getYear();
        }

        for (Employee emp : allEmployees) {
            double totalHours = 0;
            final int finalYear = targetYear; // For lambda scope

            if (type.equalsIgnoreCase("Monthly")) {
                int targetMonth = Integer.parseInt(period);
                totalHours = attService.calculateTotalHours(allAttendance.stream()
                        .filter(a -> a.getEmployeeNumber().equals(emp.getEmployeeNumber()))
                        .filter(a -> a.getDate().getMonthValue() == targetMonth)
                        .collect(Collectors.toList()));
            } else {
                // Yearly Logic: Sum hours for the specified year (e.g., 2024 or 2025)
                totalHours = attService.calculateTotalHours(allAttendance.stream()
                        .filter(a -> a.getEmployeeNumber().equals(emp.getEmployeeNumber()))
                        .filter(a -> a.getDate().getYear() == finalYear)
                        .collect(Collectors.toList()));
            }

            // Only add to report if they actually have hours worked in that period
            if (totalHours > 0) {
                Payslip p = payService.calculateMonthlyPayroll(emp, totalHours);
                Vector<Object> row = new Vector<>();
                row.add(emp.getEmployeeNumber());
                row.add(emp.getFullName());
                row.add(String.format("%,.2f", p.getGrossSalary()));
                row.add(String.format("%,.2f", p.getSssDeduction()));
                row.add(String.format("%,.2f", p.getPhilhealthDeduction()));
                row.add(String.format("%,.2f", p.getPagibigDeduction()));
                row.add(String.format("%,.2f", p.getTaxDeduction()));
                row.add(String.format("%,.2f", p.getNetPay()));
                reportData.add(row);
            }
        }
        return reportData;
    }
}