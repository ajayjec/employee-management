---
applyTo: "src/test/**"
---

# Copilot Test Generation Guidelines

When generating tests for this project, always follow these rules:

## 1. Use Correct Test Slice Annotations

| Class Type | Annotation |
|-----------|------------|
| Controller | `@WebMvcTest(ControllerClass.class)` |
| Service | `@ExtendWith(MockitoExtension.class)` |
| Repository | `@DataJpaTest` |
| Model / Util | Plain JUnit 5 (no Spring context) |
| Full Integration | `@SpringBootTest` |

## 2. Mock Correctly

- Use `@MockitoBean` (Spring Boot 3.4+) instead of `@MockBean`
- Use `@Mock` + `@InjectMocks` for Mockito-only tests
- Always verify mock interactions: `verify(repo, times(1)).save(any())`

## 3. Assertions

- Import from `org.junit.jupiter.api.Assertions.*`
- Use `assertNotNull`, `assertEquals`, `assertTrue`, `assertThrows`
- Avoid `assert` keyword (Java built-in assertion)

## 4. Request Body in MockMvc

```java
mockMvc.perform(post("/api/employees")
    .contentType(MediaType.APPLICATION_JSON)
    .content(objectMapper.writeValueAsString(requestObject)))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.id").value(1));
```

## 5. Test Data

```java
private static final String VALID_NAME = "John Doe";
private static final String VALID_DESIGNATION = "Software Engineer";
private static final Long VALID_ID = 1L;
```

## 6. Repository Tests

```java
@Autowired
private TestEntityManager entityManager;

@Test
void shouldFindById() {
    Employee saved = entityManager.persistAndFlush(new Employee("John", "Dev"));
    Optional<Employee> found = repository.findById(saved.getId());
    assertTrue(found.isPresent());
}
```
