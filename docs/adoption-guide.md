# Adoption Guide

## Preconditions

- The client application already has JDBC configuration under `spring.datasource.*`.
- The client application already has Spring Cloud Stream bindings configured.
- The client application exposes Actuator endpoints as required by your operational standard.

## Integration steps

1. Add the starter dependency.
2. Add `watchdog.*` configuration.
3. Expose the custom `watchdog` actuator endpoint.
4. Validate that the SQL returns `false` on the active Postgres site.
5. Validate the standardized binding names used by the client application.
6. Test a stop-and-recover scenario in a lower environment.
