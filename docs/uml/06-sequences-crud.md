# Diagrammes de sequence — operations CRUD

Les diagrammes illustrent le parcours d'une requete a travers les couches pour **payment-service**
(`/api/comptes`). Le meme schema s'applique a Chambre et Vol (Vol inclut la verification d'unicite
comme Compte ; Chambre ne l'a pas).

## 1. Creer (POST) — succes 201, doublon 409, validation 400

```mermaid
sequenceDiagram
    actor U as Client
    participant C as CompteController
    participant S as CompteService
    participant R as CompteRepository
    participant DB as H2

    U->>C: POST /api/comptes {numero, solde}
    C->>C: @Valid CompteRequest
    alt validation echouee
        C-->>U: 400 Bad Request (ApiError.details)
    else validation OK
        C->>S: create(request)
        S->>R: existsByNumero(numero)
        R-->>S: boolean
        alt numero deja present
            S-->>C: DuplicateResourceException
            C-->>U: 409 Conflict
        else numero libre
            S->>R: save(compte)
            R->>DB: INSERT
            DB-->>R: id genere
            R-->>S: Compte
            S-->>C: CompteResponse
            C-->>U: 201 Created + Location
        end
    end
```

## 2. Lister (GET /api/comptes) — 200

```mermaid
sequenceDiagram
    actor U as Client
    participant C as CompteController
    participant S as CompteService
    participant R as CompteRepository
    participant DB as H2

    U->>C: GET /api/comptes
    C->>S: findAll()
    S->>R: findAll()
    R->>DB: SELECT * FROM compte
    DB-->>R: lignes
    R-->>S: List<Compte>
    S-->>C: List<CompteResponse>
    C-->>U: 200 OK (JSON)
```

## 3. Consulter par id (GET /api/comptes/{id}) — 200 / 404

```mermaid
sequenceDiagram
    actor U as Client
    participant C as CompteController
    participant S as CompteService
    participant R as CompteRepository

    U->>C: GET /api/comptes/{id}
    C->>S: findById(id)
    S->>R: findById(id)
    alt trouve
        R-->>S: Optional.of(Compte)
        S-->>C: CompteResponse
        C-->>U: 200 OK
    else absent
        R-->>S: Optional.empty()
        S-->>C: ResourceNotFoundException
        C-->>U: 404 Not Found
    end
```

## 4. Modifier (PUT /api/comptes/{id}) — 200 / 404 / 409 / 400

```mermaid
sequenceDiagram
    actor U as Client
    participant C as CompteController
    participant S as CompteService
    participant R as CompteRepository
    participant DB as H2

    U->>C: PUT /api/comptes/{id} {numero, solde}
    C->>C: @Valid
    C->>S: update(id, request)
    S->>R: findById(id)
    alt absent
        R-->>S: Optional.empty()
        S-->>C: ResourceNotFoundException
        C-->>U: 404 Not Found
    else present
        S->>R: existsByNumeroAndIdNot(numero, id)
        alt numero pris par un autre
            R-->>S: true
            S-->>C: DuplicateResourceException
            C-->>U: 409 Conflict
        else libre
            S->>S: applique les champs
            S->>R: save(compte)
            R->>DB: UPDATE
            DB-->>R: ok
            S-->>C: CompteResponse
            C-->>U: 200 OK
        end
    end
```

## 5. Supprimer (DELETE /api/comptes/{id}) — 204 / 404

```mermaid
sequenceDiagram
    actor U as Client
    participant C as CompteController
    participant S as CompteService
    participant R as CompteRepository
    participant DB as H2

    U->>C: DELETE /api/comptes/{id}
    C->>S: delete(id)
    S->>R: findById(id)
    alt absent
        R-->>S: Optional.empty()
        S-->>C: ResourceNotFoundException
        C-->>U: 404 Not Found
    else present
        S->>R: delete(compte)
        R->>DB: DELETE
        DB-->>R: ok
        S-->>C: void
        C-->>U: 204 No Content
    end
```

## Gestion centralisee des erreurs

Toutes les exceptions (`ResourceNotFoundException`, `DuplicateResourceException`,
`MethodArgumentNotValidException`, `Exception`) sont interceptees par `GlobalExceptionHandler`
(`@RestControllerAdvice`) qui produit un objet `ApiError` unique :

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Un compte avec le numero 'ACC-0001' existe deja",
  "path": "/api/comptes"
}
```
