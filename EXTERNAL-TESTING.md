# External QA Test Cases

## Test Case 1 — Application Startup

**Feature / Area Tested**
Application Startup

**Objective**
Verify that the Java application launches successfully and displays the main login interface.

**Preconditions**

- Java JDK 17 or later is installed.
- Maven or Maven Wrapper is available.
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

# Test Case 2 — Valid User Login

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
# employee with employee number 10033
username: user-10033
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

# Test Case 3 — Invalid Login Handling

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

**Note**: Employee number, phone number, and government IDs (SSS, PhilHealth, Pag-IBIG, TIN) must be unique in the database. Use unique values (not the provided examples) or check the [employees CSV file](https://github.com/imperionite/oop/blob/main/src/main/resources/employees.csv) for details.

Example valid values:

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

```sh
# check new employee
SELECT * FROM employees WHERE employee_number = '10150';

# check associated user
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

**Note**: Employee number, phone number, and government IDs (SSS, PhilHealth, Pag-IBIG, TIN) must be unique in the database. Use unique values (not the provided examples) or check the [employees CSV file](https://github.com/imperionite/oop/blob/main/src/main/resources/employees.csv) for details.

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

Example:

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

```sh
# replace the correct value of employee number updated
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

```sh
# verify if deleted employee exist
SELECT * FROM employees WHERE employee_number = '10150';

# verify if deleted employee associated with user exist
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
