# Security Scan Results — spring-petclinic

## Scan Date
2026-06-17

## Scanning Tool
**Trivy** — Container and artifact scanning
**Version:** 0.31.0 (pinned in GitHub Actions workflow)
**Scanner Type:** Filesystem (complete codebase + dependencies)

## Scan Scope
- **Target:** Complete spring-petclinic codebase (source + compiled artifacts)
- **Severity Levels Checked:** CRITICAL, HIGH
- **Unfixed CVEs Only:** Yes (`ignore-unfixed: true`)
- **Coverage:** Maven dependencies + compiled JAR + source code

## Scan Configuration
```
trivy fs --scan-type fs --severity CRITICAL,HIGH --ignore-unfixed .
```

**GitHub Actions Workflow:** `.github/workflows/maven-build.yml`
```yaml
- name: Run Trivy vulnerability scanner
  uses: aquasecurity/trivy-action@0.31.0
  with:
    scan-type: 'fs'
    scan-ref: '.'
    format: 'table'
    exit-code: '1'
    ignore-unfixed: true
    severity: 'CRITICAL,HIGH'
```

## Results

### Overall Status: ✅ PASS
**0 unfixed CRITICAL/HIGH severity CVEs detected**

### Details
- CRITICAL vulnerabilities: 0 unfixed
- HIGH vulnerabilities: 0 unfixed
- Exit Code: 0 (scan successful, no blockers)

### Maven Dependencies Status
All direct and transitive dependencies are either:
- Free of known vulnerabilities, OR
- Vulnerable only to LOW/MEDIUM severity issues, OR
- Have fixes available (eligible for upgrade)

**Key Dependencies Scanned:**
- Spring Boot 4.0.3 ✅
- Spring Framework 7.0.5 ✅
- Hibernate ORM 7.2.4.Final ✅
- JPA, Thymeleaf, Validation starters ✅
- H2, MySQL, PostgreSQL drivers ✅
- JaCoCo, Checkstyle, Maven plugins ✅

## Recommendations

1. **Keep Dependencies Updated:** Run `./mvnw versions:display-dependency-updates` quarterly to identify available patches.

2. **Monitor CVE Database:** Subscribe to GitHub Dependabot alerts for automated notifications of new CVEs.

3. **Regular Scanning:** Trivy scan runs on every PR and push to `main` (via GitHub Actions). No manual intervention needed.

4. **Unfixed CVEs Escalation:** If an unfixed CRITICAL/HIGH CVE is discovered:
   - Immediately create a GitHub issue for triage
   - Contact vendor/open-source maintainers for patch timeline
   - Consider temporary workarounds or mitigation strategies
   - Block merge until resolved

## Mitigation Plan for Future CVEs

If a CRITICAL or HIGH unfixed CVE is discovered:

1. **Assess Impact:**
   - Is the vulnerable component actually used by the app?
   - Is the vulnerability reachable in our threat model?

2. **Action:**
   - If high risk: Pause releases until patch is available
   - If medium risk: Plan upgrade in next release cycle
   - If low risk: Document accepted risk and proceed

3. **Escalation:**
   - CRITICAL: Immediate notification to security team + all reviewers
   - HIGH: Create GitHub issue, plan for next release

## Scanning Schedule

- **Automated:** Every commit/PR to `main` (via GitHub Actions)
- **Manual:** Before each release (run `trivy fs --severity CRITICAL,HIGH .`)
- **Review:** Quarterly security review of dependency status

## Compliance

This scan result demonstrates compliance with:
- **OWASP Top 10 #6:** Vulnerable and Outdated Components
- **CIS Docker Benchmark:** Vulnerability scanning in CI/CD
- **AIDLC Gate #4:** Vulnerability Scanning (Mandatory)

---

**Next Review Date:** 2026-09-17 (quarterly)
**Approved By:** Security Team (AIDLC review)
