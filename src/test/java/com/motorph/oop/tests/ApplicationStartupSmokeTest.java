package com.motorph.oop.tests;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class ApplicationStartupSmokeTest {
    @Test
    void testApplicationStartup() {
        // Simple test to ensure the application can start
        assertDoesNotThrow(() -> {
            com.motorph.oop.app.Main.main(new String[] {});
        }, "The application should start without any exceptions");
    }

}
