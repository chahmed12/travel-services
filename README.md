# travel-services

Plateforme de démonstration **SOA / microservices** : trois services REST Spring Boot indépendants
(paiement, hôtel, vols), chacun avec sa propre base H2 et un CRUD complet sur une seule table métier.

> Périmètre V1 : services autonomes, sans passerelle API ni communication inter-services.

## Sommaire

- [Vue d'ensemble](#vue-densemble)
- [Architecture](#architecture)
- [Stack technique](#stack-technique)
- [Prérequis](#prérequis)
- [Démarrage rapide](#démarrage-rapide)
- [API et endpoints](#api-et-endpoints)
- [Tests](#tests)
- [Documentation](#documentation)
- [Structure du dépôt](#structure-du-dépôt)
- [Périmètre et perspectives](#périmètre-et-perspectives)

## Vue d'ensemble

| Service | Domaine | Entité | Port | Base H2 |
|---|---|---|---|---|
| `payment-service` | Paiement | `Compte` | 8081 | `paymentdb` |
| `hotel-service` | Hôtellerie | `Chambre` | 8082 | `hoteldb` |
| `flight-service` | Transport aérien | `Vol` | 8083 | `flightdb` |

Chaque service est un projet Maven Spring Boot **démarrable indépendamment**.

## Architecture

Vue d'ensemble des trois services et de leurs bases isolées :

```mermaid
flowchart TD
    Client["Client REST"]
    Client --> P["payment-service<br/>:8081"]
    Client --> H["hotel-service<br/>:8082"]
    Client --> F["flight-service<br/>:8083"]
    P --> PD[("H2 paymentdb")]
    H --> HD[("H2 hoteldb")]
    F --> FD[("H2 flightdb")]
```

Architecture interne de chaque service, en couches :

```mermaid
flowchart LR
    C["Client REST"] --> Ctl["Controller"]
    Ctl --> Svc["Service"]
    Svc --> Repo["Repository"]
    Repo --> Ent["Entité JPA"]
    Ent --> DB[("H2")]
```

## Stack technique

| Élément | Technologie |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 3.3.x |
| API REST | Spring Web |
| Persistance | Spring Data JPA / Hibernate |
| Base de données | H2 (en mémoire) |
| Validation | Spring Boot Validation (Jakarta) |
| Documentation API | Springdoc OpenAPI / Swagger UI |
| Tests | JUnit 5, Mockito, MockMvc |
| Build | Maven |

> Lombok n'est pas utilisé : le code reste explicite à des fins pédagogiques.

## Prérequis

- **JDK 21** (`java -version` doit afficher 21).
- **Maven 3.9+**.

> **Important** — `JAVA_HOME` doit pointer vers un JDK 21. Sur ce poste, Maven utilisait JDK 17 :
> définir `JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"` avant tout `mvn`.

## Démarrage rapide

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

Ressources utiles par service (remplacer `<port>` par 8081, 8082 ou 8083) :

| Ressource | URL |
|---|---|
| Swagger UI | `http://localhost:<port>/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:<port>/v3/api-docs` |
| Console H2 | `http://localhost:<port>/h2-console` |

## API et endpoints

| Méthode | payment-service | hotel-service | flight-service |
|---|---|---|---|
| POST | `/api/comptes` | `/api/chambres` | `/api/vols` |
| GET | `/api/comptes` | `/api/chambres` | `/api/vols` |
| GET | `/api/comptes/{id}` | `/api/chambres/{id}` | `/api/vols/{id}` |
| PUT | `/api/comptes/{id}` | `/api/chambres/{id}` | `/api/vols/{id}` |
| DELETE | `/api/comptes/{id}` | `/api/chambres/{id}` | `/api/vols/{id}` |

Codes HTTP : `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `404 Not Found`, `409 Conflict`.

## Tests

```powershell
# dans chaque dossier de service
mvn test
```

V1 **implémentée et vérifiée** : les 3 services compilent (Java 21), démarrent, et les tests
passent (unitaires Mockito, web MockMvc, intégration H2). Smoke tests réels effectués sur les
3 ports (201/200/204/400/404/409).

| Service | Tests |
|---|---|
| payment-service | 19 |
| hotel-service | 16 |
| flight-service | 19 |
| **Total** | **54** |

## Documentation

- Architecture et décisions : [`docs/architecture/architecture.md`](docs/architecture/architecture.md)
- Rapport : [`docs/rapport/rapport.md`](docs/rapport/rapport.md)
- Diagrammes UML (Mermaid) :
  - [Cas d'utilisation](docs/uml/01-cas-utilisation.md)
  - [Architecture globale](docs/uml/02-architecture-globale.md)
  - [Composants](docs/uml/03-composants.md)
  - [Déploiement](docs/uml/04-deploiement.md)
  - [Classes](docs/uml/05-classes.md)
  - [Séquences CRUD](docs/uml/06-sequences-crud.md)
- Collection Postman : [`postman/soa-microservices-v1.postman_collection.json`](postman/soa-microservices-v1.postman_collection.json)
- README par service : [`payment-service`](payment-service/README.md), [`hotel-service`](hotel-service/README.md), [`flight-service`](flight-service/README.md)

## Structure du dépôt

```text
travel-services/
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

## Périmètre et perspectives

**Exclu volontairement en V1** : API Gateway, communication inter-services, broker (RabbitMQ/Kafka),
saga, réservations/dates, authentification avancée, Kubernetes, table métier supplémentaire.

**Perspectives V2** :

- Communication inter-services et API Gateway.
- Réservations et gestion des dates.
- Sécurité (Spring Security / JWT).
- Migration PostgreSQL via Docker Compose.
- Observabilité (Actuator, logs structurés).
