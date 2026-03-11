# OOP

## Table of Contents

1. [Project Overview](#project-overview)
2. [Quick Start for Testers](#quick-start-for-testers)
3. [System Objectives](#system-objectives)
4. [Core Branch](#core-branch)
5. [Architecture & Design Principles](#architecture--design-principles)
6. [Project Structure](#project-structure)
7. [Technology Stack](#technology-stack)
8. [Implemented Features](#implemented-features)
9. [Authentication & Security](#authentication--security)
10. [Role-Based Access Control (RBAC)](#role-based-access-control-rbac)
11. [Employee Management](#employee-management)
12. [Attendance Management](#attendance-management)
13. [Payroll Computation](#payroll-computation)
14. [Salary Components & Deductions](#salary-components--deductions)
15. [Leave Management](#leave-management)
16. [Business Rules & System Logic](#business-rules--system-logic)
17. [Database Design](#database-design)
18. [Data Initialization (Seeders)](#data-initialization-seeders)
19. [Running the Application](#running-the-application)
20. [Running Tests](#running-tests)
21. [H2 Database Console](#h2-database-console)

---

# Project Overview

The **oop** is a Java-based desktop application designed to manage human resource operations including:

- Employee records
- Attendance tracking
- Payroll computation
- Leave management
- Role-based system access

The system demonstrates practical implementation of **Object-Oriented Programming (OOP)** and layered software architecture.

Key design principles applied:

- Modular system design
- Separation of concerns
- Domain-driven modeling
- Interface-based programming
- Maintainable and extensible architecture

The system uses an **embedded H2 database** and a **Swing-based desktop interface**.

---

# Quick Start for Testers

For reviewers or testers who want to quickly run the system.

### 1. Run the Application

Using Maven Wrapper (recommended):

Windows

```

.\mvnw.cmd clean install compile exec:java -DskipTests

```

Linux / Mac

```

./mvnw clean compile exec:java -DskipTests

```

---

### 2. Login Credentials

Administrator account:

```

username: admin
password: admin123

```

Employee account format:

```

username: user-{employeeNumber}
password: password123

```

Example:

```

username: user-10001
password: password123

```

Please check the employee records (e.g., employees.csv) to find the appropriate employee numbers for users to log in per role.

For example:

- HR users: test user-10006 through user-10009.
- IT users: test user-10005.
- Payroll users: might be user-10011

---

### 3. Basic Smoke Test

```sh
# DB connectivity
mvn -Dtest=DatabaseConnectivitySmokeTest test

# Basic Employee Smoke Test
mvn -Dtest=EmployeeSmokeTest test

# App Start-up
mvn -Dtest=ApplicationStartupSmokeTest test

```

If these steps work without errors, the system passes smoke testing. Do not run yet the `GeneralSmokeTest`, it is for our TODOs.

---

# System Objectives

The system aims to:

1. Manage employee information securely.
2. Track employee attendance records.
3. Automate payroll computation based on attendance.
4. Provide role-based access control to different modules.
5. Demonstrate strong Object-Oriented Programming practices.

---

# Core Branch

- [ms1](https://github.com/imperionite/oop/tree/ms1) – Core Architecture & OOP Implementation from MS 1

- [ms2-draft](https://github.com/imperionite/oop/tree/ms1-draft) – Major coding sprint for MS 2 (wihout cleanup)

This branch establishes the foundation of the system including:

- Employee class hierarchy
- DAO pattern for persistence
- Service-layer business logic
- Authentication infrastructure
- Swing-based UI framework

Core OOP principles demonstrated:

- Inheritance
- Encapsulation
- Abstraction
- Polymorphism

---

# Architecture & Design Principles

The application follows a **layered architecture**.

## Presentation Layer

Handles user interface and interaction.

Examples:

- `LoginFrame`
- `MainFrame`
- `EmployeeDetailFrame`
- `AttendancePanel`

Responsibilities:

- Rendering the UI
- Collecting user input
- Delegating actions to controllers/services

---

## Controller Layer

Acts as a mediator between the UI and services.

Responsibilities:

- Processing UI requests
- Invoking business logic
- Returning results to the UI

Examples:

- `EmployeeController`
- `PayrollController`

---

## Service Layer

Contains core business logic.

Examples:

- `EmployeeService`
- `PayrollService`
- `AttendanceService`
- `LeaveRequestService`

Responsibilities:

- Payroll computation
- Attendance validation
- Leave request processing
- Employee management logic

---

## Data Access Layer (DAO)

Responsible for persistence operations.

Examples:

- `H2EmployeeDao`
- `H2AttendanceDao`
- `H2UserDao`

Responsibilities:

- Database queries
- CRUD operations
- Entity mapping

---

## Domain Model Layer

Represents core business entities.

Examples:

- `Employee`
- `Attendance`
- `Payslip`
- `LeaveRequest`

---

# Project Structure

Typical directory structure:

```

src
├── controller
├── dao
├── model
├── service
├── infrastructure
├── view
└── resources
├── db
└── config

```

---

# Technology Stack

Programming Language

```

Java (JDK 17+)

```

UI Framework

```

Java Swing

```

Database

```

H2 Embedded Database

```

Build Tool

```

Maven

```

Libraries

- Jackson (JSON parsing)
- H2 JDBC Driver

---

# Implemented Features

The system supports the following core features.

- Authentication system
- Role-based access control
- Employee record management
- Attendance tracking
- Payroll computation
- Leave request management
- Payroll reporting

---

# Authentication & Security

Users must authenticate before accessing the application.

Authentication flow:

1. User enters username and password.
2. Password is hashed using **SHA-256**.
3. Credentials are verified against the `users` table.
4. User role determines accessible modules.

Security features:

- Passwords are hashed
- No plaintext password storage
- Authentication handled through DAO layer

---

# Role-Based Access Control (RBAC)

Roles supported:

- ADMIN
- HR
- PAYROLL
- IT
- EMPLOYEE

| Role     | Manage Employees | View Employees | Payroll Reports | Attendance | Leave |
| -------- | ---------------- | -------------- | --------------- | ---------- | ----- |
| ADMIN    | ✔                | ✔              | ✔               | ✔          | ✔     |
| HR       | ✔                | ✔              | ✖               | ✔          | ✔     |
| PAYROLL  | ✖                | ✔              | ✔               | ✔          | ✖     |
| IT       | ✖                | ✔              | ✖               | ✖          | ✖     |
| EMPLOYEE | ✖                | Own Only       | ✖               | Own Only   | ✔     |

Access control is enforced through:

- UI visibility rules
- Controller-level validation

---

# Employee Management

Primary identifier:

```

employee_number

```

Employee data includes:

- Personal information
- Government identifiers
- Employment details
- Compensation details

All monetary values use **BigDecimal** to ensure financial precision.

---

# Attendance Management

Attendance records track employee working hours.

Each record contains:

- Employee Number
- Date
- Log-in Time
- Log-out Time

Working hours calculation:

```

Duration = LogOutTime − LogInTime

```

---

# Payroll Computation

Payroll is calculated using:

- `PayrollService`
- `PayrollCalculator`

Payroll process:

1. Retrieve attendance records
2. Compute total hours worked
3. Calculate gross salary
4. Apply statutory deductions
5. Generate final net salary

Basic formula:

```

Gross Pay = Hourly Rate × Total Hours Worked

```

---

# Salary Components & Deductions

Statutory deductions:

- SSS
- PhilHealth
- Pag-IBIG
- Withholding Tax

Configuration file:

```

resources/config/contributions.json

```

---

# Leave Management

Leave requests include:

- Employee Number
- Start Date
- End Date
- Leave Type
- Status

Statuses:

```

PENDING
APPROVED
REJECTED

```

Approval authority:

- HR
- Admin

---

# Business Rules & System Logic

Employee Rules

- Employee numbers must be unique.

Attendance Rules

- Log-out must be later than log-in.
- One attendance entry per employee per day.

Leave Rules

- Leave requests cannot overlap existing requests.

Authentication Rules

- Passwords stored only as hashed values.

---

# Database Design

The system uses an **embedded H2 in-memory database**.

Schema file:

```

resources/db/schema.sql

```

Main tables:

```

employees
attendance
users
leave_requests

```

The database resets when the application stops.

---

# Data Initialization (Seeders)

Seeder method:

```

H2UserDao.initializeCredentialsFromCSV()

```

Default administrator account:

```

username: admin
password: admin123

```

Generated employee accounts:

```

username: user-{employeeNumber}
password: password123

```

Example:

```

user-10001

```

---

# Running the Application

## Using Maven Wrapper (Recommended)

Windows

```

.\mvnw.cmd clean install compile exec:java -DskipTests
```

Linux / Mac

```

./mvnw clean compile exec:java -DskipTests

```

---

## Using System Maven

```

mvn clean compile exec:java -DskipTests

```

---

# Running Tests

Tests are located in:

```

src/test/java

```

## Run All Tests

Using Maven Wrapper:

```sh
# some of the test are not yet developed, better to run specific test class
./mvnw test

```

Windows:

```sh
# some of the test are not yet developed, better to run specific test class
.\mvnw.cmd test

```

Using Maven:

```sh
# some of the test are not yet developed, better to run specific test class
mvn test

```

---

## Run a Specific Test Class

Example:

```

mvn -Dtest=DatabaseConnectivitySmokeTest test

```

---

## Run a Single Test Method

Example:

```

mvn -Dtest=DatabaseConnectivitySmokeTest test

```

Test results are generated in:

```

target/surefire-reports

```

---

# H2 Database Console

Access URL:

```

[http://localhost:8082](http://localhost:8082)

```

Connection settings:

JDBC URL

```

jdbc:h2:mem:payroll

```

User

```

sa

```

Password

```

(blank)

```
