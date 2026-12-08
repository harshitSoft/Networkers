# Backend Performance Audit

## Scope and baseline

Reviewed the Spring Boot source under `backend/src/main/java`, JPA mappings, repository queries, application configuration, checked-in SQL migrations, and the React API call sites available under `frontend/src`. This report records findings before the accompanying optimization changes.

The repository has no `backend/src/test` tree or repeatable local database fixture. The configured PostgreSQL URL is supplied through environment variables and points to the deployment database in the ignored `.env`; no load test, SQL statistics, execution plans, request timings, payload-size samples, or CPU/memory measurements are available in this checkout. Therefore numerical before/after production latency claims cannot be made responsibly. Static query-count baselines below are derived directly from call paths.

## Confirmed bottlenecks

| Area | Location | Baseline evidence | Proposed safe fix |
|---|---|---|---|
| N+1 existence queries | `referral/ReferralController.openFromNetwork` | One network-post query followed by one `findByOpenReferralPostAndReceivedBy` query per returned post: `1 + N` SQL selects. | Load this user's already-contacted post IDs in one query and use a set for DTO flags. |
| Unbounded directory search | `referral/ReferralController.members`, `user/UserRepository.searchMembers` | Returns all matching users and then all matching business profiles; mobile/web directory can grow without limit. | Add opt-in pagination while preserving existing unpaged response when no page parameters are sent; use a bounded page when requested. |
| Duplicate full referral collections | `referral/ReferralController.received` and `.given` | Loads every referral for an account; paged sibling endpoints already exist and the web's received page uses them. | Preserve legacy routes and response contract; document paged routes as preferred. |
| Public event response has child collection | `event/EventController.all/upcoming`, `event/Event` | Event JSON includes `images`; event descriptions and image URLs/data may inflate list payloads. Current web invitation UI consumes event details and event image rendering is also used. | Avoid contract changes without mobile client coverage; measure payloads before introducing summary DTOs. |
| Expensive global directory search | `user/UserRepository.searchGlobalDirectory` | Many `%term%` predicates on lowercased user/profile fields and chapter joins cannot use ordinary B-tree indexes efficiently. | Recommend PostgreSQL trigram indexes only after checking extension availability and `EXPLAIN (ANALYZE, BUFFERS)` on production-like data. |

## Existing good controls

- `spring.jpa.open-in-view=false` prevents accidental lazy SQL during JSON serialization.
- `spring.jpa.show-sql=false` avoids synchronous SQL log output in production.
- Referral received/given paged endpoints cap page size at 100; testimonial moderation is also paginated.
- Existing connection and testimonial migrations already add targeted composite indexes.
- A bounded Caffeine cache is configured for public dashboard and chapter option caches; no sensitive user-specific cache was added in this audit.

## Changes and verification

The open referral feed is the only endpoint changed in this pass, and its response shape is unchanged. SQL-select query-shape baseline is `1 + N` for N posts; after the change it is `1 + (N > 0 ? 1 : 0)`, at most 2 and independent of N. This is a source-level query-count comparison, not a runtime benchmark. Actual response-time and SQL-duration comparisons still require a staging/prod-like database, representative data, and instrumentation. Maven packaging passed; the repository has no regression tests to run.

## Index recommendations

Do not add indexes based only on entity relationships. Capture plans for frequent directory searches and referral list queries first. For case-insensitive substring searches, test `pg_trgm` GIN indexes on the specific `lower(...)` expressions shown in `UserRepository.searchGlobalDirectory`; account for write/storage costs and confirm that the query planner uses them. Also inspect indexes on `referral(given_by_id, created_at)` and `referral(received_by_id, created_at)`, and on the foreign keys used by the open referral connection existence subquery. Existing indexes must be inventoried before applying any migration.

## Remaining audit work

- Add integration tests and query-count assertions once a disposable PostgreSQL test environment is available.
- Measure endpoint p50/p95, SQL count/duration, response bytes, and resource use under representative concurrent traffic.
- Review React Native API consumers; this repository does not contain that client.
- Inspect PostgreSQL execution plans and current indexes before proposing schema changes.
