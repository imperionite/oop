package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.RegularEmployee;
import java.io.BufferedReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Calculates employee attendance hours by reading attendance.csv.
 * Supports custom date ranges, current payroll period, and monthly totals.
 */
public class AttendanceServiceImpl extends BaseCsvService implements IAttendanceService {

    private static final String ATTENDANCE_FILE = "attendance.csv";

    // Date format in CSV: MM/dd/yyyy (e.g., 06/03/2024)
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    // Time format in CSV: HH:mm (e.g., 08:59)
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Calculates total hours worked by an employee between startDate and endDate (inclusive).
     * Reads attendance.csv, filters by employee and date range, then sums up daily hours.
     */
    @Override
    public double calculateHoursForPeriod(Employee emp, LocalDate startDate, LocalDate endDate) {
        double totalHours = 0.0;

        try (BufferedReader reader = getReader(ATTENDANCE_FILE)) {
            String line;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                // Skip header row
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                String empNumber = parts[0].trim();
                String dateStr = parts[3].trim();
                String login = parts[4].trim();
                String logout = parts[5].trim();

                // Only process records for this employee
                if (!empNumber.equals(emp.getEmployeeNumber())) continue;

                // Check if date is within the range (inclusive)
                LocalDate recordDate = LocalDate.parse(dateStr, DATE_FORMAT);
                if (recordDate.isBefore(startDate) || recordDate.isAfter(endDate)) continue;

                // Add this day's hours to total
                totalHours += calculateDailyHours(login, logout);
            }
        } catch (Exception e) {
            System.out.println("Error reading attendance file: " + e.getMessage());
        }

        return totalHours;
    }

    /**
     * Calculates hours worked for the current semi-monthly payroll period.
     * Period 1: 1st to 15th of the month
     * Period 2: 16th to last day of the month
     */
    @Override
    public double calculateHoursForCurrentPeriod(Employee emp) {
        LocalDate today = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;

        if (today.getDayOfMonth() <= 15) {
            // First half of the month
            startDate = today.withDayOfMonth(1);
            endDate = today.withDayOfMonth(15);
        } else {
            // Second half of the month
            startDate = today.withDayOfMonth(16);
            endDate = today.withDayOfMonth(1).plusMonths(1).minusDays(1);
        }

        return calculateHoursForPeriod(emp, startDate, endDate);
    }

    /**
     * Calculates total hours worked for a specific month.
     * @param empId the employee number (e.g., "10001")
     * @param monthYear month and year in "YYYY-MM" format (e.g., "2024-06")
     */
    @Override
    public double getTotalHoursForMonth(String empId, String monthYear) {
        // Parse "YYYY-MM" into year and month
        String[] parts = monthYear.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);

        // Get first and last day of the month
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        // Create a temporary RegularEmployee object with just the ID
        RegularEmployee tempEmp = new RegularEmployee();
        tempEmp.setEmployeeNumber(empId);

        return calculateHoursForPeriod(tempEmp, startDate, endDate);
    }

    /**
     * Calculates hours worked in a single day from login and logout times.
     * Returns 0 if times are invalid or missing.
     */
    private double calculateDailyHours(String login, String logout) {
        try {
            LocalTime loginTime = LocalTime.parse(login, TIME_FORMAT);
            LocalTime logoutTime = LocalTime.parse(logout, TIME_FORMAT);

            // Calculate difference in hours as decimal (e.g., 9.5 = 9 hours 30 minutes)
            double hours = (logoutTime.toSecondOfDay() - loginTime.toSecondOfDay()) / 3600.0;

            return hours > 0 ? hours : 0.0;
        } catch (Exception e) {
            // Invalid time data, return 0
            return 0.0;
        }
    }

    /**
     * Required by BaseCsvService. Not used in this implementation.
     */
    @Override
    public void handleRecord(String[] record) {
        // Not needed - we process records directly in calculateHoursForPeriod
    }
}
