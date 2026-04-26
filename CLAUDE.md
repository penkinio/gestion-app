# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Build all modules (skipping tests)
mvn clean package -DskipTests

# Build a single module
mvn clean package -DskipTests -pl abonnement/service

# Run all tests for a module
mvn test -pl abonnement/service

# Run a specific test class
mvn test -pl abonnement/service -Dtest=AbonnementTest

# Run a specific test method
mvn test -pl abonnement/service -Dtest=AbonnementTest#testCalculerMRR

# Run JMH benchmarks (only in abonnement/service)
mvn test -pl abonnement/service -Dtest=BenchmarkRunner#runBenchmarks -Dbenchmark=true

# Run benchmarks with GC allocation profiler
mvn test -pl abonnement/service -Dtest=BenchmarkRunner#profileGcBatchMRR -Dbenchmark=true

# Start infrastructure (DBs + Kafka) — required before running services locally
docker compose up -d db-shared-kernel db-catalogue db-inventaire db-approvisionnement db-ventes db-abonnement zookeeper kafka kafka-ui

# Start all microservices via Docker
docker compose up -d svc-shared-kernel svc-catalogue svc-inventaire svc-approvisionnement svc-ventes svc-abonnement
```

**Runtime ports:**

| Service | HTTP | DB |
|---------|------|----|
| shared-kernel | 8081 | 5441 |
| catalogue | 8082 | 5442 |
| inventaire | 8083 | 5443 |
| approvisionnement | 8084 | 5444 |
| ventes | 8085 | 5445 |
| abonnement | 8086 | 5446 |
| mcp-server | 8099 | — |
| mcp-client | 8098 | — |
| kafka-ui | 8090 | — |

Swagger UI is at `http://localhost:{port}/swagger-ui.html` for each service.

## Architecture

### Module layout

```
pom.xml                       ← parent POM, dependencyManagement only
shared-kernel/service/        ← TVA rates, Utilisateur, shared value objects (Argent, Adresse, Email)
catalogue/service/            ← Products, pricing (Produit aggregate, Prix VO)
inventaire/service/           ← Stock management
approvisionnement/service/    ← Purchase orders / supply
ventes/service/               ← Sales, invoices
abonnement/service/           ← Subscriptions, MRR, dunning (most developed domain)
mcp-server/service/           ← Spring AI MCP server exposing domain ops as AI tools
mcp-client/service/           ← Spring AI Ollama chat client consuming mcp-server
```

### DDD layer structure (identical across all 6 domain services)

```
domain/
  aggregates/     ← Root aggregates with business logic (no Spring deps)
  valueobjects/   ← Immutable VOs (records or enums), no Spring deps
  events/         ← DomainEvent types emitted by aggregates
  services/       ← Pure domain services (e.g. MRRCalculationService, DunningService)
application/
  commands/       ← Command records (input DTOs for write ops)
  handlers/       ← @Service @Transactional — orchestrate domain + persistence
infrastructure/
  persistence/
    entity/       ← MyBatis-mapped POJOs (no domain logic)
    mapper/       ← MyBatis @Mapper interfaces + XML in resources/mapper/
  messaging/
    producer/     ← Writes to outbox_event table + relays to Kafka
    outbox/       ← OutboxRelayJob (@Scheduled every 1s)
interfaces/
  rest/
    controller/   ← @RestController, thin — delegates to handlers
```

### Key architectural patterns

**Transactional Outbox:** Handlers write domain events to `outbox_event` table in the same DB transaction as the aggregate change. `OutboxRelayJob` polls every second and forwards unpublished events to Kafka. Never call Kafka directly from handlers.

**Aggregate reconstitution:** `Abonnement.reconstituer(...)` and `Produit.reconstituer(...)` are the only way to rebuild domain objects from DB rows. Don't bypass them to read fields directly — they enforce invariants.

**MRR calculation shortcut:** For bulk MRR aggregation, use `Abonnement.calculerMRR(montant, promo, frequence)` (static, no object creation) rather than reconstituting full `Abonnement` instances. This is why `MRRCalculationService` calls the static method directly.

**MyBatis UUID handling:** All services register a custom `UUIDTypeHandler` (in `application/handlers/`) to handle PostgreSQL UUID ↔ Java `UUID` mapping. It must be on the annotation processor path and registered in `application.yml` under `mybatis.type-handlers-package`.

**BigDecimal constants:** Use `private static final BigDecimal CENT = BigDecimal.valueOf(100)` rather than inline `BigDecimal.valueOf(100)` — the JVM does not cache this value. Same for `FrequenceFacturation.facteurMRR()` which is pre-computed once in the enum constructor.

### MCP AI layer

`mcp-server` (port 8099) exposes the 6 domain services as Spring AI `@Tool` methods via SSE (Server-Sent Events). Each tool class (`AbonnementTools`, `ClientTools`, etc.) calls the corresponding microservice via `WebClient`. `ThinkingTools` calls Ollama directly at `/api/chat` with `"think": true` for reasoning models.

`mcp-client` (port 8098) is a Spring AI chat application backed by Ollama (default model: `deepseek-r1:14b`). It auto-discovers all tools from `mcp-server` via `SyncMcpToolCallbackProvider` and exposes a `/chat` REST endpoint. Ollama must be running locally at `http://localhost:11434`.

`mcp-server` uses WebFlux (no Servlet, no JDBC, no Kafka) — do not add `spring-boot-starter-web`, MyBatis, or Kafka dependencies to it.

### Kafka topics (all `v1` suffix)

Producers → Consumers: `catalogue-produit-cree-v1` (catalogue → inventaire, appro), `catalogue-produit-prix-modifie-v1` (catalogue → ventes), `approvisionnement-livraison-recue-v1` (appro → inventaire), `inventaire-alerte-rupture-v1` (inventaire → appro), `ventes-commande-passee-v1` (ventes → inventaire), `ventes-facture-emise-v1` (ventes → abonnement), `abonnement-abonnement-souscrit-v1` and `abonnement-paiement-echoue-v1` (abonnement → ventes).

### Database

Each bounded context has its own isolated PostgreSQL instance (no cross-DB joins). Schema migrations use Flyway (`classpath:db/migration`). DB credentials default to `<context>_secret` in local dev (e.g. `abn_secret` for abonnement). The `application-docker.yml` profile overrides `localhost` URLs to container names.

### Benchmarks

JMH benchmarks live in `abonnement/service/src/test/.../benchmark/`. They are skipped during normal `mvn test` and only run when `-Dbenchmark=true` is passed. `BenchmarkRunner` provides named test methods for different profiling configurations (full suite, GC profiler, stack profiler).