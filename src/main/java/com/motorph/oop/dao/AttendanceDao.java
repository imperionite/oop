package com.motorph.oop.dao;

import com.motorph.oop.model.Attendance;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.InputStreamReader;
import java.io.Reader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDao {
    private static final String FILE_NAME = "/attendance.csv";

    // Define the formats found in your CSV
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public List<Attendance> getAllAttendance() {
        List<Attendance> records = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .build();

        try (Reader reader = new InputStreamReader(getClass().getResourceAsStream(FILE_NAME));
                CSVParser csvParser = new CSVParser(reader, format)) {

            for (CSVRecord record : csvParser) {
                records.add(mapToAttendance(record));
            }

        } catch (Exception e) {
            System.err.println("Error reading attendance.csv: " + e.getMessage());
        }
        return records;
    }

    private Attendance mapToAttendance(CSVRecord record) {
        String id = record.get(0);

        // Parse the Date and Times using our formatters
        LocalDate date = LocalDate.parse(record.get(3), dateFormatter);
        LocalTime logIn = LocalTime.parse(record.get(4), timeFormatter);
        LocalTime logOut = LocalTime.parse(record.get(5), timeFormatter);

        return new Attendance(id, date, logIn, logOut);
    }
}