# ADR-M07 — GAUM designed as a choreography started by Maintenance

- **Status:** accepted (design only, as required)
- **Author:** Maintenance (WP#4)

## Context

"Ground Aircraft for Unscheduled Maintenance" starts when an unscheduled maintenance record is created. The aircraft must become grounded, every future flight operation assigned to it must be cancelled and their slots released. The statement asks for a choreography (no coordinator), designed but not implemented.

## Decision

Maintenance publishes `UnscheduledMaintenanceRecorded` after creating the record (with an outbox, in the same transaction). Aircraft Management appends `AircraftGrounded` and publishes it; Flight Operations cancels the future operations and publishes `FlightOperationCancelled` per operation; Airports & Routes releases each slot (`DepartureSlotReleased`) and Aircraft Management releases each reservation (`ReservationReleased`). Completing the record ends the grounding (`AircraftReturnedToService`). Flow, compensations and comparison with SFO: Maintenance-Assignment3 §3.

## Alternatives considered

1. **Orchestrate GAUM from Maintenance.** Maintenance would have to know flights and slots, which belong to other contexts; nothing in GAUM needs a decision that only a coordinator could take.
2. **Keep the synchronous B3b only.** Grounds the aircraft but does not cancel flights or release slots.

## Consequences

- New consumers (e.g. notifications to the crew) can subscribe without changing any publisher.
- The flow is distributed: correlation id (`causeRecordId`) and tracing are needed to follow it.
- Requires a new attribute on the record (`scheduled` / `unscheduled`); seed data and B3b stay as they are for scheduled maintenance.
