package com.motorph.oop.app;

import com.motorph.oop.dao.IEmployeeDao;
import com.motorph.oop.dao.EmployeeDaoImpl;
import com.motorph.oop.service.IAuthService;
import com.motorph.oop.service.AuthServiceImpl;
import com.motorph.oop.service.IPayrollService;
import com.motorph.oop.service.PayrollServiceImpl;
import com.motorph.oop.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the MotorPH Employee & Payroll System
 *
 * Responsibilities:
 * 1. Sets up the look and feel of the Swing UI.
 * 2. Instantiates concrete implementations (Impl classes) of service and DAO interfaces.
 * 3. Injects dependencies into the UI layer (LoginFrame).
 * 4. Launches the application safely on the Swing Event Dispatch Thread (EDT).
 *
 * Key OOP Principles Demonstrated:
 * - Dependency Inversion: UI depends on interfaces (IEmployeeDao, IPayrollService, IAuthService)
 *   rather than concrete implementations.
 * - Single Responsibility: This class only handles initialization & wiring, no business logic.
 * - Encapsulation: UI never accesses the internal logic of services or DAO directly.
 *
 * Important Notes for Team Members:
 * - NEVER call EmployeeDaoImpl, PayrollServiceImpl, or AuthServiceImpl directly in any view.
 * - Views interact only with interfaces (e.g., IEmployeeDao) to maintain loose coupling.
 * - This scaffolding ensures each member can work independently and safely.
 */
public class Main {

    public static void main(String[] args) {
        // -------------------------------
        // Configure UI appearance
        // -------------------------------
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // -------------------------------
        // Initialize "Engines"
        // -------------------------------
        // Employee DAO: Responsible for CRUD operations on employee data
        IEmployeeDao employeeDao = new EmployeeDaoImpl();

        // Payroll Service: Responsible for gross/net pay calculation
        IPayrollService payrollService = new PayrollServiceImpl();

        // Authentication Service: Responsible for login and RBAC
        IAuthService authService = new AuthServiceImpl();

        // -------------------------------
        // Launch UI (Swing EDT)
        // -------------------------------
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(authService, employeeDao, payrollService);
            loginFrame.setVisible(true);
        });

        // -------------------------------
        // Console Confirmation
        // -------------------------------
        System.out.println(">>> MotorPH Employee & Payroll System Started Successfully.");
        System.out.println(">>> Roles Configured: HR, PAYROLL, EMPLOYEE.");
    }
}
