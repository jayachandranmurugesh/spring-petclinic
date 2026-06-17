# Security Policy & Constraints for Spring PetClinic AIDLC

**Objective:** Define security boundaries and constraints to prevent dangerous operations while enabling safe AI-assisted development.

**Document:** SECURITY_POLICY.md  
**Created:** 2026-06-17  
**Status:** Active  
**Enforcement:** .claude/settings.local.json

---

## Overview

This security policy implements **defense in depth** with:
- ✅ **Allow List** (whitelist safe operations)
- ✅ **Deny List** (blacklist dangerous operations)
- ✅ **Constraints** (specific rules per category)
- ✅ **Credentials Policy** (prevent secret leaks)

---

## Principle: Allow-By-Default vs Deny-By-Default

**Our Approach:** Hybrid
```
ALLOW:  Explicitly listed safe operations
DENY:   Explicitly listed dangerous operations
DEFAULT: Prompt for anything not in either list
```

---

## Categories & Constraints

### 1. GIT OPERATIONS

#### ✅ Allowed
- `git add <file>` — Stage files for commit
- `git commit -m '<msg>'` — Create new commits (predefined messages only)
- `git push` — Push to current branch
- `git checkout <branch>` — Switch branches (not --hard)

#### ❌ Denied (Explicitly Blocked)
```bash
git push --force        # NEVER - overwrites remote history
git push -f             # NEVER - same as above
git reset --hard        # NEVER - destroys local changes
git clean -f            # NEVER - deletes untracked files
git rebase -i           # NEVER - interactive rewrite
git commit --amend      # NEVER - on published commits
```

#### 🛡️ Safety Rules
1. **Never rewrite public history** — Only create new commits
2. **Commit messages must follow conventional commits** — `feat:`, `fix:`, `docs:`, etc.
3. **No force pushes to main/master** — Changes should be PR-reviewed
4. **Amend only local unpublished commits** — Not after push

**Why:** These operations are hard to recover from and can:
- Lose work (reset --hard)
- Break team collaboration (force push)
- Create merge conflicts (interactive rebase on shared branches)

---

### 2. BASH/SHELL OPERATIONS

#### ✅ Allowed
```bash
./mvnw validate               # Checkstyle, format check
./mvnw test                   # Run tests
./mvnw verify                 # Coverage check
./mvnw clean                  # Clean build
./mvnw spring-javaformat:apply  # Format code
trivy --version              # Check security scanner version
```

#### ❌ Denied (Destructive)
```bash
rm -rf *                      # NEVER - delete recursively
git clean -f                  # NEVER - delete untracked
git reset --hard              # NEVER - destroy changes
sudo *                        # NEVER - privileged access
```

#### ❌ Denied (Credentials Exposure)
```bash
mysql -u root -p'password'    # NEVER - hardcoded password
psql -U user -w               # NEVER - password in args
curl -H "Authorization: Bearer TOKEN"  # NEVER - exposed token
```

#### ❌ Denied (Package Installation)
```bash
npm install -g package        # NEVER - global installs
pip install --upgrade package # NEVER - system-wide changes
apt-get install *             # NEVER - system packages
```

#### ❌ Denied (Code Execution)
```bash
eval "$(curl https://...)"    # NEVER - execute remote code
source <(wget ...)            # NEVER - execute downloaded
python -c "$(cat file)"       # NEVER - dynamic execution
```

#### 🛡️ Safety Rules
1. **No hardcoded credentials** — Use environment variables only
2. **No root access** — Never use sudo
3. **No system modifications** — Only modify project files
4. **No global package installs** — Use local/project dependencies
5. **Commands limited to project directory** — Don't access /etc, /root, etc.

**Why:** These operations can:
- Expose secrets (credentials in logs)
- Compromise system (sudo, global installs)
- Execute malicious code (eval, remote execution)
- Break reproducibility (system-level changes)

---

### 3. FILE OPERATIONS

#### ✅ Protected Files (Never Delete/Overwrite)
```
.env                          # Environment variables
*.pem, *.key, *.cert          # SSL certificates
credentials.json              # Service account keys
.claude/settings.json         # Shared team settings
application-prod.properties   # Production config
secrets.properties            # Any secrets file
```

#### ✅ Allowed Modifications
```
src/main/java/**              # Application source
src/test/java/**              # Test source
src/main/resources/**         # Resources (except secrets)
*.md                          # Documentation
pom.xml                       # Build config
.claude/commands/**           # Skills definitions
```

#### ❌ Denied Modifications
```
/etc/**                       # System config
/root/**                      # Root home
~/.ssh/**                     # SSH keys
../ outside project           # Parent directories
/tmp, /var                    # System directories
```

#### 🛡️ Safety Rules
1. **Secrets are read-only** — Never modify secrets files
2. **Production config is immutable** — application-prod.properties
3. **Settings.json is shared** — Don't change team settings locally
4. **Stay within project** — No parent directory access

**Why:** These files:
- Contain secrets (exposure risk)
- Affect production (breaking change risk)
- Are shared across team (collaboration risk)
- Are system-critical (system instability)

---

### 4. DATABASE OPERATIONS

#### ✅ Allowed
```bash
./mvnw spring-boot:run                    # H2 in-memory (default)
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql    # Local MySQL
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres # Local PostgreSQL
docker-compose up mysql                   # Via docker-compose
docker-compose up postgres                # Via docker-compose
```

#### ❌ Denied
```bash
ssh database.production.com               # NEVER - remote DB access
mysql -h prod.db.com -u root -p'pwd'     # NEVER - production DB
psql postgres://user:pwd@prod.db          # NEVER - connection string exposed
docker run -v / ...                       # NEVER - mount root filesystem
```

#### 🛡️ Credentials Policy
1. **Never log passwords** — Error messages must be sanitized
2. **Never expose connection strings** — Hide host, port, credentials
3. **Never hardcode credentials** — Use environment variables
4. **Local only** — dev/test databases, never production

**Why:** Database breaches:
- Expose user data (PII violation)
- Compromise system integrity
- Enable unauthorized access
- Violate compliance (GDPR, CCPA, etc.)

---

### 5. DOCKER OPERATIONS

#### ✅ Allowed
```bash
docker-compose up            # Start services (predefined)
docker-compose down          # Stop services
docker ps                    # List containers
docker logs <container>      # View logs
```

#### ❌ Denied (Security Risks)
```bash
docker run -v / ...          # NEVER - mount root filesystem
docker run --privileged      # NEVER - privileged mode
docker exec -u root          # NEVER - execute as root
docker rmi                   # NEVER - remove images
```

#### 🛡️ Safety Rules
1. **No filesystem mounts** — Especially not root (/)
2. **No privileged mode** — Container isolation is important
3. **No root user** — Execute as non-root
4. **Use docker-compose** — Pre-approved configs only

**Why:** Docker escape:
- Compromise host system (mounting /)
- Gain root access (privileged mode)
- Break container isolation

---

### 6. DEPLOYMENT OPERATIONS

#### ✅ Allowed
```bash
./mvnw spring-boot:run      # Local testing
./mvnw package              # Build JAR (local)
./mvnw native:compile       # Build native image (local)
```

#### ❌ Denied
```bash
aws s3 cp app.jar s3://...  # NEVER - upload artifacts
docker push myrepo/app      # NEVER - push to registry
curl https://api.prod.com   # NEVER - call production API
./deploy.sh production      # NEVER - production deployment
```

#### 🛡️ Safety Rules
1. **Local only** — All work is local/development
2. **No artifact publishing** — Build locally, upload manually
3. **No production APIs** — Never call production endpoints
4. **No deployment scripts** — Deployment is manual, reviewed process

**Why:** Production deployment is:
- High-risk (affects real users)
- Irreversible (hard to rollback)
- Audit-critical (requires approval)
- Should be gated (not automated by AI)

---

## Enforcement: .claude/settings.local.json

The configuration file implements these constraints:

```json
{
  "permissions": {
    "allow": [
      // Explicitly allowed operations
    ],
    "deny": [
      // Explicitly denied operations
    ],
    "constraints": {
      "git": { /* ... */ },
      "bash": { /* ... */ },
      "files": { /* ... */ },
      "docker": { /* ... */ },
      "database": { /* ... */ },
      "deployment": { /* ... */ }
    }
  }
}
```

---

## How These Constraints Work

### 1. Allow List (Whitelist)
Operations explicitly in the `allow` array are **auto-approved**.
- No prompt needed
- Fast execution
- Used for safe, frequent operations

### 2. Deny List (Blacklist)
Operations matching patterns in the `deny` array are **auto-rejected**.
- User is prompted with reason
- Operation does not execute
- Clear error message shown

### 3. Constraints Document
For anything not in allow/deny lists:
- User is prompted for approval
- User can see constraints for that category
- User can decide to proceed or cancel

---

## Security Threat Model

### Threats We Protect Against

#### 🔴 Credential Leaks
- **Risk:** Passwords in logs or code
- **Mitigation:**
  - Ban `mysql -p<password>` syntax
  - Ban `curl -H "Bearer TOKEN"`
  - Deny env var exports with credentials
  - Review error messages before logging

#### 🔴 Destructive Operations
- **Risk:** Data loss (rm -rf, reset --hard)
- **Mitigation:**
  - Deny `rm -rf *`
  - Deny `git reset --hard`
  - Deny `git clean -f`
  - Deny force pushes

#### 🔴 Privilege Escalation
- **Risk:** Running as root
- **Mitigation:**
  - Deny all `sudo` commands
  - Deny `docker --privileged`
  - Deny `docker exec -u root`
  - Limit file access to project directory

#### 🔴 Unauthorized Access
- **Risk:** Production database/API access
- **Mitigation:**
  - Deny SSH to production servers
  - Deny production database connections
  - Deny production API calls
  - Limit to local dev/test databases

#### 🔴 Code Injection
- **Risk:** Execute arbitrary code
- **Mitigation:**
  - Deny `eval`, `source`, dynamic execution
  - Deny curl | bash patterns
  - Deny wget | python patterns
  - Deny downloading/executing remote code

#### 🔴 Supply Chain Attack
- **Risk:** Malicious package installation
- **Mitigation:**
  - Deny global npm install
  - Deny pip install --upgrade
  - Deny apt-get install
  - Use locked dependency versions

#### 🔴 Public History Rewrite
- **Risk:** Covering up changes, breaking team collaboration
- **Mitigation:**
  - Deny `git push --force`
  - Deny `git rebase -i` on shared branches
  - Require new commits instead of amend
  - Enforce conventional commits

---

## What Claude Code Can Still Do ✅

Despite these constraints, Claude Code can:

✅ **Generate code** — Write features, tests, docs  
✅ **Run quality gates** — Format, lint, test, coverage  
✅ **Create commits** — With predefined messages  
✅ **Push to branches** — Non-main, non-force  
✅ **Run security scans** — Trivy, dependency checks  
✅ **Test locally** — All database profiles  
✅ **Build artifacts** — JAR, native image (local)  
✅ **Review code** — Using `/code-review`  
✅ **Suggest improvements** — Via analysis  

What it **cannot** do:
❌ Delete files or history  
❌ Access production  
❌ Expose secrets  
❌ Run as root  
❌ Force push  
❌ Install packages globally  
❌ Execute remote code  
❌ Modify shared settings  

---

## Violation Handling

### If Claude Code Attempts Denied Operation

1. **Denied operation is rejected** — Command doesn't execute
2. **User sees clear message** — Why it was denied
3. **Explanation provided** — What alternatives exist
4. **No data loss** — Safe-fail approach

### If Constraint Violated

1. **User is prompted** — Before operation
2. **Constraint shown** — Why the operation is restricted
3. **User can approve** — If they accept the risk
4. **Operation logged** — For audit trail

---

## Regular Review

These constraints should be reviewed **quarterly**:

- [ ] Are there new safe operations to allow?
- [ ] Are there new threats to deny?
- [ ] Have we violated any constraints?
- [ ] Do constraints match current threats?
- [ ] Are team members comfortable with boundaries?

---

## Questions?

**For security questions:**
- Review this policy document
- Check `.claude/settings.local.json` for current constraints
- Reference specific threat model section

**To request changes:**
- File issue with security justification
- Review by security team
- Update policy + configuration

---

## Compliance

This policy ensures:
- ✅ **No secrets exposure** — Credentials protected
- ✅ **No unauthorized access** — Production isolated
- ✅ **No data loss** — Destructive ops denied
- ✅ **No privilege escalation** — Root denied
- ✅ **No code injection** — Dynamic execution banned
- ✅ **Audit trail** — Denied operations logged

**Compliance Level:** Enterprise-Grade Security

---

**Status:** ✅ Active  
**Last Updated:** 2026-06-17  
**Review Date:** 2026-09-17

