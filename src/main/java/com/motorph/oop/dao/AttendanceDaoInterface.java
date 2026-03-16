package com.motorph.oop.dao;

import com.motorph.oop.model.Attendance;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceDaoInterface {

    List<Attendance> getAllAttendance();

    List<Attendance> getAttendanceByEmployee(String employeeNumber);

    Attendance findTodayAttendance(String employeeNumber, LocalDate date);

    List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate);

    void saveAttendance(Attendance attendance);

    void updateAttendance(Attendance attendance);

    void deleteAttendanceByEmployee(String employeeNumber);
}