# Project Persistence Revision Notes

Generated output folder: `D:\Github\oop\output\pdf\system-design-log-revision`

## Scope Reviewed

- Repository structure, Maven configuration, `.gitignore`, `README.md`, and `EXTERNAL-TESTING.md`.
- Source code under `src/main/java/com/motorph/oop` across app, controller, service, DAO, infrastructure, model, and view layers.
- Resource artifacts: `src/main/resources/db/schema.sql`, `employees.csv`, `attendance.csv`, and `contributions.json`.
- Test sources under `src/test/java/com/motorph/oop/tests`.
- Documentation PDFs and diagram/image assets under `Documentation`.
- Recent git history, especially commit `adba47a` / merge `10b5376`, titled `Employee Create/Update Validation Fixes`.

## Architecture and Persistence Summary

The application is a Java 17 Swing desktop HR/payroll system. Runtime startup flows through `Main`, which initializes the H2 schema, seeds employees and attendance from CSV files, creates users from employee data, then opens `LoginFrame`.

Persistence is implemented through an embedded H2 in-memory database at `jdbc:h2:mem:payroll;DB_CLOSE_DELAY=-1`. The schema defines `employees`, `attendance`, `users`, and `leave_requests`. The database survives while the JVM is running because of `DB_CLOSE_DELAY=-1`, but it is not a long-term store after application shutdown. CSV and JSON files are seed/config artifacts, not the live persistence store.

Core persistence owners:

- `H2DatabaseManager`: connection creation, schema initialization, H2 web console startup.
- `DatabaseSeeder`: resets and loads employee/attendance seed data.
- `H2EmployeeDao`: employee CRUD, SQL constraint error mapping, employee row mapping.
- `H2AttendanceDao`: attendance retrieval, save/update/delete, date-range lookup.
- `H2LeaveRequestDao`: leave submission, status updates, history/status queries.
- `H2UserDao`: authentication, hashed password persistence, user account creation/deletion.

Services coordinate stored state without owning SQL directly. For example, `EmployeeService.addEmployee` checks duplicate employee/user state, persists the employee, then creates the user account; `EmployeeService.deleteEmployee` removes user and attendance records before deleting the employee. `LeaveRequestService` validates date range/future dates/overlap before persisting a PENDING request or status update. `PayrollService` retrieves employees and computes payslips from stored employee and attendance information, while payroll results are generated objects rather than persisted payslip rows.

## Completed PDF Section Text

### Context for This Revision

Before this revision, the project already had CRC/method documentation, use-case diagrams, class diagrams, and a layered Java Swing design. The current implementation uses controllers and services over H2 DAO implementations, with schema.sql plus employees.csv, attendance.csv, and contributions.json as setup/config artifacts. The remaining persistence gap is that H2 runs in memory, payroll outputs are calculated on demand, and recent QA exposed create/update validation and duplicate-record handling that needed clearer ownership across UI, service, and DAO artifacts.

### Persistence-Related Responsibilities

Persistence responsibility lives in the DAO and infrastructure layer. Views initiate user actions; controllers route requests; services coordinate validation and cross-record workflows such as employee-plus-user creation, attendance cleanup, and leave approval; DAOs execute save, retrieve, update, delete, and row mapping. H2DatabaseManager owns schema/connection setup, DatabaseSeeder loads seed data, and H2UserDao owns credential persistence. Models and views do not own storage rules; they carry or display data. This keeps database concerns separate while services protect consistency.

### Artifact Updates (What Changed and Why)

Class/layer diagrams: persistence is shown through DAO interfaces, H2 DAO implementations, H2DatabaseManager, and DatabaseSeeder. Method/documentation artifacts: employee, attendance, leave, user, and payroll flows now identify which service starts work and which DAO persists state. Schema/resources: employees, attendance, users, and leave_requests tables plus CSV/JSON seed/config files are documented. Recent code updates clarified validation and duplicate persistence failures in EmployeeValidator, EmployeeFormDialog, EmployeeService, H2EmployeeDao, and H2UserDao so bad or duplicate data is blocked before storage.

## Recent Implementation Changes Considered

The latest implementation revision focused on employee create/update validation and persistence-facing error clarity:

- `EmployeeValidator` now rejects invalid/future/unrealistic birthdays, employees under 18, invalid status values, malformed identifiers, and invalid money fields.
- `EmployeeFormDialog` applies decimal-only input filtering for salary/allowance fields and places database duplicate errors beside the relevant field.
- `EmployeeService` checks duplicate employee IDs before persisting employee and user-account records.
- `H2EmployeeDao` maps H2 uniqueness violations to user-readable duplicate field messages.
- `H2UserDao` converts duplicate credential/user-account insert failures into clearer employee-ID messages.

## Artifact Impact

- Class/layer diagrams should continue to show persistence concentrated in DAO/infrastructure classes while services coordinate workflows.
- Method dictionary entries should distinguish validation/service coordination methods from DAO save/retrieve/update/delete methods.
- Database/schema documentation should call out `employees`, `attendance`, `users`, and `leave_requests` as the persistent tables.
- Use-case documentation should describe which actor initiates persistence-affecting workflows: HR/Admin for employee CRUD and leave approval; employees for attendance and leave requests; Payroll/Admin for payroll reporting; IT/Admin for audit-facing access.
- External testing instructions correctly verify persistence by querying H2 tables after employee, attendance, and leave operations.

## Remaining Persistence Notes

- The current H2 database is in-memory, so it is persistence within a running application session rather than durable storage across restarts.
- `Payslip` data is calculated and displayed but not stored in a payroll history table.
- Some older DAO classes (`EmployeeDao`, `AttendanceDao`, `CustomAttendanceDaoImpl`) remain in the codebase, but the active service path generally uses `H2EmployeeDao`, `H2AttendanceDao`, `H2LeaveRequestDao`, and `H2UserDao`.
- Multi-step operations are coordinated in services but not wrapped in explicit transactions, so future persistence work should revisit atomicity.
