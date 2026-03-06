package com.motorph.oop.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import com.motorph.oop.dao.CustomAttendanceDaoImpl;
import com.motorph.oop.model.Attendance;

public class AttendanceService {
    
    private CustomAttendanceDaoImpl attendanceDao;
    
    // Constructor with default DAO
    public AttendanceService() {
        this.attendanceDao = new CustomAttendanceDaoImpl();
    }
    
    public AttendanceService(CustomAttendanceDaoImpl attendanceDao) {
        this.attendanceDao = attendanceDao;
    }
    
    /**
     * Records attendance with form-based input (manual entry)
     * @param employeeNumber The employee ID
     * @param date The attendance date
     * @param timeIn Time in
     * @param timeOut Time out
     * @return Status message with result
     */
    public String recordAttendance(String employeeNumber, LocalDate date, 
                                    LocalTime timeIn, LocalTime timeOut) {
        // Validate input
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            return "ERROR: Employee number is required";
        }
        
        if (date == null || timeIn == null || timeOut == null) {
            return "ERROR: Date, Time In, and Time Out are all required";
        }
        
        // Validate time order
        if (timeOut.isBefore(timeIn)) {
            return "ERROR: Time Out cannot be earlier than Time In";
        }
        
        // Validate minimum 1-hour gap
        long minutesBetween = Duration.between(timeIn, timeOut).toMinutes();
        if (minutesBetween < 60) {
            return "ERROR: Minimum work duration is 1 hour (60 minutes)";
        }
        
        // Check for existing attendance on the same date
        Attendance existing = attendanceDao.findTodayAttendance(employeeNumber, date);
        
        if (existing != null) {
            return "ERROR: Attendance record already exists for " + date + 
                   ". You cannot have multiple entries on the same day.";
        }
        
        // Create and save new attendance record
        Attendance newAttendance = new Attendance(employeeNumber, date, timeIn, timeOut);
        attendanceDao.save(newAttendance);
        
        double hoursWorked = newAttendance.getTotalHours();
        return String.format("SUCCESS: Attendance recorded for %s. Hours worked: %.2f", 
                date, hoursWorked);
    }
    
    /**
     * Records time-in for an employee 
     * @param employeeNumber The employee ID
     * @return Status message with result
     */
    public String timeIn(String employeeNumber) {
        // Validate input
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            return "ERROR: Employee number is required";
        }
        
        LocalDate today = LocalDate.now();
        Attendance todayRecord = attendanceDao.findTodayAttendance(employeeNumber, today);
        
        // Check if already timed in
        if (todayRecord != null) {
            if (todayRecord.getLogOut() == null) {
                return "ERROR: You are already logged in today. Please log out first.";
            } else {
                return "ERROR: You have already completed your attendance for today.";
            }
        }
        
        // Create new attendance record with current time
        LocalTime currentTime = LocalTime.now();
        Attendance newAttendance = new Attendance(employeeNumber, currentTime);
        attendanceDao.save(newAttendance);
        
        return String.format("SUCCESS: Time-in recorded at %s for employee %s", 
                currentTime, employeeNumber);
    }
    
    /**
     * Records time-out for an employee 
     * @param employeeNumber The employee ID
     * @return Status message with result and hours worked
     */
    public String timeOut(String employeeNumber) {
        // Validate input
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            return "ERROR: Employee number is required";
        }
        
        LocalDate today = LocalDate.now();
        Attendance todayRecord = attendanceDao.findTodayAttendance(employeeNumber, today);
        
        // Check if timed in
        if (todayRecord == null) {
            return "ERROR: No time-in record found for today. Please log in first.";
        }
        
        if (todayRecord.getLogOut() != null) {
            return "ERROR: You have already logged out today.";
        }
        
        // Set logout time to current time
        LocalTime currentTime = LocalTime.now();
        todayRecord.setLogOut(currentTime);
        attendanceDao.update(todayRecord);
        
        // Calculate hours worked
        double hoursWorked = calculateDailyHours(todayRecord);
        
        return String.format("SUCCESS: Time-out recorded at %s. Hours worked: %.2f", 
                currentTime, hoursWorked);
    }
    
    /**
     * Gets today's attendance status for an employee
     * @param employeeNumber The employee ID
     * @return Status description
     */
    public String getTodayStatus(String employeeNumber) {
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            return "Unknown";
        }
        
        LocalDate today = LocalDate.now();
        Attendance todayRecord = attendanceDao.findTodayAttendance(employeeNumber, today);
        
        if (todayRecord == null) {
            return "Not Timed In";
        } else if (todayRecord.getLogOut() == null) {
            return "Timed In at " + todayRecord.getLogIn();
        } else {
            return String.format("Completed (%.2f hrs)", calculateDailyHours(todayRecord));
        }
    }
    
    /**
     * Gets attendance history based on user role
     * @param employeeNumber The employee ID (for employees)
     * @param userRole The user's role (HR/PAYROLL/ADMIN can see all)
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceHistory(String employeeNumber, String userRole) {
        if (userRole == null) {
            return List.of();
        }
        
        String role = userRole.toUpperCase();
        
        // HR, PAYROLL, and ADMIN can see all attendance records
        if (role.equals("HR") || role.equals("PAYROLL") || role.equals("ADMIN")) {
            return attendanceDao.getAllAttendance();
        } else {
            // Regular employees can only see their own records
            if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
                return List.of();
            }
            return attendanceDao.getAttendanceByEmployee(employeeNumber);
        }
    }
    
    /**
     * Gets all attendance records (for Admin/HR)
     * @return List of all attendance records
     */
    public List<Attendance> getAllAttendanceRecords() {
        return attendanceDao.getAllAttendance();
    }
    
    /**
     * Gets attendance records filtered by month and year
     * @param employeeNumber The employee ID (null for all employees)
     * @param month Month (1-12, null for all months)
     * @param year Year (null for all years)
     * @return Filtered list of attendance records
     */
    public List<Attendance> getAttendanceByMonthYear(String employeeNumber, 
                                                      Integer month, Integer year) {
        List<Attendance> allRecords;
        
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            allRecords = attendanceDao.getAllAttendance();
        } else {
            allRecords = attendanceDao.getAttendanceByEmployee(employeeNumber);
        }
        
        return allRecords.stream()
            .filter(a -> month == null || a.getDate().getMonthValue() == month)
            .filter(a -> year == null || a.getDate().getYear() == year)
            .collect(Collectors.toList());
    }
    
    /**
     * Calculates total billable hours from a list of attendance records
     * Includes overtime calculation (1.25x for hours beyond 8)
     * @param records List of attendance records
     * @return Total billable hours rounded to 2 decimal places
     */
    public double calculateTotalHours(List<Attendance> records) {
        if (records == null || records.isEmpty()) {
            return 0.0;
        }
        
        double totalBillableHours = 0.0;
        
        for (Attendance record : records) {
            totalBillableHours += calculateDailyBillableHours(record);
        }
        
        return Math.round(totalBillableHours * 100.0) / 100.0;
    }
    
    /**
     * Calculates hours worked for a single day (raw hours)
     * @param record Single attendance record
     * @return Hours worked, or 0 if incomplete
     */
    public double calculateDailyHours(Attendance record) {
        if (record == null || record.getLogIn() == null || record.getLogOut() == null) {
            return 0.0;
        }
        
        Duration duration = Duration.between(record.getLogIn(), record.getLogOut());
        double rawHours = duration.toMinutes() / 60.0;
        
        return rawHours > 0 ? rawHours : 0.0;
    }
    
    /**
     * Calculates billable hours for a single day
     * Applies: 1-hour unpaid break for shifts > 5 hours
     *          Regular hours up to 8, overtime at 1.25x
     * @param record Single attendance record
     * @return Billable hours for the day
     */
    public double calculateDailyBillableHours(Attendance record) {
        if (record == null || record.getLogIn() == null || record.getLogOut() == null) {
            return 0.0;
        }
        
        Duration duration = Duration.between(record.getLogIn(), record.getLogOut());
        double rawHours = duration.toMinutes() / 60.0;
        
        if (rawHours < 0) return 0.0;
        
        // 1. Mandatory 1-hour unpaid break deduction for shifts > 5 hours
        double netHours = (rawHours > 5.0) ? (rawHours - 1.0) : rawHours;
        
        // 2. Separate Regular vs Overtime (Over 8 hours)
        double dailyRegular = Math.min(netHours, 8.0);
        double dailyOvertime = Math.max(0.0, netHours - 8.0);
        
        // Overtime is paid at 125% of hourly rate
        return dailyRegular + (dailyOvertime * 1.25);
    }
    
    /**
     * Gets attendance records for payroll processing within a date range
     * @param employeeNumber The employee ID (can be null for all employees)
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return List of attendance records in the date range
     */
    public List<Attendance> getAttendanceForPayroll(String employeeNumber, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return List.of();
        }
        
        List<Attendance> allRecords = attendanceDao.getAttendanceByDateRange(startDate, endDate);
        
        // If specific employee requested, filter by employee
        if (employeeNumber != null && !employeeNumber.trim().isEmpty()) {
            return allRecords.stream()
                    .filter(a -> employeeNumber.equals(a.getEmployeeNumber()))
                    .collect(Collectors.toList());
        }
        
        return allRecords;
    }
    
    /**
     * Validates if an employee has completed attendance for a specific date
     * @param employeeNumber The employee ID
     * @param date The date to check
     * @return true if attendance is complete (both time-in and time-out)
     */
    public boolean hasCompleteAttendance(String employeeNumber, LocalDate date) {
        if (employeeNumber == null || date == null) {
            return false;
        }
        
        Attendance record = attendanceDao.findTodayAttendance(employeeNumber, date);
        return record != null && record.getLogIn() != null && record.getLogOut() != null;
    }
    
    /**
     * Validates if an employee can create attendance for a specific date
     * @param employeeNumber The employee ID
     * @param date The date to check
     * @return true if attendance can be created
     */
    public boolean canCreateAttendance(String employeeNumber, LocalDate date) {
        if (employeeNumber == null || date == null) {
            return false;
        }
        
        Attendance existing = attendanceDao.findTodayAttendance(employeeNumber, date);
        return existing == null;
    }
    
    /**
     * Gets attendance summary for a specific period
     * @param employeeNumber The employee ID
     * @param month Month (1-12, 0 for all months)
     * @param year Year (0 for all years)
     * @return Summary statistics
     */
    public AttendanceSummary getMonthlySummary(String employeeNumber, int month, int year) {
        List<Attendance> records;
        
        if (month > 0 && year > 0) {
            records = getAttendanceByMonthYear(employeeNumber, month, year);
        } else if (month > 0) {
            records = getAttendanceByMonthYear(employeeNumber, month, null);
        } else if (year > 0) {
            records = getAttendanceByMonthYear(employeeNumber, null, year);
        } else {
            records = getAttendanceHistory(employeeNumber, "EMPLOYEE");
        }
        
        long totalDays = records.size();
        long completeDays = records.stream()
                .filter(Attendance::isComplete)
                .count();
        double totalHours = calculateTotalHours(records);
        double regularHours = records.stream()
                .mapToDouble(this::calculateDailyRegularHours)
                .sum();
        double overtimeHours = records.stream()
                .mapToDouble(this::calculateDailyOvertimeHours)
                .sum();
        double rawHours = records.stream()
                .mapToDouble(this::calculateDailyHours)
                .sum();
        
        return new AttendanceSummary(totalDays, completeDays, rawHours, totalHours, 
                                      regularHours, overtimeHours);
    }
    
    /**
     * Gets attendance summary for all employees
     * @param month Month (1-12, 0 for all months)
     * @param year Year (0 for all years)
     * @return Summary statistics for all employees
     */
    public AttendanceSummary getAllEmployeesSummary(int month, int year) {
        List<Attendance> allRecords = attendanceDao.getAllAttendance();
        
        List<Attendance> filteredRecords = allRecords.stream()
            .filter(a -> month == 0 || a.getDate().getMonthValue() == month)
            .filter(a -> year == 0 || a.getDate().getYear() == year)
            .collect(Collectors.toList());
        
        long totalDays = filteredRecords.size();
        long completeDays = filteredRecords.stream()
                .filter(Attendance::isComplete)
                .count();
        double totalHours = calculateTotalHours(filteredRecords);
        double regularHours = filteredRecords.stream()
                .mapToDouble(this::calculateDailyRegularHours)
                .sum();
        double overtimeHours = filteredRecords.stream()
                .mapToDouble(this::calculateDailyOvertimeHours)
                .sum();
        double rawHours = filteredRecords.stream()
                .mapToDouble(this::calculateDailyHours)
                .sum();
        
        // Get unique employees
        long uniqueEmployees = filteredRecords.stream()
                .map(Attendance::getEmployeeNumber)
                .distinct()
                .count();
        
        return new AttendanceSummary(uniqueEmployees, totalDays, completeDays, 
                                      rawHours, totalHours, regularHours, overtimeHours);
    }
    
    // Helper method for regular hours calculation
    private double calculateDailyRegularHours(Attendance record) {
        if (!record.isComplete()) return 0.0;
        return Math.min(record.getTotalHours(), 8.0);
    }
    
    // Helper method for overtime hours calculation
    private double calculateDailyOvertimeHours(Attendance record) {
        if (!record.isComplete()) return 0.0;
        return Math.max(0.0, record.getTotalHours() - 8.0);
    }
    
    /**
     * Inner class for attendance summary
     */
    public static class AttendanceSummary {
        private final long uniqueEmployees;
        private final long totalDays;
        private final long completeDays;
        private final double rawHours;
        private final double totalHours;
        private final double regularHours;
        private final double overtimeHours;
        
        // Constructor for single employee
        public AttendanceSummary(long totalDays, long completeDays, double rawHours,
                                  double totalHours, double regularHours, double overtimeHours) {
            this.uniqueEmployees = 1;
            this.totalDays = totalDays;
            this.completeDays = completeDays;
            this.rawHours = rawHours;
            this.totalHours = totalHours;
            this.regularHours = regularHours;
            this.overtimeHours = overtimeHours;
        }
        
        // Constructor for all employees
        public AttendanceSummary(long uniqueEmployees, long totalDays, long completeDays,
                                  double rawHours, double totalHours, double regularHours, 
                                  double overtimeHours) {
            this.uniqueEmployees = uniqueEmployees;
            this.totalDays = totalDays;
            this.completeDays = completeDays;
            this.rawHours = rawHours;
            this.totalHours = totalHours;
            this.regularHours = regularHours;
            this.overtimeHours = overtimeHours;
        }
        
        // Getters
        public long getUniqueEmployees() { return uniqueEmployees; }
        public long getTotalDays() { return totalDays; }
        public long getCompleteDays() { return completeDays; }
        public double getRawHours() { return rawHours; }
        public double getTotalHours() { return totalHours; }
        public double getRegularHours() { return regularHours; }
        public double getOvertimeHours() { return overtimeHours; }
        
        @Override
        public String toString() {
            if (uniqueEmployees > 1) {
                return String.format(
                    "Employees with Records: %d\n" +
                    "Total Records: %d\n" +
                    "Complete Records: %d\n" +
                    "Incomplete Records: %d\n" +
                    "Raw Hours: %.2f\n" +
                    "Billable Hours: %.2f\n" +
                    "Regular Hours: %.2f\n" +
                    "Overtime Hours: %.2f\n" +
                    "Average Hours/Record: %.2f",
                    uniqueEmployees, totalDays, completeDays, (totalDays - completeDays),
                    rawHours, totalHours, regularHours, overtimeHours,
                    totalDays > 0 ? totalHours / totalDays : 0
                );
            } else {
                return String.format(
                    "Total Days: %d\n" +
                    "Complete Days: %d\n" +
                    "Incomplete Days: %d\n" +
                    "Raw Hours: %.2f\n" +
                    "Billable Hours: %.2f\n" +
                    "Regular Hours: %.2f\n" +
                    "Overtime Hours: %.2f\n" +
                    "Average Hours/Day: %.2f",
                    totalDays, completeDays, (totalDays - completeDays),
                    rawHours, totalHours, regularHours, overtimeHours,
                    totalDays > 0 ? totalHours / totalDays : 0
                );
            }
        }
    }
}