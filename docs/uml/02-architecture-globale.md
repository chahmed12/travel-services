# Diagramme d'architecture globale

## Vue d'ensemble

Trois microservices **independants**, chacun avec sa propre base H2 et son propre port.
Aucune communication inter-services, aucune passerelle (perimetre V1 strict).

```mermaid
flowchart TB
    C[/"Client REST<br/>Postman / Swagger UI"/]

    subgraph PAY["payment-service :8081"]
        C1[CompteController] --> S1[CompteService]
        S1 --> R1[CompteRepository]
        R1 --> E1[(Table compte - H2 paymentdb)]
    end

    subgraph HOT["hotel-service :8082"]
        C2[ChambreController] --> S2[ChambreService]
        S2 --> R2[ChambreRepository]
        R2 --> E2[(Table chambre - H2 hoteldb)]
    end

    subgraph FLY["flight-service :8083"]
        C3[VolController] --> S3[VolService]
        S3 --> R3[VolRepository]
        R3 --> E3[(Table vol - H2 flightdb)]
    end

    C --> C1
    C --> C2
    C --> C3
```

## Architecture en couches (identique aux 3 services)

```text
Client REST
    |
    v
Controller  (HTTP, DTO, @Valid, codes de statut)
    |
    v
Service     (regles metier, transactions, exceptions metier)
    |
    v
Repository  (Spring Data JPA, requetes derivees)
    |
    v
Entity      (mapping JPA / Hibernate)
    |
    v
H2 Database (en memoire, une base par service)
```

## Principes appliques

| Principe | Mise en oeuvre |
|---|---|
| Autonomie des services | 3 projets Maven, 3 JVM, 3 bases, 3 ports |
| Faible couplage | aucun appel reseau entre services ; contrats REST isoles |
| Forte cohesion | une entite metier par service, packages par responsabilite |
| Separation des responsabilites | Controller / Service / Repository / Entity / DTO |
| Injection de dependances | constructeurs (pas de `@Autowired` sur champ) |
| Contrat d'erreur unique | `ApiError` + `@RestControllerAdvice` par service |

## Lien avec le code

- `payment-service/src/main/java/com/demo/payment/**`
- `hotel-service/src/main/java/com/demo/hotel/**`
- `flight-service/src/main/java/com/demo/flight/**`
- Ports et bases : `src/main/resources/application.properties` de chaque service.
