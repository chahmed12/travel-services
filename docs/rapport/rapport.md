# Rapport de projet

## SOA / Microservices — V1 CRUD a une table

---

## 1. Introduction et contexte

Ce projet a ete realise dans un cadre universitaire pour illustrer la conception et le
developpement de **microservices REST independants**. La V1 se limite volontairement a un
**CRUD sur une seule table metier par microservice**, conformement aux consignes.

Trois services sont livres :

- **payment-service** : gestion des comptes (`Compte`).
- **hotel-service** : gestion des chambres (`Chambre`).
- **flight-service** : gestion des vols (`Vol`).

## 2. Objectifs

- Comprendre et appliquer SOA / microservices.
- Construire une API REST propre (URL, methodes, codes HTTP, JSON).
- Structurer un service en couches (Controller, Service, Repository, Entity, DTO, Exception).
- Valider les donnees et gerer les erreurs de facon centralisee.
- Tester (unitaire, web, integration) et documenter (Swagger, README, UML, Postman).

## 3. Perimetre V1

**Inclus** : 3 microservices, 3 bases H2, CRUD complet, validation, gestion d'erreurs, Swagger,
tests, Postman, UML.

**Exclu (assume)** : API Gateway, communication inter-services, broker (RabbitMQ/Kafka), saga,
reservations/dates, authentification complexe, Kubernetes, tables supplementaires,
architecture evenementielle. Voir "Perspectives".

## 4. Technologies et justification

| Element | Technologie | Pourquoi |
|---|---|---|
| Langage | Java 21 | LTS, impose |
| Framework | Spring Boot 3.3.5 | Auto-configuration, starters, Tomcat embarque |
| API REST | Spring Web | Controleurs REST + Jackson (JSON) |
| Persistance | Spring Data JPA / Hibernate | Mapping objet-relationnel, repositories derives |
| Base | H2 (memoire) | Conforme, sans installation |
| Validation | Spring Boot Validation (Jakarta) | Contraintes declaratives sur DTO |
| Documentation | Springdoc OpenAPI 2.6.0 | Swagger UI |
| Tests | JUnit 5 + Mockito + MockMvc | Unitaires, web, integration |
| Build | Maven | Impose |

> Lombok n'est pas utilise : le code est ecrit explicitement pour des raisons pedagogiques.

## 5. Architecture

Chaque service est autonome (projet Maven, JVM, base, port). Vue interne :

```text
Client REST -> Controller -> Service -> Repository -> Entity -> H2
```

- **Controller** : HTTP, DTO, validation, codes de statut.
- **Service** : regles metier, transactions, mapping DTO.
- **Repository** : acces aux donnees (Spring Data).
- **Entity** : mapping JPA.
- **Exception** : `@RestControllerAdvice` + `ApiError`.

Details : `docs/uml/02-architecture-globale.md`, `docs/uml/03-composants.md`.

| Service | Port | Base | Endpoint |
|---|---|---|---|
| payment-service | 8081 | mem:paymentdb | `/api/comptes` |
| hotel-service | 8082 | mem:hoteldb | `/api/chambres` |
| flight-service | 8083 | mem:flightdb | `/api/vols` |

## 6. Modelisation

| Entite | Attributs | Contraintes |
|---|---|---|
| Compte | id, numero, solde | numero unique + obligatoire ; solde >= 0 (BigDecimal 19/2) |
| Chambre | id, type, capacite, nombreDisponible | type obligatoire ; capacite > 0 ; nombreDisponible >= 0 |
| Vol | id, numero, nombreSiegesDisponibles | numero unique + obligatoire ; nombreSiegesDisponibles >= 0 |

## 7. Conception UML

Les diagrammes (Mermaid, versionnables) sont dans `docs/uml/` :

1. Cas d'utilisation — `01-cas-utilisation.md`
2. Architecture globale — `02-architecture-globale.md`
3. Composants — `03-composants.md`
4. Deploiement — `04-deploiement.md`
5. Classes — `05-classes.md`
6. Sequences CRUD — `06-sequences-crud.md`

## 8. Implementation (resume par couche)

- **Entity** : `@Entity`, `@Id`, `@GeneratedValue(IDENTITY)`, `@Column(unique, nullable, precision, scale)`.
- **Repository** : interface `JpaRepository` + methodes derivees (`existsByNumero`, `existsByNumeroAndIdNot`).
- **DTO** : `XxxRequest` (entree + validation), `XxxResponse` (sortie). Mapping manuel dans le service.
- **Service** : `@Service`, `@Transactional` ; unicite -> `DuplicateResourceException` (409),
  absence -> `ResourceNotFoundException` (404).
- **Controller** : `@RestController`, `@RequestMapping`, `@Valid`, `@PathVariable`, `@RequestBody` ;
  retourne `ResponseEntity` aux bons codes.
- **Exception** : `GlobalExceptionHandler` (`@RestControllerAdvice`) produit un `ApiError` unique.

Exemple de reponse d'erreur :

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Un compte avec le numero 'ACC-0001' existe deja",
  "path": "/api/comptes"
}
```

## 9. Tests

| Service | Unitaires (Mockito) | Web (MockMvc) | Integration (H2) | Total |
|---|---|---|---|---|
| payment | 10 | 8 | 1 | 19 |
| hotel | 8 | 7 | 1 | 16 |
| flight | 10 | 8 | 1 | 19 |
| **Total** | **28** | **23** | **3** | **54** |

- **Unitaires** : regles metier (creation, unicite, not-found, update, delete) avec repository mocke.
- **Web** : codes HTTP et contrat JSON (controller isole, service mocke).
- **Integration** : parcours CRUD complet sur une vraie base H2.

## 10. Execution et deploiement

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
cd payment-service; mvn spring-boot:run    # 8081
cd hotel-service;   mvn spring-boot:run    # 8082
cd flight-service;  mvn spring-boot:run    # 8083
```

- Swagger UI : `http://localhost:<port>/swagger-ui.html`
- Console H2 : `http://localhost:<port>/h2-console`
- Collection Postman : `postman/soa-microservices-v1.postman_collection.json`

## 11. Limites de la V1

- Bases en memoire : donnees perdues a l'arret.
- Aucune communication entre services, pas de coherence inter-domaines.
- Pas d'authentification / autorisation.
- Pas de pagination ni de filtrage (liste complete renvoyee).
- Pas de gestion de version d'API.

## 12. Perspectives (V2)

- API Gateway + communication inter-services (ex. reservation coordonnant hotel + vol + paiement).
- Gestion des reservations et des dates.
- Persistance PostgreSQL (via Docker Compose) et migrations (Flyway/Liquibase).
- Securite : Spring Security / JWT, roles.
- Observabilite : Spring Boot Actuator, logs structures, metriques.
- Conteneurisation Docker / orchestration.
- Pagination, filtrage, versionnement d'API.

## 13. Conclusion

La V1 livre trois microservices REST fonctionnels, testes et documentes, respectant strictement le
perimetre impose (une table par service). L'architecture en couches, la validation, la gestion
centralisee des erreurs et la couverture de tests constituent une base solide et extensible vers
une V2 orientee integration.

## 14. Annexes

- Collection Postman : `postman/soa-microservices-v1.postman_collection.json` (3 dossiers, 23 requetes).
- README par service : `payment-service/README.md`, `hotel-service/README.md`, `flight-service/README.md`.
- Diagrammes : `docs/uml/`.
