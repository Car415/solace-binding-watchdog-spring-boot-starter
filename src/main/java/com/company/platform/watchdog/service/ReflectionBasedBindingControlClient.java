package com.company.platform.watchdog.service;

import java.lang.reflect.Method;
import java.util.Map;

import com.company.platform.watchdog.model.BindingCheckResult;
import com.company.platform.watchdog.model.BindingRecoveryResult;
import com.company.platform.watchdog.model.BindingState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

/**
 * Reflection-based integration to avoid hard-wiring a specific Spring Cloud Stream version
 * into the starter skeleton. Replace or tighten this class once your estate standardizes the
 * exact binding lifecycle bean/API you want to use.
 */
public class ReflectionBasedBindingControlClient implements BindingControlClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReflectionBasedBindingControlClient.class);

    private final ApplicationContext applicationContext;

    public ReflectionBasedBindingControlClient(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public BindingCheckResult getBindingStatus(String bindingName) {
        try {
            Object controller = findLifecycleController();
            if (controller == null) {
                return new BindingCheckResult(bindingName, BindingState.UNKNOWN,
                        "No supported Spring Cloud Stream lifecycle controller bean found");
            }

            Method queryStateMethod = findMethod(controller.getClass(), "queryState", String.class);
            if (queryStateMethod == null) {
                return new BindingCheckResult(bindingName, BindingState.UNKNOWN,
                        "Lifecycle controller does not expose queryState(String)");
            }

            Object state = queryStateMethod.invoke(controller, bindingName);
            String stateText = state == null ? "UNKNOWN" : String.valueOf(state);
            BindingState bindingState = toBindingState(stateText);
            return new BindingCheckResult(bindingName, bindingState, "Resolved via lifecycle controller");
        } catch (Exception ex) {
            LOGGER.warn("Unable to query binding status for [{}]: {}", bindingName, ex.getMessage());
            return new BindingCheckResult(bindingName, BindingState.UNKNOWN, ex.getMessage());
        }
    }

    @Override
    public BindingRecoveryResult restartBinding(String bindingName) {
        try {
            Object controller = findLifecycleController();
            if (controller == null) {
                return new BindingRecoveryResult(bindingName, false, false,
                        "No supported Spring Cloud Stream lifecycle controller bean found");
            }

            Method restartMethod = findMethod(controller.getClass(), "restart", String.class);
            if (restartMethod != null) {
                restartMethod.invoke(controller, bindingName);
                return new BindingRecoveryResult(bindingName, true, true,
                        "Binding restart invoked via restart(String)");
            }

            Method stopMethod = findMethod(controller.getClass(), "stop", String.class);
            Method startMethod = findMethod(controller.getClass(), "start", String.class);
            if (stopMethod != null && startMethod != null) {
                stopMethod.invoke(controller, bindingName);
                startMethod.invoke(controller, bindingName);
                return new BindingRecoveryResult(bindingName, true, true,
                        "Binding restarted via stop(String) + start(String)");
            }

            return new BindingRecoveryResult(bindingName, false, false,
                    "Lifecycle controller does not expose supported restart methods");
        } catch (Exception ex) {
            LOGGER.warn("Unable to restart binding [{}]: {}", bindingName, ex.getMessage());
            return new BindingRecoveryResult(bindingName, true, false, ex.getMessage());
        }
    }

    private Object findLifecycleController() {
        Map<String, Object> candidates = applicationContext.getBeansOfType(Object.class);
        for (Object candidate : candidates.values()) {
            String className = candidate.getClass().getName();
            if (className.endsWith("BindingsLifecycleController") || className.endsWith("BindingServiceLifecycleController")) {
                return candidate;
            }
        }
        return null;
    }

    private Method findMethod(Class<?> type, String methodName, Class<?>... parameterTypes) {
        try {
            return type.getMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException ex) {
            return null;
        }
    }

    private BindingState toBindingState(String stateText) {
        String normalized = stateText == null ? "UNKNOWN" : stateText.trim().toUpperCase();
        if (normalized.contains("RUN") || normalized.contains("START")) {
            return BindingState.RUNNING;
        }
        if (normalized.contains("STOP") || normalized.contains("PAUSE")) {
            return BindingState.STOPPED;
        }
        return BindingState.UNKNOWN;
    }
}
