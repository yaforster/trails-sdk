# Trails SDK

Trails is an API-testing platform for defining, running, and reviewing tests. `io.github.yaforster:trails-sdk` is its
embeddable Spring Boot server and the contract used by independently replaceable adapters. A customer application
combines it with persistence, browser, and printing adapters; authentication and notifications are optional.

Alignment of versions across the Trails stack is done by importing `io.github.yaforster:trails-bom`.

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
