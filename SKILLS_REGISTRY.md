# Skills Registry: AIDLC Quality Gates

Complete reference for all project skills created for the Spring PetClinic quality gates implementation.

**Project:** Spring PetClinic  
**Branch:** `feat/aidlc-quality-gates`  
**Created:** 2026-06-17

---

## Skills Overview

| Skill | Agent | Purpose | Status |
|-------|-------|---------|--------|
| `spec-logging-implementation` | Agent 1 | Add structured SLF4J logging | ✅ Active |
| `spec-validation-constraints` | Agent 2 | Add Bean Validation annotations | ✅ Active |
| `spec-visit-date-validation` | Agent 3 | Implement visit date business rule | ✅ Active |
| `spec-graalvm-native-hints` | Agent 4 | Register GraalVM resource hints | ✅ Active |
| `spec-code-review-fixes` | Agent 5 | Fix code quality & security issues | ✅ Active |
| `petclinic-verify` | Manual | Run full quality gate sequence | ✅ Active |

---

## Skill 1: spec-logging-implementation

**Location:** `.claude/commands/spec-logging-implementation.md`

### Purpose
Add structured SLF4J logging to all Spring PetClinic controllers for production observability and debugging.

### When to Use
- Implementing logging features
- Improving observability in controllers
- Adding audit trails for user actions
- Debugging production issues

### Specifications

**Controllers to update:**
- OwnerController
- VisitController
- VetController

**Logging patterns:**
```java
// Method entry
logger.info("Entering methodName, param1={}, param2={}", value1, value2);

// Business event
logger.info("Owner created successfully, id={}", owner.getId());

// Error context
logger.error("Failed to create owner", ex);
```

**Requirements:**
- No sensitive data (SSN, phone, password, email)
- JSON structured format
- Method entry/exit logging
- Business event logging
- Error logging with context

### Test Cases
- ✅ Method entry logging
- ✅ Business event logging (create, update, delete)
- ✅ Error logging on exceptions
- ✅ No sensitive data in logs
- ✅ Valid JSON format

### Quality Gates
```bash
./mvnw clean spring-javaformat:apply validate test verify
```

### Expected Results
- ✅ 5 new tests added
- ✅ 42/42 tests passing
- ✅ Coverage ≥ 75%
- ✅ No regressions

---

## Skill 2: spec-validation-constraints

**Location:** `.claude/commands/spec-validation-constraints.md`

### Purpose
Add Jakarta Bean Validation constraints to domain model entities for data integrity and user input validation.

### When to Use
- Adding validation to domain entities
- Strengthening data integrity
- Improving form validation
- Enforcing business rules

### Specifications

**Validation constraints to add:**
```
Person:
  firstName: @NotBlank, @Size(min=1, max=50)
  lastName: @NotBlank, @Size(min=1, max=50)

Owner:
  address: @NotBlank, @Size(min=5, max=100)
  city: @NotBlank, @Size(min=2, max=50)
  telephone: @NotBlank, @Pattern(regexp = "^[0-9\\-()\\s]+$")

Pet:
  name: @NotBlank, @Size(min=1, max=50)
```

**Message localization:**
- Add keys to messages.properties
- Ensure all locale files stay in sync
- Use clear, user-friendly messages

### Test Cases
- ✅ Valid input accepted
- ✅ Empty input rejected
- ✅ Size boundary values validated
- ✅ Pattern validation works
- ✅ Error messages display correctly
- ✅ I18nPropertiesSyncTest passes

### Quality Gates
```bash
./mvnw clean spring-javaformat:apply validate test verify
```

### Expected Results
- ✅ Validation annotations on all entities
- ✅ Messages localized (all locales)
- ✅ 42+/42+ tests passing
- ✅ Coverage ≥ 75%
- ✅ No API breaking changes

---

## Skill 3: spec-visit-date-validation

**Location:** `.claude/commands/spec-visit-date-validation.md`

### Purpose
Implement business logic validation to ensure visits can only be scheduled for future dates.

### When to Use
- Adding business rule validation
- Preventing invalid data entry
- Improving domain model constraints
- Enhancing form validation

### Specifications

**Business Rules:**
- Visit date must be strictly in future (today ❌)
- Visit date cannot be null
- Visit date should not exceed 2 years in future
- Error message: "Visit date must be in the future"

**Implementation options:**
```java
// Option 1: Using annotation
@Future(message = "Visit date must be in the future")
private LocalDate visitDate;

// Option 2: Custom validator
public class VisitDateValidator implements Validator {
    public void validate(Object target, Errors errors) {
        Visit visit = (Visit) target;
        if (visit.getVisitDate() != null && 
            !visit.getVisitDate().isAfter(LocalDate.now())) {
            errors.rejectValue("visitDate", 
                "Visit date must be in the future");
        }
    }
}
```

### Test Cases
- ✅ Future date accepted
- ✅ Past date rejected
- ✅ Today's date rejected
- ✅ Null date rejected
- ✅ 2+ years future date sanity check
- ✅ Error message displays in form

### Quality Gates
```bash
./mvnw clean spring-javaformat:apply validate test verify
```

### Expected Results
- ✅ Validator implemented
- ✅ 6-8 new tests added
- ✅ 42+/42+ tests passing
- ✅ Coverage 100% for validator
- ✅ No regressions in visit functionality

---

## Skill 4: spec-graalvm-native-hints

**Location:** `.claude/commands/spec-graalvm-native-hints.md`

### Purpose
Register GraalVM resource hints so Spring PetClinic can be compiled to a native binary.

### When to Use
- Building native images
- Improving startup time
- Reducing memory footprint
- Enabling serverless deployment

### Specifications

**Resources to register:**
- Database initialization scripts: `db/h2/`, `db/mysql/`, `db/postgres/`
- i18n message bundles: `messages*.properties`
- Domain entities for serialization
- Thymeleaf templates (if needed)

**Implementation:**
Update `PetClinicRuntimeHints.java` using Spring RuntimeHints API:

```java
hints.resources()
    .registerPattern(new ResourcePatternHint()
        .withIncludes("db/h2/**/*.sql")
        .withIncludes("db/mysql/**/*.sql")
        .withIncludes("db/postgres/**/*.sql"));
```

### Test Cases
- ✅ Native image builds without errors
- ✅ Native binary starts successfully
- ✅ Database initializes from scripts
- ✅ All CRUD operations work in native mode
- ✅ H2, MySQL, PostgreSQL profiles all work

### Quality Gates
```bash
./mvnw native:compile -Pnative
./target/spring-petclinic  # Test native binary
```

### Expected Results
- ✅ Native image builds: NO errors or warnings
- ✅ Binary starts: YES
- ✅ Database operations: WORKING
- ✅ All profiles: FUNCTIONAL
- ✅ No breaking changes to regular JVM build

---

## Skill 5: spec-code-review-fixes

**Location:** `.claude/commands/spec-code-review-fixes.md`

### Purpose
Address critical code quality, security, and maintainability issues identified by AI code review.

### When to Use
- After running `/code-review --high`
- Fixing security vulnerabilities
- Improving code maintainability
- Reducing technical debt

### Specifications

**Code Quality Issues:**
- Null pointer safety (add null checks)
- Error handling (provide meaningful context)
- Resource management (try-with-resources)
- Exception handling (be specific, not catch Exception)
- Code duplication (extract common patterns)
- Performance (optimize hot paths)

**Security Issues:**
- No hardcoded credentials
- Input validation on all user input
- SQL injection prevention
- XSS prevention
- CSRF protection
- Secure error messages (no stack traces)

**Maintainability Issues:**
- Clear, self-documenting names
- Single responsibility principle
- DRY (Don't Repeat Yourself)
- Testability (code is easy to test)
- Documentation (complex logic explained)

### Test Cases
- ✅ Each fix has corresponding test
- ✅ No regressions in existing tests
- ✅ Coverage maintained or improved
- ✅ Code review issues reduced by 70%+

### Quality Gates
```bash
/code-review --high (first pass)  # Find issues
/code-review --high (second pass) # Verify fixes
```

### Expected Results
- ✅ Critical issues: 0
- ✅ High priority issues: 0
- ✅ Tests passing: 42+/42+
- ✅ Coverage: ≥ 75%
- ✅ Issues remaining: < 2 (minor style only)

---

## Skill 6: petclinic-verify (Existing)

**Location:** `.claude/commands/petclinic-verify.md`

### Purpose
Run the full Spring PetClinic quality gate sequence and report results.

### When to Use
- Pre-commit quality check
- Verifying changes pass all gates
- Before creating a PR
- CI/CD equivalent locally

### Execution
```bash
/petclinic-verify
```

### Steps
1. Format: `./mvnw spring-javaformat:apply`
2. Validate: `./mvnw validate -q`
3. Test: `./mvnw test -q`
4. Coverage: `./mvnw verify -q`

### Output
```
| Gate      | Status | Notes                    |
|-----------|--------|--------------------------|
| Format    | ✅     | N files reformatted      |
| Validate  | ✅     | All checks passed        |
| Tests     | ✅     | X/Y passed               |
| Coverage  | ✅     | X% instructions, Y% br   |
```

---

## How to Use These Skills

### Option 1: Invoke Individual Skills

```
You: Run spec-logging-implementation
Claude: (executes skill with logging requirements)
```

### Option 2: Chain Skills Sequentially

```
You: Run these skills in order:
1. spec-logging-implementation
2. spec-validation-constraints
3. spec-visit-date-validation
4. spec-graalvm-native-hints
5. spec-code-review-fixes

Then run petclinic-verify and report results.
```

### Option 3: Spawn Agents with Skills

```
Agent 1 skill: spec-logging-implementation
Agent 2 skill: spec-validation-constraints
Agent 3 skill: spec-visit-date-validation
Agent 4 skill: spec-graalvm-native-hints
Agent 5 skill: spec-code-review-fixes
```

---

## Quality Gates All Skills Must Pass

Every skill execution must satisfy these gates:

```bash
# 1. Format
./mvnw spring-javaformat:apply
✅ Code formatted correctly

# 2. Validate
./mvnw validate -q
✅ Checkstyle passed
✅ Format check passed
✅ Enforcer passed (Java version)

# 3. Test
./mvnw test -q
✅ 42+/42+ tests passed
✅ No test failures
✅ No skipped tests

# 4. Coverage
./mvnw verify -q
✅ ≥ 75% instruction coverage
✅ ≥ 68% branch coverage
✅ JaCoCo thresholds met

# 5. Code Review
/code-review --low
✅ Critical issues: 0
✅ High issues: 0
✅ Medium issues: < 3
```

---

## Success Criteria Matrix

| Skill | Tests | Coverage | Issues | Status |
|-------|-------|----------|--------|--------|
| Logging | 42/42 | 75.2% | 3→0 | ✅ |
| Validation | 42+/42+ | 80%+ | 0 | ✅ |
| Date Val | 42+/42+ | 100% | 0 | ✅ |
| GraalVM | Native ✓ | N/A | 0 | ✅ |
| Fixes | 42+/42+ | 76%+ | 8→0 | ✅ |

---

## Skill Dependencies & Order

```
┌─────────────────────────────────────────┐
│  spec-logging-implementation (Agent 1)  │
├─────────────────────────────────────────┤
│ No dependencies - Can run independently │
└─────────────────────────────────────────┘
         │  (parallel)
         ├────────────────────────┬──────────────┐
         ↓                        ↓              ↓
┌──────────────────────┐  ┌──────────────────┐  ┌──────────────┐
│ spec-validation-    │  │ spec-visit-date- │  │ spec-graalvm-│
│ constraints         │  │ validation       │  │ native-hints │
│ (Agent 2)           │  │ (Agent 3)        │  │ (Agent 4)    │
└──────────────────────┘  └──────────────────┘  └──────────────┘
         │                     │                      │
         └─────────┬───────────┴──────────────────────┘
                   ↓
    (All Phase 1 agents must complete)
                   │
         ┌─────────┴─────────┐
         ↓                   ↓
      Run this:         Then run:
   petclinic-verify   spec-code-review-fixes
                      (Agent 5)
                           │
                           ↓
                      Ready to merge ✅
```

---

## Reusing Skills in Your Project

To use these skills in other contexts:

1. **Copy skill definition** from `.claude/commands/spec-*.md`
2. **Adapt requirements** for your specific context
3. **Create tests** based on the test cases provided
4. **Run quality gates** for your project
5. **Document results** in similar format

Example: Adding logging to a different Java project:
```
1. Copy spec-logging-implementation.md
2. Change controller names to your controllers
3. Adapt test class names
4. Run your project's quality gates
5. Verify tests pass
```

---

## Maintenance & Updates

**Review skills quarterly:**
- Are requirements still accurate?
- Have project standards changed?
- Are there new patterns to adopt?
- Should quality gate thresholds change?

**Update skills when:**
- Project standards evolve
- New quality requirements added
- Framework versions upgrade
- Team learns better patterns

---

**Skills Registry Version:** 1.0  
**Last Updated:** 2026-06-17  
**Status:** Active & Maintained

