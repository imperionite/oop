# JasperReports Implementation Tasks

General rule:

```text
View -> Controller -> Service -> Report Infrastructure
```

Do not put DAO calls, SQL, or JasperReports engine code directly in Swing view classes.

---

## Team Workflow

1. Pull the latest branch.
2. Create a feature branch.
3. Edit only your assigned `.java` files.
4. Run:

```powershell
.\mvnw.cmd test-compile
```

5. Run related tests if available:

```powershell
.\mvnw.cmd test
```

6. Push your branch and open a pull request.

---

## Arnel Imperial

Primary scope: Java Swing UI reporting integration.

### Task 1 - Report Center Screen

Files to edit:

- [ReportCenterFrame.java](src/main/java/com/motorph/oop/view/ReportCenterFrame.java)
- [MainFrame.java](src/main/java/com/motorph/oop/view/MainFrame.java)

Steps:

1. Add a `Reports` button or menu item in `MainFrame`.
2. When clicked, open `new ReportCenterFrame().setVisible(true)`.
3. In `ReportCenterFrame`, keep buttons for:
   - Employee Directory
   - Attendance Summary
   - Leave Summary
   - Payroll Summary
   - Payslip
4. Do not call DAOs from the UI.
5. Each report button should open `ReportExportDialog` or call a controller/service method.

Deliverable:

- Users can open a central report screen from the main dashboard.

### Task 2 - Report Export Dialog

Files to edit:

- [ReportExportDialog.java](src/main/java/com/motorph/oop/view/ReportExportDialog.java)
- [ReportCenterFrame.java](src/main/java/com/motorph/oop/view/ReportCenterFrame.java)

Steps:

1. Add input fields for report period.
2. Add employee number input when the selected report needs one.
3. Add a PDF file chooser.
4. Validate required fields before approving export.
5. Expose getters for selected period, employee number, and output path.
6. Use this dialog from `ReportCenterFrame`.

Deliverable:

- Report exports use one consistent Swing dialog.

### Task 3 - Payroll Report UI Hooks

Files to edit:

- [PayrollReportFrame.java](src/main/java/com/motorph/oop/view/PayrollReportFrame.java)
- [MonthlyPayrollReportFrame.java](src/main/java/com/motorph/oop/view/MonthlyPayrollReportFrame.java)
- [EmployeeSalaryCalculatorFrame.java](src/main/java/com/motorph/oop/view/EmployeeSalaryCalculatorFrame.java)

Steps:

1. Add `Export PDF` buttons to payroll report screens.
2. Add `Export PDF` support for individual payslip view.
3. Use `ReportExportDialog` or `JFileChooser` for output path.
4. Call controller/service export methods.
5. Show success and error dialogs.
6. Keep JasperReports logic out of UI files.

Deliverable:

- Payroll report and payslip screens can trigger Java report export workflows.

---

## Aleczandra Tulod

Primary scope: Java report export infrastructure.

### Task 1 - Jasper Report Runner

Files to edit:

- [JasperReportRunner.java](src/main/java/com/motorph/oop/infrastructure/JasperReportRunner.java)
- [ReportExportService.java](src/main/java/com/motorph/oop/service/ReportExportService.java)

Steps:

1. Implement `JasperReportRunner.exportPdf(...)`.
2. Load the report template from the classpath.
3. Compile or fill the report using JasperReports.
4. Use the row collection as the report data source.
5. Pass parameters into the report fill operation.
6. Export the final report to the selected PDF path.

Deliverable:

- All feature reports can reuse one PDF export path.

### Task 2 - Report Export Validation

Files to edit:

- [ReportExportService.java](src/main/java/com/motorph/oop/service/ReportExportService.java)
- [JasperReportRunner.java](src/main/java/com/motorph/oop/infrastructure/JasperReportRunner.java)

Steps:

1. Validate template path is not blank.
2. Validate row collection is not null.
3. Validate parameters map is not null.
4. Validate output path is not null.
5. Validate output filename ends with `.pdf`.
6. Throw clear `IllegalArgumentException` messages for invalid inputs.

Deliverable:

- Export failures return clear Java exceptions/messages before JasperReports runs.

### Task 3 - Report Export Tests

Files to edit:

- [ReportExportServiceTest.java](src/test/java/com/motorph/oop/tests/ReportExportServiceTest.java)
- [ReportingSmokeTest.java](src/test/java/com/motorph/oop/tests/ReportingSmokeTest.java)

Steps:

1. Add tests for null template path.
2. Add tests for blank template path.
3. Add tests for null rows.
4. Add tests for null output path.
5. Add tests for non-PDF output extension.
6. Keep actual PDF-generation tests disabled until templates and dependency setup are final.

Deliverable:

- Shared reporting infrastructure has initial Java test coverage.

---

## Charles Jeihan Garcia

Primary scope: Java attendance and leave report services.

### Task 1 - Attendance Report Data

Files to edit:

- [AttendanceReportService.java](src/main/java/com/motorph/oop/service/AttendanceReportService.java)
- [AttendanceReportRow.java](src/main/java/com/motorph/oop/model/AttendanceReportRow.java)
- [AttendanceController.java](src/main/java/com/motorph/oop/controller/AttendanceController.java)

Steps:

1. Add report row building for attendance records.
2. Support employee and period filters.
3. Include employee number, date, log-in, log-out, total hours, and status.
4. Add controller method for report data retrieval or export.
5. Keep DAO access inside the existing service flow.

Deliverable:

- Attendance report data is ready for JasperReports data sources.

### Task 2 - Leave Report Data

Files to edit:

- [LeaveReportService.java](src/main/java/com/motorph/oop/service/LeaveReportService.java)
- [LeaveRequestService.java](src/main/java/com/motorph/oop/service/LeaveRequestService.java)
- [LeaveRequestController.java](src/main/java/com/motorph/oop/controller/LeaveRequestController.java)

Steps:

1. Add methods for employee leave history reports.
2. Add methods for pending leave reports.
3. Add methods for reviewed leave reports.
4. Include employee number, start date, end date, reason, status, reviewer, and reviewed date.
5. Add controller methods needed by the report center.

Deliverable:

- Leave report data can be exported by employee or status.

### Task 3 - Attendance and Leave Report Tests

Files to edit:

- [AttendanceReportServiceTest.java](src/test/java/com/motorph/oop/tests/AttendanceReportServiceTest.java)
- [LeaveReportServiceTest.java](src/test/java/com/motorph/oop/tests/LeaveReportServiceTest.java)

Steps:

1. Test `AttendanceReportRow` construction.
2. Test attendance report service creation.
3. Test leave report service creation.
4. Test empty result handling where possible.
5. Keep PDF export tests disabled until JasperReports export is finalized.

Deliverable:

- Attendance and leave report services have focused Java test coverage.

---

## Kelsy Martinez

Primary scope: Java payroll and payslip report services.

### Task 1 - Payroll Report Data

Files to edit:

- [PayrollReportService.java](src/main/java/com/motorph/oop/service/PayrollReportService.java)
- [PayrollReportRow.java](src/main/java/com/motorph/oop/model/PayrollReportRow.java)
- [PayrollController.java](src/main/java/com/motorph/oop/controller/PayrollController.java)

Steps:

1. Build `PayrollReportRow` values from existing payslip calculations.
2. Support monthly and yearly payroll report data.
3. Include employee info, hours, gross pay, deductions, benefits, and net pay.
4. Add controller methods for report row retrieval or export.
5. Keep payroll math in existing payroll service/calculator flow.

Deliverable:

- Payroll summaries are available as Java report rows.

### Task 2 - Payslip Export Workflow

Files to edit:

- [PayrollService.java](src/main/java/com/motorph/oop/service/PayrollService.java)
- [PayrollController.java](src/main/java/com/motorph/oop/controller/PayrollController.java)
- [EmployeeSalaryCalculatorFrame.java](src/main/java/com/motorph/oop/view/EmployeeSalaryCalculatorFrame.java)

Steps:

1. Add a Java service method for exporting one generated payslip.
2. Accept employee number, period or hours, and output path.
3. Use `ReportExportService`.
4. Expose the method through `PayrollController`.
5. Connect the UI button in `EmployeeSalaryCalculatorFrame`.

Deliverable:

- Single-payslip export workflow is available from Java code.

### Task 3 - Payroll Report Tests

Files to edit:

- [PayrollReportExportTest.java](src/test/java/com/motorph/oop/tests/PayrollReportExportTest.java)
- [ReportingSmokeTest.java](src/test/java/com/motorph/oop/tests/ReportingSmokeTest.java)

Steps:

1. Test `PayrollReportRow` values.
2. Test payroll report service creation.
3. Test payroll report row generation where possible.
4. Test payslip export method construction without requiring actual PDF output.
5. Keep actual PDF export tests disabled until templates and JasperReports export are final.

Deliverable:

- Payroll and payslip report Java code has initial test coverage.

---

## Kirk Martin Sevillano

Primary scope: Java employee report and reporting verification.

### Task 1 - Employee Directory Report

Files to edit:

- [EmployeeReportService.java](src/main/java/com/motorph/oop/service/EmployeeReportService.java)
- [EmployeeController.java](src/main/java/com/motorph/oop/controller/EmployeeController.java)

Steps:

1. Build employee directory report data from `EmployeeService`.
2. Include employee number, full name, position, status, supervisor, and contact fields.
3. Add controller methods for HR/Admin report export.
4. Keep report data retrieval out of UI classes.

Deliverable:

- Employee directory data can be exported through service/controller Java flow.

### Task 2 - Employee Report Tests

Files to edit:

- [EmployeeReportServiceTest.java](src/test/java/com/motorph/oop/tests/EmployeeReportServiceTest.java)
- [ReportingSmokeTest.java](src/test/java/com/motorph/oop/tests/ReportingSmokeTest.java)

Steps:

1. Test employee report service creation.
2. Test employee row retrieval behavior where possible.
3. Add employee report service assertions to `ReportingSmokeTest`.
4. Keep PDF export tests disabled until infrastructure is complete.

Deliverable:

- Employee reporting Java code is covered by focused tests.

### Task 3 - Reporting Smoke Coverage

Files to edit:

- [ReportingSmokeTest.java](src/test/java/com/motorph/oop/tests/ReportingSmokeTest.java)
- [ReportExportServiceTest.java](src/test/java/com/motorph/oop/tests/ReportExportServiceTest.java)

Steps:

1. Keep `ReportingSmokeTest` as the quick verification entry point.
2. Confirm employee report service can be constructed.
3. Confirm attendance report service can be constructed.
4. Confirm leave report service can be constructed.
5. Confirm payroll-related report service can be constructed.
6. Confirm export service can be constructed.

Deliverable:

- One smoke test confirms the Java reporting layer is wired together.

---

## Minimum Verification Before Pull Request

Each member should run:

```powershell
.\mvnw.cmd test-compile
```

Recommended before opening a pull request:

```powershell
.\mvnw.cmd test
```

If JasperReports PDF export is not fully wired yet, keep PDF-generation tests marked with `@Disabled` and make sure all non-PDF Java tests pass.
