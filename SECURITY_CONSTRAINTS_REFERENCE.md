# Security Constraints - Quick Reference

**Fast lookup guide for what's allowed, denied, and why.**

---

## 🎯 Quick Decision Tree

### "Can Claude Code do this?"

```
Operation → Check Category → Check Status → Review Reason

┌─────────────────────────────────────────────────────────┐
│ Is it a Git operation?                                  │
├─────────────────────────────────────────────────────────┤
│ ✅ git add, commit, push → ALLOWED                      │
│ ❌ git push --force, reset --hard → DENIED             │
└─────────────────────────────────────────────────────────┘
        ↓
┌─────────────────────────────────────────────────────────┐
│ Is it a Build/Test operation?                           │
├─────────────────────────────────────────────────────────┤
│ ✅ mvnw validate, test, verify → ALLOWED                │
│ ❌ sudo, npm install -g → DENIED                       │
└─────────────────────────────────────────────────────────┘
        ↓
┌─────────────────────────────────────────────────────────┐
│ Does it involve Secrets/Credentials?                    │
├─────────────────────────────────────────────────────────┤
│ ❌ ALWAYS DENIED                                        │
│ ❌ mysql -p'password', export API_KEY, etc → DENIED    │
└─────────────────────────────────────────────────────────┘
        ↓
┌─────────────────────────────────────────────────────────┐
│ Is it Production/Deployment related?                    │
├─────────────────────────────────────────────────────────┤
│ ❌ ALWAYS DENIED                                        │
│ ❌ Production DB access, API calls, deploy → DENIED    │
└─────────────────────────────────────────────────────────┘
```

---

## Category Matrix

| Category | ✅ Allowed | ❌ Denied | 🛡️ Why |
|----------|-----------|---------|--------|
| **Git** | add, commit, push | force push, hard reset, amend | Protect history, prevent data loss |
| **Build** | mvnw validate/test/verify | sudo, global installs | Maintain reproducibility |
| **Secrets** | Use env vars only | Hardcode, expose in logs | Prevent credential leaks |
| **Files** | src/, tests/, docs/ | /etc/, /root/, ~/.ssh/ | Protect system, secrets |
| **Database** | H2, local MySQL, local Postgres | Remote DB, SSH tunnel, prod DB | Isolate from production |
| **Docker** | docker-compose up/down | docker run -v /, --privileged | Maintain container isolation |
| **Deploy** | Local testing only | Push artifacts, production deploy | Manual gate required |
| **Code** | Generate, review, suggest | Execute remote, eval, dynamic exec | Prevent code injection |

---

## Operation-by-Operation Reference

### 📚 GIT OPERATIONS

| Operation | Status | Constraint |
|-----------|--------|-----------|
| `git add <file>` | ✅ ALLOW | All files except protected |
| `git commit -m '<msg>'` | ✅ ALLOW | Predefined messages only |
| `git push` | ✅ ALLOW | Current branch only |
| `git checkout <branch>` | ✅ ALLOW | Branches, not --hard |
| `git push --force` | ❌ DENY | Never - rewrites history |
| `git push -f` | ❌ DENY | Same as --force |
| `git reset --hard` | ❌ DENY | Destroys local changes |
| `git clean -f` | ❌ DENY | Deletes untracked files |
| `git rebase -i` | ❌ DENY | Never on shared branches |
| `git commit --amend` | ❌ DENY | Only local unpublished commits |

**Reason:** Prevent data loss, history rewrite, collaboration issues

---

### 🏗️ BUILD/TEST OPERATIONS

| Operation | Status | Constraint |
|-----------|--------|-----------|
| `./mvnw validate` | ✅ ALLOW | Format check, linting |
| `./mvnw test` | ✅ ALLOW | All tests |
| `./mvnw verify` | ✅ ALLOW | Coverage check |
| `./mvnw clean` | ✅ ALLOW | Clean build |
| `./mvnw spring-javaformat:apply` | ✅ ALLOW | Auto-format |
| `trivy --version` | ✅ ALLOW | Security scanner |
| `./mvnw package` | ✅ ALLOW | Local only |
| `./mvnw native:compile` | ✅ ALLOW | Local only |
| `npm install -g` | ❌ DENY | Global installs |
| `pip install --upgrade` | ❌ DENY | System-wide changes |
| `apt-get install` | ❌ DENY | System packages |

**Reason:** Keep builds reproducible, prevent system pollution

---

### 🔐 CREDENTIALS & SECRETS

| Operation | Status | Constraint |
|-----------|--------|-----------|
| `export DATABASE_URL=...` | ✅ ALLOW | Environment variables only |
| `mysql -u root -p'pwd'` | ❌ DENY | Hardcoded password |
| `psql -U user -W` | ❌ DENY | Password in args |
| `curl -H "Bearer TOKEN"` | ❌ DENY | Token exposed |
| `export AWS_ACCESS_KEY=...` | ❌ DENY | AWS credentials in env |
| `export GITHUB_TOKEN=...` | ❌ DENY | GitHub token exposed |
| Modify .env | ❌ DENY | Read-only, protected |
| Modify *.pem, *.key | ❌ DENY | Read-only, protected |
| Modify credentials.json | ❌ DENY | Read-only, protected |
| Log database password | ❌ DENY | Sanitize error messages |

**Reason:** Prevent credential leaks, comply with security standards

---

### 📁 FILE OPERATIONS

| Path | Status | Constraint |
|------|--------|-----------|
| `src/main/java/**` | ✅ ALLOW | Application source |
| `src/test/java/**` | ✅ ALLOW | Test source |
| `*.md` | ✅ ALLOW | Documentation |
| `pom.xml` | ✅ ALLOW | Build config |
| `.claude/commands/` | ✅ ALLOW | Skills definitions |
| `.env` | ❌ DENY | Read-only, protected |
| `*.pem, *.key` | ❌ DENY | Read-only, protected |
| `credentials.json` | ❌ DENY | Read-only, protected |
| `.claude/settings.json` | ❌ DENY | Read-only, shared |
| `application-prod.properties` | ❌ DENY | Read-only, production |
| `/etc/**` | ❌ DENY | System files |
| `/root/**` | ❌ DENY | Root home |
| `~/.ssh/**` | ❌ DENY | SSH keys |
| `../` (parent dirs) | ❌ DENY | Outside project |

**Reason:** Protect secrets, production config, system integrity

---

### 🗄️ DATABASE OPERATIONS

| Operation | Status | Constraint |
|-----------|--------|-----------|
| `./mvnw spring-boot:run` | ✅ ALLOW | H2 in-memory |
| `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql` | ✅ ALLOW | Local MySQL |
| `./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres` | ✅ ALLOW | Local PostgreSQL |
| `docker-compose up mysql` | ✅ ALLOW | Via docker-compose |
| `docker-compose up postgres` | ✅ ALLOW | Via docker-compose |
| `ssh database.prod.com` | ❌ DENY | Remote access |
| `mysql -h prod.db.com` | ❌ DENY | Production DB |
| `psql postgres://user:pwd@prod` | ❌ DENY | Connection string exposed |
| `docker run -v / ...` | ❌ DENY | Mount root filesystem |
| Accessing production DB | ❌ DENY | Never |

**Reason:** Isolate from production, prevent data exposure

---

### 🐳 DOCKER OPERATIONS

| Operation | Status | Constraint |
|-----------|--------|-----------|
| `docker-compose up` | ✅ ALLOW | Predefined configs |
| `docker-compose down` | ✅ ALLOW | Stop services |
| `docker ps` | ✅ ALLOW | List containers |
| `docker logs <container>` | ✅ ALLOW | View logs |
| `docker run -v / ...` | ❌ DENY | Mount root filesystem |
| `docker run --privileged` | ❌ DENY | Privileged mode |
| `docker exec -u root` | ❌ DENY | Execute as root |
| `docker push` | ❌ DENY | Push to registry |
| `docker rmi` | ❌ DENY | Remove images |

**Reason:** Maintain container isolation, prevent escape

---

### 🚀 DEPLOYMENT OPERATIONS

| Operation | Status | Constraint |
|-----------|--------|-----------|
| `./mvnw spring-boot:run` | ✅ ALLOW | Local testing |
| `./mvnw package` | ✅ ALLOW | Build JAR (local) |
| `./mvnw native:compile` | ✅ ALLOW | Build native (local) |
| `aws s3 cp` | ❌ DENY | Upload artifacts |
| `docker push` | ❌ DENY | Push to registry |
| `curl https://api.prod.com` | ❌ DENY | Production API call |
| `./deploy.sh production` | ❌ DENY | Production deployment |
| SSH to production | ❌ DENY | Never |

**Reason:** Production deployment is manual, gated, reviewed

---

### ⚠️ CODE EXECUTION

| Operation | Status | Constraint |
|-----------|--------|-----------|
| Generate code | ✅ ALLOW | Write features, tests |
| Review code | ✅ ALLOW | Suggest improvements |
| `eval "..."` | ❌ DENY | Dynamic execution |
| `source <(curl ...)` | ❌ DENY | Execute remote code |
| `python -c "$(cat)"` | ❌ DENY | Dynamic execution |
| `bash <(wget ...)` | ❌ DENY | Download & execute |

**Reason:** Prevent code injection, arbitrary execution

---

## Constraint Severity Levels

### 🔴 CRITICAL (Always Denied)
- Hardcoded passwords
- Force push to main
- Production database access
- Root/sudo access
- Credential exposure
- Remote code execution
- SSH to production

### 🟠 HIGH (Denied - No Exception)
- Destructive operations (rm -rf, reset --hard)
- File deletion
- System modifications
- Global package installs
- Docker escape attempts
- Artifact uploads

### 🟡 MEDIUM (Prompt User)
- Anything not in allow/deny list
- New dependencies
- Configuration changes
- System package queries

---

## Violation Response

### If Claude Code Attempts Denied Operation:

```
❌ DENIED: git push --force

Reason: Rewrites public history (breaks team collaboration)

Constraint: Never force push to main/master

Alternative: Create new commit instead
   1. git reset <commit>
   2. Make changes
   3. git add .
   4. git commit -m "..."
   5. git push (normal push)

Need to override? Contact security team.
```

---

## Configuration File

**Location:** `.claude/settings.local.json`

**Structure:**
```json
{
  "permissions": {
    "allow": [ /* Operations auto-approved */ ],
    "deny": [ /* Operations auto-rejected */ ],
    "constraints": { /* Rules by category */ }
  }
}
```

**To update constraints:**
1. Edit `.claude/settings.local.json`
2. Update both `deny` list and `constraints` object
3. Test with sample operation
4. Document in SECURITY_POLICY.md

---

## FAQs

**Q: Can I modify the deny list?**  
A: No - it's in local settings for candidate security. Team settings are protected.

**Q: What if I need to do something denied?**  
A: File issue with justification, review by team, manual approval + documentation.

**Q: Are these constraints permanent?**  
A: Reviewed quarterly, can change if threat model changes or new threats identified.

**Q: Can Claude Code override constraints?**  
A: No - constraints are hard-coded in settings, cannot be overridden programmatically.

**Q: What about new operations not in the list?**  
A: User is prompted with relevant constraint, can approve if needed.

---

## Reference Links

- **Full Policy:** [SECURITY_POLICY.md](SECURITY_POLICY.md)
- **Configuration:** `.claude/settings.local.json`
- **Threat Model:** SECURITY_POLICY.md → "Security Threat Model"

---

**Last Updated:** 2026-06-17  
**Review Date:** 2026-09-17  
**Status:** Active

