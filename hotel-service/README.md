# hotel-service

Microservice **hôtelier** : gestion des chambres. CRUD REST complet sur une seule table métier,
avec base H2 en mémoire.

| Caractéristique | Valeur |
|---|---|
| Domaine | Hôtellerie |
| Entité | `Chambre` |
| Table | `chambre` |
| Port | `8082` |
| Base | `jdbc:h2:mem:hoteldb` |
| Package | `com.demo.hotel` |

## Architecture

```mermaid
flowchart LR
    C["Client REST"] --> Ctl["ChambreController"]
    Ctl --> Svc["ChambreService"]
    Svc --> Repo["ChambreRepository"]
    Repo --> Ent["Chambre (JPA)"]
    Ent --> DB[("H2 hoteldb")]
```

## Endpoints

| Méthode | URL | Description | Codes |
|---|---|---|---|
| POST | `/api/chambres` | Ajouter une chambre | 201, 400 |
| GET | `/api/chambres` | Lister les chambres | 200 |
| GET | `/api/chambres/{id}` | Consulter une chambre | 200, 404 |
| PUT | `/api/chambres/{id}` | Modifier une chambre | 200, 400, 404 |
| DELETE | `/api/chambres/{id}` | Supprimer une chambre | 204, 404 |

**Règles métier** : `type` obligatoire ; `capacite` strictement positive ; `nombreDisponible >= 0`.
Aucune gestion de dates ni de réservations (V1). Pas de contrainte d'unicité, donc pas de `409`.

## Exemples

### Ajouter

```http
POST /api/chambres
Content-Type: application/json

{
  "type": "Double",
  "capacite": 2,
  "nombreDisponible": 5
}
```

```http
HTTP/1.1 201 Created
Location: /api/chambres/1

{ "id": 1, "type": "Double", "capacite": 2, "nombreDisponible": 5 }
```

### Lister / Consulter

```http
GET /api/chambres
GET /api/chambres/1
```

### Modifier

```http
PUT /api/chambres/1
Content-Type: application/json

{ "type": "Suite", "capacite": 4, "nombreDisponible": 2 }
```

### Supprimer

```http
DELETE /api/chambres/1
```

```http
HTTP/1.1 204 No Content
```

### Erreur — validation (400)

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Echec de la validation des donnees",
  "path": "/api/chambres",
  "details": {
    "type": "Le type est obligatoire",
    "capacite": "La capacite doit etre strictement positive",
    "nombreDisponible": "Le nombre disponible doit etre superieur ou egal a 0"
  }
}
```

### Erreur — introuvable (404)

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Aucune chambre trouvee avec l'id 999",
  "path": "/api/chambres/999"
}
```

## Démarrage

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
mvn spring-boot:run
# Swagger : http://localhost:8082/swagger-ui.html
# Console H2 : http://localhost:8082/h2-console  (JDBC: jdbc:h2:mem:hoteldb)
```

## Tests

```powershell
mvn test
```

| Classe de test | Type | Tests |
|---|---|---|
| `ChambreServiceTest` | Mockito | 8 |
| `ChambreControllerTest` | MockMvc | 7 |
| `ChambreIntegrationTest` | Spring Boot + H2 | 1 |
| **Total** | | **16** |

## Structure

```text
src/main/java/com/demo/hotel/
├── HotelApplication.java
├── controller/ChambreController.java
├── service/ChambreService.java
├── repository/ChambreRepository.java
├── entity/Chambre.java
├── dto/ChambreRequest.java
├── dto/ChambreResponse.java
├── exception/  (ResourceNotFound, ApiError, GlobalExceptionHandler)
└── config/OpenApiConfig.java
```

## Voir aussi

- [README racine](../README.md)
- [Architecture](../docs/architecture/architecture.md)
- [Collection Postman](../postman/soa-microservices-v1.postman_collection.json)
