# flight-service

Microservice **vols** : gestion des vols. CRUD REST complet sur une seule table métier,
avec base H2 en mémoire.

| Caractéristique | Valeur |
|---|---|
| Domaine | Transport aérien |
| Entité | `Vol` |
| Table | `vol` |
| Port | `8083` |
| Base | `jdbc:h2:mem:flightdb` |
| Package | `com.demo.flight` |

## Architecture

```mermaid
flowchart LR
    C["Client REST"] --> Ctl["VolController"]
    Ctl --> Svc["VolService"]
    Svc --> Repo["VolRepository"]
    Repo --> Ent["Vol (JPA)"]
    Ent --> DB[("H2 flightdb")]
```

## Endpoints

| Méthode | URL | Description | Codes |
|---|---|---|---|
| POST | `/api/vols` | Ajouter un vol | 201, 400, 409 |
| GET | `/api/vols` | Lister les vols | 200 |
| GET | `/api/vols/{id}` | Consulter un vol | 200, 404 |
| PUT | `/api/vols/{id}` | Modifier un vol | 200, 400, 404, 409 |
| DELETE | `/api/vols/{id}` | Supprimer un vol | 204, 404 |

**Règles métier** : `numero` obligatoire et unique (409 en cas de doublon) ;
`nombreSiegesDisponibles >= 0`. Aucune gestion de dates ni de réservations (V1).

## Exemples

### Ajouter

```http
POST /api/vols
Content-Type: application/json

{
  "numero": "AF-1234",
  "nombreSiegesDisponibles": 150
}
```

```http
HTTP/1.1 201 Created
Location: /api/vols/1

{ "id": 1, "numero": "AF-1234", "nombreSiegesDisponibles": 150 }
```

### Lister / Consulter

```http
GET /api/vols
GET /api/vols/1
```

### Modifier

```http
PUT /api/vols/1
Content-Type: application/json

{ "numero": "AF-1234", "nombreSiegesDisponibles": 90 }
```

### Supprimer

```http
DELETE /api/vols/1
```

```http
HTTP/1.1 204 No Content
```

### Erreur — doublon (409)

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Un vol avec le numero 'AF-1234' existe deja",
  "path": "/api/vols"
}
```

### Erreur — validation (400)

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Echec de la validation des donnees",
  "path": "/api/vols",
  "details": {
    "numero": "Le numero est obligatoire",
    "nombreSiegesDisponibles": "Le nombre de sieges disponibles doit etre superieur ou egal a 0"
  }
}
```

## Démarrage

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
mvn spring-boot:run
# Swagger : http://localhost:8083/swagger-ui.html
# Console H2 : http://localhost:8083/h2-console  (JDBC: jdbc:h2:mem:flightdb)
```

## Tests

```powershell
mvn test
```

| Classe de test | Type | Tests |
|---|---|---|
| `VolServiceTest` | Mockito | 10 |
| `VolControllerTest` | MockMvc | 8 |
| `VolIntegrationTest` | Spring Boot + H2 | 1 |
| **Total** | | **19** |

## Structure

```text
src/main/java/com/demo/flight/
├── FlightApplication.java
├── controller/VolController.java
├── service/VolService.java
├── repository/VolRepository.java
├── entity/Vol.java
├── dto/VolRequest.java
├── dto/VolResponse.java
├── exception/  (ResourceNotFound, Duplicate, ApiError, GlobalExceptionHandler)
└── config/OpenApiConfig.java
```

## Voir aussi

- [README racine](../README.md)
- [Architecture](../docs/architecture/architecture.md)
- [Collection Postman](../postman/soa-microservices-v1.postman_collection.json)
