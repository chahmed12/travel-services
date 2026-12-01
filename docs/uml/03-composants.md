# Diagramme de composants

Le diagramme est detaille pour **payment-service**. Les deux autres services suivent une
structure **strictement identique** (seuls les noms changent : Chambre / Vol).

## Composants de payment-service

```mermaid
flowchart TD
    subgraph controller_pkg["controller"]
        CC["CompteController"]
    end

    subgraph service_pkg["service"]
        CS["CompteService"]
    end

    subgraph repository_pkg["repository"]
        CR["CompteRepository (interface)"]
    end

    subgraph entity_pkg["entity"]
        CE["Compte"]
    end

    subgraph dto_pkg["dto"]
        REQ["CompteRequest"]
        RES["CompteResponse"]
    end

    subgraph exception_pkg["exception"]
        GEH["GlobalExceptionHandler"]
        AE["ApiError"]
    end

    subgraph config_pkg["config"]
        OAC["OpenApiConfig"]
    end

    CC -->|"appelle"| CS
    CC ..>|"recoit"| REQ
    CC ..>|"renvoie"| RES
    CS -->|"utilise"| CR
    CS -->|"cree / lit"| CE
    CR -->|"persiste"| CE
    GEH -.->|"intercepte les exceptions des"| CC
    GEH ..>|"produit"| AE
    OAC -.->|"documente"| CC
```

## Role de chaque composant

| Composant (package) | Role | Ne fait pas |
|---|---|---|
| `CompteController` (`controller`) | Routage HTTP, `@Valid`, codes 200/201/204 | pas de regle metier |
| `CompteService` (`service`) | Regles (unicite, not-found), transactions, mapping Entity↔DTO | pas de HTTP |
| `CompteRepository` (`repository`) | Acces donnees (`JpaRepository`, `existsByNumero`) | pas de metier |
| `Compte` (`entity`) | Mapping JPA vers la table `compte` | jamais expose directement |
| `CompteRequest` / `CompteResponse` (`dto`) | Contrat d'echange REST | pas d'annotations JPA |
| `GlobalExceptionHandler` / `ApiError` (`exception`) | Conversion exception → reponse HTTP coherente | — |
| `OpenApiConfig` (`config`) | Metadonnees Swagger | — |

## Correspondance composants → fichiers

```text
controller/CompteController.java
service/CompteService.java
repository/CompteRepository.java
entity/Compte.java
dto/CompteRequest.java, dto/CompteResponse.java
exception/GlobalExceptionHandler.java, exception/ApiError.java,
exception/ResourceNotFoundException.java, exception/DuplicateResourceException.java
config/OpenApiConfig.java
```
