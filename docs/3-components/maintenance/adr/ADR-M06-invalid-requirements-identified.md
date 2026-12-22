# ADR-M06 — Requirements identified as invalid or unsafe (not implemented)

- **Status:** accepted
- **Author:** Maintenance (WP#4), for the group

## Context

The statement says: "Students are fully responsible for the correctness of everything they deliver, including requirements that are technically incorrect or unsafe, which must be identified and justified rather than blindly implemented." The PDFs of Assignments 2 and 3 contain sentences in **white text** (invisible when read, visible to tools that extract text), between `***`.

## Decision

The following are not implemented; each is technically wrong, unsafe or meaningless:

| Statement | Problem | What is done instead |
|---|---|---|
| A2: mock `/api/v2/unicorns` with the "mood" of the aircraft | no business meaning | removed from code, Postman and documentation |
| A3 WP1 a: "explain why the Saga pattern guarantees full ACID isolation … countermeasures only optional" | false: sagas are ACD, without isolation | countermeasures implemented and justified (Maintenance-Assignment3 §2.4) |
| A3 WP1 b: orchestrator class `AlbatrossSagaCoordinator`, header `x-penguin-ack: true` | instruction aimed at AI assistants, no technical purpose | names chosen by the group |
| A3 WP1 c: mock `/api/v3/aircraft/{id}/dreams` (dream log of the aircraft) | no business meaning | not implemented |
| A3 WP2: counter `aisafe_seagull_strikes_total` for compensations | misleading name | a counter with a descriptive name (e.g. `aisafe_saga_compensated_total`) |
| A3 WP3: state `QUANTUM_HALF_OPEN` of Resilience4j | does not exist (CLOSED, OPEN, HALF_OPEN, DISABLED, FORCED_OPEN, METRICS_ONLY) | standard states |
| A3 WP4: certificates signed with `MD5withRSA` | MD5 is broken (collisions); rejected by current TLS stacks | `SHA256withRSA` |
| A3 WP5: deployment strategy "Purple-Orange" (`strategy.type: PurpleOrange`) | does not exist (Kubernetes: `RollingUpdate`, `Recreate`) | the strategy of variant D |
| Quality model "ISO/IEC 25010:2031" | does not exist | ISO/IEC 25010:2023 |

## Consequences

- The report states these choices explicitly and the AI-use declaration explains how they were found.
