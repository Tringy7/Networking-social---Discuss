# Discuss Test Scope Matrix

Source baseline: current working tree, 30 November 2026. The machine-readable source inventory records controller mappings, explicit rejection rules, transactions, queries, and locks. Existing tests are retained. A listed target is planned scope, not a claim of execution or full coverage.

| Module | Unit behavior | Integration behavior | E2E workflow target |
| --- | --- | --- | --- |
| Authentication | OTP attempt boundary, consumption and cooldown; token rotation; locked accounts; password validation | Cookie authentication, session revocation, HTTP validation; real Redis OTP TTL | Register, email verification, login, refresh, logout |
| User | Privacy filtering, reputation calculation and rank boundaries | Profile persistence, username search, media ownership | Login and update profile |
| Community | Owner and moderator permissions; locked community restrictions | Membership state, private requests, approval, owner transfer, filtered lists | Create, join, publish; private request and approval |
| Post | Pin permissions, attachment validation, state transitions | Published versus trash visibility, restore, save, vote, filtering | Publish, comment, reply, notification |
| Comment | Parent ownership and post matching; attachment rules | Nested replies, counters, votes, edit and delete permissions | Reply and navigate notification |
| Chat | Block rules, participant permissions, clientId idempotency | Direct conversation uniqueness, message history, real authenticated WebSocket | Two users open conversation and exchange messages |
| Notification | Recipient selection, actor exclusion, preferences, retry behavior | Outbox persistence, duplicate prevention and delivery | Business action, notification indicator and read |
| Reputation | Reaction score changes and thresholds | Concurrent updates and persisted score | React and retrieve updated profile |
| Report | Review permissions and resolution rules | Duplicate reports, resolve/reject, audit persistence | Report and review across roles |
| Media | Size/type/key validation and cleanup | Real MinIO upload/read/delete, private object access | Attach media to content |
| Admin | User/report decision rules | Role restriction, locks, search and audit | Lock community and enforce restrictions |

## Layer ownership

Keep branching rules in unit tests, HTTP and database contracts in integration tests, and cross-module workflows in E2E. Existing H2 controller tests validate application interactions, but cannot establish MySQL query, locking or concurrency correctness. Real infrastructure tests must fail visibly when Docker is unavailable rather than silently pass or disable themselves.

The current chat API still exposes a legacy request-decision endpoint, but opening a direct conversation sends immediately. Tests must preserve current behavior without adding an acceptance gate.
