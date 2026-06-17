package com.motorph.oop.tests;

import com.motorph.oop.model.Attendance;
import com.motorph.oop.service.AttendanceService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AttendanceServiceTest {

    private final AttendanceService service = new AttendanceService();

    @Test
    void calculateWorkHoursReturnsCorrectValue() {
        LocalTime in = LocalTime.of(9, 0);
        LocalTime out = LocalTime.of(17, 0);

        double result = service.calculateWorkHours(in, out);

        assertEquals(8.0, result);
    }

    @Test
    void calculateWorkHoursHandlesPartialHours() {
        LocalTime in = LocalTime.of(9, 0);
        LocalTime out = LocalTime.of(17, 30);

        double result = service.calculateWorkHours(in, out);

        assertEquals(8.5, result);
    }

    @Test
    void calculateTotalHoursSumsAllRecords() {
        Attendance record1 = mock(Attendance.class);
        Attendance record2 = mock(Attendance.class);

        when(record1.getTotalHours()).thenReturn(8.0);
        when(record2.getTotalHours()).thenReturn(7.5);

        List<Attendance> records = List.of(record1, record2);

        double result = service.calculateTotalHours(records);

        assertEquals(15.5, result);
    }

    @Test
    void calculateTotalHoursReturnsZeroForEmptyList() {
        List<Attendance> records = List.of();

        double result = service.calculateTotalHours(records);

        assertEquals(0.0, result);
    }

    @Test
    void getAttendanceStatusReturnsOvertimeWhenOverEightHours() {
        Attendance attendance = mock(Attendance.class);
        when(attendance.getTotalHours()).thenReturn(9.0);

        String result = service.getAttendanceStatus(attendance);

        assertEquals("Overtime", result);
    }

    @Test
    void getAttendanceStatusReturnsUndertimeWhenUnderEightHours() {
        Attendance attendance = mock(Attendance.class);
        when(attendance.getTotalHours()).thenReturn(7.0);

        String result = service.getAttendanceStatus(attendance);

        assertEquals("Undertime", result);
    }

    @Test
    void getAttendanceStatusReturnsCompleteWhenExactlyEightHours() {
        Attendance attendance = mock(Attendance.class);
        when(attendance.getTotalHours()).thenReturn(8.0);

        String result = service.getAttendanceStatus(attendance);

        assertEquals("Complete", result);
    }

    @Test
    void recordAttendanceReturnsErrorWhenTimeOutBeforeTimeIn() {
        String employeeId = "10001";
        LocalDate date = LocalDate.of(2026, 6, 16);
        LocalTime timeIn = LocalTime.of(17, 0);
        LocalTime timeOut = LocalTime.of(9, 0);

        String result = service.recordAttendance(employeeId, date, timeIn, timeOut);

        assertEquals("Time out cannot be before time in.", result);
    }
}
