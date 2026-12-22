# ADR-M05 — Kubernetes StatefulSet for Maintenance (database per replica kept)

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)

## Context

WP5 requires Kubernetes with at least two replicas. In Assignment 2 each Maintenance replica owns the records it created (single writer), stores them in its own database and is reached by the other replicas, by name, to execute commands on those records. WP1 c asks for one store shared by the replicas only for the aircraft event store (Aircraft Management) and the saga store (Flight Operations), to make optimistic concurrency effective; Maintenance has neither.

## Decision

Deploy Maintenance as a **StatefulSet** with a headless service and one `PersistentVolumeClaim` per pod. The pod name (`maintenance-0`, `maintenance-1`, …) is the `instanceId` (owner of its records); the peers are the other pods' stable DNS names (`maintenance-N.maintenance-headless:8082`), computed at start-up from `REPLICAS`. A normal `Service` load-balances external requests. Probes: startup and liveness on `/actuator/health/liveness`, readiness on `/actuator/health/readiness` (database + broker). Secrets come from a Kubernetes `Secret` created with `kubectl` (only a template is committed).

## Alternatives considered

1. **Deployment + emptyDir**: a restarted pod gets a new name and an empty database; its records would lose their owner.
2. **Deployment + one shared database**: changes the Assignment 2 design (database per replica) without a need for optimistic concurrency in Maintenance.

## Consequences

- A pod that restarts keeps its name, its data and its records; the others keep forwarding to it.
- Scaling down removes owners (their records stay readable from the read models but become read-only until the pod returns), so scaling down is a planned operation (PodDisruptionBudget `minAvailable: 1`).
- Horizontal autoscaling (HPA) is better suited to a stateless service of the group.
