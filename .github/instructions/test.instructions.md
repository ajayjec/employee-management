---
applyTo: "src/test/**"
---

# Test Authoring Guidelines

## Framework & Annotations

- Use JUnit 5 (`@Test`, `@BeforeEach`, `@DisplayName`, `@ExtendWith`)
- Use Mockito (`@Mock`, `@InjectMocks`, `@ExtendWith(MockitoExtension.class)`) for unit tests
- Use `@WebMvcTest` + `@MockitoBean` for controller slice tests
- Use `@DataJpaTest` + `TestEntityManager` for repository tests

## Naming

- Test class: `<ClassUnderTest>Test` — e.g., `EmployeeServiceTest`
- Test method: `should<Expected>When<Condition>` — e.g., `shouldReturnEmployeeWhenValidIdProvided`
- Use `@DisplayName` with readable English description

## Structure (AAA Pattern)

```java
@Test
@DisplayName("Should return employee when valid ID is provided")
void shouldReturnEmployeeWhenValidIdProvided() {
    // Arrange
    Long id = 1L;
    Employee expected = new Employee("John", "Engineer");
    when(repo.findById(id)).thenReturn(Optional.of(expected));

    // Act
    Employee result = service.getById(id);

    // Assert
    assertNotNull(result);
    assertEquals("John", result.getEmployeeName());
}
```

## Constants

- Use `private static final` constants for test data — no magic strings/numbers
- Example: `private static final String VALID_NAME = "John Doe";`

## Coverage Requirements

- All public methods must be covered
- Both happy path AND at least one error/edge case per method
- Minimum 80% branch coverage

## What NOT to Do

- Do NOT test private methods directly
- Do NOT use `Thread.sleep()` in tests
- Do NOT share mutable state between tests
- Do NOT catch exceptions in tests — let JUnit handle them (or use `assertThrows`)
