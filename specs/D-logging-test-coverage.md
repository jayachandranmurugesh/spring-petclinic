# Spec D — Logging Test Coverage

## Target Goal
Create integration tests that verify the structured logging added in Spec A is actually emitted at the correct log levels. Use Logback test appender to capture logs and assert that expected log statements appear.

## Why It Matters
Logging code without tests is dead code. A refactoring could remove log statements and CI wouldn't catch it. Tests ensure observability stays alive.

## Files to Create
```
src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerLoggingTests.java
src/test/java/org/springframework/samples/petclinic/owner/PetControllerLoggingTests.java
src/test/java/org/springframework/samples/petclinic/owner/VisitControllerLoggingTests.java
src/test/java/org/springframework/samples/petclinic/vet/VetControllerLoggingTests.java
```

## Test Pattern

Each test class should:
1. Use `@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)` 
2. Inject `TestRestTemplate` and `ListAppender<ILoggingEvent>` 
3. Add a Logback test appender via `@Configuration` to capture logs
4. Test each major controller method that produces logs

### Example Test Structure for OwnerControllerLoggingTests
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class OwnerControllerLoggingTests {
  
  @LocalServerPort
  int port;
  
  @Autowired
  private TestRestTemplate restTemplate;
  
  private ListAppender<ILoggingEvent> listAppender;
  
  @BeforeEach
  void setup() {
    Logger logger = (Logger) LoggerFactory.getLogger("org.springframework.samples.petclinic.owner");
    listAppender = new ListAppender<>();
    listAppender.start();
    logger.addAppender(listAppender);
  }
  
  @AfterEach
  void teardown() {
    Logger logger = (Logger) LoggerFactory.getLogger("org.springframework.samples.petclinic.owner");
    logger.detachAppender(listAppender);
  }
  
  @Test
  void ownerCreation_LogsInfoEvent() {
    // POST /owners/new with valid data
    // Assert listAppender contains message matching "Owner created: id=.*"
    // Assert level is INFO
  }
  
  @Test
  void ownerSearch_LogsDebugEvent() {
    // GET /owners?lastName=Franklin
    // Assert listAppender contains "Owner search: lastName='Franklin'"
    // Assert level is DEBUG
  }
  
  @Test
  void ownerNotFound_LogsWarnEvent() {
    // GET /owners?lastName=NonExistent
    // Assert listAppender contains "No owners found"
    // Assert level is WARN
  }
}
```

## Acceptance Criteria
- [ ] All 4 test classes created and named with `*LoggingTests` suffix
- [ ] Each test uses Logback `ListAppender<ILoggingEvent>` to capture logs
- [ ] Tests cover: creation success, update success, search success, search no-results, validation failures
- [ ] Each test asserts both message content (via regex or substring) and log level
- [ ] `./mvnw test -q` runs and passes all new tests
- [ ] New tests are discoverable by the test runner (no compilation errors)

## Verification Command
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic
./mvnw test -q 2>&1 | grep -E "LoggingTests|Tests run"
```

## Dependencies
No new Maven dependencies needed — `logback-classic` already ships with `spring-boot-starter-logging`.

## Out of Scope
- Mock tests (use real Spring Boot context)
- Async logging tests (assume Logback is synchronous in tests)
- Performance tests (assert logs are fast enough)
