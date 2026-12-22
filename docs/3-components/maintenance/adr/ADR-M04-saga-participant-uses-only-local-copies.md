# ADR-M04 — The saga participant uses only local copies (no synchronous calls)

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)

## Context

The query side of Maintenance falls back to HTTP (B3a, B3d) when its local copy of the fleet or of the flight hours is still empty. Inside a message listener there is no user token: during the first tests the fallback answered `401` and the command was retried until it reached the DLQ, blocking the single active consumer for the retries.

## Decision

T3a reads **only** the local copies fed by events (`KNOWN_AIRCRAFT`, `KNOWN_SCHEDULED_FLIGHT`, read models of records and templates). An aircraft missing from the copy is a business answer (`UNKNOWN_AIRCRAFT`), not an error. The HTTP query `GET /api/v3/maintenance-windows` keeps the fallback (it has the user's token).

## Alternatives considered

1. **Keep the HTTP fallback with a service token (client credentials).** Possible once Keycloak is in place, but it still couples the saga step to the availability of Aircraft Management.
2. **Retry until Aircraft Management answers.** Blocks the queue and every other saga.

## Consequences

- T3a never depends on another service being up: lower latency, no cascading failure (resilience).
- An aircraft registered a few milliseconds before the saga may not be known yet; the saga fails cleanly and can be retried by the planner. Startup synchronisation (Assignment 2) fills the copy of a new replica.
