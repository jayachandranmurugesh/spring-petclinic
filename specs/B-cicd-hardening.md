# Spec B — CI/CD Pipeline Hardening

## Target Goal
Harden the GitHub Actions Maven workflow with three additions:
1. **JaCoCo coverage enforcement** — `./mvnw verify` must fail if instruction coverage drops below threshold
2. **Coverage report artifact** — upload the HTML JaCoCo report for every build so reviewers can inspect it
3. **Trivy vulnerability scan** — fail the build on CRITICAL/HIGH unfixed CVEs in the filesystem (deps + source)

## Why It Matters
The existing `maven-build.yml` only runs `./mvnw -B verify` — no coverage gate, no security scan.
A change that deletes tests or introduces a CVE-carrying dependency would pass CI silently.
These three additions form the AIDLC quality gate that blocks regressions before merge.

## Files to Modify
```
pom.xml
.github/workflows/maven-build.yml
```

---

## Change 1 — pom.xml: JaCoCo Coverage Check

Locate the `jacoco-maven-plugin` block (it already has `prepare-agent` and `report` executions).
Add a **third** execution after the `report` execution:

```xml
<execution>
  <id>jacoco-check</id>
  <goals>
    <goal>check</goal>
  </goals>
  <configuration>
    <rules>
      <rule>
        <element>BUNDLE</element>
        <limits>
          <limit>
            <counter>INSTRUCTION</counter>
            <value>COVEREDRATIO</value>
            <minimum>0.60</minimum>
          </limit>
          <limit>
            <counter>BRANCH</counter>
            <value>COVEREDRATIO</value>
            <minimum>0.50</minimum>
          </limit>
        </limits>
      </rule>
    </rules>
  </configuration>
</execution>
```

### Coverage threshold protocol
Before inserting the thresholds above, run `./mvnw test` to generate `target/site/jacoco/index.html`
and check actual instruction and branch coverage. If actual coverage is **below** the thresholds above,
set the minimum to (actual − 5%), but never below 50% instruction / 40% branch.

---

## Change 2 — maven-build.yml: Full Updated Workflow

Replace the entire file with the following (preserves existing steps, adds 2 new ones):

```yaml
# This workflow will build a Java project with Maven, and cache/restore any dependencies to improve the workflow execution time
# For more information see: https://docs.github.com/en/actions/use-cases-and-examples/building-and-testing/building-and-testing-java-with-maven

name: Java CI with Maven

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:

    runs-on: ubuntu-latest
    strategy:
      matrix:
        java: [ '17' ]

    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK ${{matrix.java}}
        uses: actions/setup-java@v4
        with:
          java-version: ${{matrix.java}}
          distribution: 'adopt'
          cache: maven
      - name: Build with Maven Wrapper
        run: ./mvnw -B verify
      - name: Upload JaCoCo coverage report
        uses: actions/upload-artifact@v4
        if: always()
        with:
          name: jacoco-report
          path: target/site/jacoco/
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

---

## Acceptance Criteria
- [ ] `./mvnw verify` executes the JaCoCo `check` goal and passes
- [ ] `target/site/jacoco/` exists and contains `index.html` after `./mvnw verify`
- [ ] `.github/workflows/maven-build.yml` is valid YAML (check with `python3 -c "import yaml,sys; yaml.safe_load(sys.stdin)" < .github/workflows/maven-build.yml`)
- [ ] Trivy action is pinned to a specific version tag (not `master` / `latest`)
- [ ] `./mvnw validate` still passes — no checkstyle or format regressions from pom.xml edits
- [ ] `./mvnw test` — all tests GREEN

## Verification Commands
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# 1. Check current coverage before setting thresholds
./mvnw test 2>&1 | grep -E "Tests run|BUILD"

# 2. Verify JaCoCo check passes
./mvnw verify -q 2>&1 | tail -20

# 3. Confirm report artifact exists
ls target/site/jacoco/index.html

# 4. Validate workflow YAML
python3 -c "import yaml,sys; yaml.safe_load(open('.github/workflows/maven-build.yml'))" && echo "YAML OK"

# 5. Full validate
./mvnw validate -q
```
