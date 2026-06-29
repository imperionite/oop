# MotorPH Payroll System Testing Plan

## Purpose

This plan explains what was tested, why those areas matter, and how the team verifies Milestone 2 functionality beyond simply having test classes in the repository.

## Test Scope

The test scope focuses on the features most likely to affect payroll correctness and system stability:

- Employee records and validation, because employee data drives payroll, attendance, leave, login roles, and reports.
- H2 database startup and seeding, because the application now uses H2 as the runtime persistence layer.
- Attendance summaries, because hours worked directly affect probationary employee payroll.
- Payroll calculation and reporting, because gross pay, deductions, benefits, and net pay are the core payroll outputs.
- Leave request workflows, because HR approval and leave history are part of the expanded HRIS behavior.
- JasperReports exports, because Milestone 2 requires actual PDF reports, not only Swing tables.
- Role-based access, because HR, Payroll, Admin, IT, and Employee users have different allowed actions.

## Automated Tests

Automated tests are located in:

```text
src/test/java/com/motorph/oop/tests
```

Primary automated coverage:

- `ApplicationStartupSmokeTest` verifies the app can initialize without crashing.
- `DatabaseConnectivitySmokeTest` verifies H2 schema and seeded data access.
- `EmployeeServiceTest`, `EmployeeValidatorTest`, and `EmployeeSmokeTest` verify employee CRUD support and validation behavior.
- `AttendanceServiceTest`, `AttendanceSummaryServiceTest`, and `AttendanceReportServiceTest` verify attendance history, hour totals, and report rows.
- `PayrollCalculatorTest`, `PayrollServiceTest`, `PayrollReportServiceTest`, and `PayrollReportExportTest` verify payroll calculations and report data models.
- `LeaveRequestServiceTest` and `LeaveReportServiceTest` verify leave submission, filtering, and reporting logic.
- `ReportExportServiceTest` verifies shared PDF export validation and delegation to the Jasper runner.
- `ReportingSmokeTest` verifies reporting services can be constructed and report rows can be produced.

Run all tests:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

Run a focused compile when test failures are being triaged:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean compile
```

## Manual Test Coverage

Manual UI test cases are documented in:

```text
EXTERNAL-TESTING.md
```

Manual tests cover:

- Application startup and login.
- Invalid login handling.
- Employee add, edit, and delete flows.
- Attendance recording and attendance history.
- Leave submission and HR approval/rejection.
- Payroll/salary calculation for regular and probationary employees.
- IT audit and profile payroll checks.

Manual testing is required because the application is Swing-based and many workflows depend on user selection, dialogs, role visibility, and visual confirmation.

## JasperReports Verification

PDF export is verified at two levels:

- Source-level validation: report screens call controller/service export methods, and Jasper engine logic stays in `JasperReportRunner`.
- Runtime validation: sample PDFs are generated from real seeded H2 data and checked for extractable report text.

Reports verified:

- Employee Directory
- Attendance Summary
- Leave Summary
- Payroll Summary
- Department Payroll Summary
- Payslip

The department payroll report derives department from the existing employee position field because the current CSV, model, and H2 schema do not include a separate department column.

## Remaining Risks

- Department values are inferred from position text. A future schema update should add an explicit department field if the rubric requires exact department data.
- Full Swing UI behavior still requires manual verification because automated tests do not drive the desktop interface.
- JasperReports visual formatting should be reviewed after any template layout change.
- Payroll period handling should be tested with populated months such as July 2024 and empty months to confirm both data-present and no-data reports are readable.
