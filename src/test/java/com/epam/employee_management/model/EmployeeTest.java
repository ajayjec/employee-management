package com.epam.employee_management.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Employee entity class.
 * Tests constructors, getters, setters, and toString method.
 */
class EmployeeTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_DESIGNATION = "Software Engineer";
    private static final Long VALID_ID = 1L;
    
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
    }

    @Test
    @DisplayName("Should create employee with default constructor")
    void shouldCreateEmployeeWhenUsingDefaultConstructor() {
        Employee newEmployee = new Employee();
        assertNotNull(newEmployee);
        assertNull(newEmployee.getId());
        assertNull(newEmployee.getEmployeeName());
        assertNull(newEmployee.getEmployeeDesignation());
    }

    @Test
    @DisplayName("Should create employee with parameterized constructor")
    void shouldCreateEmployeeWhenUsingParameterizedConstructor() {
        Employee newEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);
        assertNotNull(newEmployee);
        assertNull(newEmployee.getId());
        assertEquals(VALID_NAME, newEmployee.getEmployeeName());
        assertEquals(VALID_DESIGNATION, newEmployee.getEmployeeDesignation());
    }

    @Test
    @DisplayName("Should set and get ID correctly")
    void shouldSetAndGetIdWhenValidIdProvided() {
        employee.setId(VALID_ID);
        assertEquals(VALID_ID, employee.getId());
    }

    @Test
    @DisplayName("Should handle null ID correctly")
    void shouldHandleNullIdWhenNullIdSet() {
        employee.setId(null);
        assertNull(employee.getId());
    }

    @Test
    @DisplayName("Should set and get employee name correctly")
    void shouldSetAndGetEmployeeNameWhenValidNameProvided() {
        employee.setEmployeeName(VALID_NAME);
        assertEquals(VALID_NAME, employee.getEmployeeName());
    }

    @Test
    @DisplayName("Should handle null employee name correctly")
    void shouldHandleNullEmployeeNameWhenNullNameSet() {
        employee.setEmployeeName(null);
        assertNull(employee.getEmployeeName());
    }

    @Test
    @DisplayName("Should handle empty employee name correctly")
    void shouldHandleEmptyEmployeeNameWhenEmptyStringSet() {
        employee.setEmployeeName("");
        assertEquals("", employee.getEmployeeName());
    }

    @Test
    @DisplayName("Should set and get employee designation correctly")
    void shouldSetAndGetEmployeeDesignationWhenValidDesignationProvided() {
        employee.setEmployeeDesignation(VALID_DESIGNATION);
        assertEquals(VALID_DESIGNATION, employee.getEmployeeDesignation());
    }

    @Test
    @DisplayName("Should handle null employee designation correctly")
    void shouldHandleNullEmployeeDesignationWhenNullDesignationSet() {
        employee.setEmployeeDesignation(null);
        assertNull(employee.getEmployeeDesignation());
    }

    @Test
    @DisplayName("Should return correct string representation")
    void shouldReturnCorrectStringWhenToStringCalled() {
        employee.setId(VALID_ID);
        employee.setEmployeeName(VALID_NAME);
        employee.setEmployeeDesignation(VALID_DESIGNATION);
        String expected = "Employee{id=" + VALID_ID + ", employeeName='" + VALID_NAME + "', employeeDesignation='" + VALID_DESIGNATION + "'}";
        assertEquals(expected, employee.toString());
    }

    @Test
    @DisplayName("Should handle special characters in employee name")
    void shouldHandleSpecialCharactersWhenEmployeeNameContainsSpecialChars() {
        String nameWithSpecialChars = "John O'Connor-Smith";
        employee.setEmployeeName(nameWithSpecialChars);
        assertEquals(nameWithSpecialChars, employee.getEmployeeName());
    }

    @Test
    @DisplayName("Should maintain object state consistency")
    void shouldMaintainStateConsistencyWhenMultipleOperationsPerformed() {
        employee.setId(VALID_ID);
        employee.setEmployeeName(VALID_NAME);
        employee.setEmployeeDesignation(VALID_DESIGNATION);
        assertEquals(VALID_ID, employee.getId());
        assertEquals(VALID_NAME, employee.getEmployeeName());
        assertEquals(VALID_DESIGNATION, employee.getEmployeeDesignation());
    }
}
