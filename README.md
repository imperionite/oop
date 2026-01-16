# OOP

The **OOP** is a Java-based desktop application that manages employee records, authentication, and payroll computation.

This project is designed not only to meet functional requirements, but also to **demonstrate proper Object-Oriented Programming (OOP) practices**, including:

- Interface-based programming
- Contract-based architecture
- Separation of concerns
- Dependency inversion
- Safe parallel development

The system is intentionally structured so that **group members can work independently** without waiting for each other’s code to be completed.

---

## Why This Project Is Structured This Way

This project was designed with the assumption that:

- Team members are **new to programming**
- Course requirements may **change over time**
- Code must remain understandable even without verbal explanation

Therefore:

- **Interfaces define rules**
- **Implementations may change**
- **Domain models are locked**
- **Documentation explains the “big picture”**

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

## Packages

### `app` — Application Bootstrap

**Purpose:**
Coordinates application startup and dependency injection.

**Key File:**

- `Main.java`

**Responsibilities:**

- Sets UI look and feel
- Instantiates implementations
- Injects dependencies into the UI
- Launches the application on the Swing EDT

**Must NOT:**

- Perform business logic
- Read files
- Authenticate users
- Calculate payroll

---

### `dao` — Data Access Layer

**Purpose:**
Handles persistent storage and retrieval of employee data.

**Files:**

- `IEmployeeDao` — DAO contract
- `EmployeeDaoImpl` — CSV-based implementation

**Responsibilities:**

- Read `employees.csv`
- Convert CSV rows into `Employee` objects
- Perform CRUD operations

**Must NOT:**

- Perform payroll calculations
- Apply UI filtering
- Enforce business rules

---

### `model` — Domain Models (LOCKED)

**Purpose:**
Defines the shared data structures used across the entire system.

**Files:**

- `Employee` — Employee data and basic invariants
- `Payslip` — Payroll calculation result
- `User` — Immutable authenticated user (RBAC)

**Key Characteristics:**

- Defensive programming
- Validation at object boundaries
- Null-safe monetary values
- Minimal, local business logic only

⚠ **These files are locked. Changes require justification and documentation.**

---

### `service` — Business Logic Layer

#### Authentication

- `IAuthService`
- `AuthServiceImpl` (Lead-owned)

Handles:

- Credential verification
- Password hashing
- Role-based access control

#### Payroll

- `IPayrollService`
- `PayrollServiceImpl`

Handles:

- Gross pay calculation
- Government deductions (SSS, PhilHealth, Pag-IBIG)
- Withholding tax
- Payslip generation

**Services must NOT:**

- Access UI components
- Read CSV files directly
- Modify domain identifiers

---

### `util` — Shared Utilities

**Purpose:**
Holds constants and formulas shared across services.

**Example:**

- `TaxConstants`

Used exclusively by:

- Payroll-related services

---

### `view` — Presentation Layer

**Purpose:**
Provides the user interface using Java Swing.

**Responsibilities:**

- Display data
- Capture user input
- Call services through interfaces

**Must NOT:**

- Contain business logic
- Perform calculations
- Access files directly

---

## Default Credentials

- **Admin**
  Username: `admin`
  Password: `admin123`

- **Employees**
  Username: `user-{ID}`
  Password: `password123`

---

## Locked Contracts & Files

The following files define **system-wide contracts** and must not be modified casually:

### Interfaces

- `IEmployeeDao`
- `IPayrollService`
- `IAuthService`

### Domain Models

- `Employee`
- `Payslip`
- `User`

#### 📌 Locked Files Policy

- **Do not edit locked files without lead approval.**
- **Do not bypass interface contracts.**
- If you need to **update locked files or files outside your assignment**:

  1. Create a **Pull Request (PR)** if using version control, or
  2. Send a **message in the Group Chat (GC)** explaining:

     - What you intend to change
     - Why the change is necessary
     - Potential impact on others

---

## How to Work on This Project (For Group Members)

### Step 1: Identify Your Assignment

Each member works on a **single layer**:

- DAO
- Payroll
- Authentication
- UI

### Step 2: Read the Interface First

Before coding:

- Read the interface
- Understand input/output expectations
- Do not assume behavior beyond the contract

### Step 3: Implement Only Your Assigned Class

- Do not modify locked files
- Do not add logic outside your layer
- Use provided skeletons as guidance

### Step 4: Test in Isolation

Because contracts are stable:

- You can test your implementation independently
- You do not need other members’ code to be complete

---

## What You Must NOT Change

To protect the architecture:

- Do not bypass interfaces
- Do not add logic to models
- Do not mix UI and business logic
- Do not hardcode tax values outside `TaxConstants`
- Do not modify locked files without approval

---

## How This Project Can Evolve

Possible future changes:

- CSV → Database
- Console → Full GUI
- Additional employee roles
- More detailed payroll reports

Expected to remain stable:

- Interfaces
- Domain models
- Architectural layering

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
   - Requires strict adherence to the “READ THIS FIRST” rules

---

## Academic Alignment

This project demonstrates:

- **Encapsulation** — Domain models protect their state
- **Abstraction** — Interfaces define system behavior
- **Polymorphism** — UI depends on interchangeable implementations
- **Dependency Inversion** — High-level modules depend on abstractions
- **Single Responsibility Principle** — Each package has one role
