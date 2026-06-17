package com.motorph.oop.tests;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeValidator;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EmployeeValidatorTest {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeValidatorTest.class);

    @Test
    void testValidEmployeeFields() {
        logger.info("Testing valid employee fields");
        EmployeeValidator.ValidationResult result = EmployeeValidator.validateAndPopulate(
                validFields(),
                true,
                List.of("Garcia, Manuel III"));

        Employee employee = result.getEmployee();

        assertTrue(result.isValid());
        assertNotNull(employee);
        assertEquals("10001", employee.getEmployeeNumber());
        assertEquals("Garcia", employee.getLastName());
        assertEquals("Manuel III", employee.getFirstName());
        logger.info("Valid employee fields passed validation for {}", employee.getEmployeeNumber());
    }

    @Test
    void testInvalidEmployeeNumber() {
        logger.info("Testing invalid employee number");
        String[] fields = validFields();
        fields[0] = "123";

        EmployeeValidator.ValidationResult result = EmployeeValidator.validateAndPopulate(
                fields,
                true,
                List.of("Garcia, Manuel III"));

        assertFalse(result.isValid());
        assertEquals("Use 5 digits", result.getErrors()[0]);
        logger.info("Invalid employee number rejected with error: {}", result.getErrors()[0]);
    }

    @Test
    void testMissingRequiredLastName() {
        logger.info("Testing missing required last name");
        String[] fields = validFields();
        fields[1] = "";

        EmployeeValidator.ValidationResult result = EmployeeValidator.validateAndPopulate(
                fields,
                true,
                List.of("Garcia, Manuel III"));

        assertFalse(result.isValid());
        assertEquals("Required", result.getErrors()[1]);
        logger.info("Missing last name rejected with error: {}", result.getErrors()[1]);
    }

    private String[] validFields() {
        return new String[]{
                "10001",
                "Garcia",
                "Manuel III",
                "1983-10-11",
                "Makati City",
                "966-860-270",
                "44-4506057-3",
                "820126853951",
                "442-605-657-000",
                "691295330870",
                "Regular",
                "Chief Executive Officer",
                "Garcia, Manuel III",
                "90000",
                "1500",
                "2000",
                "1000",
                "",
                ""
        };
    }
}
