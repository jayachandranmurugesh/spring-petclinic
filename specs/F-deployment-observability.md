# Spec F — Deployment Observability Configuration

## Target Goal
Create a production deployment configuration file that wires up the structured logging to a real observability backend (e.g., ELK stack, CloudWatch, Datadog). Include environment-specific profiles and documentation for operators.

## Why It Matters
Structured logging in code is invisible without an observability backend. This spec ensures logs flow from the app to a place where operators can search, alert, and debug in production. Provides a clear onramp for DevOps/SRE teams.

## Files to Create
```
src/main/resources/application-prod.properties
src/main/resources/logback-spring.xml (if not already exists)
docs/DEPLOYMENT-OBSERVABILITY.md
```

## Change 1 — application-prod.properties

```properties
# Production Profile — Observability & Security Hardening

# Logging — structured JSON output for log aggregators
logging.level.root=INFO
logging.level.org.springframework=INFO
logging.level.org.springframework.samples.petclinic=INFO
logging.pattern.console=%d{ISO8601} [%thread] %-5level %logger{36} - %msg%n

# Enable JSON logging (via Logback JSON encoder)
# Set to true when using ELK/CloudWatch/Datadog
spring.devtools.enabled=false

# Actuator — production-safe (from Spec C)
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=never
management.endpoint.health.probes.enabled=true
management.metrics.export.prometheus.enabled=true

# Database — use environment variables for credentials
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Cache — enable for performance
spring.cache.type=caffeine
```

## Change 2 — logback-spring.xml

Create a Logback config that:
- Uses Spring profiles to switch between console (dev) and JSON (prod)
- Includes structured fields: timestamp, level, logger, thread, message
- Configured to output JSON when `spring.profiles.active=prod`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <springProperty name="LOG_FILE" source="logging.file.name" defaultValue="logs/app.log"/>
  
  <!-- Dev profile: human-readable console output -->
  <springProfile name="!prod">
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
      <encoder>
        <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
      </encoder>
    </appender>
    <root level="INFO">
      <appender-ref ref="CONSOLE"/>
    </root>
  </springProfile>
  
  <!-- Prod profile: JSON for log aggregators -->
  <springProfile name="prod">
    <appender name="JSON_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
      <file>${LOG_FILE}</file>
      <encoder class="net.logstash.logback.encoder.LogstashEncoder">
        <customFields>{"service":"spring-petclinic","environment":"production"}</customFields>
      </encoder>
      <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
        <fileNamePattern>${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
        <maxFileSize>100MB</maxFileSize>
        <maxHistory>30</maxHistory>
      </rollingPolicy>
    </appender>
    <root level="INFO">
      <appender-ref ref="JSON_FILE"/>
    </root>
  </springProfile>
</configuration>
```

## Change 3 — docs/DEPLOYMENT-OBSERVABILITY.md

Document:
1. How to enable production logging: `java -jar app.jar --spring.profiles.active=prod`
2. Where logs go: file at `logs/app.log` (rotated daily, max 100MB, 30-day retention)
3. How to integrate with ELK/CloudWatch/Datadog:
   - Point log shipper (Filebeat, CloudWatch Agent, Datadog agent) to `logs/app.log`
   - JSON format enables automatic field extraction in the aggregator
4. Key fields in each log event: timestamp, level, logger name, thread, message, context
5. Structured events to monitor: owner creation, pet updates, visit bookings, search misses, validation failures

## Acceptance Criteria
- [ ] `application-prod.properties` created with prod-safe defaults (no debug, no SQL logging)
- [ ] `logback-spring.xml` created with spring profiles: dev (console) and prod (JSON file)
- [ ] JSON Logback encoder is configured (logstash-logback-encoder dependency may be needed)
- [ ] `docs/DEPLOYMENT-OBSERVABILITY.md` explains:
  - How to activate prod profile
  - Log file location and rotation policy
  - Integration steps for ELK/CloudWatch/Datadog
  - Key fields and events to monitor
- [ ] `./mvnw test -q` passes (no new test failures from logback config)
- [ ] `java -jar target/spring-petclinic-4.0.0-SNAPSHOT.jar --spring.profiles.active=prod` starts without errors

## Verification Commands
```bash
cd /Users/jayachandranmurugesh/myprojects/spring-petclinic

# 1. Check files exist
ls -la src/main/resources/application-prod.properties
ls -la src/main/resources/logback-spring.xml
ls -la docs/DEPLOYMENT-OBSERVABILITY.md

# 2. Verify no Logback config conflicts
./mvnw validate -q

# 3. Build and test prod profile
./mvnw clean package -q
java -jar target/spring-petclinic-4.0.0-SNAPSHOT.jar --spring.profiles.active=prod &
sleep 3
curl -s http://localhost:8080/actuator/health
kill %1
```

## Dependencies
May need to add to pom.xml (if not already present):
```xml
<dependency>
  <groupId>net.logstash.logback</groupId>
  <artifactId>logstash-logback-encoder</artifactId>
  <version>7.4</version>
</dependency>
```

## Out of Scope
- Actual integration with ELK/CloudWatch (docs-only for now)
- Alert rule configuration (left to SRE/DevOps teams)
- Log retention policy enforcement at infra level
