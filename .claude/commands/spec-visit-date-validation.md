# spec-visit-date-validation

Implement business logic validation for visit dates to ensure only future dates are scheduled.

## Objective
Add validation to ensure pet clinic visits can only be scheduled for future dates, preventing past date scheduling and improving data quality.

## Specifications

### Business Rules
- Visit date must be strictly in the future (today is not acceptable)
- Visit date cannot be null
- Visit date cannot be more than 2 years in the future (sanity check)
- Error message: "Visit date must be in the future"

### Implementation Location
- **Entity:** `Visit` class in `owner` package
- **Validator:** Custom validator or @Future annotation
- **Controller:** `VisitController.processNewVisitForm()`

### Test Requirements
- Test: valid future date → accepted
- Test: past date → rejected with error
- Test: today's date → rejected (must be future)
- Test: null date → rejected
- Test: date 3+ years in future → consider rejecting
- Target: 100% coverage of validation logic

### Quality Gates
- All existing tests must still pass
- New tests must cover all scenarios
- Coverage must be ≥ 75%

## Implementation Steps

1. **Add @Future annotation to Visit.visitDate**
   ```java
   @Future(message = "Visit date must be in the future")
   private LocalDate visitDate;
   ```

2. **OR implement custom validator**
   ```java
   public class VisitDateValidator implements Validator {
       public void validate(Object target, Errors errors) {
           Visit visit = (Visit) target;
           if (visit.getVisitDate() != null 
               && !visit.getVisitDate().isAfter(LocalDate.now())) {
               errors.rejectValue("visitDate", 
                   "Visit date must be in the future");
           }
       }
   }
   ```

3. **Register validator in VisitController**
   ```java
   @InitBinder
   public void initBinder(WebDataBinder binder) {
       binder.addValidators(new VisitDateValidator());
   }
   ```

4. **Create comprehensive tests**
   - Test future date accepted
   - Test past date rejected
   - Test today rejected
   - Test null rejected
   - Test error message displays

5. **Run quality gates**
   ```bash
   ./mvnw clean spring-javaformat:apply validate test verify
   ```

## Validation Checklist
- [ ] Visit date validation implemented
- [ ] Validation triggered in VisitController
- [ ] Test cases cover all scenarios
- [ ] Error message is user-friendly
- [ ] All tests pass
- [ ] Coverage maintained
- [ ] No regressions in existing visit functionality
- [ ] UI form shows validation error

## Success Criteria
- Past dates rejected ✅
- Future dates accepted ✅
- Today's date rejected ✅
- Validation error displayed in form ✅
- All tests passing ✅
- Coverage ≥ 75% ✅
- Backward compatible ✅

Working directory: `/Users/jayachandranmurugesh/myprojects/spring-petclinic`
