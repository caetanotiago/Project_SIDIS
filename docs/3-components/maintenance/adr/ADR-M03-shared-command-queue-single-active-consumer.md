# ADR-M03 — One shared command queue with a single active consumer, plus an idempotency log

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)

## Context

Events of Assignment 2 use one queue per replica (every replica must project every event). A saga command must be answered **once**. Each replica has its own database (Assignment 2), so an idempotency log is per replica. RabbitMQ delivers at least once.

## Decision

All Maintenance replicas consume `maintenance.saga-commands`, declared with **`x-single-active-consumer`**: one replica is active, the others are on standby and take over automatically if it disappears. Each replica keeps **`SAGA_COMMAND_LOG`** (`commandId` → stored reply, deliveries). A repeated `commandId` is answered with the stored reply and is not processed again.

## Alternatives considered

1. **One queue per replica** (like events): every replica would answer every command → N replies per command.
2. **Shared queue with competing consumers**: higher throughput, but two deliveries of the same command can go to two replicas whose logs do not see each other.
3. **Shared idempotency store** (one database for all replicas): effective, but breaks the database-per-replica design of Assignment 2 for Maintenance; justified only where optimistic concurrency needs it (aircraft event store).

## Consequences

- Duplicates reach the same replica, so the log is effective; demonstrated in tests and Postman.
- Throughput of T3a is that of one consumer; acceptable (a read-only check of a few milliseconds).
- After a fail-over the new active replica has its own log; since T3a is read-only the answer only differs if the data changed, and the orchestrator keeps the first reply per `(sagaId, step)`.
- Malformed or failing commands go to `maintenance.saga-commands.dlq` after the retries; procedure in Maintenance-Assignment3 §5.
