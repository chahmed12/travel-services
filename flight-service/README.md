# flight-service

Microservice **Vols** — gestion des vols. Une seule table metier : `vol`.

- **Port** : 8083
- **Base** : H2 memoire `jdbc:h2:mem:flightdb`
- **Package** : `com.demo.flight`

## Endpoints

| Methode | URL | Description | Codes |
|---|---|---|---|
| POST | `/api/vols` | Ajouter un vol | 201, 400, 409 |
| GET | `/api/vols` | Lister les vols | 200 |
| GET | `/api/vols/{id}` | Consulter un vol | 200, 404 |
| PUT | `/api/vols/{id}` | Modifier un vol | 200, 400, 404, 409 |
| DELETE | `/api/vols/{id}` | Supprimer un vol | 204, 404 |

Regles metier : `numero` obligatoire et unique ; `nombreSiegesDisponibles >= 0`.
Aucune gestion de dates ni de reservations (V1).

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

## Lancement

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
mvn spring-boot:run
# Swagger : http://localhost:8083/swagger-ui.html
# H2 console : http://localhost:8083/h2-console  (JDBC: jdbc:h2:mem:flightdb)
```

## Tests

```powershell
mvn test
```

- `VolServiceTest` (Mockito, 10 tests)
- `VolControllerTest` (MockMvc, 8 tests)
- `VolIntegrationTest` (Spring Boot + H2, 1 test)

## Structure

```text
src/main/java/com/demo/flight/
├── FlightApplication.java
├── controller/VolController.java
├── service/VolService.java
├── repository/VolRepository.java
├── entity/Vol.java
├── dto/VolRequest.java, VolResponse.java
├── exception/  (ResourceNotFound, Duplicate, ApiError, GlobalExceptionHandler)
└── config/OpenApiConfig.java
```
