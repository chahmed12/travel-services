# Diagramme de cas d'utilisation

## Acteur

- **Client / Administrateur** : toute application ou personne qui consomme l'API REST
  (Postman, Swagger UI, futur front-end). Il dispose des droits CRUD complets en V1.

> Chaque cas d'utilisation correspond **exactement** à un endpoint REST de la collection Postman.

## Diagramme (Mermaid)

```mermaid
flowchart LR
    A([Client / Administrateur])

    subgraph PAY[Payment Service - Comptes]
        P1[Creer un compte]
        P2[Consulter un compte]
        P3[Lister les comptes]
        P4[Modifier un compte]
        P5[Supprimer un compte]
    end

    subgraph HOT[Hotel Service - Chambres]
        H1[Ajouter une chambre]
        H2[Consulter une chambre]
        H3[Lister les chambres]
        H4[Modifier une chambre]
        H5[Supprimer une chambre]
    end

    subgraph FLY[Flight Service - Vols]
        F1[Ajouter un vol]
        F2[Consulter un vol]
        F3[Lister les vols]
        F4[Modifier un vol]
        F5[Supprimer un vol]
    end

    A --> P1 & P2 & P3 & P4 & P5
    A --> H1 & H2 & H3 & H4 & H5
    A --> F1 & F2 & F3 & F4 & F5
```

## Correspondance cas d'utilisation → implementation

| Cas d'utilisation | Endpoint | Methode | Code nominal |
|---|---|---|---|
| Creer un compte | `/api/comptes` | POST | 201 |
| Consulter un compte | `/api/comptes/{id}` | GET | 200 |
| Lister les comptes | `/api/comptes` | GET | 200 |
| Modifier un compte | `/api/comptes/{id}` | PUT | 200 |
| Supprimer un compte | `/api/comptes/{id}` | DELETE | 204 |
| (idem Chambre) | `/api/chambres[/{id}]` | POST/GET/PUT/DELETE | 201/200/200/204 |
| (idem Vol) | `/api/vols[/{id}]` | POST/GET/PUT/DELETE | 201/200/200/204 |

Les cas d'echec (validation, absence, doublon) sont traites par le `@RestControllerAdvice`
(400 / 404 / 409) — voir le diagramme de sequences.

## Interpretation

- Le cas d'utilisation **Detruire un compte** ne supprime que la ligne `compte` : aucune cascade
  (il n'y a qu'une table par service en V1).
- Les cas **Compte** et **Vol** incluent la regle d'unicite du `numero` (409), absente pour **Chambre**.
