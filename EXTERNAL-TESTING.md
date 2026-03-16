# External QA Test Cases

## Test Case 1 — Application Startup

**Feature / Area Tested**
Application Startup

**Objective**
Verify that the Java application launches successfully and displays the main login interface.

**Preconditions**

* Java JDK 17 or later is installed.
* Maven or Maven Wrapper is available.
* The tester has cloned or fork the project.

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

* The application starts successfully.
* A graphical **Login Window** appears.
* No runtime exceptions or crash messages appear in the console.

**Pass Criteria**

* The login interface loads and the system is responsive.

---

# Test Case 2 — Valid User Login

**Feature / Area Tested**
User Login Authentication

**Objective**
Verify that valid user credentials allow access to the system dashboard.

**Preconditions**

* The application is already running.
* The login window is visible.

**Test Steps**

1. Locate the login fields in the application window.
2. Enter the administrator credentials or select from the [employees (employees.csv)](https://github.com/imperionite/oop/blob/main/src/main/resources/employees.csv) using their employee number, using this format `user-{employee number}` and the default password to all employee is `password123`.

```sh
# admin
username: admin
password: admin123

OR

# employee with employee number 10033
username: user-10033
password: password123

```

3. Click the **Login** button.
4. Wait for the authentication process to complete.

**Expected Result**

* The system authenticates the credentials.
* The **Main Dashboard / MainFrame** opens.
* The user gains access to system modules according to the **ADMIN role**.

**Pass Criteria**

* Login succeeds and the main system interface loads.

---

# Test Case 3 — Invalid Login Handling

**Feature / Area Tested**
Invalid Login Handling

**Objective**
Verify that the system properly rejects incorrect login credentials.

**Preconditions**

* The application is running.
* The login screen is visible.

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

* The system rejects the login attempt.
* An **error message or alert dialog** appears indicating invalid credentials.
* The login screen remains visible.
* The user is **not granted access to the main system**.

**Pass Criteria**

* Access is denied and the system remains stable.

---

