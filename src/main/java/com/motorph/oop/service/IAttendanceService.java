package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import java.time.LocalDate;

/**
 * Attendance processing contract for payroll hour computation.
 */
public interface IAttendanceService {

    double calculateHoursForPeriod(Employee emp, LocalDate startDate, LocalDate endDate);

    double calculateHoursForCurrentPeriod(Employee emp);

    double getTotalHoursForMonth(String empId, String monthYear);
}
