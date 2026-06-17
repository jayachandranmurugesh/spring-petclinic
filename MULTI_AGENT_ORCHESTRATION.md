# Multi-Agent Orchestration for AIDLC Quality Gates

**Objective:** Demonstrate how to spawn specialized agents for different specs, each with its own skill and responsibility.

**Project:** Spring PetClinic AIDLC Quality Gates (`feat/aidlc-quality-gates`)  
**Date:** 2026-06-17

---

## Overview

Instead of one monolithic AI task, we **decompose the work into 5 specialized agents**, each responsible for one spec:

```
┌──────────────────────────────────────────────────────────────┐
│        Multi-Spec AIDLC Implementation Workflow              │
└──────────────────────────────────────────────────────────────┘
                              │
                    ┌─────────┼─────────┐
                    ↓         ↓         ↓
    ┌───────────────────┐ ┌─────────────────┐ ┌──────────────────┐
    │ Agent 1: Logging  │ │ Agent 2: Validation  Agent 3: Date Val │
    │ Skill: logging    │ │ Skill: validation    Skill: date-val   │
    │                   │ │                                         │
    │ Implement SLF4J   │ │ Add @Size, @Pattern Add @Future check   │
    │ logging to all    │ │ constraints                             │
    │ controllers       │ │                                         │
    └───────────────────┘ └─────────────────┐ └──────────────────┘
                                              │
                    ┌─────────┬───────────────┘
                    ↓         ↓
    ┌───────────────────┐ ┌──────────────────┐
    │ Agent 4: GraalVM  │ │ Agent 5: Fixes   │
    │ Skill: graalvm    │ │ Skill: fixes     │
    │                   │ │                  │
    │ Register resource │ │ Address code     │
    │ hints for native  │ │ review findings  │
    │ image             │ │                  │
    └───────────────────┘ └──────────────────┘
                    │         │
                    └────┬────┘
                         ↓
            ┌──────────────────────────┐
            │  Merge & Release Ready   │
            │  All gates passing ✅    │
            └──────────────────────────┘
```

---

## Agent Definitions

### Agent 1: Logging Implementation

**Agent Name:** `logging-implementation-agent`  
**Skill:** `spec-logging-implementation`  
**Responsibility:** Add structured SLF4J logging to all controllers

**Spawn Command:**
```
Agent({
  "description": "Implement structured logging across controllers",
  "prompt": """
  Task: Add structured SLF4J logging to all Spring PetClinic controllers.
  
  Skill specification: See .claude/commands/spec-logging-implementation.md
  
  Requirements:
  - Add SLF4J logger to OwnerController, VisitController, VetController
  - Log method entry/exit with parameters
  - Log business events (create, update, delete)
  - Log errors with full context
  - NO sensitive data in logs (SSN, phone, password, email)
  - JSON format for structured logs
  
  Testing:
  - Create OwnerControllerLoggingTests
  - Test entry/exit, business events, errors
  - Verify no sensitive data
  
  Validation:
  - Run: ./mvnw clean spring-javaformat:apply validate test verify
  - Ensure: 42/42 tests pass, coverage ≥ 75%
  - Review: /code-review --low
  
  Success: All gates passing, logging visible in production
  """,
  "subagent_type": "general-purpose"
})
```

---

### Agent 2: Validation Constraints

**Agent Name:** `validation-constraints-agent`  
**Skill:** `spec-validation-constraints`  
**Responsibility:** Add Bean Validation annotations to domain model

**Spawn Command:**
```
Agent({
  "description": "Add validation constraints to domain entities",
  "prompt": """
  Task: Add Jakarta Bean Validation constraints to domain model entities.
  
  Skill specification: See .claude/commands/spec-validation-constraints.md
  
  Requirements:
  - Add to Person: @NotBlank firstName/lastName, @Size constraints
  - Add to Owner: @NotBlank address/city, @Pattern phone
  - Add to Pet: @NotBlank name, @Size constraints
  - Add all locale-specific messages to messages.properties
  
  Testing:
  - Create entity validation tests
  - Test valid/invalid/boundary cases
  - Ensure I18nPropertiesSyncTest passes
  
  Validation:
  - Run: ./mvnw clean spring-javaformat:apply validate test verify
  - Ensure: No API breaking changes
  - Check: All existing tests still pass
  
  Success: Validation annotations applied, no regressions
  """,
  "subagent_type": "general-purpose"
})
```

---

### Agent 3: Visit Date Validation

**Agent Name:** `visit-date-validation-agent`  
**Skill:** `spec-visit-date-validation`  
**Responsibility:** Implement business logic for future-only visit dates

**Spawn Command:**
```
Agent({
  "description": "Implement visit date business validation",
  "prompt": """
  Task: Add validation to ensure visits can only be scheduled for future dates.
  
  Skill specification: See .claude/commands/spec-visit-date-validation.md
  
  Requirements:
  - Visit date must be strictly in future (today not acceptable)
  - Visit date cannot be null
  - Visit date not more than 2 years in future
  - Error message: "Visit date must be in the future"
  
  Implementation:
  - Add @Future annotation to Visit.visitDate OR
  - Create custom VisitDateValidator
  - Register validator in VisitController.initBinder()
  
  Testing:
  - Test future date accepted
  - Test past date rejected
  - Test today rejected
  - Test null rejected
  - Verify error message displays in form
  
  Validation:
  - Run: ./mvnw clean spring-javaformat:apply validate test verify
  - Check: All tests pass, coverage maintained
  
  Success: Past dates rejected, future dates accepted
  """,
  "subagent_type": "general-purpose"
})
```

---

### Agent 4: GraalVM Native Hints

**Agent Name:** `graalvm-native-agent`  
**Skill:** `spec-graalvm-native-hints`  
**Responsibility:** Register resources for native image compilation

**Spawn Command:**
```
Agent({
  "description": "Register GraalVM native image resource hints",
  "prompt": """
  Task: Register resources for GraalVM native image compilation.
  
  Skill specification: See .claude/commands/spec-graalvm-native-hints.md
  
  Requirements:
  - Register database scripts: db/h2/**, db/mysql/**, db/postgres/**
  - Register i18n bundles: messages**.properties
  - Register domain entities for serialization
  
  Implementation:
  - Update PetClinicRuntimeHints class
  - Use Spring RuntimeHints API
  - Register all SQL scripts and message bundles
  
  Testing:
  - Build native image: ./mvnw native:compile -Pnative
  - Test native binary starts: ./target/spring-petclinic
  - Test all CRUD operations work in native mode
  
  Validation:
  - No new dependencies
  - No breaking changes
  - Native build succeeds without warnings
  
  Success: Native image builds and runs successfully
  """,
  "subagent_type": "general-purpose"
})
```

---

### Agent 5: Code Review Fixes

**Agent Name:** `code-review-fixes-agent`  
**Skill:** `spec-code-review-fixes`  
**Responsibility:** Fix quality, security, and maintainability issues

**Spawn Command:**
```
Agent({
  "description": "Resolve critical code review findings",
  "prompt": """
  Task: Address code quality, security, and maintainability issues.
  
  Skill specification: See .claude/commands/spec-code-review-fixes.md
  
  Requirements:
  - Run code review analysis: /code-review --high
  - Fix all critical security issues
  - Fix all high-priority correctness issues
  - Improve null safety, error handling, resource management
  
  Security Issues:
  - No hardcoded credentials
  - Input validation on user input
  - SQL injection prevention
  - XSS prevention
  - Secure error messages
  
  Code Quality Issues:
  - Add null checks where needed
  - Improve error handling
  - Extract duplicate code
  - Follow DRY principle
  
  Testing:
  - Add/update tests for fixed issues
  - Ensure no regressions
  - Verify coverage maintained
  
  Validation:
  - Run: /code-review --high (second pass)
  - Verify: Issue count reduced by 70%+
  - Ensure: All tests pass
  
  Success: Code quality improved, security hardened
  """,
  "subagent_type": "general-purpose"
})
```

---

## Sequential Execution Plan

### Phase 1: Independent Agents (Can Run in Parallel)

**Agents:** 1, 2, 3, 4  
**Duration:** ~15-20 minutes each

These agents work on different parts of the codebase and don't have dependencies on each other.

```bash
# Agent 1: Logging
Agent({...logging-implementation-agent...})

# Agent 2: Validation  
Agent({...validation-constraints-agent...})

# Agent 3: Date Validation
Agent({...visit-date-validation-agent...})

# Agent 4: GraalVM
Agent({...graalvm-native-agent...})

# All run in parallel ✨
```

---

### Phase 2: Sequential Execution

**Agent:** 5 (Code Review Fixes)  
**Duration:** ~10 minutes

Runs AFTER Phase 1 agents complete. Analyzes all changes and fixes any issues introduced.

```bash
# Wait for Phase 1 to complete

# Agent 5: Code Review Fixes
Agent({...code-review-fixes-agent...})
```

---

### Phase 3: Validation & Merge

**Human:** Code review and merge  
**Duration:** ~30 minutes

```bash
# Run all quality gates locally
./mvnw clean spring-javaformat:apply validate test verify

# Run final code review
/code-review --high

# Run security review
/security-review

# If all passing → Create PR
gh pr create --title "feat(aidlc): Implement quality gates" \
  --body "..."

# Human review and approval
```

---

## How to Spawn All Agents (Orchestrated)

### Option 1: Manual Sequential

```
You: Agent 1 - implement logging
Claude: (spawns logging agent)

You: Agent 2 - add validation constraints
Claude: (spawns validation agent)

You: Agent 3 - implement date validation
Claude: (spawns date validation agent)

You: Agent 4 - register graalvm hints
Claude: (spawns graalvm agent)

(Wait for all to complete)

You: Agent 5 - fix code review findings
Claude: (spawns code review agent)

(All agents complete)

You: Run final validation and merge
```

### Option 2: Parallel Orchestration (Recommended)

Send this orchestration command:

```
You: Spawn parallel agents for AIDLC quality gates:

1. Logging Implementation Agent
   - Skill: spec-logging-implementation
   - Task: Add structured SLF4J logging to all controllers
   
2. Validation Constraints Agent
   - Skill: spec-validation-constraints
   - Task: Add Bean Validation annotations to domain model
   
3. Visit Date Validation Agent
   - Skill: spec-visit-date-validation
   - Task: Implement future-date-only validation
   
4. GraalVM Native Agent
   - Skill: spec-graalvm-native-hints
   - Task: Register resources for native image
   
Then after all complete:

5. Code Review Fixes Agent
   - Skill: spec-code-review-fixes
   - Task: Fix code quality and security issues

Requirements:
- Each agent must run quality gates locally
- All tests must pass (42/42)
- Coverage must be ≥ 75%
- No regressions in existing features

Report completion status when done.
```

---

## Agent Communication & Status

Each agent should report:

```
✅ Agent 1: Logging Implementation
   Status: COMPLETED
   Files changed: 3 controllers, 1 test class
   Tests: 5/5 passed
   Coverage: 75.2%
   Issues found: 3, Fixed: 3
   Ready: YES
   
✅ Agent 2: Validation Constraints
   Status: COMPLETED
   Files changed: 5 entities, messages.properties
   Tests: 12/12 passed
   Coverage: 80%
   Issues: None
   Ready: YES
   
✅ Agent 3: Date Validation
   Status: COMPLETED
   Files changed: Visit entity, VisitValidator, tests
   Tests: 8/8 passed
   Coverage: 100%
   Issues: None
   Ready: YES
   
✅ Agent 4: GraalVM
   Status: COMPLETED
   Files changed: PetClinicRuntimeHints.java
   Native build: SUCCESS
   All CRUD ops: Working
   Issues: None
   Ready: YES
   
✅ Agent 5: Code Review Fixes
   Status: COMPLETED
   Issues found: 8, Fixed: 8
   Tests: 42/42 passed
   Coverage: 76%
   Issues remaining: 0
   Ready: YES
```

---

## Quality Gate Verification

After all agents complete, verify:

```bash
# Step 1: Format
./mvnw spring-javaformat:apply
git diff --exit-code  # Should be clean

# Step 2: Validate
./mvnw validate -q
# Should output: OK

# Step 3: Test
./mvnw test -q
# Should output: 42/42 tests passed

# Step 4: Coverage
./mvnw verify -q
# Should output: 75.2% instructions (target 75%)

# Step 5: Code Review
/code-review --high
# Should output: 0-1 findings (mostly style)

# Step 6: Security Review
/security-review
# Should output: No critical issues

# All gates passing?
if [ all_gates_passing ]; then
  echo "✅ READY TO MERGE"
else
  echo "❌ Fix failing gates"
fi
```

---

## Benefits of Multi-Agent Approach

| Aspect | Benefit |
|--------|---------|
| **Parallel Work** | 4 agents work simultaneously (4x faster) |
| **Specialization** | Each agent focuses on one spec (better quality) |
| **Clear Responsibility** | No ambiguity about what agent does what |
| **Error Isolation** | Issue in one spec doesn't block others |
| **Scalability** | Easy to add more agents for more specs |
| **Reusability** | Skills can be run again later |
| **Traceability** | Clear log of what each agent did |
| **Testing** | Each spec has dedicated tests |

---

## Skills Summary

| Skill | Agent | Purpose | Location |
|-------|-------|---------|----------|
| `spec-logging-implementation` | Agent 1 | SLF4J logging | `.claude/commands/spec-logging-implementation.md` |
| `spec-validation-constraints` | Agent 2 | Bean Validation | `.claude/commands/spec-validation-constraints.md` |
| `spec-visit-date-validation` | Agent 3 | Date validation | `.claude/commands/spec-visit-date-validation.md` |
| `spec-graalvm-native-hints` | Agent 4 | GraalVM hints | `.claude/commands/spec-graalvm-native-hints.md` |
| `spec-code-review-fixes` | Agent 5 | Quality fixes | `.claude/commands/spec-code-review-fixes.md` |

---

## Success Criteria

✅ All 5 specs implemented  
✅ All quality gates passing  
✅ 42/42 tests passing  
✅ Coverage ≥ 75%  
✅ Code review findings < 2  
✅ No security issues  
✅ No regressions  
✅ Ready for production release

---

## Timeline

| Phase | Duration | Status |
|-------|----------|--------|
| Phase 1: Parallel agents (1-4) | 20 min | Running |
| Phase 2: Sequential agent (5) | 10 min | Pending |
| Phase 3: Validation & merge | 30 min | Pending |
| **Total** | **60 min** | **In Progress** |

---

**Document Version:** 1.0  
**Created:** 2026-06-17  
**Status:** Active Implementation

