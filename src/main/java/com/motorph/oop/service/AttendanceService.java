package com.motorph.oop.service;

import com.motorph.oop.model.Attendance;

import java.time.Duration;
import java.util.List;

public class AttendanceService {

    public double calculateTotalHours(List<Attendance> records) {
        double totalBillableHours = 0;

        for (Attendance record : records) {
            if (record.getLogIn() != null && record.getLogOut() != null) {
                Duration duration = Duration.between(record.getLogIn(), record.getLogOut());
                double rawHours = duration.toMinutes() / 60.0;

                if (rawHours < 0) continue;

                // 1. Mandatory 1-hour unpaid break deduction for shifts > 5 hours
                double netHours = (rawHours > 5.0) ? (rawHours - 1.0) : rawHours;

                // 2. Separate Regular vs Overtime (Over 8 hours)
                double dailyRegular = Math.min(netHours, 8.0);
                double dailyOvertime = Math.max(0, netHours - 8.0);

                // Rationale: Overtime is typically paid at 125% of the hourly rate.
                // We convert OT hours into "equivalent regular hours" for simpler math:
                // Equivalent = Regular + (OT * 1.25)
                totalBillableHours += dailyRegular + (dailyOvertime * 1.25);
            }
        }
        return totalBillableHours;
    }
}