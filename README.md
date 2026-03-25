# Gestion App — Architecture DDD Microservices

## Stack technique
- **Java 21** + **Spring Boot 3.2**
- **MyBatis 3** (ORM léger, SQL explicite)
- **PostgreSQL 16** (1 base par bounded context)
- **Apache Kafka** (event bus async entre contextes)
- **Flyway** (migrations de schéma)
- **Docker Compose** (orchestration locale)

## Services et ports

| Service             | Port HTTP | Port DB |
|---------------------|-----------|---------|
| shared-kernel       | 8081      | 5441    |
| catalogue           | 8082      | 5442    |
| inventaire          | 8083      | 5443    |
| approvisionnement   | 8084      | 5444    |
| ventes              | 8085      | 5445    |
| abonnement          | 8086      | 5446    |
| kafka-ui            | 8090      | —       |

## Démarrage rapide

```bash
# 1. Démarrer toutes les bases + kafka
docker compose up -d db-shared-kernel db-catalogue db-inventaire db-approvisionnement db-ventes db-abonnement zookeeper kafka kafka-ui

# 2. Vérifier la santé des bases
docker compose ps

# 3. Démarrer les microservices
docker compose up -d svc-shared-kernel svc-catalogue svc-inventaire svc-approvisionnement svc-ventes svc-abonnement

# 4. Swagger UI de chaque service
open http://localhost:8081/swagger-ui.html   # shared-kernel
open http://localhost:8082/swagger-ui.html   # catalogue
open http://localhost:8083/swagger-ui.html   # inventaire
open http://localhost:8084/swagger-ui.html   # approvisionnement
open http://localhost:8085/swagger-ui.html   # ventes
open http://localhost:8086/swagger-ui.html   # abonnement
open http://localhost:8090                   # kafka-ui
```

## Architecture DDD par service

Chaque service suit la même structure en 4 couches :

```
domain/          ← Aggregates, Entities, ValueObjects, Events, Services (0 dépendance Spring)
application/     ← Commands, Queries, Handlers (@Service @Transactional)
infrastructure/  ← MyBatis mappers, Repositories, Kafka producer, ACL
interfaces/      ← Controllers REST (@RestController), DTOs
```

## Pattern Transactional Outbox

Chaque service utilise le pattern Outbox pour garantir la cohérence événementielle :
1. L'aggregate émet un DomainEvent
2. Le Handler persiste l'event dans la table `outbox_event` **dans la même transaction**
3. Le `OutboxRelayJob` (@Scheduled toutes les secondes) publie les events non publiés vers Kafka

## Topics Kafka

| Topic                                  | Producteur           | Consommateur         |
|----------------------------------------|----------------------|----------------------|
| catalogue-produit-cree-v1              | catalogue            | inventaire, appro    |
| catalogue-produit-prix-modifie-v1      | catalogue            | ventes               |
| approvisionnement-livraison-recue-v1   | approvisionnement    | inventaire           |
| inventaire-alerte-rupture-v1           | inventaire           | approvisionnement    |
| ventes-commande-passee-v1              | ventes               | inventaire           |
| ventes-facture-emise-v1               | ventes               | abonnement           |
| abonnement-abonnement-souscrit-v1     | abonnement           | ventes               |
| abonnement-paiement-echoue-v1         | abonnement           | ventes               |
