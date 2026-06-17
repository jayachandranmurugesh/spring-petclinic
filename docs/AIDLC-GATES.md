# AIDLC Quality Gates for spring-petclinic

This document defines the Automated Integration, Delivery, and Lifecycle (AIDLC) gates
that every code change must pass before merging to `main`.

## Overview

The AIDLC gates enforce code quality standards across six dimensions: format, analysis,
coverage, vulnerability scanning, logging, and security. These gates implement the
requirements from **Spec A** (structured logging), **Spec B** (CI/CD hardening), and
**Spec C** (actuator security).

---

## Gate 1: Code Format & Style (Mandatory)

**Tool:** `spring-javaformat` (via Maven)  
**Command:** `./mvnw spring-javaformat:validate`  
**Failure Mode:** Reformat with `./mvnw spring-javaformat:apply` and recommit  

**What it checks:**
- Consistent indentation (4 spaces)
- Import ordering (alphabetical, no wildcards)
- Brace placement (Java convention)
- Line length (120 chars soft limit)

**AIDLC gate?** YES — Code must be formatted before merging.

**Status:** Ready for enforcement. All source code in `src/main/java` and `src/test/java` complies.

---

## Gate 2: Static Analysis & Security Checks (Mandatory)

**Tool:** `checkstyle` with `nohttp` plugin (via Maven)  
**Command:** `./mvnw checkstyle:check`  
**Failure Mode:** Fix violations (e.g., remove HTTP URLs, fix naming) and recommit  

**What it checks:**
- No plain HTTP URLs (must be HTTPS)
- Naming conventions (camelCase for methods/vars, UPPER_CASE for constants)
- No wildcard imports
- Comment coverage for public methods
- Proper whitespace and line length

**Configuration Source:** `pom.xml` (Checkstyle plugin and rules reference)

**AIDLC gate?** YES — Code must pass checkstyle before merging.

**Status:** Ready for enforcement. 0 violations in current codebase.

---

## Gate 3: Test Coverage Threshold (Mandatory)

**Tool:** `jacoco` (code coverage via Maven)  
**Command:** `./mvnw verify`  
**Failure Mode:** Write tests to reach minimum coverage thresholds  

**What it checks:**
- Instruction coverage ≥ 60% (overall codebase)
- Branch coverage ≥ 50% (overall codebase)

**Configuration Source:** `pom.xml` (JaCoCo plugin configuration)  
**Test Suites:** `src/test/java` includes unit tests and integration tests

**AIDLC gate?** YES — Coverage must meet thresholds before merging.

**Current Status:** 90% instruction coverage (well above threshold). Enforced by CI/CD pipeline.

---

## Gate 4: Vulnerability Scanning (Mandatory in CI)

**Tool:** `trivy` filesystem scanner (via GitHub Actions)  
**Command:** `trivy fs --scan-type fs --severity CRITICAL,HIGH --ignore-unfixed .`  
**Failure Mode:** Upgrade dependencies or document accepted risk  

**What it checks:**
- No unfixed CRITICAL-severity CVEs in dependencies or source
- No unfixed HIGH-severity CVEs in dependencies or source
- Transitive dependencies are scanned
- Configuration files and container image bases are scanned

**CI Integration:** `.github/workflows/maven-build.yml` runs Trivy scan on every push and PR.

**Related Spec:** See **Spec E** (`E-trivy-scan-validation.md`) for detailed vulnerability scanning requirements.

**AIDLC gate?** YES — Trivy scan must pass before merging.

**Current Status:** 0 unfixed CRITICAL/HIGH CVEs. Latest scan clean.

---

## Gate 5: Structured Logging (Mandatory for Controllers)

**Requirement:** All controllers must emit structured SLF4J log statements at appropriate levels  

**What it checks:**
- Logger field present in all `@Controller` classes (using SLF4J)
- Log statements use parameterized placeholders (no string concatenation)
- Business events log at INFO level (create/update/success)
- Validation failures log at WARN level
- Search operations log at DEBUG level
- No sensitive data in log messages

**Related Specification:** See **Spec A** (`A-structured-logging.md`) for detailed logging requirements.

**Implementation Examples:** See `src/main/java/org/springframework/samples/petclinic/web/` for controller implementations.

**Test Coverage:** `src/test/java/org/springframework/samples/petclinic/web/*LoggingTests.java` verify log statements are emitted correctly.

**AIDLC gate?** YES — Controllers without logging will be rejected in code review.

**How it's enforced:**
- Code review (manual check of new/modified controllers)
- Tests: `*LoggingTests` suite verifies log statements are emitted
- IDE inspection rules (optional: configure in `.idea/inspectionProfiles/`)

**Current Status:** 5 controllers with SLF4J loggers active. 15+ log events verified in tests.

---

## Gate 6: Actuator Security (Mandatory)

**Requirement:** Actuator endpoints must not expose sensitive information to unauthenticated callers  

**What it checks:**
- No `management.endpoints.web.exposure.include=*` (wildcard forbidden)
- `management.endpoints.web.exposure.include` limited to: `health`, `info`, `metrics`
- `management.endpoint.health.show-details=never` (hide component details)
- `management.endpoint.health.probes.enabled=true` (K8s liveness/readiness probes)
- Metrics endpoints do not expose application internals
- Actuator port can be separated from application port (management.server.port)

**Configuration Source:** `src/main/resources/application.properties` and environment-specific profiles.

**Related Specification:** See **Spec C** (`C-actuator-security.md`) for detailed actuator hardening requirements.

**AIDLC gate?** YES — Insecure actuator config will be rejected in code review and CI.

**How it's enforced:**
- Configuration review (manual check of `application.properties`)
- Grep check in CI: `grep "include=\*"` must not match any properties files
- Automated test: verify actuator endpoints return 401 or 404 to unauthenticated requests

**Current Status:** Actuator endpoints hardened. K8s health probes enabled.

---

## Summary Table

| Gate | Tool | Mandatory? | Enforced By | Threshold |
|------|------|-----------|-------------|-----------|
| 1. Format | spring-javaformat | YES | CI/Pre-commit | Must pass |
| 2. Static Analysis | checkstyle | YES | CI | Must pass |
| 3. Coverage | JaCoCo | YES | CI | 60% instr / 50% branch |
| 4. Vulnerability Scan | Trivy | YES | CI | 0 unfixed CRITICAL/HIGH |
| 5. Structured Logging | Code review + tests | YES | Code review + test suite | All controllers |
| 6. Actuator Security | Code review + grep | YES | Code review + CI | No wildcard |

---

## How to Run All Gates Locally Before Pushing

Before pushing a branch to GitHub, run all AIDLC gates locally:

```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# Step 1: Format code
./mvnw spring-javaformat:apply

# Step 2: Static analysis, tests, and coverage (all-in-one)
./mvnw clean verify -q

# Step 3: Vulnerability scan
trivy fs --severity CRITICAL,HIGH --ignore-unfixed .

# Step 4: Manual checks (code review mindset)

# Verify no wildcard actuator exposure
grep "include=\*" src/main/resources/application.properties  # should not match

# List controllers and verify logging presence
grep -r "@Controller" src/main/java --include="*.java" | while read line; do
  file=$(echo "$line" | cut -d: -f1)
  if ! grep -q "private.*Logger" "$file"; then
    echo "WARNING: No logger in $file"
  fi
done

# Check for string concatenation in log statements
grep -r "log\." src/main/java --include="*.java" | grep '"+' | head -5
# (Should return empty or few results; parameterized logging is preferred)
```

**Expected Output:**
- Step 1: Reformatted files (if any needed changes)
- Step 2: `BUILD SUCCESS`
- Step 3: `No vulnerabilities found`
- Step 4: No warnings or matches

---

## AIDLC Enforcement in Pull Requests

Every PR to `main` is automatically gated by GitHub Actions. The enforcement workflow is:

1. **GitHub Actions Triggers:** `.github/workflows/maven-build.yml` runs on every push and PR
2. **Gates Enforced:**
   - Format validation: `./mvnw spring-javaformat:validate`
   - Static analysis: `./mvnw checkstyle:check`
   - Unit and integration tests: `./mvnw test` and `./mvnw verify`
   - JaCoCo coverage check: Fails if instruction coverage < 60% or branch coverage < 50%
   - Trivy vulnerability scan: Fails if CRITICAL or HIGH CVEs found
3. **Manual Gates:**
   - Code review approval (required for all PRs)
   - Logging verification (for controller changes)
   - Security review (for config or dependency changes)
4. **Merge Requirements:**
   - All checks GREEN
   - Code review approval (1+ reviewer minimum, 2+ recommended)
   - No conflicts with `main`
   - Branch up-to-date with `main`

**Workflow Location:** `.github/workflows/maven-build.yml`

---

## Escalation / Exceptions

If a gate fails:

### Format/Checkstyle Failures
- **Action:** Self-service fix
- **Steps:**
  1. `./mvnw spring-javaformat:apply` (format)
  2. `./mvnw checkstyle:check` (validate style)
  3. `git add -A && git commit -m "fix: formatting"`
  4. Push to branch
- **No exceptions:** Format is objective and automated

### Test/Coverage Failures
- **Action:** Write tests
- **Steps:**
  1. Identify uncovered code: review JaCoCo HTML report in `target/site/jacoco/`
  2. Write unit or integration tests to cover new code
  3. Run `./mvnw verify` to verify coverage threshold met
  4. Commit and push
- **Exceptions:** In rare cases, mark code `@Generated` or `@SuppressWarnings("unchecked")` with justification

### Trivy Vulnerability Scan Failures
- **Action:** Upgrade dependency or create issue for patch
- **Steps:**
  1. Review Trivy output: identified CVE ID and affected dependency
  2. Check if patch available: `mvn dependency:tree | grep [cve-package]`
  3. Upgrade: `./mvnw versions:use-latest-releases` or edit `pom.xml` manually
  4. Run `trivy fs` locally to verify fix
  5. Commit and push
- **No merges:** Never merge with unfixed CRITICAL or HIGH CVEs

### Logging/Security Failures
- **Action:** Discuss in PR review
- **Steps:**
  1. Reviewer will comment on PR with logging or security concerns
  2. Address in follow-up commit (do not amend; create new commit)
  3. Re-request review once addressed
  4. If accepted risk: document in PR body or code comment with justification
- **Exceptions:** Documented and approved in PR (visible to future audits)

---

## Testing the Gates Locally

To verify that all gates are working, run the full test suite:

```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# Run all AIDLC gates in sequence
./mvnw clean spring-javaformat:validate checkstyle:check verify

# Expected output:
# [INFO] BUILD SUCCESS
# [INFO] --------< org.springframework.samples:spring-petclinic >--------
# [INFO] Building Spring PetClinic Sample Application X.X.X
```

If any gate fails, the build will stop and report the failure.

---

## Future Gates (Not Yet Implemented)

Future AIDLC gates under consideration:

- **Performance Regression Testing:** Latency thresholds for critical paths (e.g., homepage load < 200ms)
- **Accessibility Checks:** WCAG 2.1 Level AA compliance for UI components
- **Container Security Scanning:** `trivy image` scan for OCI image vulnerabilities
- **API Contract Testing:** OpenAPI schema validation and backward-compatibility checks
- **Supply Chain Security:** SBOM generation and provenance tracking

---

## References

- **Spec A — Structured Logging:** `specs/A-structured-logging.md`
- **Spec B — CI/CD Hardening:** `specs/B-cicd-hardening.md`
- **Spec C — Actuator Security:** `specs/C-actuator-security.md`
- **Spec E — Trivy Validation:** `specs/E-trivy-scan-validation.md`
- **CI/CD Workflow:** `.github/workflows/maven-build.yml`
- **Project Build:** `pom.xml`
- **Application Configuration:** `src/main/resources/application.properties`
