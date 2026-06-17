# Deployment & Observability Configuration

This document provides guidance for deploying the Spring PetClinic application with production observability and structured logging.

## Activating the Production Profile

The production profile enables security hardening, structured JSON logging, and performance optimizations.

### Using Command Line

```bash
java -jar target/spring-petclinic-4.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

### Using Environment Variables

```bash
export SPRING_PROFILES_ACTIVE=prod
java -jar target/spring-petclinic-4.0.0-SNAPSHOT.jar
```

### Using Docker

```dockerfile
FROM eclipse-temurin:17-jdk
COPY target/spring-petclinic-4.0.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

### Using Kubernetes

```yaml
spec:
  containers:
  - name: petclinic
    image: petclinic:4.0.0-SNAPSHOT
    env:
    - name: SPRING_PROFILES_ACTIVE
      value: "prod"
```

## Logging Configuration

### Log File Location and Rotation

When the `prod` profile is active:

- **Log File**: `logs/app.log`
- **Format**: JSON (one JSON object per line)
- **Rotation Policy**: Daily with size-based rotation
- **Max File Size**: 100 MB
- **Max History**: 30 days
- **Rotation Pattern**: `logs/app.log.YYYY-MM-DD.N.gz`

Example rotated files:
```
logs/app.log
logs/app.log.2026-06-17.1.gz
logs/app.log.2026-06-16.1.gz
logs/app.log.2026-06-16.2.gz
logs/app.log.2026-06-15.1.gz
```

### Development Logging

When running without the `prod` profile (default):

- **Output**: Console (STDOUT)
- **Format**: Human-readable text
- **Pattern**: `HH:mm:ss.SSS [thread] LEVEL logger - message`
- **Level**: INFO

## Integration with Observability Backends

### ELK Stack (Elasticsearch, Logstash, Kibana)

1. **Install Filebeat** on the server:
   ```bash
   curl -L -O https://artifacts.elastic.co/downloads/beats/filebeat/filebeat-8.0.0-linux-x86_64.tar.gz
   tar xzf filebeat-8.0.0-linux-x86_64.tar.gz
   cd filebeat-8.0.0-linux-x86_64
   ```

2. **Configure Filebeat** (`filebeat.yml`):
   ```yaml
   filebeat.inputs:
   - type: log
     enabled: true
     paths:
       - /var/log/petclinic/app.log
   
   output.elasticsearch:
     hosts: ["elasticsearch:9200"]
   ```

3. **Start Filebeat**:
   ```bash
   ./filebeat -c filebeat.yml
   ```

4. **View in Kibana** at `http://kibana:5601`
   - Create index pattern: `filebeat-*`
   - Search and visualize structured logs

### AWS CloudWatch

1. **Install CloudWatch Agent**:
   ```bash
   wget https://s3.amazonaws.com/amazoncloudwatch-agent/amazon_linux/amd64/latest/amazon-cloudwatch-agent.rpm
   sudo rpm -U ./amazon-cloudwatch-agent.rpm
   ```

2. **Configure agent** (`amazon-cloudwatch-agent.json`):
   ```json
   {
     "logs": {
       "logs_collected": {
         "files": {
           "collect_list": [
             {
               "file_path": "/var/log/petclinic/app.log",
               "log_group_name": "/aws/petclinic/application",
               "log_stream_name": "petclinic-prod",
               "timestamp_format": "%Y-%m-%dT%H:%M:%S.%f%z"
             }
           ]
         }
       }
     }
   }
   ```

3. **Start the agent**:
   ```bash
   sudo /opt/aws/amazon-cloudwatch-agent/bin/amazon-cloudwatch-agent-ctl \
     -a fetch-config \
     -m ec2 \
     -s \
     -c file:amazon-cloudwatch-agent.json
   ```

4. **View logs** in CloudWatch Logs Console

### Datadog

1. **Install Datadog Agent**:
   ```bash
   DD_AGENT_MAJOR_VERSION=7 DD_API_KEY=<your-api-key> DD_SITE="datadoghq.com" bash -c \
     "$(curl -L https://s3.amazonaws.com/dd-agent/scripts/install_agent.sh)"
   ```

2. **Configure agent** (`/etc/datadog-agent/datadog.yaml`):
   ```yaml
   api_key: <your-api-key>
   logs_enabled: true
   ```

3. **Add log configuration** (`/etc/datadog-agent/conf.d/spring_petclinic.d/conf.yaml`):
   ```yaml
   logs:
     - type: file
       path: /var/log/petclinic/app.log
       service: spring-petclinic
       source: springboot
       tags:
         - env:prod
   ```

4. **Restart agent**:
   ```bash
   sudo systemctl restart datadog-agent
   ```

5. **View in Datadog** at `https://app.datadoghq.com/logs`

## Key Fields in Log Events

Each JSON log event contains the following fields:

| Field | Description | Example |
|-------|-------------|---------|
| `timestamp` | ISO 8601 timestamp | `2026-06-17T10:30:45.123Z` |
| `level` | Log level | `INFO`, `WARN`, `ERROR` |
| `logger_name` | Logger class name | `org.springframework.samples.petclinic.owner.OwnerController` |
| `thread_name` | Thread identifier | `http-nio-8080-exec-1` |
| `message` | Log message | `Owner created: id=1, firstName=John` |
| `service` | Service name | `spring-petclinic` |
| `environment` | Deployment environment | `production` |
| `exception` | Stack trace (if applicable) | (multi-line stack trace) |

### Sample JSON Log Entry

```json
{
  "@timestamp": "2026-06-17T10:30:45.123Z",
  "level": "INFO",
  "logger_name": "org.springframework.samples.petclinic.owner.OwnerController",
  "thread_name": "http-nio-8080-exec-1",
  "message": "Owner created: id=1, firstName=John, lastName=Doe",
  "service": "spring-petclinic",
  "environment": "production"
}
```

## Structured Events to Monitor

### Critical Business Events

1. **Owner Creation/Updates**
   - Monitor: `Owner created: id=*, firstName=*, lastName=*`
   - Alert: More than 10 owners created per minute (data anomaly)

2. **Pet Registration**
   - Monitor: `Pet registered: id=*, ownerId=*, type=*`
   - Alert: Pet registration failures

3. **Visit Bookings**
   - Monitor: `Visit scheduled: id=*, petId=*, date=*`
   - Alert: Future date validation failures

4. **Search Operations**
   - Monitor: `Search performed: query=*, results=*`
   - Alert: Search timeouts or no results

### Security & Error Events

1. **Validation Failures**
   - Monitor: `Validation error: field=*, message=*`
   - Alert: Spike in validation failures (>50 per minute)

2. **Access Errors**
   - Monitor: `HTTP 404`, `HTTP 403` responses
   - Alert: Suspicious access patterns

3. **Database Errors**
   - Monitor: `Database error: operation=*, table=*`
   - Alert: Connection pool exhaustion, query timeouts

4. **Application Errors**
   - Monitor: Log level `ERROR` or `WARN`
   - Alert: Any ERROR logged in production

## Performance Monitoring

### Metrics via Prometheus

The application exposes metrics at:

```
GET http://localhost:8080/actuator/metrics
```

Key metrics to track:

- `http.server.requests.duration` - HTTP request latency
- `jdbc.connections.active` - Active database connections
- `cache.gets` - Cache hit/miss ratio
- `jvm.memory.usage` - JVM heap/non-heap memory
- `jvm.threads.live` - Active thread count

### Health Checks

The health endpoint is available at:

```
GET http://localhost:8080/actuator/health
```

Returns:
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "livenessState": { "status": "UP" },
    "readinessState": { "status": "UP" }
  }
}
```

## Troubleshooting

### Logs Not Appearing

1. Verify the `prod` profile is active:
   ```bash
   curl http://localhost:8080/actuator/env | grep "spring.profiles.active"
   ```

2. Check log directory permissions:
   ```bash
   ls -la logs/
   ```

3. Review startup logs for Logback initialization errors:
   ```bash
   java -jar app.jar --spring.profiles.active=prod 2>&1 | grep -i logback
   ```

### High Disk Usage

Check log rotation:
```bash
du -sh logs/
ls -lh logs/app.log*
```

If logs are growing too fast:
1. Lower `maxFileSize` in `logback-spring.xml`
2. Reduce `maxHistory` retention period
3. Investigate application for excessive logging

### Integration Issues with Observability Backend

1. **Filebeat/Agent Connection Error**: Check network connectivity to backend
2. **Missing Fields**: Ensure JSON encoder is being used (check logback config)
3. **Timestamp Issues**: Verify timestamp parsing in backend (use ISO 8601 format)

## Production Checklist

- [ ] Verified `spring.profiles.active=prod` is set
- [ ] Log directory (`logs/`) is writable and has sufficient disk space
- [ ] Observability backend (ELK/CloudWatch/Datadog) is configured and reachable
- [ ] Log shipper agent is running and tailing `logs/app.log`
- [ ] Dashboards and alerts are configured in the backend
- [ ] Regular log retention is monitored (30-day default)
- [ ] Database credentials are set via environment variables (not in properties)
- [ ] Actuator endpoints are restricted (only `/health`, `/info`, `/metrics`)
- [ ] Application starts successfully with `./mvnw test` and builds pass
- [ ] Health check passes: `curl http://localhost:8080/actuator/health`
