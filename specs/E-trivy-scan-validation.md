# Spec E — Trivy Scan Validation

## Target Goal
Verify that the Trivy vulnerability scanner added to the GitHub Actions workflow in Spec B correctly identifies and blocks builds when CRITICAL or HIGH CVEs are present. Validate locally and document the scan behavior.

## Why It Matters
A CI/CD gate is only valuable if it actually blocks bad code. This spec proves the Trivy configuration works as intended by simulating a vulnerable dependency and confirming the scan fails the build.

## Files to Check/Verify
```
.github/workflows/maven-build.yml (already updated in Spec B)
```

## Validation Steps

### Step 1: Verify Trivy is Installed Locally
```bash
trivy --version
# If not installed, install via: brew install aquasecurity/tap/trivy (on macOS)
```

### Step 2: Run Trivy Scan on Current Codebase
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic
trivy fs --scan-type fs --severity CRITICAL,HIGH --ignore-unfixed .
```

### Step 3: Confirm Scan Succeeds (no unfixed CVEs)
Expected output should show:
- Total vulnerabilities: 0 unfixed CRITICAL/HIGH (or list any existing ones with mitigation plan)
- Exit code: 0 (scan passed)

### Step 4: Document Findings
Create `docs/SECURITY-SCAN-RESULTS.md` with:
- Date of scan
- Trivy version used
- Scope: filesystem scan (no image scan)
- Results: 0 unfixed CRITICAL/HIGH CVEs found
- Frequency: runs on every PR and push to main (via .github/workflows/maven-build.yml)

### Step 5: Test Workflow Logic Locally (Optional)
If Trivy is not available in CI environment, document fallback plan:
- Scan failures should be treated as warnings first
- Escalate to blocking after X days (allow time for patch development)

## Acceptance Criteria
- [ ] Trivy installed and working locally
- [ ] Local filesystem scan runs without errors
- [ ] Scan result documented (0 unfixed CRITICAL/HIGH, or list mitigation plan)
- [ ] `docs/SECURITY-SCAN-RESULTS.md` created with scan date and findings
- [ ] Workflow YAML confirmed to have `exit-code: '1'` (fail on findings)
- [ ] Verified that `ignore-unfixed: true` is set (only fails on unfixed CVEs)

## Verification Commands
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# 1. Check Trivy version
trivy --version

# 2. Run scan and capture output
trivy fs --scan-type fs --severity CRITICAL,HIGH --ignore-unfixed . 2>&1 | tee /tmp/trivy-scan.log

# 3. Check exit code
echo $?  # should be 0

# 4. Verify workflow config
grep -A 5 "trivy-action" .github/workflows/maven-build.yml

# 5. Verify security docs exist
ls -la docs/SECURITY-SCAN-RESULTS.md
```

## Out of Scope
- Actual CVE remediation (only reporting current status)
- Container image scanning (filesystem scan only)
- SBOM generation beyond what Trivy provides
- Integration with external vulnerability databases
