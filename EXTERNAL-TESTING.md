# External QA Test Cases

## Table of Contents

- [Getting Started](#getting-started)
- [Test Case 1 — Application Startup](#test-case-1--application-startup)
- [Test Case 2 — Valid User Login](#test-case-2--valid-user-login)
- [Test Case 3 — Invalid Login Handling](#test-case-3--invalid-login-handling)
- [Test Case 4 — Add New Employee (Employee CRUD)](#test-case-4--add-new-employee-employee-crud)
- [Test Case 5 — Update Employee Information](#test-case-5--update-employee-information)
- [Test Case 6 — Delete Employee Record](#test-case-6--delete-employee-record)
- [Test Case 7 — Record Attendance and Time Tracking](#test-case-7--record-attendance-and-time-tracking)
- [Test Case 8 — Submit Leave Request](#test-case-8--submit-leave-request)
- [Test Case 9 — Approve or Reject Leave Request (HR)](#test-case-9--approve-or-reject-leave-request-hr)
- [Test Case 10 — Salary Calculation and IT Audit View](#test-case-10--salary-calculation-and-it-audit-view)

## Getting Started

```sh
# IMPORTANT: For any discrepancy or something unclear don't hesitate to ping the maintainer
# Java JDK 17 or later is installed
# No need to install Maven

# Fork the repo or clone
git clone git@github.com:imperionite/oop.git
cd oop
```

## Test Case 1 — Application Startup

**Feature / Area Tested**
Application Startup

**Objective**
Verify that the Java application launches successfully and displays the main login interface.

**Preconditions**

- Java JDK 17 or later is installed.
- Maven or Maven Wrapper is available (No need to install Maven).
- The tester has cloned or fork the project.

**Test Steps**

1. Open a terminal or command prompt.
2. Navigate to the root directory of the project.
3. Run the application using the Maven Wrapper:

Windows

```
.\mvnw.cmd clean install compile exec:java -DskipTests
```

Linux / Mac

```
./mvnw clean compile exec:java -DskipTests
```

4. Wait for the application to finish initializing.
5. Observe the system behavior.

**Expected Result**

- The application starts successfully.
- A graphical **Login Window** appears.
- No runtime exceptions or crash messages appear in the console.

**Pass Criteria**

- The login interface loads and the system is responsive.

---

## Test Case 2 — Valid User Login

**Feature / Area Tested**
User Login Authentication

**Objective**
Verify that valid user credentials allow access to the system dashboard.

**Preconditions**

- The application is already running.
- The login window is visible.

**Test Steps**

1. Locate the login fields in the application window.
2. Enter the administrator credentials or select from the [employees (employees.csv)](https://github.com/imperionite/oop/blob/main/src/main/resources/employees.csv) using their employee number, using this format `user-{employee number}` and the default password to all employee is `password123`.

```sh
# admin
username: admin
password: admin123
```

OR

```sh
# employee with employee number 10006
username: user-10006
password: password123
```

**NOTE**: All users/employees in the system **(both seeded and newly created)** have a default password of `password123`.

3. Click the **Login** button.
4. Wait for the authentication process to complete.

**Expected Result**

- The system authenticates the credentials.
- The **Main Dashboard / MainFrame** opens.
- The user gains access to system modules according to the **ADMIN role**.

**Pass Criteria**

- Login succeeds and the main system interface loads.

---

## Test Case 3 — Invalid Login Handling

**Feature / Area Tested**
Invalid Login Handling

**Objective**
Verify that the system properly rejects incorrect login credentials.

**Preconditions**

- The application is running.
- The login screen is visible.

**Test Steps**

1. Enter an invalid username:

```
username: invalidUser
```

2. Enter an incorrect password:

```
password: wrongPassword
```

3. Click the **Login** button.

**Expected Result**

- The system rejects the login attempt.
- An **error message or alert dialog** appears indicating invalid credentials.
- The login screen remains visible.
- The user is **not granted access to the main system**.

**Pass Criteria**

- Access is denied and the system remains stable.

---

## Test Case 4 — Add New Employee (Employee CRUD)

Feature / Area Tested
Employee Creation

Objective
Verify that HR/Admin users can create a new employee record, that validation rules are enforced, and that the employee is saved in the H2 database.

Preconditions

- The application is running.
- The tester is logged in using **Admin or HR credentials**.

Example accounts:

```
username: admin
password: admin123
```

or HR user

```sh
# HR employees with HR role are: user-10006 to user-10009
username: user-10006
password: password123
```

---

### Test Steps

#### Step 1 — Navigate to Employee Management

1. Log in to the system.
2. Locate the **Add Employee** button.

---

#### Step 2 — Attempt Invalid Input (Validation Test)

Enter intentionally incorrect values to verify validation rules.

Example invalid inputs:

Employee Number

```
123
```

Expected rule:

- Must be **5 digits (10001 format)**

Names

```
Last Name: Smith123
First Name: John
```

Expected rule:

- Names must contain **letters only**

Phone

```
123456
```

Expected rule:

- Format similar to:

```
918-621-603
```

SSS Number

```
123456
```

Expected rule:

```
52-0109570-6
```

TIN Number

```
123
```

Expected rule:

```
876-809-437-000
```

Status

```
Contract
```

Expected rule:

```
Probationary or Regular only
```

4. Click **Save**.

Expected Result

- The system should **prevent saving**.
- Validation error messages should appear beside the fields.

---

#### Step 3 — Enter Valid Data

Correct the values using valid formats.

**Note**: Employee number, phone number, and government IDs (SSS, PhilHealth, Pag-IBIG, TIN) must be unique in the database. Use unique values (if not using the provided examples below) or check the [employees CSV file](https://github.com/imperionite/oop/blob/main/src/main/resources/employees.csv) for details.

##### Example valid values for creating new employee/user (You can use the following values):

Employee Number

```sh
# Must be unique in the database if entering a different value.
10150
```

Last Name

```
Rivera
```

First Name

```
Carlos
```

Birthday

```
1995-05-10
```

Phone

```sh
# Must be unique in the database if entering a different value.
918-555-122
```

SSS

```sh
# Must be unique in the database if entering a different value.
52-0109570-1
```

PhilHealth

```sh
# Must be unique in the database if entering a different value.
123456789010
```

TIN

```sh
# Must be unique in the database if entering a different value.
876-809-433-000
```

Pag-IBIG

```sh
# Must be unique in the database if entering a different value.
123456789013
```

Status

```
Regular
```

Position

```
HR Assistant
```

5. Click **Save**.

Expected Result

- Employee is added successfully.
- The employee appears in the **employee list table**.

**Note**: Newly created employees are associated with a user account using the entered employee number. To authenticate, use the username `user-{employee_number}` and the default password `password123`.

---

#### Step 4 — Verify Database Persistence

1. Open the **H2 Database Console**.

URL

```
http://localhost:8082
```

Connection settings

```
JDBC URL: jdbc:h2:mem:payroll
User: sa
Password: (blank)
```

2. Run the query:

```sql
-- check new employee
SELECT * FROM employees WHERE employee_number = '10150';

-- check associated user
SELECT * FROM users WHERE username = 'user-10150' AND role = 'Employee';
```

Expected Result

- The new employee record appears in the table.

3. Try to authenticate the added employee/user:

username: user-10150
password: password123

---

Pass Criteria

- Validation prevents incorrect data.
- Valid employee record is saved successfully.
- Record appears in the H2 database.

---

## Test Case 5 — Update Employee Information

Feature / Area Tested
Employee Update

Objective
Verify that HR/Admin users can update employee information and that validation rules are enforced.

**Note**: Employee number, phone number, and government IDs (SSS, PhilHealth, Pag-IBIG, TIN) must be unique in the database. Use unique values (if not using the provided examples below) or check the [employees CSV file](https://github.com/imperionite/oop/blob/main/src/main/resources/employees.csv) for details.

Preconditions

- Tester is logged in as **Admin or HR**.
- At least one employee exists in the employee table.

---

### Test Steps

#### Step 1 — Select an Employee

1. Select an employee record from the table by clicking any employee.
2. Click **Update Record**.

---

#### Step 2 — Attempt Invalid Update

Modify fields with invalid values.

Example:

Phone

```
123
```

Expected rule:

```
918-621-603 format
```

TIN

```
123
```

Expected rule:

```
876-809-437-000 format
```

4. Click **Save**.

Expected Result

- The system should **reject the update**.
- Validation errors appear.

---

#### Step 3 — Enter Valid Updated Values

Update with valid values.

##### Valid update values example (can be use):

Phone

```
917-114-292
```

Position

```
Senior HR Assistant
```

Status

```
Regular
```

5. Click **Save**.

Expected Result

- Changes are saved successfully.
- The employee table reflects the updated values.

---

#### Step 4 — Verify Database Update

Open H2 console and run:

```sql
-- replace the correct value of employee number being updated
SELECT phone_number, position
FROM employees
WHERE employee_number = '10150';
```

Expected Result

- The updated values appear in the database.

---

Pass Criteria

- Invalid updates are blocked by validation.
- Valid updates are saved.
- Database reflects the updated record.

---

## Test Case 6 — Delete Employee Record

Feature / Area Tested
Employee Deletion

Objective
Verify that HR/Admin users can delete employee records and confirm the deletion in the database and authentication system.

Preconditions

- Tester is logged in as **Admin or HR**.
- The employee to be deleted exists.

Example employee

```
10150
```

---

### Test Steps

#### Step 1 — Delete Employee

1. Locate the employee record created in Test Case 4 or choose any employee that you want to delete.
2. Select the employee by clicking the employee in the table.
3. Click **Delete Record**.
4. Confirm the deletion if prompted.

Expected Result

- The employee disappears from the employee list.

---

#### Step 2 — Verify Database Removal

Open the H2 console and run:

```sql
-- verify if deleted employee exist
SELECT * FROM employees WHERE employee_number = '10150';

-- verify if deleted employee associated with user exist
SELECT * FROM users WHERE username = 'user-10150';
```

Expected Result

- The query returns **no results**.

---

#### Step 3 — Attempt Login with Deleted Employee

If the system created a user account:

Example login

```sh
# replace the correct user credential to the user/employee that you have deleted
username: user-10150
password: password123
```

Steps

1. Log out of the system.
2. Attempt to log in using the deleted employee account.

Expected Result

- Login should **fail**.
- The system should display **invalid credentials**.

---

Pass Criteria

- Employee record is removed from UI.
- Employee record is removed from the database.
- Deleted employee cannot log in.

---

## Test Case 7 – Record Attendance and Time Tracking

**Objective:**  
Verify that the system correctly records employee login and logout times and stores them in the attendance table.

**Preconditions:**

- Tester must log in as a user/employee with Employee role (e.g., `user-10001`).

### Test Procedure

1. Launch the application.
2. Log in; you will be redirected to the Attendance Management module.
3. Select the employee number of the logged-in user (e.g., `10001`) from the dropdown on the right side of the table, then click **Load Attendance**. This loads all seeded attendance records from `attendance.csv` for 2024. Newly created users have no attendance history unless manually added.
4. Click **Add Attendance**. Enter:
   - **Date** (YYYY-MM-DD format)
   - **Time In** (24-hour format)
   - **Time Out** (24-hour format)

   **Example:**

   ```
   Date: 2026-03-20
   Time In: 11:00
   Time Out: 20:00
   ```

5. Click **OK** to save the attendance record.
6. Verify that the time-in, time-out, and status appear in the attendance table.
7. Open the H2 Database Console.
8. Run this query to verify the new record:

   ```sql
   SELECT * FROM attendance WHERE employee_number = '10001' AND Date = '2026-03-20';
   ```

**Expected Results:**

- The attendance record appears in the system interface.
- The record exists in the `attendance` table with:
  - `employee_number`
  - `date`
  - `log_in`
  - `log_out`

**Pass Criteria:**  
Attendance record is successfully saved and displayed in both the GUI and database.

---

## Test Case 8 – Submit Leave Request

**Objective:**  
Verify that an employee can submit a leave request and that it is stored with status **PENDING**.

**Preconditions:**

- Tester is logged in as an employee account (e.g., `user-10034`).
- The employee exists in the `employees` table.

**Test Procedure:**

1. Launch the application.
2. Log in using employee credentials (e.g., `user-10034`).
3. Click **Leave Request** button.
4. Enter the following details:

   | Field      | Value        |
   | ---------- | ------------ |
   | Start Date | `2026-06-01` |
   | End Date   | `2026-07-01` |
   | Reason     | `Vacation`   |

5. Click **Submit Request**.
6. Navigate to **My Leave History** in the menu.
7. Verify the submitted leave request appears in the list.  
   _If not visible, click the **🔄 Refresh** button._

8. Confirm the request **Status** displays as **PENDING**.
9. Open the **H2 Database Console**.
10. Execute this query (replace `EMPLOYEE_NUMBER_USED` with actual employee number):

```sql
SELECT * FROM leave_requests
WHERE employee_number = 'EMPLOYEE_NUMBER_USED';
```

**Expected Results:**

- Leave request appears in the **My Leave History** GUI list with **Status: PENDING**.
- Database query returns one record with:
  - `employee_number` = logged-in employee
  - `start_date` = `2026-06-01`
  - `end_date` = `2026-07-01`
  - `reason` = `Vacation`
  - `status` = `PENDING`
  - `submitted_date` = current timestamp (auto-populated)

**Pass Criteria:**  
Leave request is successfully stored and visible in **both** the application GUI and `leave_requests` table.

---

## Test Case 9 – Approve or Reject Leave Request (HR)

Objective:
Verify that an HR user can approve or reject submitted leave requests and that the database updates accordingly.

Preconditions:

- A leave request must exist in the system with status PENDING.
- Tester must log in as HR user (e.g. user-10006-user-10009)
- Must perform the Test Case # 8 without re-running the app and with at least one pending leave request from an employee. Logout from that session and login with HR or Admin. This app uses In-Memory DB that is not presistence if user shutdow the running app.

Test Procedure:

1. Launch the application.
2. Log in using an HR account.
3. Navigate to the Leave Request Management module named **Manage Leaves** in the menu. Click the button.
4. Locate a leave request with status PENDING. Click the entry.
5. Select the request.
6. Click Approve or Reject
7. Confirm the action if prompted.
8. Verify that the request status changes to APPROVED.
9. Repeat the process with another request but select Reject instead (if there is another entry).
10. Verify that the status changes to REJECTED.
11. Open the H2 Database Console.
12. Execute:

```sql
SELECT * FROM leave_requests
WHERE status = 'APPROVED'
OR status = 'REJECTED';
```

13. Login the user that use in Test Case # and nviagate to the **My Leave History** and confirm if the leave was approved or reejected.

Expected Results:

- Approved requests should display status APPROVED.
- Rejected requests should display status REJECTED.
- The reviewed_by and reviewed_date fields should be populated.

Pass Criteria:

- Leave request status updates correctly in both GUI and database.

---

## Test Case 10 – Salary Calculation and IT Audit View

**Objective:**  
Verify that an IT user can access the **IT Audit** view and generate their payroll/salary calculation via **My Profile**.

**Preconditions:**

- Tester logs in as IT user (e.g., `user-10005` / `password123`).
- Attendance data exists for **2024** (Jan-May mostly empty; Jun-Dec populated).

**Test Procedure:**

1. Launch the application.

2. Log in using IT credentials:

   | Field    | Value         |
   | -------- | ------------- |
   | Username | `user-10005`  |
   | Password | `password123` |

3. Navigate to **IT Audit Frame** (also accessible to Admin user).

4. Navigate to **My Profile** module in menu.

5. In **Payroll Period** dropdown, select a month:
   - Test **January 2024** (expected empty/low attendance).
   - Test **July 2024** (expected populated attendance).

6. Verify salary calculation displays based on **Regular employee logic** (basic salary regardless of attendance).

**Expected Results:**

| Month        | Attendance Data | Salary Calculation Logic | Displayed Fields        |
| ------------ | --------------- | ------------------------ | ----------------------- |
| **Jan 2024** | Empty/Low       | **Basic Salary** (fixed) | Basic pay, total salary |
| **Jul 2024** | Populated       | **Basic Salary** (fixed) | Basic pay, total salary |
| **Status**   | Regular IT User | **Not hourly-based**     | No hour deductions      |

**Key Verification Points:**

- **Regular employees** (like IT user): Salary = **Basic Salary** (attendance irrelevant).
- **Probationary employees** (user-10022 to user-10031): Salary = **Hourly-based** (attendance-dependent).
- **Payroll Period dropdown**: Shows **January-December 2024** only.
- **IT Audit Frame**: Accessible and displays relevant audit data.

**Pass Criteria:**

- IT user successfully accesses **IT Audit Frame**.
- **My Profile** generates salary calculation using **Regular employee logic** (basic salary).
- Salary displays correctly for both empty (Jan-May) and populated (Jun-Dec) attendance months.
- No hourly deductions applied to Regular IT user.

**Alternative Test (Optional):**  
Login as **Probationary user** (e.g., `user-10022`) and verify **hourly-based calculation** applies instead.
