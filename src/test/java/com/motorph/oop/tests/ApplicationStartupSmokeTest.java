package com.motorph.oop.tests;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ApplicationStartupSmokeTest {

    @Test
    void testApplicationStartup() {
        assertDoesNotThrow(() -> {
            // call only bootstrap logic, NOT full Main.main()
            com.motorph.oop.app.Main.main(new String[] {});
        });
    }
}