package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.RegularEmployee;
import java.io.BufferedReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles attendance CSV processing to calculate employee hours.
 * Implements IAttendanceService and extends BaseCsvService for CSV handling.
 */
public class AttendanceServiceImpl extends BaseCsvService implements IAttendanceService {

    private static final String ATTENDANCE_FILE = "src/main/resources/attendance.csv";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public double calculateHoursForPeriod(Employee emp, LocalDate startDate, LocalDate endDate) {
        // Reads CSV and sums hours for the given employee between two dates
        Map<String, Double> empHours = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new java.io.FileReader(ATTENDANCE_FILE))) {
            br.readLine(); // Skip header

            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length < 6)
                    continue;

                String empId = data[0].trim();
                if (!empId.equals(emp.getEmployeeNumber()))
                    continue;

                LocalDate date = LocalDate.parse(data[3].trim(), DATE_FORMAT);
                if (date.isBefore(startDate) || date.isAfter(endDate))
                    continue;

                double hours = calculateDailyHours(data[4].trim(), data[5].trim());
                empHours.put(empId, empHours.getOrDefault(empId, 0.0) + hours);
            }
        } catch (Exception e) {
            System.err.println("Attendance processing error: " + e.getMessage());
        }

        return empHours.getOrDefault(emp.getEmployeeNumber(), 0.0);
    }

    @Override
    public double calculateHoursForCurrentPeriod(Employee emp) {
        // Returns demo value for current payroll period
        return 104.0;
    }

    @Override
    public double getTotalHoursForMonth(String empId, String monthYear) {
        // Converts "Month Year" to start/end dates and calculates hours
        try {
            String[] parts = monthYear.split(" ");
            String monthName = parts[0];
            String year = parts[1];

            String monthNum = switch (monthName) {
                case "January" -> "01";
                case "February" -> "02";
                case "March" -> "03";
                case "April" -> "04";
                case "May" -> "05";
                case "June" -> "06";
                case "July" -> "07";
                case "August" -> "08";
                case "September" -> "09";
                case "October" -> "10";
                case "November" -> "11";
                default -> "12";
            };

            LocalDate startDate = LocalDate.parse(monthNum + "/01/" + year, DATE_FORMAT);
            LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

            RegularEmployee tempEmp = new RegularEmployee();
            tempEmp.setEmployeeNumber(empId);

            return calculateHoursForPeriod(tempEmp, startDate, endDate);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double calculateDailyHours(String login, String logout) {
        // Computes hours worked in a day; default 8 if invalid
        try {
            LocalTime in = LocalTime.parse(login);
            LocalTime out = LocalTime.parse(logout);
            double hours = (out.toSecondOfDay() - in.toSecondOfDay()) / 3600.0;
            return Math.min(hours, 12.0); // Cap at 12 hours
        } catch (Exception e) {
            return 8.0;
        }
    }

    @Override
    public void handleRecord(String[] record) {
        // Required by BaseCsvService but not used here
    }
}
