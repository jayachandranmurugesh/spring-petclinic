# petclinic-verify

Run the full Spring PetClinic quality gate sequence and report results for each gate.

Steps (run in this order, stop and report on first failure):

1. **Format** — `./mvnw spring-javaformat:apply`
   Report: files reformatted (if any)

2. **Validate** — `./mvnw validate -q`
   Gates: spring-javaformat check, nohttp checkstyle, enforcer (Java version)
   Report: PASS or FAIL with error output

3. **Test** — `./mvnw test -q`
   Report: tests run / passed / failed / skipped, BUILD status

4. **Coverage check** — `./mvnw verify -q 2>&1 | grep -E "jacoco|coverage|COVEREDRATIO|BUILD"`
   Report: whether JaCoCo coverage thresholds passed

5. **Summary table** — print:
   | Gate | Status | Notes |
   |---|---|---|
   | Format | ✅/❌ | ... |
   | Validate | ✅/❌ | ... |
   | Tests | ✅/❌ | X/Y passed |
   | Coverage | ✅/❌ | instruction X%, branch Y% |

Working directory: `/Users/jayachandranmurugesh/myprojects/spring-petclinic`
