# Spec C — Actuator Security Hardening

## Target Goal
Replace the wildcard actuator endpoint exposure with a production-safe subset.
Prevent the health endpoint from leaking internal component/DB status to unauthenticated
callers. Enable Kubernetes liveness/readiness probes as a side-effect of the correct config.

## Why It Matters
`management.endpoints.web.exposure.include=*` exposes sensitive endpoints including:
- `/actuator/env` — full environment variables, may include secrets
- `/actuator/beans` — full Spring bean graph, aids attackers in fingerprinting
- `/actuator/loggers` — allows runtime log-level changes by anyone
- `/actuator/heapdump` — full JVM heap on demand, may include secrets in memory
- `/actuator/health` with `show-details=always` — exposes DB connection status, disk space

The app comment even says "Don't do this in production" but ships `*` anyway. This spec
fixes the gap between the comment and the actual configuration.

## File to Modify
```
src/main/resources/application.properties
```

## Required Change

### Before (dangerous)
```properties
# Actuator
# Expose all actuator endpoints for monitoring and management purposes
# Don't do this in production, only for development and testing
management.endpoints.web.exposure.include=*
```

### After (production-safe)
```properties
# Actuator
# Production-safe: only health, info, and metrics are exposed publicly.
# /actuator/health is kept minimal — details never shown to unauthenticated callers.
# Liveness/readiness probes are enabled for container orchestrators (Kubernetes).
# To expose all endpoints in a dev/monitoring environment, override with:
#   management.endpoints.web.exposure.include=*
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=never
management.endpoint.health.probes.enabled=true
```

### Why each line
| Property | Value | Reason |
|---|---|---|
| `endpoints.web.exposure.include` | `health,info,metrics` | Minimum safe set for K8s probes + Prometheus scrape |
| `endpoint.health.show-details` | `never` | Prevents DB/disk/component status leaking to public |
| `endpoint.health.probes.enabled` | `true` | Enables `/actuator/health/liveness` + `/actuator/health/readiness` for k8s |

## Acceptance Criteria
- [ ] `application.properties` does NOT contain `include=*`
- [ ] `management.endpoints.web.exposure.include=health,info,metrics` is present
- [ ] `management.endpoint.health.show-details=never` is present
- [ ] `management.endpoint.health.probes.enabled=true` is present
- [ ] A comment above explains what to do in dev/monitoring environments
- [ ] `./mvnw validate` passes
- [ ] `./mvnw test` — all tests GREEN (no existing test exercises actuator endpoints)

## Verification Commands
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# 1. Confirm dangerous wildcard is gone
grep "include=\*" src/main/resources/application.properties && echo "FAIL: wildcard still present" || echo "PASS: wildcard removed"

# 2. Confirm safe values are present
grep "health,info,metrics" src/main/resources/application.properties && echo "PASS: safe subset set"
grep "show-details=never"  src/main/resources/application.properties && echo "PASS: health details hidden"
grep "probes.enabled=true"  src/main/resources/application.properties && echo "PASS: k8s probes enabled"

# 3. Full validate + test
./mvnw validate -q && ./mvnw test -q 2>&1 | tail -5
```

## Out of Scope
- Adding Spring Security (`spring-boot-starter-security`) — that is a separate, larger change
  requiring test updates. This spec only hardens configuration-layer exposure.
- Authentication for the remaining exposed endpoints — acceptable follow-up task.
