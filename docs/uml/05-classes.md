# Diagrammes de classes

## 1. Modele metier (3 entites, 3 services)

```mermaid
classDiagram
    class Compte {
        -Long id
        -String numero
        -BigDecimal solde
        +getId()
        +getNumero()
        +getSolde()
    }
    class Chambre {
        -Long id
        -String type
        -Integer capacite
        -Integer nombreDisponible
        +getId()
        +getType()
        +getCapacite()
        +getNombreDisponible()
    }
    class Vol {
        -Long id
        -String numero
        -Integer nombreSiegesDisponibles
        +getId()
        +getNumero()
        +getNombreSiegesDisponibles()
    }
```

Regles portees par les DTO (validation) et le service :

| Entite | Contraintes |
|---|---|
| Compte | `numero` obligatoire + unique ; `solde` >= 0 (BigDecimal precision 19, scale 2) |
| Chambre | `type` obligatoire ; `capacite` strictement positive ; `nombreDisponible` >= 0 |
| Vol | `numero` obligatoire + unique ; `nombreSiegesDisponibles` >= 0 |

## 2. Couches pour Compte (representatif des 3 services)

```mermaid
classDiagram
    class CompteController {
        -CompteService service
        +create(CompteRequest) ResponseEntity
        +findAll() List~CompteResponse~
        +findById(Long) CompteResponse
        +update(Long, CompteRequest) CompteResponse
        +delete(Long) ResponseEntity
    }
    class CompteService {
        -CompteRepository repository
        +create(CompteRequest) CompteResponse
        +findAll() List~CompteResponse~
        +findById(Long) CompteResponse
        +update(Long, CompteRequest) CompteResponse
        +delete(Long)
        -getCompteOrThrow(Long) Compte
        -toResponse(Compte) CompteResponse
    }
    class CompteRepository {
        <<interface>>
        +existsByNumero(String) boolean
        +existsByNumeroAndIdNot(String, Long) boolean
    }
    class Compte {
        -Long id
        -String numero
        -BigDecimal solde
    }
    class CompteRequest {
        -String numero
        -BigDecimal solde
    }
    class CompteResponse {
        -Long id
        -String numero
        -BigDecimal solde
    }

    CompteController --> CompteService : injecte
    CompteController ..> CompteRequest : recoit
    CompteController ..> CompteResponse : renvoie
    CompteService --> CompteRepository : injecte
    CompteService --> Compte : manipule
    CompteService ..> CompteResponse : construit
    CompteRepository --> Compte : persiste
```

## Interpretation

- **Entity ≠ DTO** : `Compte` est l'objet persistant, `CompteRequest`/`CompteResponse` sont le contrat
  HTTP. Le service assure le mapping manuel (`toResponse`, creation depuis `Request`).
- **Repository = interface** : Spring Data genere l'implementation a l'execution. Les methodes
  `existsBy...` sont derivees du nom (pas de SQL ecrit a la main).
- **Controller ne connait pas l'Entity** : il ne manipule que les DTO.

## Correspondance avec le code

- `entity/Compte.java`, `dto/CompteRequest.java`, `dto/CompteResponse.java`
- `repository/CompteRepository.java`
- `service/CompteService.java`
- `controller/CompteController.java`
- Hotel : `Chambre*` — Flight : `Vol*` (meme structure ; le service Vol gere l'unicite comme Compte).
