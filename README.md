# soa-microservices-v1

Projet universitaire **SOA / Microservices** — V1 : microservices REST indépendants, CRUD sur **une seule table métier** par service.

## Contexte

Ce dépôt contient trois microservices REST autonomes, chacun avec sa propre base de données H2, exposant un CRUD complet sur une entité métier unique :

| Microservice | Entité | Base (H2 mémoire) | Port |
|---|---|---|---|
| `payment-service` | `Compte` | `paymentdb` | 8081 |
| `hotel-service` | `Chambre` | `hoteldb` | 8082 |
| `flight-service` | `Vol` | `flightdb` | 8083 |

Chaque service est un projet Maven Spring Boot **démarrable indépendamment**.

## Objectifs

- Concevoir et développer des microservices REST découplés (une table métier par service).
- Respecter une architecture en couches : `Controller → Service → Repository → Entity → H2`.
- Utiliser DTO, validation (Jakarta), gestion centralisée des exceptions.
- Documenter l'API (Swagger / OpenAPI) et tester (JUnit 5, Mockito, MockMvc).
- Produire une documentation (README, UML, Postman) exploitable par un jury.

## Technologies

| Élément | Technologie |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 3.3.x |
| API REST | Spring Web |
| Persistance | Spring Data JPA / Hibernate |
| Base de données | H2 (en mémoire) |
| Validation | Spring Boot Validation (Jakarta) |
| Documentation API | Springdoc OpenAPI / Swagger UI |
| Tests | JUnit 5 + Mockito + MockMvc |
| Build | Maven |

> **Note** : Lombok n'est pas utilisé (code explicite pour la pédagogie).

## Architecture

```text
                        PROJET SOA
                            |
          +-----------------+-----------------+
          |                 |                 |
          v                 v                 v
   payment-service    hotel-service     flight-service
        :8081             :8082             :8083
          |                 |                 |
          v                 v                 v
       Compte            Chambre             Vol
          |                 |                 |
          v                 v                 v
      H2 paymentdb     H2 hoteldb        H2 flightdb
```

Architecture interne de chaque service :

```text
Client REST → Controller → Service → Repository → Entity (JPA) → H2
```

## Prérequis

- **JDK 21** (`java -version` doit afficher 21).
- **Maven 3.9+**.
- ⚠️ `JAVA_HOME` doit pointer vers un **JDK 21**. Sur ce poste, Maven utilisait JDK 17 : définir
  `JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"` avant tout `mvn`.

## Installation & lancement

Chaque service se lance depuis **son propre dossier** :

```powershell
# Payment (port 8081)
cd payment-service
mvn spring-boot:run

# Hotel (port 8082)
cd hotel-service
mvn spring-boot:run

# Flight (port 8083)
cd flight-service
mvn spring-boot:run
```

URLs utiles par service :

- Swagger UI : `http://localhost:<port>/swagger-ui.html`
- OpenAPI JSON : `http://localhost:<port>/v3/api-docs`
- Console H2 : `http://localhost:<port>/h2-console` (JDBC URL = valeur de `spring.datasource.url`)

## Endpoints

| Méthode | payment-service | hotel-service | flight-service |
|---|---|---|---|
| POST | `/api/comptes` | `/api/chambres` | `/api/vols` |
| GET | `/api/comptes` | `/api/chambres` | `/api/vols` |
| GET | `/api/comptes/{id}` | `/api/chambres/{id}` | `/api/vols/{id}` |
| PUT | `/api/comptes/{id}` | `/api/chambres/{id}` | `/api/vols/{id}` |
| DELETE | `/api/comptes/{id}` | `/api/chambres/{id}` | `/api/vols/{id}` |

Codes HTTP : `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `404 Not Found`, `409 Conflict`.

## État du projet

V1 **implémentée et vérifiée** : les 3 services compilent (Java 21), démarrent, et **54 tests**
passent (unitaires Mockito + web MockMvc + intégration H2). Smoke tests réels effectués sur les
3 ports (201/200/204/400/404/409).

| Service | Tests |
|---|---|
| payment-service | 19 |
| hotel-service | 16 |
| flight-service | 19 |

## Tests

```powershell
# dans chaque dossier de service
mvn test
```

## Documentation

- Architecture & décisions : [`docs/architecture/architecture.md`](docs/architecture/architecture.md)
- Rapport : [`docs/rapport/rapport.md`](docs/rapport/rapport.md)
- UML (Mermaid) :
  - [Cas d'utilisation](docs/uml/01-cas-utilisation.md)
  - [Architecture globale](docs/uml/02-architecture-globale.md)
  - [Composants](docs/uml/03-composants.md)
  - [Déploiement](docs/uml/04-deploiement.md)
  - [Classes](docs/uml/05-classes.md)
  - [Séquences CRUD](docs/uml/06-sequences-crud.md)
- Tests API : [`postman/soa-microservices-v1.postman_collection.json`](postman/soa-microservices-v1.postman_collection.json)
- README par service : [`payment-service/README.md`](payment-service/README.md), [`hotel-service/README.md`](hotel-service/README.md), [`flight-service/README.md`](flight-service/README.md)

## Structure du dépôt

```text
soa-microservices-v1/
├── payment-service/
├── hotel-service/
├── flight-service/
├── docs/
│   ├── architecture/
│   ├── uml/
│   └── rapport/
├── postman/
└── README.md
```

## Périmètre V1 (hors-sujet volontairement exclu)

Pas d'API Gateway, pas de communication inter-services, pas de broker (RabbitMQ/Kafka), pas de saga,
pas de réservations/dates, pas d'authentification complexe, pas de Kubernetes, pas de table métier
supplémentaire. Ces éléments sont mentionnés comme **perspectives V2** uniquement.

## Perspectives V2

- Communication inter-services / API Gateway, réservations, sécurité (Spring Security / JWT),
  migration PostgreSQL via Docker Compose, observabilité (Actuator, logs structurés).
