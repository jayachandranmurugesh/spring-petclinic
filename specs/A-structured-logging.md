# Spec A — Structured Logging for All Controllers

## Target Goal
Add SLF4J structured logging to all 5 Spring MVC controllers so that every business
event (create / update / search / book) produces an observable, structured log line
that an operator can grep or ship to a log aggregator in production.

## Why It Matters
Zero log statements currently exist in any controller. Silent failures and search
misses are invisible at runtime. This change closes that observability gap without
adding any dependency (SLF4J ships with spring-boot-starter-logging).

## Files to Modify
```
src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java
src/main/java/org/springframework/samples/petclinic/owner/PetController.java
src/main/java/org/springframework/samples/petclinic/owner/VisitController.java
src/main/java/org/springframework/samples/petclinic/vet/VetController.java
src/main/java/org/springframework/samples/petclinic/system/CrashController.java
```

## Required Logger Pattern
Every controller must have this field (use the concrete class name, not the base):
```java
private static final Logger log = LoggerFactory.getLogger(XxxController.class);
```

Imports MUST be placed before `org.springframework.*` (alphabetical: slf4j < springframework):
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework....
```

Always use parameterised placeholders — NEVER string concatenation in log calls:
```java
log.info("Owner created: id={}, name={} {}", owner.getId(), ...);  // correct
log.info("Owner created: id=" + owner.getId());                     // WRONG
```

## Log Events Required per Controller

### OwnerController
| Method | Level | Event |
|---|---|---|
| `processCreationForm` — validation errors | WARN | `"Owner creation failed validation: errors={}"` |
| `processCreationForm` — success | INFO | `"Owner created: id={}, name={} {}"` |
| `processFindForm` — after search | DEBUG | `"Owner search: lastName='{}', page={}, totalResults={}"` |
| `processFindForm` — no results | WARN | `"No owners found for lastName='{}'"` |
| `processUpdateOwnerForm` — validation errors | WARN | `"Owner update failed validation: ownerId={}, errors={}"` |
| `processUpdateOwnerForm` — ID mismatch | WARN | `"Owner ID mismatch: formId={}, urlId={}"` |
| `processUpdateOwnerForm` — success | INFO | `"Owner updated: id={}"` |

### PetController
| Method | Level | Event |
|---|---|---|
| `processCreationForm` — duplicate name | WARN | `"Duplicate pet name '{}' for owner id={}"` |
| `processCreationForm` — future birth date | WARN | `"Pet birth date {} is in the future for owner id={}"` |
| `processCreationForm` — success | INFO | `"Pet added: name='{}', type={}, ownerId={}"` |
| `processUpdateForm` — before update | INFO | `"Pet updated: id={}, name='{}', ownerId={}"` |

### VisitController
| Method | Level | Event |
|---|---|---|
| `processNewVisitForm` — past/today date | WARN | `"Visit date {} is not in the future: petId={}, ownerId={}"` |
| `processNewVisitForm` — success | INFO | `"Visit booked: petId={}, ownerId={}, date={}"` |

### VetController
| Method | Level | Event |
|---|---|---|
| `showVetList` | DEBUG | `"Listing vets: page={}"` |
| `showResourcesVetList` | DEBUG | `"Returning vet list as JSON: count={}"` |

### CrashController
| Method | Level | Event |
|---|---|---|
| `triggerException` — before throw | WARN | `"Crash endpoint /oups triggered — intentional exception inbound"` |

## Acceptance Criteria
- [ ] All 5 controllers have the logger field declared
- [ ] All log events in the table above are present with correct levels
- [ ] No string concatenation inside log calls
- [ ] `./mvnw spring-javaformat:apply` reports no changes needed
- [ ] `./mvnw validate` passes (checkstyle + nohttp + format)
- [ ] `./mvnw test` — all tests GREEN

## Verification Command
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic
./mvnw spring-javaformat:apply && ./mvnw validate && ./mvnw test -q
```
