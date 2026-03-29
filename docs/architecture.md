# Architecture

## Runtime flow

1. Client application starts.
2. Spring Boot loads the client application's `application.yml`.
3. The client application's `DataSource` and Spring Cloud Stream bindings are created.
4. This starter is discovered from `spring.factories`.
5. The starter auto-configures the watchdog beans.
6. The scheduled watchdog runs on the configured interval.
7. The watchdog runs the configured SQL against the client app `DataSource`.
8. If the result indicates the site is active, the watchdog checks the configured binding state.
9. If the binding is not running, the watchdog tries to restart it.

## Why local self-healing

This design keeps recovery local to each application while standardizing implementation through a reusable artifact. It avoids a central recovery single point of failure while still allowing central monitoring to consume actuator status.
