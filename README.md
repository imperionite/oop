# OOP

## Table of Contents

1. [Project Overview](#project-overview)
2. [Core Branch](#core-branch)
3. [Architecture & Design Principles](#architecture--design-principles)
4. [Implemented Features](#implemented-features)
   - 4.1 [Authentication Mechanism](#authentication-mechanism)
   - 4.2 [Seeders (Credential Initialization)](#seeders-credential-initialization)
   - 4.3 [H2 Database Integration](#h2-database-integration)
   - 4.4 [Roles Identified](#roles-identified)
   - 4.5 [Employee Structure & Attributes](#employee-structure--attributes)
   - 4.6 [CRUD Functionality (CSV-Based)](#crud-functionality-csv-based)
   - 4.7 [Access Control Model (RBAC)](#access-control-model-rbac)
   - 4.8 [Salary Calculation & Payslip Viewing](#salary-calculation--payslip-viewing)
   - 4.9 [Leave Functionality (Planned)](#leave-functionality-planned)

5. [How to Run the Application](#how-to-run-the-application)
   - 5.1 [Stop Existing H2 Instances (Optional)](#stop-existing-h2-instances-optional)
   - 5.2 [Using System Maven](#using-system-maven)
   - 5.3 [Using Maven Wrapper (Recommended)](#using-maven-wrapper-recommended)
   - 5.4 [Access H2 Web Console (Optional)](#access-h2-web-console-optional)
   - 5.5 [Login Credentials](#login-credentials)

---

## Project Overview

The **oop** is a **Java-based desktop application** designed to manage:

- Employee records
- User authentication
- Payroll computation

This project demonstrates strong **Object-Oriented Programming (OOP)** practices including:

- Service Layer Architecture (separation of concerns)
- Role-Based Access Control (RBAC)
- Interface-based programming & contract-driven design
- Dependency inversion and modularity
- Clean separation of business logic and domain models
- Data seeding for rapid initialization
- Safe parallel team development

---

## Core Branch

**Branch:**
`ms1` – Core Architecture & OOP Setup
[https://github.com/imperionite/oop/tree/ms1](https://github.com/imperionite/oop/tree/ms1)

This branch establishes:

- Inheritance
- Polymorphism
- Encapsulation
- Abstraction

### Key Components

- Employee class hierarchy
- Service interfaces and implementations
- DAO (Data Access Layer)
- UI scaffolding for authentication and employee management

---

## Architecture & Design Principles

The application follows a layered architecture:

1. **Presentation Layer**
   - Swing UI (`LoginFrame`, `MainFrame`, `EmployeeDetailFrame`)

2. **Service Layer**
   - Business logic
   - Payroll computation
   - Attendance handling

3. **Data Access Layer (DAO)**
   - H2-based user authentication
   - CSV-based employee persistence

4. **Domain Layer**
   - Employee hierarchy
   - Role determination logic

This ensures loose coupling, modularity, and maintainability.

---

## Implemented Features

---

### Authentication Mechanism

- Username/password authentication
- Backed by `users` table in H2
- Passwords hashed using **SHA-256**
- No plaintext password storage

**Authentication Flow:**

1. User logs in via `LoginFrame`
2. `H2UserDao.authenticate()` hashes and verifies password
3. On success → `MainFrame(role, employeeId)` loads

---

### Seeders (Credential Initialization)

Method:

```java
H2UserDao.initializeCredentialsFromCSV();
```

**Seeder Behavior:**

- Clears existing users
- Creates default admin:

  ```
  admin / admin123
  ```

- Reads `employees.csv`
- Creates employee accounts:

  ```
  username: user-{employeeNumber}
  password: password123
  role: derived from Employee.determineRole()
  ```

Ensures immediate system usability after startup.

---

### H2 Database Integration

- Embedded **in-memory H2 database**
- Schema auto-loaded from:

  ```
  resources/db/schema.sql
  ```

- Web console starts automatically

#### Console Access

1. Run application
2. Check console:

   ```
   H2 Console: http://localhost:8082
   ```

3. Open URL in browser

If port 8082 is unavailable, 8083 or 8084 is used.

#### Connection Settings

- JDBC URL: `jdbc:h2:mem:payroll`
- User: `sa`
- Password: _(blank)_
- Driver: `org.h2.Driver`

**Note:**
Database resets on application shutdown.

---

### Roles Identified

- ADMIN
- HR
- PAYROLL
- IT
- EMPLOYEE

Roles are dynamically assigned using:

```java
Employee.determineRole();
```

---

### Employee Structure & Attributes

**Primary Key:**

```
employee_number
```

### Personal Information

- Employee Number
- First Name
- Last Name
- Birthday
- Address
- Phone Number

### Government Identifiers

- SSS Number
- PhilHealth Number
- TIN
- Pag-IBIG Number

### Employment Information

- Status
- Position
- Immediate Supervisor

### Compensation Details

- Basic Salary
- Rice Subsidy
- Phone Allowance
- Clothing Allowance
- Gross Semi-Monthly
- Hourly Rate

Monetary values use `BigDecimal` for financial precision.

---

### CRUD Functionality (CSV-Based)

CSV acts as a flat-file database.

#### Create

```java
EmployeeDao.addEmployee();
```

- Appends employee to CSV
- Auto-calculates salary fields

#### Read

```java
EmployeeDao.getAllEmployees();
```

- Retrieves and populates UI tables

#### Update

```java
EmployeeDao.updateEmployee();
```

- Updates by employee number
- Rewrites full CSV

#### Delete

```java
EmployeeDao.deleteEmployee();
```

- Removes employee
- Rewrites full CSV

**Limitations:**

- No transaction support
- No concurrency control
- Designed for academic scope

---

### Access Control Model (RBAC)

| Role     | Add | Update | Delete | View All | View Own | Payroll Reports |
| -------- | --- | ------ | ------ | -------- | -------- | --------------- |
| ADMIN    | ✔   | ✔      | ✔      | ✔        | ✔        | ✔               |
| HR       | ✔   | ✔      | ✔      | ✔        | ✔        | ✖               |
| PAYROLL  | ✖   | ✖      | ✖      | ✔        | ✔        | ✔               |
| EMPLOYEE | ✖   | ✖      | ✖      | ✖        | ✔        | ✖               |

Enforced at UI level (button visibility & action checks).
Service-layer enforcement planned.

---

### Salary Calculation & Payslip Viewing

**Salary Formula**

```
Gross Pay = Hourly Rate × Total Hours Worked
Net Pay = Gross Pay − (SSS + PhilHealth + Pag-IBIG + Withholding Tax)
```

Handled by:

- `AttendanceService`
- `PayrollService`

**Payslip Display**

Available in `EmployeeDetailFrame`:

- Gross Pay
- Statutory deductions
- Net Pay

Currently text-based (no export/print support).

---

### Leave Functionality (Planned)

**Status:** Not yet implemented

#### Intended Workflow

- Employee files leave request
- Admin/HR approves or rejects

#### Proposed Table

```sql
leave_requests
- id
- employee_number
- start_date
- end_date
- type
- status (APPROVED / REJECTED)
```

---

## How to Run the Application

---

### Stop Existing H2 Instances (Optional)

**Linux / Mac**

```bash
killall java
```

**Windows (PowerShell)**

```powershell
taskkill /F /IM java.exe
```

---

### Using System Maven

```bash
mvn clean install compile exec:java
```

Requires globally installed Maven.

---

### Using Maven Wrapper (Recommended)

**Windows**

```cmd
.\mvnw.cmd clean install compile exec:java
```

**Linux / Mac**

```bash
./mvnw clean install compile exec:java
```

If needed:

```bash
chmod +x mvnw
```

---

### Access H2 Web Console (Optional)

- URL printed in terminal
- JDBC URL: `jdbc:h2:mem:payroll`
- User: `sa`
- Password: _(blank)_

All changes are lost on restart.

---

### Login Credentials

**Default Admin**

```
admin / admin123
```

**Employee Accounts**

```
user-{employeeNumber} / password123
```
