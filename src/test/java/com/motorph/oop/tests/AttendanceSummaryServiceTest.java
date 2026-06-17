package com.motorph.oop.tests;

import com.motorph.oop.dao.AttendanceDaoInterface;
import com.motorph.oop.model.Attendance;
import com.motorph.oop.service.AttendanceSummaryService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceSummaryServiceTest {

    @Mock
    private AttendanceDaoInterface attendanceDao;

    @InjectMocks
    private AttendanceSummaryService service;

    @Test
    void shouldCalculateTotalHoursForMonth() {

        Attendance a1 = new Attendance(
                "10001",
                LocalDate.of(2026, 1, 5),
                LocalTime.of(8, 0),
                LocalTime.of(16, 0) // 8 hours
        );

        Attendance a2 = new Attendance(
                "10001",
                LocalDate.of(2026, 1, 6),
                LocalTime.of(8, 0),
                LocalTime.of(16, 0) // 8 hours
        );

        when(attendanceDao.getAllAttendance()).thenReturn(List.of(a1, a2));

        double result = service.getTotalHoursForMonth("10001", 1);

        assertEquals(16.0, result);
    }

    @Test
    void shouldCalculateTotalHoursForYear() {

        Attendance a1 = new Attendance(
                "10001",
                LocalDate.of(2026, 1, 5),
                LocalTime.of(8, 0),
                LocalTime.of(16, 0) // 8 hours
        );

        Attendance a2 = new Attendance(
                "10001",
                LocalDate.of(2025, 1, 5),
                LocalTime.of(8, 0),
                LocalTime.of(16, 0) // 8 hours
        );

        when(attendanceDao.getAllAttendance()).thenReturn(List.of(a1, a2));

        double result = service.getTotalHoursForYear("10001", 2026);

        assertEquals(8.0, result);
    }

    @Test
    void shouldReturnZeroWhenNoRecords() {

        when(attendanceDao.getAllAttendance()).thenReturn(List.of());

        double result = service.getTotalHoursForMonth("10001", 1);

        assertEquals(0.0, result);
    }
}