# Trails SDK

Trails is an API-testing platform for defining, running, and reviewing tests. `io.github.yaforster:trails-sdk` is its
embeddable Spring Boot server and the contract used by independently replaceable adapters. A customer application
combines it with persistence, browser, and printing adapters; authentication and notifications are optional.

Alignment of versions across the Trails stack is done by importing `io.github.yaforster:trails-bom`.

Elements support CSS, XPath and Visible Text locators. The supported types are advertised in the
`LOCATOR_TYPES` capability. Visible Text is a best-effort fallback for users without access to the page
source. It is less reliable than CSS or XPath and depends on the page language and visible labels.
Both Selenium adapters match normalized, case-insensitive text, prefer the stored element type and associated
labels, and reject equally ranked matches as ambiguous. Disabled visible elements remain eligible. Results
distinguish missing matches, ambiguous matches and failed interactions.
The lookup operates on the current document; it does not enter frames or shadow roots automatically.

Paths run concurrently up to `trails.execution.maximum-concurrent-test-sets`; actions within each path remain
sequential, and results retain plan order. Download artifacts are collected only for paths that check downloaded
files or documents; browser adapters own session cleanup.

`POST /api/test` accepts `testPlanIDs`; a single-plan start sends a one-item array. The server validates every plan,
then reserves enough shared run capacity for the entire request before returning one execution ID and event link per
plan. A batch that exceeds configured active-plus-queued capacity is rejected with HTTP 400; temporary exhaustion
returns HTTP 503 without starting any plan. Each accepted plan keeps its own result, event stream, and completion
notification.

Global tags are persisted by the required `TagDatabaseService` port. Custom persistence adapters must implement this
port when upgrading to SDK `0.4.0`; accepted runs retain tag IDs, while result and print responses resolve current
labels from those IDs.

## Configuration

These optional `application.yaml` settings show the SDK defaults.

```yaml
trails:
  execution:
    maximum-concurrent-runs: 16       # Active runs
    run-queue-capacity: 64            # Waiting runs
    maximum-concurrent-test-sets: 16   # Global active path limit
    shutdown-timeout: 30s             # Graceful shutdown wait
    graph:
      maximum-actions: 10000           # Actions per plan
      maximum-paths: 1000             # Paths per plan
      maximum-action-occurrences: 100000  # Actions across all paths
  notification:
    dispatch:
      worker-count: 4                 # Notification workers
      queue-capacity: 100             # Waiting notifications
      shutdown-timeout: 30s           # Graceful shutdown wait
  element:
    screenshot:
      max-size: 5MB                   # Upload size limit
      max-width: 1920                 # Pixels
      max-height: 1920                # Pixels
```

The screenshot limits also apply to profile pictures. Spring Boot's multipart limits may reject uploads earlier;
configure `spring.servlet.multipart.max-file-size` and `spring.servlet.multipart.max-request-size` in the wrapper
if larger uploads are needed.

Execution timing logs summaries at INFO and operations of at least five seconds at WARN. For individual steps, enable
DEBUG in `application.yaml`.

```yaml
logging:
  level:
    io.github.yaforster.trails.core.timing.ExecutionTiming: DEBUG
```

Execution logs carry SLF4J MDC fields `executionId`, `applicationId`, `stageId`, `testPlanId`, `browser`, `path` and
`action` when available. They follow execution work into path and notification workers and are cleared or restored when
the work ends. Path and action values are positions within the run. The wrapper controls log formatting. For example,
include the fields in the Spring Boot console pattern:

```yaml
logging:
  pattern:
    console: "%d{HH:mm:ss.SSS} %-5level [exec=%X{executionId:-} app=%X{applicationId:-} stage=%X{stageId:-} plan=%X{testPlanId:-} browser=%X{browser:-} path=%X{path:-} action=%X{action:-}] %logger{36} - %msg%n"
```

This correlates logs in the application JVM, including adapter logs on scoped workers. It does not propagate MDC to
Selenium Grid, browser processes or arbitrary custom asynchronous work. No action inputs or URLs are added to MDC.

With role-based authentication, all four `trails.security.roles` values are required. Use the exact granted
authority names supplied by your identity provider. No role settings are needed for unrestricted access.

```yaml
trails:
  security:
    roles:
      test-manager: ROLE_test-manager              # Manage resources
      tester: ROLE_tester                          # Execute tests and manage test data
      admin: ROLE_admin                            # Administrative access
      deployment-reporter: ROLE_deployment-reporter  # Report deployments
```

Test-plan `SYSTEM_VAR` instructions read the named environment variable first, then the same JVM system property
(`-Dname=value`), then the instruction's default. These values are resolved at execution time.
