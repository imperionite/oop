package com.motorph.oop.app;

import com.motorph.oop.dao.*;
import com.motorph.oop.infrastructure.DatabaseSeeder;
import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.view.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("🚀 Starting MotorPH Payroll & HRIS (H2)");
            
            // 1. SEED H2 from CSV
            DatabaseSeeder.seedAllData();
            
            // 2. CREATE USERS from employees.csv (not H2)
            H2UserDao userDao = new H2UserDao();
            userDao.initializeCredentialsFromCSV();
            
            System.out.println("👤 Logins:");
            System.out.println("   admin / admin123 → ADMIN");
            System.out.println("   user-10001 / password123 → Check role");
            
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { H2DatabaseManager.shutdown(); } catch (Exception e) {}
            }));
            
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
