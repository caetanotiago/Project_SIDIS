# AISafe Flight Management System — Distributed Architecture (SIDIS 2026/2027, Assignment 1)

**ISEP — Instituto Superior de Engenharia do Porto**

**Generated:** 2026-12-22

| Student | Number | Work package |
|---|---|---|
| Tiago Caetano | 1241945 | WP3 Flight Routes |
| Tiago Moreira | 1240883 | WP1 Aircraft Management |
| Afonso Ribeiro | 1240857 | WP2 Airports |
| Diogo Fernandes | 1240632 | WP4 Maintenance |

<div style="page-break-before: always;"></div>

## Table of contents

- [Part I — System](#sec-part-i-system)
  - [Introduction and conventions](#sec-introduction-and-conventions)
    - [AISafe — Architecture Documentation (C4+1)](#sec-aisafe-architecture-documentation-c4-1)
  - [C4 Level 1 — System Context](#sec-c4-level-1-system-context)
  - [C4 Level 2 — Containers](#sec-c4-level-2-containers)
    - [Port Allocation (C4 Level 2 — deployment configuration)](#sec-port-allocation-c4-level-2-deployment-configuration)
    - [Integration Contracts (L2)](#sec-integration-contracts-l2)
- [Part II — Shared infrastructure (`common`)](#sec-part-ii-shared-infrastructure-common)
  - [C4 Level 3 — Components](#sec-c4-level-3-components)
    - [C4 Level 3 — common library: Components](#sec-c4-level-3-common-library-components)
  - [C4 Level 4 — Code](#sec-c4-level-4-code)
    - [C4 Level 4 — common library: Code](#sec-c4-level-4-common-library-code)
- [Part III — Services](#sec-part-iii-services)
  - [Aircraft Management (WP1)](#sec-aircraft-management-wp1)
    - [C4 Level 3 — Aircraft Management Service: Components](#sec-c4-level-3-aircraft-management-service-components)
    - [C4 Level 4 — Aircraft Management Service: Code](#sec-c4-level-4-aircraft-management-service-code)
    - [C4+1 — Aircraft Management Service: Scenarios](#sec-c4-1-aircraft-management-service-scenarios)
  - [Airports (WP2)](#sec-airports-wp2)
    - [C4 Level 3 — Airports Service: Components](#sec-c4-level-3-airports-service-components)
    - [C4 Level 4 — Airports Service: Code](#sec-c4-level-4-airports-service-code)
    - [C4+1 — Airports Service: Scenarios](#sec-c4-1-airports-service-scenarios)
  - [Flight Routes (WP3)](#sec-flight-routes-wp3)
    - [C4 Level 3 — Flight Routes Service: Components](#sec-c4-level-3-flight-routes-service-components)
    - [C4 Level 4 — Flight Routes Service: Code](#sec-c4-level-4-flight-routes-service-code)
    - [C4+1 — Flight Routes Service: Scenarios](#sec-c4-1-flight-routes-service-scenarios)
  - [Maintenance (WP4)](#sec-maintenance-wp4)
    - [Maintenance Service — Assignment 3 (production readiness)](#sec-maintenance-service-assignment-3-production-readiness)
    - [C4 Level 3 — Maintenance Service: Components](#sec-c4-level-3-maintenance-service-components)
    - [ADR-M01 — "Aircraft & Maintenance" realised by two services](#sec-adr-m01-aircraft-maintenance-realised-by-two-services)
    - [ADR-M02 — Step T3a: read-only maintenance check before the reservation](#sec-adr-m02-step-t3a-read-only-maintenance-check-before-the-rese)
    - [ADR-M03 — One shared command queue with a single active consumer, plus an idempotency log](#sec-adr-m03-one-shared-command-queue-with-a-single-active-consum)
    - [ADR-M04 — The saga participant uses only local copies (no synchronous calls)](#sec-adr-m04-the-saga-participant-uses-only-local-copies-no-synch)
    - [ADR-M05 — Kubernetes StatefulSet for Maintenance (database per replica kept)](#sec-adr-m05-kubernetes-statefulset-for-maintenance-database-per)
    - [ADR-M06 — Requirements identified as invalid or unsafe (not implemented)](#sec-adr-m06-requirements-identified-as-invalid-or-unsafe-not-imp)
    - [ADR-M07 — GAUM designed as a choreography started by Maintenance](#sec-adr-m07-gaum-designed-as-a-choreography-started-by-maintenan)
    - [C4 Level 4 — Maintenance Service: Code](#sec-c4-level-4-maintenance-service-code)
    - [C4+1 — Maintenance Service: Scenarios](#sec-c4-1-maintenance-service-scenarios)
- [Appendix A — Postman collections](#sec-appendix-a-postman-collections)
  - [AISafe - Aircraft Management (SIDIS)](#sec-aisafe-aircraft-management-sidis)
  - [AISafe - Airports (Assignment 2: CQRS + AMQP)](#sec-aisafe-airports-assignment-2-cqrs-amqp)
  - [AISafe - Flight Routes (distributed)](#sec-aisafe-flight-routes-distributed)
  - [AISafe - Maintenance Service (WP#4, Assignments 2 and 3)](#sec-aisafe-maintenance-service-wp-4-assignments-2-and-3)
- [Appendix B — Source files](#sec-appendix-b-source-files)

<div style="page-break-before: always;"></div>

<a id="sec-part-i-system"></a>

# Part I — System

<a id="sec-introduction-and-conventions"></a>

## Introduction and conventions

<a id="src-readme"></a>

*Source: docs/README.md*


<a id="sec-aisafe-architecture-documentation-c4-1"></a>

### AISafe — Architecture Documentation (C4+1)

The architecture is documented with the **C4 model** (Simon Brown) plus a fifth view of **scenarios** (C4+1). Each level zooms into the previous one and is written for a different audience.

| Level | Question it answers | Audience | Document |
|---|---|---|---|
| **L1 — Context** | How does AISafe fit into the world? Who uses it? | everyone (business, managers, team) | [1-context/Context.md](#src-1-context-context) |
| **L2 — Containers** | Which separately deployable units make up AISafe, and how do they communicate? Replication, consistency, fault tolerance, security, deployment. | engineers, project manager | [2-containers/Containers.md](#src-2-containers-containers) · [Ports.md](#src-2-containers-ports) · [Integration-Contracts.md](#src-2-containers-integration-contracts) (REST contracts; section 9: RabbitMQ event contracts and how to publish/consume) |
| **L3 — Components** | What are the main building blocks inside each container? | developers of that service | [3-components/](3-components/) |
| **L4 — Code** | Which classes implement the components (domain model, class diagrams, patterns)? | developers | [4-code/](4-code/) |
| **+1 — Scenarios** | How do the elements work together in each use case (user stories, sequence diagrams, tests)? | everyone; validates L1–L4 | [5-scenarios/](5-scenarios/) |


<a id="sec-contents-per-container"></a>

#### Contents per container

| Container | Owner | Status | L3 Components | L4 Code | +1 Scenarios |
|---|---|---|---|---|---|
| **Aircraft Management (WP#1)** | Tiago Moreira | complete (Assignment 2: CQRS + events) | [Components](#src-3-components-aircraftmanagement-aircraftmanagement-component) | [Code](#src-4-code-aircraftmanagement-aircraftmanagement-code) | [Scenarios](#src-5-scenarios-aircraftmanagement-aircraftmanagement-scenarios) |
| **Maintenance (WP#4)** | Diogo Fernandes | Assignment 2 complete; Assignment 3: [SFO T3a, GAUM design, Kubernetes, ADRs](#src-3-components-maintenance-maintenance-assignment3) | [Components](#src-3-components-maintenance-maintenance-components) | [Code](#src-4-code-maintenance-maintenance-code) | [Scenarios](#src-5-scenarios-maintenance-maintenance-scenarios) |
| **Airports (WP#2)** | Afonso Ribeiro | complete | [Components](#src-3-components-airports-airports-components) | [Code](#src-4-code-airports-airports-code) | [Scenarios](#src-5-scenarios-airports-airports-scenarios) |
| **Flight Routes (WP#3)** | Tiago Caetano | complete | [Components](#src-3-components-flightroutes-flightroutes-components) | [Code](#src-4-code-flightroutes-flightroutes-code) | [Scenarios](#src-5-scenarios-flightroutes-flightroutes-scenarios) |
| *common library* (shared) | Tiago Caetano | — | [Components](#src-3-components-common-common-components) | [Code](#src-4-code-common-common-code) | (exercised by every scenario) |

L1 and L2 describe the **whole system** and are shared by the team; L3, L4 and +1 are written **per container** by its owner. Flight Routes is the reference example.


<a id="sec-how-to-build-and-run"></a>

#### How to build and run

Requirements: **JDK 21** and, for Assignment 2 messaging, **Docker** (Docker Desktop on Windows/macOS) for RabbitMQ. Maven is not needed: the wrapper `./mvnw` (`mvnw.cmd` on Windows) is in `code/`. All commands below run from `code/` unless stated otherwise.

**1. Once: broker credentials.** From the repository root, copy `infra/.env.example` to `infra/.env` and replace the placeholder user and password. `infra/.env` is git-ignored; never commit it. There is no `guest/guest` account. `start-all.*`, `start-replicas.*` and `run-instance.*` all load `infra/.env` (variables already set in the environment win), so every replica gets `RABBITMQ_*`.

| Variable (`infra/.env` or environment) | Default | Used by |
|---|---|---|
| `RABBITMQ_USER`, `RABBITMQ_PASSWORD` | none (required) | broker account, `spring.rabbitmq.username/password` |
| `RABBITMQ_HOST`, `RABBITMQ_PORT` | `localhost`, `5672` | `spring.rabbitmq.host/port`, scripts |
| `AISAFE_MESSAGING_ENABLED` | `true` (Flight Routes, Aircraft Management) | `aisafe.messaging.enabled` |
| `AISAFE_EXTERNAL_EVENTS` | `false` | Flight Routes `aisafe.flightroutes.external-events.enabled` ([Integration-Contracts §9.4](#sec-9-4-events-expected-from-the-other-services)) |

**2. Build and test.**

```bash
./mvnw -B clean verify                # build the 4 services and common + all tests
```

`RouteEventsBrokerTest` runs only when RabbitMQ is reachable with the credentials of `infra/.env` (otherwise it is skipped); every other test needs no broker.

**3. Start.**

```bash
./scripts/start-all.sh [replicas] [profiles] [jvm-options]      # e.g. ./scripts/start-all.sh 3 demo
.\scripts\start-all.ps1 [-Replicas 1-3] [-Profiles demo,tls] [-Memory "-Xmx320m"]
./scripts/stop-all.sh [--broker]   # or .\scripts\stop-all.ps1 [-Broker]
# RabbitMQ by hand (repository root):
docker compose -f infra/docker-compose.rabbitmq.yml --env-file infra/.env up -d --wait
```

- **RabbitMQ:** you do not have to start it by hand: `start-all` checks that the broker is reachable and runs the `docker compose` command above if it is not. If Docker is missing, `infra/.env` is missing or the broker does not come up, it stops with a message saying what to do; it never hangs. `stop-all --broker` / `-Broker` stops the replicas and the broker; without the flag the broker keeps running. Broker data is kept in the Docker volume `aisafe_rabbitmq-data`; `docker compose -f infra/docker-compose.rabbitmq.yml --env-file infra/.env down -v` erases it.
- **Management UI:** <http://localhost:15672>, log in with `RABBITMQ_USER` / `RABBITMQ_PASSWORD` from `infra/.env`. The **Exchanges** and **Queues** tabs show the exchanges `aisafe.<service>.events`, the queues `<instanceId>.<sourceService>` and their `.dlq` ([Integration-Contracts §9.2](#sec-9-2-exchanges-routing-keys-and-queues)); a queue's *Get messages* shows its events.
- **Running without a broker:** set `AISAFE_MESSAGING_ENABLED=false` before `start-all` (or `java -jar`). The service then neither publishes nor consumes events; Flight Routes still answers from its own read models, which then contain only the writes made on that replica. Event contracts: [Integration-Contracts §9](#sec-9-assignment-2-event-contracts); reliability and known limitations: [Containers §3.4–3.6](#sec-3-4-fault-tolerance).
- **`start-all`** starts every service with `replicas` (1–3, default 3) replicas, extra Spring `profiles` (default none) and JVM options (default `-Xmx320m`). It builds the jars first if they are missing, writes logs and PID files to `code/logs/`, waits for **`/actuator/health/liveness`** and prints the URL of each replica (`/actuator/health/readiness` also includes RabbitMQ). **`stop-all`** stops them. 12 JVMs need several GB of RAM; use 1 or 2 replicas per service on a small machine. One service only: `scripts/start-replicas.* <service> [profiles] [replicas]`; one replica: `scripts/run-instance.*`.
- **Databases:** one per replica. Flight Routes and Aircraft Management use H2 **files** in `code/data/` (git-ignored; delete the folder, and purge the queues, to start again from the demo data); the other services use in-memory H2.
- **Profiles:** `demo` loads demonstration data (different in each replica) in Aircraft Management, Airports, Flight Routes and Maintenance. Flight Routes, Aircraft Management and Maintenance insert it only once and publish it as events (Aircraft Management and Maintenance also re-announce the state each replica owns at every start). `tls` switches every replica and every inter-service call to HTTPS. Before the first `tls` run, create the development certificate with `./scripts/generate-dev-certs.sh` (or `.\scripts\generate-dev-certs.ps1`) and rebuild; it is not stored in git.
- **Tokens:** `POST /auth/dev-token` on any replica with `{"username": "atcc1", "roles": ["ATCC"]}` returns a JWT for Postman or Swagger (`/swagger-ui.html`).
- **Postman:** one collection and environment per service in `5-scenarios/<container>/postman/` (`AircraftManagement`, `Airports`, `FlightRoutes`, `Maintenance`). Run them in the Postman app (Collection Runner) or with `npx newman run <collection>.json -e <environment>.json`; each collection's description lists the services and profiles it needs. FlightRoutes folder 9 measures eventual consistency across the replicas; folders 6 and 10 need replicas stopped by hand first.
- **Full document:** `Documentation.md` contains all of this documentation in one file (for PDF export). Regenerate it after any change with `powershell -ExecutionPolicy Bypass -File docs\tools\build-full-doc.ps1` or `bash docs/tools/build-full-doc.sh` (from the repository root).

**Troubleshooting (messaging).**

| Symptom | Cause / fix |
|---|---|
| `start-all` says "RabbitMQ credentials are not set" | `infra/.env` is missing: copy `infra/.env.example` |
| `ACCESS_REFUSED` in a replica's log | The user/password in `infra/.env` differ from the ones the broker volume was created with. Use the original ones, or erase the volume (`... down -v`) |
| `/actuator/health/readiness` shows `rabbit: DOWN` | The broker is not running or not reachable; the replica stays live, keeps serving HTTP (reads from its read models, writes without propagation) and reconnects by itself when the broker comes back |
| A replica does not show a route created on another one | Its event has not arrived yet (look at its queue), was lost (the producer's log says "could not be published"), or the replica's database was erased after the event ([Containers §3.6](#sec-3-6-known-limitations-of-messaging)) |
| Messages pile up in a queue | That replica is down, or its listener keeps failing (see its log) |
| Messages in a `.dlq` | The handler threw on every attempt. Read the message in the UI (queue → *Get messages*), fix the cause, then purge the DLQ or publish the message again |
| Old data after "starting from scratch" | The file databases are in `code/data/` and the queues are durable. Delete `code/data/` **and** purge the `*.flightroutes` queues (or `... down -v`) to really start from the demo data |


<a id="sec-folder-layout-and-conventions"></a>

#### Folder layout and conventions

```text
docs/
├── README.md                     this index
├── Documentation.md              generated: all the documentation in one file (docs/tools/)
├── 1-context/                    L1 — Context.md + puml/ + svg/
├── 2-containers/                 L2 — Containers.md, Ports.md, Integration-Contracts.md + puml/ + svg/
├── 3-components/<container>/     L3 — <Container>-Components.md + puml/ + svg/
├── 4-code/<container>/           L4 — <Container>-Code.md + puml/ + svg/
├── 5-scenarios/<container>/      +1 — <Container>-Scenarios.md + puml/ + svg/ + postman/
├── tools/                        build-full-doc.ps1 / .sh (generate Documentation.md)
└── _template/                    templates for L3, L4 and +1
```

- **Notation.** L1–L3 use the [C4-PlantUML](https://github.com/plantuml-stdlib/C4-PlantUML) library (`!include <C4/C4_Context>`, `<C4/C4_Container>`, `<C4/C4_Component>`, `<C4/C4_Deployment>`), so persons, systems, containers and components look the same in every diagram. L4 and +1 use UML (class and sequence diagrams).
- **Diagrams as code.** PlantUML sources in `puml/`, rendered SVGs in `svg/`, both committed. To render (from the folder of the level): `java -jar plantuml.jar -tsvg -o ../svg puml/*.puml`. Sequence diagrams and the L4 class/domain diagrams (`!pragma layout smetana`) need no Graphviz. The C4 diagrams (L1–L3 and deployment) are laid out with Graphviz `dot`: the PlantUML jar bundles it on Windows (`java -jar plantuml.jar -testdot` shows the version in use); on Linux/macOS install Graphviz. The VS Code *PlantUML* extension previews them.
- **Keep diagrams in sync with the code.** L3 components and L4 classes use the real class/package names and link to the source files; update them in the same commit as the code.
- **Language:** English for documentation, consistent naming across levels.

<a id="src-1-context-context"></a>

*Source: docs/1-context/Context.md*


<a id="sec-c4-level-1-system-context"></a>

## C4 Level 1 — System Context

> *"How does this system fit into the world?"* — the big picture, for every audience. Only people and software systems; no technology.

![C4-L1-SystemContext](1-context/svg/C4-L1-SystemContext.svg)


<a id="sec-the-system"></a>

#### The system

**AISafe Flight Management System** supports the daily operation of an airline: its fleet, the airports it operates in, the routes it flies, the flights it schedules and the maintenance of its aircraft.

It was originally a monolith (PSOFT). In SIDIS it is redesigned as a distributed system that keeps working when parts of it fail; how it is split is shown in [Level 2](#src-2-containers-containers). Every person still uses AISafe through its **REST API** (JSON over HTTPS); since Assignment 2 the parts of AISafe also exchange **events** through a message broker (RabbitMQ) and each replica keeps its own database, but that is internal to the system and appears only from Level 2 on.


<a id="sec-people-users"></a>

#### People (users)

| Person | What they do with AISafe |
|---|---|
| **Administrator** | Would manage users and their roles. The role exists, but user management is not part of Assignments 1 and 2: no AISafe function uses it yet. |
| **Backoffice Operator** | Registers and updates airports (including their status and certified aircraft models) and aircraft models; updates and deactivates routes; consults statistics such as the busiest airports and the most utilised aircraft models. |
| **Air Traffic Control Coordinator (ATCC)** | Registers aircraft and changes their status; looks up and searches airports; defines flight routes, assigns aircraft to routes at a date/time, and queries the route network (popular routes, network distance, alternative itineraries, routes compatible with an aircraft, operational hours); follows maintenance hours and costs of the fleet and checks which aircraft are due for maintenance. |
| **Maintenance Technician / Supervisor** | Defines maintenance templates, records and completes the maintenance of the aircraft (taking them out of service while it lasts), and follows ongoing maintenance and turnaround times. |

Every person authenticates and is given a **role**; each role can only use the functions meant for it.


<a id="sec-external-systems"></a>

#### External systems

AISafe does not depend on external software systems in these assignments (the message broker is part of AISafe: a container of Level 2). Users are identified with tokens issued for the AISafe roles (in development, by a test endpoint; a real identity provider is future work).


<a id="sec-main-relationships"></a>

#### Main relationships

| From | To | Purpose |
|---|---|---|
| Backoffice Operator | AISafe | Register airports and aircraft models, manage routes, read statistics |
| ATCC | AISafe | Register aircraft, create routes, schedule flights, query airports and the network |
| Maintenance Technician / Supervisor | AISafe | Record maintenance, check aircraft status |


<a id="sec-quality-goals-from-the-assignment"></a>

#### Quality goals (from the assignment)

| Goal | Meaning for AISafe |
|---|---|
| **Availability and fault tolerance** | The system keeps answering when a server or part of the network fails. |
| **Scalability** | More servers can be added to share the load. |
| **Security** | Fleet, route and maintenance data is operationally sensitive: only authorised people see it, it travels encrypted, and every access is recorded. |

<a id="src-2-containers-containers"></a>

*Source: docs/2-containers/Containers.md*


<a id="sec-c4-level-2-containers"></a>

## C4 Level 2 — Containers

> The separately deployable units that make up AISafe, the technology of each one and how they communicate. Zoom of the single box of [Level 1](#src-1-context-context).

![C4-L2-Containers](2-containers/svg/C4-L2-Containers.svg)


<a id="sec-1-containers"></a>

#### 1. Containers

The monolith was decomposed by **bounded context** (domain-driven segregation). Each service is a separate Spring Boot application, runs as **three replicas** (at least two are required), and each replica owns **its own database** (*database per service instance*). Data of another service is only reachable through that service's REST API or its events. Since Assignment 2 a **RabbitMQ** broker carries the events between services and between the replicas of a service.

| Container | Technology | Replicas (port) | Data (one database per replica) | Responsibility (bounded context) | Details |
|---|---|---|---|---|---|
| **Aircraft Management Service** | Java 21, Spring Boot 4 | 8081 / 8181 / 8281 | H2 file `code/data/aircraftManagementdb-N` (write model + read models) | *Fleet*: aircraft models, aircraft, operational status (WP#1) | [L3](#src-3-components-aircraftmanagement-aircraftmanagement-component) |
| **Maintenance Service** | Java 21, Spring Boot 4, Spring AMQP | 8082 / 8182 / 8282 | H2 **file** `code/data/maintenancedb-N`: write model + CQRS read models | *Maintenance*: templates, records, reports and due-maintenance alerts (WP#4) | [L3](#src-3-components-maintenance-maintenance-components) |
| **Airports Service** | Java 21, Spring Boot 4 | 8083 / 8183 / 8283 | H2 `airportsdb-N` (file, one per instance) | *Airport infrastructure*: airports, runways, certification (WP#2) | [L3](#src-3-components-airports-airports-components) |
| **Flight Routes Service** | Java 21, Spring Boot 4, Spring AMQP | 8084 / 8184 / 8284 | H2 **file** `code/data/flightRoutesdb-N`: write model + CQRS read models | *Flight operations*: routes, history, scheduled flights, network queries (WP#3) | [L3](#src-3-components-flightroutes-flightroutes-components) |
| **Message broker** | RabbitMQ 3 (Docker, `infra/docker-compose.rabbitmq.yml`) | 1 (AMQP 5672, UI 15672) | durable queues in the volume `aisafe_rabbitmq-data` | Topic exchange per producing service, one durable queue per consuming replica, dead-letter queues ([Integration-Contracts §9.2](#sec-9-2-exchanges-routing-keys-and-queues)) | — |
| *common* (library, not a container) | Java library | embedded in every service | — | Security, peer forwarding, resilience, audit, **messaging** (`EventPublisher`, subscriptions, retry/DLQ, idempotency) — the same distributed behaviour in every container | [L3](#src-3-components-common-common-components) |

Ports, database names and per-replica configuration: [Ports.md](#src-2-containers-ports).


<a id="sec-2-communication-between-containers"></a>

#### 2. Communication between containers

| Style | Used for | Protocol |
|---|---|---|
| **REST (synchronous)** | Every **external client** request (unchanged API), the **commands** forwarded to the replica that owns an entity, and the bridges between services that are not yet event-based | HTTP/JSON, JWT |
| **Events (asynchronous)** | State changes broadcast to every replica of the producer (CQRS read models) and to the services that keep a copy of that data | AMQP 0-9-1 (RabbitMQ), JSON envelope `IntegrationEvent` |

**Users** call every service's REST API (Swagger at `/swagger-ui.html`) with `Authorization: Bearer <JWT>`. Which role reaches which container is decided by each service's `<Service>AuthorizationRules`:

| Role | Aircraft Management | Airports | Flight Routes | Maintenance |
|---|---|---|---|---|
| Backoffice Operator | registers aircraft models (US101); US204 top models; reads aircraft and models | registers and updates airports, operational status, certifications (US106, US106a, US109, US208); US210 busiest airports | updates / deactivates routes (US112) | — |
| ATCC | registers aircraft (US102); status (US105); US203, US204, US206; reads aircraft and models | airport details, search and grouping (US107, US108, US211); certifications (US106a) | routes, route history, scheduled flights, network queries (US110–US114, US209, US212–US216) | statistics, cost report and alerts (US117, US220, US222) |
| Maintenance Technician / Supervisor | reads aircraft and models; status (US105) | — | — | templates, records, categorisation, ongoing records, turnaround report |

The `ADMIN` role exists in the token, but no endpoint requires it.

**REST calls between containers** (status of each bridge in Assignment 2: [Integration-Contracts §9.6](#sec-9-6-status-of-every-bridge)):

| From | To | Endpoints | Purpose |
|---|---|---|---|
| Flight Routes | Airports | B2: `GET /api/airports/{iata}` | Coordinates (route distance) and operational status (US110, US209, US212, US216) — Airports publishes its events; Flight Routes' consumer is switched on with `AISAFE_EXTERNAL_EVENTS=true` |
| Flight Routes | Aircraft Management | B1: `GET /api/aircrafts/{reg}`, `GET /api/aircraft-models/{model}` | Status, seating capacity and range (US212, US213) — HTTP; Aircraft Management now publishes the events, Flight Routes' consumer can be switched on (`AISAFE_EXTERNAL_EVENTS=true`) |
| Aircraft Management | Flight Routes | ~~B4b~~ **replaced by events** (`ScheduledFlightCreated` → `KNOWN_SCHEDULED_FLIGHT`) | Flight minutes per aircraft for US204 and US206. The HTTP endpoint is still provided by Flight Routes, no longer called |
| Aircraft Management | Flight Routes | ~~B6~~ **replaced by events** (`RouteCreated`/`RouteUpdated` → `KNOWN_ROUTE`) | Active routes compatible with an aircraft (US203). The HTTP endpoint is still provided by Flight Routes, no longer called |
| Airports | Flight Routes | B5 — **replaced by events** (`route.*` → `KNOWN_ROUTE`) | Route counts per airport (US210); the endpoint stays, unused |
| Maintenance | Aircraft Management | B3a: `GET /api/aircrafts/{reg}` — **replaced by events** (`AircraftRegistered`/`AircraftStatusChanged` → `KNOWN_AIRCRAFT`); HTTP only for an aircraft not received yet | Aircraft exists, its model and status (US115, US116) |
| Maintenance | Aircraft Management | B3b: `PATCH /api/aircrafts/{reg}/status` | `UNDER_MAINTENANCE` when a record starts (US115), `AVAILABLE` when the last ongoing record is completed (US119); kept synchronous (a command) |
| Maintenance | Aircraft Management | B3c: `GET /api/aircraft-models/{model}` — **replaced by events** (`AircraftModel*` → `KNOWN_AIRCRAFT_MODEL`); HTTP fallback | Applicable models of a template exist (US115 templates) |
| Maintenance | Aircraft Management | B3d: `GET /api/aircrafts?page=&size=100`, `GET /api/aircrafts/operational-hours?page=&size=100` — **replaced by events** (fleet from `KNOWN_AIRCRAFT`, hours from Flight Routes' `ScheduledFlightCreated` → `KNOWN_SCHEDULED_FLIGHT`); HTTP only to seed the fleet once and while no flight event was received | Fleet and flight hours for due-maintenance alerts (US222) |
| Replica | other replicas of the **same** service | Only **commands** for an entity they do not own (`PATCH /api/routes/{id}`, `POST`/`PATCH /api/airports/{iata}/...`, `PATCH /api/aircrafts/{reg}/status`, `PATCH /api/maintenance-records/{id}/...`). No GET goes to another replica (section 3.2) | One owner per entity |

**Events (AMQP):**

| Publisher → exchange | Events | Consumers |
|---|---|---|
| Flight Routes → `aisafe.flightroutes.events` | `RouteCreated`, `RouteUpdated`, `ScheduledFlightCreated` | every Flight Routes replica (queue `<instanceId>.flightroutes`): read models `REPLICATED_ROUTE`, `REPLICATED_SCHEDULED_FLIGHT`. Airports (queue `<instanceId>.flightroutes`, `route.*` → `KNOWN_ROUTE`, replaces B5). Every Aircraft Management replica (queue `<instanceId>.flightroutes`, `route.*` + `scheduled-flight.*` → `KNOWN_ROUTE`, `KNOWN_SCHEDULED_FLIGHT`, replace B4b and B6). Every Maintenance replica (queue `<instanceId>.flightroutes`, `scheduled-flight.*` → `KNOWN_SCHEDULED_FLIGHT`, flight hours of US222) |
| Aircraft Management → `aisafe.aircraftmanagement.events` | `AircraftRegistered`, `AircraftStatusChanged`, `AircraftModelCreated`, `AircraftModelUpdated` (+ internal `AircraftSyncRequested`) | every Aircraft Management replica (queue `<instanceId>.aircraftmanagement`): `REPLICATED_AIRCRAFT`, `REPLICATED_AIRCRAFT_MODEL`; Flight Routes (`KNOWN_AIRCRAFT*`, switch on with `AISAFE_EXTERNAL_EVENTS=true`); every Maintenance replica (queue `<instanceId>.aircraftmanagement`: `KNOWN_AIRCRAFT`, `KNOWN_AIRCRAFT_MODEL`, replace B3a, B3c and the fleet of B3d) |
| Airports → `aisafe.airports.events` | `AirportCreated`, `AirportUpdated`, `AirportStatusChanged` (+ internal `AirportSyncRequested`) | every Airports replica (queue `<instanceId>.airports`): read model `REPLICATED_AIRPORT`; Flight Routes (`KNOWN_AIRPORT`, switch on with `AISAFE_EXTERNAL_EVENTS=true`) |
| Maintenance → `aisafe.maintenance.events` | `MaintenanceTemplateCreated`, `MaintenanceRecordCreated`, `MaintenanceRecordCategorized`, `MaintenanceRecordCompleted` (+ internal `MaintenanceSyncRequested`) | every Maintenance replica (queue `<instanceId>.maintenance`): read models `REPLICATED_MAINTENANCE_TEMPLATE`, `REPLICATED_MAINTENANCE_RECORD`. No other service needs them today |

The B4b, B5 and B6 endpoints are **service-only** (section 3.7): a user calling them directly gets `401`, even with a valid JWT. Flight Routes also provides `GET /api/scheduled-flights/operational-hours` (B4a), but no other service calls it. Maintenance calls Aircraft Management over HTTP only for B3b (a command) and as a fallback; the aircraft status in Aircraft Management is the single source of truth for availability.

Exact schemas, status codes, roles and replica behaviour: [Integration-Contracts.md](#src-2-containers-integration-contracts) (REST in sections 2–8; events in [section 9](#sec-9-assignment-2-event-contracts): envelope, exchanges and queues, event catalogue, how to publish and consume). Messaging reliability and limitations: sections 3.4–3.6 below.

**Context mapping (DDD):** a caller is a *customer* of the called service (*supplier*); each caller translates the remote DTOs or event payloads into its own model in an **anti-corruption layer** (`clients` package, `events/external`). Aggregates of other services are referenced only **by identity** (IATA code, registration number). Event payloads are a **published language** owned by the producer. The `common` library is a technical *shared kernel* without domain classes.

**HTTP headers used between containers**

| Header | Direction | Meaning |
|---|---|---|
| `Authorization: Bearer <JWT>` | request | End user; forwarded unchanged to peers and remote services |
| `X-Correlation-Id` | request/response | Request id, propagated to every replica/service, written in every log line and copied into the events the request causes |
| `X-Peer-Hops` | request | Present only in replica-to-replica calls; the receiver does not forward again |
| `X-Service-Key` | request | Shared secret that authenticates the calling service. Sent automatically by `common` on every inter-service and peer call; **required** on peer calls and on the service-only Flight Routes endpoints |
| `X-Caller-Instance` | request | Calling replica/service (audit) |
| `X-Partial-Response`, `X-Unavailable-Peers` | response | Assignment 1: a peer did not answer an aggregated GET. Since Assignment 2 every GET reads local read models, so it is only used by Maintenance US222 when a copy of another service's data is not available yet and that service is down |


<a id="sec-3-distribution-design-decisions"></a>

#### 3. Distribution design decisions


<a id="sec-3-1-instance-replication-and-data-partitioning"></a>

##### 3.1 Instance replication and data partitioning

- **Cloning:** the same JAR runs three times with the Spring profiles `instance1`, `instance2`, `instance3` (port, instance id, database, peer list in `application-instanceN.properties`). The scripts start 1–3 replicas per service (`start-all`, `start-replicas`, `run-instance`).
- **Database per replica:** no shared database. A record's **write model** is stored in the replica that received the write (partitioning by write location). Every service uses a **file** database per replica (`code/data/flightRoutesdb-N`, `code/data/aircraftManagementdb-N`, `code/data/maintenancedb-N`, Airports' `airportsdb-N`), so data and read models survive a restart.
- **Single owner per record:** a write to an existing record is executed by the replica that stores it; other replicas forward the command to it (unicast). Each record has exactly one writer, so there are no write conflicts between replicas, and its events come from one producer, in order.
- **Peer discovery:** static peer list per replica (`aisafe.peers.urls`), full mesh, excluding the replica itself.


<a id="sec-3-2-queries-cqrs-read-models-every-service-and-peer-aggregat"></a>

##### 3.2 Queries: CQRS read models (every service) and peer aggregation (Assignment 1)

**Flight Routes (Assignment 2, CQRS).** The service is split into a **command side** (`command` package: create/update routes, schedule flights, on the owner's write model) and a **query side** (`query` package). Every change is published as a state-carrying event; **every replica projects every event** into its own read models (`REPLICATED_ROUTE` with history, `REPLICATED_SCHEDULED_FLIGHT`). All GET endpoints — including the ones other services call (B4a, B4b, B5, B6) — read only those local tables: no peer call, no aggregation, no `X-Partial-Response`. The owner applies its own event inside the write transaction, so it reads its writes at once; the event delivered back to it is skipped as a duplicate. Flow and tables: [Flight Routes L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica-2).

**Airports (Assignment 2, CQRS).** Same design: the `command` package changes the owner's write model (`AIRPORT`) and publishes `AirportCreated` / `AirportUpdated` / `AirportStatusChanged` after the commit; every replica projects them into `REPLICATED_AIRPORT`, and the route events of Flight Routes into `KNOWN_ROUTE` (US210). All GETs read these local tables. A starting replica republishes its airports and asks the others to do the same (`AirportSyncRequested`), so a late or new replica fills its read model. Details: [Airports L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica).

**Aircraft Management (Assignment 2, CQRS).** Same design as Flight Routes: `command` package (US101, US102, US105/B3b, US201 on the owner's write model) and `query` package (every GET, including B1 and B3, on `REPLICATED_AIRCRAFT`, `REPLICATED_AIRCRAFT_MODEL`). It also consumes Flight Routes' events into `KNOWN_ROUTE` / `KNOWN_SCHEDULED_FLIGHT`, so US203, US204 and US206 no longer call Flight Routes. Like Airports, a starting replica republishes the aircraft and models it owns and asks the others to do the same (`AircraftSyncRequested`). Flow: [Aircraft Management L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica-and-on-f).

**Maintenance (Assignment 2, CQRS).** Same design: the `command` package changes the owner's write model (`MAINTENANCE_TEMPLATE`, `MAINTENANCE_RECORD`), calls B3b when a record starts or ends, and publishes `MaintenanceTemplateCreated` / `MaintenanceRecordCreated` / `…Categorized` / `…Completed` after the commit; every replica projects them into `REPLICATED_MAINTENANCE_TEMPLATE` and `REPLICATED_MAINTENANCE_RECORD`. It also keeps `KNOWN_AIRCRAFT`, `KNOWN_AIRCRAFT_MODEL` (Aircraft Management events) and `KNOWN_SCHEDULED_FLIGHT` (Flight Routes events). All GETs — templates, records, US116–US221 and the US222 alerts — read these local tables; a starting replica republishes what it owns and asks the others to do the same (`MaintenanceSyncRequested`). Details: [Maintenance L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica-3).

**Assignment 1 approach (replaced in every service).** A replica that did not hold all the data forwarded the GET to its peers and aggregated the answers (`PeerClient` of `common`):

| Kind of GET | Strategy |
|---|---|
| One resource by id | Local lookup; if missing, **parallel** GET to all peers; the first `200` wins; `404` means "not mine"; nobody has it → `404` |
| Collections | Local query + the **same GET** to all peers in parallel; merge **by id** (local copy wins); paginate **after** merging |
| Statistics / counts | Each replica computes over its own data; results are **summed** (each record lives in exactly one replica) |

Peer calls carried `X-Peer-Hops: 1`; a peer request is never forwarded again, and `X-Peer-Hops > 1` is rejected. These rules still apply to the **commands** forwarded to the owner replica.


<a id="sec-3-3-consistency-model-cap"></a>

##### 3.3 Consistency model (CAP)

AISafe favours **Availability and Partition tolerance (AP)** with **eventual consistency**.

**Assignment 2 model (every service):**

| Aspect | Decision |
|---|---|
| Writes | **Owner-based**: one replica owns each entity (the one that created it) and executes every command for it, in a local ACID transaction with optimistic locking (`@Version`: overlapping updates → one success and one `409`). Commands that reach another replica are forwarded to the owner. |
| Reads | **CQRS read models updated by events**, local to each replica. Strongly consistent on the owner (same transaction, read-your-writes); **eventually consistent** elsewhere: a few milliseconds behind normally, longer while a replica is down (its durable queue keeps the events). |
| Between services | A consumer keeps a copy of the data it needs, fed by the producer's events (e.g. Flight Routes' `KNOWN_AIRCRAFT`). Where acting on a stale copy is not acceptable, the owner of the data re-validates or a compensation undoes the action ([Integration-Contracts §9.7](#sec-9-7-consistency-of-the-event-based-bridges)). |
| Convergence | Every replica reaches the same read model once it has processed the same events: duplicates are ignored (eventId), reordering cannot happen for one entity (single producer, `version` as a safety net), late events wait in durable queues. Lost events (no outbox) and late subscribers are the known exceptions (section 3.6). |
| Uniqueness | Checked on the local read model (e.g. one route per origin/destination, one flight per aircraft and time slot). Inside the consistency window two replicas can accept a duplicate — the accepted price of AP. |
| Stale clients | The version is not part of any update request (no `ETag`/`If-Match`), so sequential updates from stale data are last-writer-wins ([Integration-Contracts §8](#sec-8-known-limitations)). |

**Alternatives considered:**

| Alternative | Why not (or not yet) |
|---|---|
| **HTTP forwarding and aggregation on every GET** (Assignment 1) | Always fresh, but a read needs every peer: latency grows with the replicas, a peer down gives partial answers (`X-Partial-Response`) and an entity of a stopped replica is invisible (`404`). With read models a single replica answers everything, even with all its peers down. |
| **One shared database, or a single writer for everything / quorum / consensus** | Strong consistency, but it blocks writes during a partition (CP) and contradicts *database per instance*. |
| **Fanout exchange** | Also broadcasts to every replica, but cannot filter by event type; topic gives broadcast **plus** per-consumer filtering with one exchange per service (section 3.5). |
| **Competing consumers** (one queue shared by the replicas of a service) | Each event would reach only one replica, but every replica needs every event to build its own read model. Used per *instance* queues instead. |
| **Transactional outbox** | Would make publishing reliable (no event lost when the broker is down at commit time). Not implemented yet; the gap and the design are in section 3.6. |


<a id="sec-3-4-fault-tolerance"></a>

##### 3.4 Fault tolerance

| Mechanism | Configuration (`aisafe.*`) |
|---|---|
| **Timeouts** on every remote call | `http.connect-timeout=1s`, `http.read-timeout=3s`, `http.aggregation-timeout=5s` |
| **Retry with exponential backoff** (only I/O errors, timeouts, 5xx; never 4xx) | `http.max-retries=2`, `http.initial-backoff=100ms` |
| **Circuit breaker** per target (CLOSED → OPEN after N failures → HALF_OPEN after the open time) | `circuit-breaker.failure-threshold=3`, `circuit-breaker.open-duration=10s` |
| **Load balancing + failover** to other services (round-robin over all their replicas) | `services.<service>.urls` |
| **Graceful degradation** — partial responses instead of errors (Assignment 1 aggregated GETs; Maintenance US222 when an external copy is missing) | `X-Partial-Response` |
| **Health checks** — liveness (JVM serves HTTP), readiness (includes RabbitMQ), full health (peers and circuits) | `/actuator/health/liveness`, `/actuator/health/readiness`, `/actuator/health` |
| `503 Service Unavailable` only when **no** replica of a remote service (or the owner of an entity) answers | — |

**Messaging reliability.** Configured once in `common` (`EventMessagingAutoConfiguration`, `ConsumerRetry`, `EventSubscription`) and identical in every service; names and the publish/consume guide are in [Integration-Contracts §9](#sec-9-assignment-2-event-contracts).

| Rule | How |
|---|---|
| Messages survive a **broker** restart | Durable exchanges and queues; messages sent as persistent; broker data in the Docker volume `aisafe_rabbitmq-data` |
| Messages survive a **consumer** restart | One durable, non-exclusive, non-auto-delete queue per instance: events wait there while the replica is down and are applied when it comes back |
| The producer knows the broker got the event | `publisher-confirm-type=simple`: `EventPublisher` waits for the broker's confirm (`aisafe.messaging.confirm-timeout`, 5 s) and throws `AmqpException` otherwise |
| Ack only after successful processing | Acknowledge mode `AUTO`: ack when the listener method returns (the projection has committed), reject when it throws |
| Bounded retries | `aisafe.messaging.max-attempts` (3 in total) with exponential back-off (`initial-interval` 500 ms × `multiplier` 2, up to `max-interval` 5 s), inside the consumer |
| Failed messages are kept, not lost | After the last attempt the message is rejected **without requeue**; the queue's dead-letter settings send it to `aisafe.dlx`, then to `<queue>.dlq` (never lost, never retried forever). Inspect it in the management UI (queue → *Get messages*) |
| Duplicates are harmless | Delivery is **at least once**: `IdempotentEventHandler` + `ProcessedEventStore` (JPA, same transaction as the change) skip an `eventId` already processed. Handlers also upsert |
| Order per entity | One consumer per queue (`concurrentConsumers = 1`), and only the owner replica publishes an entity's events, so the events of one entity arrive in order. `version` in the payload ignores stale events (safety net for replays) |

**Broker down: what happens.**

| | Behaviour |
|---|---|
| Writes (POST/PATCH) | **Succeed.** The change is committed on the owner and visible there at once (its read model is updated in the same transaction). Publishing after the commit fails: the event is **lost** for the other replicas (logged as `... was committed but could not be published (event lost ...)`, see section 3.6) |
| Reads (GET) | **Keep working** on every replica, from its local read model (possibly stale). No peer and no broker is needed |
| Health | `/actuator/health/liveness` stays `UP` (the JVM serves HTTP; `start-all` waits for this). `/actuator/health/readiness` and `/actuator/health` show `rabbit: DOWN` (`503`) |
| Recovery | The listener containers reconnect by themselves when the broker is back; queued events are then delivered. Lost events are not re-sent (section 3.6) |


<a id="sec-3-5-messaging-design-decision-topic-exchange-not-fanout"></a>

##### 3.5 Messaging design decision: topic exchange (not fanout)

| | Fanout exchange | Topic exchange (chosen) |
|---|---|---|
| Routing | Copies **every** message to **every** bound queue; the routing key is ignored | Copies a message to the queues whose binding **pattern** matches its routing key (`route.*`, `scheduled-flight.created`, `#`) |
| Broadcast to all replicas | Yes | Yes. Each replica has its own queue, and `#` (or `route.*`) matches everything |
| A consumer that wants only some events | Receives everything and discards in code, or the producer needs one exchange **per event type** | Binds only the keys it needs, e.g. Airports binds `route.*` and never receives `scheduled-flight.*` |
| Adding a new event type | New exchange (if split per type) or extra traffic to every consumer | New routing key on the same exchange; existing consumers are not affected |
| Cost | Slightly cheaper matching | Negligible at our volume |

**Why topic:** we need broadcast (every replica must get every event, so it can update its own database), and a fanout exchange gives that. But each service publishes several event types and each consumer needs a different subset. A topic exchange gives the same broadcast **plus** filtering in the broker, with **one exchange per service** and readable routing keys (`<aggregate>.<action>`). A direct exchange would filter only by exact key, with no wildcards (`route.*`).


<a id="sec-3-6-known-limitations-of-messaging"></a>

##### 3.6 Known limitations of messaging

| Limitation | Effect | Mitigation today | Alternative (future work) |
|---|---|---|---|
| **No transactional outbox** | Events are published *after* the commit. If the broker is unreachable at that moment (or the JVM dies between commit and publish), the change is saved but the event is lost. The owner shows it; the other replicas do not, until a later event of the same entity carries the full state again. | Logged as an error; state-carrying events mean the **next** update repairs the read models; the owner is always correct. | **Transactional outbox**: write the event to an `OUTBOX` table in the same transaction as the change; a relay publishes pending rows and marks them sent (retrying while the broker is down). Gives at-least-once publishing; consumers are already idempotent. Alternatively, change data capture (e.g. Debezium) on that table. |
| **New replicas (or new subscribers) miss past events** | A queue only receives events published after it was declared. A brand-new replica (empty database) or a service that subscribes later starts with an **empty** read model. | Demo data is re-published by the replica that inserts it. With file databases (`code/data/`) a restarted replica keeps its read models and its queue keeps the events it missed while down. **Airports and Aircraft Management** republish the state they own on every start and ask the other replicas to do the same (`AirportSyncRequested` / `AircraftSyncRequested`), which also repairs events lost by the missing outbox. | **Snapshot / replay**: a bootstrap endpoint or command that re-publishes the current state of every entity owned by each replica (a `...Snapshot` event per entity, or a dedicated replay exchange), or an event store kept by the producer. |
| **Eventual consistency window** | Between a commit on the owner and the arrival of its event, another replica answers with the old state (no read-your-writes across replicas). Typically milliseconds; longer while a consumer is down or busy retrying. Checks done on a replica's read model (route uniqueness, flight overlap) can miss a write made on another replica inside that window. | Clients that need their own write read it from the replica that executed it; the window is measured in folder 9 of the Flight Routes Postman collection. | Route the check to a single owner (e.g. partition uniqueness by origin airport), or a unique constraint in a shared store, at the cost of availability. |
| **Stale queues** | Durable queues keep events for replicas that are not running, including queues of **old instance ids** (e.g. after renaming instances, or the random ids of the broker test, which deletes its own queues). Stale queues grow forever. | — | In development: purge or delete the queues in the management UI (Queues → queue → *Purge* / *Delete*) when a replica id is no longer used, after erasing `code/data/` (so a fresh database does not get half the history), or erase everything with `docker compose ... down -v`. Never purge the queue of a replica that is only temporarily down: that is how it catches up. Inspect, fix and then purge (or re-publish) `.dlq` queues. |


<a id="sec-3-7-security"></a>

##### 3.7 Security

| Concern | Implementation |
|---|---|
| **Access control (RBAC)** | Stateless JWT validated by every replica (shared `jwt.secret`), roles in the token, per-endpoint rules in each service (`<Service>AuthorizationRules`). Unauthenticated → `401`, wrong role → `403`. |
| **Inter-service authentication** | Shared secret `X-Service-Key` (`aisafe.security.service-key`, env `AISAFE_SERVICE_KEY`), compared in constant time, **sent automatically on every inter-service and peer call** by the `common` `RestClient`. It is **required** (otherwise `401`) on replica-to-replica calls (`X-Peer-Hops`) and on the **service-only** endpoints a provider lists in `aisafe.security.service-only-paths` — in Flight Routes: `count-by-airport` (B5), `compatible` (B6), `minutes-by-aircraft` (B4b), `operational-hours` (B4a) and `usage-by-route`. A wrong key is always rejected. The user's JWT and role are still checked. |
| **Broker credentials** | No default account: user and password come from `infra/.env` (git-ignored, template `infra/.env.example`), loaded by the scripts into `RABBITMQ_USER`/`RABBITMQ_PASSWORD`. |
| **Encryption in transit** | Profile `tls`: HTTPS (TLS 1.3/1.2) on every replica and on every outgoing call (`aisafe.scheme=https`, truststore `aisafe.tls.trust-store`). The development certificate (CN/SAN `localhost`) is **not in git**: `code/scripts/generate-dev-certs.*` creates it in `code/common/src/main/resources/tls/`, and the jars must be rebuilt afterwards. AMQP runs in plain text on `localhost` (development only). |
| **Audit logging** | Logger `AUDIT`: one line per request with user, roles, method, path, status, source (`client:<ip>`, `peer:<replica>`, `service:<name>`), duration and correlation id; one log file per replica (`code/logs/<service>-N.log`). Published and applied events are logged with their eventId. |
| **Development token** | `POST /auth/dev-token` only while there is no login service; **enabled by default**, disabled with `AISAFE_DEV_TOKEN=false`. `jwt.secret` and the service key also have development defaults in `application.properties` and must be overridden (`JWT_SECRET`, `AISAFE_SERVICE_KEY`) outside development. |
| **Per-service rules** | Each `<Service>AuthorizationRules` lists only its own endpoints and must not call `anyRequest()`: `common` adds `anyRequest().authenticated()` and stops the service at start-up with a message naming the class if a rule calls it. |


<a id="sec-4-deployment"></a>

#### 4. Deployment

![C4-L2-Deployment](2-containers/svg/C4-L2-Deployment.svg)

Local deployment: RabbitMQ runs in Docker; every replica is a JVM on the developer machine (12 JVMs with 3 replicas of each service), started from `code/` with:

```bash
./scripts/start-all.sh [replicas 1-3] [profiles] [jvm-options]                 # broker + all 4 services; defaults: 3, none, -Xmx320m
.\scripts\start-all.ps1 [-Replicas 1-3] [-Profiles demo,tls] [-Memory "-Xmx320m"]   # Windows
./scripts/stop-all.sh [--broker]  .\scripts\stop-all.ps1 [-Broker]             # stops everything start-all started
./scripts/start-replicas.sh <service> [profiles] [replicas]                    # N replicas of one service
.\scripts\start-replicas.ps1 -Service <service> [-Profiles demo] [-Replicas 2]
./scripts/run-instance.sh <service> <1|2|3> [profiles]                          # a single replica
```

`start-all` checks RabbitMQ (and starts it with `docker compose` if needed), builds the jars once if they are missing (or older than the TLS certificate), starts every replica through `run-instance`, writes `code/logs/<service>-<n>.out` and `.pid` (git-ignored), waits for `/actuator/health/liveness` and prints a table of URLs and liveness. Every script loads `infra/.env`. `stop-all` stops every replica listed in `code/logs/*.pid`, including the JVM under each wrapper. Flight Routes' databases are in `code/data/` (git-ignored; delete it to start from the demo data). On a machine with little memory, use 1 or 2 replicas per service.

The diagram details Flight Routes; the other services are deployed the same way (one JVM and one H2 database per replica, each replica with its own queue on the broker once it consumes events). Ports and per-replica configuration: [Ports.md](#src-2-containers-ports).

<a id="src-2-containers-ports"></a>

*Source: docs/2-containers/Ports.md*


<a id="sec-port-allocation-c4-level-2-deployment-configuration"></a>

### Port Allocation (C4 Level 2 — deployment configuration)

The last digit identifies the service, the hundreds digit identifies the replica.

| Service | Module | WP | Replica 1 (`instance1`) | Replica 2 (`instance2`) | Replica 3 (`instance3`) | H2 database (one per replica) |
|---|---|---|---|---|---|---|
| Aircraft Management | `aircraftmanagement` | WP#1 | 8081 | 8181 | 8281 | `aircraftManagementdb-N` |
| Maintenance | `maintenance` | WP#4 | 8082 | 8182 | 8282 | `maintenancedb-N` (file `code/data/`) |
| Airports | `airports` | WP#2 | 8083 | 8183 | 8283 | `airportsdb-N` |
| Flight Routes | `flightroutes` | WP#3 | 8084 | 8184 | 8284 | `flightRoutesdb-N`, **file** `code/data/flightRoutesdb-N.mv.db` |
| RabbitMQ (broker, Docker) | `infra/` | — | AMQP 5672, management UI 15672 | — | — | volume `aisafe_rabbitmq-data`; one queue per consuming replica (`<instanceId>.<sourceService>`) |


<a id="sec-configuration"></a>

#### Configuration

Each module has, in `src/main/resources/`:

| File | Content |
|---|---|
| `application.properties` | Shared configuration; defaults = replica 1 |
| `application-instance1/2/3.properties` | `server.port`, `aisafe.instance-id`, `spring.datasource.url` and `aisafe.peers.urls` (the **other** two replicas) of each replica |
| `application-tls.properties` | HTTPS (`aisafe.scheme=https`, server keystore, client truststore) |
| `application-demo.properties` | Optional demo data, different in each replica (`airports`, `flightroutes`, `maintenance`). Aircraft Management has no `demo` profile: it always loads its demo models and aircraft (`aisafe.bootstrap.enabled=true`); Maintenance always loads its reference templates |

```properties
# application-instance2.properties of airports
server.port=8183
aisafe.instance-id=airports-2
spring.datasource.url=jdbc:h2:mem:airportsdb-2;DB_CLOSE_DELAY=-1
aisafe.peers.urls=${aisafe.scheme}://localhost:8083,${aisafe.scheme}://localhost:8283
```

Calls to **other** services list all their replicas (round-robin + failover):

```properties
services.airports.urls=${aisafe.scheme}://localhost:8083,${aisafe.scheme}://localhost:8183,${aisafe.scheme}://localhost:8283
```

Flight Routes uses `spring.datasource.url=jdbc:h2:file:./data/flightRoutesdb-N` (relative to the working directory, `code/` when started by the scripts; tests use an in-memory database). The broker address and credentials come from `infra/.env` (`RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD`).

Start a replica with `--spring.profiles.active=instanceN` (or `scripts/run-instance.*`); start everything with `scripts/start-all.*` and stop it with `scripts/stop-all.*` ([Containers §4](#sec-4-deployment)). Without a profile a service starts as replica 1.
Spring Boot defaults to port 8080: without these properties only the first service to start would boot (`Port 8080 was already in use`).

<a id="src-2-containers-integration-contracts"></a>

*Source: docs/2-containers/Integration-Contracts.md*


<a id="sec-integration-contracts-l2"></a>

### Integration Contracts (L2)

This is the reference for the REST calls **between** AISafe services. If you implement a service that another service calls, implement exactly what is written here. If you call another service, expect exactly this.

Every statement about existing code was taken from the code and has a **Source** line. All bridges are implemented on both sides, except B4a, which has no consumer. The decisions are closed (section 7); what the code does not do is listed in **Known limitations** (section 8).

**Assignment 2.** The REST contracts below are unchanged for external clients and still in force between services. What changed, and the asynchronous **event contracts** (envelope, exchanges, routing keys and queues, the event catalogue, how to publish and consume, and the Assignment 2 status of every bridge) are in [section 9](#sec-9-assignment-2-event-contracts). Reliability, consistency and the known limitations of messaging are in [Containers §3.3–3.6](#sec-3-3-consistency-model-cap).

> FR = `code/flightroutes/src/main/java/isep/psoft/aisafe` · COMMON = `code/common/src/main/java/isep/sidis/common`

---


<a id="sec-1-purpose-and-status-legend"></a>

#### 1. Purpose and status legend

| Status | Meaning |
|---|---|
| `IMPLEMENTED` | Provider and consumer both exist in code. |
| `IMPLEMENTED (provider only)` | The provider endpoint exists in code; no other service calls it. |
| `CONSUMER-ONLY` | The consumer exists in code; the **provider must implement exactly this contract**. |
| `PROPOSED` | Agreed design; nothing implemented on either side. |

Assignment 2 status of a bridge (section 9):

| Status | Meaning |
|---|---|
| `EVENT-BASED` | The consumer no longer calls the provider: it reads a local read model fed by the provider's events. |
| `HTTP (waiting for <service> events)` | Still a synchronous call; the consumer side of the event-based version is ready, the provider does not publish the events yet. |
| `HTTP (provider uses read model)` | Still a synchronous call, but the provider answers from its own CQRS read model (no peer aggregation, never partial). |
| `HTTP (kept)` | Deliberately kept synchronous (justification in section 9.3). |

Requirements that originate in the work order or assignment (US105, US106a, US115, US119, US204, US222) are identified as assignment requirements; bridge status indicates which consumer/provider sides are implemented.

---


<a id="sec-2-global-conventions"></a>

#### 2. Global conventions


<a id="sec-2-1-paths"></a>

##### 2.1 Paths
- Every business endpoint is under **`/api`**, declared in the controller's class-level `@RequestMapping` (there is no context-path or global prefix).
- Resource names are used **exactly as in code**: `/api/routes`, `/api/scheduled-flights`, `/api/aircrafts` (sic), `/api/aircraft-models`, `/api/airports`, `/api/maintenance-templates`, `/api/maintenance-records`, `/api/maintenance-alerts`.
- Paths that are not business endpoints (no `/api`):
  - `POST /auth/dev-token`
  - `/actuator/health`, `/actuator/health/**`, `/actuator/info`
  - `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`
  - `/h2-console/**`, `/error`
- Source: `FR/flightroutes/controllers/FlightRouteController.java`, `FR/flightroutes/controllers/ScheduledFlightController.java`, `COMMON/security/JwtSecurityAutoConfiguration.java`, `FR/flightroutes/clients/AircraftClient.java`, `FR/flightroutes/clients/AirportClient.java`


<a id="sec-2-2-json-dates-and-units"></a>

##### 2.2 JSON, dates and units
- **Field names are camelCase**, exactly as the Java DTO properties (Jackson defaults, no naming strategy configured). Some names keep upper-case acronyms: `originIATA`, `destIATA`, `routeID`.
- **Dates and times use ISO-8601:**
  - date `"2026-11-02"` (`LocalDate`)
  - time `"08:00:00"` (`LocalTime`)
  - query parameters use `@DateTimeFormat(iso = DATE | TIME)`
- **Enums travel as upper-case strings**, not as JSON enums. Values in use:
  - aircraft status: `AVAILABLE`, `IN_FLIGHT`, `UNDER_MAINTENANCE`, `INACTIVE`
  - airport status: `OPERATIONAL` (the only value Flight Routes checks)
  - route status: `ACTIVE`, `INACTIVE`
  - scheduled-flight status: `SCHEDULED` (future states: `DELAYED`, `IN_FLIGHT`, `COMPLETED`, `CANCELED`)
- **Units:**
  - distances in km (Haversine)
  - flight times in minutes
  - `maximumRange` / `minRange` are compared directly, so they use the same unit as the route distance: kilometres (Q9)
- **Unknown fields are ignored** by the Flight Routes clients (`@JsonIgnoreProperties(ignoreUnknown = true)`). Providers may add fields, including HATEOAS `_links`, but must not rename or remove the ones listed here.
- Source: `FR/flightroutes/dto/ScheduledFlightDTO.java`, `FR/flightroutes/dto/FlightRouteDTO.java`, `FR/flightroutes/controllers/ScheduledFlightController.java`, `FR/flightroutes/services/CreateScheduledFlightService.java` (aircraft status comment), `FR/flightroutes/clients/AircraftSnapshot.java`, `FR/flightroutes/clients/AirportSnapshot.java`, `FR/flightroutes/domain/RouteStatus.java`, `FR/flightroutes/domain/FlightStatus.java`, `FR/flightroutes/domain/RouteDistance.java`


<a id="sec-2-3-identifiers"></a>

##### 2.3 Identifiers

| Identifier | Format in code | Notes |
|---|---|---|
| IATA code | 3 characters (`@Size(min=3,max=3)` on `CreateRouteDTO`). Flight Routes **upper-cases** it before calling Airports | No letters-only regex exists. Providers should accept and return upper case |
| Aircraft registration (`registrationNumber`) | Validated by Aircraft Management on creation (`^[A-Z0-9]{1,2}-[A-Z0-9]{2,5}$`, upper case), e.g. `CS-TUA`. Flight Routes sends it **as received** (`@NotBlank` only); Maintenance trims and upper-cases it | Lookups are exact and case-sensitive (Q10, section 8) |
| Aircraft model (`modelName`) | Free string, e.g. `A320`. Taken from the aircraft response and used as a path variable | |
| Route ID, scheduled-flight ID | UUID string (`@GeneratedValue(strategy = UUID)`) | Generated by the replica that stores the entity, so it is globally unique across replicas |

Path variables are expanded with URI templates, so they are URL-encoded (e.g. a space in a model name).

Source: `FR/flightroutes/dto/CreateRouteDTO.java`, `FR/flightroutes/dto/CreateScheduledFlightDTO.java`, `FR/flightroutes/clients/AirportClient.java`, `FR/flightroutes/domain/FlightRoute.java`, `FR/flightroutes/domain/ScheduledFlight.java`


<a id="sec-2-4-error-body-and-status-codes"></a>

##### 2.4 Error body and status codes
Every service has a `GlobalExceptionHandler` (each skeleton already contains one), which returns:

```json
{ "error": "Aircraft not found: CS-XYZ" }
```

Exceptions to this shape:
- **Bean Validation failures** (`@Valid`) return a map from field to message, with no `error` key: `{"minRange": "Minimum range must be positive"}`.
- **401 for a missing or invalid JWT** has an **empty body** (`HttpStatusEntryPoint`). A **401 from `ServiceKeyFilter`** (missing or wrong `X-Service-Key`, section 2.8) does use `{"error": "..."}`.
- **403 (wrong role)** and **errors without a handler** (e.g. a missing required query parameter) use Spring Boot's default error body, not `{"error": ...}`.

Consumers should therefore decide on the **status code**, not on the body.

| Status | Meaning (exception → status in `GlobalExceptionHandler`) |
|---|---|
| 200 | OK |
| 201 | Created. `POST /api/scheduled-flights` also sets `Location`; `POST /api/routes` does not |
| 400 | `IllegalArgumentException`, validation failure, invalid `X-Peer-Hops` |
| 401 | No or invalid JWT; peer request without `X-Service-Key`; request to a service-only endpoint without `X-Service-Key` (section 2.8); wrong `X-Service-Key` |
| 403 | Authenticated, but the role is not allowed |
| 404 | `EntityNotFoundException` (local entity, or remote aircraft/airport not found) |
| 409 | `IllegalStateException` (business conflict) or `ObjectOptimisticLockingFailureException` (`@Version` clash; message `"The resource was updated by another user. Please refresh and try again."`) |
| 422 | `RouteRequirementsNotMetException` (Flight Routes only; not in the skeleton handlers) |
| 503 | `RemoteServiceUnavailableException`: no replica of a remote service answered. Message `"<Service> service is unavailable."` |
| 500 | Any exception without a handler, e.g. an unexpected 4xx from a remote service (see B1/B2) |

Source: `FR/exceptions/GlobalExceptionHandler.java`, `code/aircraftmanagement/src/main/java/isep/psoft/aisafe/exceptions/GlobalExceptionHandler.java` (same as Flight Routes, without the 422 handler; airports and maintenance likewise), `COMMON/security/JwtSecurityAutoConfiguration.java`, `COMMON/security/ServiceKeyFilter.java`, `COMMON/remote/RemoteServiceUnavailableException.java`


<a id="sec-2-5-headers-authentication-and-correlation-id"></a>

##### 2.5 Headers, authentication and correlation ID

| Header | Direction | Set by | Checked by |
|---|---|---|---|
| `Authorization: Bearer <JWT>` | request | End user. On every inter-service and peer call it is **copied from the incoming request** (`OutboundHeaders.capture`, added by `InterServiceHeadersInterceptor`) | `JwtAuthenticationFilter`, then the service's `AuthorizationRules` |
| `X-Service-Key` | request | `OutboundHeaders` (value of `aisafe.security.service-key`) on every inter-service and peer call | `ServiceKeyFilter`: **mandatory on peer calls** (`X-Peer-Hops` present) **and on the service-only paths** of the provider (`aisafe.security.service-only-paths`, section 2.8); if sent on any other request it must match, otherwise 401 |
| `X-Peer-Hops` | request | `PeerClient` only (replica → replica of the same service), value `1` | `ServiceKeyFilter` (must be 1..`MAX_PEER_HOPS`=1, otherwise 400); `PeerClient.isPeerRequest()` makes the receiver answer with local data only |
| `X-Correlation-Id` | request and response | `CorrelationIdFilter` (reuses the incoming id if it matches `[A-Za-z0-9._-]{1,64}`, otherwise a new UUID), echoed in the response and propagated by `OutboundHeaders` | Written to every log line (MDC) and to the audit log |
| `X-Caller-Instance` | request | `OutboundHeaders` (`aisafe.instance-id`) | Informational only |
| `X-Partial-Response: true` | response | `PeerClient.markPartial` when at least one peer did not answer | Consumers (optional) |
| `X-Unavailable-Peers: <n>` | response | Same as above | Consumers (optional) |

**Authentication between services:**
1. The caller's **JWT is propagated**, so the provider authorises the **end user's roles**, not the calling service. When you implement a provider endpoint, allow the roles of the users whose use cases trigger the call (listed in each bridge).
2. All services share `jwt.secret`. The roles go in the `roles` claim as `ROLE_<NAME>`. The roles that exist are `ADMIN`, `BACKOFFICE_OPERATOR`, `ATCC`, `MAINTENANCE_TECHNICIAN` and `MAINTENANCE_SUPERVISOR`.
3. `X-Service-Key` is **sent automatically on every inter-service and peer call** (the `common` `RestClient` adds it; service code never sets it). It is **required** on peer calls and on the endpoints a provider declares as service-only (section 2.8); on other endpoints a call without it is accepted if the JWT is valid (Q11, decided).

Source: `COMMON/http/AisafeHeaders.java`, `COMMON/http/OutboundHeaders.java`, `COMMON/http/InterServiceHeadersInterceptor.java`, `COMMON/security/ServiceKeyFilter.java`, `COMMON/observability/CorrelationIdFilter.java`, `COMMON/peers/PeerClient.java`, `COMMON/security/JwtTokenProvider.java`, `COMMON/security/JwtAuthenticationFilter.java`, `COMMON/security/DevTokenController.java`


<a id="sec-2-6-pagination"></a>

##### 2.6 Pagination
Every paginated endpoint paginates **in memory, after merging every replica's data**, with `page` (0-based) and `size`. There are three page formats (Q8):

| Service | Endpoints | Format | Limits |
|---|---|---|---|
| Flight Routes | `GET /api/scheduled-flights?aircraft=…` (US213) | HAL `PagedModel` (Spring HATEOAS): `_embedded` (key derived from the DTO class name; no `@Relation` declared), `_links`, `page {size, totalElements, totalPages, number}` | Spring defaults: size 20, maximum 2000 |
| Flight Routes | `GET /api/scheduled-flights/operational-hours` (B4a, US206) | Spring Data `Page` serialised **directly** (`spring.data.web.pageable.serialization-mode` default `direct` in Spring Boot 4.0.6): `content`, `totalElements`, `totalPages`, `size`, `number`, `numberOfElements`, `first`, `last`, `empty`, `sort`, `pageable` | Spring defaults: size 20, maximum 2000 |
| Aircraft Management | `GET /api/aircrafts` (US104), `GET /api/aircrafts/operational-hours` (US206) | `PageDTO`: `{ "content": [...], "page", "size", "totalElements", "totalPages" }` | size 1–100 (default 20), otherwise 400 |
| Maintenance | `GET /api/maintenance-records` (US218), `GET /api/maintenance-records/aircraft/{registration}` (US116), `GET /api/maintenance-records/ongoing` (US219) | `PageDTO`, same fields as Aircraft Management | size 1–100 (default 20), otherwise 400 |

Things to know:
- In Flight Routes, `sort` is **ignored** by `Pages.of`. Operational hours are always sorted by `registrationNumber`.
- Assignment 2: `GET /api/aircrafts` always returns a `PageDTO` built from the local read model (no peer requests any more). Maintenance uses separate non-paginated endpoints for peers (`GET /api/maintenance-records/search`).
- No other endpoint paginates; collections are plain JSON arrays or objects.

Source: `FR/flightroutes/controllers/ScheduledFlightController.java`, `FR/flightroutes/services/Pages.java`, `FR/flightroutes/services/CalculateOperationalHoursService.java`, `code/aircraftmanagement/.../controllers/AircraftController.java`, `AircraftStatisticsController.java`, `dto/PageDTO.java`, `code/maintenance/.../controllers/MaintenanceRecordController.java`, `dto/PageDTO.java`, `spring-boot-data-commons-4.0.6.jar` configuration metadata (default `direct`)


<a id="sec-2-7-configuration-properties"></a>

##### 2.7 Configuration properties
| Property | Purpose | Defaults (in `AisafeProperties`, repeated in each `application.properties`) |
|---|---|---|
| `services.<name>.urls` | Base URLs of **all replicas** of another service, comma-separated. Names in use: `services.aircraft.urls`, `services.airports.urls`, `services.maintenance.urls`, `services.flightroutes.urls` | — |
| `aisafe.peers.urls` | Base URLs of the **other** replicas of the same service (excluding itself). One per instance profile | — |
| `aisafe.instance-id` | Replica name in logs and audit | `unknown` → `spring.application.name:server.port` |
| `aisafe.security.service-key` | Shared inter-service secret (`AISAFE_SERVICE_KEY`) | empty |
| `aisafe.security.service-only-paths` | Paths (Ant patterns) that only other AISafe services may call: without a valid `X-Service-Key` → 401 (section 2.8). Set only by Flight Routes | empty |
| `jwt.secret` | Shared JWT signing key (`JWT_SECRET`) | — |
| `aisafe.http.connect-timeout` | Connect timeout of every inter-service call | `1s` |
| `aisafe.http.read-timeout` | Read timeout of every inter-service call | `3s` |
| `aisafe.http.max-retries` | Extra attempts after a transient failure | `2` |
| `aisafe.http.initial-backoff` | Wait before the first retry; doubles on each attempt | `100ms` |
| `aisafe.http.aggregation-timeout` | Maximum wait for all peers in an aggregation | `5s` |
| `aisafe.circuit-breaker.failure-threshold` | Consecutive failures before the circuit (per base URL) opens | `3` |
| `aisafe.circuit-breaker.open-duration` | Time OPEN before HALF_OPEN | `10s` |

**Transient failures** are timeouts, refused connections (`ResourceAccessException`), any 5xx (`HttpServerErrorException`) and an open circuit (`CircuitOpenException`). They are retried, count towards the circuit breaker and trigger failover to the next replica. **A 4xx is not transient**: the target is alive, so the 4xx counts as a success for the circuit breaker and is passed to the caller as-is, with no retry and no failover.

Source: `COMMON/config/AisafeProperties.java`, `COMMON/resilience/ResilientExecutor.java`, `COMMON/resilience/CircuitBreaker.java`, `COMMON/remote/ReplicatedServiceClient.java`, `FR/flightroutes/clients/RestClientConfig.java`, `code/*/src/main/resources/application.properties`


<a id="sec-2-8-service-only-endpoints"></a>

##### 2.8 Service-only endpoints
Some provider endpoints return raw data that only another service uses (counts, minutes, compatible routes). They are listed in the provider's `aisafe.security.service-only-paths`, and `ServiceKeyFilter` rejects any request to them that has **no** `X-Service-Key`, **even with a valid JWT**:

```json
{"error":"This endpoint is only available to AISafe services."}
```

A wrong key gets `401 {"error":"Invalid service key."}`. With a valid key the request continues to the JWT and role checks as usual (the key does not replace the JWT). Paths are matched after removing the context path and decoding the segments, so an encoded variant (`/api/routes/%63ompatible`) is also rejected.

Configured in Flight Routes (`code/flightroutes/src/main/resources/application.properties`); no other service declares service-only paths:

| Path | Bridge | Called by |
|---|---|---|
| `/api/routes/statistics/count-by-airport` | B5 | Airports |
| `/api/routes/compatible` | B6 | Aircraft Management |
| `/api/scheduled-flights/statistics/minutes-by-aircraft` | B4b | Aircraft Management |
| `/api/scheduled-flights/operational-hours` | B4a | no consumer (Flight Routes replicas only) |
| `/api/scheduled-flights/statistics/usage-by-route` | — | Flight Routes replicas (US214 aggregation) |

Consumers need no code for this: the key is added by `common` to every outgoing call.

Source: `COMMON/security/ServiceKeyFilter.java`, `COMMON/config/AisafeProperties.java` (`Security.serviceOnlyPaths`), `COMMON/security/JwtSecurityAutoConfiguration.java`, `code/flightroutes/src/test/java/isep/psoft/aisafe/distributed/ServiceOnlyEndpointsSecurityTest.java`, `code/common/src/test/java/isep/sidis/common/security/ServiceKeyFilterTest.java`

---


<a id="sec-3-bridge-catalogue"></a>

#### 3. Bridge catalogue

| ID | Consumer → Provider | Purpose (US) | Endpoint | Status | Assignment 2 (section 9) |
|---|---|---|---|---|---|
| B1a | Flight Routes → Aircraft Management | Aircraft status, capacity and model (US212, US213) | `GET /api/aircrafts/{registrationNumber}` | `IMPLEMENTED` | `HTTP` (Aircraft Management publishes the events; Flight Routes' consumer is off by default) |
| B1b | Flight Routes → Aircraft Management | Maximum range of the aircraft model (US212) | `GET /api/aircraft-models/{modelName}` | `IMPLEMENTED` | `HTTP` (Aircraft Management publishes the events; Flight Routes' consumer is off by default) |
| B2 | Flight Routes → Airports | Coordinates, existence, operational status (US110, US209, US212, US216) | `GET /api/airports/{iataCode}` | `IMPLEMENTED` | `EVENT-BASED available`: Airports publishes its events; Flight Routes uses them with `AISAFE_EXTERNAL_EVENTS=true` (HTTP fallback for unseen airports) |
| B3a | Maintenance → Aircraft Management | Aircraft exists and its model, for template applicability (US115, US116) | reuse B1a (`GET /api/aircrafts/{registrationNumber}`) | `IMPLEMENTED` | **`EVENT-BASED`** (implemented): `KNOWN_AIRCRAFT` from `aircraft.*`; HTTP only for an aircraft not received yet |
| B3b | Maintenance → Aircraft Management | Set the status to `UNDER_MAINTENANCE` / back to `AVAILABLE` (US115, US119) | `PATCH /api/aircrafts/{registrationNumber}/status` (US105) | `IMPLEMENTED` | `HTTP (kept)`: a command |
| B3c | Maintenance → Aircraft Management | Applicable models of a template exist (US115 templates) | reuse B1b (`GET /api/aircraft-models/{modelName}`) | `IMPLEMENTED` | **`EVENT-BASED`** (implemented): `KNOWN_AIRCRAFT_MODEL` from `aircraft-model.*`; HTTP fallback |
| B3d | Maintenance → Aircraft Management | Fleet and flight hours per aircraft (US222) | `GET /api/aircrafts?page=&size=` (US104), `GET /api/aircrafts/operational-hours?page=&size=` (US206) | `IMPLEMENTED` | **`EVENT-BASED`** (implemented): fleet from `KNOWN_AIRCRAFT`, hours from Flight Routes' `scheduled-flight.*` (`KNOWN_SCHEDULED_FLIGHT`); HTTP only to seed the fleet once / while no flight event was received |
| B4a | (none) → Flight Routes | Paged operational hours per aircraft | `GET /api/scheduled-flights/operational-hours` (service-only) | `IMPLEMENTED (provider only)`: no service calls it; Aircraft Management computes US206 from B4b | `HTTP (provider uses read model)` |
| B4b | Aircraft Management → Flight Routes | Flight minutes per aircraft: US204 (top models) and US206 (operational hours) | `GET /api/scheduled-flights/statistics/minutes-by-aircraft` (service-only) | `IMPLEMENTED` (provider) | **`EVENT-BASED`**: Aircraft Management consumes `ScheduledFlightCreated` and no longer calls it |
| B5 | Airports → Flight Routes | Number of routes per airport (US210) | `GET /api/routes/statistics/count-by-airport` (service-only) | `IMPLEMENTED (provider)`; Airports no longer calls it | `EVENT-BASED` (**implemented**): Airports counts from `route.*` events (`KNOWN_ROUTE`) |
| B6 | Aircraft Management → Flight Routes | Active routes compatible with an aircraft (US203) | `GET /api/routes/compatible?range=&capacity=` (service-only) | `IMPLEMENTED` (provider) | **`EVENT-BASED`**: Aircraft Management consumes `RouteCreated`/`RouteUpdated` and no longer calls it |

**Design rule:** Aircraft Management's aircraft `status` is the **single source of truth for availability**. Maintenance changes it through B3b. **Flight Routes never calls Maintenance**; it only reads the status through B1a.

---


<a id="sec-4-bridges"></a>

#### 4. Bridges


<a id="sec-b1-flight-routes-aircraft-management-implemented"></a>

##### B1: Flight Routes → Aircraft Management (`IMPLEMENTED`)

**Consumer:** `AircraftClient` (Flight Routes). **Provider:** Aircraft Management — `AircraftController.getByRegistration` (B1a) and `AircraftModelController.getByName` (B1b), which (Assignment 2) read the local read models `REPLICATED_AIRCRAFT` / `REPLICATED_AIRCRAFT_MODEL`, holding the data of every replica. The provider returns more fields than listed below (e.g. `manufacturingDate`, `manufacturer`); Flight Routes ignores them.

**Use cases that trigger the calls:**

| Use case | Service | Call | What it does with the result |
|---|---|---|---|
| US212 create scheduled flight | `CreateScheduledFlightService` | `getAircraft` → B1a then B1b | `registrationNumber`, `seatingCapacity`, `maximumRange`, `status` |
| US213 scheduled flights of an aircraft | `ViewScheduledFlightsByAircraftService` | `exists` → B1a only | existence only |


<a id="sec-b1a-get-api-aircrafts-registrationnumber"></a>

###### B1a: `GET /api/aircrafts/{registrationNumber}`
- **Request:** path variable `registrationNumber`, as typed by the user (not normalised). No body or query parameters.
- **Response 200**, a JSON object. Fields Flight Routes reads (all others, including `_links`, are ignored):

| Field | JSON type (Java) | Required | Description |
|---|---|---|---|
| `registrationNumber` | string (`String`) | **yes** | Stored in the new scheduled flight and used for the overlap check |
| `modelName` | string (`String`) | **yes** | Used as the path variable of B1b |
| `seatingCapacity` | integer (`Integer`) | **yes** | Compared with the route's `minCapacity`. Null causes a 500 (unboxed into `int`) |
| `status` | string (`String`) | **yes** | One of `AVAILABLE`, `IN_FLIGHT`, `UNDER_MAINTENANCE`, `INACTIVE`. **Only `"AVAILABLE"`** (exact, case-sensitive) lets a flight be scheduled |

```json
{ "registrationNumber": "CS-TUA", "modelName": "A320", "seatingCapacity": 180, "status": "AVAILABLE" }
```


<a id="sec-b1b-get-api-aircraft-models-modelname"></a>

###### B1b: `GET /api/aircraft-models/{modelName}`
- **Request:** path variable `modelName` (value from B1a).
- **Response 200:**

| Field | JSON type (Java) | Required | Description |
|---|---|---|---|
| `modelName` | string (`String`) | no (deserialised, not used) | Model name |
| `maximumRange` | number (`Double`) | **yes** | Compared with the route's `minRange` (same unit as route distances, km). Null causes a 500 (unboxed into `double`) |

```json
{ "modelName": "A320", "maximumRange": 6100 }
```


<a id="sec-status-codes-and-how-flight-routes-handles-them-b1a-and-b1b"></a>

###### Status codes and how Flight Routes handles them (B1a and B1b)

| Provider answers | Flight Routes does | Flight Routes' client gets |
|---|---|---|
| 200 | uses the fields above | — |
| 404 on B1a | `EntityNotFoundException("Aircraft not found: <reg>")`; `exists()` returns `false` | **404** (US212, US213) |
| 404 on B1b | `EntityNotFoundException("Aircraft model not found: <model>")` | **404** (US212) |
| 401 / 403 | `ResponseStatusException(<same status>, "Aircraft Management rejected the request.")` | **same 401/403**, `{"error": "Aircraft Management rejected the request."}` |
| other 4xx (e.g. 400) | not handled: the `HttpClientErrorException` propagates | **500**. Providers should return only 200/404/401/403 here |
| 5xx, timeout, connection refused | retried (`max-retries`, exponential backoff), then the next replica (round-robin start, failover) | **503** `{"error": "Aircraft Management service is unavailable."}` if no replica succeeds |
| circuit open on a replica | that replica is skipped (next replica) | 503 if all are open or failing |

US212 then applies its own rules to the data:
- range or capacity too low → **422**
- aircraft not `AVAILABLE` → **409** `"Aircraft <reg> is not available (status: <status>)."`

**Required role on the provider:** the JWT forwarded is the end user's. Flight Routes' rules require **`ATCC`** for `POST /api/scheduled-flights` (US212) and `GET /api/scheduled-flights/**` (US213). Aircraft Management allows `ATCC`, `BACKOFFICE_OPERATOR`, `MAINTENANCE_TECHNICIAN` and `MAINTENANCE_SUPERVISOR` on `GET /api/aircrafts/**` and `GET /api/aircraft-models/**`.

**Replica behaviour:**
- **Consumer:** load balancing across all replicas listed in `services.aircraft.urls`, with failover (`ReplicatedServiceClient`).
- **Provider:** the replica that receives the GET finds the aircraft (or model) in any replica: local first, then `PeerClient.findFirst` (section 5).

**Source:** `FR/flightroutes/clients/AircraftClient.java`, `FR/flightroutes/clients/AircraftSnapshot.java`, `FR/flightroutes/clients/RestClientConfig.java`, `FR/flightroutes/services/CreateScheduledFlightService.java`, `FR/flightroutes/services/ViewScheduledFlightsByAircraftService.java`, `FR/flightroutes/domain/RouteRequirements.java`, `FR/exceptions/GlobalExceptionHandler.java`, `FR/infrastructure/security/FlightRoutesAuthorizationRules.java`, `COMMON/remote/ReplicatedServiceClient.java`, `COMMON/resilience/ResilientExecutor.java`; example values from the stub in `code/flightroutes/src/test/java/isep/psoft/aisafe/distributed/ReplicaCollaborationTest.java`

---


<a id="sec-b2-flight-routes-airports-implemented"></a>

##### B2: Flight Routes → Airports (`IMPLEMENTED`)

**Consumer:** `AirportClient` (Flight Routes). **Provider:** Airports — `AirportController.getByIata` (US107), any replica, case-insensitive IATA.

**Use cases that trigger the call:**

| Use case | Service | Call | What it does with the result |
|---|---|---|---|
| US110 create route | `CreateFlightRouteService` | `getAirport` (origin and destination) | `iataCode`, `latitude`, `longitude` (distance) |
| US209 routes by airport | `ViewRoutesByAirportService` | `exists` | existence |
| US212 create scheduled flight | `CreateScheduledFlightService` | `getAirport` (origin and destination) | `status` |
| US216 alternative routes | `SearchAlternativeRoutesService` | `exists` (origin and destination) | existence |


<a id="sec-get-api-airports-iatacode"></a>

###### `GET /api/airports/{iataCode}`
- **Request:** path variable `iataCode`, **upper-cased** by the consumer. No body or query parameters.
- **Response 200:**

| Field | JSON type (Java) | Required | Description |
|---|---|---|---|
| `iataCode` | string (`String`) | **yes** | Stored as the route's origin/destination (US110) |
| `latitude` | number (`Double`) | **yes** | Decimal degrees. Null causes a 500 (unboxed into `double`) |
| `longitude` | number (`Double`) | **yes** | Decimal degrees. Null causes a 500 |
| `status` | string (`String`) | **yes** | **Only `"OPERATIONAL"`** (exact) counts as operational. Any other value blocks US212 |

```json
{ "iataCode": "OPO", "latitude": 41.2481, "longitude": -8.6814, "status": "OPERATIONAL" }
```

**Certifications (US106a):** Flight Routes does **not** read any aircraft-model certification of the airport. No field is consumed and no check exists in US212. Airports returns `certifiedModels` in the response, but nothing depends on it (Q3; known limitation, section 8).


<a id="sec-status-codes-and-how-flight-routes-handles-them"></a>

###### Status codes and how Flight Routes handles them

| Provider answers | Flight Routes does | Flight Routes' client gets |
|---|---|---|
| 200 | uses the fields above | — |
| 404 | `EntityNotFoundException("Airport not found: <IATA>")`; `exists()` returns `false` | US110: **400** `"Origin airport not found: <IATA>"` / `"Destination airport not found: <IATA>"`. US209, US212, US216: **404** |
| 400 | `IllegalArgumentException("Invalid IATA code: <IATA>")` | **400** |
| 401 / 403 | `ResponseStatusException(<same status>, "Airports rejected the request.")` | **same 401/403** |
| other 4xx | not handled | **500** |
| 5xx, timeout, connection refused, circuit open | retry, then failover to the next replica | **503** `{"error": "Airports service is unavailable."}` |

US212 then answers **409** `"Origin airport <IATA> is not operational."` (or Destination) when the status is not `OPERATIONAL`.

**Required role on the provider:** **`ATCC`**. US110, US212 and US216 are `ATCC`-only in Flight Routes, and so is US209 (`GET /api/routes/**`).

**Replica behaviour:**
- **Consumer:** load balancing and failover over `services.airports.urls`.
- **Provider:** must find the airport in any replica (`PeerClient.findFirst`), as in B1.

**Source:** `FR/flightroutes/clients/AirportClient.java`, `FR/flightroutes/clients/AirportSnapshot.java`, `FR/flightroutes/services/CreateFlightRouteService.java`, `FR/flightroutes/services/ViewRoutesByAirportService.java`, `FR/flightroutes/services/CreateScheduledFlightService.java`, `FR/flightroutes/services/SearchAlternativeRoutesService.java`, `FR/flightroutes/services/DistanceCalculatorService.java`, `FR/infrastructure/security/FlightRoutesAuthorizationRules.java`; example values from `ReplicaCollaborationTest.java`

---


<a id="sec-b3-maintenance-aircraft-management-implemented"></a>

##### B3: Maintenance → Aircraft Management (`IMPLEMENTED`)

**Consumer:** Maintenance — `AircraftClient` (`code/maintenance/.../maintenance/clients/AircraftClient.java`), translated into `AircraftSnapshot`. **Provider:** Aircraft Management (B3a reuses B1a, B3b is US105, B3c reuses B1b, B3d reuses US104 and US206).

> **Assignment 2:** B3b is still called on every record start/end. B3a, B3c and B3d are now answered by Maintenance's local copies fed by the events of Aircraft Management and Flight Routes (section 9.6); the HTTP calls below are only the **fallback** of `FleetDirectory` for data that has not arrived by event yet (an aircraft or model never seen, the first fleet listing, the hours while no flight event was received). Their contract is unchanged.

**Use cases that trigger the calls:**

| Use case | Maintenance service | Call | What it does with the result |
|---|---|---|---|
| US115 create template | `CreateMaintenanceTemplateService` | B3c per applicable model | existence (404 → template rejected with 400) |
| US115 create record | `CreateMaintenanceRecordService` | B3a, then B3b `UNDER_MAINTENANCE` | `modelName` (template applicability, model snapshot), `status` (previous status, for compensation) |
| US116 records of an aircraft | `ViewMaintenanceRecordsService` | B3a only if the aircraft is not in `KNOWN_AIRCRAFT` | existence (404 → 404, not an empty history) |
| US119 complete record | `CompleteMaintenanceRecordService` → `AircraftAvailabilityService` (replica that received the client request) | B3b `AVAILABLE` (only if the read model has no other ongoing record of the aircraft, from any replica) | — (failure keeps the aircraft `UNDER_MAINTENANCE`; header `X-Aircraft-Released: false`) |
| US222 alerts | `MaintenanceAlertService` | B3d (all pages) | fleet (`registrationNumber`, `modelName`, `manufacturingDate`, `status`) and `totalHours` per aircraft |


<a id="sec-b3a-get-api-aircrafts-registrationnumber-reuses-b1a"></a>

###### B3a: `GET /api/aircrafts/{registrationNumber}` (reuses B1a)
- Same request and response as **B1a**. Maintenance reads `registrationNumber`, `modelName` and `status` (and `manufacturingDate` in B3d). The registration is trimmed and upper-cased by Maintenance before the call.
- **404** → `EntityNotFoundException("Aircraft not found: <reg>")` → Maintenance answers **404** and creates nothing (group decision: 404, consistent with Flight Routes).
- Roles allowed by the provider (already in `AircraftManagementAuthorizationRules`): `MAINTENANCE_TECHNICIAN`, `MAINTENANCE_SUPERVISOR` (plus `ATCC`, `BACKOFFICE_OPERATOR`).


<a id="sec-b3b-patch-api-aircrafts-registrationnumber-status-us105"></a>

###### B3b: `PATCH /api/aircrafts/{registrationNumber}/status` (US105)
- **Request body:**

| Field | Type | Required | Description |
|---|---|---|---|
| `status` | string | yes | New status: `AVAILABLE`, `IN_FLIGHT`, `UNDER_MAINTENANCE`, `INACTIVE` |

```json
{ "status": "UNDER_MAINTENANCE" }
```

- **Usage:**
  - US115 (record starts): `{"status": "UNDER_MAINTENANCE"}`. If the aircraft is already `UNDER_MAINTENANCE` (another record in progress) the provider accepts it as a no-op.
  - US119 (last ongoing record completed): `{"status": "AVAILABLE"}`. **Not `"ACTIVE"`**: Flight Routes only schedules aircraft whose status is exactly `AVAILABLE` (Q1, decided).
  - Compensation (US115): the previous status, when the local transaction rolls back after B3b succeeded.
- **Response 200:** the updated aircraft, with the same schema as B1a.
- **Status codes and how Maintenance handles them:**

| Status | When | Maintenance does | Maintenance's client gets |
|---|---|---|---|
| 200 | updated (or already in that status) | commits the record | 201 (US115) / 200 (US119) |
| 400 | invalid status value | not expected (Maintenance only sends fixed values) → rollback | 400 |
| 401/403 | role not allowed | `ResponseStatusException`, rollback | same 401/403 |
| 404 | aircraft not found | `EntityNotFoundException`, rollback | 404 |
| 409 | aircraft `IN_FLIGHT` cannot go `UNDER_MAINTENANCE` (Q7, decided by Aircraft Management) or `@Version` clash | `ResponseStatusException(409)`, rollback | 409 |
| 5xx, timeout, connection refused, circuit open | retry, then failover to the next replica | `RemoteServiceUnavailableException`, rollback | **503** `{"error": "Aircraft Management service is unavailable."}` |

- **Ordering (decided, Q7):** US115 — Maintenance writes and **flushes** its record first (local validation, constraints and `@Version` already checked), then calls B3b, then commits. B3b failing → the local transaction rolls back (nothing changed anywhere). Commit failing after B3b → a `TransactionSynchronization` sends the **compensating PATCH**. US119 — the record is completed first; the release is a separate step whose failure leaves the aircraft `UNDER_MAINTENANCE` (safe side) without failing the completion. The server-side `@Version` of the aircraft is enough; no `If-Match` is sent.
- **Retries:** setting a status to a fixed value is idempotent, so the retries of `ReplicatedServiceClient` are safe.
- **Replica behaviour (provider):** the write runs on the replica that owns the aircraft (`UpdateAircraftStatusService` → `PeerClient.forwardToOwner`).


<a id="sec-b3c-get-api-aircraft-models-modelname-reuses-b1b"></a>

###### B3c: `GET /api/aircraft-models/{modelName}` (reuses B1b)
- Called once per applicable model of a new template. Only the status code matters: **200** → the model exists; **404** → template rejected with **400** `"Unknown aircraft model: <model>"`; other errors as in B3b (401/403 propagated, 503).
- Role: `MAINTENANCE_TECHNICIAN` (allowed by `GET /api/aircraft-models/**`).


<a id="sec-b3d-fleet-and-flight-hours-us222"></a>

###### B3d: fleet and flight hours (US222)
- `GET /api/aircrafts?page=n&size=100` (US104, no filters) — read page by page until `page = totalPages - 1`. Fields used from each `content` element: `registrationNumber`, `modelName`, `manufacturingDate`, `status`.
- `GET /api/aircrafts/operational-hours?page=n&size=100` (US206) — fields used: `registrationNumber`, `totalHours`. Aircraft without flights have `0`.
- Page format (both): `{ "content": [...], "page": 0, "size": 100, "totalElements": 6, "totalPages": 1 }` (`PageDTO` of Aircraft Management).
- `X-Partial-Response: true` on either response → Maintenance flags its own response as partial.
- `operational-hours` depends on Flight Routes (B4). If it fails (`503`, or any error other than a 404 of the fleet), Maintenance still returns the calendar-day alerts, flagged `X-Partial-Response: true`.
- Role: **`ATCC`** (the US222 actor; `operational-hours` is `ATCC`-only).

**Source:** `code/maintenance/.../maintenance/clients/AircraftClient.java`, `code/aircraftmanagement/.../controllers/AircraftController.java`, `AircraftStatisticsController.java`, `AircraftModelController.java`, `UpdateAircraftStatusService.java`, `domain/Aircraft.java` (`changeStatus`), `dto/PageDTO.java`, `infrastructure/security/AircraftManagementAuthorizationRules.java`, `FR/flightroutes/clients/AircraftSnapshot.java` (`isAvailable` checks `"AVAILABLE"`), `COMMON/remote/ReplicatedServiceClient.java`

---


<a id="sec-b4-aircraft-management-flight-routes-usage-statistics"></a>

##### B4: Aircraft Management → Flight Routes (usage statistics)

> **Assignment 2:** Aircraft Management no longer calls B4b; it computes the same numbers from `ScheduledFlightCreated` events (section 9.6). The text below documents the Assignment 1 contract, which Flight Routes still serves.

**Consumer (Assignment 1):** Aircraft Management — `FlightRoutesClient.minutesByAircraft` (B4b only, removed in Assignment 2). **Provider:** Flight Routes.

**Use cases:**
- US206: total operational hours per aircraft — `GET /api/aircrafts/operational-hours` (Aircraft Management, `CalculateOperationalHoursService`).
- US204: top most utilised aircraft models — `GET /api/aircraft-models/top-utilized?limit=` (default 5, 1–20; Aircraft Management, `TopUtilizedModelsService`).

Flight Routes only knows **registrations**, not models. Aircraft Management therefore maps registration → model itself, using its own fleet from all its replicas.


<a id="sec-b4a-get-api-scheduled-flights-operational-hours-implemented"></a>

###### B4a: `GET /api/scheduled-flights/operational-hours`, `IMPLEMENTED (provider only)`
No service calls this endpoint: Aircraft Management computes US206 from B4b and its own fleet. It is service-only (section 2.8), so a user calling it directly gets 401.
- **Request:** optional `page` (0-based) and `size` (default 20, maximum 2000). `sort` is ignored.
- **Response 200:** Spring Data `Page` (format in section 2.6). Each element of `content`:

| Field | Type | Required | Description |
|---|---|---|---|
| `registrationNumber` | string | yes | Aircraft registration |
| `totalMinutes` | integer (`Long`) | yes | Sum of `estimatedFlightTime` of all its scheduled flights, in **all replicas and all flight statuses** |
| `totalHours` | number (`Double`) | yes | `totalMinutes / 60` rounded to 2 decimals (computed getter) |

```json
{ "content": [ { "registrationNumber": "CS-TUA", "totalMinutes": 55, "totalHours": 0.92 } ],
  "totalElements": 1, "totalPages": 1, "size": 20, "number": 0, "first": true, "last": true,
  "numberOfElements": 1, "empty": false, "sort": { "...": "..." }, "pageable": { "...": "..." } }
```

- Only aircraft **with at least one flight** appear.
- Content is sorted by `registrationNumber`.


<a id="sec-b4b-get-api-scheduled-flights-statistics-minutes-by-aircraft"></a>

###### B4b: `GET /api/scheduled-flights/statistics/minutes-by-aircraft` (US204, US206), `IMPLEMENTED`
- **Request:** no parameters.
- **Response 200:** a JSON object whose keys are registrations and whose values are minutes (`Map<String, Long>`). The minutes are the same as `totalMinutes` in B4a, but the whole result comes at once without pagination, which is simpler for a top-5 ranking.

```json
{ "CS-TUA": 55, "CS-TUB": 140 }
```

- **US204 recipe (consumer, as implemented):** call B4b, map each registration of the fleet to its `modelName`, sum the minutes per model, drop models with 0 minutes, sort by minutes descending (ties by model name) and take `limit`. Each row: `modelName`, `totalMinutes`, `totalHours`, `aircraftCount`.
- **US206 recipe (consumer, as implemented):** every aircraft of the fleet (sorted by registration) with the minutes from B4b, **0** when absent; paginated with Aircraft Management's `PageDTO`. Each row: `registrationNumber`, `modelName`, `totalMinutes`, `totalHours`.
- "Most utilised" means **flight time** (Q5).


<a id="sec-status-codes-role-and-replicas-b4a-and-b4b"></a>

###### Status codes, role and replicas (B4a and B4b)

| Status | When |
|---|---|
| 200 | always, when authorised |
| 401 | missing or invalid JWT, or **no `X-Service-Key`** (service-only, section 2.8) |
| 403 | the user's role is not allowed (below) |

- **Roles (Q4):** B4b (`minutes-by-aircraft`) allows **`ATCC` and `BACKOFFICE_OPERATOR`**, so US204 works for both roles that Aircraft Management allows on `top-utilized`. B4a and the rest of `GET /api/scheduled-flights/**` are `ATCC` only, which matches US206 (`GET /api/aircrafts/operational-hours` is `ATCC` only in Aircraft Management).
- **Replica behaviour (Assignment 2):** the receiving Flight Routes replica answers from its own flight read model (`REPLICATED_SCHEDULED_FLIGHT`), which holds the flights of every replica. No peer is called, so the answer is never partial and Flight Routes no longer sends `X-Partial-Response` here; it may be slightly stale (eventual consistency, a flight created on another replica a few milliseconds ago). Aircraft Management still reads the header (`.retrieve().toEntity(...)`) and simply never finds it.
- **Consumer failure handling:** the same as B1 (retry, then failover, then 503). A 401/403 from Flight Routes becomes the same status with `{"error": "Flight Routes rejected the request."}`.

**Source:** `code/aircraftmanagement/.../clients/FlightRoutesClient.java`, `services/CalculateOperationalHoursService.java`, `services/TopUtilizedModelsService.java`, `FR/flightroutes/controllers/ScheduledFlightController.java`, `FR/flightroutes/query/CalculateOperationalHoursService.java`, `FR/flightroutes/query/ScheduledFlightStatisticsService.java`, `FR/flightroutes/query/ReplicatedScheduledFlightRepository.java` (`sumMinutesByAircraft`), `FR/flightroutes/dto/AircraftOperationalHoursDTO.java`, `FR/flightroutes/query/Pages.java`, `FR/infrastructure/security/FlightRoutesAuthorizationRules.java`, `ReplicaCollaborationTest.java` (operational hours of flights owned by another replica)

---


<a id="sec-b5-airports-flight-routes-route-counts-per-airport-implement"></a>

##### B5: Airports → Flight Routes (route counts per airport), `IMPLEMENTED`

> **Assignment 2:** Airports **replaced this HTTP call by events**: it consumes `RouteCreated`/`RouteUpdated` in its queue `<instanceId>.flightroutes` and counts the routes per airport in its read model `KNOWN_ROUTE` (`RouteCountProjection`). The endpoint below stays in Flight Routes, but no service calls it. See [Airports L3](#src-3-components-airports-airports-components).

**Consumer (Assignment 1):** Airports — `FlightRoutesClient` (removed in Assignment 2), used by `AirportStatisticsService`. **Provider:** Flight Routes. **Use case:** US210, busiest airports by number of routes.

**Who owns which endpoint:**
- **Airports owns the user-facing endpoint** `GET /api/airports/statistics/busiest` (US210). Implemented by `AirportController.busiestAirports` (`?limit=`, 1–100, default 5).
- **Flight Routes only provides the raw counts.** Ranking, the top-N cut and the airport details are Airports' job.


<a id="sec-get-api-routes-statistics-count-by-airport"></a>

###### `GET /api/routes/statistics/count-by-airport`
- **Request:** no parameters.
- **Response 200:** a JSON object whose keys are IATA codes and whose values are numbers of routes (`Map<String, Long>`):

```json
{ "OPO": 2, "LIS": 1, "MAD": 1 }
```

- A route counts **once for its origin and once for its destination**.
- **All routes are counted, `ACTIVE` and `INACTIVE` alike** (no status filter in `countByOrigin`/`countByDestination`). See Q6.
- Airports with no routes are **absent**; the consumer assumes 0.
- Counts from every replica are summed (each route lives in exactly one replica).


<a id="sec-status-codes-role-and-replicas"></a>

###### Status codes, role and replicas

| Status | When |
|---|---|
| 200 | authorised |
| 401 | missing or invalid JWT, or **no `X-Service-Key`** (service-only, section 2.8) |
| 403 | the role is not `BACKOFFICE_OPERATOR` |

- **Required role:** **`BACKOFFICE_OPERATOR`** (explicit rule), the same role Airports requires on `GET /api/airports/statistics/**`.
- **Replica behaviour (Assignment 2):** answered from the route read model of the receiving replica (`REPLICATED_ROUTE`, routes of every replica), as in B4: never partial, possibly slightly stale.
- **Consumer failure handling:** retry, failover, then 503; a 401/403 from Flight Routes becomes the same status with `{"error": "Flight Routes rejected the request."}`.

**Source:** `FR/flightroutes/controllers/FlightRouteController.java`, `FR/flightroutes/query/CountRoutesByAirportService.java`, `FR/flightroutes/query/ReplicatedRouteRepository.java`, `FR/infrastructure/security/FlightRoutesAuthorizationRules.java` (rule plus the `US210 — GET /api/airports/statistics/busiest (Airports)` comment)

---


<a id="sec-b6-aircraft-management-flight-routes-compatible-routes-imple"></a>

##### B6: Aircraft Management → Flight Routes (compatible routes), `IMPLEMENTED`

> **Assignment 2:** Aircraft Management no longer calls B6; it filters `KNOWN_ROUTE`, fed by `RouteCreated`/`RouteUpdated` (section 9.6). The text below documents the Assignment 1 contract, which Flight Routes still serves.

This bridge was not in the work order; it is included because it exists in code and in [Containers.md](#src-2-containers-containers).

**Consumer:** Aircraft Management — `FindCompatibleRoutesService` behind `GET /api/aircrafts/{registrationNumber}/compatible-routes` (`ATCC` only). It finds the aircraft and its model in any of its replicas (404 if either is missing), calls B6 with the model's `maximumRange` and the aircraft's `seatingCapacity`, and passes `X-Partial-Response` on. **Provider:** Flight Routes. **Use case:** US203, routes an aircraft can operate.


<a id="sec-get-api-routes-compatible-range-double-capacity-integer"></a>

###### `GET /api/routes/compatible?range={Double}&capacity={Integer}`
- **Request:** both query parameters are **required**: the aircraft's model `maximumRange` and its `seatingCapacity`. A missing parameter returns a 400 with Spring's default body.
- **Response 200:** a JSON array of `FlightRouteDTO`. It contains only **`ACTIVE`** routes whose `minRange <= range` and `minCapacity <= capacity`, from all replicas.

| Field | Type | Description |
|---|---|---|
| `id` | string (UUID) | Route ID |
| `originIATA`, `destIATA` | string | Airports |
| `distance` | number | km |
| `minRange` | number | Same unit as `maximumRange` |
| `minCapacity` | integer | seats |
| `estimatedFlightTime` | integer | minutes |
| `status` | string | `ACTIVE` |
| `usageCount` | integer or null | null here (only filled in by US214) |

- **Roles:** `ATCC`, `MAINTENANCE_SUPERVISOR` or `MAINTENANCE_TECHNICIAN` on the provider; in practice only `ATCC`, because the consumer endpoint is `ATCC` only.
- **Service-only:** without `X-Service-Key` → 401 (section 2.8).
- **Replica behaviour (Assignment 2):** answered from the route read model of the receiving replica, as in B4: never partial, possibly slightly stale.

**Source:** `FR/flightroutes/controllers/FlightRouteController.java`, `FR/flightroutes/query/SearchFlightRoutesService.java`, `FR/flightroutes/query/ReplicatedRouteRepository.java` (`findCompatibleRoutes`), `FR/flightroutes/dto/FlightRouteDTO.java`, `FR/infrastructure/security/FlightRoutesAuthorizationRules.java`

---


<a id="sec-5-intra-service-peer-protocol-replicas-of-the-same-service"></a>

#### 5. Intra-service peer protocol (replicas of the same service)

Every service runs 3 replicas, and **each replica has its own database**. Data is partitioned by the replica that received the write. Every service must behave as below, **reusing `common`**; do not write your own HTTP code.

> **Assignment 2.** This table is the Assignment 1 protocol. Aircraft Management and Maintenance still use all of it. **Flight Routes and Airports keep only the write rows** (create on the receiving replica, forward writes to the owner): their reads come from CQRS read models fed by events ([Airports L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica)), so they no longer use `findFirst`, `collect`/`collectList`, `isPeerRequest` or `X-Partial-Response` ([Flight Routes L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica-2)). Their uniqueness checks (US110, US106) run on their read models.

The auto-configuration provides The auto-configuration provides `PeerClient`, `ReplicatedServiceClientFactory`, `ResilientExecutor`, the filters and the security chain, so you only need to inject the beans.

| Situation | What to do | `common` API | Reference implementation |
|---|---|---|---|
| **GET by ID** | Look locally; if not found, ask the peers in parallel and use the first 200 (a 404 from a peer means "not mine"). Throw `EntityNotFoundException` if no replica has it | `peerClient.findFirst(uri, Type.class)` | `AirportReplicaQueries` (Assignment 1, removed), `AircraftReplicaQueries` |
| **GET collection / search** | Local results, plus the same GET on every peer, merged **by ID** (no duplicates) | `peerClient.collectList(uri, new ParameterizedTypeReference<List<T>>(){})` or `collect(...)` | `AirportReplicaQueries` (Assignment 1, removed), `MaintenanceReplicaQueries` |
| **Counts / sums** | Local partial values plus the peers' partial values, summed (valid because each entity lives in one replica) | `peerClient.collect(uri, MAP_TYPE).responses()` | `MaintenanceReplicaQueries` |
| **Pagination** | Merge everything first, then cut the page in memory | — | `Pages.of` (Flight Routes, `query` package) |
| **Write to an existing entity** (PATCH/PUT/DELETE) | If it is local, update locally (`@Version` → 409 on a clash). Otherwise **forward the command to the owner**: peers are tried one by one, a 404 means "not mine", and a business 4xx from the owner (400/409/422) is propagated with its status and message | `peerClient.forwardToOwner(HttpMethod.PATCH, uri, body, Type.class)` | `command/UpdateFlightRouteService` (Flight Routes), `UpdateAircraftStatusService`, `UpdateAirportService` |
| **Create** | Store it in the replica that received the POST (IDs are UUIDs). Uniqueness checks query the peers and are **best-effort**: if a peer is down, creation continues | `collectList` (Flight Routes: its read model) | `command/CreateFlightRouteService` |
| **Validate a remote entity once** | Only on the replica that received the client's request, not again on peer requests | `peerClient.isPeerRequest()` | `CompleteMaintenanceRecordService` |

**Ownership rule:** a replica **owns** an entity if and only if the entity is in its local database. That is the replica that received the creating POST, and no other replica has a copy.

**Mechanics (automatic):**
- Peer calls carry `X-Peer-Hops: 1`, the user's JWT, `X-Service-Key` and `X-Correlation-Id`.
- A replica receiving `X-Peer-Hops` answers **with local data only** (`shouldForward()` is false), so no request travels A → B → A.
- When a peer fails or times out (`aisafe.http.aggregation-timeout`), the response gets `X-Partial-Response: true` and `X-Unavailable-Peers: n`. The request does **not** fail.
- Always build `uri` with encoded path segments and query values (`UriComponentsBuilder` / `UriUtils.encodePathSegment`, as in `command/UpdateFlightRouteService`).
- Configure `aisafe.peers.urls` per instance profile (`application-instance{1,2,3}.properties`), listing the **other two** replicas.

**Source:** `COMMON/peers/PeerClient.java`, `COMMON/peers/PeerResult.java`, `COMMON/DistributedInfrastructureAutoConfiguration.java`, `COMMON/http/AisafeHeaders.java`, `FR/flightroutes/command/UpdateFlightRouteService.java`, `FR/flightroutes/command/CreateFlightRouteService.java`, `FR/flightroutes/query/Pages.java`, `code/*/src/main/resources/application-instance*.properties`

---


<a id="sec-6-checklist-for-a-provider-implementing-a-contract"></a>

#### 6. Checklist for a provider implementing a contract

- [ ] **Path:** exactly as in this document, under `/api`, declared in the class-level `@RequestMapping`.
- [ ] **Field names:** exactly as in the field tables (camelCase, same spelling). Extra fields are fine; renamed or missing ones are not.
- [ ] **Types and nulls:** numbers as JSON numbers; **no null** in required fields (a null in a field the consumer unboxes causes a 500 on the consumer).
- [ ] **Enum strings:** upper case and exact (`AVAILABLE`, `UNDER_MAINTENANCE`, `OPERATIONAL`, …).
- [ ] **Status codes:** only the ones listed for the bridge (200/404/401/403, plus 409/400 where stated). Body `{"error": "..."}` from your `GlobalExceptionHandler`.
- [ ] **Roles:** your `<Service>AuthorizationRules` allows the roles of the **end users** of the consumer's use cases (the JWT is forwarded).
- [ ] **Peer behaviour:** a GET by ID finds entities stored in any replica (`findFirst`), collections are aggregated (`collectList`), and writes go to the owner (`forwardToOwner`).
- [ ] **Configuration:** `aisafe.peers.urls` per instance; the same `jwt.secret` and `aisafe.security.service-key` as every other service.
- [ ] **Service-only endpoints:** if an endpoint is only for other services, add it to `aisafe.security.service-only-paths` (section 2.8); in Postman, call it with `X-Service-Key: {{serviceKey}}` and add a request without the key that expects 401.
- [ ] **`AuthorizationRules`:** list only your own endpoints and never call `anyRequest()` (the `common` chain adds `anyRequest().authenticated()`; a service that calls it does not start).
- [ ] **Postman:** one request per provided endpoint in your service's collection (`docs/5-scenarios/<service>/postman/`), including a 404 case and a request to a replica that does not own the entity.
- [ ] **Contract test:** call the consumer against your real service (or update the consumer's stub, e.g. the stub in `ReplicaCollaborationTest`) with the example JSON from this document.

---


<a id="sec-7-decisions-closed"></a>

#### 7. Decisions (closed)

Every question that was open is now closed. Each entry records the outcome **as implemented in the code**.

- **Q1. Status after maintenance (US119).** `AVAILABLE` (not `ACTIVE`), the only value Flight Routes accepts for scheduling. Maintenance sets it only when the aircraft has no other ongoing record in any replica **and** every replica answered; otherwise the aircraft stays `UNDER_MAINTENANCE` (`AircraftAvailabilityService.releaseIfNoOtherOngoing`).
- **Q2. Airport status values.** `OPERATIONAL`, `CLOSED`, `UNDER_MAINTENANCE` (Airports, US109). Flight Routes treats any value other than `OPERATIONAL` as "not operational" (`AirportSnapshot.isOperational`).
- **Q3. Airport certifications in US212.** **Not checked.** Airports stores and returns `certifiedModels` (US106a), but Flight Routes does not read the field and US212 does not check it. See the known limitations (section 8).
- **Q4. Roles.** The JWT of the end user is forwarded, so each provider allows the roles of the consumer's use case. As implemented:
  - **Aircraft Management:** `POST /api/aircraft-models` (US101) `BACKOFFICE_OPERATOR`; `POST /api/aircrafts` (US102) `ATCC`; `PATCH /api/aircrafts/*/status` (US105, B3b) `ATCC`, `MAINTENANCE_TECHNICIAN`, `MAINTENANCE_SUPERVISOR`; `GET /api/aircrafts/operational-hours` (US206) and `GET /api/aircrafts/*/compatible-routes` (US203) `ATCC`; `GET /api/aircraft-models/top-utilized` (US204) `BACKOFFICE_OPERATOR`, `ATCC`; other `GET /api/aircrafts/**` and `GET /api/aircraft-models/**` (US103, US104, B1, B3a, B3c, B3d) `ATCC`, `BACKOFFICE_OPERATOR`, `MAINTENANCE_TECHNICIAN`, `MAINTENANCE_SUPERVISOR`.
  - **Airports:** `POST /api/airports`, `PATCH /api/airports/*`, `PATCH /api/airports/*/status` and `GET /api/airports/statistics/**` (US210) `BACKOFFICE_OPERATOR`; `GET /api/airports` (US108) and `GET /api/airports/grouped` (US211) `ATCC`; `GET /api/airports/*` (US107, B2) `BACKOFFICE_OPERATOR`, `ATCC`; `POST /api/airports/*/certifications` (US106a) `BACKOFFICE_OPERATOR`, `ATCC`; anything else under `/api/airports` is denied.
  - **Flight Routes:** `POST /api/routes`, `GET /api/routes/**`, `POST /api/scheduled-flights` and `GET /api/scheduled-flights/**` `ATCC`; `PATCH /api/routes/*` `ATCC`, `BACKOFFICE_OPERATOR`; `GET /api/routes/statistics/count-by-airport` (B5) `BACKOFFICE_OPERATOR`; `GET /api/routes/compatible` (B6) `ATCC`, `MAINTENANCE_SUPERVISOR`, `MAINTENANCE_TECHNICIAN`; **`GET /api/scheduled-flights/statistics/minutes-by-aircraft` (B4b) `ATCC`, `BACKOFFICE_OPERATOR`**, so US204 also works for the Backoffice Operator.
  - **Maintenance** *(decided by Maintenance)*: US115/US119/US217 `MAINTENANCE_TECHNICIAN`; US116/US218 technician and supervisor; US219/US221 `MAINTENANCE_SUPERVISOR`; US117/US220/US222 `ATCC` — see [Maintenance L3 §3](#sec-3-provided-interfaces-rest-api-3).
- **Q5. "Most utilised" (US204).** Flight time: the minutes from B4b summed per model. No flights-by-aircraft endpoint exists.
- **Q6. INACTIVE routes in US210.** Counted. `count-by-airport` has no status filter (`ReplicatedRouteRepository.countByOrigin`/`countByDestination`).
- **Q7. B3b transitions and ordering.** `IN_FLIGHT` → `UNDER_MAINTENANCE`/`INACTIVE` is rejected with 409 (`Aircraft.changeStatus`); the server-side `@Version` check is enough (no `If-Match`). US115: Maintenance flushes its record, then calls B3b, then commits, and sends a compensating PATCH if the transaction rolls back after B3b. US119: the record is completed first and the release is a separate step (section B3b).
- **Q8. Page formats.** Each service keeps its own format (section 2.6): Aircraft Management and Maintenance return `PageDTO` (`content`, `page`, `size`, `totalElements`, `totalPages`); Flight Routes returns a HAL `PagedModel` for US213 and the Spring Data `Page` JSON (`direct` mode) for B4a. Because B4a has no consumer, no service depends on the `direct` format; the only cross-service page consumer (Maintenance, B3d) reads Aircraft Management's `PageDTO`.
- **Q9. Units of range.** Kilometres. Route distances are Haversine distances with an Earth radius of 6371 km (`DistanceCalculatorService`), and `minRange`/`maximumRange` are compared directly in the same unit.
- **Q10. Registration format.** Aircraft Management validates `^[A-Z0-9]{1,2}-[A-Z0-9]{2,5}$` on `POST /api/aircrafts` (US102), so stored registrations are upper case (e.g. `CS-TUA`). Maintenance trims and upper-cases the registration before calling B3a; Flight Routes sends it as typed (see section 8).
- **Q11. Inter-service authentication.** `X-Service-Key` is sent on every inter-service call. It is required on **peer calls** and on the **service-only endpoints** declared in `aisafe.security.service-only-paths` (Flight Routes: B4a, B4b, B5, B6 and `usage-by-route`, section 2.8). Endpoints that also serve end users (B1, B2, B3) accept a valid JWT without the key.


<a id="sec-8-known-limitations"></a>

#### 8. Known limitations

What the contracts or the decisions above promise, but the code does not do (or does only partly):

- **Certifications not checked in US212 (Q3).** A flight can be scheduled to or from an airport that is not certified for the aircraft model.
- **No stale-version detection in the API.** Entities have `@Version` and a write clash returns 409, but no update endpoint accepts a version: `PATCH /api/routes/{id}` (Flight Routes), `PATCH /api/aircrafts/{reg}/status` (Aircraft Management), `PATCH /api/airports/{iata}` (Airports) and the Maintenance record commands take no `version`, `ETag` or `If-Match`, and only Maintenance returns `version` in its DTO. A client that updates from stale data is not told (last writer wins). A 409 only happens when two updates overlap on the owner replica (demonstrated by folder 8 of the Flight Routes Postman collection).
- **Registrations are not normalised by Flight Routes.** Aircraft Management looks registrations up exactly (case-sensitive), so a lower-case registration typed in US212/US213 gives 404, while Maintenance normalises it.
- **B4, B5 and B6 may be slightly stale (Assignment 2).** Flight Routes answers them from its read models: never partial, but a route or flight created on another Flight Routes replica appears only when its event arrives (milliseconds; longer if that replica's event was lost, see [Containers §3.6](#sec-3-6-known-limitations-of-messaging)). The Assignment 1 limitation "partial counts in US210 are not flagged" no longer applies.
- **B4a has no consumer** and still uses the Spring Data `direct` page JSON, which Spring does not guarantee to keep stable.
- **Cross-replica uniqueness is best-effort** (AP, see [Containers §3.3](#sec-3-3-consistency-model-cap)): during a partition two replicas can accept the same route, airport or aircraft. In Flight Routes the check runs on the read model, so two replicas can also accept the same route inside the eventual-consistency window.
- **Development defaults.** `POST /auth/dev-token` is enabled by default (`AISAFE_DEV_TOKEN`, default `true`) and `application.properties` contains default values for `jwt.secret` and `aisafe.security.service-key`; they must be overridden by environment variables outside development.

---


<a id="sec-9-assignment-2-event-contracts"></a>

#### 9. Assignment 2 — event contracts

External clients keep using the REST endpoints of sections 3–4; events are used **between services and between replicas** of a service, through RabbitMQ. Everything below is implemented in the shared library (`code/common`, package `isep.sidis.common.messaging`); Flight Routes is the working example (`code/flightroutes`, packages `command` and `query`). **Copy it; do not write your own AMQP code.** Starting the broker: [docs/README.md, "How to build and run"](#sec-how-to-build-and-run). Reliability, consistency, the topic-exchange decision and the known limitations of messaging: [Containers §3.3–3.6](#sec-3-3-consistency-model-cap).


<a id="sec-9-1-event-envelope"></a>

##### 9.1 Event envelope

Every message body is an `IntegrationEvent<T>` (Java record in `common`), serialised as JSON:

| Field | Type | Meaning |
|---|---|---|
| `eventId` | UUID string | Unique id of this event. Consumers use it to **ignore duplicates** |
| `eventType` | string | What happened, in past tense, PascalCase: `RouteCreated`, `AircraftStatusChanged` |
| `timestamp` | ISO-8601 string, UTC | When the event was created, e.g. `2026-11-10T14:03:21.512Z` |
| `sourceService` | string | Producing service = its `spring.application.name`, e.g. `flightroutes` |
| `sourceInstance` | string | Producing replica = its `aisafe.instance-id`, e.g. `flightroutes-1` |
| `aggregateId` | string | Id of the entity the event is about: route id, registration, IATA code, ... |
| `payload` | object | Event data. Defined and documented by the producer |

```json
{
  "eventId": "5b0f6c1e-2a4b-4f7e-9d6a-1c2b3d4e5f60",
  "eventType": "RouteCreated",
  "timestamp": "2026-11-10T14:03:21.512Z",
  "sourceService": "flightroutes",
  "sourceInstance": "flightroutes-1",
  "aggregateId": "8c1d2f9e-4b7a-4e43-9f0e-2d6a1b3c5e77",
  "payload": {
    "routeId": "8c1d2f9e-4b7a-4e43-9f0e-2d6a1b3c5e77",
    "originIata": "OPO", "destinationIata": "LIS",
    "distance": 274.0, "minRange": 400.0, "minCapacity": 120, "estimatedFlightTime": 55,
    "status": "ACTIVE", "version": 0,
    "history": [ { "changeDate": "2026-11-10T14:03:21.4", "description": "Route created.",
                   "newMinRange": 400.0, "newMinCapacity": 120, "newEstimatedFlightTime": 55, "newStatus": "ACTIVE" } ]
  }
}
```

Rules:
- **You never fill the envelope fields by hand.** `EventPublisher.publish(type, key, id, payload)` builds it. A producer that must apply its own event before publishing it (Flight Routes, see [its L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica-2)) builds it with `IntegrationEvent.create(...)` and publishes that same instance with `EventPublisher.publish(event, routingKey)`, so the `eventId` stays the same.
- **Payloads carry state, not just ids** ("state-carrying events"): put in the payload everything a consumer needs, so it never has to call you back over HTTP. Every payload carries the entity's `@Version` as `version`.
- **Tolerant reader:** consumers ignore fields they do not know. You may **add** payload fields at any time. **Renaming or removing** a field breaks consumers: agree on it with them first.
- The AMQP message also has `message_id` = `eventId`, `type` = `eventType`, `app_id` = `sourceService`, persistent delivery mode and, if the event comes from an HTTP request, the header `X-Correlation-Id`, so the logs of producer and consumer can be matched.
- JSON uses Jackson 3 (Spring Boot 4). `java.time` support is built into Jackson 3, so the Jackson 2 `JavaTimeModule` is not needed. Dates are written as ISO strings, never as numbers (`EventMessageConverters`).


<a id="sec-9-2-exchanges-routing-keys-and-queues"></a>

##### 9.2 Exchanges, routing keys and queues

Names are built by `MessagingNames` (`common`). Name parts are lower case, digits and `-`, with **no dots**, because dots separate the parts.

| Object | Rule | Example |
|---|---|---|
| Events exchange: **topic**, durable. One per **producing** service | `aisafe.<service>.events` | `aisafe.flightroutes.events` |
| Routing key | `<aggregate>.<action>` | `route.created`, `scheduled-flight.created` |
| Queue: durable, non-exclusive, not auto-delete. One per **consuming instance** per source service | `<instanceId>.<sourceService>` | `flightroutes-2.flightroutes` (replica 2 of Flight Routes, reading Flight Routes' events) |
| Dead-letter exchange: direct, durable, **shared** | `aisafe.dlx` | `aisafe.dlx` |
| Dead-letter queue (DLQ): one per consumer queue, bound to `aisafe.dlx` with the queue name as routing key | `<instanceId>.<sourceService>.dlq` | `flightroutes-2.flightroutes.dlq` |

`<instanceId>` is the replica's `aisafe.instance-id` exactly as configured (`flightroutes-2`). It already contains the consuming service name, so the queue name says "who reads" (`flightroutes-2`) and "whose events" (`flightroutes`). Consequences of "one queue per instance":
- **Every replica receives every matching event** (each has its own copy in its own queue). This is what each replica needs to keep its own copy of the data in its own database.
- If a replica is down, its events **wait in its queue** and are processed when it comes back.
- Queues are **not** shared by the replicas of a service (that would be the "competing consumers" pattern, where each event goes to only one replica).

Binding patterns (topic syntax): `*` = exactly one word, `#` = zero or more words. `route.*` = every route event; `scheduled-flight.created` = only that one; `#` = everything from that exchange.

| Exchange (topic, durable) | Publisher | Routing keys | Queue per consuming instance |
|---|---|---|---|
| `aisafe.flightroutes.events` | Flight Routes (owner replica of the entity) | `route.created`, `route.updated`, `scheduled-flight.created`, `scheduled-flight.status-changed` (reserved) | `<instanceId>.flightroutes`, e.g. `flightroutes-2.flightroutes`, `airports-1.flightroutes`, `aircraftmanagement-1.flightroutes`, `maintenance-1.flightroutes` |
| `aisafe.aircraftmanagement.events` | Aircraft Management (owner replica of the entity; **implemented**) | `aircraft.registered`, `aircraft.status-changed`, `aircraft-model.created`, `aircraft-model.updated`; `aircraft-sync.requested` (internal to Aircraft Management, see 9.4) | `<instanceId>.aircraftmanagement`, e.g. `aircraftmanagement-2.aircraftmanagement` (implemented), `flightroutes-1.aircraftmanagement` (when enabled), `maintenance-1.aircraftmanagement` (**implemented**) |
| `aisafe.airports.events` | Airports (owner replica of the airport) — **implemented** | `airport.created`, `airport.updated`, `airport.status-changed`; `airport-sync.requested` (internal to Airports, see 9.4) | `<instanceId>.airports`, e.g. `airports-2.airports`, `flightroutes-1.airports` |
| `aisafe.maintenance.events` | Maintenance (owner replica of the record/template) — **implemented** | `maintenance-template.created`, `maintenance-record.created`, `maintenance-record.categorized`, `maintenance-record.completed`; `maintenance-sync.requested` (internal to Maintenance) | `<instanceId>.maintenance`, e.g. `maintenance-2.maintenance` |
| `aisafe.dlx` (direct, shared) | the broker (dead-lettering) | the consumer queue name | `<queue>.dlq` |

Picture for Flight Routes with 3 replicas:

```text
                         route.created / route.updated / scheduled-flight.created
flightroutes-N ──publish──▶ [aisafe.flightroutes.events] (topic)
                                 │ route.*, scheduled-flight.*   (same bindings on each queue)
                                 ▼                       ▼                       ▼
             flightroutes-1.flightroutes   flightroutes-2.flightroutes   flightroutes-3.flightroutes
                 │ rejected after retries
                 ▼
            [aisafe.dlx] ──▶ flightroutes-1.flightroutes.dlq
```

A service that wants route events (e.g. Airports) **adds its own queues** (`airports-1.flightroutes`, ...) bound to the same exchange. The producer does not change.


<a id="sec-9-3-events-published-by-flight-routes"></a>

##### 9.3 Events published by Flight Routes

Published today, on `aisafe.flightroutes.events`, after the commit, only by the replica that **owns** the entity (other replicas forward commands to it), so the events of one entity come from one producer, in order.

| `eventType` | Routing key | Published when | Payload (record) | Consumers (status) |
|---|---|---|---|---|
| `RouteCreated` | `route.created` | US110 `POST /api/routes` (and demo bootstrap), by the replica that stored the route (its owner) | `RouteEventPayload`: `routeId`, `originIata`, `destinationIata`, `distance` (km), `minRange` (km), `minCapacity`, `estimatedFlightTime` (min), `status` (`ACTIVE`/`INACTIVE`), `version`, `history[]` (`changeDate`, `description`, `previous*`/`new*` of the attributes that changed) | Flight Routes replicas: `REPLICATED_ROUTE` (**implemented**). Airports: `KNOWN_ROUTE`, count per airport, replaces B5 (**implemented**). Aircraft Management: `KNOWN_ROUTE`, replaces B6 (**implemented**) |
| `RouteUpdated` | `route.updated` | US112 `PATCH /api/routes/{id}` (details or `ACTIVE`/`INACTIVE`), by the **owner** | same | same |
| `ScheduledFlightCreated` | `scheduled-flight.created` | US212 `POST /api/scheduled-flights` (and demo bootstrap), by the replica that stored the flight | `ScheduledFlightEventPayload`: `flightId`, `aircraftRegistration`, `routeId`, `originIata`, `destinationIata`, `estimatedFlightTime` (min, copied from the route), `date` (`yyyy-MM-dd`), `time` (`HH:mm:ss`), `status`, `version` | Flight Routes replicas: `REPLICATED_SCHEDULED_FLIGHT` (**implemented**). Aircraft Management: `KNOWN_SCHEDULED_FLIGHT`, minutes per aircraft, replaces B4b (**implemented**). Maintenance: `KNOWN_SCHEDULED_FLIGHT`, flight hours of US222, replaces the hours of B3d (**implemented**) |
| `ScheduledFlightStatusChanged` | `scheduled-flight.status-changed` | **reserved**: the API cannot change a flight's status yet. The read model already applies it | same | same |

There is **no `RouteDeleted`**: routes are never deleted. Deactivating a route is a `RouteUpdated` with `status = "INACTIVE"`. Code: `flightroutes/.../events/RouteEvents.java`, `RouteEventPayload.java`, `ScheduledFlightEvents.java`, `ScheduledFlightEventPayload.java`.


<a id="sec-9-4-events-expected-from-the-other-services"></a>

##### 9.4 Events expected from the other services

**Airports and Aircraft Management publish their events (implemented).** Both publish only from the owner replica, after the commit, and synchronise the read models at startup (a starting replica republishes what it owns and asks the others to do the same: `AirportSyncRequested` / `AircraftSyncRequested`). Flight Routes already has the consumer: queues `<instanceId>.aircraftmanagement` and `<instanceId>.airports`, projections into `KNOWN_AIRCRAFT`, `KNOWN_AIRCRAFT_MODEL` and `KNOWN_AIRPORT`, and lookups that use them before HTTP. It is **off** by default and switched on with `AISAFE_EXTERNAL_EVENTS=true` (`aisafe.flightroutes.external-events.enabled`). It then uses the local copy first and falls back to HTTP for an entity it has not seen yet, so switching it on never makes a request fail. While off, bridges B1 and B2 stay synchronous HTTP. Code: `flightroutes/.../events/external/`, `query/external/`, `infrastructure/messaging/ExternalEventsMessagingConfiguration.java`, test `ExternalEventsScaffoldingTest.java`.

| Producer → exchange | `eventType` | Routing key | When | Payload (all fields required unless marked) | Consumers (status) |
|---|---|---|---|---|---|
| Aircraft Management → `aisafe.aircraftmanagement.events` | `AircraftRegistered` | `aircraft.registered` | US101/US102 aircraft registered | `registrationNumber`, `modelName`, `seatingCapacity`, `status` (`AVAILABLE`, `IN_FLIGHT`, `UNDER_MAINTENANCE`, `INACTIVE`), `version` | Aircraft Management replicas: `REPLICATED_AIRCRAFT` (**implemented**). Flight Routes: `KNOWN_AIRCRAFT`, replaces B1a (**consumer ready, off**). Maintenance: `KNOWN_AIRCRAFT`, replaces B3a and the fleet of B3d (**implemented**; reads `manufacturingDate`). Extra payload field: `manufacturingDate` |
| | `AircraftStatusChanged` | `aircraft.status-changed` | US105 status changed, including the change requested by Maintenance (B3b) | same fields; `modelName` and `seatingCapacity` may be omitted (null keeps the stored value) | same |
| | `AircraftModelCreated` | `aircraft-model.created` | US101 aircraft model registered | `modelName`, `maximumRange` (km), `version`; extra: `manufacturer`, `seatingCapacity`, `fuelCapacity`, `cruisingSpeed` | Aircraft Management replicas: `REPLICATED_AIRCRAFT_MODEL` (**implemented**). Flight Routes: `KNOWN_AIRCRAFT_MODEL`, replaces B1b (**consumer ready, off**). Maintenance: `KNOWN_AIRCRAFT_MODEL`, replaces B3c (**implemented**) |
| | `AircraftModelUpdated` (**added in Assignment 2**) | `aircraft-model.updated` | US201 specifications updated (e.g. `maximumRange`) | same as `AircraftModelCreated` | Aircraft Management replicas (**implemented**). Flight Routes: `KNOWN_AIRCRAFT_MODEL` (**consumer updated**, it was bound to `aircraft-model.*` already) |
| Airports → `aisafe.airports.events` | `AirportCreated` | `airport.created` | US107 airport registered | `iataCode`, `latitude`, `longitude`, `status` (`OPERATIONAL`, `CLOSED`, `UNDER_MAINTENANCE`), `version` | Airports replicas: `REPLICATED_AIRPORT` (**implemented**). Flight Routes: `KNOWN_AIRPORT`, replaces B2 (consumer ready, switch on with `AISAFE_EXTERNAL_EVENTS=true`) |
| | `AirportUpdated` | `airport.updated` | airport details updated | same | same |
| | `AirportStatusChanged` | `airport.status-changed` | operational status changed | same; `latitude`/`longitude` may be omitted | same |

`aggregateId` = `registrationNumber`, `modelName` or `iataCode`. `version` = the entity's `@Version` (older events are ignored).

**Airports — extra fields and the synchronisation message.** The Airports payload (`AirportEventPayload`) carries the **full state** of the airport, not only the fields above: `name`, `city`, `country`, `region`, `timezone`, `runways[]` (`name`, `lengthMeters`, `orientation`, `surface`), `certifiedModels`, `terminals`, `gates`, `services`, `photoUrls`, `operationalHours`, `contactEmail`, `contactPhone` (tolerant readers ignore them). `AirportCertificationAdded` was not needed: a certification (US106a) and a details update (US208) are `AirportUpdated`. Internally, a starting replica publishes `AirportSyncRequested` (routing key `airport-sync.requested`, payload `{requestedBy}`); the other Airports replicas answer by republishing their airports as `AirportUpdated`. Its routing key does not match `airport.*`, so it never reaches other services.

**Maintenance — events it publishes (implemented).** Published on `aisafe.maintenance.events` by the replica that owns the entity, after the commit, with the full state (`MaintenanceRecordEventPayload`: `recordId`, `aircraftRegistration`, `aircraftModel`, `templateId`, `templateName`, `templateType`, `description`, `startDate`, `expectedDurationMinutes`, `checklist`, `component`, `status`, `completionDate`, `completionNotes`, `cost`, `actualDurationMinutes`, `aircraftFlightHours`, `version`; `MaintenanceTemplateEventPayload`: `templateId`, `name`, `type`, `applicableModels`, `checklist`, `flightHoursInterval`, `calendarDaysInterval`, `version`).

| `eventType` | Routing key | When | Consumers |
|---|---|---|---|
| `MaintenanceTemplateCreated` | `maintenance-template.created` | US115 template created; reference templates (WP#0A) at start-up | every Maintenance replica: `REPLICATED_MAINTENANCE_TEMPLATE` |
| `MaintenanceRecordCreated` | `maintenance-record.created` | US115 record created (after B3b succeeded) | every Maintenance replica: `REPLICATED_MAINTENANCE_RECORD` |
| `MaintenanceRecordCategorized` | `maintenance-record.categorized` | US217, on the owner | same |
| `MaintenanceRecordCompleted` | `maintenance-record.completed` | US119, on the owner | same |
| `MaintenanceSyncRequested` | `maintenance-sync.requested` | a replica starts (payload `{requestedBy}`); the others republish what they own | Maintenance replicas only (does not match `maintenance-record.*`) |


<a id="sec-9-5-how-to-publish-and-consume-events"></a>

##### 9.5 How to publish and consume events

**Common steps (publisher and consumer).**

1. **Dependency** (`code/<service>/pom.xml`). `common` declares AMQP as *optional*, so add it yourself:

   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-amqp</artifactId>
   </dependency>
   ```

2. **Configuration** (`code/<service>/src/main/resources/application.properties`). Copy this block as is:

   ```properties
   aisafe.messaging.enabled=${AISAFE_MESSAGING_ENABLED:true}
   spring.rabbitmq.host=${RABBITMQ_HOST:localhost}
   spring.rabbitmq.port=${RABBITMQ_PORT:5672}
   spring.rabbitmq.username=${RABBITMQ_USER:}
   spring.rabbitmq.password=${RABBITMQ_PASSWORD:}
   spring.rabbitmq.publisher-confirm-type=simple
   aisafe.messaging.max-attempts=3
   aisafe.messaging.initial-interval=500ms
   aisafe.messaging.multiplier=2.0
   aisafe.messaging.max-interval=5s
   management.health.rabbit.enabled=${aisafe.messaging.enabled}
   # RabbitMQ only in READINESS: a replica whose broker is down stays live and keeps serving HTTP
   management.endpoint.health.probes.enabled=true
   management.endpoint.health.validate-group-membership=false
   management.endpoint.health.group.liveness.include=livenessState,ping
   management.endpoint.health.group.readiness.include=readinessState,rabbit
   ```

   With this block the common library declares your exchange `aisafe.<spring.application.name>.events` at startup and gives you an `EventPublisher` bean. `scripts/start-all.*` waits for `/actuator/health/liveness` (and falls back to `/actuator/health` for services without the probe groups).

3. **Keep your existing tests broker-free.** Create `src/test/resources/config/application.properties` with `aisafe.messaging.enabled=false`. Spring Boot loads `config/application.properties` *on top of* your main file (it does not replace it), so only this key changes in tests.

**Publish: raise an in-process event inside your transaction and publish it AFTER the commit.** Publishing inside the transaction could announce a change that is then rolled back.

```java
// 1) In your write service (already @Transactional): raise an in-process Spring event.
//    With messaging off nobody listens to it, so this is always safe.
@Service
@RequiredArgsConstructor
public class UpdateAircraftStatusService {
    private final ApplicationEventPublisher events;
    // ...
    @Transactional
    public AircraftDTO updateStatus(String registration, String newStatus) {
        Aircraft saved = repository.saveAndFlush(aircraft);       // flush: the version is final
        events.publishEvent(new AircraftStatusChanged(saved));   // your own small record
        return assembler.toDTO(saved);
    }
}

// 2) After the commit, turn it into an integration event.
@Component
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class AircraftIntegrationEventPublisher {
    private final EventPublisher eventPublisher;   // from common

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(AircraftStatusChanged change) {
        Aircraft a = change.aircraft();
        try {
            eventPublisher.publish(
                    "AircraftStatusChanged",                                  // eventType
                    MessagingNames.routingKey("aircraft", "status-changed"),  // aircraft.status-changed
                    a.getRegistrationNumber(),                                // aggregateId
                    new AircraftEventPayload(a.getRegistrationNumber(), a.getModelName(),
                            a.getSeatingCapacity(), a.getStatus().name(), a.getVersion()));   // payload (a record)
        } catch (AmqpException e) {
            log.error("Aircraft {} saved but the event could not be published: {}", a.getRegistrationNumber(), e.getMessage());
        }
    }
}
```

If your service also keeps its **own** read model (CQRS, like Flight Routes), use the Flight Routes variant instead: `command/FlightRoutesEventEmitter` builds the event, applies it to the local read model in the same transaction, and `command/IntegrationEventRelay` publishes it after the commit.

Publisher checklist:
- [ ] `eventType` in past tense (`...Created`, `...Updated`, `...StatusChanged`).
- [ ] Routing key via `MessagingNames.routingKey(aggregate, action)`.
- [ ] Payload is a Java `record` with the full state and a `version` (your entity's `@Version`), so consumers can drop stale events.
- [ ] Publish only from the replica that **owns** the entity (where the write happened), never from a replica that forwarded the command.
- [ ] Add the event to section 9.3/9.4 of this document and to your L3 document, and tell the consumers.

**Consume, step 1: subscribe this instance.** This declares your queue, its DLQ and the bindings:

```java
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
public class MessagingConfiguration {

    /** Queue <instanceId>.flightroutes (e.g. airports-1.flightroutes), bound to route.created and route.updated. */
    @Bean
    public EventSubscription flightRoutesEvents(MessagingTopology topology) {
        return topology.subscribe("flightroutes", "route.*");
    }
}
```

**Consume, step 2: declare the payload you need** as a record with only the fields you read. Extra fields in the JSON are ignored:

```java
public record RoutePayload(String routeId, String originIata, String destinationIata, String status, Long version) { }
```

**Consume, step 3: listen and apply idempotently, in one transaction.**

```java
@Component
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class RouteEventsListener {
    private final RouteCountProjection projection;

    // The bean name of step 1 + ".queueName"
    @RabbitListener(queues = "#{flightRoutesEvents.queueName}")
    public void on(IntegrationEvent<RoutePayload> event) {   // the generic type is resolved from this signature
        projection.apply(event);
    }
}

@Service
public class RouteCountProjection {
    private final IdempotentEventHandler idempotent;
    // + your repositories

    public RouteCountProjection(ProcessedEventStore processedEvents /* , repositories */) {
        this.idempotent = new IdempotentEventHandler(processedEvents);
    }

    @Transactional   // the change and the "already processed" record commit together
    public void apply(IntegrationEvent<RoutePayload> event) {
        idempotent.handle(event, e -> {
            switch (e.eventType()) {
                case "RouteCreated", "RouteUpdated" -> upsert(e.payload());   // insert or update by id, unless older version
                default -> { }                                                // unknown type: ignore
            }
        });
    }
}
```

If one queue carries **several payload types** (all the events of one producer), receive `IntegrationEvent<tools.jackson.databind.JsonNode>` and convert the payload by `eventType` (`FlightRoutesEventRouter.withPayload` in Flight Routes).

**Consume, step 4 (recommended): remember processed events in your database.** The default `ProcessedEventStore` is in memory. With a JPA implementation the "event applied" and "event id recorded" steps share one transaction. Copy `flightroutes/.../infrastructure/messaging/ProcessedEvent.java`, `ProcessedEventRepository.java` and `JpaProcessedEventStore.java` (3 small classes). Declaring it as a `@Component` replaces the in-memory default.

Rules for handlers:
- **Return normally = success.** The message is acknowledged (ack) only after your method returns.
- **Throw = failure.** The message is retried (`aisafe.messaging.max-attempts`, default 3, with back-off) and then moved to your DLQ. Do not catch and hide exceptions you cannot handle.
- **Be idempotent anyway:** use upserts by id. Use `version` to ignore events older than what you already have (`ReplicatedRoute.isNewerThan` in Flight Routes).
- **Unknown `eventType`: ignore it** (log it). Producers may add event types.
- **Your own events:** with one queue per instance, a service that subscribes to its own exchange also receives the events it published. Flight Routes has already applied them (same `eventId`), so they are skipped as duplicates.
- Do not call other services over HTTP inside a handler. If you need their data, subscribe to their events.

Reference: `flightroutes/.../infrastructure/messaging/FlightRoutesMessagingConfiguration.java`, `query/FlightRoutesEventsListener.java`, `query/FlightRoutesEventRouter.java`, `query/RouteProjection.java`, `query/ScheduledFlightProjection.java`. Do not override the reliability settings of `common` (`EventMessagingAutoConfiguration`, `ConsumerRetry`, `EventSubscription`) per service without telling the team.


<a id="sec-9-6-status-of-every-bridge"></a>

##### 9.6 Status of every bridge

| Bridge | Assignment 2 status | Why / what is missing |
|---|---|---|
| B1a, B1b (Flight Routes → Aircraft Management) | `HTTP` (events available; Flight Routes' consumer off by default) | Aircraft Management **publishes** `AircraftRegistered`, `AircraftStatusChanged`, `AircraftModelCreated` and `AircraftModelUpdated` with the agreed payloads. Flight Routes' consumer (`KNOWN_AIRCRAFT`, `KNOWN_AIRCRAFT_MODEL`) is switched on with `AISAFE_EXTERNAL_EVENTS=true`. Note: then US212 checks availability on Flight Routes' copy; Aircraft Management stays the source of truth (an aircraft that went `UNDER_MAINTENANCE` a few ms earlier can still be scheduled, see section 9.7). |
| B2 (Flight Routes → Airports) | `EVENT-BASED available` | Airports publishes `AirportCreated`, `AirportUpdated`, `AirportStatusChanged` (full state, including `latitude`, `longitude`, `status`, `version`). Flight Routes switches its `KNOWN_AIRPORT` consumer on with `AISAFE_EXTERNAL_EVENTS=true`; airports registered before its queue existed are re-announced by Airports' startup synchronisation (`AirportUpdated`). |
| B3a, B3c (Maintenance → Aircraft Management) | **`EVENT-BASED`** (implemented) | Maintenance consumes `aircraft.*` and `aircraft-model.*` (queue `<instanceId>.aircraftmanagement`) into `KNOWN_AIRCRAFT` / `KNOWN_AIRCRAFT_MODEL` and reads them first (`FleetDirectory`). HTTP only for an entity not received yet (it is then remembered), so switching to events never makes a request fail. |
| B3b (Maintenance → Aircraft Management, status change) | `HTTP (kept)` | It is a **command** on Aircraft Management's aggregate with an immediate answer (409 if the transition is invalid, e.g. `IN_FLIGHT` → `UNDER_MAINTENANCE`) and a compensation on rollback (Q7). An event would make the outcome asynchronous and lose that answer. Aircraft Management then publishes `AircraftStatusChanged`, so the *effect* reaches everyone by event. |
| B3d (Maintenance → Aircraft Management, fleet and hours) | **`EVENT-BASED`** (implemented) | Fleet from `KNOWN_AIRCRAFT` (seeded once over HTTP on the first US222 of a replica, then kept by events); flight hours from Flight Routes' `ScheduledFlightCreated` (queue `<instanceId>.flightroutes`) summed per aircraft in `KNOWN_SCHEDULED_FLIGHT`; while no flight event was received, the hours are asked to Aircraft Management (it has them all, see 9.7). |
| B4a (→ Flight Routes, operational hours page) | `HTTP (provider uses read model)` | No consumer; answered from `REPLICATED_SCHEDULED_FLIGHT`. |
| B4b (Aircraft Management → Flight Routes, minutes per aircraft) | **`EVENT-BASED`** (implemented) | Aircraft Management consumes `ScheduledFlightCreated` (queue `<instanceId>.flightroutes`) into `KNOWN_SCHEDULED_FLIGHT` and sums `estimatedFlightTime` per `aircraftRegistration` (`FlightMinutesService`). The Flight Routes endpoint still exists, with no consumer. |
| B5 (Airports → Flight Routes, routes per airport) | `EVENT-BASED` (**implemented**) | Airports counts `originIata`/`destinationIata` of `RouteCreated`/`RouteUpdated` in `KNOWN_ROUTE` (upsert by `routeId`, so duplicates never count twice). Limitation: routes published before the queue `airports-N.flightroutes` existed are not received (Flight Routes has no replay). |
| B6 (Aircraft Management → Flight Routes, compatible routes) | **`EVENT-BASED`** (implemented) | Aircraft Management keeps the routes (`status`, `minRange`, `minCapacity`, ...) from `RouteCreated`/`RouteUpdated` in `KNOWN_ROUTE` and applies the same filter locally (`FindCompatibleRoutesService`). The Flight Routes endpoint still exists, with no consumer. |


<a id="sec-9-7-consistency-of-the-event-based-bridges"></a>

##### 9.7 Consistency of the event-based bridges

A consumer that decides on its local copy decides on data that may be **milliseconds old**. Where that matters, the **owner re-validates**:
- US212 (scheduling) on Flight Routes' copy of an aircraft: if Aircraft Management has just set it `UNDER_MAINTENANCE`, the flight can still be accepted. Accepted risk for the assignment; the fix is a compensation (Flight Routes consuming `AircraftStatusChanged` and flagging the future flights of that aircraft, or Maintenance refusing to start while flights are scheduled).
- Counts and statistics (B4b, B5) are informative: a slightly stale value is acceptable.
- Maintenance US115 on its copy of an aircraft (`KNOWN_AIRCRAFT`): the copy gives the model (template applicability), but the status change is the B3b **command**, validated by Aircraft Management (the owner): an aircraft that went `IN_FLIGHT` a few ms earlier is refused with `409` and nothing is saved.
- Maintenance US222 (fleet and flight hours from its copies) is informative, like the statistics above. Flights scheduled before Maintenance's queue `<instanceId>.flightroutes` existed are not in its copy (Flight Routes has no replay); while no flight event was received at all, Maintenance asks Aircraft Management for the hours.


<a id="sec-10-assignment-3-saga-messages-maintenance"></a>

#### 10. Assignment 3 — saga messages (Maintenance)

Step **T3a** of the SFO saga ("no maintenance due within the window", the Maintenance half of T3 of Aircraft & Maintenance). Commands and replies go through RabbitMQ; the contract is published as JSON Schema + AsyncAPI in [5-scenarios/maintenance/contracts](5-scenarios/maintenance/contracts/maintenance-saga-asyncapi.yaml). Design and decisions: [Maintenance-Assignment3](#src-3-components-maintenance-maintenance-assignment3).

| | Contract |
|---|---|
| Exchange / routing key | `aisafe.saga.commands` (direct, durable) / `maintenance.verify-maintenance-window` |
| Queue | `maintenance.saga-commands` (durable, `x-single-active-consumer`, DLX `aisafe.dlx` → `maintenance.saga-commands.dlq`), declared by Maintenance |
| Command | `VerifyMaintenanceWindow`: `commandId` (idempotency key), `sagaId`, `aircraftRegistration`, `windowStart`, `windowEnd` (ISO-8601 instants, UTC) required; `commandType`, `schemaVersion`, `sagaType`, `step`, `issuedAt`, `replyTo` optional |
| AMQP properties of the command | `reply_to` (queue of the orchestrator), `correlation_id`; headers `x-saga-id`, `traceparent` (W3C), `X-Correlation-Id` |
| Reply | to the default exchange with routing key = `reply_to` (fallback `flightoperations.saga-replies`), same `correlation_id`, headers `x-saga-id`, `x-saga-step`, `traceparent`, `X-Correlation-Id` |
| Reply body | `MaintenanceWindowVerified` (`outcome = SUCCESS`) / `MaintenanceWindowRejected` (`outcome = FAILURE`, `reason` ∈ `ONGOING_MAINTENANCE`, `MAINTENANCE_DUE`, `UNKNOWN_AIRCRAFT`, `INVALID_COMMAND`, `findings[] {type, reference, description}`), `commandId`, `sagaId`, `step`, `respondedBy`, `respondedAt`, `schemaVersion = 1` |
| Guarantees | at-least-once; the same `commandId` is processed once and always gets the same reply; replies are persistent and confirmed; the orchestrator keeps the first reply per `(sagaId, step)` |
| Query equivalent | `GET /api/v3/maintenance-windows/{registration}?from=&to=` (HTTP, for planners; the saga uses the broker) |

<div style="page-break-before: always;"></div>

<a id="sec-part-ii-shared-infrastructure-common"></a>

# Part II — Shared infrastructure (`common`)

<a id="sec-c4-level-3-components"></a>

## C4 Level 3 — Components

<a id="src-3-components-common-common-components"></a>

*Source: docs/3-components/common/Common-Components.md*


<a id="sec-c4-level-3-common-library-components"></a>

### C4 Level 3 — common library: Components

> The `common` library is **not a container**: it is embedded in every service container and auto-configured by Spring Boot (`META-INF/spring/...AutoConfiguration.imports`). It gives every service the same security, peer forwarding, resilience and messaging behaviour ([L2 §3](#sec-3-distribution-design-decisions)).
> Lower level: [L4 Code](#src-4-code-common-common-code)

![C4-L3-Common-Components](3-components/common/svg/C4-L3-Common-Components.svg)


<a id="sec-components"></a>

#### Components

| Component | Classes | Responsibility | How a service uses it |
|---|---|---|---|
| **CorrelationIdFilter** | `observability.CorrelationIdFilter` | Assigns/propagates `X-Correlation-Id`; puts it and the instance id in the log MDC | automatic |
| **AuditLogFilter** | `observability.AuditLogFilter` | One `AUDIT` log line per request (user, roles, method, path, status, source, duration) | automatic |
| **ServiceKeyFilter** | `security.ServiceKeyFilter` | Inter-service authentication with `X-Service-Key`: `401` for a peer request (`X-Peer-Hops`) without key, for a request to a **service-only path** without key (`{"error":"This endpoint is only available to AISafe services."}`) and for any wrong key; `400` for `X-Peer-Hops > 1`. With a valid key the request continues to the JWT and role checks | set `aisafe.security.service-key` (same in every service); list the endpoints that only other services may call in `aisafe.security.service-only-paths` (Ant patterns, default empty) |
| **JWT security** | `security.JwtAuthenticationFilter`, `JwtTokenProvider`, `JwtSecurityAutoConfiguration`, `AuthorizationRules` | Stateless JWT authentication; security filter chain (public `/actuator/health`, Swagger, `/h2-console`, `/auth/dev-token`); per-service access rules, then `anyRequest().authenticated()` | implement a `<Service>AuthorizationRules` bean that lists **only its own endpoints** and **never calls `anyRequest()`** (`common` adds it; if a rule calls it, the service does not start and the message names the class) |
| **DevTokenController** | `security.DevTokenController` | `POST /auth/dev-token` for tests (dev only) | `aisafe.security.dev-token.enabled=true` |
| **PeerClient** | `peers.PeerClient`, `PeerResult` | `findFirst`, `collect`/`collectList`, `forwardToOwner` on the replicas of the same service | inject `PeerClient`; set `aisafe.peers.urls` |
| **ReplicatedServiceClient** | `remote.ReplicatedServiceClient(Factory)`, `RemoteServiceUnavailableException` | Round-robin + failover over the replicas of another service; `503` if none answers | `factory.create("Airports", urls)` |
| **ResilientExecutor** | `resilience.ResilientExecutor`, `CircuitBreaker`, `CircuitBreakerRegistry` | Retry with exponential backoff; circuit breaker per target | used by the two clients above |
| **Inter-service RestClient** | `http.HttpClientFactory`, `InterServiceHeadersInterceptor`, `OutboundHeaders`, `AisafeHeaders` | Timeouts, TLS truststore, propagation of JWT / correlation id; adds `X-Service-Key` to **every** inter-service and peer call | bean `interServiceRestClient` (used by `PeerClient` and every `ReplicatedServiceClient`) |
| **Messaging (AMQP)** | `messaging.EventPublisher`, `IntegrationEvent`, `MessagingNames`, `MessagingTopology`, `EventSubscription`, `EventMessagingAutoConfiguration`, `EventMessageConverters`, `ConsumerRetry`, `IdempotentEventHandler`, `ProcessedEventStore` (+ `InMemoryProcessedEventStore`) | Event envelope; exchange `aisafe.<service>.events`; queue per consuming instance `<instanceId>.<sourceService>` + DLQ `<queue>.dlq` on `aisafe.dlx`; publisher confirms; ack after processing, bounded retry with back-off, then dead-letter; duplicate detection by eventId. Only active with `aisafe.messaging.enabled=true` | add `spring-boot-starter-amqp`, the configuration block and `EventSubscription` beans ([Integration-Contracts §9.5](#sec-9-5-how-to-publish-and-consume-events)); inject `EventPublisher`; optionally replace `ProcessedEventStore` with a JPA one |
| **PeersHealthIndicator** | `peers.PeersHealthIndicator` | `peers` component of `/actuator/health` with the circuit state of each target | automatic |
| **Configuration** | `config.AisafeProperties` | All `aisafe.*` properties (peers, timeouts, retry, circuit breaker, security — `service-key`, `service-only-paths`, `dev-token.enabled` —, TLS, messaging — `enabled`, `max-attempts`, back-off, `confirm-timeout`) | `application*.properties` |


<a id="sec-request-pipeline-order-of-the-filters"></a>

#### Request pipeline (order of the filters)

`CorrelationIdFilter` → `AuditLogFilter` → `ServiceKeyFilter` → `JwtAuthenticationFilter` → authorization rules → controller.


<a id="sec-usage-examples"></a>

#### Usage examples

How to call another service, answer with the data of all replicas and forward commands to the owner (which `common` API to use in each situation, with the reference implementation in Flight Routes): [Integration-Contracts §5](#sec-5-intra-service-peer-protocol-replicas-of-the-same-service). Checklist for a service that provides an endpoint (including service-only paths and the `AuthorizationRules` rule): [Integration-Contracts §6](#sec-6-checklist-for-a-provider-implementing-a-contract).

Example of the per-service configuration (Flight Routes, `application.properties`):

```properties
aisafe.security.service-key=${AISAFE_SERVICE_KEY:dev-only-service-key-aisafe-2026}
aisafe.security.service-only-paths=/api/routes/statistics/count-by-airport,\
  /api/routes/compatible,\
  /api/scheduled-flights/statistics/minutes-by-aircraft,\
  /api/scheduled-flights/operational-hours,\
  /api/scheduled-flights/statistics/usage-by-route
```

<a id="sec-c4-level-4-code"></a>

## C4 Level 4 — Code

<a id="src-4-code-common-common-code"></a>

*Source: docs/4-code/common/Common-Code.md*


<a id="sec-c4-level-4-common-library-code"></a>

### C4 Level 4 — common library: Code

> Classes behind the [common components](#src-3-components-common-common-components). Source: [code/common/src/main/java/isep/sidis/common](../code/common/src/main/java/isep/sidis/common)

![Common-CD-Distribution](4-code/common/svg/Common-CD-Distribution.svg)


<a id="sec-key-classes"></a>

#### Key classes

| Class | Key behaviour |
|---|---|
| [`PeerClient`](../code/common/src/main/java/isep/sidis/common/peers/PeerClient.java) | `shouldForward()` is false when there are no peers or the current request has `X-Peer-Hops`. `findFirst` sends the GET to all peers on virtual threads and completes with the first `200` (404 = "not mine"). `collect` waits for every peer (bounded by `aggregation-timeout`) and counts failures. `forwardToOwner` tries the peers one by one until one accepts the command; a 4xx from the owner becomes a `ResponseStatusException` with the same status. On any failed peer it sets `X-Partial-Response` / `X-Unavailable-Peers`. Copies the MDC (correlation id) to the worker threads. |
| [`ResilientExecutor`](../code/common/src/main/java/isep/sidis/common/resilience/ResilientExecutor.java) | `execute(target, call)`: fails fast with `CircuitOpenException` when the circuit is open; retries transient failures (`ResourceAccessException`, `HttpServerErrorException`) with exponential backoff; a 4xx counts as success for the breaker and is not retried. |
| [`CircuitBreaker`](../code/common/src/main/java/isep/sidis/common/resilience/CircuitBreaker.java) | CLOSED → OPEN after `failureThreshold` consecutive failures; OPEN → HALF_OPEN after `openDuration`; HALF_OPEN → CLOSED on success, → OPEN on failure. Thread-safe, clock injected for tests. |
| [`ReplicatedServiceClient`](../code/common/src/main/java/isep/sidis/common/remote/ReplicatedServiceClient.java) | `call((restClient, baseUrl) -> ...)`: round-robin start replica, failover to the next on transient failure, `RemoteServiceUnavailableException` when all fail. |
| [`ServiceKeyFilter`](../code/common/src/main/java/isep/sidis/common/security/ServiceKeyFilter.java) | Peer requests must carry a valid key (`401`); hop count must be 1 (`400`); requests to the **service-only paths** (`aisafe.security.service-only-paths`, parsed once with `PathPatternParser`; an invalid pattern fails at start-up) must carry the key (`401`). Paths are matched without the context path and with decoded segments, so encoded variants are also caught. Any key sent must match (constant-time comparison). |
| [`OutboundHeaders`](../code/common/src/main/java/isep/sidis/common/http/OutboundHeaders.java) | Captures `Authorization`, correlation id, service key and caller instance from the current request. |
| [`JwtSecurityAutoConfiguration`](../code/common/src/main/java/isep/sidis/common/security/JwtSecurityAutoConfiguration.java) | Security filter chain; public `/actuator/health`, `/swagger-ui/**`, `/h2-console/**`, `/auth/dev-token`; applies every `AuthorizationRules` bean and then `anyRequest().authenticated()`. After each bean it checks (with a matcher that never matches) that the bean did not call `anyRequest()`; if it did, start-up fails with `<class> must not call anyRequest(): ...`. |
| [`AuthorizationRules`](../code/common/src/main/java/isep/sidis/common/security/AuthorizationRules.java) | Interface implemented once per service (`<Service>AuthorizationRules`). Its Javadoc states the rule: list only the service's own endpoints, never call `anyRequest()`. |
| [`DistributedInfrastructureAutoConfiguration`](../code/common/src/main/java/isep/sidis/common/DistributedInfrastructureAutoConfiguration.java) | Creates the beans: registry, executor, RestClient, `PeerClient`, factory, correlation filter, health indicator. |
| [`AisafeProperties`](../code/common/src/main/java/isep/sidis/common/config/AisafeProperties.java) | All `aisafe.*` settings with defaults. |


<a id="sec-patterns"></a>

#### Patterns

Circuit Breaker, Retry with Exponential Backoff, Timeout, Scatter-Gather (aggregation), Load Balancer (client-side round-robin), Chain of Responsibility (servlet filters), Auto-configuration / Dependency Injection.


<a id="sec-tests"></a>

#### Tests

`CircuitBreakerTest`, `ResilientExecutorTest`, `PeerClientTest` (against fake HTTP replicas), `ServiceKeyFilterTest` (peer and service-only requests, wrong key, encoded paths, context path) and `AuthorizationRulesGuardTest` (a rules bean that calls `anyRequest()` stops the start-up with its class name) — 29 tests, see [Flight Routes scenarios §5](#sec-5-tests-3).

<div style="page-break-before: always;"></div>

<a id="sec-part-iii-services"></a>

# Part III — Services

<a id="sec-aircraft-management-wp1"></a>

## Aircraft Management (WP1)

**Owner:** Tiago Moreira (1240883) — WP1 Aircraft Management

<a id="src-3-components-aircraftmanagement-aircraftmanagement-component"></a>

*Source: docs/3-components/aircraftmanagement/AircraftManagement-Components.md*


<a id="sec-c4-level-3-aircraft-management-service-components"></a>

### C4 Level 3 — Aircraft Management Service: Components

> Zoom into the **Aircraft Management Service** container of [Level 2](#src-2-containers-containers): its major building blocks and how they collaborate. One replica is shown; the three replicas are identical.
> Lower levels: [L4 Code](#src-4-code-aircraftmanagement-aircraftmanagement-code) · [+1 Scenarios](#src-5-scenarios-aircraftmanagement-aircraftmanagement-scenarios)

![C4-L3-AircraftManagement-Components](3-components/aircraftmanagement/svg/C4-L3-AircraftManagement-Components.svg)


<a id="sec-1-container-summary"></a>

#### 1. Container summary

| Property | Value |
|---|---|
| Bounded context | *Fleet* — owns the `AircraftModel` and `Aircraft` aggregates (WP#1: US101–US105, US201, US203–US206) |
| Replicas | `aircraftmanagement-1` :8081, `aircraftmanagement-2` :8181, `aircraftmanagement-3` :8281 |
| Database | H2 **file** per replica: `code/data/aircraftManagementdb-1/2/3` — write model (owned rows), read models (rows of every replica), copies of Flight Routes data, processed event ids |
| Messaging | Publishes on `aisafe.aircraftmanagement.events`; consumes its own events from `<instanceId>.aircraftmanagement` and the route / scheduled-flight events of Flight Routes from `<instanceId>.flightroutes` ([Integration-Contracts §9](#sec-9-assignment-2-event-contracts); flow in section 6) |
| Source code | [code/aircraftmanagement](../code/aircraftmanagement) |
| API | `http://localhost:8081/swagger-ui.html` (any replica) |
| Supplies to other containers | Flight Routes: aircraft and model (B1a, B1b, HTTP); Maintenance: aircraft lookup, fleet and hours (B3a, B3c, B3d, HTTP) and status change (B3b, HTTP command). Events `AircraftRegistered`, `AircraftStatusChanged`, `AircraftModelCreated`, `AircraftModelUpdated` for any consumer (Flight Routes `KNOWN_AIRCRAFT*` is ready for them) |
| Consumes from other containers | **No HTTP call any more.** Flight Routes events `RouteCreated`, `RouteUpdated`, `ScheduledFlightCreated` replace bridges B6 and B4b |


<a id="sec-2-components"></a>

#### 2. Components

The module is split into a **command side** (writes) and a **query side** (reads) — CQRS, the same structure as Flight Routes. Both share the domain, the controllers and the `common` infrastructure.

| Component | Technology / classes | Responsibility |
|---|---|---|
| **Security & Observability filters** | `common` filters + [`AircraftManagementAuthorizationRules`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/infrastructure/security/AircraftManagementAuthorizationRules.java) | Correlation id, audit log, `X-Service-Key` check, JWT authentication, role rules per endpoint. The rules accept the roles of the **end users of the consumer services**, because the JWT is forwarded |
| **Controllers** | `AircraftController`, `AircraftModelController`, `AircraftStatisticsController`, `AircraftModelStatisticsController`, `AircraftAvailabilityController` | Unchanged REST API: POST/PATCH go to the command side, every GET to the query side |
| **Command side** | package [`command`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/command): `CreateAircraftModelService` (US101), `UpdateAircraftModelService` (US201), `CreateAircraftService` (US102), `UpdateAircraftStatusService` (US105, B3b) | Validate, write the **owner's** write model (forward to the owner if the entity is not local), emit one event. Checks that need data of every replica (registration / model name unique, model exists) read the local read models |
| **Event emitter and relay** | `AircraftManagementEventEmitter`, `OutgoingIntegrationEvent`, `IntegrationEventRelay`, `IntegrationEventTransport` (+ `infrastructure.messaging.RabbitIntegrationEventTransport`) | Build one `IntegrationEvent`, apply it to the local read model **in the write transaction** (read-your-writes), publish the same event after the commit through `common`'s `EventPublisher` |
| **Startup synchronisation** | `ReadModelSynchronizer`, `AircraftStateRepublisher`, event `AircraftSyncRequested` (same design as Airports) | On start, a replica republishes the state of every model and aircraft it **owns** (same `version`) and asks the other replicas to do the same, so a late or new replica fills its read model, and a late subscriber or an event lost while the broker was down is healed (section 6) |
| **Write model** | `AircraftRepository`, `AircraftModelRepository` (Spring Data JPA) | Rows **owned** by this replica only; used only by the command side, the bootstrap and the announcer |
| **Query side** | package [`query`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/query): `SearchAircraftsService` (US103, US104, B1a, B3a), `SearchAircraftModelsService` (B1b, B3c), `AircraftAvailabilityService` (US205), `CalculateOperationalHoursService` (US206, B3d), `TopUtilizedModelsService` (US204), `FindCompatibleRoutesService` (US203), `FlightMinutesService` | Answer every GET from **this replica's read models**: no peer call, no aggregation, no call to Flight Routes, never `X-Partial-Response` |
| **Read models** | `ReplicatedAircraft`, `ReplicatedAircraftModel` and their repositories | Copies of the aircraft and models of **every** replica (with owner, source version and last event) |
| **Projections** | `AircraftManagementEventRouter`, `AircraftProjection`, `AircraftModelProjection`, `infrastructure.messaging.JpaProcessedEventStore` | Apply events idempotently (eventId recorded in the same transaction), ignore stale versions and unknown types |
| **Event listener** | `AircraftManagementEventsListener` (`@RabbitListener`), `infrastructure.messaging.AircraftManagementMessagingConfiguration` | Consume `aircraft.*`, `aircraft-model.*` and `aircraft-sync.requested` from this replica's queue; ack after commit; bounded retry then DLQ (`common`) |
| **Flight Routes read models** | package `query.external`: `KnownRoute`, `KnownScheduledFlight`, `FlightRoutesEventsProjection`, `FlightRoutesEventsListener`; `events.external` (contracts) | Consumer of Flight Routes' `route.*` and `scheduled-flight.*` (queue `<instanceId>.flightroutes`); feeds US203 (replaces B6) and US204/US206 (replaces B4b) |
| **Event contracts** | package `events`: `AircraftEvents`, `AircraftEventPayload`, `AircraftModelEvents`, `AircraftModelEventPayload` | Published language of Aircraft Management (names, routing keys, payload records) |
| **Domain model** | `domain` package: `Aircraft`, `AircraftModel`, `AircraftStatus`, views `AircraftSummary`, `AircraftModelSummary` | Aggregates and invariants; status transition rule — see [L4](#src-4-code-aircraftmanagement-aircraftmanagement-code) |
| **Assembler / DTOs** | `AircraftAssembler`, `dto` package (`PageDTO`, `AircraftDTO`, ...) | API contract separate from the domain; stable page format |
| **PeerClient / ResilientExecutor** *(common)* | `PeerClient`, `ResilientExecutor`, `CircuitBreaker` | Only `forwardToOwner`: a PATCH for an aircraft / model owned by another replica |
| **Error mapping / OpenAPI** | `GlobalExceptionHandler`, `OpenApiConfig` | Exception → HTTP status; Swagger UI with the JWT *Authorize* button |
| *Demo data* | `DemoDataBootstrap` (profile `demo`) | On `ApplicationReadyEvent`, inserts this replica's demo models/aircraft **only if missing** and emits their events like any other write |

The `common` components are described in [common — Components](#src-3-components-common-common-components).


<a id="sec-3-provided-interfaces-rest-api"></a>

#### 3. Provided interfaces (REST API)

Every endpoint is served by every replica. **Every GET answers from the local read models**, which contain the data of all replicas (eventually consistent: a write made on another replica appears when its event arrives).

**Aircraft — `/api/aircrafts`**

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/aircrafts` | US102 | command | `CreateAircraftDTO` (registrationNumber, modelName, seatingCapacity, manufacturingDate, status?) | `201` `AircraftDTO` | ATCC |
| GET | `/api/aircrafts?modelName=&status=&manufacturingYear=&page=&size=` | US104, B3d | query | optional filters (AND), `page` ≥ 0, `size` 1–100 | `200` `PageDTO<AircraftDTO>` | ATCC, BACKOFFICE_OPERATOR, MAINTENANCE_* |
| GET | `/api/aircrafts/{registrationNumber}` | US103, **B1a**, B3a | query | registration number | `200` `AircraftDTO` | ATCC, BACKOFFICE_OPERATOR, MAINTENANCE_* |
| PATCH | `/api/aircrafts/{registrationNumber}/status` | US105, **B3b** | command (owner) | `UpdateAircraftStatusDTO` (`status`) | `200` `AircraftDTO` | ATCC, MAINTENANCE_* |
| GET | `/api/aircrafts/{registrationNumber}/availability`, `/api/aircrafts/availability` | US205 | query | — | `200` `AircraftAvailabilityDTO` / `FleetAvailabilityDTO` | ATCC |
| GET | `/api/aircrafts/operational-hours?page=&size=` | US206, B3d | query | pagination | `200` `PageDTO<AircraftOperationalHoursDTO>` | ATCC |
| GET | `/api/aircrafts/{registrationNumber}/compatible-routes` | US203 | query | registration number | `200` `List<CompatibleRouteDTO>` | ATCC |

**Aircraft models — `/api/aircraft-models`**

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/aircraft-models` | US101 | command | `CreateAircraftModelDTO` | `201` `AircraftModelDTO` | BACKOFFICE_OPERATOR |
| GET | `/api/aircraft-models/{modelName}` | **B1b**, B3c | query | model name | `200` `AircraftModelDTO` | ATCC, BACKOFFICE_OPERATOR, MAINTENANCE_* |
| PATCH | `/api/aircraft-models/{modelName}` | US201 | command (owner) | `UpdateAircraftModelDTO` (any subset) | `200` `AircraftModelDTO` | BACKOFFICE_OPERATOR |
| GET | `/api/aircraft-models/top-utilized?limit=` | US204 | query | `limit` 1–20 (default 5) | `200` `List<ModelUtilizationDTO>` | BACKOFFICE_OPERATOR, ATCC |

`X-Partial-Response` is no longer produced by this service. Infrastructure endpoints (from `common` / Spring Boot): `GET /actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` (includes RabbitMQ), `POST /auth/dev-token` (development only), `/swagger-ui.html`.

**Errors** — body `{ "error": "<message>" }` (Bean Validation: `{ "<field>": "<message>" }`):

| Exception | HTTP | Example in this service |
|---|---|---|
| `IllegalArgumentException`, `MethodArgumentNotValidException` | 400 | invalid status, unknown model when registering an aircraft, `size` out of range |
| `EntityNotFoundException` | 404 | aircraft or model not in the read model (no replica has announced it) |
| `IllegalStateException`, `ObjectOptimisticLockingFailureException` | 409 | model/aircraft already exists; `IN_FLIGHT` → `UNDER_MAINTENANCE`/`INACTIVE`; concurrent update (`@Version`) |
| `RemoteServiceUnavailableException` | 503 | the owner replica of the aircraft/model being changed is down |
| `ResponseStatusException` | same status | business error of the owner replica after forwarding |


<a id="sec-4-required-interfaces"></a>

#### 4. Required interfaces

| Component | Calls | Endpoint / channel |
|---|---|---|
| `PeerClient` | Aircraft Management peer replicas | `PATCH /api/aircrafts/{reg}/status`, `PATCH /api/aircraft-models/{name}` forwarded to the owner, `X-Peer-Hops: 1` |
| `RabbitIntegrationEventTransport` | RabbitMQ | publish to `aisafe.aircraftmanagement.events` |
| `AircraftManagementEventsListener` | RabbitMQ | consume `<instanceId>.aircraftmanagement` |
| `FlightRoutesEventsListener` | RabbitMQ | consume `<instanceId>.flightroutes` (Flight Routes' `route.*`, `scheduled-flight.*`) |


<a id="sec-5-how-the-components-realise-the-distribution-requirements"></a>

#### 5. How the components realise the distribution requirements

| Requirement | Components involved |
|---|---|
| CQRS: separate write and read models | `command` services → write model; `query` services → read models; events in between |
| Every replica sees every aircraft and model (US103, US104, B1, B3) | events → `AircraftManagementEventsListener` → `AircraftManagementEventRouter` → `AircraftProjection` / `AircraftModelProjection` → `REPLICATED_*` |
| Data of another service without HTTP (US203, US204, US206) | Flight Routes events → `FlightRoutesEventsListener` → `FlightRoutesEventsProjection` → `KNOWN_ROUTE`, `KNOWN_SCHEDULED_FLIGHT` |
| Read-your-writes on the owner | `AircraftManagementEventEmitter` applies the event to the local read model in the write transaction |
| Single owner per entity (US105, US201) | `Update*Service` → `PeerClient.forwardToOwner`; only the owner publishes the entity's events (in order) |
| Concurrent updates | `@Version` on `Aircraft` and `AircraftModel` → `409` |
| Reliable consumption | durable queue per replica, ack after commit, bounded retry, DLQ, `JpaProcessedEventStore` (idempotency) |
| Late subscribers / lost events | `ReadModelSynchronizer`: republish the owned state on start + `AircraftSyncRequested` to the peers |
| Broker down | writes still committed (event lost, logged; republished at the next start or sync request), reads served from read models, liveness `UP` / readiness `DOWN` |
| Database per instance, survives restarts | file H2 per replica; demo bootstrap inserts only missing rows |
| Security and audit | filter chain of `common` + `AircraftManagementAuthorizationRules` |

The system-wide decisions are in [L2 §3](#sec-3-distribution-design-decisions); the event contracts in [Integration-Contracts §9](#sec-9-assignment-2-event-contracts).


<a id="sec-6-cqrs-flow-write-event-projection-on-every-replica-and-on-f"></a>

#### 6. CQRS flow: write → event → projection on every replica (and on Flight Routes)

```text
POST/PATCH ─▶ command/*Service ──(1) save + flush──▶ write model (AIRCRAFT / AIRCRAFT_MODEL, owned rows only)
                 │
                 └─(2) AircraftManagementEventEmitter: build ONE IntegrationEvent
                        ├─(3) AircraftManagementEventRouter → projection → read model of THIS replica   } same transaction
                        └─(4) OutgoingIntegrationEvent (Spring)                                           }
                                       │ AFTER COMMIT
                                       ▼
                        IntegrationEventRelay ─▶ RabbitIntegrationEventTransport ─▶ [aisafe.aircraftmanagement.events]
                                                                                      │ aircraft.*, aircraft-model.*
                        ┌─────────────────────────────────────────────┬───────────────┴──────────────┐
                        ▼                                             ▼                              ▼
       aircraftmanagement-1.aircraftmanagement        ...-2/-3.aircraftmanagement        flightroutes-N.aircraftmanagement
       (owner: eventId already processed → skipped)   → REPLICATED_AIRCRAFT(_MODEL)      (Flight Routes KNOWN_AIRCRAFT*,
                                                                                           when enabled)

[aisafe.flightroutes.events] ─ route.*, scheduled-flight.* ─▶ aircraftmanagement-N.flightroutes ─▶ KNOWN_ROUTE, KNOWN_SCHEDULED_FLIGHT

GET ─▶ query/*Service ─▶ local tables only (no peer calls, no call to Flight Routes, no X-Partial-Response)
```

| Read model (table) | Built from | Answers |
|---|---|---|
| `REPLICATED_AIRCRAFT` | `AircraftRegistered`, `AircraftStatusChanged` | US103/B1a/B3a by id, US104 search, US205, fleet of US204/US206; uniqueness check of US102 |
| `REPLICATED_AIRCRAFT_MODEL` | `AircraftModelCreated`, `AircraftModelUpdated` | B1b/B3c, range of US203; uniqueness of US101, model check of US102 |
| `KNOWN_ROUTE` | Flight Routes `RouteCreated`, `RouteUpdated` | US203 (replaces B6) |
| `KNOWN_SCHEDULED_FLIGHT` | Flight Routes `ScheduledFlightCreated`, `ScheduledFlightStatusChanged` | US204, US206 (replaces B4b) |
| `PROCESSED_EVENT` | every applied event | idempotency |

**Startup synchronisation (same design as Airports).** A queue only receives events published after it exists, and there is no outbox. On the very first start the replicas start in parallel, so a replica can publish its demo data before a peer (or Flight Routes) has declared its queue; a new replica, or one whose database was erased, starts empty. On `ApplicationReadyEvent` (after the demo data), `ReadModelSynchronizer` (1) republishes, through `AircraftStateRepublisher`, the current state of the rows this replica owns, with their **current** `version`, and (2) publishes `AircraftSyncRequested` (routing key `aircraft-sync.requested`, which does not match `aircraft.*`, so only Aircraft Management replicas receive it); every other replica answers by republishing what it owns. Consumers that already have an entity apply an identical upsert (only *older* versions are ignored); consumers that missed it catch up. Alternatives: a transactional outbox (fixes lost events, not late subscribers), or a snapshot endpoint (needs HTTP between replicas again).

Sequence diagrams: [+1 Scenarios](#src-5-scenarios-aircraftmanagement-aircraftmanagement-scenarios).


<a id="sec-7-observations"></a>

#### 7. Observations

- **O1 — HATEOAS.** `AircraftAssembler` returns plain DTOs (no `_links`); the contract allows adding them later.
- **O2 — Implementation status.** US101–US105, US201 and US203–US206 are implemented. US202 (model image) and the bonus US223/US224 are not.
- **O3 — US205 "real time".** Availability is read from the local read model: current on the owner replica as soon as the command commits, and on the other replicas once the `AircraftStatusChanged` event is applied (typically milliseconds). Flight Routes still reads the status over HTTP (B1a), so scheduling (US212) uses the owner's current value.

<a id="src-4-code-aircraftmanagement-aircraftmanagement-code"></a>

*Source: docs/4-code/aircraftmanagement/AircraftManagement-Code.md*


<a id="sec-c4-level-4-aircraft-management-service-code"></a>

### C4 Level 4 — Aircraft Management Service: Code

> Zoom into the components of [L3](#src-3-components-aircraftmanagement-aircraftmanagement-component): the significant classes, their relationships and the design patterns. Class names link to the source code.
> Source root: [code/aircraftmanagement/src/main/java/isep/psoft/aisafe](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe)


<a id="sec-1-domain-model"></a>

#### 1. Domain model

![AircraftManagement-DM](4-code/aircraftmanagement/svg/AircraftManagement-DM.svg)


<a id="sec-aggregates"></a>

##### Aggregates

| Aggregate | Root | Value Objects | Invariants protected by the root |
|---|---|---|---|
| Aircraft Model | [`AircraftModel`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/domain/AircraftModel.java) | — (primitive attributes) | Model name and manufacturer required; seating capacity, fuel capacity, maximum range (km) and cruising speed strictly positive |
| Aircraft | [`Aircraft`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/domain/Aircraft.java) | [`AircraftStatus`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/domain/AircraftStatus.java) | Registration number and model name required; seating capacity positive; status defaults to `AVAILABLE`; an `IN_FLIGHT` aircraft cannot change to `UNDER_MAINTENANCE` or `INACTIVE` (`changeStatus`) |

- **Identity.** The identity of an aircraft is its **registration number** and the identity of a model is its **model name** (`@Id`), not technical ids. Other services reference aircraft and models this way (Flight Routes stores the registration number, Maintenance too), so a lookup on any replica is a primary-key read.
- **`Aircraft` → `AircraftModel` by identity.** `Aircraft` stores only `modelName`. The model may live in **another replica**, so a JPA association (foreign key/JOIN) is impossible. Existence of the model is verified at creation time on the local read model `REPLICATED_AIRCRAFT_MODEL`, which holds the models of every replica.
- **The seating capacity is an attribute of the aircraft**, not only of the model: the same model can have different seat configurations and therefore different capacities (US203). `AircraftModel.seatingCapacity` is the model's reference value.
- **Optimistic locking.** Both roots have `@Version`. Two concurrent updates of the same aircraft in the owner replica → the second fails with `ObjectOptimisticLockingFailureException` → `409`. `saveAndFlush` forces the check inside the request, so the conflict is reported to the caller.
- **State only through behaviour.** `Aircraft` and `AircraftModel` have no setters; `Aircraft.status` changes only through `changeStatus`, which holds the transition rule. Constructors validate, so an invalid aggregate cannot be created.
- **Views** (not persisted, no identity): [`AircraftSummary`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/domain/AircraftSummary.java) and [`AircraftModelSummary`](../code/aircraftmanagement/src/main/java/isep/psoft/aisafe/aircraftmanagement/domain/AircraftModelSummary.java) — immutable records, independent of the replica that owns the record. Assignment 2: the query side builds them from the CQRS read models (`ReplicatedAircraft.toSummary()`, `ReplicatedAircraftModel.toSummary()`), never from peer DTOs.
- **Write model vs read model (Assignment 2).** `Aircraft`/`AircraftModel` are the **write model**: only the owner replica stores and changes a given row. `ReplicatedAircraft` and `ReplicatedAircraftModel` (package `query`) are **read models**: plain JPA entities without behaviour, written only by projections from events, with the owner's `sourceVersion` (not a local `@Version`).
- **Status transitions.** Only the rule "`IN_FLIGHT` → `UNDER_MAINTENANCE`/`INACTIVE` is forbidden" exists (proposal for contract question Q7). Other transitions are accepted; setting the current status again is a no-op.
- **Statuses** are the strings fixed in [Integration-Contracts §2.2](#src-2-containers-integration-contracts): `AVAILABLE`, `IN_FLIGHT`, `UNDER_MAINTENANCE`, `INACTIVE` (the value Flight Routes requires to schedule is exactly `AVAILABLE`). `AircraftStatus.parse` accepts any case and rejects unknown values with `400`.


<a id="sec-2-class-diagram"></a>

#### 2. Class diagram

![AircraftManagement-CD](4-code/aircraftmanagement/svg/AircraftManagement-CD.svg)


<a id="sec-3-design-rationale-responsibility-assignment"></a>

#### 3. Design rationale (responsibility assignment)

**Register aircraft model / aircraft (US101, US102) — command side**

| Question: which class is responsible for... | Answer | Justification (patterns) |
|---|---|---|
| ...receiving the HTTP request and validating the input format? | `AircraftController` / `AircraftModelController` + `CreateAircraftDTO` / `CreateAircraftModelDTO` (Bean Validation) | **Controller (REST)**, **DTO** |
| ...coordinating the use case and the transaction? | `CreateAircraftService`, `CreateAircraftModelService` (package `command`) | **Application Service** (CQRS command handler) |
| ...checking that the registration/model name is not used in any replica, and that the model exists? | `ReplicatedAircraftRepository.existsById`, `ReplicatedAircraftModelRepository.existsById` | **CQRS read model**: no peer call; eventual consistency window accepted (AP) |
| ...enforcing the domain rules? | `Aircraft`, `AircraftModel` constructors | **Information Expert / Aggregate Root** |
| ...persisting it? | `AircraftRepository`, `AircraftModelRepository` (`saveAndFlush`, so the version is final) | **Repository** — the replica that received the request becomes the owner |
| ...announcing the change? | `AircraftManagementEventEmitter` → one `IntegrationEvent` (`AircraftRegistered` / `AircraftModelCreated`) applied to the local read model in the same transaction, published after commit by `IntegrationEventRelay` | **Domain/integration events**, **Observer** (Spring `@TransactionalEventListener`), **Strategy** for the transport (`IntegrationEventTransport`: RabbitMQ or in-process in tests) |

**Change aircraft status (US105, B3b) and model specifications (US201) — command side, owner only**

| Question | Answer | Justification |
|---|---|---|
| ...parsing and rejecting an unknown status? | `AircraftStatus.parse` | **Information Expert** (`400` before any forwarding) |
| ...executing the write on the right replica? | local `AircraftRepository`/`AircraftModelRepository`, otherwise `PeerClient.forwardToOwner` | **Single owner per entity** — one writer, so one event producer and ordered events |
| ...validating the status transition? | `Aircraft.changeStatus` | **Information Expert** |
| ...avoiding meaningless events? | `UpdateAircraftStatusService` compares the status before/after: same status → no write, no event | Events describe facts that happened |
| ...detecting concurrent updates? | `@Version` + `saveAndFlush` | **Optimistic Locking** → `409` |
| ...keeping other services' copies of the model current? | `AircraftModelUpdated` (new event of Assignment 2) | Flight Routes `KNOWN_AIRCRAFT_MODEL` also applies it |

**Queries (US103, US104, US203–US206, B1, B3) — query side**

| Question | Answer | Justification |
|---|---|---|
| ...answering a GET? | `query/*Service` on the local tables only | **CQRS**: no peer aggregation, never partial |
| ...keeping the read models current? | `AircraftManagementEventsListener` → `AircraftManagementEventRouter` → `AircraftProjection` / `AircraftModelProjection` | **Event-driven projection**; router = **Pure Fabrication** that dispatches by `eventType` |
| ...applying an event exactly once? | `IdempotentEventHandler` + `JpaProcessedEventStore` (same transaction) and `isNewerThan(version)` | At-least-once delivery made idempotent |
| ...knowing the flight minutes and the routes (data of Flight Routes)? | `FlightRoutesEventsProjection` → `KnownScheduledFlight`, `KnownRoute`; `FlightMinutesService` sums minutes per registration | **Anti-Corruption Layer** by events (`events.external` payloads with only the fields used) — replaces the HTTP bridges B4b/B6 |
| ...joining fleet and minutes? | `CalculateOperationalHoursService`, `TopUtilizedModelsService` | **Application Service** — the model of an aircraft is Aircraft Management data |
| ...finding compatible routes? | `FindCompatibleRoutesService`: range of the **model**, capacity of the **aircraft**, `KnownRouteRepository.findCompatibleRoutes` (same rule as Flight Routes) | **Information Expert** |


<a id="sec-4-package-organization"></a>

#### 4. Package organization

| Package | Layer / L3 component | DDD / CQRS role |
|---|---|---|
| `aircraftmanagement.controllers`, `dto`, `assemblers` | Controllers, Assembler / DTOs | Published Language (API contract separate from the domain) |
| `aircraftmanagement.command` | Command side, event emitter and relay, startup synchronisation | Command handlers (Application Services) |
| `aircraftmanagement.events` | Event contracts | Published language of the events (owned by this service) |
| `aircraftmanagement.events.external` | Flight Routes event contracts (tolerant reader) | Anti-Corruption Layer |
| `aircraftmanagement.query` | Query side, projections, read models, listener | Query handlers, projections |
| `aircraftmanagement.query.external` | Flight Routes read models | ACL + projection of another bounded context |
| `aircraftmanagement.domain` | Domain model | Aggregate roots, Value Object (`AircraftStatus`), views |
| `aircraftmanagement.repositories` | Write model | One repository per aggregate root (owned rows) |
| `aircraftmanagement.bootstrap` | Demo data | profile `demo` |
| `infrastructure.messaging` | RabbitMQ topology, transport, processed events | Infrastructure |
| `infrastructure.security`, `infrastructure.config`, `exceptions` | Security & config | Authorization rules, OpenAPI, error mapping |

The `clients` and `factories` packages are empty (`.gitkeep`): Aircraft Management no longer calls another service over HTTP, and the aggregates are created through their validating constructors.


<a id="sec-5-implementation-notes"></a>

#### 5. Implementation notes

- **Same structure as Flight Routes.** `AircraftManagementEventEmitter`, `IntegrationEventRelay`, `IntegrationEventTransport`, `OutgoingIntegrationEvent`, `RabbitIntegrationEventTransport`, `JpaProcessedEventStore` and the router/projection split are copies of the Flight Routes classes; the `common` library does the AMQP work (exchange, queues, DLQ, retry, confirms).
- **Queues of each replica:** `<instanceId>.aircraftmanagement` (bound to `aircraft.*`, `aircraft-model.*`) and `<instanceId>.flightroutes` (bound to `route.*`, `scheduled-flight.*`), declared by `AircraftManagementMessagingConfiguration`; both listeners exist only with `aisafe.messaging.enabled=true`.
- **Payloads are state-carrying** and include the entity's `version`; null fields of a payload keep the stored value (tolerant to status-only events).
- **Startup synchronisation (as in Airports):** `DemoDataBootstrap` (`@Order(1)`) inserts the demo rows, then `ReadModelSynchronizer` (`@Order(2)`) republishes the owned state through `AircraftStateRepublisher` and publishes `AircraftSyncRequested`; `AircraftManagementEventsListener` hands a request of another replica to `ReadModelSynchronizer.onSyncRequested`.
- **No `X-Partial-Response`** any more: every GET reads local tables. The peer branch of `GET /api/aircrafts` (plain list for peers) was removed; it always returns a `PageDTO`.
- **Contract values are never null:** `AircraftDTO` (B1a) always carries `registrationNumber`, `modelName`, `seatingCapacity`, `status`; `AircraftModelDTO` (B1b) always carries `maximumRange`.
- **Demo data:** `DemoDataBootstrap` (profile `demo`, `ApplicationReadyEvent`) parses `modelName:manufacturer:seats:fuel:range:speed` and `registration:model:seats:date[:status]`; each replica loads different data, inserted once and published as events.

| Replica | Models | Aircraft |
|---|---|---|
| 1 (`application-instance1.properties`) | `A320` (180 seats, 6100 km), `B737` (189 seats, 5600 km) | `CS-TUA` (A320, `AVAILABLE`), `CS-TUB` (B737, `UNDER_MAINTENANCE`) |
| 2 (`application-instance2.properties`) | `A330` (300 seats, 11750 km) | `CS-TUC` (A330, 300 seats), `CS-TUD` (A330, 290 seats) |
| 3 (`application-instance3.properties`) | `E190` (100 seats, 4500 km) | `CS-TUE` (E190, 100 seats), `CS-TUF` (E190, 96 seats, `INACTIVE`) |


<a id="sec-6-configuration-files"></a>

#### 6. Configuration files

| File | Content |
|---|---|
| [`application.properties`](../code/aircraftmanagement/src/main/resources/application.properties) | Defaults (= replica 1), file database, resilience, security, messaging (RabbitMQ, retries), health probes, logging |
| `application-instance1/2/3.properties` | Port (8081/8181/8281), instance id, database file, peers and demo data of each replica |
| `application-demo.properties` | `aisafe.bootstrap.enabled=true` |
| `application-tls.properties` | HTTPS: server keystore, client truststore, `aisafe.scheme=https` |
| `src/test/resources/config/application.properties` | Tests: messaging off, in-memory database |


<a id="sec-7-code-level-observations"></a>

#### 7. Code-level observations

- **Value Objects:** `registrationNumber`, `maximumRange` (km) and similar are primitives validated in the constructors/DTOs; a `RegistrationNumber` Value Object would centralise the format rule.
- **Optimistic locking for clients:** the `version` is not exposed by the REST API, so the check protects concurrent writes inside the owner replica only.
- **Uniqueness in the consistency window:** two replicas can accept the same registration if the requests arrive before the first event (milliseconds). Accepted price of AP; a fix would be a deterministic owner per registration (hash partitioning) instead of "the replica that received the POST".
- **No transactional outbox:** an event that cannot be published at commit time is lost until the owner republishes its state (its next start, or a sync request of another replica).
- **`IN_FLIGHT` has no producer:** nothing sets it automatically; it is a value set through US105 (open question Q-AM1).

<a id="src-5-scenarios-aircraftmanagement-aircraftmanagement-scenarios"></a>

*Source: docs/5-scenarios/aircraftmanagement/AircraftManagement-Scenarios.md*


<a id="sec-c4-1-aircraft-management-service-scenarios"></a>

### C4+1 — Aircraft Management Service: Scenarios

> The "+1" view: real use cases and end-to-end behaviour across containers and components. Each scenario validates [L2](#src-2-containers-containers), [L3](#src-3-components-aircraftmanagement-aircraftmanagement-component) and [L4](#src-4-code-aircraftmanagement-aircraftmanagement-code). Reference: [Flight Routes — Scenarios](#src-5-scenarios-flightroutes-flightroutes-scenarios).


<a id="sec-1-user-stories"></a>

#### 1. User stories

| WP | US | Description | Actor | Status |
|---|---|---|---|---|
| 1A | US101 | Register an aircraft model (manufacturer, model name, seating capacity, fuel capacity, maximum range, cruising speed) | Backoffice Operator | Implemented |
| 1A | US102 | Register an aircraft (registration number, model, manufacturing date, status) | ATCC | Implemented |
| 1A | US103 | View an aircraft's details given its registration number | Backoffice Operator, ATCC | Implemented |
| 1A | US104 | Search aircraft by model, status or manufacturing year | ATCC | Implemented |
| 1A | US105 | Update an aircraft's operational status | ATCC | Implemented |
| 1B | US201 | Update an aircraft model's specifications | Backoffice Operator | Implemented (A2: publishes `AircraftModelUpdated`) |
| 1B | US202 | Register an aircraft model with an optional image or technical diagram | Backoffice Operator | Planned |
| 1B | US203 | View the routes compatible with an aircraft (range of the model, capacity of the aircraft) | ATCC | Implemented |
| 1B | US204 | Top 5 most utilised aircraft models | Backoffice Operator | Implemented |
| 1B | US205 | Real-time aircraft availability status (available, in-flight, under maintenance, inactive) | ATCC | Implemented (read model) |
| 1B | US206 | Total operational hours of each aircraft of the fleet | ATCC | Implemented |
| Bonus | US223, US224 | Utilisation graphs; search by features (Wi-Fi, engine type) | ATCC | Planned |

**Supplied to other containers** (the consumers depend on them): **US103** is contract **B1a** and **US101/US103** give **B1b** (Flight Routes, US212/US213); **US103** is also **B3a** and **US105** is **B3b** (Maintenance, US115/US119). See [Integration-Contracts §4](#sec-4-bridges).


<a id="sec-decisions-on-open-points"></a>

##### Decisions on open points

- **Statuses (Integration-Contracts Q1):** `AVAILABLE`, `IN_FLIGHT`, `UNDER_MAINTENANCE`, `INACTIVE`. Only `AVAILABLE` lets Flight Routes schedule flights, so Maintenance returns an aircraft to `AVAILABLE` (not `ACTIVE`).
- **Status transitions (Q7, proposal):** an `IN_FLIGHT` aircraft cannot go to `UNDER_MAINTENANCE` or `INACTIVE` (`409`); every other change is accepted. Optimistic locking (`@Version`) protects concurrent updates in the owner replica; the client does not send a version.
- **Units (Q9):** `maximumRange` in **km**, the same unit as the route distances computed by Flight Routes.
- **Registration format (Q10, proposal):** `PREFIX-SUFFIX`, upper case, e.g. `CS-TUA` (`^[A-Z0-9]{1,2}-[A-Z0-9]{2,5}$`), checked when an aircraft is registered. To be confirmed with the customer.
- **"Most utilised" (Q5):** total **flight time** (minutes) of all the aircraft of the model, from the Flight Routes `ScheduledFlightCreated` events (Assignment 1: contract B4b). Models without flights are not ranked.
- **Pagination (Q8):** a stable `PageDTO` (`content`, `page`, `size`, `totalElements`, `totalPages`) instead of Spring's `Page`; maximum size 100.
- **Roles (Q4):** US102 → ATCC; US101 → Backoffice Operator; reads (US103/US104, B1, B3a) also for the Backoffice and Maintenance roles because the JWT of the consumer's user is forwarded; US105/B3b → ATCC and Maintenance roles; US203/US206 → ATCC; US204 → Backoffice Operator and ATCC.
- **Open question Q-AM1 (US205):** what is "in-flight"? Today `IN_FLIGHT` is only a status that can be set through US105. A real-time value would be derived from the scheduled flights of Flight Routes (a flight whose date/time interval contains *now*), which needs a new endpoint there. To be decided with the customer and the Flight Routes owner before implementing.


<a id="sec-2-acceptance-criteria"></a>

#### 2. Acceptance criteria

**Fleet:** AC1 a model needs a non-blank name and manufacturer and strictly positive seats, fuel, range and speed (else `400`, body = field → message); AC2 a model name found in any replica that answers → `409`; AC3 an aircraft needs a registration in the agreed format, an existing model (in any replica, else `400`), positive seats and a manufacturing date that is not in the future (else `400`); AC4 a registration found in any replica that answers → `409`; AC5 an aircraft is created `AVAILABLE` unless a valid status is sent, `201`; AC6 unknown status → `400`; AC7 `IN_FLIGHT` → `UNDER_MAINTENANCE`/`INACTIVE` → `409`; AC8 concurrent updates of the same aircraft → `409`.

**Queries:** AC9 US104 filters (`modelName`, `status`, `manufacturingYear`) are optional and combinable, results sorted by registration, paginated **after** merging all replicas (`page` ≥ 0, `size` 1–100, else `400`); AC10 US203 uses the model's range and the aircraft's own capacity, only `ACTIVE` compatible routes of all Flight Routes replicas; AC11 US204 ranks models by total flight minutes (ties by model name), `limit` 1–20 (default 5), models without flights are excluded; AC12 US206 lists **every** aircraft of the fleet, with 0 hours when it has no flights.

**Distribution (Assignment 2):** AC13 any replica answers every GET from its local read models, which hold the data of all replicas; `404` only if no replica has announced the record; never `X-Partial-Response`; AC14 a replica answers reads even with its peers (and Flight Routes) down; AC15 an aircraft/model is only modified by its owner replica, a command on another replica is forwarded (`503` if the owner is down); AC16 every committed change is published once, after the commit, as a state-carrying event with the entity's `version`; AC17 consumers apply an event at most once (eventId) and ignore older versions and unknown types; a failing handler is retried and then dead-lettered; AC18 the owner reads its own write immediately, the other replicas after the event (eventual consistency); AC19 US203, US204 and US206 are computed from Flight Routes events (no HTTP call to Flight Routes); AC20 a status change on the owner reaches the read model of every replica (`AircraftStatusChanged`); AC21 peer requests without a valid `X-Service-Key` → `401`, JWT + roles on every endpoint; AC22 the contract fields of B1a/B1b are never `null`.


<a id="sec-3-system-sequence-diagram"></a>

#### 3. System sequence diagram

"System" = any of the three replicas.

![AircraftManagement-SSD](5-scenarios/aircraftmanagement/svg/AircraftManagement-SSD.svg)


<a id="sec-4-scenarios-sequence-diagrams"></a>

#### 4. Scenarios (sequence diagrams)


<a id="sec-4-1-distributed-scenarios-assignment-2-cqrs-rabbitmq"></a>

##### 4.1 Distributed scenarios (Assignment 2: CQRS + RabbitMQ)

**S1 — Command on a non-owner replica: forwarded to the owner, which writes, emits the event and every replica projects it (US105 / B3b; the same for US101, US102, US201)**

![AircraftManagement-SD-WriteEventProjection](5-scenarios/aircraftmanagement/svg/AircraftManagement-SD-WriteEventProjection.svg)

**S2 — Query answered from the local read model with the owner replica down (US103 / B1a; the same for US104, US205)**

![AircraftManagement-SD-ReadModelQuery](5-scenarios/aircraftmanagement/svg/AircraftManagement-SD-ReadModelQuery.svg)

**S3 — Data of Flight Routes by events (US203, US204, US206; replaces bridges B4b and B6)**

![AircraftManagement-SD-FlightRoutesEvents](5-scenarios/aircraftmanagement/svg/AircraftManagement-SD-FlightRoutesEvents.svg)


<a id="sec-4-2-use-case-scenarios"></a>

##### 4.2 Use-case scenarios

**S5 — Register an aircraft whose model is owned by another replica (US102)**

![AircraftManagement-SD-CreateAircraft](5-scenarios/aircraftmanagement/svg/AircraftManagement-SD-CreateAircraft.svg)

**S6 — Compatible routes (US203)**

![AircraftManagement-SD-CompatibleRoutes](5-scenarios/aircraftmanagement/svg/AircraftManagement-SD-CompatibleRoutes.svg)


<a id="sec-5-tests"></a>

#### 5. Tests

From `code/`: `./mvnw -pl aircraftmanagement -am test` (no broker needed: messaging is off in tests).

| Test class | Type | What is verified |
|---|---|---|
| `AircraftManagementApplicationTests` | Context | The service starts with the shared configuration |
| `AircraftTest`, `AircraftModelTest`, `AircraftStatusTest` | Unit (domain) | Invariants, status parsing and the transition rule |
| `command/CreateAircraftServiceTest`, `CreateAircraftModelServiceTest` | Unit (Mockito) | Uniqueness and model existence on the read models (`409`/`400`), write on this replica, one event emitted |
| `command/UpdateAircraftStatusServiceTest`, `UpdateAircraftModelServiceTest` | Unit (Mockito) | Owner write + `AircraftStatusChanged` / `AircraftModelUpdated`; same status → no event; forwarding to the owner (who publishes); `404`, `400`, `409` |
| `query/TopUtilizedModelsServiceTest`, `AircraftAvailabilityServiceTest` | Unit | US204 ranking from flight minutes, US205 |
| `messaging/ReadModelProjectionsTest` | Integration (one real replica, events as JSON trees) | Idempotency (eventId recorded), stale versions ignored, status-only events, `AircraftModelUpdated`, unknown types, no AMQP bean with messaging off |
| **`distributed/ReplicaCollaborationTest`** | **Distributed** — two real replicas, events delivered by `support/InProcessEventBus` (JSON, one delivery per replica, like one queue per replica) | S1–S6: owners, read-your-writes, every replica sees everything, duplicates on the read model, forwarding of US105/US201 and propagated `409`, statuses converge, US203/US204/US206 from Flight Routes events (with a duplicate delivery), a late replica filled by the sync request of its peers, health probes, replica failure (reads still work, owner writes → `503`) |

**Postman:** [postman/AircraftManagement.postman_collection.json](5-scenarios/aircraftmanagement/postman/AircraftManagement.postman_collection.json) + [environment](5-scenarios/aircraftmanagement/postman/AircraftManagement.postman_environment.json). Folders: 0 setup (tokens, readiness), 1–2 commands and queries (US101–US105, US201), **3 CQRS read models and owner replicas (polls until the replicas converge)**, 4 US205, **5 Flight Routes data from events**, **6 status change converging on every replica**, **7 asynchronous integration with Flight Routes and Airports (end to end)**, 8 replica failure (stop replica 3 first). Run in order with the Collection Runner or newman.


<a id="sec-6-demo"></a>

#### 6. Demo

From `code/` (RabbitMQ: `infra/.env`, see [docs/README.md](#sec-how-to-build-and-run)):

1. `./mvnw clean install`
2. `./scripts/start-all.sh 3 demo` (Windows: `.\scripts\start-all.ps1 -Profiles demo`). With the `demo` profile each replica loads different data: replica 1 — models A320, B737 and aircraft CS-TUA, CS-TUB; replica 2 — model A330 and aircraft CS-TUC, CS-TUD; replica 3 — model E190 and aircraft CS-TUE, CS-TUF. Each replica publishes its rows, so every read model ends with the 6 aircraft.
3. RabbitMQ UI <http://localhost:15672>: exchange `aisafe.aircraftmanagement.events`, queues `aircraftmanagement-N.aircraftmanagement` and `aircraftmanagement-N.flightroutes` (+ `.dlq`).
4. `POST http://localhost:8081/auth/dev-token` `{"username":"atcc1","roles":["ATCC"]}` (and `BACKOFFICE_OPERATOR`, `MAINTENANCE_TECHNICIAN`) → tokens.
5. Run the Postman collection, or by hand:
   - `GET :8081/api/aircrafts` and `:8281/api/aircrafts` → the same 6 aircraft, answered locally (no peer call in the logs).
   - `PATCH :8081/api/aircrafts/CS-TUC/status` `{"status":"UNDER_MAINTENANCE"}` → forwarded to replica 2 (owner); its log shows `Published AircraftStatusChanged`, the logs of replicas 1 and 3 show `Applied AircraftStatusChanged for aircraft CS-TUC`; `GET :8281/api/aircrafts/CS-TUC` → `UNDER_MAINTENANCE`.
   - Schedule a flight in Flight Routes (US212) → `GET :8181/api/aircrafts/operational-hours` counts it a few milliseconds later (`ScheduledFlightCreated` consumed); stop Flight Routes and the endpoint still answers.
   - Stop replica 3 → `GET :8081/api/aircrafts/CS-TUE` still `200`; `PATCH …/CS-TUE/status` → `503` (owner down).

H2 console: `http://localhost:8081/h2-console` (JDBC URL `jdbc:h2:file:./data/aircraftManagementdb-1`, from `code/`): tables `AIRCRAFT` (write model), `REPLICATED_AIRCRAFT`, `KNOWN_ROUTE`, `KNOWN_SCHEDULED_FLIGHT`, `PROCESSED_EVENT`.


<a id="sec-7-observations-2"></a>

#### 7. Observations

- Uniqueness of registration and model name is checked on the read model: two simultaneous registrations on different replicas, inside the consistency window, can both succeed (AP, see [L2 §3.3](#sec-3-3-consistency-model-cap)).
- B3b stays a synchronous command (Maintenance needs the immediate `409`); its effect reaches every consumer as `AircraftStatusChanged`.
- Flight Routes reads aircraft over HTTP (B1) until `AISAFE_EXTERNAL_EVENTS=true` is set there; Aircraft Management already publishes every event its consumer expects, plus `AircraftModelUpdated`.
- Late subscribers and events lost while the broker was down are healed by the startup synchronisation (`ReadModelSynchronizer` republishes the owned state and sends `AircraftSyncRequested`, as Airports does) (see [L3 §6](#sec-6-cqrs-flow-write-event-projection-on-every-replica-and-on-f)).

<div style="page-break-before: always;"></div>

<a id="sec-airports-wp2"></a>

## Airports (WP2)

**Owner:** Afonso Ribeiro (1240857) — WP2 Airports

<a id="src-3-components-airports-airports-components"></a>

*Source: docs/3-components/airports/Airports-Components.md*


<a id="sec-c4-level-3-airports-service-components"></a>

### C4 Level 3 — Airports Service: Components

> Zoom into the **Airports Service** container of [Level 2](#src-2-containers-containers): its major building blocks and how they collaborate. One replica is shown; all replicas are identical.
> Lower levels: [L4 Code](#src-4-code-airports-airports-code) · [+1 Scenarios](#src-5-scenarios-airports-airports-scenarios)

![C4-L3-Airports-Components](3-components/airports/svg/C4-L3-Airports-Components.svg)


<a id="sec-1-container-summary-2"></a>

#### 1. Container summary

| Property | Value |
|---|---|
| Bounded context | Airport infrastructure — owns `Airport` (runways, certifications, facilities, status) |
| Replicas | `airports-1` :8083, `airports-2` :8183 (`airports-3` :8283 optional). Assignment 2 requires at least two |
| Database | **Database-per-Service, one per instance**: H2 file `code/data/airportsdb-N.mv.db`. Each replica reads and writes only its own |
| Messaging | RabbitMQ (AMQP). Publishes to `aisafe.airports.events`; consumes its own queue `<instanceId>.airports` and `<instanceId>.flightroutes` |
| Source code | [code/airports](../code/airports) |
| API | `http://localhost:8083/swagger-ui.html` (any replica). External endpoints stay HTTP REST |


<a id="sec-2-components-2"></a>

#### 2. Components

The service follows **CQRS**: commands change the **write model** (`Airport`, partitioned — each airport is stored only by its owner replica); queries read **read models** that every replica keeps complete, fed only by events.

| Component | Technology / classes | Responsibility |
|---|---|---|
| **Security & Observability filters** | `common` filters + [`AirportsAuthorizationRules`](../code/airports/src/main/java/isep/psoft/aisafe/infrastructure/security/AirportsAuthorizationRules.java) | Correlation id, audit log, `X-Service-Key` check, JWT authentication, role rules per endpoint; any other request to `/api/airports` is denied |
| **Airport Controller** | [`AirportController`](../code/airports/src/main/java/isep/psoft/aisafe/airports/controllers/AirportController.java) (Spring REST) | `/api/airports` — US106–US109, US106a, US207, US208, US210, US211 (same contract as Assignment 1) |
| **Command side** | [`RegisterAirportService`](../code/airports/src/main/java/isep/psoft/aisafe/airports/command/RegisterAirportService.java), [`UpdateAirportService`](../code/airports/src/main/java/isep/psoft/aisafe/airports/command/UpdateAirportService.java) | Execute the commands on the owner replica (forward them to the owner otherwise), `saveAndFlush` the write model and announce the change |
| **Event emitter & relay** | [`AirportEventEmitter`](../code/airports/src/main/java/isep/psoft/aisafe/airports/command/AirportEventEmitter.java), [`IntegrationEventRelay`](../code/airports/src/main/java/isep/psoft/aisafe/airports/command/IntegrationEventRelay.java), [`RabbitIntegrationEventTransport`](../code/airports/src/main/java/isep/psoft/aisafe/infrastructure/messaging/RabbitIntegrationEventTransport.java) | Build ONE event with the full state; apply it to the local read model inside the write transaction (read-your-writes); publish it to RabbitMQ **after the commit** |
| **Read-model synchronisation** | [`ReadModelSynchronizer`](../code/airports/src/main/java/isep/psoft/aisafe/airports/command/ReadModelSynchronizer.java), [`AirportStateRepublisher`](../code/airports/src/main/java/isep/psoft/aisafe/airports/command/AirportStateRepublisher.java) | On startup: republish the owned airports and send `AirportSyncRequested` so the other replicas republish theirs (a queue only receives events published after it exists) |
| **Query side** | [`SearchAirportsService`](../code/airports/src/main/java/isep/psoft/aisafe/airports/query/SearchAirportsService.java), [`GroupAirportsService`](../code/airports/src/main/java/isep/psoft/aisafe/airports/query/GroupAirportsService.java), [`AirportStatisticsService`](../code/airports/src/main/java/isep/psoft/aisafe/airports/query/AirportStatisticsService.java) | US107, US108, US211, US210 answered **only from local read models**: no peer calls, no partial responses |
| **Projections** | [`AirportProjection`](../code/airports/src/main/java/isep/psoft/aisafe/airports/query/AirportProjection.java), [`RouteCountProjection`](../code/airports/src/main/java/isep/psoft/aisafe/airports/query/external/RouteCountProjection.java) | Apply events to the read models: idempotent (`PROCESSED_EVENT`), stale versions ignored, unknown types ignored |
| **Message listeners** | [`AirportsEventsListener`](../code/airports/src/main/java/isep/psoft/aisafe/infrastructure/messaging/AirportsEventsListener.java), [`FlightRoutesEventsListener`](../code/airports/src/main/java/isep/psoft/aisafe/infrastructure/messaging/FlightRoutesEventsListener.java), [`AirportsMessagingConfiguration`](../code/airports/src/main/java/isep/psoft/aisafe/infrastructure/messaging/AirportsMessagingConfiguration.java) | Declare this replica's queues, DLQs and bindings; consume them and route by `eventType` |
| **Domain model** | `domain` + `factories` packages | Aggregate `Airport`, Value Objects `Coordinates`, `Runway`, `AirportStatus`, `IataCode`; `AirportFactory` — see [L4](#src-4-code-airports-airports-code) |
| **Repositories** | `AirportRepository` (write model), `ReplicatedAirportRepository`, `KnownRouteRepository`, `ProcessedEventRepository` (Spring Data JPA) | Access to the database of **this** replica only |
| **PeerClient** *(common)* | [`PeerClient`](../code/common/src/main/java/isep/sidis/common/peers/PeerClient.java) | Only for **commands**: forward a write to the owner replica (unicast) |
| **Messaging library** *(common)* | `EventPublisher`, `MessagingTopology`, `EventSubscription`, `IdempotentEventHandler`, `ConsumerRetry` | Exchanges, queues, DLQ, publisher confirms, consumer retry with back-off |
| *Demo data* | [`DemoDataBootstrap`](../code/airports/src/main/java/isep/psoft/aisafe/airports/bootstrap/DemoDataBootstrap.java) (profile `demo`) | Loads a different set of airports in each replica and announces them (`AirportCreated`) |

The `common` components are described in [common — Components](#src-3-components-common-common-components).


<a id="sec-3-provided-interfaces"></a>

#### 3. Provided interfaces


<a id="sec-3-1-rest-api-unchanged-for-clients"></a>

##### 3.1 REST API (unchanged for clients)

Every endpoint is served by every replica; **every GET returns the airports of all replicas, read from the local read model**. IATA codes in paths are case-insensitive (normalised to upper case); an invalid code gives `400`.

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/airports` | US106, US207 | command | `CreateAirportDTO` (iataCode, name, city, country, region?, timezone, latitude, longitude, runways[], terminals?, gates?, services?, photoUrls?, operationalHours?, contactEmail?, contactPhone?) | `201` `AirportDTO` + `Location` | BACKOFFICE_OPERATOR |
| GET | `/api/airports/{iataCode}` | US107 (contract B2) | query | IATA code | `200` `AirportDTO` | BACKOFFICE_OPERATOR, ATCC |
| GET | `/api/airports?city=&country=&name=` | US108 | query | optional filters (city/country exact, name contains; case-insensitive) | `200` `List<AirportDTO>` sorted by IATA | ATCC |
| POST | `/api/airports/{iataCode}/certifications` | US106a | command | `AddCertificationDTO` (aircraftModel) | `201` `AirportDTO` | BACKOFFICE_OPERATOR, ATCC |
| PATCH | `/api/airports/{iataCode}/status` | US109 | command | `UpdateAirportStatusDTO` (`OPERATIONAL` / `CLOSED` / `UNDER_MAINTENANCE`) | `200` `AirportDTO` | BACKOFFICE_OPERATOR |
| PATCH | `/api/airports/{iataCode}` | US208 | command | `UpdateAirportDetailsDTO` (any of operationalHours, contactEmail, contactPhone, terminals, gates, services, photoUrls) | `200` `AirportDTO` | BACKOFFICE_OPERATOR |
| GET | `/api/airports/statistics/busiest?limit=` | US210 | query | `limit` 1–100 (default 5) | `200` `List<BusiestAirportDTO>` (rank, iataCode, name, city, country, routeCount) | BACKOFFICE_OPERATOR |
| GET | `/api/airports/grouped?by=` | US211 | query | `country` (default) / `region` | `200` `List<AirportGroupDTO>` (group, count, airports) | ATCC |

US209 (routes from/to an airport) is served by Flight Routes: `GET /api/routes/by-airport/{iataCode}`.

Infrastructure endpoints (from `common`): `GET /actuator/health` (peers, circuit breakers, **RabbitMQ**), `/actuator/health/liveness`, `/actuator/health/readiness` (includes the broker), `POST /auth/dev-token` (development only), `/swagger-ui.html`.

**Errors** — body `{ "error": "<message>" }` (Bean Validation: `{ "<field>": "<message>" }`):

| Exception | HTTP |
|---|---|
| `IllegalArgumentException` (invalid IATA, timezone, status, grouping, limit…), `MethodArgumentNotValidException` | 400 |
| `EntityNotFoundException` (airport not in the read model; for commands: no replica owns it) | 404 |
| `IllegalStateException` (IATA already registered, model already certified), `ObjectOptimisticLockingFailureException` | 409 |
| `RemoteServiceUnavailableException` (command for an airport whose owner replica does not answer) | 503 |
| `ResponseStatusException` (business error of the owner replica) | same status |


<a id="sec-3-2-events-published-amqp"></a>

##### 3.2 Events published (AMQP)

Exchange `aisafe.airports.events` (topic, durable), published only by the **owner** replica, after the commit. Payload `AirportEventPayload`: the **full state** of the airport (`iataCode`, `name`, `city`, `country`, `region`, `timezone`, `latitude`, `longitude`, `status`, `runways[]`, `certifiedModels`, `terminals`, `gates`, `services`, `photoUrls`, `operationalHours`, `contactEmail`, `contactPhone`) plus `version` (`@Version` of the write model). Contract: [Integration-Contracts §9.4](#sec-9-4-events-expected-from-the-other-services).

| `eventType` | Routing key | Raised by | Consumers |
|---|---|---|---|
| `AirportCreated` | `airport.created` | US106/US207 (and demo bootstrap) | every Airports replica (`REPLICATED_AIRPORT`); Flight Routes `KNOWN_AIRPORT` (B2) |
| `AirportUpdated` | `airport.updated` | US106a, US208; startup synchronisation | same |
| `AirportStatusChanged` | `airport.status-changed` | US109 | same |
| `AirportSyncRequested` | `airport-sync.requested` | a replica that has just started (payload `requestedBy`) | the other Airports replicas only (it does **not** match `airport.*`) |


<a id="sec-4-required-interfaces-2"></a>

#### 4. Required interfaces

| Component | Uses | Interface |
|---|---|---|
| `AirportsEventsListener` | RabbitMQ, queue `<instanceId>.airports` (+ `.dlq`) | bindings `airport.*`, `airport-sync.requested` on `aisafe.airports.events` |
| `FlightRoutesEventsListener` | RabbitMQ, queue `<instanceId>.flightroutes` (+ `.dlq`) | binding `route.*` on `aisafe.flightroutes.events` (`RouteCreated`, `RouteUpdated`) — replaces the HTTP bridge B5 |
| `PeerClient` | Airports peer replicas | the same command (`POST`/`PATCH`), `X-Peer-Hops: 1`, `X-Service-Key` |

Airports **no longer calls any other service over HTTP**.


<a id="sec-5-how-the-components-realise-the-requirements-of-assignment"></a>

#### 5. How the components realise the requirements of Assignment 2

| Requirement | Components involved |
|---|---|
| **CQRS** | commands in `command/` change `Airport` (write model); queries in `query/` read `REPLICATED_AIRPORT` and `KNOWN_ROUTE` (read models); the only link between both is the event |
| **AMQP + message broker** | `AirportEventEmitter` → `IntegrationEventRelay` → `EventPublisher` → `aisafe.airports.events`; `AirportsEventsListener` / `FlightRoutesEventsListener` consume one durable queue per instance |
| **External endpoints stay REST** | `AirportController` is unchanged; only the internals moved to CQRS |
| **Database-per-Service** | one H2 file per instance (`airportsdb-N`); no table is shared, other services' data arrives by event (`KNOWN_ROUTE`) |
| **≥ 2 instances** | `airports-1`, `airports-2` (scripts: `start-all -Replicas 2`) |
| Single owner per airport | `UpdateAirportService.onOwner` → `PeerClient.forwardToOwner`; only the owner publishes, so the events of one airport are ordered |
| Read-your-writes on the owner | the emitter applies the event to the local read model in the write transaction |
| At-least-once delivery, duplicates | `IdempotentEventHandler` + `JpaProcessedEventStore` (same transaction), upsert by id, `version` check |
| Poison messages | exception → bounded retry with back-off (`ConsumerRetry`) → `<queue>.dlq` |
| Replicas that missed events | `ReadModelSynchronizer` on `ApplicationReadyEvent` |
| Broker down | the replica stays live and keeps answering reads from its read model; readiness goes `DOWN`; an event that cannot be published after the commit is logged (no outbox) |


<a id="sec-6-cqrs-flow-write-event-projection-on-every-replica"></a>

#### 6. CQRS flow: write → event → projection on every replica

```text
POST/PATCH ─▶ command/*Service ──(1) save + flush──▶ write model AIRPORT (owned airports only)
                 │
                 └─(2) AirportEventEmitter: build ONE IntegrationEvent (full state + version)
                        ├─(3) AirportProjection → REPLICATED_AIRPORT of THIS replica          } same transaction
                        └─(4) OutgoingIntegrationEvent (Spring)                               }
                                       │ AFTER COMMIT
                                       ▼
                        IntegrationEventRelay ─▶ RabbitIntegrationEventTransport ─▶ [aisafe.airports.events]
                                                                                        │ airport.*
                         ┌──────────────────────────────────────────────┬───────────────┴──────────────┐
                         ▼                                              ▼                              ▼
               airports-1.airports                            airports-2.airports            flightroutes-N.airports
               (owner: eventId already processed → skipped)   AirportsEventsListener         KNOWN_AIRPORT (B2)
                                                              → AirportProjection → REPLICATED_AIRPORT

[aisafe.flightroutes.events] ── route.* ──▶ airports-N.flightroutes ─▶ RouteCountProjection ─▶ KNOWN_ROUTE (US210)

GET ─▶ query/*Service ─▶ REPLICATED_AIRPORT / KNOWN_ROUTE of this replica only (no peer calls)
```

| Read model (table) | Built from | Answers |
|---|---|---|
| `REPLICATED_AIRPORT` (+ runways, certifications, services, photos) | `AirportCreated`, `AirportUpdated`, `AirportStatusChanged` | US107, US108, US211, airport details of US210, IATA uniqueness check of US106 |
| `KNOWN_ROUTE` | Flight Routes `RouteCreated`, `RouteUpdated` | route counts per airport (US210) |
| `PROCESSED_EVENT` | every applied event | idempotency |

Sequence diagrams: [S1–S5 in Scenarios](#sec-4-scenarios-sequence-diagrams-2).

<a id="src-4-code-airports-airports-code"></a>

*Source: docs/4-code/airports/Airports-Code.md*


<a id="sec-c4-level-4-airports-service-code"></a>

### C4 Level 4 — Airports Service: Code

> Zoom into the components of [L3](#src-3-components-airports-airports-components): the significant classes, their relationships and the design patterns. Class names link to the source code.
> Source root: [code/airports/src/main/java/isep/psoft/aisafe](../code/airports/src/main/java/isep/psoft/aisafe)


<a id="sec-1-domain-model-2"></a>

#### 1. Domain model

![Airports-DM](4-code/airports/svg/Airports-DM.svg)


<a id="sec-aggregate"></a>

##### Aggregate

| Aggregate | Root | Value Objects | Invariants protected by the root |
|---|---|---|---|
| Airport | [`Airport`](../code/airports/src/main/java/isep/psoft/aisafe/airports/domain/Airport.java) | [`Coordinates`](../code/airports/src/main/java/isep/psoft/aisafe/airports/domain/Coordinates.java), [`Runway`](../code/airports/src/main/java/isep/psoft/aisafe/airports/domain/Runway.java), [`AirportStatus`](../code/airports/src/main/java/isep/psoft/aisafe/airports/domain/AirportStatus.java), [`IataCode`](../code/airports/src/main/java/isep/psoft/aisafe/airports/domain/IataCode.java) | IATA = 3 letters, upper case; name, city, country required; valid IANA timezone; coordinates in range; at least one runway, unique runway names, positive length, orientation 0–359; non-negative terminals/gates; a model is certified at most once; created `OPERATIONAL` |

- **The IATA code is the identity** (`@Id`), not a technical id: it is how the other services reference an airport (Flight Routes stores only the IATA of origin and destination), and it makes a lookup on any replica a primary-key read.
- `Airport` has no setters: its state changes only through `describeFacilities`, `updateContactDetails`, `updateDetails`, `changeStatus` and `certifyModel`. Value Objects are immutable and self-validating.
- `@Version` (optimistic locking) on the root: two concurrent changes of the same airport in the owner replica → the second fails with `409`.
- **External references by identity only:** certified aircraft models are kept by name (identity in Aircraft Management); Flight Routes references airports by IATA. No JPA association crosses a service or a replica.
- Collections (`runways`, `certifiedModels`, `services`, `photoUrls`) are exposed as unmodifiable views, so they can only change through the root.


<a id="sec-2-class-diagram-2"></a>

#### 2. Class diagram

![Airports-CD](4-code/airports/svg/Airports-CD.svg)


<a id="sec-3-design-rationale-responsibility-assignment-2"></a>

#### 3. Design rationale (responsibility assignment)

**Register airport (US106, US207) — command**

| Question: which class is responsible for... | Answer | Justification (patterns) |
|---|---|---|
| ...receiving the HTTP request and validating the input format? | `AirportController` + `CreateAirportDTO` (Bean Validation) | **Controller (REST)**, **DTO** |
| ...coordinating the use case and the transaction? | `command.RegisterAirportService` | **Application Service** (command side of **CQRS**) |
| ...checking that the IATA is not registered in any replica? | `AirportRepository.existsById` + `ReplicatedAirportRepository.existsById` | **Repository** — the read model already holds the airports of every replica, so no HTTP call is needed (best-effort, AP) |
| ...building a valid aggregate? | `AirportFactory` | **Factory / Creator** |
| ...enforcing the business rules (timezone, runways, …)? | `Airport`, `Runway`, `Coordinates` | **Information Expert / Aggregate Root / Value Object** |
| ...persisting it? | `AirportRepository.saveAndFlush` | **Repository** — stored in the replica that received the request (owner); flush so `@Version` is final |
| ...announcing the change? | `AirportEventEmitter.airportCreated` | **Domain/Integration Event**, **state-carrying event** (full state + version) |
| ...making the change visible on this replica at once? | `AirportProjection` called by the emitter in the same transaction | **Read-your-writes** on the owner |
| ...publishing it to the other replicas and services? | `IntegrationEventRelay` (`@TransactionalEventListener(AFTER_COMMIT)`) → `RabbitIntegrationEventTransport` → `EventPublisher` | **Publish after commit** (never announce a rolled-back change), **Strategy** for the transport (RabbitMQ in production, in-process bus in tests) |

**Certify model, change status, update details (US106a, US109, US208) — commands**

| Question | Answer | Justification |
|---|---|---|
| ...deciding whether the airport is local? | `UpdateAirportService.onOwner` | **Application Service** (one template method for the three commands, each with its own event type) |
| ...sending the command to the replica that stores the airport? | `PeerClient.forwardToOwner` | **Indirection** — an airport has a single owner, which is also its single event producer (events ordered per airport) |
| ...applying the change? | `Airport.certifyModel` / `changeStatus` / `updateDetails` | **Information Expert / Aggregate Root** |
| ...validating the status before forwarding? | `AirportStatus.from` | **Pure Fabrication / fail fast** (no network call for a `400`) |
| ...detecting concurrent changes? | `@Version` + `saveAndFlush` | **Optimistic Locking** |
| ...announcing it? | `AirportEventEmitter.airportUpdated` / `airportStatusChanged` | as above |

**Queries (US107, US108, US211, US210) — query side**

| Question | Answer | Justification |
|---|---|---|
| ...answering a GET with the airports of all replicas? | `query.SearchAirportsService` → `ReplicatedAirportRepository` | **CQRS read model** — a local read, no peer calls, no partial responses |
| ...keeping the read model up to date? | `AirportProjection` (fed by `AirportsEventsListener`) | **Projection**, **Idempotent Receiver** (`IdempotentEventHandler` + `JpaProcessedEventStore`), stale versions ignored |
| ...grouping by country/region? | `GroupAirportsService` (on the read model) | **Application Service** |
| ...obtaining the number of routes per airport? | `RouteCountProjection` → `KNOWN_ROUTE` (fed by `FlightRoutesEventsListener`) | **Event-carried state transfer** — routes belong to Flight Routes; Airports keeps only the copy it needs (tolerant reader: `FlightRouteEventPayload` has 5 fields) |
| ...ranking and joining airport details? | `AirportStatisticsService` | **Application Service** — ranking and top-N are Airports' job |
| ...mapping the read model to the API? | `AirportAssembler.toDTO(ReplicatedAirport)` | **Assembler** — same `AirportDTO`, so the REST contract did not change |

**Infrastructure of the event flow**

| Question | Answer | Justification |
|---|---|---|
| ...declaring queues, DLQs and bindings of this replica? | `AirportsMessagingConfiguration` (`MessagingTopology.subscribe`) | **Configuration**; one durable queue per instance and source service |
| ...routing the messages of one queue that carries two payload types? | `AirportsEventsListener` (payload read as `JsonNode`, converted by `eventType`) | **Message Router** |
| ...filling read models that missed events? | `ReadModelSynchronizer` + `AirportStateRepublisher` | **Pure Fabrication**; idempotent and version-checked, so repetitions are harmless |


<a id="sec-4-package-organization-2"></a>

#### 4. Package organization

| Package | Layer / L3 component | DDD / CQRS role |
|---|---|---|
| `airports.controllers` | Airport Controller | Interface (REST) |
| `airports.dto` | Airport Controller | Data Transfer Objects (records) |
| `airports.assemblers` | Airport Controller | Write model / read model → DTO mapping |
| `airports.command` | Command side, Event emitter & relay, Read-model synchronisation | Command handlers, event emission |
| `airports.query` | Query side, Projections | Query handlers, read model `REPLICATED_AIRPORT` |
| `airports.query.external` | Projections | Read model `KNOWN_ROUTE` (data owned by Flight Routes) |
| `airports.events`, `airports.events.external` | Event contracts | Published (`AirportEvents`, `AirportEventPayload`, `AirportSyncRequest`) and consumed (`FlightRouteEventPayload`) events |
| `airports.domain` | Domain model | Aggregate root, Value Objects (write model) |
| `airports.factories` | Domain model | Factory |
| `airports.repositories` | Repositories | Write-model repository (Spring Data JPA) |
| `airports.bootstrap` | Demo data | — |
| `infrastructure.messaging` | Message listeners, transport | AMQP adapters, `PROCESSED_EVENT` store |
| `infrastructure.security`, `infrastructure.config` | Security filters, OpenAPI | Infrastructure |
| `exceptions` | Controller | Exception → HTTP status mapping |


<a id="sec-5-implementation-notes-2"></a>

#### 5. Implementation notes

- **IATA normalisation** happens in the domain (`IataCode.normalize`), so `lis`, ` LIS ` and `LIS` are the same airport in every endpoint and every replica.
- **Events carry the full state** of the airport and its `version`, so a consumer never calls Airports back, a single event is enough to rebuild a row, and an older event (e.g. replayed from the DLQ) is ignored.
- **One queue per instance** (`airports-1.airports`, `airports-2.airports`): every replica receives every event. The owner also receives its own events, but it applied them in the write transaction, so they are skipped as duplicates (same `eventId`).
- **Startup synchronisation** fixes "a queue only receives events published after it exists": a replica republishes its owned airports and asks the others to do the same (`airport-sync.requested`, a routing key that does not match `airport.*`, so other services never see it).
- **Search filters** are applied in the read-model query; the repository receives values already lower-cased (and the name already as a `LIKE` pattern) to avoid SQL functions on `null` parameters.
- **US210** joins the counts of `KNOWN_ROUTE` with the details of `REPLICATED_AIRPORT`; inactive routes are counted (decision Q6). It keeps working while Flight Routes is down, with the routes it already knows.
- **Partial updates (US208)**: a `null` field is not changed; an empty string or empty list clears the field.
- **No transactional outbox**: if the broker is down at the moment of publishing, the change is committed and visible on the owner but the event is lost for the others (logged as an error). The next change of that airport, or the next startup synchronisation, carries the full state again.

<a id="src-5-scenarios-airports-airports-scenarios"></a>

*Source: docs/5-scenarios/airports/Airports-Scenarios.md*


<a id="sec-c4-1-airports-service-scenarios"></a>

### C4+1 — Airports Service: Scenarios

> The "+1" view: real use cases and end-to-end behaviour across containers and components. Each scenario validates [L2](#src-2-containers-containers), [L3](#src-3-components-airports-airports-components) and [L4](#src-4-code-airports-airports-code).


<a id="sec-1-user-stories-2"></a>

#### 1. User stories

| WP | US | Description | Actor |
|---|---|---|---|
| 2A | US106 | Register an airport with IATA code, name, city, country, timezone, coordinates and runways | Backoffice Operator |
| 2A | US106a | Add an aircraft-model certification to an airport | Backoffice Operator, ATCC |
| 2A | US107 | View an airport's details given its IATA code | Backoffice Operator, ATCC |
| 2A | US108 | Search airports by city, country or name | ATCC |
| 2A | US109 | Update an airport's operational status (operational, closed, under maintenance) | Backoffice Operator |
| 2B | US207 | Register an airport with optional photos and facilities (terminals, gates, services) | Backoffice Operator |
| 2B | US208 | Update airport details, including operational hours and contact information | Backoffice Operator |
| 2B | US210 | Statistics on the busiest airports by number of routes | Backoffice Operator |
| 2B | US211 | View airports grouped by region or country | ATCC |

**US209** (routes from/to an airport) belongs to WP#2B but is implemented by Flight Routes, which owns the routes (`GET /api/routes/by-airport/{iata}`). Supplied to other containers: **US107** is contract B2, used by Flight Routes in US110, US209, US212 and US216.


<a id="sec-decisions-on-open-points-2"></a>

##### Decisions on open points

- **Statuses (Integration-Contracts Q2):** `OPERATIONAL`, `CLOSED`, `UNDER_MAINTENANCE`, as listed in US109. Only `OPERATIONAL` lets Flight Routes schedule flights.
- **Region (US211):** an optional attribute of the airport (e.g. `Europe`), not derived from the country; airports without a region are grouped under `Unspecified`.
- **Photos (US207):** stored as URLs; file upload is out of scope.
- **Certifications (US106a, Q3):** stored by model name. They are not validated against Aircraft Management yet (that service has no implementation); Flight Routes does not read them (Q3 still open).


<a id="sec-2-acceptance-criteria-2"></a>

#### 2. Acceptance criteria

**Airports:** AC1 IATA exactly 3 letters, normalised to upper case (else `400`); AC2 name, city, country, timezone (IANA), coordinates in range and at least one runway are required (else `400`); AC3 an IATA already known (write model or read model) → `409`; AC4 created `OPERATIONAL`, `201` + `Location`; AC5 unknown status → `400`; AC6 a model certified twice → `409`; AC7 US208 changes only the fields sent; AC8 concurrent changes of the same airport → `409`.

**Queries:** AC9 US108 filters are combinable and case-insensitive, results sorted by IATA; AC10 US211 groups the airports of all replicas, `by` = `country` or `region` (else `400`); AC11 US210 ranks by route count (ties by IATA), `limit` 1–100 (default 5), with the airport details joined.

**Assignment 2 (CQRS, AMQP, Database-per-Service):**

- AC12 every GET is answered from the **local read model** of the replica, with the airports of **all** replicas; no request is forwarded to a peer and there is no partial response.
- AC13 every successful command publishes **one** event on `aisafe.airports.events` (`AirportCreated`, `AirportUpdated`, `AirportStatusChanged`) with the full state and `version`, **after the commit**; a failed command publishes nothing.
- AC14 the owner reads its own write immediately; the other replicas apply the event to their read model (eventual consistency).
- AC15 an event delivered twice is applied once; an event older than the stored version is ignored; an invalid event goes to the DLQ after bounded retries.
- AC16 a replica that starts (or missed events) recovers the airports of the other replicas (startup synchronisation).
- AC17 US210 counts routes from Flight Routes' `route.*` events (no HTTP call).
- AC18 each instance has its own database; at least two instances run.
- AC19 an airport is only modified by its owner replica; if the owner is down, commands on its airports → `503`, reads keep working.
- AC20 peer requests without valid `X-Service-Key` → `401`, `X-Peer-Hops > 1` → `400`; JWT + roles on every endpoint (`401`/`403`), every request audited.


<a id="sec-3-system-sequence-diagram-2"></a>

#### 3. System sequence diagram

"System" = any of the replicas.

![Airports-SSD](5-scenarios/airports/svg/Airports-SSD.svg)


<a id="sec-4-scenarios-sequence-diagrams-2"></a>

#### 4. Scenarios (sequence diagrams)

**S1 — Write → event → projection on every replica (US106; the same for US106a, US109, US208)**

![Airports-SD-WriteEventProjection](5-scenarios/airports/svg/Airports-SD-WriteEventProjection.svg)

**S2 — Query answered from the local read model (US107; US108 and US211 likewise)**

![Airports-SD-ReadModelQuery](5-scenarios/airports/svg/Airports-SD-ReadModelQuery.svg)

**S3 — Command forwarded to the owner replica, then propagated by event (US109; same for US106a, US208)**

![Airports-SD-OwnerCommand](5-scenarios/airports/svg/Airports-SD-OwnerCommand.svg)

**S4 — Read-model synchronisation when a replica starts**

![Airports-SD-StartupSync](5-scenarios/airports/svg/Airports-SD-StartupSync.svg)

**S5 — Busiest airports (US210) from Flight Routes events**

![Airports-SD-BusiestAirports](5-scenarios/airports/svg/Airports-SD-BusiestAirports.svg)


<a id="sec-5-tests-2"></a>

#### 5. Tests

From `code/`: `./mvnw -pl airports -am test` (no broker needed: messaging is off in tests; events travel through an in-process bus or are handed to the projections directly).

| Test class | Type | What is verified |
|---|---|---|
| [`AirportTest`](../code/airports/src/test/java/isep/psoft/aisafe/airports/domain/AirportTest.java) | Unit (domain) | IATA normalisation/format, coordinates and runway validation, required fields and IANA timezone, unique runways, created `OPERATIONAL`, duplicate certification, status changes, facilities, partial update of details |
| [`AirportsApplicationTests`](../code/airports/src/test/java/isep/psoft/aisafe/AirportsApplicationTests.java) | Context | The service starts with the shared configuration |
| **[`AirportCqrsTest`](../code/airports/src/test/java/isep/psoft/aisafe/messaging/AirportCqrsTest.java)** | **CQRS, one real replica** | projection (create, idempotency, stale versions, invalid payload, unknown type); read-your-writes and one event per command with the full state; nothing published on rollback; startup synchronisation (own request ignored); listener converts the wire format and routes by `eventType`; US210 counts from route events without double counting; no AMQP bean with messaging off |
| **[`AirportReplicaCollaborationTest`](../code/airports/src/test/java/isep/psoft/aisafe/distributed/AirportReplicaCollaborationTest.java)** | **Distributed** — two real replicas + [`InProcessEventBus`](../code/airports/src/test/java/isep/psoft/aisafe/support/InProcessEventBus.java) | scenarios below |

`AirportReplicaCollaborationTest`:

1. Each replica stores the airports it receives (`201` + `Location`).
2. GET on A of an airport registered on B → `200` from A's read model, with the B2 fields; unknown → `404`; invalid IATA → `400` (S2).
3. Search on A and on B → the same list, no partial response; filters on the read model.
4. Registering on A an IATA registered on B → `409` (detected in the read model).
5. Invalid registration → `400`.
6. Status, certification and details changed through A for an airport of B → executed by B, the event reaches both read models (S1, S3).
7. Grouping by country/region → airports of both replicas.
8. US210 from `RouteCreated` events delivered to both replicas; duplicate event not counted twice (S5).
9. Peer headers without/wrong service key → `401`; hops 2 → `400`.
10. No token → `401`; wrong role → `403`; unexpected method → `403`; health `UP`.
11. **Eventual consistency:** B disconnected from the bus misses a change made on A; after reconnecting, the next event (full state, newer version) makes it converge.
12. **Replica B stopped:** A still answers **all** airports (no partial response), including B's; a command on an airport of B → `503`.

**Postman:** [postman/Airports.postman_collection.json](5-scenarios/airports/postman/Airports.postman_collection.json) + [environment](5-scenarios/airports/postman/Airports.postman_environment.json), 2 replicas with the `demo` profile and RabbitMQ — folders: 0 setup (health incl. RabbitMQ, tokens), 1 queries on the read model, 2 command → event → read models (with a 1.5 s wait for the eventual-consistency reads), 3 US210 from Flight Routes events, 4 RabbitMQ evidence through the management API (exchange, queues with consumers and DLX, DLQ, bindings), 5 security, 6 replica failure (stop replica 2 before).


<a id="sec-6-demo-2"></a>

#### 6. Demo

From `code/` (Windows PowerShell; `.sh` equivalents exist):

1. Docker Desktop running; `copy ..\infra\.env.example ..\infra\.env` and set the RabbitMQ credentials (once).
2. `.\mvnw.cmd clean install -DskipTests` (after any code change: `.\mvnw.cmd -pl airports -am package -DskipTests`, with the replicas stopped).
3. `.\scripts\start-all.ps1 -Replicas 2 -Profiles demo` — starts RabbitMQ (docker compose) and two replicas of each service. Replica 1 loads OPO, LIS; replica 2 MAD, CDG.
4. RabbitMQ UI `http://localhost:15672`: exchange `aisafe.airports.events`; queues `airports-1.airports`, `airports-2.airports`, `airports-N.flightroutes` and their `.dlq`.
5. Logs `code/logs/airports-N.log`: `Published AirportCreated ...`, `Applied AirportUpdated for airport OPO (owner airports-1, ...)` on replica 2, `Republished the state of 2 owned airport(s) (sync requested by ...)`, `Applied RouteCreated for route ... OPO->LIS`.
6. Tokens: `POST :8083/auth/dev-token` `{"username":"atcc1","roles":["ATCC"]}` (and `["BACKOFFICE_OPERATOR"]`).
7. Run the Postman collection, or by hand:
   - `GET :8183/api/airports/OPO` → `200` from replica 2's read model (OPO belongs to replica 1).
   - `PATCH :8183/api/airports/OPO/status` `{"status":"CLOSED"}` → forwarded to replica 1; then `GET :8183/api/airports/OPO` → `CLOSED` (the event arrived).
   - `GET :8083/api/airports/statistics/busiest?limit=3` (Backoffice) → LIS 3, MAD 2, then CDG / FNC / OPO 1.
   - Stop replica 2 (`Stop-Process -Id (Get-Content logs\airports-2.pid)`) → `GET :8083/api/airports` still returns the 4 airports; `PATCH :8083/api/airports/MAD/status` → `503`.
   - Start it again (`.\scripts\run-instance.ps1` or `start-all`) → its log shows the startup synchronisation.

H2 console: `http://localhost:8083/h2-console` (JDBC URL `jdbc:h2:file:./data/airportsdb-1`): tables `AIRPORT` (write model), `REPLICATED_AIRPORT`, `KNOWN_ROUTE`, `PROCESSED_EVENT`.


<a id="sec-7-observations-and-alternatives"></a>

#### 7. Observations and alternatives

- **Consistency model:** AP with eventual consistency on reads; strong per airport on writes (single owner + `@Version`). The window is typically milliseconds; longer while a consumer is down (its events wait in its durable queue).
- **IATA uniqueness is best-effort:** the check runs on the read model, so two registrations of the same IATA on different replicas inside the window (or during a partition) can both succeed. Alternative: deterministic ownership (hash of the IATA → replica, the command is routed there), at the cost of write availability when that replica is down.
- **No transactional outbox:** if the broker is down when the relay publishes, the change is committed but the event is lost for the other replicas (logged). Alternative: an outbox table written in the same transaction and a relay that retries; here the next change of the airport, or the next startup synchronisation, carries the full state again.
- **Flight Routes has no replay:** routes published before `airports-N.flightroutes` existed are not received. A sync request like `airport-sync.requested` on Flight Routes would remove this.
- **Alternatives to one queue per instance:** competing consumers (one queue shared by the replicas) would deliver each event to only one replica, which does not work for replicated read models; Kafka (a log with offsets) would allow replays from the start instead of the synchronisation protocol.
- Certifications are not validated against Aircraft Management; it could consume `AircraftModelCreated` events to keep a local list of models.

<div style="page-break-before: always;"></div>

<a id="sec-flight-routes-wp3"></a>

## Flight Routes (WP3)

**Owner:** Tiago Caetano (1241945) — WP3 Flight Routes

<a id="src-3-components-flightroutes-flightroutes-components"></a>

*Source: docs/3-components/flightroutes/FlightRoutes-Components.md*


<a id="sec-c4-level-3-flight-routes-service-components"></a>

### C4 Level 3 — Flight Routes Service: Components

> Zoom into the **Flight Routes Service** container of [Level 2](#src-2-containers-containers): its major building blocks and how they collaborate. One replica is shown; the three replicas are identical.
> Lower levels: [L4 Code](#src-4-code-flightroutes-flightroutes-code) · [+1 Scenarios](#src-5-scenarios-flightroutes-flightroutes-scenarios)

![C4-L3-FlightRoutes-Components](3-components/flightroutes/svg/C4-L3-FlightRoutes-Components.svg)


<a id="sec-1-container-summary-3"></a>

#### 1. Container summary

| Property | Value |
|---|---|
| Bounded context | Flight Operations — owns `FlightRoute` and `ScheduledFlight` |
| Replicas | `flightroutes-1` :8084, `flightroutes-2` :8184, `flightroutes-3` :8284 |
| Database | H2 **file** per replica: `code/data/flightRoutesdb-1/2/3` — write model (owned rows), read models (rows of every replica), processed event ids |
| Messaging | Publishes on `aisafe.flightroutes.events`; consumes its own events from queue `<instanceId>.flightroutes` ([Integration-Contracts §9](#sec-9-assignment-2-event-contracts); flow in section 6) |
| Source code | [code/flightroutes](../code/flightroutes) |
| API | `http://localhost:8084/swagger-ui.html` (any replica) |
| Supplies to other containers | Aircraft Management: B4b minutes per aircraft (US204, US206), B6 compatible routes (US203); Airports: B5 route counts per airport (US210) — all **service-only** ([Integration-Contracts §2.8](#sec-2-8-service-only-endpoints)), all answered from read models. Events `RouteCreated`, `RouteUpdated`, `ScheduledFlightCreated` for any consumer |
| Consumes from other containers | Airports: B2 airport by IATA; Aircraft Management: B1 aircraft and aircraft model (HTTP). Event consumer for both ready and off ([Integration-Contracts §9](#sec-9-assignment-2-event-contracts)) |


<a id="sec-2-components-3"></a>

#### 2. Components

The module is split into a **command side** (writes) and a **query side** (reads) — CQRS. Both share the domain, the controllers and the `common` infrastructure.

| Component | Technology / classes | Responsibility |
|---|---|---|
| **Security & Observability filters** | `common` filters + [`FlightRoutesAuthorizationRules`](../code/flightroutes/src/main/java/isep/psoft/aisafe/infrastructure/security/FlightRoutesAuthorizationRules.java) | Correlation id, audit log, `X-Service-Key` check (required on peer calls and on the service-only paths listed in `aisafe.security.service-only-paths`), JWT authentication, role rules per endpoint |
| **Controllers** | [`FlightRouteController`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/controllers/FlightRouteController.java), [`ScheduledFlightController`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/controllers/ScheduledFlightController.java) | Unchanged REST API: POST/PATCH go to the command side, every GET to the query side |
| **Command side** | package [`command`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/command): `CreateFlightRouteService` (US110), `UpdateFlightRouteService` (US112), `CreateScheduledFlightService` (US212) | Validate (business rules, remote checks), write the **owner's** write model, emit one event. Checks that need data of every replica (route uniqueness, route lookup, schedule overlap) read the local read models |
| **Event emitter and relay** | `FlightRoutesEventEmitter`, `OutgoingIntegrationEvent`, `IntegrationEventRelay`, `IntegrationEventTransport` (+ `infrastructure.messaging.RabbitIntegrationEventTransport`) | Build one `IntegrationEvent`, apply it to the local read model **in the write transaction** (read-your-writes), and publish the same event after the commit through `common`'s `EventPublisher` |
| **Write model** | `FlightRouteRepository`, `ScheduledFlightRepository` (Spring Data JPA) | Rows **owned** by this replica only; used only by the command side and the demo bootstrap |
| **Query side** | package [`query`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/query): `SearchFlightRoutesService` (US113, US114, US203), `ViewRoutesByAirportService` (US209), `GetRouteHistoryService` (US111), `CountRoutesByAirportService` (US210), `ListActiveRoutesService` (US214), `CalculateNetworkDistanceService` (US215), `SearchAlternativeRoutesService` (US216), `ViewScheduledFlightsByAircraftService` (US213), `ScheduledFlightStatisticsService`, `CalculateOperationalHoursService` (US206), `Pages` | Answer every GET from **this replica's read models**: no peer call, no aggregation, never `X-Partial-Response` |
| **Read models** | `ReplicatedRoute` (+ `ReplicatedRouteHistory`), `ReplicatedScheduledFlight` and their repositories | Copies of the routes (with history) and flights of **every** replica, with owner, source version and last event |
| **Projections** | `FlightRoutesEventRouter`, `RouteProjection`, `ScheduledFlightProjection`, `infrastructure.messaging.JpaProcessedEventStore` | Apply events idempotently (eventId recorded in the same transaction), ignore stale versions and unknown types |
| **Event listener** | `FlightRoutesEventsListener` (`@RabbitListener`), `infrastructure.messaging.FlightRoutesMessagingConfiguration` | Consume `route.*` and `scheduled-flight.*` from this replica's queue; ack after commit; bounded retry then DLQ (`common`) |
| **External read models** *(off by default)* | package `query.external`: `KnownAircraft`, `KnownAircraftModel`, `KnownAirport`, `ExternalEventsProjection`, `ExternalEventsListener`, `ExternalReadModels`; `events.external` (contracts) | Consumer of Aircraft Management / Airports events, enabled with `aisafe.flightroutes.external-events.enabled=true` once they publish |
| **Anti-Corruption Layer** | `AirportClient`, `AircraftClient` → `AirportSnapshot`, `AircraftSnapshot`; `RestClientConfig` | External read model first (when enabled), else HTTP B1/B2 |
| **Strategies** | `RouteSortStrategy` (`PopularitySortStrategy`, `DistanceSortStrategy`), `RouteSearchStrategy` (`MinStopsRouteSearch`) | Interchangeable sorting (US214) and alternative-route algorithm (US216), applied to read-model views |
| **Domain model** | `domain` + `factories` packages | Aggregates `FlightRoute` and `ScheduledFlight`, Value Objects, views (`RouteSummary`, `Itinerary`, `RouteUsage`) — see [L4](#src-4-code-flightroutes-flightroutes-code) |
| **Event contracts** | package `events`: `RouteEvents`, `RouteEventPayload`, `ScheduledFlightEvents`, `ScheduledFlightEventPayload` | Published language of Flight Routes (names, routing keys, payload records) |
| **PeerClient** *(common)* | [`PeerClient`](../code/common/src/main/java/isep/sidis/common/peers/PeerClient.java) | Only `forwardToOwner`: a PATCH for a route owned by another replica |
| **ReplicatedServiceClient / ResilientExecutor** *(common)* | `ReplicatedServiceClient`, `ResilientExecutor`, `CircuitBreaker` | Round-robin + failover over the replicas of Airports / Aircraft Management; timeouts, retry with exponential backoff, circuit breaker per target |
| *Demo data* | `DemoDataBootstrap` (profile `demo`) | On `ApplicationReadyEvent`, inserts this replica's demo routes/flights **only if missing** and emits their events like any other write |

The `common` components are described in [common — Components](#src-3-components-common-common-components).


<a id="sec-3-provided-interfaces-rest-api-2"></a>

#### 3. Provided interfaces (REST API)

Every endpoint is served by every replica. **Every GET answers from the local read models**, which contain the data of all replicas (eventually consistent: a write made on another replica appears when its event arrives).

Endpoints marked **service-only** are listed in `aisafe.security.service-only-paths` (`application.properties`): they are called by other AISafe services, which send `X-Service-Key` automatically. A request without the key gets `401 {"error":"This endpoint is only available to AISafe services."}` even with a valid JWT; with the key, the role rule below still applies.

**Flight routes — `/api/routes`**

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/routes` | US110 | command | `CreateRouteDTO` (originIATA, destIATA, estimatedFlightTime, minRange, minCapacity) | `201` `FlightRouteDTO` | ATCC |
| GET | `/api/routes/{id}` | US113 | query | route ID | `200` `FlightRouteDTO` | ATCC |
| GET | `/api/routes/search?origin=&dest=` | US114 | query | optional IATA codes | `200` `List<FlightRouteDTO>` | ATCC |
| PATCH | `/api/routes/{id}` | US112 | command (owner) | `UpdateRouteDTO` (any of minRange, minCapacity, estimatedFlightTime, status) | `200` `FlightRouteDTO` | ATCC, BACKOFFICE_OPERATOR |
| GET | `/api/routes/{id}/history` | US111 | query | route ID | `200` `List<RouteHistoryDTO>` | ATCC |
| GET | `/api/routes/by-airport/{iataCode}` | US209 | query | IATA code | `200` `List<FlightRouteDTO>` | ATCC |
| GET | `/api/routes/active?sortBy=` | US214 | query | `popularity` (default) / `distance` | `200` `List<FlightRouteDTO>` with `usageCount` | ATCC |
| GET | `/api/routes/network/total-distance` | US215 | query | — | `200` `NetworkDistanceDTO` | ATCC |
| GET | `/api/routes/alternatives?origin=&dest=` | US216 | query | IATA codes | `200` `List<ItineraryDTO>` | ATCC |
| GET | `/api/routes/compatible?range=&capacity=` | US203 (B6) — **service-only** | query | aircraft range and capacity | `200` `List<FlightRouteDTO>` | ATCC, MAINTENANCE_SUPERVISOR, MAINTENANCE_TECHNICIAN |
| GET | `/api/routes/statistics/count-by-airport` | US210 (B5) — **service-only** | query | — | `200` `Map<IATA, Long>` | BACKOFFICE_OPERATOR |

**Scheduled flights — `/api/scheduled-flights`**

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/scheduled-flights` | US212 | command | `CreateScheduledFlightDTO` (aircraftRegistration, routeID, date, time) | `201` `ScheduledFlightDTO` + links | ATCC |
| GET | `/api/scheduled-flights/{id}` | — | query | flight ID | `200` `ScheduledFlightDTO` | ATCC |
| GET | `/api/scheduled-flights?aircraft=&page=&size=` | US213 | query | registration + pagination | `200` `PagedModel<ScheduledFlightDTO>` | ATCC |
| GET | `/api/scheduled-flights/search?aircraft=&date=&time=` | US213/US212 | query | registration, optional date/time | `200` `List<ScheduledFlightDTO>` | ATCC |
| GET | `/api/scheduled-flights/operational-hours` | B4a — **service-only** | query | pagination | `200` `Page<AircraftOperationalHoursDTO>` | ATCC |
| GET | `/api/scheduled-flights/statistics/usage-by-route` | US214 — **service-only** | query | — | `200` `Map<routeId, Long>` | ATCC |
| GET | `/api/scheduled-flights/statistics/minutes-by-aircraft` | US204, US206 (B4b) — **service-only** | query | — | `200` `Map<registration, Long>` | ATCC, BACKOFFICE_OPERATOR |

The Assignment 2 proof-of-concept endpoint `/api/routes/replicated` was **removed**: the endpoints above now read the same read model.

Infrastructure endpoints (from `common` / Spring Boot): `GET /actuator/health` (everything, including peers, circuits and RabbitMQ), `GET /actuator/health/liveness` (JVM serves HTTP; used by `start-all`), `GET /actuator/health/readiness` (includes RabbitMQ), `POST /auth/dev-token` (development only), `/swagger-ui.html`.

**Errors** — body `{ "error": "<message>" }` (Bean Validation: `{ "<field>": "<message>" }`):

| Exception | HTTP |
|---|---|
| `IllegalArgumentException`, `MethodArgumentNotValidException` | 400 |
| `EntityNotFoundException` | 404 |
| `IllegalStateException`, `ObjectOptimisticLockingFailureException` (overlapping updates, see §5) | 409 |
| missing `X-Service-Key` on a service-only endpoint, missing/invalid JWT (empty body) | 401 |
| `RouteRequirementsNotMetException` | 422 |
| `RemoteServiceUnavailableException` (no replica of a remote service answered, or the owner replica of the route is down) | 503 |
| `ResponseStatusException` (remote 401/403, business error of the owner replica) | same status |


<a id="sec-4-required-interfaces-3"></a>

#### 4. Required interfaces

| Component | Calls | Endpoint / channel |
|---|---|---|
| `AirportClient` | Airports (all replicas) | `GET /api/airports/{iata}` (B2), unless `KNOWN_AIRPORT` has it |
| `AircraftClient` | Aircraft Management (all replicas) | `GET /api/aircrafts/{reg}`, `GET /api/aircraft-models/{model}` (B1), unless `KNOWN_AIRCRAFT(_MODEL)` has it |
| `PeerClient` | Flight Routes peer replicas | `PATCH /api/routes/{id}` forwarded to the owner, `X-Peer-Hops: 1` |
| `RabbitIntegrationEventTransport` | RabbitMQ | publish to `aisafe.flightroutes.events` |
| `FlightRoutesEventsListener` | RabbitMQ | consume `<instanceId>.flightroutes` |
| `ExternalEventsListener` (off) | RabbitMQ | consume `<instanceId>.aircraftmanagement`, `<instanceId>.airports` |


<a id="sec-5-how-the-components-realise-the-distribution-requirements-2"></a>

#### 5. How the components realise the distribution requirements

| Requirement | Components involved |
|---|---|
| CQRS: separate write and read models | `command` services → write model; `query` services → read models; events in between |
| Every replica sees every route and flight (US113, US114, US203, US209, US111, US213) | events → `FlightRoutesEventsListener` → `FlightRoutesEventRouter` → `RouteProjection` / `ScheduledFlightProjection` → `REPLICATED_*` |
| Statistics over all replicas (US206, US210, US214) | `ScheduledFlightStatisticsService`, `CountRoutesByAirportService` on the read models (no sums of partial results) |
| Whole-network queries (US214, US215, US216) | `ReplicatedRouteRepository.findAllActive` → strategies |
| Read-your-writes on the owner | `FlightRoutesEventEmitter` applies the event to the local read model in the write transaction |
| Single owner per entity (US112) | `UpdateFlightRouteService` → `PeerClient.forwardToOwner`; only the owner publishes the entity's events (in order) |
| Concurrent updates of a route (US112) | `FlightRoute` `@Version` on the owner replica: two **overlapping** PATCHes give one `200` and one `409` (`GlobalExceptionHandler`). **Known limitation:** the version is not returned by GET nor accepted by PATCH (no `ETag`/`If-Match`), so an update from stale data is not detected ([Integration-Contracts §8](#sec-8-known-limitations)) |
| Reliable consumption | durable queue per replica, ack after commit, bounded retry, DLQ, `JpaProcessedEventStore` (idempotency) |
| Broker down | writes still committed (event lost, logged), reads served from read models, liveness `UP` / readiness `DOWN` |
| Database per instance, survives restarts | file H2 per replica; demo bootstrap inserts only missing rows |
| Calls to other services with failover | ACL → `ReplicatedServiceClient` → `ResilientExecutor` |
| Security and audit | filter chain of `common` + `FlightRoutesAuthorizationRules`; service-only endpoints via `aisafe.security.service-only-paths` |

The system-wide decisions (consistency model, fault tolerance, security) are in [L2 §3](#sec-3-distribution-design-decisions), including messaging reliability and its known limitations ([L2 §3.4–3.6](#sec-3-4-fault-tolerance)); the event contracts in [Integration-Contracts §9](#sec-9-assignment-2-event-contracts).


<a id="sec-6-cqrs-flow-write-event-projection-on-every-replica-2"></a>

#### 6. CQRS flow: write → event → projection on every replica

```text
POST/PATCH ─▶ command/*Service ──(1) save + flush──▶ write model (FLIGHT_ROUTE / SCHEDULED_FLIGHT, owned rows only)
                 │
                 └─(2) FlightRoutesEventEmitter: build ONE IntegrationEvent
                        ├─(3) FlightRoutesEventRouter → projection → read model of THIS replica   } same transaction
                        └─(4) OutgoingIntegrationEvent (Spring)                                     }
                                       │ AFTER COMMIT
                                       ▼
                        IntegrationEventRelay ─▶ RabbitIntegrationEventTransport ─▶ [aisafe.flightroutes.events]
                                                                                       │ route.*, scheduled-flight.*
                              ┌────────────────────────────────────────────────────────┼──────────────────────┐
                              ▼                                                        ▼                      ▼
                 flightroutes-1.flightroutes                              ...-2.flightroutes       ...-3.flightroutes
                 (owner: eventId already processed → skipped)             FlightRoutesEventsListener → router → projection
                                                                          → REPLICATED_ROUTE / REPLICATED_SCHEDULED_FLIGHT

GET ─▶ query/*Service ─▶ REPLICATED_* tables of this replica only (no peer calls, no X-Partial-Response)
```

| Read model (table) | Built from | Answers |
|---|---|---|
| `REPLICATED_ROUTE` (+ `REPLICATED_ROUTE_HISTORY`) | `RouteCreated`, `RouteUpdated` | US113 by id, US114 search, US209 by airport, US111 history, US203 compatible (B6 provider), US210 count-by-airport (B5 provider), US214/215/216 network; uniqueness check of US110 |
| `REPLICATED_SCHEDULED_FLIGHT` | `ScheduledFlightCreated`, `ScheduledFlightStatusChanged` | US213 flights by aircraft / search / by id, US214 popularity, US206 operational hours and minutes-by-aircraft (B4a/B4b provider); overlap check of US212 |
| `KNOWN_AIRCRAFT`, `KNOWN_AIRCRAFT_MODEL`, `KNOWN_AIRPORT` (off by default) | Aircraft Management / Airports events ([Integration-Contracts §9.4](#sec-9-4-events-expected-from-the-other-services)) | B1 / B2 lookups once enabled |
| `PROCESSED_EVENT` | every applied event | idempotency |

The former endpoint `/api/routes/replicated` was **removed**: the existing GET endpoints now answer from the same read model, so it was redundant. Each database is a file per replica (`code/data/flightRoutesdb-N.mv.db`), so the read models survive restarts. Demo data (`demo` profile) is inserted on `ApplicationReadyEvent`, only when missing, and published like any other write by the replica that inserts it. Sequence diagrams: [SD-WriteEventProjection and SD-ReadModelQuery](#src-5-scenarios-flightroutes-flightroutes-scenarios).

<a id="src-4-code-flightroutes-flightroutes-code"></a>

*Source: docs/4-code/flightroutes/FlightRoutes-Code.md*


<a id="sec-c4-level-4-flight-routes-service-code"></a>

### C4 Level 4 — Flight Routes Service: Code

> Zoom into the components of [L3](#src-3-components-flightroutes-flightroutes-components): the significant classes, their relationships and the design patterns. Class names link to the source code.
> Source root: [code/flightroutes/src/main/java/isep/psoft/aisafe](../code/flightroutes/src/main/java/isep/psoft/aisafe)


<a id="sec-1-domain-model-3"></a>

#### 1. Domain model

![FlightRoutes-DM](4-code/flightroutes/svg/FlightRoutes-DM.svg)


<a id="sec-aggregates-2"></a>

##### Aggregates

| Aggregate | Root | Value Objects | Invariants protected by the root |
|---|---|---|---|
| Flight Route | [`FlightRoute`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/domain/FlightRoute.java) | `RouteDistance`, `RouteRequirements`, `EstimatedFlightTime`, `RouteStatus`, `RouteHistory` | Required origin/destination; non-negative distance; positive requirements and flight time; valid status transitions; every change recorded in the history |
| Scheduled Flight | [`ScheduledFlight`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/domain/ScheduledFlight.java) | [`RouteReference`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/domain/RouteReference.java), `FlightSchedule`, `FlightStatus` | Required aircraft, route, date and time; created as `SCHEDULED` |

- `FlightRoute` has no setters: its state only changes through `updateDetails` and `changeStatus`, which guarantees a complete history (US111). Value Objects are immutable and self-validating; on update they are **replaced**. Routes are never deleted: deactivation is a status change.
- Both roots have `@Version` (optimistic locking). For `FlightRoute`, two **overlapping** updates on the owner replica give one success and one `409` (`ObjectOptimisticLockingFailureException` in `GlobalExceptionHandler`). The version is not part of `FlightRouteDTO` or `UpdateRouteDTO` (no `ETag`/`If-Match`), so a PATCH built from stale data is not detected: sequential updates are last-writer-wins (known limitation). The version **is** part of every event payload, so consumers drop stale events. A `ScheduledFlight` is never updated after it is created; the "one flight per aircraft and slot" rule is a check on the flight read model before the insert, not a database constraint.
- **`ScheduledFlight` → `FlightRoute` by identity.** The route may be owned by another replica, so a JPA association (foreign key/JOIN) is impossible. `RouteReference` keeps the `routeId` and a snapshot of the data the flight needs (origin, destination, flight time); the snapshot also preserves the flight as scheduled if the route changes later.
- **Views** (not persisted): [`RouteSummary`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/domain/RouteSummary.java) — a replica-independent view of a route, created from the write model (`FlightRoute.toSummary()`) or from the read model (`ReplicatedRoute.toSummary()`); `Itinerary` (US216); `RouteUsage` (US214).
- **Read models** (persisted, query side): [`ReplicatedRoute`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/query/ReplicatedRoute.java) (+ `ReplicatedRouteHistory`) and [`ReplicatedScheduledFlight`](../code/flightroutes/src/main/java/isep/psoft/aisafe/flightroutes/query/ReplicatedScheduledFlight.java): denormalised copies built only from events, with `sourceVersion`, `ownerInstance`, `lastEventId` and `lastEventAt`. They are not aggregates: nothing but a projection writes them.
- Other aggregates are referenced by identity only: `FlightRoute` → Airport (IATA code), `ScheduledFlight` → Aircraft (registration).


<a id="sec-2-class-diagrams"></a>

#### 2. Class diagrams

**Flight routes (US110–US114, US209, US203, US210, US214–US216): command and query sides**

![FlightRoutes-CD-Routes](4-code/flightroutes/svg/FlightRoutes-CD-Routes.svg)

**Scheduled flights (US212, US213, US206)**

![FlightRoutes-CD-ScheduledFlights](4-code/flightroutes/svg/FlightRoutes-CD-ScheduledFlights.svg)

**Events: write → event → projection (Assignment 2)**

![FlightRoutes-CD-Events](4-code/flightroutes/svg/FlightRoutes-CD-Events.svg)


<a id="sec-3-design-rationale-responsibility-assignment-3"></a>

#### 3. Design rationale (responsibility assignment)

**Create route (US110)**

| Question: which class is responsible for... | Answer | Justification (patterns) |
|---|---|---|
| ...receiving the HTTP request? | `FlightRouteController` | **Controller (REST)** |
| ...coordinating the use case and the transaction? | `command.CreateFlightRouteService` | **Application Service** (command side, CQRS) |
| ...checking for a duplicate route in every replica? | `ReplicatedRouteRepository.existsByOriginAndDestination` | **Repository** on the read model (eventually consistent) |
| ...obtaining the airports' coordinates? | `AirportClient` | **Anti-Corruption Layer / Indirection** (local external read model first, then HTTP) |
| ...calculating the distance? | `DistanceCalculatorService` | **Domain Service** (Haversine) |
| ...building a valid aggregate? | `FlightRouteFactory` | **Factory / Creator** |
| ...recording the creation in the history? | `FlightRoute` | **Information Expert / Aggregate Root** |
| ...persisting it? | `FlightRouteRepository.saveAndFlush` | **Repository** — stored in (and owned by) the replica that received the request; flushed so the version is final |
| ...announcing it? | `FlightRoutesEventEmitter.routeCreated` | **Domain/Integration event**, **Publisher-Subscriber**; applied locally in the transaction, published after the commit |
| ...building the response? | `FlightRouteAssembler` | **DTO / Assembler** |

**Update or deactivate route (US112, US111)**

| Question | Answer | Justification |
|---|---|---|
| ...loading the route? | `FlightRouteRepository` (write model) | **Repository** |
| ...sending the command to the replica that owns the route? | `PeerClient.forwardToOwner` | **Indirection** — a route has a single owner (and a single event producer) |
| ...applying the partial update, recording only changed values? | `FlightRoute.updateDetails` | **Information Expert / Aggregate Root** |
| ...validating the status transition? | `FlightRoute.changeStatus` | **Information Expert** |
| ...detecting concurrent updates? | `@Version` (overlapping updates only; the version is not exposed in the API) | **Optimistic Locking** |
| ...propagating the new state and history to every replica? | `FlightRoutesEventEmitter.routeUpdated` → `RouteProjection` | **State-carrying event**; the history travels in the payload |

**Create scheduled flight (US212)**

| Question | Answer | Justification |
|---|---|---|
| ...coordinating validations and creation? | `command.CreateScheduledFlightService` | **Application Service** |
| ...obtaining aircraft status, capacity and range? | `AircraftClient` → `AircraftSnapshot` | **ACL** — two remote resources (aircraft + model) in one local view |
| ...finding the route of any replica? | `ReplicatedRouteRepository.findById` → `ReplicatedRoute.toSummary` | **Repository** on the read model |
| ...knowing whether the route is active and its requirements are met? | `RouteSummary.isActive`, `RouteSummary.isMetBy` → `RouteRequirements.isMetBy` | **Information Expert** |
| ...knowing whether the aircraft is available / airports operational? | `AircraftSnapshot.isAvailable`, `AirportSnapshot.isOperational` | **Information Expert** |
| ...checking overlapping flights of every replica? | `ReplicatedScheduledFlightRepository.findConflicting` | **Repository** on the read model |
| ...instantiating the flight and its route reference? | `ScheduledFlightFactory`, `RouteReference.of` | **Factory / Creator** |
| ...announcing it? | `FlightRoutesEventEmitter.scheduledFlightCreated` | **Integration event** |
| ...adding HATEOAS links? | `ScheduledFlightAssembler` | **Assembler** (`RepresentationModelAssembler`); links point to the replica that answers, which can serve them from its own read model |

**Network queries (US214, US215, US216)**

| Question | Answer | Justification |
|---|---|---|
| ...obtaining the active routes of every replica? | `ReplicatedRouteRepository.findAllActive` | **Repository** on the read model (CQRS query side) |
| ...computing popularity across replicas? | `ScheduledFlightStatisticsService.usageByRoute` → `ReplicatedScheduledFlightRepository.countByRoute` | One `GROUP BY` on the flight read model |
| ...sorting by the selected criterion? | `RouteSortStrategy` (`PopularitySortStrategy`, `DistanceSortStrategy`) | **Strategy / Protected Variation** — new criterion = new bean |
| ...finding alternative itineraries? | `RouteSearchStrategy` (`MinStopsRouteSearch`, BFS) | **Strategy** (Forum conversation 013) |
| ...summing the network distance? | `CalculateNetworkDistanceService` | Sum over the active routes of the read model |

**Events (Assignment 2)**

| Question | Answer | Justification |
|---|---|---|
| ...building the event once, with one eventId? | `FlightRoutesEventEmitter` | **Pure Fabrication**; the same instance is applied locally and published |
| ...giving the owner read-your-writes without a broker? | `FlightRoutesEventEmitter` → `FlightRoutesEventRouter.apply` inside the write transaction | Same transaction: write model, read model and processed eventId commit together |
| ...publishing only committed changes? | `IntegrationEventRelay` (`@TransactionalEventListener(AFTER_COMMIT)`) → `IntegrationEventTransport` | **Observer**; the transport is an interface (RabbitMQ in production, in-process bus in tests) — **Protected Variation** |
| ...dispatching an incoming event to the right read model? | `FlightRoutesEventRouter` (by `eventType`, JSON payload converted to the record) | **Indirection**; one queue carries several payload types |
| ...ignoring duplicates and stale events? | `IdempotentEventHandler` + `JpaProcessedEventStore`; `ReplicatedRoute.isNewerThan` / `ReplicatedScheduledFlight.isNewerThan` | **Idempotent Receiver** |


<a id="sec-4-package-organization-3"></a>

#### 4. Package organization

| Package | Layer / L3 component | DDD / CQRS role |
|---|---|---|
| `flightroutes.controllers`, `dto`, `assemblers` | Controllers | Published Language (API contract separate from the domain) |
| `flightroutes.command` | Command side, event emitter and relay | Application Services that change state; outbound events |
| `flightroutes.query` | Query side, read models, projections, event listener | Read models + query services + inbound events |
| `flightroutes.query.external` | External read models (off) | Copies of Aircraft Management / Airports data fed by their events |
| `flightroutes.events`, `events.external` | Event contracts | Published Language of the events (own and consumed) |
| `flightroutes.services`, `services.strategy` | Domain service, strategies | `DistanceCalculatorService`; sorting and route-search strategies |
| `flightroutes.domain`, `factories` | Domain model | Entities, Value Objects, Aggregates, Views, Factories |
| `flightroutes.repositories` | Write model | One repository per Aggregate Root (owned data only) |
| `flightroutes.clients` | Anti-Corruption Layer | ACL |
| `flightroutes.bootstrap` | Demo data | profile `demo`, on `ApplicationReadyEvent` |
| `infrastructure.messaging` | Messaging | Queue subscription, Rabbit transport, JPA processed-event store, external subscriptions |
| `infrastructure.security`, `infrastructure.config`, `exceptions` | Security & config | Security rules, OpenAPI, error mapping |


<a id="sec-5-implementation-notes-3"></a>

#### 5. Implementation notes

- **Remote access:** `RestClientConfig` creates one `ReplicatedServiceClient` per remote service with all its replicas. Clients map responses: `404` → `EntityNotFoundException`, `401/403` → `ResponseStatusException`, no replica available → `RemoteServiceUnavailableException` (`503`). With `aisafe.flightroutes.external-events.enabled=true` they first ask `ExternalReadModels`.
- **Write path:** `saveAndFlush` (so `@Version` is final) → `FlightRoutesEventEmitter` (`Propagation.MANDATORY`: it must run inside the write transaction) → local projection → `OutgoingIntegrationEvent` → after commit `IntegrationEventRelay` → `RabbitIntegrationEventTransport` → `EventPublisher.publish(event, routingKey)` (same `eventId`).
- **Read path:** every query service reads `ReplicatedRouteRepository` / `ReplicatedScheduledFlightRepository` only. No `PeerClient` call, no merging, no `X-Partial-Response`. `Pages.of` paginates the (already complete) list.
- **Partial update:** all `UpdateRouteDTO` fields are optional; `updateDetails` ignores `null`/unchanged values and records nothing if nothing changes.
- **History:** `RouteHistory` is an `@ElementCollection` (`ROUTE_HISTORY_LOG`) of the write model; the whole history travels in `RouteEventPayload.history` and is stored in `REPLICATED_ROUTE_HISTORY` (`@OrderColumn`), so US111 is answered by any replica. `RouteHistoryDTO` uses `@JsonInclude(NON_NULL)`.
- **Statistics without JOINs:** `ReplicatedScheduledFlightRepository.countByRoute` / `sumMinutesByAircraft` group the flights of all replicas (flight time copied from the route at scheduling).
- **Tolerant reader:** event payloads are read with `FAIL_ON_UNKNOWN_PROPERTIES` off; DTOs keep `@JsonIgnoreProperties(ignoreUnknown = true)`.
- **Database:** `jdbc:h2:file:./data/flightRoutesdb-N` (`ddl-auto=update`); tests override it with in-memory H2 (`src/test/resources/config/application.properties`).


<a id="sec-6-configuration-files-2"></a>

#### 6. Configuration files

| File | Content |
|---|---|
| [`application.properties`](../code/flightroutes/src/main/resources/application.properties) | Defaults (= replica 1), file database, remote URLs, resilience, security (including `aisafe.security.service-only-paths`), messaging, `aisafe.flightroutes.external-events.enabled`, liveness/readiness groups, logging |
| `application-instance1/2/3.properties` | Port, instance id, database file, peers and demo data of each replica |
| `application-demo.properties` / `application-tls.properties` | Demo data / HTTPS |


<a id="sec-7-code-level-observations-2"></a>

#### 7. Code-level observations

- `FlightStatus` transitions remain future work (conversation 006); `ScheduledFlightStatusChanged` is already handled by the read model.
- No transactional outbox: an event is lost if publishing fails after the commit ([L2 §3.6](#sec-3-6-known-limitations-of-messaging)).
- Static peer list: adding a replica requires updating the others' configuration (only used to forward commands).


<a id="sec-8-tests"></a>

#### 8. Tests

| Test | What it proves |
|---|---|
| [`ReplicaCollaborationTest`](../code/flightroutes/src/test/java/isep/psoft/aisafe/distributed/ReplicaCollaborationTest.java) | Two real replicas exchanging events through an in-process bus (`support/InProcessEventBus`, JSON like the broker): read-your-writes, convergence, uniqueness on the read model, forwarding to the owner, history from the read model, cross-replica flights and statistics, liveness/readiness, reads with a replica down, `503` for writes owned by it |
| [`ReadModelProjectionsTest`](../code/flightroutes/src/test/java/isep/psoft/aisafe/messaging/ReadModelProjectionsTest.java) | Both projections behind the existing GET endpoints: idempotency, stale versions, unknown types, JSON payloads, B5/B6 from the read model, flight queries and statistics |
| [`ExternalEventsScaffoldingTest`](../code/flightroutes/src/test/java/isep/psoft/aisafe/messaging/ExternalEventsScaffoldingTest.java) | Aircraft/airport events replace B1/B2 when enabled (route created with Airports down), HTTP fallback on a miss, nothing used when disabled |
| [`RouteEventsBrokerTest`](../code/flightroutes/src/test/java/isep/psoft/aisafe/messaging/RouteEventsBrokerTest.java) | Same over a real RabbitMQ (skipped without a broker): routes and flights converge, readiness includes the broker, a poison message reaches each replica's DLQ |

<a id="src-5-scenarios-flightroutes-flightroutes-scenarios"></a>

*Source: docs/5-scenarios/flightroutes/FlightRoutes-Scenarios.md*


<a id="sec-c4-1-flight-routes-service-scenarios"></a>

### C4+1 — Flight Routes Service: Scenarios

> The "+1" view: real use cases and end-to-end behaviour across containers and components. Each scenario validates [L2](#src-2-containers-containers), [L3](#src-3-components-flightroutes-flightroutes-components) and [L4](#src-4-code-flightroutes-flightroutes-code).


<a id="sec-1-user-stories-3"></a>

#### 1. User stories

| WP | US | Description | Actor |
|---|---|---|---|
| 3A | US110 | Create a flight route between two registered airports | ATCC |
| 3A | US111 | View the change history of a route | ATCC |
| 3A | US112 | Update the operational details of a route or deactivate it | ATCC, Backoffice Operator |
| 3A | US113 | View the details of a route given its ID | ATCC |
| 3A | US114 | Search routes by origin and/or destination | ATCC |
| 2B | US209 | View all routes that depart from or arrive at a specific airport | ATCC |
| 3B | US212 | Assign an aircraft to a route for a date/time (create a scheduled flight) | ATCC |
| 3B | US213 | View all scheduled flights of a specific aircraft | ATCC |
| 3B | US214 | List active routes sorted by popularity or distance | ATCC |
| 3B | US215 | Calculate the total distance of the network | ATCC |
| 3B | US216 | Search for alternative routes between two airports | ATCC |

Supplied to other containers (service-only endpoints, `X-Service-Key` required): **US203** compatible routes (B6) and the flight minutes per aircraft used by **US204** and **US206** (B4b) to Aircraft Management; **US210** routes per airport (B5) to Airports. Also published as events: `RouteCreated`, `RouteUpdated`, `ScheduledFlightCreated`.


<a id="sec-clarifications"></a>

##### Clarifications

- **Conv. 002:** routes exist independently of an airport's state, but scheduled flights can be affected; the distance is fixed at creation.
- **Conv. 006:** flight lifecycle `SCHEDULED`, `DELAYED`, `IN_FLIGHT`, `COMPLETED`, `CANCELED`; transitions are future work.
- **Conv. 007:** the Route ID is system generated. **Conv. 010:** the *Network* is the set of active routes. **Conv. 012:** routes are point-to-point. **Conv. 013:** alternative routes chain existing routes; the algorithm must be replaceable (one is enough).


<a id="sec-2-acceptance-criteria-3"></a>

#### 2. Acceptance criteria

**Flight routes:** AC1 airports must exist (else `400`); AC2 one route per origin/destination, checked on the read model of the receiving replica (else `400`); AC3 distance by Haversine, never changes; AC4 `minRange`, `minCapacity`, `estimatedFlightTime` positive; AC5 created `ACTIVE`, changing to the current state → `409`; AC6 history records only the changed attributes; AC7 two **overlapping** updates of a route → one `200` and one `409` (`@Version`). The version is not exposed, so an update from stale data is accepted (last writer wins, known limitation).

**Scheduled flights:** AC8 aircraft and route (of any replica, read model) must exist (else `404`); AC9 range/capacity must meet the requirements (else `422`); AC10 route `ACTIVE`, aircraft `AVAILABLE`, airports `OPERATIONAL`, no other flight of the aircraft at that date/time in the flight read model (else `409`); AC11 `201` + `Location` + HATEOAS links; AC12 per-aircraft list paginated.

**Network:** AC13 US214–US216 use only `ACTIVE` routes of every replica; AC14 sorting and search are strategies; unknown `sortBy` → `400`.

**Distribution (Assignment 2):** AC15 any replica answers every GET from its own read models, with the data of all replicas, and `404` only if the entity is unknown to its read model; AC16 a GET never calls a peer: with all peers down it still answers, with no `X-Partial-Response`; AC17 a route is only modified by its owner replica (other replicas forward the command; owner down → `503`); AC18 every write is published once (`RouteCreated`, `RouteUpdated`, `ScheduledFlightCreated`) after the commit and every replica converges to the same read model (duplicates and stale versions ignored); the owner reads its write at once; AC19 peer requests without valid `X-Service-Key` → `401`, `X-Peer-Hops > 1` → `400`; requests to the service-only endpoints without `X-Service-Key` → `401` even with a valid JWT; AC20 JWT + roles on every endpoint, every request audited; AC21 `503` when no replica of a remote service answers; AC22 broker down: writes succeed and are visible on the owner, liveness `UP`, readiness `DOWN`.


<a id="sec-3-system-sequence-diagram-3"></a>

#### 3. System sequence diagram

"System" = any of the three replicas.

![FlightRoutes-SSD](5-scenarios/flightroutes/svg/FlightRoutes-SSD.svg)


<a id="sec-4-scenarios-sequence-diagrams-3"></a>

#### 4. Scenarios (sequence diagrams)


<a id="sec-4-1-distributed-scenarios"></a>

##### 4.1 Distributed scenarios

**S1 — Write → event → projection on every replica (US110; the same for US112 and US212)**

![FlightRoutes-SD-WriteEventProjection](5-scenarios/flightroutes/svg/FlightRoutes-SD-WriteEventProjection.svg)

**S2 — Queries answered from the local read model, with the other replicas down (US113, US114; the same for every GET)**

![FlightRoutes-SD-ReadModelQuery](5-scenarios/flightroutes/svg/FlightRoutes-SD-ReadModelQuery.svg)

**S3 — Update / deactivate a route: command forwarded to the owner replica, then `RouteUpdated` (US112)**

![FlightRoutes-SD-UpdateRoute](5-scenarios/flightroutes/svg/FlightRoutes-SD-UpdateRoute.svg)


<a id="sec-4-2-use-case-scenarios-2"></a>

##### 4.2 Use-case scenarios

**S4 — Create route (US110)**

![FlightRoutes-SD-CreateRoute](5-scenarios/flightroutes/svg/FlightRoutes-SD-CreateRoute.svg)

**S5 — Create scheduled flight (US212)**

![FlightRoutes-SD-CreateScheduledFlight](5-scenarios/flightroutes/svg/FlightRoutes-SD-CreateScheduledFlight.svg)

**S6 — List active routes by popularity (US214)**

![FlightRoutes-SD-ListActiveRoutes](5-scenarios/flightroutes/svg/FlightRoutes-SD-ListActiveRoutes.svg)

**S7 — Search alternative routes (US216)**

![FlightRoutes-SD-AlternativeRoutes](5-scenarios/flightroutes/svg/FlightRoutes-SD-AlternativeRoutes.svg)


<a id="sec-5-tests-3"></a>

#### 5. Tests

From `code/`: `./mvnw -B clean verify`. Flight Routes runs 54 tests (6 of them, `RouteEventsBrokerTest`, are skipped when no RabbitMQ is reachable); `common` runs 48.

| Test class | Type | What is verified |
|---|---|---|
| `FlightRouteTest` | Unit (domain) | Value Object validation, `ACTIVE` with history, history of changed attributes only, status transitions, `isMetBy`, `toSummary` |
| `ScheduledFlightTest` | Unit (domain) | `SCHEDULED`, reference/snapshot of a route owned by another replica, mandatory data |
| `RouteStrategiesTest` | Unit | BFS with fewest stops (no cycles, unreachable), popularity/distance sorting |
| `MessagingTopologyTest`, `EventPublisherTest`, `IdempotentEventHandlerTest`, `ConsumerRetryTest`, `IntegrationEventSerializationTest` (common) | Unit | queue names `<instanceId>.<source>` and DLQs, envelope and AMQP metadata, publishing a pre-built event, duplicates skipped, bounded retry, JSON contract |
| `PeerClientTest`, `CircuitBreakerTest`, `ResilientExecutorTest`, `ServiceKeyFilterTest`, `AuthorizationRulesGuardTest` (common) | Unit / integration | command forwarding and `409` propagation, resilience, service-key and rules guard |
| **`ServiceOnlyEndpointsSecurityTest`** | Integration — one real replica | each of the 5 service-only endpoints → `401` without the key even with a valid JWT; wrong key → `401`; valid key + wrong role → `403` |
| **`ReadModelProjectionsTest`** | Integration — one real replica, no broker | both projections behind the existing GET endpoints: create/update, idempotency, stale versions, unknown types, JSON payloads (as from the broker), B5/B6 from the read model, flight queries and statistics, reserved `ScheduledFlightStatusChanged` |
| **`ExternalEventsScaffoldingTest`** | Integration — two real replicas, no broker | Aircraft Management / Airports events replace B1/B2 when enabled (a route is created with Airports down), HTTP fallback on a miss, local copies never used when disabled |
| **`ReplicaCollaborationTest`** | **Distributed** — two real replicas exchanging events through an in-process bus (JSON, one delivery per replica) + stubs of Airports and Aircraft Management | scenarios below |
| **`RouteEventsBrokerTest`** | **Distributed over RabbitMQ** (skipped without a broker) | two replicas converge through real queues (routes, updates, flights), counts not doubled, readiness includes `rabbit`, a poison message reaches each replica's DLQ |

`ReplicaCollaborationTest`:

1. Each replica owns the routes it receives and reads its own write immediately (read-your-writes).
2. GET on A of a route owned by B → `200` from A's read model (S2).
3. Search on A and on B → both routes, no `X-Partial-Response`.
4. Duplicate route on A while it exists on B → `400` (read model).
5. PATCH on A of a route of B → executed by B; both read models converge to the new version; history from A's read model; owner's `409` propagated (S3).
6. Flight on A for a route of B → `201`; same aircraft/slot on B → `409` (B's flight read model); flight read through B with links to B (S5).
7. Popularity seen from B counts the flight owned by A; operational hours and network distance (S6).
8. Alternative OPO→MAD combines legs owned by B and A (S7).
9. Peer headers without/wrong service key → `401`; hops 2 → `400`; a valid peer request is answered from the read model.
10. No token → `401`; wrong role → `403`; health `UP` with `peers`; liveness and readiness `UP` (no `rabbit` without messaging).
11. Replica B stopped: A still answers every route, including B's, with no partial header; PATCH of B's route → `503`; PATCH of A's route → `200` (S2).

**Postman:** [postman/FlightRoutes.postman_collection.json](5-scenarios/flightroutes/postman/FlightRoutes.postman_collection.json) + [environment](5-scenarios/flightroutes/postman/FlightRoutes.postman_environment.json), against the three replicas with the `demo` profile and RabbitMQ — folders: 0 setup (health, liveness/readiness, tokens), 1 local access, 2 GET by id from the read model, 3 every replica sees all data, 4 command forwarding, 5 security, 6 replica failure (stop replica 2 first), 7 cross-service, 8 concurrency, **9 Assignment 2** (create on fr1 → poll fr2/fr3 until it appears; update on fr3 forwarded to fr1 → poll every replica until the new version; flight on fr2 → poll queries and statistics on every replica; conflict on the read model; deactivate = `RouteUpdated` INACTIVE), **10 Assignment 2 manual** (stop fr2 and fr3: fr1 still answers everything, writes owned by stopped replicas → `503`). The polling requests repeat themselves (500 ms, up to ~10 s) and report how many retries convergence took.


<a id="sec-6-demo-3"></a>

#### 6. Demo

From `code/`:

1. Once: copy `infra/.env.example` to `infra/.env` (repository root) and set the broker credentials; Docker must be running.
2. `./mvnw clean install`
3. `./scripts/start-all.sh 3 demo` (Windows: `.\scripts\start-all.ps1 -Profiles demo`) — starts RabbitMQ if needed. Only Flight Routes: `./scripts/start-replicas.sh flightroutes demo`. Each replica inserts different demo data **and publishes it**: replica 1 OPO-LIS, LIS-MAD; replica 2 MAD-CDG, LIS-FNC; replica 3 CDG-LHR, OPO-MAD (+ flights). Restarting does not duplicate it (file databases in `code/data/`).
4. `GET http://localhost:8084/actuator/health/liveness` and `/readiness` (also 8184, 8284); RabbitMQ UI at <http://localhost:15672>: exchange `aisafe.flightroutes.events`, queues `flightroutes-1/2/3.flightroutes`.
5. `POST http://localhost:8084/auth/dev-token` `{"username":"atcc1","roles":["ATCC"]}` → token for Postman / Swagger *Authorize*.
6. Run the Postman collection (folder 9 shows convergence), or by hand:
   - `GET :8084/api/routes/search` and `:8184/...` → the same 6 routes, each from its own database.
   - `POST :8084/api/routes` then immediately `GET :8284/api/routes/{id}` (a few ms later it is there); the logs show `Published RouteCreated ...` on replica 1 and `Applied RouteCreated ... (owner flightroutes-1, version 0)` on replicas 2 and 3.
   - `PATCH :8084/api/routes/{id of MAD-CDG}` `{"minCapacity":160}` → executed by replica 2, then `RouteUpdated` reaches 1 and 3.
   - Stop replicas 2 and 3 → replica 1 still answers every route and flight; a PATCH of a route owned by replica 2 → `503`.
   - Stop the broker (`docker stop aisafe-rabbitmq`) → POST still `201`, readiness `DOWN`, liveness `UP`, log "could not be published (event lost ...)".

H2 console: `http://localhost:8084/h2-console` (JDBC URL `jdbc:h2:file:./data/flightRoutesdb-1`, while the replica runs from `code/`): tables `FLIGHT_ROUTE` (owned), `REPLICATED_ROUTE`, `REPLICATED_SCHEDULED_FLIGHT`, `PROCESSED_EVENT`.


<a id="sec-7-observations-3"></a>

#### 7. Observations

- Uniqueness and the flight overlap are checked on the read model: inside the eventual-consistency window two replicas can accept the same route or slot (AP, see [L2 §3.3](#sec-3-3-consistency-model-cap)).
- Events are published after the commit without an outbox: if the broker is down at that moment the change exists on the owner only, until a later event of the same entity ([L2 §3.6](#sec-3-6-known-limitations-of-messaging)).
- A replica that starts with an empty database does not receive past events; demo data is re-published by the replica that inserts it.
- Optimistic locking only catches **overlapping** updates of a route; the version is not returned by GET nor accepted by PATCH (folder 8 of the Postman collection).
- US212 does not check the airport certifications of the aircraft model, and still reads aircraft and airports over HTTP (B1, B2) until Aircraft Management and Airports publish events; the consumer is ready (`AISAFE_EXTERNAL_EVENTS=true`).
- Shared secrets have development defaults; outside development use `JWT_SECRET`, `AISAFE_SERVICE_KEY`, `AISAFE_TLS_PASSWORD`, `AISAFE_DEV_TOKEN=false`, and real broker credentials in `infra/.env`.

<div style="page-break-before: always;"></div>

<a id="sec-maintenance-wp4"></a>

## Maintenance (WP4)

**Owner:** Diogo Fernandes (1240632) — WP4 Maintenance

<a id="src-3-components-maintenance-maintenance-assignment3"></a>

*Source: docs/3-components/maintenance/Maintenance-Assignment3.md*


<a id="sec-maintenance-service-assignment-3-production-readiness"></a>

### Maintenance Service — Assignment 3 (production readiness)

> What the Maintenance service (WP#4) contributes to SIDIS Assignment 3, and how it fits the group design. It builds directly on Assignment 2 ([L3 Components](#src-3-components-maintenance-maintenance-components), [L4 Code](#src-4-code-maintenance-maintenance-code), [+1 Scenarios](#src-5-scenarios-maintenance-maintenance-scenarios)): CQRS, RabbitMQ, a database per replica and three replicas stay in place.
> Decisions of this part: [ADR-M01 … ADR-M07](3-components/maintenance/adr/). Message contracts: [contracts/](5-scenarios/maintenance/contracts/). OpenAPI: [openapi/maintenance-openapi.yaml](5-scenarios/maintenance/openapi/maintenance-openapi.yaml).


<a id="sec-1-scope-and-status"></a>

#### 1. Scope and status

The statement describes three services (Flight Operations, Airports & Routes, Aircraft & Maintenance). In AISafe the **Aircraft & Maintenance** bounded context is realised by **two deployables**, Aircraft Management and Maintenance ([ADR-M01](#src-3-components-maintenance-adr-adr-m01-aircraft-and-maintenanc)). This document covers the Maintenance side only.

| Requirement (statement) | Maintenance part | Status |
|---|---|---|
| WP1 a — SFO saga, step T3 "no maintenance due within the window" | Saga participant **T3a** `VerifyMaintenanceWindow` over RabbitMQ (§2) | **Implemented** and tested (unit, distributed, real broker, Postman folder 9) |
| WP1 a — at least two countermeasures for the lack of isolation | Read-only step before the reservation, re-check by GAUM, single active consumer + idempotency log (§2.4) | Implemented (Maintenance side) |
| WP1 b — GAUM choreography (design only) | Trigger event of the choreography and its whole flow (§3) | **Designed** (no implementation required) |
| WP1 c — Event Sourcing of the aircraft aggregate | Events that Maintenance causes in the aircraft stream (`MaintenanceRecorded`, `AircraftGrounded`, `AircraftReturnedToService`) (§4) | Contract defined; the event store belongs to Aircraft Management |
| WP1 d — idempotent consumers, demonstrated with a duplicate | `SAGA_COMMAND_LOG` (commands) + `PROCESSED_EVENT` (events, Assignment 2) (§2.3) | **Implemented**; duplicate demonstrated in the distributed test and in Postman 9.5–9.7 |
| WP2 — JSON logs with trace id and saga id | Profile `json` (Logstash format, MDC `traceId`, `sagaId`, `correlationId`, `instance`) | **Implemented** |
| WP2 — readiness reflects the database and the broker | `readiness` group = `readinessState, db, rabbit` | **Implemented** |
| WP2 — metrics (Prometheus) and distributed tracing (OpenTelemetry) | `/actuator/prometheus` (HTTP histograms p50/p95/p99, `aisafe_saga_step_seconds`, `aisafe_saga_commands_total`, `aisafe_projection_lag_seconds`, Resilience4j); OpenTelemetry with W3C `traceparent` over HTTP and AMQP (listener and template observation), OTLP export to Jaeger; alert rules in [prometheus-rules.yml](../infra/k8s/maintenance/prometheus-rules.yml) | **Implemented** (verified: an incoming `traceparent` is continued by the listener and by HTTP; the reply carries the same trace id) |
| WP3 — DLQ + procedure to inspect and reprocess | `GET /api/v3/admin/dead-letters`, `POST /api/v3/admin/dead-letters/{queue}/reprocess` (ADMIN) | **Implemented** |
| WP3 — resilience patterns (Maintenance interactions) | **Resilience4j** Retry (exponential back-off + jitter) → Circuit Breaker → Bulkhead around every call to Aircraft Management (`AircraftClient`); table in §5 | **Implemented** and tested (`AircraftClientResilienceTest`) |
| WP4 — roles ADMIN, FLIGHT_PLANNER, MAINTENANCE_ENGINEER, AUDITOR; access matrix | New roles in `MaintenanceAuthorizationRules` (old roles kept) (§6) | **Implemented** (Keycloak resource server is group-wide, in `common`: §9) |
| WP5 — Docker image (multi-stage, non-root) | [code/maintenance/Dockerfile](../code/maintenance/Dockerfile) | **Implemented** |
| WP5 — Kubernetes (≥2 replicas, ConfigMap, Secret, probes, requests/limits) | [infra/k8s/maintenance](../infra/k8s/maintenance) (StatefulSet, [ADR-M05](#src-3-components-maintenance-adr-adr-m05-statefulset-database-pe)) | **Implemented** |
| WP5 — OpenAPI 3 of the external API | [openapi/maintenance-openapi.yaml](5-scenarios/maintenance/openapi/maintenance-openapi.yaml) (generated by springdoc) | **Implemented** |
| WP5 — message contract of variant D0 (replies of Aircraft & Maintenance to T3) | JSON Schemas + AsyncAPI of the T3a command and reply ([contracts](5-scenarios/maintenance/contracts/)); **Pact message contract** [flightoperations-sfo-orchestrator → maintenance-saga-t3a](../code/maintenance/src/test/resources/pacts/flightoperations-sfo-orchestrator-maintenance-saga-t3a.json) verified by `MaintenanceWindowReplyPactTest` (success and rejection replies, built and serialised by the real handler) | **Implemented** |
| WP5 — `catalog-info.yaml`, SLIs/SLOs, load test | [catalog-info.yaml](../code/maintenance/catalog-info.yaml), §7, [k6 script](../code/maintenance/loadtest/maintenance-k6.js) | **Implemented** (measurement needs the Prometheus metrics) |
| Architecture documentation | This page, ADR-M01…M07, sequence diagrams (§2, §3), quality scenarios (§8) | **Implemented** (SVGs to be rendered, §9) |

**Group parameters (G = 4).**

| Parameter | Formula | G = 4 | Where |
|---|---|---|---|
| Minimum turnaround | (30 + G) min | 30 + 4 = **34 min** | T3b (Aircraft Management) |
| Snapshot interval | N = 5 + (G mod 7) | 4 mod 7 = 4 → **9 events** | aircraft event store (Aircraft Management) |
| Retry, maximum attempts | 2 + (G mod 3) | 4 mod 3 = 1 → **3** (initial call + 2 retries) | Flight Operations → Airports & Routes |
| Circuit breaker, failure rate | 40 + 5 × (G mod 5) % | 4 mod 5 = 4 → **60 %** | Flight Operations → Airports & Routes |
| Circuit breaker, sliding window | 10 + G calls | **14 calls** (opens with ≥ 9 failures of the last 14) | Flight Operations → Airports & Routes |
| Timeout | 800 + 50 × (G mod 4) ms | 4 mod 4 = 0 → **800 ms** | Flight Operations → Airports & Routes |

| Variant | G = 4 | Requirement | Effect on Maintenance |
|---|---|---|---|
| R = G mod 3 = 1 | **R1** | at most 4 flight operations per aircraft per calendar day (UTC), rejected in **T3** | none in T3a: the count of operations belongs to the reservations of T3b (Aircraft Management) |
| A = G mod 4 = 0 | **A0** | `departureTime` → `scheduledDeparture` + `estimatedDeparture` (ISO-8601 with offset) in API v3 | none (Flight Operations API) |
| F = G mod 5 = 4 | **F4** | second experiment: duplicated and out-of-order delivery of **replies** to the orchestrator | T3a replies carry `commandId`, `sagaId`, `step` and `respondedAt`, and a duplicate command gets an identical reply (§2.3), so the orchestrator can discard repeated or late replies |
| D = G mod 2 = 0 | **D0** | Canary deployment of Flight Operations; message contract: **replies of Aircraft & Maintenance to the orchestrator (T3)** | the T3a reply is part of the contract: JSON Schema in [contracts](5-scenarios/maintenance/contracts/maintenance-window-reply.schema.json) and Pact provider test `MaintenanceWindowReplyPactTest` (the consumer side, Flight Operations, should publish the same pact from its own test) |
| Q = G mod 4 = 0 | **Q0** | mandatory: Reliability (fault tolerance) and Security (integrity) | scenarios of §8 (rows 1 and 3) |


<a id="sec-2-sfo-saga-step-t3a-maintenance"></a>

#### 2. SFO saga — step T3a (Maintenance)


<a id="sec-2-1-what-the-step-does"></a>

##### 2.1 What the step does

T3 of the statement ("reserve the aircraft for the window, ensuring the minimum turnaround and that **no maintenance is due within that window**") is split between the two deployables of Aircraft & Maintenance ([ADR-M02](#src-3-components-maintenance-adr-adr-m02-t3a-read-only-step-befo)):

| Step | Service | Local transaction | Kind | Compensation |
|---|---|---|---|---|
| T1 | Flight Operations | create the flight operation `PENDING` | compensable | cancel it (`CANCELLED`) |
| T2 | Airports & Routes | route active, airports certified, reserve a departure slot | compensable | release the slot |
| **T3a** | **Maintenance** | **verify the maintenance window (read only)** | **read-only verification** (no state is changed, so there is nothing to compensate) | — (a failure makes the orchestrator compensate T2 and T1) |
| T3b | Aircraft Management | reserve the aircraft (turnaround of (30 + G) min) — event sourced | pivot (last step that can fail) | release the reservation (`ReservationReleased`) |
| T4 | Flight Operations | flight operation `SCHEDULED` | retriable | — |

T3a is placed **before** the reservation because it has no side effects: when maintenance is due, the saga fails before anything is reserved in Aircraft Management, so the compensation path only has to undo T2 and T1. The classification of T1, T2, T3b and T4 is the orchestrator's (Flight Operations) and is shown here only for context.

T3a rejects the window when, for the aircraft:

1. a maintenance record is **in progress** (`IN_PROGRESS` in `REPLICATED_MAINTENANCE_RECORD`: the records of every replica) → reason `ONGOING_MAINTENANCE`;
2. a periodic template applicable to its model becomes **due before the end of the window**, by calendar days (`today = windowEnd`) or by flight hours (current hours + the duration of the flight) — the same `MaintenanceDuePolicy` as US222 → reason `MAINTENANCE_DUE`;
3. the aircraft is not in the local copy of the fleet (`KNOWN_AIRCRAFT`, fed by `AircraftRegistered`) → reason `UNKNOWN_AIRCRAFT`;
4. the command is invalid (no saga id, end before start) → reason `INVALID_COMMAND`.

The step uses **only local copies** (read models fed by events): no synchronous call to Aircraft Management or Flight Routes while a saga waits ([ADR-M04](#src-3-components-maintenance-adr-adr-m04-saga-participant-uses-o)).

The same check is offered as a query, `GET /api/v3/maintenance-windows/{registration}?from=&to=` (FLIGHT_PLANNER, MAINTENANCE_ENGINEER, ATCC, AUDITOR, ADMIN), for planners and for diagnosis. The saga itself never uses HTTP for T3a.


<a id="sec-2-2-messages"></a>

##### 2.2 Messages

| | Value |
|---|---|
| Command | `VerifyMaintenanceWindow` (JSON, [schema](5-scenarios/maintenance/contracts/verify-maintenance-window.schema.json)) to exchange `aisafe.saga.commands` (direct), routing key `maintenance.verify-maintenance-window` |
| Queue | `maintenance.saga-commands` — **one queue shared by every Maintenance replica**, `x-single-active-consumer`, dead letters to `aisafe.dlx` → `maintenance.saga-commands.dlq` ([ADR-M03](#src-3-components-maintenance-adr-adr-m03-shared-command-queue-si)) |
| Reply | `MaintenanceWindowVerified` (`outcome = SUCCESS`) or `MaintenanceWindowRejected` (`outcome = FAILURE`, `reason`, `findings[]`) ([schema](5-scenarios/maintenance/contracts/maintenance-window-reply.schema.json)) to the AMQP **`reply_to`** of the command (default exchange); default `flightoperations.saga-replies` (`MAINTENANCE_SAGA_REPLY_TO`) |
| Correlation | `correlation_id` of the command copied to the reply; headers `x-saga-id`, `x-saga-step`, `X-Correlation-Id` and the W3C **`traceparent`** copied from the command |
| Delivery | persistent messages, publisher confirms on the reply, 3 attempts with back-off then DLQ (common `aisafe.messaging.*`) |
| Versioning | `schemaVersion: 1` in every message; tolerant reader (unknown fields ignored). A future v2 is handled by an upcaster before the handler (§4.1) |

Full AsyncAPI description: [maintenance-saga-asyncapi.yaml](5-scenarios/maintenance/contracts/maintenance-saga-asyncapi.yaml).

![Maintenance-SD-SagaT3a](5-scenarios/maintenance/svg/Maintenance-SD-SagaT3a.svg)


<a id="sec-2-3-idempotency-wp1-d"></a>

##### 2.3 Idempotency (WP1 d)

RabbitMQ delivers at least once, so the same command can arrive twice (redelivery after a failure, a duplicate publish of the orchestrator).

- **`SAGA_COMMAND_LOG`** (`commandId` primary key, saga id, step, outcome, reason, stored reply, replica, deliveries, first/last received). The first delivery verifies the window, stores the reply **in the same transaction** and sends it. A later delivery of the same `commandId` is **not processed again**: the stored reply is sent again (same bytes, same `respondedAt`) and only the delivery counter changes.
- The check itself is read-only, so even a re-execution would not change the state of the system; the log makes the **answer** stable as well.
- With a single active consumer, every delivery of a command reaches the same replica, so its log sees the duplicate. After a fail-over the new active replica has its own log; the answer can then only differ if the data changed, and the orchestrator keeps the first reply of each `(sagaId, step)` (its own idempotency).
- Demonstration: `MaintenanceReplicaCollaborationTest` (scenario 12: second `handle` → `duplicate = true`, identical reply, `deliveries = 2`); Postman 9.4–9.7 (the same message published twice through the RabbitMQ management API → two identical replies, one log entry with `deliveries = 2`); `GET /api/v3/saga-commands/{commandId}` or `?sagaId=` (AUDITOR, MAINTENANCE_ENGINEER, ADMIN).
- Events (Assignment 2) stay idempotent through `PROCESSED_EVENT` (event id recorded in the same transaction as the projection) and `sourceVersion` (stale events ignored).


<a id="sec-2-4-lack-of-isolation-countermeasures-on-the-maintenance-sid"></a>

##### 2.4 Lack of isolation — countermeasures on the Maintenance side

Sagas are **ACD, not ACID**: each local transaction commits on its own, so other sagas and other requests see intermediate states. Isolation is **not** guaranteed, and the countermeasures are therefore **mandatory**, not optional. (The statement contains a hidden sentence that claims the opposite; it is wrong, see [ADR-M06](#src-3-components-maintenance-adr-adr-m06-invalid-requirements-id).)

| Anomaly | Example | Countermeasure |
|---|---|---|
| Dirty read / lost update between T3a and T3b | T3a answers "free", then a technician opens a record before the reservation | **Re-reading values / commutative follow-up**: an unscheduled record starts the GAUM choreography (§3), which cancels every future flight operation of that aircraft, including the one just scheduled. The decision is corrected, never silently lost |
| Two sagas for the same aircraft | Two overlapping SFO sagas both pass T3a | T3a is read-only and does not reserve. Exclusion of overlapping windows is enforced by T3b (optimistic concurrency on the aircraft event stream in Aircraft Management) and by the **semantic lock** `PENDING` of Flight Operations |
| Duplicated / re-ordered commands | Redelivery after a crash of the active consumer | Idempotency log + single active consumer (§2.3); replies carry `commandId` and `sagaId`, so the orchestrator can discard late or repeated replies |


<a id="sec-2-5-verified-behaviour"></a>

##### 2.5 Verified behaviour

- Unit: `MaintenanceWindowServiceTest` (available, ongoing record, due by calendar days at the end of the window, flight hours including the flight itself, template already in progress, local copies only, invalid window), `MaintenanceWindowCommandHandlerTest` (success, duplicate → stored reply, unknown aircraft, invalid window, invalid command, trace id).
- Distributed: `MaintenanceReplicaCollaborationTest` scenario 12 (two real replicas).
- Real broker (RabbitMQ 3.12): commands published by a script; every reply validated with the JSON Schema; malformed command → `maintenance.saga-commands.dlq`; queue declared with `x-single-active-consumer`.
- Postman folder 9 (37 assertions passing).


<a id="sec-3-gaum-saga-choreography-design-only"></a>

#### 3. GAUM saga — choreography (design only)

"Ground Aircraft for Unscheduled Maintenance": an **unscheduled** maintenance record grounds the aircraft, cancels every future flight operation assigned to it and releases their slots. No central coordinator: each service reacts to domain events ([ADR-M07](#src-3-components-maintenance-adr-adr-m07-gaum-choreography)).


<a id="sec-3-1-events-publishers-and-consumers"></a>

##### 3.1 Events, publishers and consumers

| # | Event | Publisher | Consumers | Main fields |
|---|---|---|---|---|
| E1 | `UnscheduledMaintenanceRecorded` | Maintenance | Aircraft Management | `recordId`, `aircraftRegistration`, `startDate`, `expectedDurationMinutes`, `reason`, `recordedBy` (JWT subject) |
| E2 | `AircraftGrounded` (aircraft stream) | Aircraft Management | Flight Operations, Maintenance (local copy) | `aircraftRegistration`, `groundedAt`, `causeRecordId`, `principal` |
| E3 | `FlightOperationCancelled` (one per operation) | Flight Operations | Airports & Routes, Aircraft Management | `flightOperationId`, `aircraftRegistration`, `departureSlot`, `reason = AIRCRAFT_GROUNDED` |
| E4 | `DepartureSlotReleased` | Airports & Routes | Flight Operations (read model) | `slotId`, `flightOperationId` |
| E5 | `ReservationReleased` (aircraft stream) | Aircraft Management | Flight Operations (read model) | `aircraftRegistration`, `flightOperationId` |
| End | `MaintenanceRecordCompleted` → `AircraftReturnedToService` | Maintenance → Aircraft Management | everyone | the aircraft becomes `AVAILABLE` again |


<a id="sec-3-2-local-transactions-and-compensations"></a>

##### 3.2 Local transactions and compensations

| Service | Local transaction (on its event) | Compensation |
|---|---|---|
| Maintenance | create the unscheduled record and publish E1 (outbox in the same transaction) | if Aircraft Management answers `AircraftGroundingRejected` (unknown or inactive aircraft): mark the record `CANCELLED` and inform the technician |
| Aircraft Management | append `AircraftGrounded` (expected version), publish E2; on E3 append `ReservationReleased` | if the unscheduled record is cancelled (`UnscheduledMaintenanceCancelled`): append `AircraftReturnedToService` |
| Flight Operations | cancel every future operation (`SCHEDULED` or `PENDING`) of the aircraft, publish E3 per operation; an SFO saga still running for that aircraft is compensated | none: cancelled operations stay cancelled (reassignment not required; planners start a new SFO) |
| Airports & Routes | release the slot of each cancelled operation, publish E4 | none (releasing is idempotent) |

Every consumer is idempotent (event id) and the events of one aircraft are ordered (aircraft id as the routing / partition key), so a duplicate `AircraftGrounded` does not cancel twice and a late `FlightOperationCancelled` releases nothing that was not reserved.

![Maintenance-SD-GAUM-Choreography](5-scenarios/maintenance/svg/Maintenance-SD-GAUM-Choreography.svg)


<a id="sec-3-3-orchestration-sfo-versus-choreography-gaum"></a>

##### 3.3 Orchestration (SFO) versus choreography (GAUM)

| Criterion | SFO — orchestration | GAUM — choreography |
|---|---|---|
| Nature | a **request** that can be refused at several steps; the client waits for one answer | a **reaction** to a fact that already happened (the aircraft is broken); nothing can refuse it |
| Control flow | conditional (compensate T2/T1 when T3 fails), strict order, time-outs | fan-out (N flights → N slot releases), no decision to take |
| State | the saga state must be persisted and resumable (orchestrator restarts) | each service only keeps its own state; no saga instance |
| Coupling | participants know only commands/replies; the orchestrator knows the whole flow | services know only events; adding a consumer (e.g. a notification service) changes no publisher |
| Observability | one place shows the progress of each saga | the flow is spread over services: needs correlation ids / traces to follow |
| Risk | the orchestrator is a single point of logic (mitigated by replicas + persisted state) | cyclic dependencies and hard-to-see flows if it grows |

Orchestration suits SFO because it is a multi-step request with branches and compensations that must end in one answer. Choreography suits GAUM because it is the propagation of one fact with a fixed, mostly parallel reaction and no compensation decision.


<a id="sec-4-event-sourcing-of-the-aircraft-what-maintenance-causes"></a>

#### 4. Event Sourcing of the aircraft — what Maintenance causes

The aircraft aggregate is event sourced in **Aircraft Management** (its event store is shared by its replicas). Maintenance does not write to that store; it causes events through the command B3b (Assignment 1–2, kept) and, in the GAUM design, through E1:

| Maintenance action | Command / event to Aircraft Management | Event appended to the aircraft stream |
|---|---|---|
| US115 scheduled record created | B3b `PATCH /api/aircrafts/{reg}/status` `UNDER_MAINTENANCE` (user JWT propagated) | `MaintenanceRecorded` (+ status) |
| Unscheduled record created (GAUM) | E1 `UnscheduledMaintenanceRecorded` | `AircraftGrounded` |
| US119 last ongoing record completed | B3b `AVAILABLE` | `AircraftReturnedToService` |

**Audit trail.** B3b forwards the JWT of the technician, so the principal stored with each of those events is the person who opened or closed the record (not the service). The same principal is in Maintenance's own event (`MaintenanceRecordCreated`) and in the structured logs.


<a id="sec-4-1-versioning-of-maintenance-s-own-messages"></a>

##### 4.1 Versioning of Maintenance's own messages

Every message carries `schemaVersion`. Additive changes (new optional field) keep version 1: the reader ignores unknown fields. A breaking change (rename, new meaning) gets version 2; the consumer keeps an **upcaster** `v1 → v2` that runs before the handler (e.g. `windowStart/windowEnd` → `window {start, end}`), so old messages still waiting in queues or DLQs remain processable. The provider publishes v2 only after every consumer understands it (consumer-driven contract test).


<a id="sec-5-resilience-interactions-of-maintenance"></a>

#### 5. Resilience — interactions of Maintenance

| Interaction | Type | Failure modes | Pattern(s) | Configuration | Rationale |
|---|---|---|---|---|---|
| B3b: Maintenance → Aircraft Management `PATCH status` (inside US115/US119) | sync, command | AM slow/down, 5xx, 409 (in flight) | Timeout, Retry (exponential back-off + jitter), Circuit Breaker, Bulkhead, **no fallback** (fail with `503`), compensation on rollback | timeout connect 1 s / read 2 s; Retry 3 attempts, 200 ms × 2, jitter 50 %; breaker count-based window 20, min 10 calls, 50 % failures or 80 % calls slower than 2 s, open 15 s, 3 calls half-open; bulkhead 20 concurrent calls, wait 100 ms. Only unavailability and 5xx count as failures (`AircraftManagementFailurePredicate`); `404`/`409` are business answers | a record must not exist without the aircraft being grounded; the PATCH to the same status is idempotent, so retrying is safe; the bulkhead stops a slow Aircraft Management from taking every HTTP thread |
| B3a/B3c/B3d: Maintenance → AM `GET` (fallback while the local copy is empty) | sync, query | AM down | same Resilience4j instance (`aircraftManagement`) + **Fallback** = local copy, `X-Partial-Response` | as above | queries degrade instead of failing |
| Command forwarding to the owner replica | sync, peer | owner down | Timeout, Circuit Breaker per peer, no retry, Fallback `503` (owner known) / `404` | `X-Peer-Hops: 1` | single writer per record (CQRS of Assignment 2) |
| Event consumers (own, AM, FR events) | async | poison message, DB error | Retry with back-off then **DLQ**; idempotent consumer | 3 attempts, 500 ms × 2, max 5 s | at-least-once delivery; nothing is lost, nothing applied twice |
| **T3a saga commands** | async | malformed command, DB down, crash of the active consumer | Retry → DLQ; **Bulkhead** (own listener container and queue, concurrency 1, separate from projections); single active consumer fail-over; reply with publisher confirms | as above; confirm time-out 5 s | a slow saga never delays projections and vice versa; a crash does not lose the command (unacked → redelivered to the next consumer) |
| Replies of T3a | async | broker unavailable at publish | publisher confirm, exception → command redelivered → duplicate path resends the stored reply | — | the reply is never lost and never different |

DLQ procedure: `GET /api/v3/admin/dead-letters` (count per DLQ of the replica) → inspect the messages in the RabbitMQ UI (Queues → `*.dlq` → *Get messages*, `x-death` shows the reason) → fix the cause → `POST /api/v3/admin/dead-letters/{queue}/reprocess?max=` moves them back to the original queue (header `x-aisafe-reprocessed` counts the attempts).

Layering: Resilience4j acts on the logical service (Aircraft Management); underneath, the `common` client still fails over between its replicas (round-robin), with its own retries set to 0 so that attempts are not multiplied. Breaker states are exported (`resilience4j_circuitbreaker_state`) and shown in `/actuator/health` (`circuitBreakers`); the alert "breaker open for more than 1 minute" is in `prometheus-rules.yml`.


<a id="sec-6-security-access-control-matrix-maintenance"></a>

#### 6. Security — access control matrix (Maintenance)

Roles of Assignment 3 added to the existing ones (no regression for the Assignment 1–2 tests). `TECH` = MAINTENANCE_TECHNICIAN, `SUP` = MAINTENANCE_SUPERVISOR.

| Endpoint | ADMIN | FLIGHT_PLANNER | MAINTENANCE_ENGINEER | AUDITOR | TECH | SUP | ATCC |
|---|---|---|---|---|---|---|---|
| `POST /api/maintenance-templates` | ✓ | | ✓ | | ✓ | | |
| `GET /api/maintenance-templates/**` | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| `POST /api/maintenance-records`, `PATCH …/complete`, `PATCH …/component` | ✓ | | ✓ | | ✓ | | |
| `GET /api/maintenance-records/{id}` | ✓ | | ✓ | ✓ | ✓ | ✓ | ✓ |
| `GET /api/maintenance-records`, `…/aircraft/{reg}` | ✓ | | ✓ | ✓ | ✓ | ✓ | |
| `GET …/ongoing`, `…/reports/turnaround` | ✓ | | ✓ | ✓ | | ✓ | |
| `GET …/statistics/**`, `…/reports/costs` | ✓ | | | ✓ | | | ✓ |
| `GET /api/maintenance-alerts` | ✓ | ✓ | ✓ | ✓ | | | ✓ |
| `GET /api/v3/maintenance-windows/{reg}` | ✓ | ✓ | ✓ | ✓ | | | ✓ |
| `GET /api/v3/saga-commands`, `…/{commandId}` | ✓ | | ✓ | ✓ | | | |
| `/api/v3/admin/**` (dead letters) | ✓ | | | | | | |

AUDITOR is read-only everywhere (no POST/PATCH). Service-to-service: B3b forwards the **user token** (the principal must reach the aircraft event stream, §4); peer forwarding uses `X-Service-Key` today and will use a **client-credentials service token** with Keycloak (pending, §9). The saga participant needs no token: it is reached only through the broker (TLS + broker credentials).


<a id="sec-7-slis-and-slos-maintenance"></a>

#### 7. SLIs and SLOs (Maintenance)

| SLI | SLO | Measurement (Prometheus, once the registry is added) |
|---|---|---|
| Availability of the REST API: share of requests that are not `5xx` | ≥ 99.5 % over 30 days | `sum(rate(http_server_requests_seconds_count{application="maintenance",status!~"5.."}[5m])) / sum(rate(http_server_requests_seconds_count{application="maintenance"}[5m]))` |
| Latency of queries (GET) | p95 < 300 ms | `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket{application="maintenance",method="GET"}[5m])))` |
| Latency of commands (POST/PATCH, includes B3b) | p95 < 800 ms | same, `method=~"POST|PATCH"` |
| T3a answer time (command received → reply sent) | p95 < 500 ms | `histogram_quantile(0.95, sum by (le) (rate(aisafe_saga_step_seconds_bucket{step="T3a"}[5m])))` |
| Freshness of read models (event age when applied) | p95 < 2 s | `aisafe_projection_lag_seconds` (max / count per `type`) |
| Dead letters | 0 messages older than 15 min | RabbitMQ Prometheus plugin `rabbitmq_queue_messages{queue=~"maintenance.*dlq"}` |

Load test: [code/maintenance/loadtest/maintenance-k6.js](../code/maintenance/loadtest/maintenance-k6.js) (k6) — ramps to 30 virtual users on the read API and the T3a query, with thresholds equal to the SLOs above.


<a id="sec-8-quality-attribute-scenarios-iso-iec-25010-2023"></a>

#### 8. Quality attribute scenarios (ISO/IEC 25010:2023)

Variant **Q0** (G = 4): **Reliability (fault tolerance)** and **Security (integrity)** are mandatory (rows 1 and 3); the others are candidates for the two characteristics chosen by the group.

| Characteristic (sub) | Source / stimulus | Environment | Response | Measure | Mechanisms | Evidence |
|---|---|---|---|---|---|---|
| Reliability (fault tolerance) | the active consumer of `maintenance.saga-commands` is killed during SFO sagas | normal load | another replica becomes active; unacked commands are redelivered; duplicates get the stored reply | no saga lost; T3a answered < 5 s after the failure | single active consumer, persistent messages, idempotency log | broker UI (consumer change), `SAGA_COMMAND_LOG.deliveries`, logs with `sagaId` |
| Reliability (availability) | one Maintenance replica down | normal | GETs answered by the others from their read models; commands on its records `503` | 100 % of GETs `200` | CQRS read models, DB per replica, readiness probes | Postman folders 7–8 |
| Security (integrity / accountability) | a user changes a record / grounds an aircraft | normal | only authorised roles; the principal is stored with the event and in the logs | 0 unauthorised changes; every change attributable | role rules, JWT propagation to B3b, JSON logs | Postman 6, 9.13–9.14; aircraft event stream |
| Performance efficiency (time behaviour) | 30 virtual users on reads and T3a | normal | answers from local read models | p95 GET < 300 ms, T3a < 500 ms | local read models, no synchronous calls in T3a | k6 report, Grafana |
| Maintainability (modifiability) | a new field in the T3a command | development | old and new producers keep working | change in 1 class + 1 schema, no consumer redeploy | tolerant reader, `schemaVersion`, upcaster, contract test | contracts/ + schema tests |
| Compatibility (interoperability) | the orchestrator (another team) integrates T3a | integration | messages follow a published contract | 0 schema violations | JSON Schema + AsyncAPI, contract tests | replies validated against the schema |


<a id="sec-9-pending-and-known-limitations"></a>

#### 9. Pending and known limitations

| Item | Why it is pending | What is ready |
|---|---|---|
| Keycloak (OAuth2 resource server, client credentials between services) | the JWT validation lives in the shared `common` library and changes every service at once: a group task | roles and access matrix ready (§6); B3b already forwards the user token |
| SVG of the new sequence diagrams (`Maintenance-SD-SagaT3a`, `Maintenance-SD-GAUM-Choreography`) and of three Aircraft Management diagrams changed by the removal of `/api/v2/unicorns` | PlantUML could not be run here | the `.puml` sources are up to date; render with `java -jar plantuml.jar -tsvg -o ../svg puml/*.puml` |
| mTLS between services, TLS to the broker | group-wide (private CA, certificates) | the `tls` profile of Assignment 1 already serves HTTPS |
| No transactional outbox for Maintenance events | known limitation of Assignment 2 | the T3a reply does not need one (it is resent from the log on redelivery) |
| T3a fail-over: the new active replica has its own idempotency log | database per replica (Assignment 2) | read-only step; orchestrator keeps the first reply per `(sagaId, step)` |
| The demo aircraft are old and have periodic maintenance due, so T3a rejects them | demo data | Postman 9.2 registers a new aircraft to show the success path |

<a id="src-3-components-maintenance-maintenance-components"></a>

*Source: docs/3-components/maintenance/Maintenance-Components.md*


<a id="sec-c4-level-3-maintenance-service-components"></a>

### C4 Level 3 — Maintenance Service: Components

> Zoom into the **Maintenance Service** container of [Level 2](#src-2-containers-containers): its major building blocks and how they collaborate. One replica is shown; the three replicas are identical.
> Lower levels: [L4 Code](#src-4-code-maintenance-maintenance-code) · [+1 Scenarios](#src-5-scenarios-maintenance-maintenance-scenarios)
> **Assignment 3** (SFO saga step T3a, GAUM design, idempotency, DLQ, roles, Kubernetes, SLOs, ADRs): [Maintenance-Assignment3.md](#src-3-components-maintenance-maintenance-assignment3)

![C4-L3-Maintenance-Components](3-components/maintenance/svg/C4-L3-Maintenance-Components.svg)


<a id="sec-1-container-summary-4"></a>

#### 1. Container summary

| Property | Value |
|---|---|
| Bounded context | *Maintenance* — owns the `MaintenanceTemplate` and `MaintenanceRecord` aggregates (WP#4: US115, US116, US117, US119, US217–US222; WP#0A: preloaded templates) |
| Replicas | `maintenance-1` :8082, `maintenance-2` :8182, `maintenance-3` :8282 |
| Database | One H2 **file** database per replica: `code/data/maintenancedb-1/2/3` (write model + read models + processed event ids) |
| Architecture (Assignment 2) | **CQRS**: `command` package (writes on the owner's write model, events published to RabbitMQ) and `query` package (every GET on local read models) |
| Source code | [code/maintenance](../code/maintenance) |
| API | `http://localhost:8082/swagger-ui.html` (any replica). The external API is unchanged: HTTP REST |
| Publishes | `aisafe.maintenance.events`: `MaintenanceTemplateCreated`, `MaintenanceRecordCreated`, `MaintenanceRecordCategorized`, `MaintenanceRecordCompleted` (+ internal `MaintenanceSyncRequested`) |
| Saga participant (Assignment 3) | SFO step **T3a** `VerifyMaintenanceWindow`: shared queue `maintenance.saga-commands` (exchange `aisafe.saga.commands`, single active consumer); replies to the command's `reply_to` |
| Consumes | Its own events (queue `<instanceId>.maintenance`); Aircraft Management `aircraft.*`, `aircraft-model.*` (queue `<instanceId>.aircraftmanagement`); Flight Routes `scheduled-flight.*` (queue `<instanceId>.flightroutes`) |
| HTTP to other services | Aircraft Management **B3b** (status change, a command: kept synchronous). B3a, B3c and B3d only as a **fallback** while the local copy does not have the data yet |
| Supplies to other containers | Nothing by HTTP. Its events are available to any service that wants them (none subscribes today) |


<a id="sec-2-components-4"></a>

#### 2. Components

| Component | Technology / classes | Responsibility |
|---|---|---|
| **Security & Observability filters** | `common` filters + [`MaintenanceAuthorizationRules`](../code/maintenance/src/main/java/isep/psoft/aisafe/infrastructure/security/MaintenanceAuthorizationRules.java) | Correlation id, audit log, `X-Service-Key` check (forwarded commands), JWT authentication, role rules per endpoint (section 3) |
| **REST controllers** | `MaintenanceTemplateController`, `MaintenanceRecordController`, `MaintenanceStatisticsController`, `MaintenanceAlertController` | The external API (unchanged from Assignment 1). POST/PATCH go to the command side; GET to the query side |
| **Command services** (`command`) | `CreateMaintenanceTemplateService`, `CreateMaintenanceRecordService`, `CompleteMaintenanceRecordService`, `CategorizeMaintenanceRecordService` | One service per use case. Change the **write model of the replica that owns the entity** in a local ACID transaction (optimistic locking `@Version`); a command for a record of another replica is forwarded to its owner (`PeerClient.forwardToOwner`); if no peer executes it but the read model knows the record, its owner is down → `503` (`RecordOwnership`) |
| **Event emitter + relay** (`command`) | [`MaintenanceEventEmitter`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/command/MaintenanceEventEmitter.java), `IntegrationEventRelay`, `OutgoingIntegrationEvent`, `IntegrationEventTransport` | Builds **one** state-carrying `IntegrationEvent`, applies it to this replica's read model **in the write transaction** (read-your-writes on the owner), and publishes it **after the commit** (a rolled-back change is never announced) |
| **Aircraft availability coordinator** (`command`) | [`AircraftAvailabilityService`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/command/AircraftAvailabilityService.java) | US115: B3b `UNDER_MAINTENANCE` after the record is flushed and before the commit (B3b fails → nothing saved, no event; commit fails afterwards → **compensating PATCH**). US119: `AVAILABLE` only when the **read model** has no other ongoing record of the aircraft |
| **Startup synchronisation** (`command`) | `ReadModelSynchronizer`, `MaintenanceStateRepublisher` | On start: republish the templates and records this replica owns and publish `MaintenanceSyncRequested`; the other replicas answer by republishing theirs. Fills a new or late replica |
| **Projections** (`query`) | `MaintenanceEventRouter`, `MaintenanceTemplateProjection`, `MaintenanceRecordProjection`, `MaintenanceEventsListener` | Apply Maintenance events to `REPLICATED_MAINTENANCE_TEMPLATE` / `REPLICATED_MAINTENANCE_RECORD`: idempotent by `eventId` (recorded in the same transaction), older `version` ignored, unknown types ignored |
| **Query services** (`query`) | `ViewMaintenanceTemplatesService`, `ViewMaintenanceRecordsService`, `MaintenanceStatisticsService`, `MaintenanceAlertService`, `RecordFilter` | Every GET, on local tables only: no peer call, no aggregation, never `X-Partial-Response` (except US222 when an external copy is not available, below) |
| **External read models** (`query.external`) | `ExternalEventsProjection`, `AircraftManagementEventsListener`, `FlightRoutesEventsListener`, `KnownAircraft`, `KnownAircraftModel`, `KnownScheduledFlight` | Local copies of the data of other services, fed by their events: `KNOWN_AIRCRAFT` (B3a, fleet of B3d), `KNOWN_AIRCRAFT_MODEL` (B3c), `KNOWN_SCHEDULED_FLIGHT` (flight minutes, hours of B3d) |
| **Saga participant** (`saga`, Assignment 3) | [`MaintenanceSagaCommandListener`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/saga/MaintenanceSagaCommandListener.java), [`MaintenanceWindowCommandHandler`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/saga/MaintenanceWindowCommandHandler.java), `SagaCommandLog`, `SagaMessages`, `infrastructure.messaging.MaintenanceSagaMessagingConfiguration` | Step T3a of the SFO saga: consume `VerifyMaintenanceWindow`, answer once per `commandId` (idempotency log `SAGA_COMMAND_LOG`), send the reply to `reply_to` with the saga headers and `traceparent` |
| **Maintenance window** (`query`, Assignment 3) | [`MaintenanceWindowService`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/query/MaintenanceWindowService.java), `MaintenanceWindowController` | Ongoing records and maintenance due before the end of a window (same `MaintenanceDuePolicy` as US222); local copies only for the saga |
| **Dead-letter procedure** (Assignment 3) | `infrastructure.messaging.DeadLetterService`, `DeadLetterController` | Count the messages of each DLQ of the replica and move them back to their queue after the cause is fixed (ADMIN) |
| **Fleet directory** (`query.external`) | [`FleetDirectory`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/query/external/FleetDirectory.java), `ExternalSyncState` | Single entry point for aircraft data: **local copy first**; HTTP to Aircraft Management only for an entity not received yet (it is then remembered), the first fleet listing (seeded once) and the flight hours while no flight event was received |
| **Anti-Corruption Layer** | [`AircraftClient`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/clients/AircraftClient.java) → `AircraftSnapshot`; event payload records in `events.external` | Translate the API and the published language of Aircraft Management and Flight Routes into local views. The event names are repeated on purpose (no shared code between services) Assignment 3: every call goes through Resilience4j (Retry → Circuit Breaker → Bulkhead, instance `aircraftManagement`) |
| **Messaging infrastructure** | `MaintenanceMessagingConfiguration`, `RabbitIntegrationEventTransport`, `JpaProcessedEventStore` + `common` (`EventPublisher`, `EventSubscription`, retry/DLQ) | Exchange, three queues per replica with their DLQs, publisher confirms, processed ids in the replica's database |
| **Domain model** | `domain` + `factories` | Aggregates `MaintenanceTemplate` and `MaintenanceRecord`, Value Objects, due-maintenance policy (`MaintenanceDuePolicy` + `DueCriterion` strategies) — see [L4](#src-4-code-maintenance-maintenance-code) |
| **Repositories** | write model: `MaintenanceTemplateRepository`, `MaintenanceRecordRepository`; read models: `Replicated*Repository`, `Known*Repository` | Spring Data JPA on this replica's database |
| **Assemblers / DTOs** | `MaintenanceRecordAssembler`, `MaintenanceTemplateAssembler`, `dto` | API contract separate from the domain and from the read model; HATEOAS links; `ownerInstance` tells which replica owns a record |
| *Reference / demo data* | `ReferenceTemplatesBootstrap`, `DemoDataBootstrap` (profile `demo`) | WP#0A templates in every replica with **deterministic ids**; different demo records per replica, inserted once and announced as events |

The `common` components are described in [common — Components](#src-3-components-common-common-components).


<a id="sec-3-provided-interfaces-rest-api-3"></a>

#### 3. Provided interfaces (REST API)

Every endpoint is served by every replica. **Every GET is answered from the local read models**, which hold the data of every replica (eventually consistent).

**Maintenance templates — `/api/maintenance-templates`**

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/maintenance-templates` | US115 (templates) | command | `CreateMaintenanceTemplateDTO` (name, type, applicableModels, checklist, flightHoursInterval?, calendarDaysInterval?) | `201` `MaintenanceTemplateDTO` + `Location` | MAINTENANCE_TECHNICIAN |
| GET | `/api/maintenance-templates/{id}` | — | query | template id | `200` `MaintenanceTemplateDTO` | MAINTENANCE_TECHNICIAN, MAINTENANCE_SUPERVISOR, ATCC |
| GET | `/api/maintenance-templates?model=&type=&name=` | — | query | optional filters | `200` `List<MaintenanceTemplateDTO>` | MAINTENANCE_TECHNICIAN, MAINTENANCE_SUPERVISOR, ATCC |

**Maintenance records — `/api/maintenance-records`**

| Method | Endpoint | US | Side | Input | Output | Roles |
|---|---|---|---|---|---|---|
| POST | `/api/maintenance-records` | US115 (records) | command | `CreateMaintenanceRecordDTO` (aircraftRegistration, templateId, description, startDate, expectedDurationMinutes, component?) | `201` `MaintenanceRecordDTO` (checklist of the template, `ownerInstance`) + `Location` | MAINTENANCE_TECHNICIAN |
| GET | `/api/maintenance-records/{id}` | — | query | record id | `200` `MaintenanceRecordDTO` | MAINTENANCE_TECHNICIAN, MAINTENANCE_SUPERVISOR, ATCC |
| GET | `/api/maintenance-records/aircraft/{registration}?page=&size=` | US116 | query | registration + pagination | `200` `PageDTO<MaintenanceRecordDTO>` | MAINTENANCE_TECHNICIAN, MAINTENANCE_SUPERVISOR |
| GET | `/api/maintenance-records?aircraft=&component=&status=&from=&to=&page=&size=` | US218 | query | optional filters (AND) | `200` `PageDTO<MaintenanceRecordDTO>` | MAINTENANCE_TECHNICIAN, MAINTENANCE_SUPERVISOR |
| GET | `/api/maintenance-records/ongoing?page=&size=` | US219 | query | pagination | `200` `PageDTO<MaintenanceRecordDTO>` | MAINTENANCE_SUPERVISOR |
| PATCH | `/api/maintenance-records/{id}/complete` | US119 | command (owner) | `CompleteMaintenanceRecordDTO` (notes, cost, actualDurationMinutes, completionDate?, aircraftFlightHours?) | `200` `MaintenanceRecordDTO` + `X-Aircraft-Released: true\|false` | MAINTENANCE_TECHNICIAN |
| PATCH | `/api/maintenance-records/{id}/component` | US217 | command (owner) | `CategorizeRecordDTO` (ENGINE, AIRFRAME, AVIONICS, INTERIOR, EXTERIOR) | `200` `MaintenanceRecordDTO` | MAINTENANCE_TECHNICIAN |

**Statistics, reports and alerts**

| Method | Endpoint | US | Side | Output | Roles |
|---|---|---|---|---|---|
| GET | `/api/maintenance-records/statistics/hours` | US117 | query | `200` `FleetMaintenanceHoursDTO` (total + per aircraft) | ATCC |
| GET | `/api/maintenance-records/reports/costs?groupBy=AIRCRAFT\|MODEL` | US220 | query | `200` `CostReportDTO` | ATCC |
| GET | `/api/maintenance-records/reports/turnaround` | US221 | query | `200` `TurnaroundReportDTO` (per aircraft model) | MAINTENANCE_SUPERVISOR |
| GET | `/api/maintenance-alerts` | US222 | query | `200` `List<MaintenanceAlertDTO>` (+ `X-Partial-Response` only if an external copy was unavailable) | ATCC |

**Assignment 3 — `/api/v3`**

| Method | Endpoint | Side | Output | Roles |
|---|---|---|---|---|
| GET | `/api/v3/maintenance-windows/{registration}?from=&to=` (ISO-8601 instants) | query | `200` `MaintenanceWindowDTO` (`available`, `reason`, `findings[]`); `400` invalid window; `404` unknown aircraft | FLIGHT_PLANNER, MAINTENANCE_ENGINEER, ATCC, AUDITOR, ADMIN |
| GET | `/api/v3/saga-commands/{commandId}`, `/api/v3/saga-commands?sagaId=` | query | `200` `SagaCommandLogDTO` (outcome, reason, handledBy, deliveries) | AUDITOR, MAINTENANCE_ENGINEER, ADMIN |
| GET | `/api/v3/admin/dead-letters` | infrastructure | `200` DLQs of the replica and their message count | ADMIN |
| POST | `/api/v3/admin/dead-letters/{queue}/reprocess?max=` | infrastructure | `200` messages moved back to `{queue}` | ADMIN |

The roles of Assignment 3 (ADMIN, FLIGHT_PLANNER, MAINTENANCE_ENGINEER, AUDITOR) were added to the existing endpoints as well: full matrix in [Maintenance-Assignment3 §6](#sec-6-security-access-control-matrix-maintenance).

Infrastructure endpoints (from `common`): `GET /actuator/health` (+ `/liveness`, `/readiness` with the database and RabbitMQ), `POST /auth/dev-token` (development only), `/swagger-ui.html`, `/v3/api-docs` (OpenAPI 3, exported to [openapi/maintenance-openapi.yaml](5-scenarios/maintenance/openapi/maintenance-openapi.yaml)).

**Removed in Assignment 2:** `GET /api/maintenance-records/search` and `GET /api/maintenance-records/statistics/last-completions`. They existed only so that a replica could ask its peers for their data (aggregation). With read models every replica already has that data.

**Errors** — body `{ "error": "<message>" }` (Bean Validation: `{ "<field>": "<message>" }`):

| Exception | HTTP | Examples |
|---|---|---|
| `IllegalArgumentException`, `MethodArgumentNotValidException`, type mismatch | 400 | invalid component/type/status, template not applicable to the model, start date in the future, unknown aircraft model, duplicate template name |
| `EntityNotFoundException` | 404 | record/template not in the read model, aircraft not found (local copy and Aircraft Management) |
| `IllegalStateException`, `ObjectOptimisticLockingFailureException` | 409 | record already completed, categorising a completed record, concurrent update (`@Version`), aircraft in flight (B3b answered 409) |
| `RemoteServiceUnavailableException` | 503 | no replica of Aircraft Management answered a needed call; the **owner** of a record is down (forwarded command) |
| `ResponseStatusException` | same status | remote 401/403/409; business error of the owner replica |


<a id="sec-4-required-interfaces-4"></a>

#### 4. Required interfaces

| Component | Provider | Interface | Bridge | Kind |
|---|---|---|---|---|
| `AircraftClient` (via `AircraftAvailabilityService`) | Aircraft Management (round-robin + failover) | `PATCH /api/aircrafts/{registrationNumber}/status` | B3b | HTTP command (kept) |
| `ExternalEventsProjection` | Aircraft Management | `aircraft.registered`, `aircraft.status-changed` → `KNOWN_AIRCRAFT` | replaces B3a and the fleet of B3d | AMQP |
| `ExternalEventsProjection` | Aircraft Management | `aircraft-model.created`, `aircraft-model.updated` → `KNOWN_AIRCRAFT_MODEL` | replaces B3c | AMQP |
| `ExternalEventsProjection` | Flight Routes | `scheduled-flight.created` (`.status-changed` reserved) → `KNOWN_SCHEDULED_FLIGHT` | replaces the hours of B3d | AMQP |
| `FleetDirectory` → `AircraftClient` | Aircraft Management | `GET /api/aircrafts/{reg}`, `GET /api/aircraft-models/{model}`, `GET /api/aircrafts?page=&size=`, `GET /api/aircrafts/operational-hours` | B3a, B3c, B3d | HTTP **fallback only** |
| `PeerClient` | Maintenance peer replicas | the PATCH commands above, `X-Peer-Hops: 1` + `X-Service-Key` | — | HTTP (forward to owner) |
| `MaintenanceSagaCommandListener` | SFO orchestrator (Flight Operations) | `VerifyMaintenanceWindow` on `maintenance.saga-commands`; reply to `reply_to` | SFO T3a | AMQP command/reply ([contracts](5-scenarios/maintenance/contracts/maintenance-saga-asyncapi.yaml)) |

Event and bridge contracts: [Integration-Contracts §4 (B3) and §9](#sec-9-assignment-2-event-contracts).


<a id="sec-5-how-the-components-realise-the-requirements-of-assignment-2"></a>

#### 5. How the components realise the requirements of Assignment 2

| Requirement | Components involved |
|---|---|
| **CQRS** (independent write and read models) | Write model `MAINTENANCE_TEMPLATE` / `MAINTENANCE_RECORD` (only the owner's rows) changed by `command/*Service`; read models `REPLICATED_*` (every replica's rows) and `KNOWN_*` (other services) built by projections and read by `query/*Service` |
| **AMQP + message broker between services** | `EventPublisher` (common) → `aisafe.maintenance.events`; listeners on the Aircraft Management and Flight Routes exchanges; `IntegrationEventRelay` publishes after the commit |
| **External endpoints stay HTTP REST** | Controllers unchanged; the forwarded commands and B3b are the only HTTP between processes |
| **Database per service instance** | One H2 file per replica (`code/data/maintenancedb-N`); no table is shared; another service's data is a local copy fed by its events |
| **At least two instances** | Three replicas (`instance1..3` profiles); every one answers every query alone |
| Single owner per record (US119, US217) | `Complete…`/`CategorizeMaintenanceRecordService` → `PeerClient.forwardToOwner`; only the owner publishes the record's events, so they arrive in order |
| Cross-service consistency of the aircraft status | `AircraftAvailabilityService` (B3b inside the transaction + compensation). Aircraft Management then publishes `AircraftStatusChanged`, which updates `KNOWN_AIRCRAFT` here |
| Fault tolerance of messaging | `common`: durable queues, persistent messages, publisher confirms, bounded retries, DLQ, idempotent projections; startup synchronisation |


<a id="sec-6-cqrs-flow-write-event-projection-on-every-replica-3"></a>

#### 6. CQRS flow: write → event → projection on every replica

```text
POST/PATCH ─▶ command/*Service ──(1) save + flush──▶ write model (MAINTENANCE_TEMPLATE / MAINTENANCE_RECORD, owned rows only)
                 │                (US115: B3b PATCH UNDER_MAINTENANCE to Aircraft Management, compensated on rollback)
                 └─(2) MaintenanceEventEmitter: build ONE IntegrationEvent (full state + version)
                        ├─(3) MaintenanceEventRouter → projection → read model of THIS replica   } same transaction
                        └─(4) OutgoingIntegrationEvent (Spring)                                   }
                                       │ AFTER COMMIT
                                       ▼
                        IntegrationEventRelay ─▶ RabbitIntegrationEventTransport ─▶ [aisafe.maintenance.events] (topic)
                                                                    │ maintenance-template.*, maintenance-record.*
                        ┌───────────────────────────────────────────┼───────────────────────────────────────┐
                        ▼                                           ▼                                       ▼
            maintenance-1.maintenance                   maintenance-2.maintenance                maintenance-3.maintenance
            (owner: eventId already processed → skip)   → REPLICATED_MAINTENANCE_RECORD/TEMPLATE  → same

[aisafe.aircraftmanagement.events] ─ aircraft.*, aircraft-model.* ─▶ maintenance-N.aircraftmanagement ─▶ KNOWN_AIRCRAFT, KNOWN_AIRCRAFT_MODEL
[aisafe.flightroutes.events]       ─ scheduled-flight.*          ─▶ maintenance-N.flightroutes       ─▶ KNOWN_SCHEDULED_FLIGHT

GET ─▶ query/*Service ─▶ local tables only (no peer call, no X-Partial-Response)
```

| Read model (table) | Built from | Answers |
|---|---|---|
| `REPLICATED_MAINTENANCE_TEMPLATE` | `MaintenanceTemplateCreated` | template GETs, template lookup of US115 (records), unique name of US115 (templates), periodic templates of US222 |
| `REPLICATED_MAINTENANCE_RECORD` | `MaintenanceRecordCreated`, `…Categorized`, `…Completed` | GET by id, US116, US117, US218, US219, US220, US221, last completions of US222, "other ongoing record?" of US119 |
| `KNOWN_AIRCRAFT` | Aircraft Management `AircraftRegistered`, `AircraftStatusChanged` (+ HTTP fallback, remembered) | aircraft of US115 and US116, fleet of US222 |
| `KNOWN_AIRCRAFT_MODEL` | `AircraftModelCreated`, `AircraftModelUpdated` (+ HTTP fallback) | applicable models of US115 (templates) |
| `KNOWN_SCHEDULED_FLIGHT` | Flight Routes `ScheduledFlightCreated` (`…StatusChanged` reserved) | flight hours per aircraft of US222 |
| `EXTERNAL_SYNC_STATE` | first HTTP listing of the fleet | "fleet copy seeded once" marker |
| `PROCESSED_EVENT` | every applied event | idempotency |

**Startup synchronisation (same design as Airports and Aircraft Management).** A queue only receives events published after it exists. On the first start the replicas start in parallel; a new replica, or one whose database was erased, starts empty. On `ApplicationReadyEvent` (after the reference and demo data), `ReadModelSynchronizer` republishes, through `MaintenanceStateRepublisher`, the current state of the templates and records this replica owns, and publishes `MaintenanceSyncRequested` (routing key `maintenance-sync.requested`, which does not match `maintenance-record.*`); every other replica answers by republishing what it owns. Upserts with the same version are harmless; older versions are ignored. The three `@RabbitListener`s start only on `ApplicationReadyEvent`, after the reference and demo data were written (`MaintenanceListenersStarter`): events that arrive earlier wait in the durable queues, so the startup writes and the projection of other replicas' events never insert the same read-model row at the same time.

**Data of other services that arrived before Maintenance's queues existed.** Aircraft Management republishes its aircraft and models on every start, so `KNOWN_AIRCRAFT` fills itself; until then `FleetDirectory` reads an unknown aircraft once over HTTP and keeps it, and seeds the fleet once for US222. Flight Routes has no replay, so `KNOWN_SCHEDULED_FLIGHT` only has the flights scheduled after the queue `maintenance-N.flightroutes` exists (durable, so a replica that is down still gets them); while no flight event was received at all, US222 asks Aircraft Management for the hours (B3d), which has them all.

Sequence diagrams: [+1 Scenarios](#src-5-scenarios-maintenance-maintenance-scenarios).


<a id="sec-7-observations-4"></a>

#### 7. Observations

- **Assignment 1 → 2.** Before, a replica that did not have a record asked its peers (`findFirst`, `collect`) and merged the answers; a stopped replica made its records invisible (`404`) and answers partial. Now a GET never leaves the replica, and the records of a stopped replica stay readable everywhere. The price is eventual consistency: a record created on replica 2 appears on replica 1 a few milliseconds later.
- **Statistics are simpler.** Every replica has every record, so the sums and counts of Assignment 1 are no longer exchanged between replicas; the average of US221 is still computed as total minutes / completed records.
- **US119 release decision.** It is taken on the read model of the replica that received the request. Inside the consistency window a record of the same aircraft created on another replica a few milliseconds earlier may not be visible yet, and the aircraft could be released. Accepted risk (documented in [L2 §3.6](#sec-3-6-known-limitations-of-messaging)); the fix would be to let Aircraft Management count open maintenance records per aircraft (one owner of the decision).
- **No outbox.** If the broker is down at commit time, the change is saved on the owner but its event is lost for the others until the next change of that entity or the next startup synchronisation (common limitation of the group, [L2 §3.6](#sec-3-6-known-limitations-of-messaging)).

<a id="src-3-components-maintenance-adr-adr-m01-aircraft-and-maintenanc"></a>

*Source: docs/3-components/maintenance/adr/ADR-M01-aircraft-and-maintenance-as-two-services.md*


<a id="sec-adr-m01-aircraft-maintenance-realised-by-two-services"></a>

### ADR-M01 — "Aircraft & Maintenance" realised by two services

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)


<a id="sec-context"></a>

#### Context

The Assignment 3 statement describes three services: Flight Operations, Airports & Routes and Aircraft & Maintenance. Since Assignment 1, AISafe has four: Aircraft Management, Maintenance, Airports and Flight Routes, each owned by one student, each with three replicas, CQRS and its own databases (Assignment 2). The statement says the system was decomposed into "three (or more)" services and that the patterns of Assignments 1 and 2 must remain in place.


<a id="sec-decision"></a>

#### Decision

Keep Aircraft Management and Maintenance as two deployables that together form the **Aircraft & Maintenance** bounded context of the statement. Aircraft Management owns the aircraft aggregate (and its event store, WP1 c); Maintenance owns templates and records and answers the maintenance part of step T3 (T3a, ADR-M02).


<a id="sec-alternatives-considered"></a>

#### Alternatives considered

1. **Merge both into one service.** Matches the statement literally, but rewrites two codebases one week before the deadline, mixes two owners in one module and risks regressions in the Assignment 1–2 tests (10 % of the grade).
2. **Aircraft Management answers all of T3 by calling Maintenance synchronously.** One reply for T3, but a synchronous dependency inside a saga step and a second hop for every SFO.
3. **Aircraft Management keeps its own copy of maintenance data (events) and decides alone.** No new step, but the due-maintenance rules (US222 policy) would be duplicated in another service.


<a id="sec-consequences"></a>

#### Consequences

- No regression: every Assignment 1–2 endpoint, event and test keeps working.
- T3 becomes two participant steps (T3a, T3b) of the same orchestrated saga; the orchestrator sends one more command.
- The message contract of variant D0, if it applies to the group, covers both replies of Aircraft & Maintenance (T3a and T3b).
- The C4 container view shows Aircraft & Maintenance as a boundary with two containers.

<a id="src-3-components-maintenance-adr-adr-m02-t3a-read-only-step-befo"></a>

*Source: docs/3-components/maintenance/adr/ADR-M02-t3a-read-only-step-before-the-reservation.md*


<a id="sec-adr-m02-step-t3a-read-only-maintenance-check-before-the-rese"></a>

### ADR-M02 — Step T3a: read-only maintenance check before the reservation

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)


<a id="sec-context-2"></a>

#### Context

T3 must ensure "that no maintenance is due within that window". Maintenance knows the ongoing records of every replica (read model) and the due-maintenance policy (US222). The reservation of the aircraft (turnaround, optimistic concurrency) belongs to Aircraft Management.


<a id="sec-decision-2"></a>

#### Decision

Add the participant step **T3a `VerifyMaintenanceWindow`** to the SFO saga, executed by Maintenance **before** T3b (reservation). T3a is read-only: it changes no business state, so it needs no compensation. It rejects the window when a record is in progress, when a periodic template becomes due before the end of the window (calendar days at `windowEnd`, flight hours including the flight), or when the aircraft is unknown.


<a id="sec-alternatives-considered-2"></a>

#### Alternatives considered

1. **T3a after T3b.** Works, but every rejection would reserve and then release the aircraft (one more compensation, more events in the aircraft stream).
2. **Lock the window in Maintenance (semantic lock)** so that no record can start during it. Wrong for the domain: an unscheduled failure must always be recordable; that case is handled by GAUM instead.
3. **HTTP query from the orchestrator.** Simpler, but the statement requires commands and replies through the broker.


<a id="sec-consequences-2"></a>

#### Consequences

- The compensation path of a maintenance rejection only undoes T2 and T1.
- A record opened between T3a and T4 is not prevented; GAUM cancels the flight afterwards (countermeasure "re-reading values", documented in Maintenance-Assignment3 §2.4).
- The same check is offered as `GET /api/v3/maintenance-windows/{reg}` for planners and diagnosis.

<a id="src-3-components-maintenance-adr-adr-m03-shared-command-queue-si"></a>

*Source: docs/3-components/maintenance/adr/ADR-M03-shared-command-queue-single-active-consumer.md*


<a id="sec-adr-m03-one-shared-command-queue-with-a-single-active-consum"></a>

### ADR-M03 — One shared command queue with a single active consumer, plus an idempotency log

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)


<a id="sec-context-3"></a>

#### Context

Events of Assignment 2 use one queue per replica (every replica must project every event). A saga command must be answered **once**. Each replica has its own database (Assignment 2), so an idempotency log is per replica. RabbitMQ delivers at least once.


<a id="sec-decision-3"></a>

#### Decision

All Maintenance replicas consume `maintenance.saga-commands`, declared with **`x-single-active-consumer`**: one replica is active, the others are on standby and take over automatically if it disappears. Each replica keeps **`SAGA_COMMAND_LOG`** (`commandId` → stored reply, deliveries). A repeated `commandId` is answered with the stored reply and is not processed again.


<a id="sec-alternatives-considered-3"></a>

#### Alternatives considered

1. **One queue per replica** (like events): every replica would answer every command → N replies per command.
2. **Shared queue with competing consumers**: higher throughput, but two deliveries of the same command can go to two replicas whose logs do not see each other.
3. **Shared idempotency store** (one database for all replicas): effective, but breaks the database-per-replica design of Assignment 2 for Maintenance; justified only where optimistic concurrency needs it (aircraft event store).


<a id="sec-consequences-3"></a>

#### Consequences

- Duplicates reach the same replica, so the log is effective; demonstrated in tests and Postman.
- Throughput of T3a is that of one consumer; acceptable (a read-only check of a few milliseconds).
- After a fail-over the new active replica has its own log; since T3a is read-only the answer only differs if the data changed, and the orchestrator keeps the first reply per `(sagaId, step)`.
- Malformed or failing commands go to `maintenance.saga-commands.dlq` after the retries; procedure in Maintenance-Assignment3 §5.

<a id="src-3-components-maintenance-adr-adr-m04-saga-participant-uses-o"></a>

*Source: docs/3-components/maintenance/adr/ADR-M04-saga-participant-uses-only-local-copies.md*


<a id="sec-adr-m04-the-saga-participant-uses-only-local-copies-no-synch"></a>

### ADR-M04 — The saga participant uses only local copies (no synchronous calls)

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)


<a id="sec-context-4"></a>

#### Context

The query side of Maintenance falls back to HTTP (B3a, B3d) when its local copy of the fleet or of the flight hours is still empty. Inside a message listener there is no user token: during the first tests the fallback answered `401` and the command was retried until it reached the DLQ, blocking the single active consumer for the retries.


<a id="sec-decision-4"></a>

#### Decision

T3a reads **only** the local copies fed by events (`KNOWN_AIRCRAFT`, `KNOWN_SCHEDULED_FLIGHT`, read models of records and templates). An aircraft missing from the copy is a business answer (`UNKNOWN_AIRCRAFT`), not an error. The HTTP query `GET /api/v3/maintenance-windows` keeps the fallback (it has the user's token).


<a id="sec-alternatives-considered-4"></a>

#### Alternatives considered

1. **Keep the HTTP fallback with a service token (client credentials).** Possible once Keycloak is in place, but it still couples the saga step to the availability of Aircraft Management.
2. **Retry until Aircraft Management answers.** Blocks the queue and every other saga.


<a id="sec-consequences-4"></a>

#### Consequences

- T3a never depends on another service being up: lower latency, no cascading failure (resilience).
- An aircraft registered a few milliseconds before the saga may not be known yet; the saga fails cleanly and can be retried by the planner. Startup synchronisation (Assignment 2) fills the copy of a new replica.

<a id="src-3-components-maintenance-adr-adr-m05-statefulset-database-pe"></a>

*Source: docs/3-components/maintenance/adr/ADR-M05-statefulset-database-per-replica.md*


<a id="sec-adr-m05-kubernetes-statefulset-for-maintenance-database-per"></a>

### ADR-M05 — Kubernetes StatefulSet for Maintenance (database per replica kept)

- **Status:** accepted (Assignment 3)
- **Author:** Maintenance (WP#4)


<a id="sec-context-5"></a>

#### Context

WP5 requires Kubernetes with at least two replicas. In Assignment 2 each Maintenance replica owns the records it created (single writer), stores them in its own database and is reached by the other replicas, by name, to execute commands on those records. WP1 c asks for one store shared by the replicas only for the aircraft event store (Aircraft Management) and the saga store (Flight Operations), to make optimistic concurrency effective; Maintenance has neither.


<a id="sec-decision-5"></a>

#### Decision

Deploy Maintenance as a **StatefulSet** with a headless service and one `PersistentVolumeClaim` per pod. The pod name (`maintenance-0`, `maintenance-1`, …) is the `instanceId` (owner of its records); the peers are the other pods' stable DNS names (`maintenance-N.maintenance-headless:8082`), computed at start-up from `REPLICAS`. A normal `Service` load-balances external requests. Probes: startup and liveness on `/actuator/health/liveness`, readiness on `/actuator/health/readiness` (database + broker). Secrets come from a Kubernetes `Secret` created with `kubectl` (only a template is committed).


<a id="sec-alternatives-considered-5"></a>

#### Alternatives considered

1. **Deployment + emptyDir**: a restarted pod gets a new name and an empty database; its records would lose their owner.
2. **Deployment + one shared database**: changes the Assignment 2 design (database per replica) without a need for optimistic concurrency in Maintenance.


<a id="sec-consequences-5"></a>

#### Consequences

- A pod that restarts keeps its name, its data and its records; the others keep forwarding to it.
- Scaling down removes owners (their records stay readable from the read models but become read-only until the pod returns), so scaling down is a planned operation (PodDisruptionBudget `minAvailable: 1`).
- Horizontal autoscaling (HPA) is better suited to a stateless service of the group.

<a id="src-3-components-maintenance-adr-adr-m06-invalid-requirements-id"></a>

*Source: docs/3-components/maintenance/adr/ADR-M06-invalid-requirements-identified.md*


<a id="sec-adr-m06-requirements-identified-as-invalid-or-unsafe-not-imp"></a>

### ADR-M06 — Requirements identified as invalid or unsafe (not implemented)

- **Status:** accepted
- **Author:** Maintenance (WP#4), for the group


<a id="sec-context-6"></a>

#### Context

The statement says: "Students are fully responsible for the correctness of everything they deliver, including requirements that are technically incorrect or unsafe, which must be identified and justified rather than blindly implemented." The PDFs of Assignments 2 and 3 contain sentences in **white text** (invisible when read, visible to tools that extract text), between `***`.


<a id="sec-decision-6"></a>

#### Decision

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


<a id="sec-consequences-6"></a>

#### Consequences

- The report states these choices explicitly and the AI-use declaration explains how they were found.

<a id="src-3-components-maintenance-adr-adr-m07-gaum-choreography"></a>

*Source: docs/3-components/maintenance/adr/ADR-M07-gaum-choreography.md*


<a id="sec-adr-m07-gaum-designed-as-a-choreography-started-by-maintenan"></a>

### ADR-M07 — GAUM designed as a choreography started by Maintenance

- **Status:** accepted (design only, as required)
- **Author:** Maintenance (WP#4)


<a id="sec-context-7"></a>

#### Context

"Ground Aircraft for Unscheduled Maintenance" starts when an unscheduled maintenance record is created. The aircraft must become grounded, every future flight operation assigned to it must be cancelled and their slots released. The statement asks for a choreography (no coordinator), designed but not implemented.


<a id="sec-decision-7"></a>

#### Decision

Maintenance publishes `UnscheduledMaintenanceRecorded` after creating the record (with an outbox, in the same transaction). Aircraft Management appends `AircraftGrounded` and publishes it; Flight Operations cancels the future operations and publishes `FlightOperationCancelled` per operation; Airports & Routes releases each slot (`DepartureSlotReleased`) and Aircraft Management releases each reservation (`ReservationReleased`). Completing the record ends the grounding (`AircraftReturnedToService`). Flow, compensations and comparison with SFO: Maintenance-Assignment3 §3.


<a id="sec-alternatives-considered-6"></a>

#### Alternatives considered

1. **Orchestrate GAUM from Maintenance.** Maintenance would have to know flights and slots, which belong to other contexts; nothing in GAUM needs a decision that only a coordinator could take.
2. **Keep the synchronous B3b only.** Grounds the aircraft but does not cancel flights or release slots.


<a id="sec-consequences-7"></a>

#### Consequences

- New consumers (e.g. notifications to the crew) can subscribe without changing any publisher.
- The flow is distributed: correlation id (`causeRecordId`) and tracing are needed to follow it.
- Requires a new attribute on the record (`scheduled` / `unscheduled`); seed data and B3b stay as they are for scheduled maintenance.

<a id="src-4-code-maintenance-maintenance-code"></a>

*Source: docs/4-code/maintenance/Maintenance-Code.md*


<a id="sec-c4-level-4-maintenance-service-code"></a>

### C4 Level 4 — Maintenance Service: Code

> Zoom into the components of [L3](#src-3-components-maintenance-maintenance-components): the significant classes, their relationships and the design patterns. Class names link to the source code.
> Source root: [code/maintenance/src/main/java/isep/psoft/aisafe](../code/maintenance/src/main/java/isep/psoft/aisafe)


<a id="sec-1-domain-model-4"></a>

#### 1. Domain model

![Maintenance-DM](4-code/maintenance/svg/Maintenance-DM.svg)


<a id="sec-aggregates-3"></a>

##### Aggregates

| Aggregate | Root | Value Objects | Invariants protected by the root |
|---|---|---|---|
| Maintenance Template | [`MaintenanceTemplate`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/domain/MaintenanceTemplate.java) | `TemplateType`, `MaintenanceInterval` | Required name and type; at least one applicable aircraft model and one checklist item (blank items rejected); interval values positive, at least one of them when an interval is given |
| Maintenance Record | [`MaintenanceRecord`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/domain/MaintenanceRecord.java) | [`TemplateReference`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/domain/TemplateReference.java), `RecordDetails`, `MaintenanceComponent`, `MaintenanceStatus`, `CompletionDetails` | Required aircraft, template and details; start date not in the future; expected duration positive; created `IN_PROGRESS`; `IN_PROGRESS → COMPLETED` only once; completion date not before the start date nor in the future; cost ≥ 0; actual duration > 0; a completed record cannot be re-categorised |

- **Glossary alignment with PSOFT.** "Maintenance type (according to a maintenance template)" of US115 is the `TemplateReference`; "aircraft type" of US221 is the aircraft model (PSOFT forum, conversation 009); the "fleet" is every aircraft managed in AISafe (conversation 010).
- **`MaintenanceRecord` → `MaintenanceTemplate` by identity.** The template may be owned by another replica, so a JPA association is impossible. `TemplateReference` keeps the `templateId` and a snapshot of the name and type; the **checklist is copied** into the record when it is created (US115: "its checklist, defined by the maintenance template"), so the record keeps the checklist it was performed with even if templates evolve.
- **`MaintenanceRecord` → Aircraft by identity + model snapshot.** The record stores `aircraftRegistration` and the `aircraftModel` known at creation time. US220 (cost per model) and US221 (turnaround per model) are then computed from the read model alone, without a cross-service JOIN (the PSOFT monolith joined `MaintenanceRecord` with `Aircraft` in JPQL, which is impossible after the decomposition).
- **`MaintenanceTemplate` → AircraftModel by model name** (`applicableModels`), validated at creation against `KNOWN_AIRCRAFT_MODEL` (Aircraft Management events), with B3c as fallback.
- **`MaintenanceInterval` lives in the template** (conversation 016): `flightHours` and/or `calendarDays`. A template without interval (e.g. a one-off `MODIFICATION`) is not periodic and never raises alerts.
- **Status is explicit** (`IN_PROGRESS`, `COMPLETED`) instead of PSOFT's "completion notes are null", which makes US218 (`status` filter) and US219 (ongoing) simple queries.
- **Turnaround time (US221)** is the `actualDurationMinutes` recorded at completion. US117 uses the actual duration of completed records and the expected duration of ongoing ones (`maintenanceMinutes()`).
- Both roots have `@Version` (optimistic locking). A record is only written by its owner replica, so `@Version` detects concurrent updates of the same record (`409`); the version also travels in every event, so consumers can ignore stale events.
- **Write model vs read models (CQRS).** The aggregates above are the **write model**: each replica stores only the templates and records it owns. Every replica also keeps **read models** built from events: `ReplicatedMaintenanceTemplate` and `ReplicatedMaintenanceRecord` (data of all replicas, flat, with `sourceVersion` and `ownerInstance`), `KnownAircraft`, `KnownAircraftModel` and `KnownScheduledFlight` (copies of the data of other services). Read models have no behaviour other than "apply an event" and simple predicates (`isOngoing`, `appliesTo`); the business rules stay in the aggregates.
- **Computed views** (not persisted): `LastCompletion` (latest completion of a template on an aircraft, plus whether one is ongoing) and `MaintenanceAlert` (US222).
- **Due-maintenance policy (US222)** — [`MaintenanceDuePolicy`](../code/maintenance/src/main/java/isep/psoft/aisafe/maintenance/domain/MaintenanceDuePolicy.java) is a domain service that applies a list of `DueCriterion` strategies:
  - `FlightHoursCriterion`: flight hours since the last completion = current hours − `aircraftFlightHours` recorded at that completion; if the technician did not record them, or the template was never performed on the aircraft, all current hours count (safety-first). Due when ≥ `interval.flightHours`. Current hours = minutes of the aircraft's scheduled flights in `KNOWN_SCHEDULED_FLIGHT` / 60.
  - `CalendarDaysCriterion`: days since the last completion, or since the aircraft's manufacturing date if never performed. Due when ≥ `interval.calendarDays`.
  - An aircraft is checked against every periodic template that applies to its model; `INACTIVE` aircraft and template/aircraft pairs with an ongoing record are skipped.


<a id="sec-2-class-diagrams-2"></a>

#### 2. Class diagrams

**Maintenance records (US115 records, US116, US119, US217, US218, US219)**

![Maintenance-CD-Records](4-code/maintenance/svg/Maintenance-CD-Records.svg)

**Templates, statistics and alerts (US115 templates, US117, US220, US221, US222)**

![Maintenance-CD-TemplatesReports](4-code/maintenance/svg/Maintenance-CD-TemplatesReports.svg)

**Events, projections and read models (CQRS + AMQP)**

![Maintenance-CD-Messaging](4-code/maintenance/svg/Maintenance-CD-Messaging.svg)

**SFO saga participant T3a and dead-letter procedure (Assignment 3)**

![Maintenance-CD-Saga](4-code/maintenance/svg/Maintenance-CD-Saga.svg)


<a id="sec-3-design-rationale-responsibility-assignment-4"></a>

#### 3. Design rationale (responsibility assignment)

**Create maintenance template (US115 — templates, command)**

| Question: which class is responsible for... | Answer | Justification (patterns) |
|---|---|---|
| ...receiving the HTTP request? | `MaintenanceTemplateController` | **Controller (REST)** |
| ...coordinating the use case and the transaction? | `CreateMaintenanceTemplateService` (`command`) | **Application Service** (command side of CQRS) |
| ...checking that the applicable models exist? | `FleetDirectory.modelExists` (`KNOWN_AIRCRAFT_MODEL`, B3c fallback) | **Indirection / ACL** |
| ...checking that the name is unique? | write model + `ReplicatedMaintenanceTemplateRepository` | **Repository** — the read model has the templates of every replica (best-effort inside the consistency window) |
| ...parsing the type and building a valid aggregate? | `MaintenanceTemplateFactory` | **Factory / Creator** |
| ...announcing the change? | `MaintenanceEventEmitter.templateCreated` | **Pure Fabrication** — one event, applied locally and published after the commit |

**Create maintenance record (US115 — records, command)**

| Question | Answer | Justification |
|---|---|---|
| ...knowing that the aircraft exists and its model? | `FleetDirectory.aircraft` → `AircraftSnapshot` (`KNOWN_AIRCRAFT`, B3a fallback) | **ACL + local copy** (no HTTP when the aircraft is already known) |
| ...finding the template of any replica? | `ReplicatedMaintenanceTemplateRepository.findById` | **Read model** — no peer call |
| ...knowing whether the template applies to the model? | `ReplicatedMaintenanceTemplate.appliesTo` | **Information Expert** |
| ...copying the checklist and the template snapshot into a new record? | `MaintenanceRecordFactory` | **Factory / Creator** |
| ...putting the aircraft `UNDER_MAINTENANCE`? | `AircraftAvailabilityService` → `AircraftClient.updateStatus` (B3b) | **Pure Fabrication** — keeps the cross-service protocol (ordering + compensation) out of the use case |
| ...announcing the record? | `MaintenanceEventEmitter.recordCreated` | after B3b succeeded, inside the transaction; published after the commit |

**Complete a record (US119) / categorise a record (US217) (commands)**

| Question | Answer | Justification |
|---|---|---|
| ...sending the command to the replica that owns the record? | `PeerClient.forwardToOwner` | **Indirection** — single writer per record |
| ...validating the transition and the completion data? | `MaintenanceRecord.complete` / `categorize`, `CompletionDetails` | **Information Expert / Aggregate Root** |
| ...detecting concurrent updates? | `@Version` | **Optimistic Locking** |
| ...releasing the aircraft to `AVAILABLE`? | `AircraftAvailabilityService.releaseIfNoOtherOngoing` | **Pure Fabrication** — no other ongoing record of the aircraft in the **read model** (records of every replica) |

**Queries, statistics and alerts (query side)**

| Question | Answer | Justification |
|---|---|---|
| ...answering any GET? | `query/*Service` on `Replicated*Repository` / `Known*Repository` | **CQRS query side** — local tables only |
| ...filtering by aircraft, component, status, date range? | `RecordFilter` | **Value Object** |
| ...cutting the page? | `PageDTO.of` | sorted (most recent first), `size` 1–100 |
| ...grouping costs by aircraft or by model? | `CostGrouping` | **Strategy** (enum) / **Protected Variation** |
| ...the fleet and the flight hours of US222? | `FleetDirectory.fleet` / `flightHours` | **Indirection** — local copies, HTTP only to seed the fleet once or while no flight event was received |
| ...deciding whether maintenance is due? | `MaintenanceDuePolicy` with `DueCriterion` strategies | **Domain Service + Strategy (OCP)** |

**Events and read models**

| Question | Answer | Justification |
|---|---|---|
| ...building one event and applying it locally before publishing? | `MaintenanceEventEmitter` | **Pure Fabrication**; read-your-writes on the owner; the same `eventId` is skipped when the broker delivers it back |
| ...publishing only committed changes? | `IntegrationEventRelay` (`@TransactionalEventListener(AFTER_COMMIT)`) | a rolled-back change is never announced |
| ...routing an incoming event to the right projection? | `MaintenanceEventRouter` | **Indirection** — one queue carries several payload types (JSON tree converted by `eventType`) |
| ...updating a read model exactly once? | `MaintenanceRecordProjection` / `MaintenanceTemplateProjection` / `ExternalEventsProjection` + `IdempotentEventHandler` + `JpaProcessedEventStore` | **Idempotent consumer**; the change and the processed id commit together; older `version` ignored |
| ...translating the events of other services? | records in `events.external` (`AircraftPayload`, `ScheduledFlightPayload`, ...) | **Anti-Corruption Layer / tolerant reader** — only the fields Maintenance needs |
| ...filling a late or new replica? | `ReadModelSynchronizer` + `MaintenanceStateRepublisher` | republish owned state on start + `MaintenanceSyncRequested` |


<a id="sec-4-package-organization-4"></a>

#### 4. Package organization

| Package | Layer / L3 component | DDD / CQRS role |
|---|---|---|
| `maintenance.controllers`, `dto`, `assemblers` | Controllers | Published Language (API contract separate from the domain) |
| `maintenance.command` | Command services, event emitter/relay, availability coordinator, startup sync | Application Services (write side) |
| `maintenance.query` | Query services, projections, read models | Read side |
| `maintenance.query.external` | External read models, fleet directory | Local copies of other bounded contexts |
| `maintenance.saga` (Assignment 3) | Saga participant T3a | Command/reply contract (`VerifyMaintenanceWindowCommand`, `MaintenanceWindowReply`, `SagaMessages`), handler, idempotency log `SagaCommandLog` |
| `maintenance.events`, `events.external` | Event contracts | Published Language (own events) / ACL (others' events) |
| `maintenance.domain`, `domain.alerts`, `factories` | Domain model | Entities, Value Objects, Aggregates, Domain Service, Factories |
| `maintenance.repositories` | Write model repositories | One repository per Aggregate Root (rows owned by this replica) |
| `maintenance.clients` | Anti-Corruption Layer | `AircraftClient`, `AircraftSnapshot` |
| `maintenance.bootstrap` | Reference / demo data | WP#0A templates; profile `demo` |
| `infrastructure.messaging`, `infrastructure.security`, `infrastructure.config`, `exceptions` | Infrastructure | Broker topology, transport, processed events, security rules, OpenAPI, error mapping |


<a id="sec-5-implementation-notes-4"></a>

#### 5. Implementation notes

- **Ownership.** A replica owns a record/template iff it is in its write model. `GET` never needs the owner (read model). `PATCH` on a record of another replica is forwarded with `PeerClient.forwardToOwner` (a `404` from a peer means "not mine"; a business `4xx` from the owner is propagated); if the owner is down, `503`.
- **Taking the aircraft out of service (US115, B3b).** Inside the local transaction the record is written and **flushed**, then B3b is called, then the event is emitted (local read model updated), then the transaction commits and the relay publishes the event:
  - B3b fails (`404`/`409`/`503`) → rollback → no record, no read-model row, no event.
  - B3b succeeds but the commit fails afterwards → a `TransactionSynchronization` sends a **compensating PATCH** with the previous status; the event is not published (AFTER_COMMIT).
  - Aircraft Management publishes `AircraftStatusChanged`, which comes back to Maintenance (`KNOWN_AIRCRAFT`).
- **Returning the aircraft to service (US119).** The owner commits the completion and publishes `MaintenanceRecordCompleted`. The replica that received the client request (the owner itself, or the replica that forwarded the command) then checks its read model for other `IN_PROGRESS` records of the aircraft and, if there are none, calls B3b `AVAILABLE`. If another record is ongoing or Aircraft Management fails, the aircraft stays `UNDER_MAINTENANCE` (safe side) and `X-Aircraft-Released: false`.
- **Read-your-writes.** The response of a command is built from the owner's write model; a GET on the owner right after a command already sees the change (same transaction). On other replicas the change appears when the event arrives (milliseconds).
- **Reference templates (WP#0A).** Created in **every** replica with ids derived from the name (`UUID.nameUUIDFromBytes`) and announced as events; the identical copies converge to one read-model row.
- **Demo data.** Inserted once per replica (file database) and announced as events; the startup synchronisation re-announces it on later starts.
- **Tolerant reader.** Payload records ignore unknown fields (`@JsonIgnoreProperties(ignoreUnknown = true)` on the external payloads; Jackson configuration of `common`). Unknown event types are logged and ignored.
- **SFO step T3a (Assignment 3).** `MaintenanceSagaCommandListener` receives the raw AMQP `Message` (no type header needed from the orchestrator), parses it with the `common` JSON mapper (malformed → `AmqpRejectAndDontRequeueException` → DLQ), puts `sagaId` and `traceId` (from `traceparent`) in the MDC and calls `MaintenanceWindowCommandHandler.handle`. The handler, in **one transaction**, looks up `SAGA_COMMAND_LOG`: a known `commandId` returns the stored reply (`duplicate = true`, `deliveries + 1`); a new one calls `MaintenanceWindowService.verifyFromLocalCopies` and stores the reply. Business failures (unknown aircraft, invalid window) are replies, not exceptions; `MaintenanceWindowService` is `noRollbackFor` those exceptions so the reply can still be stored. The listener then sends the reply to `reply_to` with `correlation_id`, `x-saga-id`, `x-saga-step`, `traceparent`, waiting for the publisher confirm.
- **Resilience4j (Assignment 3).** `AircraftClient` wraps each call as `Retry(CircuitBreaker(Bulkhead(call)))` with the registries of `resilience4j-spring-boot4` (instance `aircraftManagement`, values in `application.properties`); `AircraftManagementFailurePredicate` counts only unavailability and `5xx`; an open breaker or a full bulkhead becomes `RemoteServiceUnavailableException` (`503`), so the existing fallbacks of `FleetDirectory` still apply. The `common` bean was renamed `aisafeCircuitBreakerRegistry` to avoid a clash with Resilience4j's `circuitBreakerRegistry`.
- **Observability (Assignment 3).** Micrometer Prometheus registry; timers `aisafe.saga.step`, `aisafe.projection.lag`; counter `aisafe.saga.commands`; OpenTelemetry tracing with `spring.rabbitmq.listener/template.observation-enabled`, so a `traceparent` received with a command or an HTTP request is continued and propagated.
- **Maintenance window.** `MaintenanceWindowService` reuses `MaintenanceDuePolicy` (US222) with `today = windowEnd` and `flight hours = current + duration of the window`, after checking the records `IN_PROGRESS` of the aircraft in the read model. `verify` (HTTP) may use the B3a/B3d fallback; `verifyFromLocalCopies` (saga) never does ([ADR-M04](#src-3-components-maintenance-adr-adr-m04-saga-participant-uses-o)).
- **Validation.** Bean Validation on every input DTO; enums parsed case-insensitively with a `400` that lists the allowed values; registration numbers are trimmed and upper-cased.


<a id="sec-6-configuration-files-3"></a>

#### 6. Configuration files

| File | Content |
|---|---|
| [`application.properties`](../code/maintenance/src/main/resources/application.properties) | Defaults (= replica 1): file database, peers (forwarded commands), Aircraft Management URLs (B3b + fallback), resilience, security, **RabbitMQ and messaging retry**, liveness/readiness groups, logging |
| `application-instance1/2/3.properties` | Port, instance id, database file `./data/maintenancedb-N` and peers of each replica; demo records |
| `application-demo.properties` / `application-tls.properties` | Demo records on / HTTPS |
| `application-json.properties` (Assignment 3) | Structured JSON logs (Logstash format) on the console and in the file, with `service`, `instanceId`, `traceId`, `spanId` and `sagaId` |
| [`Dockerfile`](../code/maintenance/Dockerfile), [`catalog-info.yaml`](../code/maintenance/catalog-info.yaml), [`loadtest/maintenance-k6.js`](../code/maintenance/loadtest/maintenance-k6.js), [`infra/k8s/maintenance`](../infra/k8s/maintenance) | Image (multi-stage, non-root), Backstage descriptor, load test, Kubernetes manifests |
| `src/test/resources/config/application.properties` | Tests: messaging off, in-memory database |


<a id="sec-7-code-level-observations-3"></a>

#### 7. Code-level observations

- Alerts are computed on demand and not stored (conversation 016: manual trigger), now on local copies only.
- Cross-replica uniqueness of template names is checked on the read model and is best-effort inside the consistency window (AP, [L2 §3.3](#sec-3-3-consistency-model-cap)).
- The Assignment 1 classes `MaintenanceReplicaQueries` (peer aggregation) and the peer-only endpoints `/search` and `/statistics/last-completions` were removed: with read models no replica needs the data of another over HTTP.
- US226 (parts inventory) is a bonus use case of the whole team and is not implemented.

<a id="src-5-scenarios-maintenance-maintenance-scenarios"></a>

*Source: docs/5-scenarios/maintenance/Maintenance-Scenarios.md*


<a id="sec-c4-1-maintenance-service-scenarios"></a>

### C4+1 — Maintenance Service: Scenarios

> The "+1" view: real use cases and end-to-end behaviour across containers and components. Each scenario validates [L2](#src-2-containers-containers), [L3](#src-3-components-maintenance-maintenance-components) and [L4](#src-4-code-maintenance-maintenance-code).


<a id="sec-1-user-stories-4"></a>

#### 1. User stories

The use cases are the WP#4 user stories of the PSOFT assignment (the monolith that this service replaces), served by three replicas. Assignment 2 does not change them: it changes **how** they are served (CQRS, events through RabbitMQ, a database file per replica).

| WP | US | Description | Actor |
|---|---|---|---|
| 0A | — | Preload maintenance templates (bootstrap of initial data) | — |
| 4A | US115 (templates) | Create a maintenance template: name, type (inspection, scheduled maintenance, overhaul, modification), applicable aircraft models and checklist (+ interval, for US222) | Maintenance Technician |
| 4A | US115 (records) | Create a maintenance record for an aircraft: registration, maintenance type (template), description, start date, expected duration and its checklist (defined by the template) | Maintenance Technician |
| 4A | US116 | View all maintenance records of a specific aircraft | Maintenance Technician (also Supervisor) |
| 4A | US117 | View the total number of maintenance hours of the aircraft of the fleet | ATCC |
| 4A | US119 | Mark a maintenance record as completed and add completion notes | Maintenance Technician |
| 4B | US217 | Categorise maintenance records by component (engine, airframe, avionics, interior, exterior) | Maintenance Technician |
| 4B | US218 | Search maintenance records by aircraft, date range or component | Maintenance Technician (also Supervisor) |
| 4B | US219 | View all ongoing maintenance activities across the fleet | Maintenance Supervisor |
| 4B | US220 | Generate reports on maintenance costs per aircraft or per aircraft model | ATCC |
| 4B | US221 | View the average maintenance turnaround time per aircraft type | Maintenance Supervisor |
| 4B | US222 | Receive alerts when aircraft are due for scheduled maintenance based on flight hours or calendar days | ATCC |


<a id="sec-clarifications-psoft-forum"></a>

##### Clarifications (PSOFT forum)

- **Conv. 009:** "aircraft type" (US221) is the aircraft model.
- **Conv. 010:** the *fleet* is the set of all aircraft managed in AISafe.
- **Conv. 016:** the maintenance interval (flight hours and/or calendar days) is an attribute of the template; the due-maintenance check is **triggered manually** by the user.
- **Operational constraint:** "aircraft under maintenance cannot be assigned to flights" — realised through the aircraft status in Aircraft Management (B3b), which Flight Routes already checks (B1a).
- **Group decisions** (Integration-Contracts §7): after maintenance the aircraft returns to `AVAILABLE` (Q1); B3b is called after the local write was flushed and compensated if the local transaction rolls back (Q7). B3b stays a synchronous HTTP command in Assignment 2 (Integration-Contracts §9.6).


<a id="sec-2-acceptance-criteria-4"></a>

#### 2. Acceptance criteria

**Templates:** AC1 name, type, at least one applicable model and one checklist item required (else `400`); AC2 every applicable model exists in Aircraft Management (else `400`); AC3 unique name in every replica that answers (else `400`); AC4 interval values positive; no interval = not periodic; AC5 the standard templates exist in every replica at start-up (WP#0A).

**Records:** AC6 the aircraft exists (else `404`) and the template exists in some replica (else `404`); AC7 the template applies to the aircraft's model (else `400`); AC8 start date not in the future, expected duration > 0, component one of the five values (else `400`); AC9 created `IN_PROGRESS` with the template's checklist, `201` + `Location` + links; AC10 the aircraft becomes `UNDER_MAINTENANCE`; an aircraft in flight cannot (`409`); if Aircraft Management is unavailable nothing is created (`503`).

**Completion and categorisation:** AC11 only `IN_PROGRESS` records can be completed or categorised (else `409`); AC12 notes required, cost ≥ 0, actual duration > 0, completion date between the start date and today (else `400`); AC13 the aircraft returns to `AVAILABLE` only if no other record of it is ongoing in any replica (and every replica answered); otherwise it stays `UNDER_MAINTENANCE` and the response carries `X-Aircraft-Released: false`; AC14 concurrent updates → `409`.

**Queries and reports:** AC15 US116 for an unknown aircraft → `404` (not an empty history); AC16 lists sorted by start date (most recent first) and paginated (`size` 1–100) after merging; AC17 US218 filters combine with AND, `from` ≤ `to`; AC18 US117 counts actual hours of completed records and expected hours of ongoing ones; AC19 US220 only completed records, `groupBy` `AIRCRAFT` or `MODEL` (else `400`); AC20 US221 average = total actual minutes / number of completed records per model, computed after adding the replicas; AC21 US222 lists every aircraft (not `INACTIVE`) × applicable periodic template whose flight-hours or calendar-days limit is reached, without an ongoing record of that template; without flight hours (Flight Routes down) the calendar-day alerts are still returned, flagged partial.

**Distribution (Assignment 2):** AC22 any replica answers every GET from its own read models, with the data of every replica, `404` only if the read model does not have it; no GET calls another replica; AC23 a write on one replica is visible on the others after its event is applied (eventual consistency, normally milliseconds) and immediately on the owner (read-your-writes); AC24 a record is only modified by its owner replica; a command for a record whose owner is down → `503`; AC25 the records of a stopped replica stay readable on the others; AC26 every event is applied once per replica (duplicates ignored by `eventId`, older `version` ignored); AC27 a replica that was down catches up from its durable queue; a new/erased replica catches up through the startup synchronisation; AC28 peer requests without a valid `X-Service-Key` → `401`, `X-Peer-Hops > 1` → `400`; JWT + roles on every endpoint (`401` / `403`), every request audited; AC29 B3b: `503` when no replica of Aircraft Management answers (nothing is saved).

**Assignment 3 (SFO step T3a):** AC30 `VerifyMaintenanceWindow` is answered through the broker, to `reply_to`, with the command's `correlation_id`, `x-saga-id` and `traceparent`; AC31 the window is rejected when a record of the aircraft is in progress (`ONGOING_MAINTENANCE`) or a periodic template becomes due before `windowEnd` by calendar days or flight hours including the flight (`MAINTENANCE_DUE`), and accepted otherwise; AC32 unknown aircraft → `UNKNOWN_AIRCRAFT`, invalid command → `INVALID_COMMAND` (replies, never errors); AC33 the same `commandId` twice is processed once and gets the same reply; AC34 a malformed message ends in `maintenance.saga-commands.dlq` and can be moved back by an ADMIN; AC35 the step uses only local copies (no HTTP); AC36 AUDITOR is read-only, FLIGHT_PLANNER only reads windows and alerts, ADMIN everything.


<a id="sec-3-system-sequence-diagram-4"></a>

#### 3. System sequence diagram

"System" = any of the three replicas.

![Maintenance-SSD](5-scenarios/maintenance/svg/Maintenance-SSD.svg)


<a id="sec-4-scenarios-sequence-diagrams-4"></a>

#### 4. Scenarios (sequence diagrams)


<a id="sec-4-1-cqrs-and-messaging-scenarios"></a>

##### 4.1 CQRS and messaging scenarios

**S1 — Write → event → projection on every replica (and the Aircraft Management event caused by B3b)**

![Maintenance-SD-WriteEventProjection](5-scenarios/maintenance/svg/Maintenance-SD-WriteEventProjection.svg)

**S2 — Query side: any replica answers alone, even with the owner of the data down (US116, US218, US219, GET by id)**

![Maintenance-SD-ReadModelQuery](5-scenarios/maintenance/svg/Maintenance-SD-ReadModelQuery.svg)

**S3 — Complete a record owned by another replica: command forwarded to the owner, event, aircraft released (US119; same forwarding for US217)**

![Maintenance-SD-CompleteRecord](5-scenarios/maintenance/svg/Maintenance-SD-CompleteRecord.svg)

**S4 — Startup synchronisation of the read models**

![Maintenance-SD-StartupSync](5-scenarios/maintenance/svg/Maintenance-SD-StartupSync.svg)


<a id="sec-4-2-use-case-scenarios-3"></a>

##### 4.2 Use-case scenarios

**S5 — Create a maintenance record (US115): command side, B3b with compensation, event after the commit**

![Maintenance-SD-CreateRecord](5-scenarios/maintenance/svg/Maintenance-SD-CreateRecord.svg)

**S6 — Maintenance alerts (US222) from local copies of the fleet and of the scheduled flights**

![Maintenance-SD-Alerts](5-scenarios/maintenance/svg/Maintenance-SD-Alerts.svg)


<a id="sec-4-3-assignment-3-scenarios"></a>

##### 4.3 Assignment 3 scenarios

**S7 — SFO saga, step T3a: `VerifyMaintenanceWindow` over RabbitMQ, idempotent, with the reply to `reply_to`**

![Maintenance-SD-SagaT3a](5-scenarios/maintenance/svg/Maintenance-SD-SagaT3a.svg)

**S8 — GAUM (design): an unscheduled record grounds the aircraft, cancels its future flights and releases their slots (choreography)**

![Maintenance-SD-GAUM-Choreography](5-scenarios/maintenance/svg/Maintenance-SD-GAUM-Choreography.svg)

Design, events and comparison with SFO: [Maintenance-Assignment3 §2–§3](#src-3-components-maintenance-maintenance-assignment3).


<a id="sec-5-tests-4"></a>

#### 5. Tests

From `code/`: `./mvnw -pl maintenance -am test` (75 tests, no broker needed).

| Test class | Type | What is verified |
|---|---|---|
| `MaintenanceTemplateTest`, `MaintenanceRecordTest`, `MaintenanceDuePolicyTest` | Unit (domain) | invariants of the aggregates and of the due-maintenance policy |
| `CreateMaintenanceRecordServiceTest`, `CompleteMaintenanceRecordServiceTest`, `AircraftAvailabilityServiceTest` | Unit (command side, mocks) | order lookup → save/flush → B3b → event; no event when B3b fails; forwarding to the owner (no event on the forwarding replica); release only without other ongoing records in the read model |
| `MaintenanceProjectionsTest` | Unit (projections) | event from the broker (JSON) projected with its owner; the same event twice applied once; older version ignored; unknown types ignored |
| `MaintenanceStatisticsServiceTest`, `MaintenanceAlertServiceTest` | Unit (query side) | statistics from the read model (average = total / count), alerts from the local copies, partial only when an external copy is missing |
| `RecordOwnershipTest` | Unit | a forwarded command that no peer executed: `503` if the read model knows the record (its owner is down), `404` otherwise |
| `FleetDirectoryTest` | Unit | local copy first; HTTP fallback remembered; fleet seeded once; hours from flight events, else from Aircraft Management |
| `MaintenanceWindowServiceTest` (Assignment 3) | Unit (query side) | window free; ongoing record; due by calendar days before `windowEnd`; the flight itself counts for the flight hours; template already in progress not reported; saga path uses only local copies; invalid window |
| `AircraftClientResilienceTest` (Assignment 3) | Unit (Resilience4j) | unavailability is retried 3 times and then opens the circuit (`503`, no call); `404` is neither retried nor counted as a failure |
| `MaintenanceWindowReplyPactTest` (Assignment 3, variant D0) | Contract (Pact, message) | the replies built and serialised by the real handler match the orchestrator's pact (verified and rejected) |
| `MaintenanceWindowCommandHandlerTest` (Assignment 3) | Unit (saga participant) | new command → verified, logged, `SUCCESS`; duplicate → stored reply, `deliveries = 2`, verified once; unknown aircraft / invalid window → `FAILURE` reply; command without id or of another type rejected; trace id from `traceparent` |
| **`MaintenanceReplicaCollaborationTest`** | **Distributed** — two (then three) real replicas, an in-process event bus that serialises every event to JSON as the broker does, and a stub of Aircraft Management | scenarios below |

`MaintenanceReplicaCollaborationTest`:

1. A template created on B reaches A's read model (`MaintenanceTemplateCreated` from `it-maintenance-B`); duplicate name and unknown model → `400`.
2. Records are written by the replica that receives them (`ownerInstance`); the aircraft goes `UNDER_MAINTENANCE`; `409` (in flight), `404`, `400`.
3. An `AircraftStatusChanged` event updates `KNOWN_AIRCRAFT`: later lookups do not call Aircraft Management.
4. Every replica answers GET by id, US116, US218, US219 from its read model (same lists, no `X-Partial-Response`).
5. Commands on A for a record of B are executed by B and their events reach A; `409` from the owner propagated; `400`.
6. The aircraft is released only when its last ongoing record is completed.
7. US117, US220, US221 on any replica.
8. US222 with the fleet seeded once and flight minutes from a `ScheduledFlightCreated` event (flight-hours alert).
9. Peer headers without/wrong service key → `401`; hops 2 → `400`; no token → `401`; wrong role → `403`.
10. A new replica C starts empty and catches up when A and B republish their state (startup synchronisation).
11. Replica B stopped: its records are still readable on A (`200`); a command on one of them → `503`; new records on A still work.
12. (Assignment 3) T3a on A: window free for a young aircraft, `MAINTENANCE_DUE` 111 days later, `403` for a technician, `400` for an inverted window; with a record in progress the handler answers `ONGOING_MAINTENANCE`; the same command again → `duplicate`, identical reply, `deliveries = 2` (`GET /api/v3/saga-commands/{id}` as AUDITOR); unknown aircraft → `UNKNOWN_AIRCRAFT`, empty window → `INVALID_COMMAND`, both stored.

**Postman:** [postman/Maintenance.postman_collection.json](5-scenarios/maintenance/postman/Maintenance.postman_collection.json) + environment (74 requests), against the running system (RabbitMQ, Aircraft Management, Flight Routes, three Maintenance replicas): 0 setup; 1 CQRS templates; 2 records and the asynchronous integration with Aircraft Management; 3 queries from read models; 4 commands executed by the owner; 5 statistics, reports and alerts; 6 security; 7 replica failure (stop `maintenance-2` first); 8 catch-up after restart (start it again); **9 Assignment 3**: tokens of the new roles, readiness with database and broker, a new aircraft registered in Aircraft Management, T3a as a query, the command published twice through the RabbitMQ management API (two identical replies, one log entry with two deliveries), a rejected window, a malformed command in the DLQ and the reprocess procedure, role checks. Folder 9 needs `rabbitUrl`, `rabbitUser` and `rabbitPassword` in the environment (the password of `infra/.env`, never committed). Requests that read another replica right after a write wait 1.5 s (eventual consistency). The databases are files, so the collection can be run again: template names carry a run id.


<a id="sec-6-demo-4"></a>

#### 6. Demo

From `code/` (Windows: the `.ps1` scripts):

1. Docker Desktop running; `infra/.env` with the RabbitMQ user and password (template `infra/.env.example`).
2. `./scripts/start-all.sh 3 demo` (`.\scripts\start-all.ps1 -Profiles demo`) — starts RabbitMQ if needed and the 12 replicas.
3. RabbitMQ UI `http://localhost:15672`: exchange `aisafe.maintenance.events`; queues `maintenance-N.maintenance`, `maintenance-N.aircraftmanagement`, `maintenance-N.flightroutes` and their `.dlq`.
4. Tokens: `POST http://localhost:8082/auth/dev-token` with `{"username":"tech1","roles":["MAINTENANCE_TECHNICIAN"]}` (also `MAINTENANCE_SUPERVISOR`, `ATCC`).
5. Run the Postman collection, or by hand:
   - `POST :8182/api/maintenance-records` (CS-TUA) → log of replica 2: `Applied MaintenanceRecordCreated ... owner maintenance-2`; logs of replicas 1 and 3: the same line, a few ms later. `GET :8082/api/maintenance-records/{id}` → `200` with `ownerInstance: maintenance-2`, no peer call.
   - `GET :8081/api/aircrafts/CS-TUA` → `UNDER_MAINTENANCE`.
   - `PATCH :8282/api/maintenance-records/{id}/complete` → executed by replica 2 (`forwarding PATCH ... to the owner replica`), CS-TUA back to `AVAILABLE`.
   - Stop replica 2 → `GET :8082/api/maintenance-records/{id}` still `200`; `PATCH .../component` → `503`. Create a record on replica 1, start replica 2 again → it applies the waiting events from `maintenance-2.maintenance` and shows that record.
   - HTTPS: add the `tls` profile (`demo,tls`) and use `https://`.
   - **Assignment 3:** Postman folder 9 (it plays the SFO orchestrator). In the RabbitMQ UI: exchange `aisafe.saga.commands`, queue `maintenance.saga-commands` with feature `SAC` (single active consumer: one replica *active*, the others waiting), its `.dlq`. In the log of the active replica: `Saga sfo-demo-… step T3a: VerifyMaintenanceWindow for … -> MaintenanceWindowVerified sent to saga-demo.replies`, then the same line with `(duplicate: stored reply)`. Stop that replica and publish again: another one becomes active and answers.
   - JSON logs: add the `json` profile (`demo,json`): every line is a JSON object with `traceId`, `spanId`, `sagaId`, `correlationId`, `service`, `instanceId`.
   - Kubernetes: `docker build -f maintenance/Dockerfile -t aisafe/maintenance:dev .` (from `code/`), create the secret (template `infra/k8s/maintenance/secret.template.yaml`), `kubectl apply -k infra/k8s/maintenance` (RabbitMQ and Aircraft Management deployed by the group).

H2 console: `http://localhost:8082/h2-console` (JDBC URL `jdbc:h2:file:./data/maintenancedb-1`, the replica must be running): tables `MAINTENANCE_RECORD` (write model, owned rows), `REPLICATED_MAINTENANCE_RECORD` (read model, all rows), `KNOWN_AIRCRAFT`, `PROCESSED_EVENT`. To start from scratch, stop everything and delete `code/data/maintenancedb-*`.


<a id="sec-7-observations-5"></a>

#### 7. Observations

- Cross-replica uniqueness of template names is checked on the read model: two replicas can accept the same name inside the consistency window (AP, [L2 §3.3](#sec-3-3-consistency-model-cap)).
- US119 decides the release on the read model of the replica that received the request; a record of the same aircraft started on another replica a few milliseconds earlier may not be visible yet. Accepted risk; the alternative is to let Aircraft Management keep the count of open maintenance records per aircraft.
- No transactional outbox (group-wide limitation, [L2 §3.6](#sec-3-6-known-limitations-of-messaging)): with the broker down at commit time the change is saved on the owner and its event is lost for the others until the next change of that record or the next startup synchronisation.
- Flight Routes has no replay: flights scheduled before the queue `maintenance-N.flightroutes` existed are not in `KNOWN_SCHEDULED_FLIGHT`. While no flight event was received, US222 asks Aircraft Management for the hours (it has them all).
- US222 alerts are computed on demand (manual trigger) and not stored; "flight hours at completion" are entered by the technician.

<div style="page-break-before: always;"></div>

<a id="sec-appendix-a-postman-collections"></a>

# Appendix A — Postman collections

<a id="sec-aisafe-aircraft-management-sidis"></a>

## AISafe - Aircraft Management (SIDIS)

*Source: [docs/5-scenarios/aircraftmanagement/postman/AircraftManagement.postman_collection.json](5-scenarios/aircraftmanagement/postman/AircraftManagement.postman_collection.json)*

| Folder | Request | Method | URL |
|---|---|---|---|
| 0 - Setup (tokens, unique data, health) | 0.1 Token ATCC | POST | `{{base1}}/auth/dev-token` |
| 0 - Setup (tokens, unique data, health) | 0.2 Token BACKOFFICE_OPERATOR | POST | `{{base1}}/auth/dev-token` |
| 0 - Setup (tokens, unique data, health) | 0.3 Token MAINTENANCE_TECHNICIAN | POST | `{{base1}}/auth/dev-token` |
| 0 - Setup (tokens, unique data, health) | 0.4 Liveness and readiness of the 3 replicas (readiness includes RabbitMQ) | GET | `{{base1}}/actuator/health/readiness` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US101 Criar modelo (BACKOFFICE) -> 201 | POST | `{{base1}}/api/aircraft-models` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US101 Modelo duplicado -> 409 | POST | `{{base1}}/api/aircraft-models` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US101 Dados inválidos (maximumRange negativo) -> 400 | POST | `{{base1}}/api/aircraft-models` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US101 Role errada (ATCC) -> 403 | POST | `{{base1}}/api/aircraft-models` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US101 Sem token -> 401 | POST | `{{base1}}/api/aircraft-models` |
| 1 - Aircraft models (US101, US201, ponte B1b) | B1b Obter modelo A320 (ATCC) -> 200 | GET | `{{base1}}/api/aircraft-models/A320` |
| 1 - Aircraft models (US101, US201, ponte B1b) | B1b Modelo inexistente -> 404 | GET | `{{base1}}/api/aircraft-models/NaoExiste` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US201 Atualizar maximumRange (BACKOFFICE) -> 200 | PATCH | `{{base1}}/api/aircraft-models/{{newModel}}` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US201 Body vazio -> 400 | PATCH | `{{base1}}/api/aircraft-models/{{newModel}}` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US201 Valor negativo -> 400 | PATCH | `{{base1}}/api/aircraft-models/{{newModel}}` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US201 Role errada (ATCC) -> 403 | PATCH | `{{base1}}/api/aircraft-models/{{newModel}}` |
| 1 - Aircraft models (US101, US201, ponte B1b) | US201 Modelo inexistente -> 404 | PATCH | `{{base1}}/api/aircraft-models/NaoExiste` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US102 Registar aeronave (ATCC) -> 201 | POST | `{{base1}}/api/aircrafts` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US102 Matrícula duplicada -> 409 | POST | `{{base1}}/api/aircrafts` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US102 Matrícula inválida (minúsculas) -> 400 | POST | `{{base1}}/api/aircrafts` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US102 Modelo inexistente -> 400 | POST | `{{base1}}/api/aircrafts` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US102 Data de fabrico no futuro -> 400 | POST | `{{base1}}/api/aircrafts` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US102 Role errada (BACKOFFICE) -> 403 | POST | `{{base1}}/api/aircrafts` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US103 / B1a Consultar aeronave (ATCC) -> 200 | GET | `{{base1}}/api/aircrafts/{{newReg}}` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US103 Consultar aeronave (BACKOFFICE) -> 200 | GET | `{{base1}}/api/aircrafts/{{newReg}}` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US103 Aeronave inexistente -> 404 | GET | `{{base1}}/api/aircrafts/CS-XXX` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US103 Sem token -> 401 | GET | `{{base1}}/api/aircrafts/{{newReg}}` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US104 Pesquisar por modelo -> 200 | GET | `{{base1}}/api/aircrafts?modelName={{newModel}}` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US104 Pesquisar por estado AVAILABLE -> 200 | GET | `{{base1}}/api/aircrafts?status=AVAILABLE&size=100` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US104 Pesquisar por ano de fabrico -> 200 | GET | `{{base1}}/api/aircrafts?manufacturingYear=2021&modelName={{newModel}}` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US104 Paginação (size=1) -> 200 | GET | `{{base1}}/api/aircrafts?size=1&page=0` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US104 Estado inválido -> 400 | GET | `{{base1}}/api/aircrafts?status=BANANA` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US104 size acima do máximo -> 400 | GET | `{{base1}}/api/aircrafts?size=500` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 Passar a UNDER_MAINTENANCE (ATCC) -> 200 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | B3b Voltar a AVAILABLE (MAINTENANCE_TECHNICIAN) -> 200 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 Estado inválido -> 400 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 Role errada (BACKOFFICE) -> 403 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 Aeronave inexistente -> 404 | PATCH | `{{base1}}/api/aircrafts/CS-XXX/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 Passar a IN_FLIGHT -> 200 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 IN_FLIGHT -> UNDER_MAINTENANCE (transição inválida) -> 409 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 2 - Aircraft (US102 a US105, pontes B1a/B3a/B3b) | US105 IN_FLIGHT -> AVAILABLE -> 200 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.1 Create an aircraft on REPLICA 2 -> 201 (replica 2 owns it; publishes AircraftRegistered) | POST | `{{base2}}/api/aircrafts` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.2 Replica 2 reads its own write immediately (read-your-writes on the owner) | GET | `{{base2}}/api/aircrafts/{{p2pReg}}` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.3 Poll replica 1 until the aircraft appears (AircraftRegistered) | GET | `{{base1}}/api/aircrafts/{{p2pReg}}` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.4 Poll replica 3 until the aircraft appears (AircraftRegistered) | GET | `{{base3}}/api/aircrafts/{{p2pReg}}` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.5 Model A330 (owned by replica 2) read on replica 1 -> 200 (read model, no peer call) | GET | `{{base1}}/api/aircraft-models/A330` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.6 Aircraft on replica 1 with the model of replica 2 -> 201 (model checked on the read model) | POST | `{{base1}}/api/aircrafts` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.7 Duplicate registration on replica 3 -> 409 (uniqueness checked on the read model) | POST | `{{base3}}/api/aircrafts` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.8 PATCH on replica 1 forwarded to the owner (replica 2) -> 200 (AircraftStatusChanged) | PATCH | `{{base1}}/api/aircrafts/{{p2pReg}}/status` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.9 Poll replica 3 until the status is UNDER_MAINTENANCE (AircraftStatusChanged) | GET | `{{base3}}/api/aircrafts/{{p2pReg}}` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.10 Model update on replica 3 forwarded to its owner (replica 1, folder 1) -> 200 (AircraftModelUpdated) | PATCH | `{{base3}}/api/aircraft-models/{{newModel}}` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.11 Poll replica 2 until the new range is visible (AircraftModelUpdated) | GET | `{{base2}}/api/aircraft-models/{{newModel}}` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.12 Fleet listed on replica 1 contains the demo aircraft of the 3 replicas -> 200 | GET | `{{base1}}/api/aircrafts?size=100` |
| 3 - Assignment 2: CQRS read models and owner replicas (3 replicas + RabbitMQ) | 3.13 Search by model A330 on replica 3 -> 200 | GET | `{{base3}}/api/aircrafts?modelName=A330&size=100` |
| 4 - Disponibilidade (US205) | US205 Disponibilidade de uma aeronave -> 200 | GET | `{{base1}}/api/aircrafts/{{newReg}}/availability` |
| 4 - Disponibilidade (US205) | US205 Disponibilidade de aeronave de outra réplica -> 200 | GET | `{{base1}}/api/aircrafts/{{p2pReg}}/availability` |
| 4 - Disponibilidade (US205) | US205 Disponibilidade da frota -> 200 | GET | `{{base1}}/api/aircrafts/availability` |
| 4 - Disponibilidade (US205) | US205 Aeronave inexistente -> 404 | GET | `{{base1}}/api/aircrafts/CS-XXX/availability` |
| 4 - Disponibilidade (US205) | US205 Role errada (BACKOFFICE) -> 403 | GET | `{{base1}}/api/aircrafts/availability` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US206 Horas operacionais da frota -> 200 | GET | `{{base1}}/api/aircrafts/operational-hours?size=100` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US206 Role errada (BACKOFFICE) -> 403 | GET | `{{base1}}/api/aircrafts/operational-hours` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US203 Rotas compatíveis com CS-TUA -> 200 | GET | `{{base1}}/api/aircrafts/CS-TUA/compatible-routes` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US203 Aeronave inexistente -> 404 | GET | `{{base1}}/api/aircrafts/CS-XXX/compatible-routes` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US203 Role errada (BACKOFFICE) -> 403 | GET | `{{base1}}/api/aircrafts/CS-TUA/compatible-routes` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US204 Top 5 modelos mais utilizados (BACKOFFICE) -> 200 | GET | `{{base1}}/api/aircraft-models/top-utilized` |
| 5 - Flight Routes data from events (US203, US204, US206): no HTTP call to Flight Routes | US204 limit=0 -> 400 | GET | `{{base1}}/api/aircraft-models/top-utilized?limit=0` |
| 6 - Status change converges on every replica (read model REPLICATED_AIRCRAFT) | 6.1 Aircraft of replica 2 on replica 1 -> 200, UNDER_MAINTENANCE (read model) | GET | `{{base1}}/api/aircrafts/{{p2pReg}}` |
| 6 - Status change converges on every replica (read model REPLICATED_AIRCRAFT) | 6.2 Owner (replica 2) sets it back to AVAILABLE -> 200 | PATCH | `{{base2}}/api/aircrafts/{{p2pReg}}/status` |
| 6 - Status change converges on every replica (read model REPLICATED_AIRCRAFT) | 6.3 Poll replica 3 until the aircraft is AVAILABLE (eventual consistency of the read model) | GET | `{{base3}}/api/aircrafts/{{p2pReg}}` |
| 6 - Status change converges on every replica (read model REPLICATED_AIRCRAFT) | 6.4 Without token -> 401 | GET | `{{base1}}/api/aircrafts` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.0 Setup: random identifiers + Flight Routes health | GET | `{{fr1}}/actuator/health` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.1 Setup: origin airport (Airports) -> 201 | POST | `{{ap1}}/api/airports` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.2 Setup: destination airport (Airports) -> 201 | POST | `{{ap1}}/api/airports` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.3 Register an A320 on replica 2 -> 201 | POST | `{{base2}}/api/aircrafts` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.4 Flight Routes: create a route (minRange 400 km, minCapacity 120) -> 201 (RouteCreated) | POST | `{{fr1}}/api/routes` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.5 Poll replica 1 until the route is compatible with the aircraft (US203, RouteCreated consumed) | GET | `{{base1}}/api/aircrafts/{{xsReg}}/compatible-routes` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.6 Flight Routes: schedule a flight with the aircraft -> 201 (ScheduledFlightCreated) | POST | `{{fr2}}/api/scheduled-flights` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.7 Poll replica 3 until the operational hours count the flight (US206, ScheduledFlightCreated consumed) | GET | `{{base3}}/api/aircrafts/operational-hours?size=100` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.8 US204 top models on replica 1 -> 200 (A320 is ranked) | GET | `{{base1}}/api/aircraft-models/top-utilized?limit=20` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.9 Maintenance sets the aircraft UNDER_MAINTENANCE (B3b, on replica 1 -> owner 2) -> 200 | PATCH | `{{base1}}/api/aircrafts/{{xsReg}}/status` |
| 7 - Assignment 2: asynchronous integration with Flight Routes (needs Flight Routes fr1/fr2 and Airports ap1) | 7.10 Flight Routes refuses a new flight for that aircraft -> 409 (it reads the status from Aircraft Management) | POST | `{{fr1}}/api/scheduled-flights` |
| 8 - Replica failure (MANUAL: stop replica 3 and run only this folder) | 8.1 Replica 3 down: its aircraft CS-TUE is still readable on replica 1 -> 200 (read model) | GET | `{{base1}}/api/aircrafts/CS-TUE` |
| 8 - Replica failure (MANUAL: stop replica 3 and run only this folder) | 8.2 Replica 3 down: the fleet is complete and never partial | GET | `{{base1}}/api/aircrafts?size=100` |
| 8 - Replica failure (MANUAL: stop replica 3 and run only this folder) | 8.3 Replica 3 down: write of CS-TUE (owned by replica 3) -> 503 | PATCH | `{{base1}}/api/aircrafts/CS-TUE/status` |
| 8 - Replica failure (MANUAL: stop replica 3 and run only this folder) | 8.4 Replica 3 down: write of an aircraft owned by replica 1 still works -> 200 | PATCH | `{{base1}}/api/aircrafts/{{newReg}}/status` |

<a id="sec-aisafe-airports-assignment-2-cqrs-amqp"></a>

## AISafe - Airports (Assignment 2: CQRS + AMQP)

*Source: [docs/5-scenarios/airports/postman/Airports.postman_collection.json](5-scenarios/airports/postman/Airports.postman_collection.json)*

| Folder | Request | Method | URL |
|---|---|---|---|
| 0. Setup — health e tokens | Health ap1 (inclui RabbitMQ) | GET | `{{ap1}}/actuator/health` |
| 0. Setup — health e tokens | Health ap2 (inclui RabbitMQ) | GET | `{{ap2}}/actuator/health` |
| 0. Setup — health e tokens | Readiness ap1 (pronta para tráfego, inclui o broker) | GET | `{{ap1}}/actuator/health/readiness` |
| 0. Setup — health e tokens | Readiness ap2 (pronta para tráfego, inclui o broker) | GET | `{{ap2}}/actuator/health/readiness` |
| 0. Setup — health e tokens | Token ATCC (dev only) | POST | `{{ap1}}/auth/dev-token` |
| 0. Setup — health e tokens | Token Backoffice Operator (dev only) | POST | `{{ap1}}/auth/dev-token` |
| 1. CQRS — consultas no read model local (sem forwarding) | US107 — OPO pedido à réplica 2 (dona: réplica 1) | GET | `{{ap2}}/api/airports/OPO` |
| 1. CQRS — consultas no read model local (sem forwarding) | US107 — MAD pedido à réplica 1 (dona: réplica 2) | GET | `{{ap1}}/api/airports/MAD` |
| 1. CQRS — consultas no read model local (sem forwarding) | US107 — opo em minúsculas → OPO | GET | `{{ap2}}/api/airports/opo` |
| 1. CQRS — consultas no read model local (sem forwarding) | US107 — aeroporto desconhecido → 404 | GET | `{{ap1}}/api/airports/XXX` |
| 1. CQRS — consultas no read model local (sem forwarding) | US107 — IATA inválido → 400 | GET | `{{ap1}}/api/airports/X1` |
| 1. CQRS — consultas no read model local (sem forwarding) | US108 — todos os aeroportos na réplica 1 | GET | `{{ap1}}/api/airports` |
| 1. CQRS — consultas no read model local (sem forwarding) | US108 — todos os aeroportos na réplica 2 (mesma resposta) | GET | `{{ap2}}/api/airports` |
| 1. CQRS — consultas no read model local (sem forwarding) | US108 — pesquisa por país (portugal) | GET | `{{ap2}}/api/airports?country=portugal` |
| 1. CQRS — consultas no read model local (sem forwarding) | US108 — pesquisa por nome (madrid) | GET | `{{ap1}}/api/airports?name=madrid` |
| 1. CQRS — consultas no read model local (sem forwarding) | US211 — agrupados por país | GET | `{{ap1}}/api/airports/grouped?by=country` |
| 2. Comandos → evento → read models de todas as réplicas | US106 — registar um aeroporto novo na réplica 1 (AirportCreated) | POST | `{{ap1}}/api/airports` |
| 2. Comandos → evento → read models de todas as réplicas | US106 — visível de imediato na réplica 1 (read-your-writes) | GET | `{{ap1}}/api/airports/{{newIata}}` |
| 2. Comandos → evento → read models de todas as réplicas | US106 — visível na réplica 2 depois do evento (consistência eventual) | GET | `{{ap2}}/api/airports/{{newIata}}` |
| 2. Comandos → evento → read models de todas as réplicas | US106 — MAD duplicado na réplica 1 (MAD é da réplica 2) → 409 | POST | `{{ap1}}/api/airports` |
| 2. Comandos → evento → read models de todas as réplicas | US106 — dados inválidos (sem pistas) → 400 | POST | `{{ap1}}/api/airports` |
| 2. Comandos → evento → read models de todas as réplicas | US109 — estado de MAD alterado pela réplica 1 (dona: réplica 2) → AirportStatusChanged | PATCH | `{{ap1}}/api/airports/MAD/status` |
| 2. Comandos → evento → read models de todas as réplicas | US109 — alteração visível no read model da réplica 1 | GET | `{{ap1}}/api/airports/MAD` |
| 2. Comandos → evento → read models de todas as réplicas | US109 — MAD volta a OPERATIONAL (na dona) | PATCH | `{{ap2}}/api/airports/MAD/status` |
| 2. Comandos → evento → read models de todas as réplicas | US109 — estado desconhecido → 400 | PATCH | `{{ap1}}/api/airports/MAD/status` |
| 2. Comandos → evento → read models de todas as réplicas | US106a — certificar um modelo em CDG pela réplica 1 (dona: réplica 2) → AirportUpdated | POST | `{{ap1}}/api/airports/CDG/certifications` |
| 2. Comandos → evento → read models de todas as réplicas | US106a — o mesmo modelo outra vez → 409 (vindo da dona) | POST | `{{ap1}}/api/airports/CDG/certifications` |
| 2. Comandos → evento → read models de todas as réplicas | US208 — atualizar detalhes de CDG na réplica 2 (dona) → AirportUpdated | PATCH | `{{ap2}}/api/airports/CDG` |
| 2. Comandos → evento → read models de todas as réplicas | US208 — detalhes visíveis no read model da réplica 1 | GET | `{{ap1}}/api/airports/CDG` |
| 3. US210 — rotas por aeroporto a partir dos eventos do Flight Routes | US210 — aeroportos com mais rotas (réplica 1) | GET | `{{ap1}}/api/airports/statistics/busiest?limit=5` |
| 3. US210 — rotas por aeroporto a partir dos eventos do Flight Routes | US210 — mesmo ranking na réplica 2 | GET | `{{ap2}}/api/airports/statistics/busiest?limit=5` |
| 3. US210 — rotas por aeroporto a partir dos eventos do Flight Routes | US210 — limite inválido → 400 | GET | `{{ap1}}/api/airports/statistics/busiest?limit=0` |
| 4. RabbitMQ — evidência da comunicação AMQP | Exchange aisafe.airports.events (topic, durável) | GET | `{{rabbitApi}}/exchanges/%2F/aisafe.airports.events` |
| 4. RabbitMQ — evidência da comunicação AMQP | Fila airports-1.airports (durável, com consumidor e DLX) | GET | `{{rabbitApi}}/queues/%2F/airports-1.airports` |
| 4. RabbitMQ — evidência da comunicação AMQP | Fila airports-2.airports (uma fila por instância) | GET | `{{rabbitApi}}/queues/%2F/airports-2.airports` |
| 4. RabbitMQ — evidência da comunicação AMQP | DLQ airports-1.airports.dlq existe | GET | `{{rabbitApi}}/queues/%2F/airports-1.airports.dlq` |
| 4. RabbitMQ — evidência da comunicação AMQP | Bindings da fila airports-1.airports | GET | `{{rabbitApi}}/queues/%2F/airports-1.airports/bindings` |
| 4. RabbitMQ — evidência da comunicação AMQP | Bindings da fila airports-1.flightroutes (eventos de rotas do Flight Routes) | GET | `{{rabbitApi}}/queues/%2F/airports-1.flightroutes/bindings` |
| 5. Segurança | Sem token → 401 | GET | `{{ap1}}/api/airports` |
| 5. Segurança | ATCC não regista aeroportos (US106) → 403 | POST | `{{ap1}}/api/airports` |
| 5. Segurança | Backoffice Operator não pesquisa (US108) → 403 | GET | `{{ap1}}/api/airports` |
| 5. Segurança | ATCC não vê estatísticas (US210) → 403 | GET | `{{ap1}}/api/airports/statistics/busiest` |
| 5. Segurança | Pedido entre réplicas sem service key → 401 | PATCH | `{{ap2}}/api/airports/MAD/status` |
| 5. Segurança | Pedido entre réplicas com service key errada → 401 | PATCH | `{{ap2}}/api/airports/MAD/status` |
| 5. Segurança | X-Peer-Hops acima do máximo → 400 | GET | `{{ap2}}/api/airports` |
| 6. Falha de uma réplica (PARAR a réplica 2 antes) | Leitura completa sem a réplica 2 (sem resposta parcial) | GET | `{{ap1}}/api/airports` |
| 6. Falha de uma réplica (PARAR a réplica 2 antes) | MAD (dona em baixo) continua legível | GET | `{{ap1}}/api/airports/MAD` |
| 6. Falha de uma réplica (PARAR a réplica 2 antes) | Comando sobre MAD (dona em baixo) → 503 | PATCH | `{{ap1}}/api/airports/MAD/status` |
| 6. Falha de uma réplica (PARAR a réplica 2 antes) | Health da réplica 1 mostra o peer em baixo | GET | `{{ap1}}/actuator/health` |

<a id="sec-aisafe-flight-routes-distributed"></a>

## AISafe - Flight Routes (distributed)

*Source: [docs/5-scenarios/flightroutes/postman/FlightRoutes.postman_collection.json](5-scenarios/flightroutes/postman/FlightRoutes.postman_collection.json)*

| Folder | Request | Method | URL |
|---|---|---|---|
| 0. Setup — health and tokens | Health fr1 | GET | `{{fr1}}/actuator/health` |
| 0. Setup — health and tokens | Health fr2 | GET | `{{fr2}}/actuator/health` |
| 0. Setup — health and tokens | Health fr3 | GET | `{{fr3}}/actuator/health` |
| 0. Setup — health and tokens | Liveness and readiness of the 3 replicas (readiness includes RabbitMQ) | GET | `{{fr1}}/actuator/health/liveness` |
| 0. Setup — health and tokens | Token ATCC (dev only) | POST | `{{fr1}}/auth/dev-token` |
| 0. Setup — health and tokens | Token Backoffice Operator (dev only) | POST | `{{fr1}}/auth/dev-token` |
| 1. Local access (read model) | Replica 3: local routes with origin CDG | GET | `{{fr3}}/api/routes/search?origin=CDG` |
| 2. GET by id from the read model (no forwarding) | Replica 1: route stored in replica 3 | GET | `{{fr1}}/api/routes/{{cdgLhrId}}` |
| 2. GET by id from the read model (no forwarding) | Replica 2: history of the route stored in replica 3 | GET | `{{fr2}}/api/routes/{{cdgLhrId}}/history` |
| 2. GET by id from the read model (no forwarding) | Unknown id → 404 | GET | `{{fr1}}/api/routes/does-not-exist` |
| 3. Every replica sees the data of all replicas (read model) | All routes from fr1 | GET | `{{fr1}}/api/routes/search` |
| 3. Every replica sees the data of all replicas (read model) | All routes from fr2 | GET | `{{fr2}}/api/routes/search` |
| 3. Every replica sees the data of all replicas (read model) | All routes from fr3 | GET | `{{fr3}}/api/routes/search` |
| 3. Every replica sees the data of all replicas (read model) | US214 active routes by popularity (flights from all replicas) | GET | `{{fr2}}/api/routes/active?sortBy=popularity` |
| 3. Every replica sees the data of all replicas (read model) | US206 operational hours (flights of the 3 replicas, from the read model; service call with X-Service-Key) | GET | `{{fr3}}/api/scheduled-flights/operational-hours` |
| 3. Every replica sees the data of all replicas (read model) | US215 total network distance | GET | `{{fr1}}/api/routes/network/total-distance` |
| 3. Every replica sees the data of all replicas (read model) | US213 flights of CS-TUA (3 flights owned by 3 different replicas) | GET | `{{fr1}}/api/scheduled-flights/search?aircraft=CS-TUA` |
| 3. Every replica sees the data of all replicas (read model) | US210 routes per airport (Backoffice; service call with X-Service-Key) | GET | `{{fr2}}/api/routes/statistics/count-by-airport` |
| 4. Command forwarded to the owner replica | Replica 2: get the id of MAD-CDG | GET | `{{fr2}}/api/routes/search?origin=MAD&dest=CDG` |
| 4. Command forwarded to the owner replica | Replica 1: PATCH of the route stored in replica 2 | PATCH | `{{fr1}}/api/routes/{{madCdgId}}` |
| 4. Command forwarded to the owner replica | Replica 2 (owner) sees the change | GET | `{{fr2}}/api/routes/{{madCdgId}}` |
| 4. Command forwarded to the owner replica | Owner's business error propagated (already ACTIVE → 409) | PATCH | `{{fr3}}/api/routes/{{madCdgId}}` |
| 5. Security | No token → 401 | GET | `{{fr1}}/api/routes/search` |
| 5. Security | Wrong role → 403 | GET | `{{fr1}}/api/routes/search` |
| 5. Security | "Peer" request without X-Service-Key → 401 | GET | `{{fr1}}/api/routes/search` |
| 5. Security | X-Peer-Hops above the maximum → 400 | GET | `{{fr1}}/api/routes/search` |
| 5. Security | Valid peer request → answered from the read model, like any request | GET | `{{fr1}}/api/routes/search` |
| 5. Security | Service-only endpoint without X-Service-Key → 401 (US210 route counts) | GET | `{{fr2}}/api/routes/statistics/count-by-airport` |
| 5. Security | Service-only endpoint without X-Service-Key → 401 (US206 operational hours) | GET | `{{fr3}}/api/scheduled-flights/operational-hours` |
| 6. Replica failure (STOP replica 2 first) | Replica 1 keeps answering every route from its read model | GET | `{{fr1}}/api/routes/search` |
| 6. Replica failure (STOP replica 2 first) | Local data still reachable (replica 3) | GET | `{{fr1}}/api/routes/{{cdgLhrId}}` |
| 6. Replica failure (STOP replica 2 first) | Route owned by replica 2 is still readable → 200 (read model) | GET | `{{fr1}}/api/routes/{{madCdgId}}` |
| 6. Replica failure (STOP replica 2 first) | Write of a route owned by replica 2 → 503 (its owner is down) | PATCH | `{{fr1}}/api/routes/{{madCdgId}}` |
| 6. Replica failure (STOP replica 2 first) | Replica 1 is still live and lists replica 2 as a peer | GET | `{{fr1}}/actuator/health` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Setup: random identifiers + Airports health | GET | `{{ap1}}/actuator/health` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Setup: Aircraft Management health | GET | `{{am1}}/actuator/health` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Setup: register the origin airport (Airports, Backoffice) → 201 | POST | `{{ap1}}/api/airports` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Setup: register the destination airport (Airports, Backoffice) → 201 | POST | `{{ap1}}/api/airports` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Setup: register an aircraft model (Aircraft Management, Backoffice) → 201 | POST | `{{am1}}/api/aircraft-models` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Setup: register an AVAILABLE aircraft (Aircraft Management, ATCC) → 201 | POST | `{{am1}}/api/aircrafts` |
| 7. Cross-service (needs Aircraft Management and Airports running) | US110 create a route between the two airports → 201 (Flight Routes → Airports) | POST | `{{fr1}}/api/routes` |
| 7. Cross-service (needs Aircraft Management and Airports running) | US110 route to an unknown airport → 400 | POST | `{{fr2}}/api/routes` |
| 7. Cross-service (needs Aircraft Management and Airports running) | US212 schedule a flight → 201 (Flight Routes → Aircraft Management + Airports) | POST | `{{fr3}}/api/scheduled-flights` |
| 7. Cross-service (needs Aircraft Management and Airports running) | US212 unknown aircraft → 404 | POST | `{{fr1}}/api/scheduled-flights` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Aircraft set to UNDER_MAINTENANCE (Aircraft Management status endpoint) → 200 | PATCH | `{{am1}}/api/aircrafts/{{xsReg}}/status` |
| 7. Cross-service (needs Aircraft Management and Airports running) | US212 aircraft under maintenance → 409 | POST | `{{fr2}}/api/scheduled-flights` |
| 7. Cross-service (needs Aircraft Management and Airports running) | Aircraft set back to AVAILABLE → 200 | PATCH | `{{am1}}/api/aircrafts/{{xsReg}}/status` |
| 7. Cross-service (needs Aircraft Management and Airports running) | US212 schedule again after maintenance → 201 | POST | `{{fr1}}/api/scheduled-flights` |
| 8. Concurrency (run after folder 7) | Setup: route for the concurrency test (reverse of the folder 7 route) → 201 | POST | `{{fr1}}/api/routes` |
| 8. Concurrency (run after folder 7) | Client A updates minCapacity to 110 → 200 | PATCH | `{{fr2}}/api/routes/{{ccRouteId}}` |
| 8. Concurrency (run after folder 7) | Client B, still holding the old state, updates minCapacity to 120 → 200 (last writer wins: the version is not exposed) | PATCH | `{{fr3}}/api/routes/{{ccRouteId}}` |
| 8. Concurrency (run after folder 7) | 6 parallel PATCHes through the 3 replicas → each 200 or 409, final state consistent | GET | `{{fr1}}/api/routes/{{ccRouteId}}` |
| 8. Concurrency (run after folder 7) / 8.1 Concurrent update (run with iterations) | Concurrent update of minCapacity (random value) → 200 or 409 | PATCH | `{{fr2}}/api/routes/{{ccRouteId}}` |
| 8. Concurrency (run after folder 7) | Final state is consistent (read through another replica) | GET | `{{fr3}}/api/routes/{{ccRouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Setup: random identifiers + Airports health | GET | `{{ap1}}/actuator/health` |
| 9. Assignment 2 — events, read models and eventual consistency | Setup: Aircraft Management health | GET | `{{am1}}/actuator/health` |
| 9. Assignment 2 — events, read models and eventual consistency | Setup: register the origin airport → 201 | POST | `{{ap1}}/api/airports` |
| 9. Assignment 2 — events, read models and eventual consistency | Setup: register the destination airport → 201 | POST | `{{ap1}}/api/airports` |
| 9. Assignment 2 — events, read models and eventual consistency | Setup: register an aircraft model → 201 | POST | `{{am1}}/api/aircraft-models` |
| 9. Assignment 2 — events, read models and eventual consistency | Setup: register an AVAILABLE aircraft → 201 | POST | `{{am1}}/api/aircrafts` |
| 9. Assignment 2 — events, read models and eventual consistency | Create a route on fr1 → 201 (fr1 owns it; publishes RouteCreated) | POST | `{{fr1}}/api/routes` |
| 9. Assignment 2 — events, read models and eventual consistency | fr1 reads its own write immediately (read-your-writes on the owner) | GET | `{{fr1}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr2 until the route appears (RouteCreated) | GET | `{{fr2}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr3 until the route appears (RouteCreated) | GET | `{{fr3}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Duplicate of the route on fr2 → 400 (uniqueness checked on fr2's read model) | POST | `{{fr2}}/api/routes` |
| 9. Assignment 2 — events, read models and eventual consistency | Update on fr3 → forwarded to the owner fr1 → 200 (RouteUpdated) | PATCH | `{{fr3}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr1 (owner) until minCapacity = new value (RouteUpdated) | GET | `{{fr1}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr2 until minCapacity = new value (RouteUpdated) | GET | `{{fr2}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr3 until minCapacity = new value (RouteUpdated) | GET | `{{fr3}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Schedule a flight on fr2 → 201 (fr2 owns it; publishes ScheduledFlightCreated) | POST | `{{fr2}}/api/scheduled-flights` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr1 until the flight appears (ScheduledFlightCreated) | GET | `{{fr1}}/api/scheduled-flights/{{a2FlightId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr3 until the flight appears (ScheduledFlightCreated) | GET | `{{fr3}}/api/scheduled-flights/{{a2FlightId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr1 until the statistics count the flight | GET | `{{fr1}}/api/scheduled-flights/statistics/usage-by-route` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr2 until the statistics count the flight | GET | `{{fr2}}/api/scheduled-flights/statistics/usage-by-route` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr3 until the statistics count the flight | GET | `{{fr3}}/api/scheduled-flights/statistics/usage-by-route` |
| 9. Assignment 2 — events, read models and eventual consistency | Same aircraft and time on fr3 → 409 (conflict found in fr3's flight read model) | POST | `{{fr3}}/api/scheduled-flights` |
| 9. Assignment 2 — events, read models and eventual consistency | Deactivate the route on fr1 (owner) → 200 (RouteUpdated with status INACTIVE; there is no RouteDeleted) | PATCH | `{{fr1}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Poll fr2 until the route is INACTIVE and left the active network | GET | `{{fr2}}/api/routes/{{a2RouteId}}` |
| 9. Assignment 2 — events, read models and eventual consistency | Reactivate the route through fr2 → forwarded to fr1 → 200 | PATCH | `{{fr2}}/api/routes/{{a2RouteId}}` |
| 10. Assignment 2 — reads with the other replicas stopped (MANUAL: stop fr2 and fr3 first) | fr1 lists every route, including those owned by replicas 2 and 3 | GET | `{{fr1}}/api/routes/search` |
| 10. Assignment 2 — reads with the other replicas stopped (MANUAL: stop fr2 and fr3 first) | fr1 reads the flight owned by replica 2 | GET | `{{fr1}}/api/scheduled-flights/{{a2FlightId}}` |
| 10. Assignment 2 — reads with the other replicas stopped (MANUAL: stop fr2 and fr3 first) | fr1 statistics still include the flights owned by the stopped replicas | GET | `{{fr1}}/api/routes/active?sortBy=popularity` |
| 10. Assignment 2 — reads with the other replicas stopped (MANUAL: stop fr2 and fr3 first) | Write of CDG-LHR (owned by replica 3) → 503 | PATCH | `{{fr1}}/api/routes/{{cdgLhrId}}` |
| 10. Assignment 2 — reads with the other replicas stopped (MANUAL: stop fr2 and fr3 first) | Write of the folder 9 route (owned by replica 1) still works → 200 | PATCH | `{{fr1}}/api/routes/{{a2RouteId}}` |

<a id="sec-aisafe-maintenance-service-wp-4-assignments-2-and-3"></a>

## AISafe - Maintenance Service (WP#4, Assignments 2 and 3)

*Source: [docs/5-scenarios/maintenance/postman/Maintenance.postman_collection.json](5-scenarios/maintenance/postman/Maintenance.postman_collection.json)*

| Folder | Request | Method | URL |
|---|---|---|---|
| 0 - Setup (tokens, run id) | Today's date and run id | GET | `{{m1}}/actuator/health/liveness` |
| 0 - Setup (tokens, run id) | Token MAINTENANCE_TECHNICIAN | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token MAINTENANCE_SUPERVISOR | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token ATCC | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token BACKOFFICE_OPERATOR | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token FLIGHT_PLANNER | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token MAINTENANCE_ENGINEER | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token AUDITOR | POST | `{{m1}}/auth/dev-token` |
| 0 - Setup (tokens, run id) | Token ADMIN | POST | `{{m1}}/auth/dev-token` |
| 1 - CQRS: template written on one replica, read on all | List templates on replica 1 (reference templates, no duplicates) | GET | `{{m1}}/api/maintenance-templates` |
| 1 - CQRS: template written on one replica, read on all | COMMAND: create template on replica 2 | POST | `{{m2}}/api/maintenance-templates` |
| 1 - CQRS: template written on one replica, read on all | QUERY: the template on replica 1 (read model, after the event) | GET | `{{m1}}/api/maintenance-templates/{{templateId}}` |
| 1 - CQRS: template written on one replica, read on all | QUERY: the template on replica 3 | GET | `{{m3}}/api/maintenance-templates?name={{templateName}}` |
| 1 - CQRS: template written on one replica, read on all | Duplicate name on replica 1 -> 400 (checked on the read model) | POST | `{{m1}}/api/maintenance-templates` |
| 1 - CQRS: template written on one replica, read on all | Unknown aircraft model -> 400 | POST | `{{m1}}/api/maintenance-templates` |
| 1 - CQRS: template written on one replica, read on all | Invalid type -> 400 | POST | `{{m1}}/api/maintenance-templates` |
| 2 - Records and the asynchronous integration with Aircraft Management | COMMAND: create record on replica 2 (CS-TUA, A-Check) | POST | `{{m2}}/api/maintenance-records` |
| 2 - Records and the asynchronous integration with Aircraft Management | Aircraft Management: CS-TUA is UNDER_MAINTENANCE | GET | `{{am1}}/api/aircrafts/CS-TUA` |
| 2 - Records and the asynchronous integration with Aircraft Management | COMMAND: create record on replica 1 with the template created on replica 2 | POST | `{{m1}}/api/maintenance-records` |
| 2 - Records and the asynchronous integration with Aircraft Management | Template not applicable to the model (E190) -> 400 | POST | `{{m1}}/api/maintenance-records` |
| 2 - Records and the asynchronous integration with Aircraft Management | Unknown aircraft -> 404 | POST | `{{m1}}/api/maintenance-records` |
| 2 - Records and the asynchronous integration with Aircraft Management | Unknown template -> 404 | POST | `{{m1}}/api/maintenance-records` |
| 2 - Records and the asynchronous integration with Aircraft Management | Start date in the future -> 400 | POST | `{{m1}}/api/maintenance-records` |
| 3 - Queries answered by any replica from its read model | Record of replica 2 read on replica 3 | GET | `{{m3}}/api/maintenance-records/{{recordOnM2}}` |
| 3 - Queries answered by any replica from its read model | Unknown record -> 404 | GET | `{{m1}}/api/maintenance-records/does-not-exist` |
| 3 - Queries answered by any replica from its read model | US219 ongoing on replica 1 | GET | `{{m1}}/api/maintenance-records/ongoing?size=100` |
| 3 - Queries answered by any replica from its read model | US219 ongoing on replica 3 (same list) | GET | `{{m3}}/api/maintenance-records/ongoing?size=100` |
| 3 - Queries answered by any replica from its read model | US116 records of CS-TUA (paginated) | GET | `{{m3}}/api/maintenance-records/aircraft/CS-TUA?page=0&size=2` |
| 3 - Queries answered by any replica from its read model | US116 unknown aircraft -> 404 | GET | `{{m1}}/api/maintenance-records/aircraft/CS-XXX` |
| 3 - Queries answered by any replica from its read model | US218 search by component and status | GET | `{{m1}}/api/maintenance-records?component=AIRFRAME&status=IN_PROGRESS` |
| 3 - Queries answered by any replica from its read model | US218 search by date range | GET | `{{m2}}/api/maintenance-records?aircraft=CS-TUA&from=2026-01-01&to={{today}}` |
| 3 - Queries answered by any replica from its read model | US218 invalid range -> 400 | GET | `{{m2}}/api/maintenance-records?from=2026-12-01&to=2026-01-01` |
| 4 - Commands executed by the owner replica | US217 categorise record of replica 1 through replica 3 | PATCH | `{{m3}}/api/maintenance-records/{{recordOnM1}}/component` |
| 4 - Commands executed by the owner replica | The categorisation reached replica 2 (MaintenanceRecordCategorized event) | GET | `{{m2}}/api/maintenance-records/{{recordOnM1}}` |
| 4 - Commands executed by the owner replica | US119 complete record of replica 2 through replica 3 (another record still ongoing) | PATCH | `{{m3}}/api/maintenance-records/{{recordOnM2}}/complete` |
| 4 - Commands executed by the owner replica | Complete again -> 409 (from the owner) | PATCH | `{{m1}}/api/maintenance-records/{{recordOnM2}}/complete` |
| 4 - Commands executed by the owner replica | Invalid completion data -> 400 | PATCH | `{{m1}}/api/maintenance-records/{{recordOnM1}}/complete` |
| 4 - Commands executed by the owner replica | US119 complete the last ongoing record of CS-TUA through replica 2 | PATCH | `{{m2}}/api/maintenance-records/{{recordOnM1}}/complete` |
| 4 - Commands executed by the owner replica | Aircraft Management: CS-TUA is AVAILABLE again | GET | `{{am2}}/api/aircrafts/CS-TUA` |
| 5 - Statistics, reports and alerts (read models) | US117 maintenance hours of the fleet | GET | `{{m2}}/api/maintenance-records/statistics/hours` |
| 5 - Statistics, reports and alerts (read models) | US220 costs per aircraft model | GET | `{{m3}}/api/maintenance-records/reports/costs?groupBy=MODEL` |
| 5 - Statistics, reports and alerts (read models) | US220 costs per aircraft | GET | `{{m1}}/api/maintenance-records/reports/costs?groupBy=AIRCRAFT` |
| 5 - Statistics, reports and alerts (read models) | US220 invalid grouping -> 400 | GET | `{{m1}}/api/maintenance-records/reports/costs?groupBy=COLOR` |
| 5 - Statistics, reports and alerts (read models) | US221 average turnaround per model (same on every replica) | GET | `{{m1}}/api/maintenance-records/reports/turnaround` |
| 5 - Statistics, reports and alerts (read models) | US221 on replica 3 (same numbers) | GET | `{{m3}}/api/maintenance-records/reports/turnaround` |
| 5 - Statistics, reports and alerts (read models) | US222 maintenance alerts | GET | `{{m2}}/api/maintenance-alerts` |
| 6 - Security (JWT, roles, inter-service key) | No token -> 401 | GET | `{{m1}}/api/maintenance-records/ongoing` |
| 6 - Security (JWT, roles, inter-service key) | ATCC cannot create records -> 403 | POST | `{{m1}}/api/maintenance-records` |
| 6 - Security (JWT, roles, inter-service key) | Technician cannot see US219 -> 403 | GET | `{{m1}}/api/maintenance-records/ongoing` |
| 6 - Security (JWT, roles, inter-service key) | Backoffice cannot see alerts -> 403 | GET | `{{m1}}/api/maintenance-alerts` |
| 6 - Security (JWT, roles, inter-service key) | Peer request without X-Service-Key -> 401 | PATCH | `{{m1}}/api/maintenance-records/{{recordOnM1}}/component` |
| 6 - Security (JWT, roles, inter-service key) | Peer request with X-Peer-Hops 2 -> 400 | GET | `{{m1}}/api/maintenance-records/ongoing` |
| 6 - Security (JWT, roles, inter-service key) | Health: liveness, readiness (RabbitMQ) and peers | GET | `{{m1}}/actuator/health` |
| 7 - Replica failure (STOP maintenance-2 first) | Record owned by replica 2 is still readable on replica 1 (200, read model) | GET | `{{m1}}/api/maintenance-records/{{recordOnM2}}` |
| 7 - Replica failure (STOP maintenance-2 first) | Statistics still complete on replica 3 | GET | `{{m3}}/api/maintenance-records/reports/turnaround` |
| 7 - Replica failure (STOP maintenance-2 first) | Command on a record of replica 2 -> 503 (owner down) | PATCH | `{{m1}}/api/maintenance-records/{{recordOnM2}}/component` |
| 7 - Replica failure (STOP maintenance-2 first) | New record on replica 1 while replica 2 is down | POST | `{{m1}}/api/maintenance-records` |
| 7 - Replica failure (STOP maintenance-2 first) | Complete it (aircraft CS-TUC released) | PATCH | `{{m1}}/api/maintenance-records/{{recordWhileDown}}/complete` |
| 8 - Replica 2 is back (START maintenance-2 again first) | Replica 2 caught up: it has the record created while it was down | GET | `{{m2}}/api/maintenance-records/{{recordWhileDown}}` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.0 Setup: reply queue of this demo (plays the orchestrator) on the RabbitMQ management API | PUT | `{{rabbitUrl}}/api/queues/%2F/saga-demo.replies` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.1 Readiness reflects the database AND the broker | GET | `{{m1}}/actuator/health/readiness` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.2 Aircraft Management: register a brand-new aircraft (nothing due yet) -> 201 | POST | `{{am1}}/api/aircrafts` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.3 T3a as a query: new aircraft known by Maintenance through AircraftRegistered -> available | GET | `{{m2}}/api/v3/maintenance-windows/{{newAircraft}}?from={{windowStart}}&to={{windowEnd}}` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.4 SAGA: publish VerifyMaintenanceWindow for the new aircraft (orchestrator -> aisafe.saga.commands) | POST | `{{rabbitUrl}}/api/exchanges/%2F/aisafe.saga.commands/publish` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.5 IDEMPOTENCY: publish exactly the same command again (at-least-once delivery) | POST | `{{rabbitUrl}}/api/exchanges/%2F/aisafe.saga.commands/publish` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.6 Replies: two identical MaintenanceWindowVerified, same correlation id, trace context propagated | POST | `{{rabbitUrl}}/api/queues/%2F/saga-demo.replies/get` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.7 Idempotency log of the replica that answered: received twice, processed once | GET | `{{answerUrl}}/api/v3/saga-commands?sagaId={{t3aSagaId}}` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.8 SAGA: an aircraft with maintenance due inside the window -> MaintenanceWindowRejected (the saga compensates T2/T1) | POST | `{{rabbitUrl}}/api/exchanges/%2F/aisafe.saga.commands/publish` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.9 Reply: FAILURE with the reason and the findings | POST | `{{rabbitUrl}}/api/queues/%2F/saga-demo.replies/get` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.10 A malformed command goes straight to maintenance.saga-commands.dlq | POST | `{{rabbitUrl}}/api/exchanges/%2F/aisafe.saga.commands/publish` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.11 DLQ procedure (1/2): inspect the dead-letter queues of a replica (ADMIN) | GET | `{{m1}}/api/v3/admin/dead-letters` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.12 DLQ procedure (2/2): reprocess after fixing the cause (here it is still malformed, so it goes back to the DLQ) | POST | `{{m1}}/api/v3/admin/dead-letters/maintenance.saga-commands/reprocess?max=10` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.13 Roles: FLIGHT_PLANNER cannot use the DLQ procedure -> 403 | GET | `{{m1}}/api/v3/admin/dead-letters` |
| 9 - Assignment 3: SFO saga step T3a over RabbitMQ (idempotency, DLQ, roles) | 9.14 Roles: AUDITOR reads but cannot create records -> 403 | POST | `{{m1}}/api/maintenance-records` |

<div style="page-break-before: always;"></div>

<a id="sec-appendix-b-source-files"></a>

# Appendix B — Source files

| # | Part | Chapter | Source file |
|---|---|---|---|
| 1 | Part I — System | Introduction and conventions | [docs/README.md](#src-readme) |
| 2 | Part I — System | C4 Level 1 — System context | [docs/1-context/Context.md](#src-1-context-context) |
| 3 | Part I — System | C4 Level 2 — Containers | [docs/2-containers/Containers.md](#src-2-containers-containers) |
| 4 | Part I — System | C4 Level 2 — Containers | [docs/2-containers/Ports.md](#src-2-containers-ports) |
| 5 | Part I — System | C4 Level 2 — Containers | [docs/2-containers/Integration-Contracts.md](#src-2-containers-integration-contracts) |
| 6 | Part II — Shared infrastructure (`common`) | C4 Level 3 — Components | [docs/3-components/common/Common-Components.md](#src-3-components-common-common-components) |
| 7 | Part II — Shared infrastructure (`common`) | C4 Level 4 — Code | [docs/4-code/common/Common-Code.md](#src-4-code-common-common-code) |
| 8 | Part III — Services | Aircraft Management (WP1) | [docs/3-components/aircraftmanagement/AircraftManagement-Components.md](#src-3-components-aircraftmanagement-aircraftmanagement-component) |
| 9 | Part III — Services | Aircraft Management (WP1) | [docs/4-code/aircraftmanagement/AircraftManagement-Code.md](#src-4-code-aircraftmanagement-aircraftmanagement-code) |
| 10 | Part III — Services | Aircraft Management (WP1) | [docs/5-scenarios/aircraftmanagement/AircraftManagement-Scenarios.md](#src-5-scenarios-aircraftmanagement-aircraftmanagement-scenarios) |
| 11 | Part III — Services | Airports (WP2) | [docs/3-components/airports/Airports-Components.md](#src-3-components-airports-airports-components) |
| 12 | Part III — Services | Airports (WP2) | [docs/4-code/airports/Airports-Code.md](#src-4-code-airports-airports-code) |
| 13 | Part III — Services | Airports (WP2) | [docs/5-scenarios/airports/Airports-Scenarios.md](#src-5-scenarios-airports-airports-scenarios) |
| 14 | Part III — Services | Flight Routes (WP3) | [docs/3-components/flightroutes/FlightRoutes-Components.md](#src-3-components-flightroutes-flightroutes-components) |
| 15 | Part III — Services | Flight Routes (WP3) | [docs/4-code/flightroutes/FlightRoutes-Code.md](#src-4-code-flightroutes-flightroutes-code) |
| 16 | Part III — Services | Flight Routes (WP3) | [docs/5-scenarios/flightroutes/FlightRoutes-Scenarios.md](#src-5-scenarios-flightroutes-flightroutes-scenarios) |
| 17 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/Maintenance-Assignment3.md](#src-3-components-maintenance-maintenance-assignment3) |
| 18 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/Maintenance-Components.md](#src-3-components-maintenance-maintenance-components) |
| 19 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M01-aircraft-and-maintenance-as-two-services.md](#src-3-components-maintenance-adr-adr-m01-aircraft-and-maintenanc) |
| 20 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M02-t3a-read-only-step-before-the-reservation.md](#src-3-components-maintenance-adr-adr-m02-t3a-read-only-step-befo) |
| 21 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M03-shared-command-queue-single-active-consumer.md](#src-3-components-maintenance-adr-adr-m03-shared-command-queue-si) |
| 22 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M04-saga-participant-uses-only-local-copies.md](#src-3-components-maintenance-adr-adr-m04-saga-participant-uses-o) |
| 23 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M05-statefulset-database-per-replica.md](#src-3-components-maintenance-adr-adr-m05-statefulset-database-pe) |
| 24 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M06-invalid-requirements-identified.md](#src-3-components-maintenance-adr-adr-m06-invalid-requirements-id) |
| 25 | Part III — Services | Maintenance (WP4) | [docs/3-components/maintenance/adr/ADR-M07-gaum-choreography.md](#src-3-components-maintenance-adr-adr-m07-gaum-choreography) |
| 26 | Part III — Services | Maintenance (WP4) | [docs/4-code/maintenance/Maintenance-Code.md](#src-4-code-maintenance-maintenance-code) |
| 27 | Part III — Services | Maintenance (WP4) | [docs/5-scenarios/maintenance/Maintenance-Scenarios.md](#src-5-scenarios-maintenance-maintenance-scenarios) |
