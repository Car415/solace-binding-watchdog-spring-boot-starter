# Solace Binding Watchdog Spring Boot Starter

A lightweight internal Spring Boot starter for Java 8 / Spring Boot 2.6.4 applications that use Spring Cloud Stream bindings and need local self-healing for stopped consumer bindings.

## What it does

On a schedule, the starter:

1. Uses the client application's existing `DataSource` to determine whether the current site is active.
2. Checks the configured binding state.
3. Restarts the binding when the current site is active and the binding is not running.

## Design notes

- The starter reuses the client app's `spring.datasource.*` configuration.
- The starter reuses the client app's Spring Cloud Stream binding configuration.
- The active-site decision is driven by a SQL check, typically `select pg_is_in_recovery()`.
- The binding integration is implemented through a reflection-based adapter so the skeleton stays decoupled from one exact Spring Cloud Stream lifecycle API. In production, you should tighten `ReflectionBasedBindingControlClient` to your standardized binding control bean/API.

## Client adoption

Add the dependency:

```xml
<dependency>
    <groupId>com.company.platform</groupId>
    <artifactId>solace-binding-watchdog-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

Add configuration:

```yaml
watchdog:
  enabled: true
  fixed-delay-ms: 30000
  initial-delay-ms: 15000
  binding-names:
    - input
  active-site-check:
    enabled: true
    sql: "select pg_is_in_recovery()"
    active-when-result-is: false
  recovery:
    enabled: true
    max-attempts-per-cycle: 1
    cooldown-ms: 60000
  logging:
    log-running-binding: false

management:
  endpoints:
    web:
      exposure:
        include: health,info,bindings,watchdog
```

## Key files

- `WatchdogAutoConfiguration.java`: starter bean wiring.
- `WatchdogProperties.java`: configuration contract.
- `JdbcActiveSiteChecker.java`: active-site detection via the client application's `DataSource`.
- `ReflectionBasedBindingControlClient.java`: status/restart integration point for bindings.
- `WatchdogService.java`: main orchestration.
- `WatchdogEndpoint.java`: read-only actuator endpoint.

## Next hardening steps

1. Replace the reflection-based binding integration with the exact Spring Cloud Stream lifecycle bean used in your estate.
2. Add Micrometer metrics.
3. Add binding-name validation at startup.
4. Add richer integration tests against your chosen binder setup.
