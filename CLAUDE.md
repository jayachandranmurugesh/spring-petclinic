# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Run

```bash
# Run with default H2 in-memory database
./mvnw spring-boot:run

# Run with MySQL (requires Docker or local MySQL)
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql

# Run with PostgreSQL
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres

# Build JAR
./mvnw package

# Build native image (GraalVM required)
./mvnw native:compile -Pnative

# Recompile CSS from SCSS sources
./mvnw package -Pcss
```

## Testing

```bash
# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=OwnerControllerTests

# Run a single test method
./mvnw test -Dtest=OwnerControllerTests#testInitCreationForm

# Run MySQL integration tests (requires Docker)
./mvnw test -Dtest=MySqlIntegrationTests

# Run Postgres integration tests (requires Docker)
./mvnw test -Dtest=PostgresIntegrationTests
```

## Code Quality

Spring format validation and nohttp Checkstyle run as part of `validate` phase, so they run before `test`. To apply formatting:

```bash
./mvnw spring-javaformat:apply
```

## Database Profiles

The active database is controlled by `spring.profiles.active`. Default is H2 (no profile needed).

- **H2**: `src/main/resources/db/h2/` — used for development and most tests, in-memory, auto-initialized
- **MySQL**: activate with `--spring.profiles.active=mysql`; `docker-compose.yml` spins up `mysql:9.6`
- **PostgreSQL**: activate with `--spring.profiles.active=postgres`; `docker-compose.yml` spins up `postgres:18.3`

`ClinicServiceTests` uses `@AutoConfigureTestDatabase(replace=NONE)` so it respects the active profile — if `mysql` profile is active it hits the real DB.

## Architecture

The app is a traditional Spring MVC + Thymeleaf monolith. No service layer — controllers talk directly to Spring Data JPA repositories.

### Package structure

```
org.springframework.samples.petclinic
├── model/          # Shared JPA base classes: BaseEntity (id), Person (firstName/lastName)
├── owner/          # Domain slice: Owner, Pet, PetType, Visit + their controllers/repos
├── vet/            # Domain slice: Vet, Specialty + controller/repo
└── system/         # Cross-cutting: CacheConfiguration, WebConfiguration, CrashController
```

### Domain model

- `BaseEntity` → `NamedEntity` (adds `name`) → `PetType`, `Specialty`
- `BaseEntity` → `Person` (adds `firstName`/`lastName`) → `Owner`, `Vet`
- `Owner` owns `Pet` (one-to-many, `EAGER`, `CascadeType.ALL`); pets are only accessible via their owner
- `Pet` owns `Visit` (one-to-many); visits are persisted by saving the owning `Owner`
- No `VisitRepository` — visits are always saved through `OwnerRepository.save(owner)`

### Repositories

`OwnerRepository`, `PetTypeRepository`, `VetRepository` are Spring Data JPA interfaces. The `vets` collection is cached (`@Cacheable`) using Caffeine via JCache; the cache is named `"vets"` and configured in `CacheConfiguration`.

### Validation

- Bean Validation (`@NotBlank`, `@Size`, `@Pattern`) on domain objects, enforced at controller layer with `@Valid`
- `PetValidator` is a custom Spring `Validator` for `Pet` (name uniqueness within owner, type required)
- Visit dates must be strictly in the future — validated manually in `VisitController.processNewVisitForm`

### Views

Thymeleaf templates in `src/main/resources/templates/`. Layout is via `fragments/layout.html` (decorator pattern with `th:replace`). CSS is pre-compiled from `src/main/scss/` using libsass; the compiled output (`petclinic.css`) is committed to `src/main/resources/static/resources/css/`.

### GraalVM native image

`PetClinicRuntimeHints` registers SQL scripts (`db/*`, `db/*/*`), i18n message bundles, and serialization hints for `BaseEntity`, `Person`, and `Vet`.

## i18n

Message properties live in `src/main/resources/messages/`. `I18nPropertiesSyncTest` validates that all locale files stay in sync with the base `messages.properties` — add new keys to all locale files when adding to the base.
