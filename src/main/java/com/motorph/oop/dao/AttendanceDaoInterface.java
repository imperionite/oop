package com.motorph.oop.dao;

import com.motorph.oop.model.Attendance;
import java.util.List;

public interface AttendanceDaoInterface {
    List<Attendance> getAllAttendance();
    List<Attendance> getAttendanceByEmployee(String employeeNumber);
}
