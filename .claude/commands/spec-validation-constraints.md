# spec-validation-constraints

Add Bean Validation constraints to domain model entities for data integrity.

## Objective
Strengthen domain model validation using Jakarta Bean Validation annotations (@NotBlank, @Size, @Email, @Pattern, etc.).

## Specifications

### Validation Rules
- **Person.firstName:** @NotBlank, @Size(min=1, max=50)
- **Person.lastName:** @NotBlank, @Size(min=1, max=50)
- **Owner.address:** @NotBlank, @Size(min=5, max=100)
- **Owner.city:** @NotBlank, @Size(min=2, max=50)
- **Owner.telephone:** @NotBlank, @Pattern(regexp = "^[0-9\\-()\\s]+$")
- **Pet.name:** @NotBlank, @Size(min=1, max=50)

### Message Keys
Add to `src/main/resources/messages/messages.properties`:
```properties
person.firstName.Size=First name must be between {min} and {max} characters
person.lastName.Size=Last name must be between {min} and {max} characters
owner.address.Size=Address must be between {min} and {max} characters
owner.telephone.Pattern=Phone number format is invalid
```

### Test Requirements
- Create validation tests for each entity
- Test: valid input, empty input, boundary values, invalid format
- Target: 95%+ coverage on validators

### Quality Gates
- Format, validate, test, coverage gates must pass
- No breaking changes to API

## Implementation Steps

1. **Add validation annotations to entities**
   - Review each domain class (Owner, Pet, Person, etc.)
   - Add appropriate @NotBlank, @Size, @Pattern annotations
   - Add custom message keys

2. **Add validation messages**
   - Update messages.properties with all locale support
   - Ensure all locales in sync (check I18nPropertiesSyncTest)

3. **Create validation tests**
   - Test valid and invalid scenarios
   - Verify error messages appear in forms

4. **Update existing tests**
   - Ensure existing tests still pass with new constraints
   - May need to adjust test fixtures

5. **Run quality gates**
   ```bash
   ./mvnw clean spring-javaformat:apply validate test verify
   ```

## Validation Checklist
- [ ] All required fields have @NotBlank
- [ ] All sized fields have @Size with min/max
- [ ] Pattern validation for formatted fields (@Phone, @Email)
- [ ] Messages added to all locale files
- [ ] I18nPropertiesSyncTest passes
- [ ] All tests pass (42+/42+)
- [ ] Coverage maintained or improved
- [ ] No API breaking changes
- [ ] Backward compatible with existing data

## Success Criteria
- All validation annotations properly applied ✅
- All validation messages localized ✅
- All tests passing ✅
- Coverage ≥ 75% ✅
- No regressions ✅
- Forms display validation errors correctly ✅

Working directory: `/Users/jayachandranmurugesh/myprojects/spring-petclinic`
