package com.motorph.oop.service;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;

import java.util.List;

public class EmployeeService {

    private final EmployeeDaoInterface employeeDao;
    private final UserService userService;
     private final AttendanceService attendanceService;

    public EmployeeService() {
        this.employeeDao = new H2EmployeeDao();
        this.userService = new UserService();
        this.attendanceService = new AttendanceService();
    }

    public List<Employee> getAllEmployees() {
        return employeeDao.getAllEmployees();
    }

    public Employee findEmployeeById(String id) {
        return employeeDao.findById(id);
    }

    public void addEmployee(Employee employee) {
        if (employeeDao.findById(employee.getEmployeeNumber()) != null
                || userService.userExistsByEmployeeNumber(employee.getEmployeeNumber())) {
            throw new RuntimeException("Employee ID already exists");
        }

        // Step 1: Insert employee first
        employeeDao.addEmployee(employee);

        // Step 2: Only create login if employee insert succeeds
        userService.createUserForEmployee(employee.getEmployeeNumber());
    }

    public void updateEmployee(Employee employee) {
        employeeDao.updateEmployee(employee);
    }

    // public void deleteEmployee(String employeeNumber) {

    //     userService.deleteUserByEmployeeNumber(employeeNumber);


    //     employeeDao.deleteEmployee(employeeNumber);
    // }

    public void deleteEmployee(String employeeNumber) {

    try {

        // 1 remove login
        userService.deleteUserByEmployeeNumber(employeeNumber);

        // 2 remove attendance
        attendanceService.deleteAttendanceByEmployee(employeeNumber);

        // 3 remove employee
        employeeDao.deleteEmployee(employeeNumber);

    } catch (Exception e) {
        throw new RuntimeException("Failed to fully delete employee: " + employeeNumber, e);
    }
}
}
