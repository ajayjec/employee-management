package com.epam.employee_management.repository;

import com.epam.employee_management.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for EmployeeRepository.
 * Tests JPA repository operations with in-memory H2 database.
 */
@DataJpaTest
class EmployeeRepositoryTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_DESIGNATION = "Software Engineer";
    private static final String ANOTHER_NAME = "Jane Smith";
    private static final String ANOTHER_DESIGNATION = "Senior Developer";

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee(VALID_NAME, VALID_DESIGNATION);
    }

    @Test
    @DisplayName("Should save employee successfully when valid employee provided")
    void shouldSaveEmployeeWhenValidEmployeeProvided() {
        Employee savedEmployee = employeeRepository.save(testEmployee);
        assertNotNull(savedEmployee);
        assertNotNull(savedEmployee.getId());
        assertEquals(VALID_NAME, savedEmployee.getEmployeeName());
        assertEquals(VALID_DESIGNATION, savedEmployee.getEmployeeDesignation());
    }

    @Test
    @DisplayName("Should generate ID automatically when employee saved")
    void shouldGenerateIdWhenEmployeeSaved() {
        assertNull(testEmployee.getId());
        Employee savedEmployee = employeeRepository.save(testEmployee);
        assertNotNull(savedEmployee.getId());
        assertTrue(savedEmployee.getId() > 0);
    }

    @Test
    @DisplayName("Should find employee by ID when employee exists")
    void shouldFindEmployeeByIdWhenEmployeeExists() {
        Employee savedEmployee = entityManager.persistAndFlush(testEmployee);
        Optional<Employee> foundEmployee = employeeRepository.findById(savedEmployee.getId());
        assertTrue(foundEmployee.isPresent());
        assertEquals(VALID_NAME, foundEmployee.get().getEmployeeName());
    }

    @Test
    @DisplayName("Should return empty optional when employee not found by ID")
    void shouldReturnEmptyOptionalWhenEmployeeNotFoundById() {
        Optional<Employee> foundEmployee = employeeRepository.findById(999L);
        assertFalse(foundEmployee.isPresent());
    }

    @Test
    @DisplayName("Should find all employees when multiple employees exist")
    void shouldFindAllEmployeesWhenMultipleEmployeesExist() {
        entityManager.persistAndFlush(new Employee(VALID_NAME, VALID_DESIGNATION));
        entityManager.persistAndFlush(new Employee(ANOTHER_NAME, ANOTHER_DESIGNATION));
        List<Employee> allEmployees = employeeRepository.findAll();
        assertNotNull(allEmployees);
        assertEquals(2, allEmployees.size());
    }

    @Test
    @DisplayName("Should delete employee successfully when employee exists")
    void shouldDeleteEmployeeWhenEmployeeExists() {
        Employee savedEmployee = entityManager.persistAndFlush(testEmployee);
        Long employeeId = savedEmployee.getId();
        employeeRepository.delete(savedEmployee);
        entityManager.flush();
        assertNull(entityManager.find(Employee.class, employeeId));
    }

    @Test
    @DisplayName("Should handle null employee name with database constraints")
    void shouldHandleNullEmployeeNameWhenConstraintsApplied() {
        assertThrows(DataIntegrityViolationException.class, () -> {
            employeeRepository.save(new Employee(null, VALID_DESIGNATION));
            entityManager.flush();
        });
    }
}
