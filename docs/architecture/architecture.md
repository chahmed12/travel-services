# Architecture — soa-microservices-v1

Ce document synthetise les choix d'architecture. Les diagrammes detailles sont dans `docs/uml/`.

## 1. Style architectural

- **Microservices REST** : 3 services autonomes, une entite metier par service.
- **Architecture en couches** dans chaque service :
  `Controller -> Service -> Repository -> Entity -> H2`.
- **Monorepo** : les services vivent dans un seul depot mais restent des projets Maven independants
  (build et execution separes).

## 2. Pourquoi des microservices ici

| Critere | Reponse dans le projet |
|---|---|
| Domaine metier isole | Paiement / Hotel / Vols, chacun avec sa table |
| Base de donnees dediee | 3 bases H2 distinctes (paymentdb, hoteldb, flightdb) |
| Deploiement independant | 3 JAR / 3 JVM / 3 ports |
| Contrat d'interface clair | API REST documentee (Swagger/OpenAPI) |

> **SOA vs microservices** : la SOA prone des services faiblement couples et a forte cohesion ;
> les microservices en sont une declinaison fine-grained. Ce projet illustre les deux : decoupage
> par domaine, autonomie et contrat REST.

## 3. Decisions structurantes

| Decision | Choix | Justification |
|---|---|---|
| Persistance | **H2 en memoire** | Conforme au cahier des charges, zero installation, console integree |
| ORM | Spring Data JPA + Hibernate | Standard Spring Boot, mapping automatique |
| DTO | **Request + Response separes** | Contrat clair, entite jamais exposee |
| Mapping | Manuel (dans le service) | Pedagogique, transparence totale (pas de magie) |
| Lombok | **Non** | Voir chaque ligne, code explicite |
| Validation | Jakarta Validation sur DTO | Echec valide avant d'entrer dans le service |
| Erreurs | `@RestControllerAdvice` + `ApiError` | Reponses coherentes sur tous les endpoints |
| Injection | Par constructeur | Dependances immuables et testables |
| Langue | Code EN, docs FR | Conventions Java + lisibilite pour le jury |

## 4. Contrats et codes HTTP

| Situation | Code |
|---|---|
| Lecture / mise a jour reussie | 200 |
| Creation reussie | 201 (+ `Location`) |
| Suppression reussie | 204 |
| Donnees invalides | 400 |
| Ressource absente | 404 |
| Violation d'unicite | 409 |

## 5. Isolation et perimetre

Aucune communication inter-services, aucune API Gateway, aucun broker, aucune saga, aucune
gestion de reservations/dates, aucune authentification complexe, aucune table supplementaire.
Ces elements sont des **perspectives V2** (voir `docs/rapport/rapport.md`, section Perspectives).

## 6. Documentation associee

- UML cas d'utilisation : `docs/uml/01-cas-utilisation.md`
- Architecture globale : `docs/uml/02-architecture-globale.md`
- Composants : `docs/uml/03-composants.md`
- Deploiement : `docs/uml/04-deploiement.md`
- Classes : `docs/uml/05-classes.md`
- Sequences CRUD : `docs/uml/06-sequences-crud.md`
- Tests API : `postman/soa-microservices-v1.postman_collection.json`
