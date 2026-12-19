package io.github.yaforster.trails.core.timing;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.slf4j.MDC;

/** Scopes Trails execution identifiers to the current thread's log events. */
final class ExecutionLogContext {
    private static final String EXECUTION_ID = "executionId";
    private static final String APPLICATION_ID = "applicationId";
    private static final String STAGE_ID = "stageId";
    private static final String TEST_PLAN_ID = "testPlanId";
    private static final String BROWSER = "browser";
    private static final String PATH = "path";
    private static final String ACTION = "action";
    private static final String[] KEYS = {EXECUTION_ID, APPLICATION_ID, STAGE_ID, TEST_PLAN_ID, BROWSER, PATH, ACTION};

    private ExecutionLogContext() {}

    static <T> T inContext(Optional<ExecutionTiming.Context> context, Supplier<T> action) {
        Map<String, String> previous = currentValues();
        try {
            apply(context.map(ExecutionLogContext::values)
                         .orElseGet(Map::of));
            return action.get();
        } finally {
            apply(previous);
        }
    }

    private static Map<String, String> currentValues() {
        Map<String, String> values = new LinkedHashMap<>();
        for (String key : KEYS) {
            String value = MDC.get(key);
            if (value != null) {
                values.put(key, value);
            }
        }
        return values;
    }

    private static Map<String, String> values(ExecutionTiming.Context context) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put(EXECUTION_ID, context.executionId()
                                        .toString());
        context.applicationId()
               .ifPresent(id -> values.put(APPLICATION_ID, id.toString()));
        context.stageId()
               .ifPresent(id -> values.put(STAGE_ID, id.toString()));
        context.testPlanId()
               .ifPresent(id -> values.put(TEST_PLAN_ID, id.toString()));
        context.browser()
               .ifPresent(browser -> values.put(BROWSER, browser.name()));
        context.path()
               .ifPresent(path -> values.put(PATH, Integer.toString(path)));
        context.action()
               .ifPresent(action -> values.put(ACTION, Integer.toString(action)));
        return values;
    }

    private static void apply(Map<String, String> values) {
        for (String key : KEYS) {
            String value = values.get(key);
            if (value == null) {
                MDC.remove(key);
            } else {
                MDC.put(key, value);
            }
        }
    }
}
