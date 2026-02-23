package com.motorph.oop.infrastructure;

import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;

import java.io.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseSeeder {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    public static void seedAllData() {
        // System.out.println("Full CSV → H2 seeding...");

        try {
            clearTables();
            seedEmployees();
            seedAttendance();
            System.out.println("Seeding complete!");
            System.out.println("🌐 H2 Console: " + H2DatabaseManager.getWebConsoleUrl());
        } catch (Exception e) {
            System.err.println("❌ Seeding failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void clearTables() throws SQLException {
        try (Connection conn = H2DatabaseManager.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM attendance");
            stmt.execute("DELETE FROM users");
            stmt.execute("DELETE FROM employees");
            System.out.println("🧹 Tables cleared");
        }
    }

    private static void seedEmployees() throws IOException {
        List<Employee> employees = new ArrayList<>();
        H2EmployeeDao h2Dao = new H2EmployeeDao();

        try (InputStream is = DatabaseSeeder.class.getClassLoader()
                .getResourceAsStream("employees.csv");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            reader.readLine(); // Skip header
            String line;
            int count = 0;

            while ((line = reader.readLine()) != null) {
                // FIXED: Proper CSV parsing with quoted fields
                String[] fields = parseCSVLine(line);
                if (fields.length >= 19) {
                    Employee emp = mapCSVToEmployee(fields);
                    h2Dao.addEmployee(emp);
                    employees.add(emp);
                    count++;
                }
            }
            System.out.println("Employees seeded: " + count + "/" + employees.size());
        }
    }

    private static void seedAttendance() throws Exception {
        try (Connection conn = H2DatabaseManager.getConnection();
                InputStream is = DatabaseSeeder.class.getClassLoader()
                        .getResourceAsStream("attendance.csv");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            if (is == null) {
                System.err.println("attendance.csv NOT FOUND!");
                return;
            }

            // Skip header if exists
            reader.readLine();

            conn.setAutoCommit(false);
            String sql = """
                        INSERT INTO attendance (employee_number, date, log_in, log_out)
                        VALUES (?, ?, ?, ?)
                    """;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                String line;
                int count = 0;
                int errors = 0;

                while ((line = reader.readLine()) != null) {
                    try {
                        String[] fields = parseCSVLine(line);

                        if (fields.length >= 6) {
                            String empNum = fields[0].trim();
                            String dateStr = fields[3].trim();
                            String timeIn = fields[4].trim();
                            String timeOut = fields[5].trim();

                            // Parse MM/dd/yyyy → yyyy-MM-dd
                            LocalDate date = LocalDate.parse(dateStr,
                                    DateTimeFormatter.ofPattern("MM/dd/yyyy"));

                            // Parse HH:mm → HH:mm:ss
                            LocalTime logIn = LocalTime.parse(timeIn + ":00",
                                    DateTimeFormatter.ofPattern("HH:mm:ss"));
                            LocalTime logOut = LocalTime.parse(timeOut + ":00",
                                    DateTimeFormatter.ofPattern("HH:mm:ss"));

                            pstmt.setString(1, empNum);
                            pstmt.setDate(2, java.sql.Date.valueOf(date));
                            pstmt.setTime(3, java.sql.Time.valueOf(logIn));
                            pstmt.setTime(4, java.sql.Time.valueOf(logOut));
                            pstmt.addBatch();
                            count++;
                        }
                    } catch (Exception e) {
                        errors++;
                        System.err.println("Skip: " + line + " | Error: " + e.getMessage());
                    }
                }
                pstmt.executeBatch();
                conn.commit();
                System.out.println("Attendance: " + count + " seeded | " + errors + " skipped");
            }
        }
    }

    // FIXED: Proper CSV parser handles quotes/commas
    private static String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(field.toString().trim());
                field = new StringBuilder();
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString().trim());
        return fields.toArray(new String[0]);
    }

    private static Employee mapCSVToEmployee(String[] fields) {

        Employee emp = new Employee();

        try {
            emp.setEmployeeNumber(fields[0].trim());
            emp.setLastName(fields[1].trim());
            emp.setFirstName(fields[2].trim());

            if (fields.length > 3 && !fields[3].trim().isEmpty()) {
                emp.setBirthday(LocalDate.parse(fields[3].trim(), DATE_FORMAT));
            }

            emp.setAddress(fields.length > 4 ? fields[4].trim() : "");
            emp.setPhoneNumber(fields.length > 5 ? fields[5].trim() : "");
            emp.setSssNumber(fields.length > 6 ? fields[6].trim() : "");
            emp.setPhilhealthNumber(fields.length > 7 ? fields[7].trim() : "");
            emp.setTinNumber(fields.length > 8 ? fields[8].trim() : "");
            emp.setPagibigNumber(fields.length > 9 ? fields[9].trim() : "");
            emp.setStatus(fields.length > 10 ? fields[10].trim() : "Probationary");
            emp.setPosition(fields.length > 11 ? fields[11].trim() : "");
            emp.setSupervisor(fields.length > 12 ? fields[12].trim() : "");
            emp.setBasicSalary(parseDecimal(fields.length > 13 ? fields[13] : "0"));
            emp.setRiceSubsidy(parseDecimal(fields.length > 14 ? fields[14] : "0"));
            emp.setPhoneAllowance(parseDecimal(fields.length > 15 ? fields[15] : "0"));
            emp.setClothingAllowance(parseDecimal(fields.length > 16 ? fields[16] : "0"));
            emp.setGrossSemiMonthly(parseDecimal(fields.length > 17 ? fields[17] : "0"));
            emp.setHourlyRate(parseDecimal(fields.length > 18 ? fields[18] : "0"));

        } catch (Exception e) {
            System.err.println("Error mapping employee: " + String.join(",", fields));
        }

        return emp;
    }

    private static BigDecimal parseDecimal(String value) {
        try {
            return value != null && !value.trim().isEmpty() ? new BigDecimal(value.trim().replaceAll("[^0-9.-]", ""))
                    : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
