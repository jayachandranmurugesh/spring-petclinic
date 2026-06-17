# spec-graalvm-native-hints

Register GraalVM native image resource hints for database initialization scripts.

## Objective
Ensure Spring PetClinic can be compiled to a native binary using GraalVM, which requires explicit registration of resources (database scripts, i18n bundles, etc.) that would otherwise be classpath-scanned.

## Specifications

### Resources to Register
- Database initialization scripts: `db/h2/`, `db/mysql/`, `db/postgres/`
- i18n message bundles: `messages*.properties`
- Thymeleaf templates: `templates/`
- Static assets: `static/`

### Implementation
- Update `PetClinicRuntimeHints` class
- Use Spring's RuntimeHints API to register resources
- Ensure all database scripts are discoverable in native image
- Verify with `./mvnw native:compile -Pnative`

### Test Requirements
- Test: Native image builds without errors
- Test: Native image starts successfully
- Test: Database initializes correctly from native image
- Test: All database profiles work (H2, MySQL, Postgres)

### Quality Gates
- No new dependencies added
- No breaking changes
- Native build succeeds

## Implementation Steps

1. **Review current PetClinicRuntimeHints**
   ```bash
   grep -r "RuntimeHints" src/main/java/
   ```

2. **Register database script resources**
   ```java
   hints.resources()
       .registerPattern(new ResourcePatternHint()
           .withIncludes("db/h2/**/*.sql")
           .withIncludes("db/mysql/**/*.sql")
           .withIncludes("db/postgres/**/*.sql"));
   ```

3. **Register i18n bundles**
   ```java
   hints.resources()
       .registerPattern(new ResourcePatternHint()
           .withIncludes("messages/**/*.properties"));
   ```

4. **Register serialization hints**
   - Register domain entities (BaseEntity, Person, Owner, Pet, Visit, Vet, Specialty)
   - Required for JSON serialization

5. **Build and test native image**
   ```bash
   ./mvnw native:compile -Pnative
   ```

6. **Test native binary**
   ```bash
   ./target/spring-petclinic  # Should start without errors
   ```

## Validation Checklist
- [ ] All database scripts registered
- [ ] All message bundles registered
- [ ] All domain entities registered for serialization
- [ ] Native image builds successfully
- [ ] Native image starts and responds to HTTP
- [ ] Database initializes from scripts
- [ ] All CRUD operations work in native image
- [ ] No regressions in regular JVM build

## Success Criteria
- Native image builds ✅
- Native binary starts ✅
- Database initializes ✅
- All features work in native mode ✅
- No warnings during build ✅
- Regular build still passes ✅

Working directory: `/Users/jayachandranmurugesh/myprojects/spring-petclinic`
