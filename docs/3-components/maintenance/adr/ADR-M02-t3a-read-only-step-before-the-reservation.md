# ADR-M02 — Step T3a: read-only maintenance check before the reservation

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)

## Context

T3 must ensure "that no maintenance is due within that window". Maintenance knows the ongoing records of every replica (read model) and the due-maintenance policy (US222). The reservation of the aircraft (turnaround, optimistic concurrency) belongs to Aircraft Management.

## Decision

Add the participant step **T3a `VerifyMaintenanceWindow`** to the SFO saga, executed by Maintenance **before** T3b (reservation). T3a is read-only: it changes no business state, so it needs no compensation. It rejects the window when a record is in progress, when a periodic template becomes due before the end of the window (calendar days at `windowEnd`, flight hours including the flight), or when the aircraft is unknown.

## Alternatives considered

1. **T3a after T3b.** Works, but every rejection would reserve and then release the aircraft (one more compensation, more events in the aircraft stream).
2. **Lock the window in Maintenance (semantic lock)** so that no record can start during it. Wrong for the domain: an unscheduled failure must always be recordable; that case is handled by GAUM instead.
3. **HTTP query from the orchestrator.** Simpler, but the statement requires commands and replies through the broker.

## Consequences

- The compensation path of a maintenance rejection only undoes T2 and T1.
- A record opened between T3a and T4 is not prevented; GAUM cancels the flight afterwards (countermeasure "re-reading values", documented in Maintenance-Assignment3 §2.4).
- The same check is offered as `GET /api/v3/maintenance-windows/{reg}` for planners and diagnosis.
