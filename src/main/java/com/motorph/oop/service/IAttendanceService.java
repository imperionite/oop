package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import java.time.LocalDate;

/**
 * Interface defining the contract for employee attendance processing.
 *
 * Responsibilities:
 * - Calculate total work hours for employees over different periods
 * - Support payroll computations based on attendance data
 *
 * Implementers are expected to:
 * - Filter attendance records based on employee and date range
 * - Aggregate valid work hours correctly
 * - Handle different payroll periods (current, monthly, custom range)
 */
public interface IAttendanceService {

    /**
     * Calculate the total number of hours worked by an employee
     * within a specific date range.
     *
     * Responsibilities:
     * - Use the provided Employee object as the source of attendance records
     * - Include only records between startDate and endDate (inclusive)
     * - Sum up daily work hours according to company rules
     *
     * @param emp       the employee whose attendance is being calculated
     * @param startDate the beginning of the period
     * @param endDate   the end of the period
     * @return total hours worked in the specified period
     */
    double calculateHoursForPeriod(Employee emp, LocalDate startDate, LocalDate endDate);

    /**
     * Calculate the total number of hours worked by an employee
     * for the current payroll period.
     *
     * Responsibilities:
     * - Determine the current payroll period using system date or payroll rules
     * - Optionally reuse calculateHoursForPeriod(...) for the computation
     * - Return the total hours worked in the current payroll period
     *
     * @param emp the employee whose attendance is being calculated
     * @return total hours worked in the current payroll period
     */
    double calculateHoursForCurrentPeriod(Employee emp);

    /**
     * Retrieve the total number of hours worked by an employee
     * for a specific month and year.
     *
     * Responsibilities:
     * - Convert the monthYear string (e.g., "2024-01") into start and end dates
     * - Use the employee ID to retrieve relevant attendance records
     * - Aggregate all valid work hours for that month
     *
     * @param empId     the unique identifier of the employee
     * @param monthYear the target month and year (format: "YYYY-MM")
     * @return total hours worked for the specified month
     */
    double getTotalHoursForMonth(String empId, String monthYear);
}
