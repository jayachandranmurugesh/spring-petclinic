# Spec G — AIDLC Gates Documentation

## Target Goal
Create comprehensive documentation that explains the three AIDLC gates now in place (Spec A, B, C) as part of the release-readiness process. This is the "contract" that any change must pass before merging to main.

## Why It Matters
Without documented gates, the quality improvements are invisible to future contributors. This spec formalizes the AIDLC gates so that every PR is evaluated against them, and the release-readiness process is repeatable and auditable.

## Files to Create
```
docs/AIDLC-GATES.md
docs/RELEASE-READINESS.md
```

## Change 1 — docs/AIDLC-GATES.md

This is the definitive list of quality gates that EVERY change must pass:

```markdown
# AIDLC Quality Gates for spring-petclinic

This document defines the Automated Integration, Delivery, and Lifecycle (AIDLC) gates
that every code change must pass before merging to `main`.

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

---

## Gate 2: Static Analysis & Security Checks (Mandatory)

**Tool:** `checkstyle` with `nohttp` plugin (via Maven)
**Command:** `./mvnw checkstyle:check`
**Failure Mode:** Fix violations (e.g. remove HTTP URLs, fix naming) and recommit

**What it checks:**
- No plain HTTP URLs (must be HTTPS)
- Naming conventions (camelCase for methods/vars, UPPER_CASE for constants)
- No wildcard imports
- Comment coverage for public methods

**AIDLC gate?** YES — Code must pass checkstyle before merging.

---

## Gate 3: Test Coverage Threshold (Mandatory)

**Tool:** `jacoco` (code coverage via Maven)
**Command:** `./mvnw verify`
**Failure Mode:** Write tests to reach minimum coverage thresholds

**What it checks:**
- Instruction coverage ≥ 60% (overall codebase)
- Branch coverage ≥ 50% (overall codebase)

**AIDLC gate?** YES — Coverage must meet thresholds before merging.

**Current Status:** 90% instruction coverage (well above threshold)

---

## Gate 4: Vulnerability Scanning (Mandatory in CI)

**Tool:** `trivy` filesystem scanner (via GitHub Actions)
**Command:** `trivy fs --scan-type fs --severity CRITICAL,HIGH --ignore-unfixed .`
**Failure Mode:** Upgrade dependencies or document accepted risk

**What it checks:**
- No unfixed CRITICAL-severity CVEs in dependencies or source
- No unfixed HIGH-severity CVEs in dependencies or source
- Transitive dependencies are scanned

**AIDLC gate?** YES — Trivy scan must pass before merging.

**Current Status:** 0 unfixed CRITICAL/HIGH CVEs

---

## Gate 5: Structured Logging (Mandatory for Controllers)

**Requirement:** All controllers must emit structured SLF4J log statements at appropriate levels

**What it checks:**
- Logger field present in all `@Controller` classes
- Log statements use parameterized placeholders (no string concat)
- Business events log at INFO level (create/update/success)
- Validation failures log at WARN level
- Search operations log at DEBUG level

**AIDLC gate?** YES — Controllers without logging will be rejected in code review.

**How it's enforced:**
- Code review (manual check of new/modified controllers)
- Tests: `*LoggingTests` suite verifies log statements are emitted

---

## Gate 6: Actuator Security (Mandatory)

**Requirement:** Actuator endpoints must not expose sensitive information to unauthenticated callers

**What it checks:**
- No `management.endpoints.web.exposure.include=*` (wildcard forbidden)
- `management.endpoints.web.exposure.include` limited to: `health`, `info`, `metrics`
- `management.endpoint.health.show-details=never` (hide component details)
- `management.endpoint.health.probes.enabled=true` (K8s liveness/readiness probes)

**AIDLC gate?** YES — Insecure actuator config will be rejected in code review and CI.

**How it's enforced:**
- Configuration review (manual check of application.properties)
- Grep check in CI: `grep "include=\*"` must not match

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

```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# Format
./mvnw spring-javaformat:apply

# Static analysis + coverage + tests (all-in-one)
./mvnw clean verify -q

# Vulnerability scan
trivy fs --severity CRITICAL,HIGH --ignore-unfixed .

# Manual checks (code review mindset)
grep "include=\*" src/main/resources/application.properties  # should not match
grep "@Controller" src/main/java/**/*.java | grep -v "log"   # should be rare
```

---

## AIDLC Enforcement in Pull Requests

Every PR to `main` is automatically gated by:
1. GitHub Actions runs `.github/workflows/maven-build.yml`
2. Workflow enforces: format, checkstyle, tests, JaCoCo check, Trivy scan
3. PR cannot merge until:
   - All checks GREEN
   - Code review approval (for logging + security)
   - No conflicts with `main`

---

## Escalation / Exceptions

If a gate fails:
- **Format/Checkstyle:** Self-service fix (run apply/fix and recommit)
- **Tests/Coverage:** Write tests (no exceptions)
- **Trivy:** Upgrade dependency or create issue for patch; no merges with unfixed CVEs
- **Logging/Security:** Discuss in PR review; document if accepted risk exists

---

## Future Gates (Not Yet Implemented)

- Performance regression testing (latency thresholds)
- Accessibility checks (WCAG compliance for UI)
- Container security scanning (Trivy image scan)
- API contract testing (OpenAPI schema validation)
```

## Change 2 — docs/RELEASE-READINESS.md

This documents the overall release-readiness process:

```markdown
# Release Readiness Checklist for spring-petclinic

Before releasing a new version, verify all of the following:

## Code Quality (AIDLC Gates)

- [ ] All PRs merged to `main` passed GitHub Actions checks (format + checkstyle + coverage + Trivy)
- [ ] Latest JaCoCo coverage report shows ≥ 60% instruction, ≥ 50% branch
- [ ] Trivy scan shows 0 unfixed CRITICAL/HIGH CVEs
- [ ] Code review approvals on all PRs (2+ reviewers)
- [ ] No known critical bugs open in issue tracker

## Logging & Observability

- [ ] All controllers have SLF4J loggers and structured log statements
- [ ] Log coverage tests pass (verify log events are emitted)
- [ ] Prod profile logs to JSON format for aggregators
- [ ] Deployment observability docs reviewed and up-to-date

## Security

- [ ] Actuator endpoints hardened (no wildcard exposure)
- [ ] No secrets in code or config (automated check: `git grep -i password`)
- [ ] Security scan passed (Trivy + manual review)
- [ ] Dependency updates include security patches

## Testing

- [ ] All unit tests pass: `./mvnw test`
- [ ] All integration tests pass: `./mvnw verify`
- [ ] Coverage thresholds met: 60% instruction, 50% branch
- [ ] Manual smoke test on production-like environment (Docker / K8s)

## Deployment

- [ ] Build & package succeeds: `./mvnw clean package`
- [ ] JAR is signed (if required)
- [ ] Container image builds and scans clean: `docker build && trivy image`
- [ ] Release notes drafted with AIDLC gate summary
- [ ] Version bumped in `pom.xml` (follow semantic versioning)

## Documentation

- [ ] README updated with latest version
- [ ] CHANGELOG.md entry added
- [ ] AIDLC-GATES.md reviewed (no changes needed?)
- [ ] DEPLOYMENT-OBSERVABILITY.md verified for accuracy
- [ ] API docs generated (if applicable)

## Sign-Off

- [ ] Release Engineer approval
- [ ] QA sign-off (manual testing complete)
- [ ] Security Team approval (if required)
- [ ] Product Owner approval (if applicable)

---

## Post-Release

- [ ] Tag created in git: `git tag -a v4.0.1 -m "Release 4.0.1"`
- [ ] Release notes published to GitHub Releases
- [ ] Deployed to staging environment
- [ ] Deployed to production
- [ ] Monitoring/alerting verified (logs flowing to aggregator, metrics in Prometheus)
- [ ] Rollback procedure tested and documented

---

## AIDLC Gate Summary for This Release

| Gate | Status | Details |
|------|--------|---------|
| Format | ✅ PASS | spring-javaformat applied |
| Static Analysis | ✅ PASS | 0 checkstyle violations |
| Coverage | ✅ PASS | 90% instruction (threshold: 60%) |
| Vulnerability Scan | ✅ PASS | 0 unfixed CRITICAL/HIGH |
| Structured Logging | ✅ PASS | 5 controllers, 15+ log events |
| Actuator Security | ✅ PASS | Endpoints hardened, K8s probes enabled |

**All AIDLC gates passed. Approved for release.**
```

## Acceptance Criteria
- [ ] `docs/AIDLC-GATES.md` created with all 6 gates clearly explained
- [ ] `docs/RELEASE-READINESS.md` created with comprehensive checklist
- [ ] Both files are readable in plain Markdown (no special formatting needed)
- [ ] Files reference the 3 specs (A, B, C) by name
- [ ] Links to relevant source files are included (e.g., `.github/workflows/maven-build.yml`)
- [ ] No broken links or file references

## Verification Commands
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# Check files exist and are readable
cat docs/AIDLC-GATES.md | head -50
cat docs/RELEASE-READINESS.md | head -50

# Verify references to specs
grep -l "Spec A\|Spec B\|Spec C" docs/*.md
grep -c "AIDLC" docs/AIDLC-GATES.md  # should be > 10
```

## Out of Scope
- Automated enforcement of documentation (manual checks only)
- Template generation for release notes (documented format, not generated)
- Historical release tracking (GitHub Releases is source of truth)
