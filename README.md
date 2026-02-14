# OOP

The **oop** is a Java-based desktop application that manages employee records, authentication, and payroll computation.

This project is designed not only to meet functional requirements, but also to **demonstrate proper Object-Oriented Programming (OOP) practices**, including:

- Abstraction
- Encapsulation
- Inheritance
- Polymorphism
- Service Layer Architecture
- Role-based access modeling
- Interface-based programming
- Contract-based architecture
- Dependency inversion
- Safe parallel development
- Clean separation of business logic and domain models

---

## Overview

The MotorPH Payroll System manages:

- Employee records
- Payroll computation
- Government-mandated deductions (SSS, PhilHealth, Pag-IBIG, Tax)
- Employment classification (Regular / Probationary)
- Role-based access modeling (HR, Payroll, Employee)

The system was built with maintainability, scalability, and clean architecture in mind.

### Core Branches

[ms1](https://github.com/imperionite/oop/tree/ms1) – Core Architecture & OOP Setup
This branch contains the foundational setup and ramp-up code for the Java Payroll System, establishing the core architecture and demonstrating key OOP principles—inheritance, polymorphism, encapsulation, and abstraction—through the Employee class hierarchy, service interfaces, and data access layer. It implements basic payroll and employment logic while modeling system roles selectively for simplicity. This milestone serves as the groundwork for the formal coding and feature development planned in the next milestone.

---

## Core OOP Principles Demonstrated

### 1. Abstraction

- Interfaces separate the UI from business logic and allow flexible service implementations.
- `Employee` is an abstract base class.

### 2. Encapsulation

- All employee data is private/protected.
- Sensitive fields like salary are accessed through controlled methods.

### 3. Inheritance

- `HRUser`, `PayrollUser`, and `RegularEmployee` extend `Employee`. These represent system access roles.
- `BaseCsvService` provides common CSV reading logic that subclasses inherit and customize via handleRecord().

### 4. Polymorphism

- Services operate dynamically on `Employee` subtypes.
- `BaseCsvService` reference can dynamically call subclass `handleRecord()` methods at runtime.

---

## High-Level System Architecture

```
[ UI Layer (Swing) ]
        ↓
[ Service Layer (Interfaces) ]
        ↓
[ DAO Layer (Interfaces) ]
        ↓
[ CSV Files / Resources ]
```

### Key Architectural Rule

> **Upper layers depend only on abstractions (interfaces), never on concrete implementations.**

---

## Project Structure

```
com.motorph.oop
│
├── app        → Application entry point & wiring
├── dao        → Data access contracts & implementations
├── model      → Core domain models (LOCKED)
├── service    → Business logic & authentication
├── util       → Shared constants & formulas
└── view       → User interface (Swing)
```

---

## Layered Architectural Diagram (Initial)

[![Architectural Diagram](https://drive.google.com/uc?export=view&id=1GZlWDovdddSsNr-u0LgEa1ufr2g5x-JT)](https://drive.google.com/file/d/1GZlWDovdddSsNr-u0LgEa1ufr2g5x-JT/view?usp=sharing)

---

## Use Case Diagram

[![UCD](https://drive.google.com/uc?export=view&id=1P_eMbyNHg4qwvz2BNXt8kXKstHJ9lZbk)](https://drive.google.com/file/d/1P_eMbyNHg4qwvz2BNXt8kXKstHJ9lZbk/view?usp=sharing)

---

## Limitations

> ⚠ These are important to set realistic expectations for this project.

1. **Data Storage:**
   - Uses CSV files (`employees.csv`, `credentials.csv`)
   - No database support
   - Concurrency issues may occur if multiple users try to modify data at the same time

2. **Payroll Calculations:**
   - Government deductions use static constants (`TaxConstants`)
   - Tax brackets are simplified for demonstration
   - Does not handle all real-world edge cases (e.g., allowances, bonuses, retroactive adjustments)

3. **User Interface:**
   - Desktop Swing-based only
   - No responsive design
   - Limited error handling and input validation in UI

4. **Authentication:**
   - CSV-based passwords (hashed)
   - Emergency admin access is hardcoded (`admin/admin123`)
   - Not secure for production environments

5. **Scalability:**
   - Designed for small datasets (e.g., <100 employees)
   - Performance may degrade for large CSV files

6. **Parallel Development Risks:**
   - Misalignment with interface contracts may cause runtime errors
   - Requires strict adherence to the “COLLABORATION” rules

---

## Default Credentials

- **Admin**
  Username: `admin`
  Password: `admin123`

- **Employees**
  Username: `user-{ID}`
  Password: `password123`

---

## Learning Focus

This project was built to deeply understand:

- Academic OOP modeling (CRC-driven design)
- Real-world architectural tradeoffs
- Clean service-layer implementation
- Separation of employment rules vs access roles
