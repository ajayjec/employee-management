# Coding Task

## Task Description

<!-- Describe the feature, bug fix, or refactoring task here -->

## Scope

- **Layer(s) affected:** <!-- Controller / Service / Repository / Model / All -->
- **New files required:** <!-- Yes / No -->
- **Tests required:** <!-- Yes / No -->

## Acceptance Criteria

- [ ] <!-- Criterion 1 -->
- [ ] <!-- Criterion 2 -->
- [ ] <!-- Criterion 3 -->

## Additional Context

<!-- Links to Jira ticket, design doc, or relevant code snippets -->

---

## Coding Standards Reminder

- Classes/interfaces: `PascalCase`
- Methods/variables: `camelCase`
- Constants: `UPPER_SNAKE_CASE`
- All public methods must have Javadoc
- DTOs must be used for API request/response — never expose JPA entities directly
- Handle exceptions with `@RestControllerAdvice` global handler
- Use `ResponseEntity<T>` for all controller return types
