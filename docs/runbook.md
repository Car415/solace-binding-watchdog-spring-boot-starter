# Operational Runbook

## Expected behavior

- On active site: the watchdog evaluates configured bindings and recovers stopped bindings.
- On standby site: the watchdog does not attempt binding recovery.

## Key operational checks

- `/actuator/watchdog`
- application logs for `WatchdogService`
- application logs for `ReflectionBasedBindingControlClient`

## Common issues

### 1. Site role query fails
- Check datasource connectivity.
- Check SQL permissions.
- Check whether the SQL is valid for the target database.

### 2. Binding remains UNKNOWN
- The current skeleton could not find the expected Spring Cloud Stream lifecycle bean.
- Replace the reflection adapter with the exact lifecycle bean used in your estate.

### 3. Restart attempt fails repeatedly
- Check binder connectivity.
- Check whether maintenance or passive-site behavior is expected.
- Check for recovery cooldown configuration.
