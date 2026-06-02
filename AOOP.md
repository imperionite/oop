# Advanced Object-Oriented Programming Documentation

## MotorPH Payroll and HRIS

This document expands the existing `README.md` into a more detailed Advanced Object-Oriented Programming (AOOP) reference for the MotorPH Payroll project. It explains the current architecture, object-oriented design choices, persistence responsibilities, implemented modules, system rules, and areas for future improvement.

The project is a Java desktop application that manages employee records, attendance, payroll calculation, leave requests, authentication, and role-based access control. It uses Java Swing for the user interface and an embedded H2 database for runtime persistence.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [AOOP Design Goals](#aoop-design-goals)
3. [Technology Stack](#technology-stack)
4. [System Features](#system-features)
5. [Layered Architecture](#layered-architecture)
6. [Layer Responsibilities](#layer-responsibilities)
7. [OOP Principles Applied](#oop-principles-applied)
8. [Persistence Design Direction](#persistence-design-direction)
9. [Database Design](#database-design)
10. [Core Modules](#core-modules)
11. [Authentication and RBAC](#authentication-and-rbac)
12. [Business Rules](#business-rules)
13. [Data Initialization](#data-initialization)
14. [Project Structure](#project-structure)
15. [Running the Application](#running-the-application)
16. [Testing](#testing)
17. [Collaboration Guidelines](#collaboration-guidelines)
18. [Current Limitations](#current-limitations)
---

## Project Overview

The MotorPH Payroll and HRIS system is a Java-based desktop application for managing common human resource and payroll operations.

The system supports:

- Employee record management
- Attendance tracking
- Payroll computation
- Statutory deduction calculation
- Leave request submission and approval
- User authentication
- Role-based access control
- Payroll and employee reporting

The project demonstrates a layered object-oriented design. The intended flow is:

```text
View -> Controller -> Service -> DAO -> H2 Database
```

This flow keeps the user interface separate from business logic and database access.

---

## AOOP Design Goals

The project is designed to demonstrate the following Advanced OOP goals:

1. Separate responsibilities across classes and layers.
2. Use domain models to represent real-world business entities.
3. Apply inheritance, abstraction, encapsulation, and polymorphism.
4. Use interfaces to define contracts for persistence operations.
5. Keep database logic out of views and domain models.
6. Centralize business rules in service classes.
7. Make the system easier to maintain, test, and extend.

---

## Technology Stack

| Area | Technology |
|---|---|
| Programming language | Java 17 |
| User interface | Java Swing |
| Database | H2 embedded in-memory database |
| Build tool | Maven |
| Testing | JUnit 5, Mockito |
| Data/config files | CSV, JSON, SQL |
| Main entry point | `com.motorph.oop.app.Main` |

Important files:

- `pom.xml` - Maven project configuration
- `src/main/resources/db/schema.sql` - H2 database schema
- `src/main/resources/employees.csv` - employee seed data
- `src/main/resources/attendance.csv` - attendance seed data
- `src/main/resources/contributions.json` - deduction configuration

---

## System Features

The current implementation includes:

- Login with administrator and employee accounts
- Automatic role detection based on employee position
- Employee create, read, update, and delete operations
- Employee data validation
- Attendance record creation and viewing
- Attendance hours calculation
- Monthly and yearly payroll report generation
- Salary calculation for regular and probationary employees
- SSS, PhilHealth, Pag-IBIG, and withholding tax computation
- Leave request submission
- Leave request approval/rejection by HR or Admin
- Employee leave history
- H2 web console for database inspection

---

## Layered Architecture

The application follows a layered architecture. Each layer has a focused responsibility.

```text
src/main/java/com/motorph/oop
|
|-- app
|-- controller
|-- dao
|-- infrastructure
|-- model
|-- service
|-- view
```

### High-Level Runtime Flow

1. `Main` starts the application.
2. `H2DatabaseManager` initializes the schema and H2 console.
3. `DatabaseSeeder` loads employee and attendance seed data.
4. `H2UserDao` initializes user accounts from employee records.
5. `LoginFrame` displays the login screen.
6. After successful login, `MainFrame` opens role-specific modules.
7. User actions pass through controllers and services.
8. DAOs perform database operations.

---

## Layer Responsibilities

### App Layer

Package:

```text
com.motorph.oop.app
```

Main class:

- `Main`

Responsibilities:

- Start the application.
- Seed runtime data.
- Initialize login credentials.
- Launch the Swing UI.
- Register shutdown behavior for H2.

---

### View Layer

Package:

```text
com.motorph.oop.view
```

Examples:

- `LoginFrame`
- `MainFrame`
- `EmployeeFormDialog`
- `EmployeeDetailFrame`
- `AttendancePanel`
- `LeaveRequestFormDialog`
- `LeaveApprovalPanel`
- `PayrollReportFrame`

Responsibilities:

- Render UI screens and dialogs.
- Collect user input.
- Display results and validation messages.
- Delegate actions to controllers or services.

Views should not contain SQL or own persistence logic.

---

### Controller Layer

Package:

```text
com.motorph.oop.controller
```

Examples:

- `EmployeeController`
- `AttendanceController`
- `PayrollController`
- `LeaveRequestController`

Responsibilities:

- Receive requests from the UI.
- Call the appropriate service methods.
- Return data or operation results back to the UI.
- Keep views from directly depending on persistence classes.

Controllers should not contain SQL or complex business rules.

---

### Service Layer

Package:

```text
com.motorph.oop.service
```

Examples:

- `EmployeeService`
- `AttendanceService`
- `PayrollService`
- `PayrollReportService`
- `LeaveRequestService`
- `UserService`
- `EmployeeValidator`
- `PayrollCalculator`
- `DeductionCalculator`

Responsibilities:

- Implement business workflows.
- Validate data before persistence.
- Coordinate multi-step operations.
- Protect consistency between related records.
- Use DAOs for stored data.

Examples of service responsibilities:

- `EmployeeService.addEmployee()` coordinates employee creation and user account creation.
- `EmployeeService.deleteEmployee()` coordinates deletion of related user and attendance records.
- `AttendanceService.recordAttendance()` validates time-in and time-out before saving.
- `LeaveRequestService.submitLeaveRequest()` validates dates and overlapping leave requests.
- `PayrollService.generatePayslip()` retrieves employee data and delegates calculation.

---

### DAO Layer

Package:

```text
com.motorph.oop.dao
```

Active DAO examples:

- `H2EmployeeDao`
- `H2AttendanceDao`
- `H2LeaveRequestDao`
- `H2UserDao`

DAO interfaces:

- `EmployeeDaoInterface`
- `AttendanceDaoInterface`
- `LeaveRequestDaoInterface`

Responsibilities:

- Own SQL statements.
- Open database connections through `H2DatabaseManager`.
- Execute create, read, update, and delete operations.
- Map database rows to model objects.
- Convert database errors into application-level errors where needed.

DAO classes are the primary persistence owners.

---

### Infrastructure Layer

Package:

```text
com.motorph.oop.infrastructure
```

Classes:

- `H2DatabaseManager`
- `DatabaseSeeder`

Responsibilities:

- Manage H2 database connection setup.
- Initialize database schema from `schema.sql`.
- Start the H2 web console.
- Load seed data from CSV files.

---

### Model Layer

Package:

```text
com.motorph.oop.model
```

Examples:

- `Person`
- `Employee`
- `Attendance`
- `LeaveRequest`
- `Payslip`
- `Role`
- `Payable`

Responsibilities:

- Represent core business entities.
- Store object state through fields and properties.
- Provide simple domain behavior where appropriate.

Models should not know how they are stored in the database.

---

## OOP Principles Applied

### Encapsulation

Model classes keep data inside private fields and expose controlled access through getters and setters.

Examples:

- `Employee` stores salary, employee number, role-related fields, and government identifiers.
- `Attendance` stores employee number, date, log-in, and log-out.
- `LeaveRequest` stores request dates, status, reviewer, and submission details.

### Inheritance

`Employee` extends `Person`.

`Person` holds shared person-related fields such as:

- first name
- last name
- birthday
- address
- phone number

`Employee` adds employment and payroll-specific fields.

### Abstraction

DAO interfaces define contracts for persistence behavior.

Examples:

- `EmployeeDaoInterface`
- `AttendanceDaoInterface`
- `LeaveRequestDaoInterface`

Service classes depend on these abstractions where possible instead of hard-coding behavior into the UI.

### Polymorphism

The project uses polymorphism through:

- DAO interfaces and implementations
- `Payable` behavior implemented by `Employee`
- role detection through `Employee.determineRole()`
- service methods that operate on domain models instead of UI components

### Separation of Concerns

The project separates:

- UI rendering in views
- request routing in controllers
- business rules in services
- database access in DAOs
- schema and seeding in infrastructure
- business data in models

---

## Persistence Design Direction

The current project follows a JDBC-oriented persistence design.

Selected direction:

```text
JDBC with DAO classes and H2 database
```

This design was selected because:

- The project already uses H2 and JDBC.
- SQL behavior is visible and easy to trace.
- DAO classes clearly own persistence responsibilities.
- It supports the course goal of understanding responsibility placement.

### Persistence Responsibility Rule

The intended persistence rule is:

```text
Views do not persist data.
Controllers do not persist data.
Services coordinate persistence workflows.
DAOs execute persistence operations.
Infrastructure initializes persistence resources.
Models remain persistence-agnostic.
```

### Current Persistence Flow

Employee creation:

```text
EmployeeFormDialog
-> EmployeeController
-> EmployeeService
-> H2EmployeeDao
-> employees table
```

Attendance recording:

```text
AttendancePanel
-> AttendanceController
-> AttendanceService
-> H2AttendanceDao
-> attendance table
```

Leave request submission:

```text
LeaveRequestFormDialog
-> LeaveRequestController
-> LeaveRequestService
-> H2LeaveRequestDao
-> leave_requests table
```

Login:

```text
LoginFrame
-> H2UserDao
-> users table
```

Target improvement:

```text
LoginFrame
-> UserService
-> H2UserDao
-> users table
```

Payroll calculation:

```text
Payroll UI
-> PayrollController
-> PayrollReportService / PayrollService
-> H2EmployeeDao and H2AttendanceDao
-> PayrollCalculator
-> Payslip object
```

Payroll results are currently calculated and displayed, but not stored as payroll history.

---

## Database Design

The database schema is located at:

```text
src/main/resources/db/schema.sql
```

The application uses:

```text
jdbc:h2:mem:payroll;DB_CLOSE_DELAY=-1
```

The database is in memory. It remains available while the application JVM is running, but data is reset after shutdown and reseeded on startup.

### Tables

| Table | Purpose |
|---|---|
| `employees` | Stores employee master records |
| `attendance` | Stores attendance logs |
| `users` | Stores usernames, password hashes, and roles |
| `leave_requests` | Stores leave requests and approval status |

### Employees Table

Primary key:

```text
employee_number
```

Stores:

- personal information
- employment status
- position and supervisor
- government identifiers
- salary and allowance values

Important uniqueness rules:

- phone number must be unique
- SSS number must be unique
- PhilHealth number must be unique
- TIN number must be unique
- Pag-IBIG number must be unique

### Attendance Table

Stores:

- employee number
- date
- log-in time
- log-out time

Attendance records reference employees through:

```text
employee_number
```

### Users Table

Stores:

- username
- SHA-256 password hash
- role

Default account:

```text
username: admin
password: admin123
```

Employee account format:

```text
username: user-{employeeNumber}
password: password123
```

### Leave Requests Table

Stores:

- employee number
- start date
- end date
- reason
- status
- submitted date
- reviewed by
- reviewed date

Statuses:

```text
PENDING
APPROVED
REJECTED
```

---

## Core Modules

## Employee Management

Primary classes:

- `Employee`
- `EmployeeController`
- `EmployeeService`
- `EmployeeValidator`
- `H2EmployeeDao`
- `EmployeeFormDialog`
- `EmployeeDetailFrame`

Main operations:

- Add employee
- View employee
- Update employee
- Delete employee
- Validate employee data
- Create default employee user account

Important rules:

- Employee number must be unique.
- Employee number should use the expected 5-digit format.
- Required fields must be validated before saving.
- Government IDs must follow their required formats.
- Monetary values use `BigDecimal`.
- User account creation should happen only after employee creation succeeds.

---

## Attendance Management

Primary classes:

- `Attendance`
- `AttendanceController`
- `AttendanceService`
- `AttendanceSummaryService`
- `H2AttendanceDao`
- `AttendancePanel`

Main operations:

- View attendance records
- Record attendance
- Calculate total hours
- Calculate monthly/yearly attendance summaries

Important rules:

- Log-out must be later than log-in.
- Attendance records are tied to an employee number.
- A future improvement is to strictly prevent duplicate attendance records for the same employee and date.

---

## Payroll Computation

Primary classes:

- `Payslip`
- `PayrollController`
- `PayrollService`
- `PayrollReportService`
- `PayrollCalculator`
- `DeductionCalculator`
- `BenefitCalculator`
- `PayrollReportFrame`
- `MonthlyPayrollReportFrame`
- `EmployeeSalaryCalculatorFrame`

Payroll process:

1. Retrieve employee data.
2. Retrieve attendance hours.
3. Determine employee salary type.
4. Calculate gross pay.
5. Apply statutory deductions.
6. Add benefits.
7. Produce net pay.
8. Display payroll result.

Salary logic:

- Regular employees use fixed basic salary.
- Probationary employees use hourly rate multiplied by hours worked.

Deduction configuration:

```text
src/main/resources/contributions.json
```

Current limitation:

- Generated `Payslip` objects are not yet stored in a payroll history table.

---

## Leave Management

Primary classes:

- `LeaveRequest`
- `LeaveRequestController`
- `LeaveRequestService`
- `H2LeaveRequestDao`
- `LeaveRequestFormDialog`
- `LeaveApprovalPanel`
- `LeaveHistoryPanel`
- `LeaveManagementFrame`

Main operations:

- Submit leave request
- View leave history
- View pending requests
- Approve leave
- Reject leave

Important rules:

- Start date must not be after end date.
- Past leave dates should be rejected.
- Leave requests should not overlap approved leave requests.
- HR and Admin users can approve or reject leave requests.

---

## Authentication and RBAC

Authentication is based on the `users` table.

Password handling:

- Passwords are hashed using SHA-256.
- Plaintext passwords are not stored.

Role detection:

- Admin account is seeded manually.
- Employee accounts are generated from `employees.csv`.
- Employee role is inferred from position using `Employee.determineRole()`.

Supported roles:

- `ADMIN`
- `HR`
- `PAYROLL`
- `IT`
- `EMPLOYEE`

### Access Matrix

| Role | Employee Management | Employee View | Payroll | Attendance | Leave |
|---|---|---|---|---|---|
| ADMIN | Full access | Full access | Full access | Full access | Manage |
| HR | Full access | Full access | Limited | Full access | Manage |
| PAYROLL | No CRUD | View as needed | Full access | View as needed | Limited |
| IT | No CRUD | Own/profile access | Own/profile access | Limited | Own leave |
| EMPLOYEE | No CRUD | Own profile only | Own/profile access | Own attendance | Own leave |

Access is enforced mainly through:

- UI visibility rules
- role checks in views/controllers
- service-level workflow rules

---

## Business Rules

### Employee Rules

- Employee number must be unique.
- Employee number should be 5 digits.
- Required personal and employment fields must be provided.
- Names should contain valid name characters.
- Status should be `Regular` or `Probationary`.
- Employee must be at least 18 years old.
- Salary and allowance fields must be numeric.

### Attendance Rules

- Time-out cannot be before time-in.
- Attendance belongs to an employee.
- Attendance hours are computed from log-in and log-out.
- Duplicate attendance for the same employee/date should be prevented as a future cleanup item.

### Payroll Rules

- Regular employees use fixed basic salary.
- Probationary employees use hourly pay.
- Statutory deductions are based on contribution configuration.
- Benefits are added after deductions.
- Payroll currently generates display objects, not persistent payroll records.

### Leave Rules

- Leave start date must be before or equal to leave end date.
- Leave requests should use future dates.
- Approved leave requests should not overlap.
- Leave approval/rejection must update reviewer and reviewed date.

### Authentication Rules

- Passwords are hashed.
- Employee accounts follow `user-{employeeNumber}`.
- Default employee password is `password123`.
- Admin account uses `admin/admin123`.

---

## Data Initialization

Startup flow:

1. `Main.main()` runs.
2. `DatabaseSeeder.seedAllData()` clears and reloads runtime data.
3. Employees are loaded from `employees.csv`.
4. Attendance is loaded from `attendance.csv`.
5. `H2UserDao.initializeCredentialsFromCSV()` creates default user accounts.
6. `LoginFrame` is displayed.

Seed data files:

```text
src/main/resources/employees.csv
src/main/resources/attendance.csv
```

Configuration file:

```text
src/main/resources/contributions.json
```

---

## Project Structure

```text
src
|-- main
|   |-- java
|   |   `-- com
|   |       `-- motorph
|   |           `-- oop
|   |               |-- app
|   |               |-- controller
|   |               |-- dao
|   |               |-- infrastructure
|   |               |-- model
|   |               |-- service
|   |               `-- view
|   `-- resources
|       |-- db
|       |   `-- schema.sql
|       |-- attendance.csv
|       |-- contributions.json
|       `-- employees.csv
`-- test
    `-- java
        `-- com
            `-- motorph
                `-- oop
                    `-- tests
```

---

## Running the Application

Use the Maven Wrapper from the project root.

Windows:

```powershell
.\mvnw.cmd clean install compile exec:java -DskipTests
```

Linux/macOS:

```sh
./mvnw clean install compile exec:java -DskipTests
```

Alternative compile/run command:

```powershell
.\mvnw.cmd exec:java
```

---

## Login Credentials

Administrator:

```text
username: admin
password: admin123
```

Employee accounts:

```text
username: user-{employeeNumber}
password: password123
```

Examples:

```text
user-10001 / password123
user-10005 / password123
user-10006 / password123
```

Useful seeded roles:

- HR users: `user-10006` to `user-10009`
- IT user: `user-10005`
- Payroll users: employees with finance, accounting, account, or payroll positions

---

## H2 Database Console

The application starts the H2 web console automatically.

Common URL:

```text
http://localhost:8082
```

If port `8082` is unavailable, the application may use:

```text
http://localhost:8083
http://localhost:8084
```

Connection settings:

```text
JDBC URL: jdbc:h2:mem:payroll
User: sa
Password: leave blank
```

---

## Testing

Test files are located at:

```text
src/test/java/com/motorph/oop/tests
```

Run all tests:

```powershell
.\mvnw.cmd test
```

Run a specific test:

```powershell
.\mvnw.cmd -Dtest=DatabaseConnectivitySmokeTest test
```

Existing smoke tests include:

- `ApplicationStartupSmokeTest`
- `DatabaseConnectivitySmokeTest`
- `EmployeeSmokeTest`
- `GeneralSmokeTest`

Recommended additional test coverage:

- Employee duplicate validation
- Employee deletion cleanup
- Attendance duplicate daily records
- Leave overlap validation
- Leave approval/rejection persistence
- Payroll calculation for regular employees
- Payroll calculation for probationary employees
- Authentication through service layer

---

## Collaboration Guidelines

Recommended workflow:

1. Pull the latest `main`.
2. Create a feature branch.
3. Make changes only in the assigned area.
4. Run tests locally.
5. Commit with a clear message.
6. Push the branch.
7. Open a pull request.
8. Request review before merging.

Branch naming format:

```text
feature/your-name-task-name
fix/your-name-task-name
refactor/your-name-task-name
docs/your-name-task-name
test/your-name-task-name
```

Examples:

```text
feature/arnel-ui-persistence-cleanup
refactor/aleczandra-employee-service
feature/kelsy-payroll-history
```

Do not commit:

- `target/`
- local IDE files not already tracked
- temporary generated files

---

## Current Limitations

The current system works for development and demonstration, but has several known limitations:

1. H2 is in-memory, so data is not durable after shutdown.
2. Payroll history is not stored in a table.
3. Some UI classes still directly instantiate DAO classes.
4. Some older DAO classes remain in the repository and should be documented or removed.
5. Multi-step operations are not wrapped in explicit transactions.
6. Attendance duplicate prevention should be strengthened.
7. Delete behavior for employees with leave history needs a clear rule.
8. Reporting may need stronger date filtering as data grows.

---
