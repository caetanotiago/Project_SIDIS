# ADR-M01 — "Aircraft & Maintenance" realised by two services

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)

## Context

The Assignment 3 statement describes three services: Flight Operations, Airports & Routes and Aircraft & Maintenance. Since Assignment 1, AISafe has four: Aircraft Management, Maintenance, Airports and Flight Routes, each owned by one student, each with three replicas, CQRS and its own databases (Assignment 2). The statement says the system was decomposed into "three (or more)" services and that the patterns of Assignments 1 and 2 must remain in place.

## Decision

Keep Aircraft Management and Maintenance as two deployables that together form the **Aircraft & Maintenance** bounded context of the statement. Aircraft Management owns the aircraft aggregate (and its event store, WP1 c); Maintenance owns templates and records and answers the maintenance part of step T3 (T3a, ADR-M02).

## Alternatives considered

1. **Merge both into one service.** Matches the statement literally, but rewrites two codebases one week before the deadline, mixes two owners in one module and risks regressions in the Assignment 1–2 tests (10 % of the grade).
2. **Aircraft Management answers all of T3 by calling Maintenance synchronously.** One reply for T3, but a synchronous dependency inside a saga step and a second hop for every SFO.
3. **Aircraft Management keeps its own copy of maintenance data (events) and decides alone.** No new step, but the due-maintenance rules (US222 policy) would be duplicated in another service.

## Consequences

- No regression: every Assignment 1–2 endpoint, event and test keeps working.
- T3 becomes two participant steps (T3a, T3b) of the same orchestrated saga; the orchestrator sends one more command.
- The message contract of variant D0, if it applies to the group, covers both replies of Aircraft & Maintenance (T3a and T3b).
- The C4 container view shows Aircraft & Maintenance as a boundary with two containers.
