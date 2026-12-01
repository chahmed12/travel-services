# payment-service

Microservice de **paiement** : gestion des comptes. CRUD REST complet sur une seule table métier,
avec base H2 en mémoire.

| Caractéristique | Valeur |
|---|---|
| Domaine | Paiement |
| Entité | `Compte` |
| Table | `compte` |
| Port | `8081` |
| Base | `jdbc:h2:mem:paymentdb` |
| Package | `com.demo.payment` |

## Architecture

```mermaid
flowchart LR
    C["Client REST"] --> Ctl["CompteController"]
    Ctl --> Svc["CompteService"]
    Svc --> Repo["CompteRepository"]
    Repo --> Ent["Compte (JPA)"]
    Ent --> DB[("H2 paymentdb")]
```

## Endpoints

| Méthode | URL | Description | Codes |
|---|---|---|---|
| POST | `/api/comptes` | Créer un compte | 201, 400, 409 |
| GET | `/api/comptes` | Lister les comptes | 200 |
| GET | `/api/comptes/{id}` | Consulter un compte | 200, 404 |
| PUT | `/api/comptes/{id}` | Modifier un compte | 200, 400, 404, 409 |
| DELETE | `/api/comptes/{id}` | Supprimer un compte | 204, 404 |

**Règles métier** : `numero` obligatoire et unique (409 en cas de doublon) ;
`solde >= 0` (BigDecimal, précision 19 / échelle 2).

## Exemples

### Créer

```http
POST /api/comptes
Content-Type: application/json

{
  "numero": "ACC-0001",
  "solde": 1500.00
}
```

```http
HTTP/1.1 201 Created
Location: /api/comptes/1

{
  "id": 1,
  "numero": "ACC-0001",
  "solde": 1500.00
}
```

### Consulter

```http
GET /api/comptes/1
```

```json
{ "id": 1, "numero": "ACC-0001", "solde": 1500.00 }
```

### Modifier

```http
PUT /api/comptes/1
Content-Type: application/json

{ "numero": "ACC-0001", "solde": 350.50 }
```

### Supprimer

```http
DELETE /api/comptes/1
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
  "message": "Un compte avec le numero 'ACC-0001' existe deja",
  "path": "/api/comptes"
}
```

### Erreur — validation (400)

```json
{
  "timestamp": "2026-12-01T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Echec de la validation des donnees",
  "path": "/api/comptes",
  "details": {
    "numero": "Le numero est obligatoire",
    "solde": "Le solde doit etre superieur ou egal a 0"
  }
}
```

## Démarrage

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
mvn spring-boot:run
# Swagger : http://localhost:8081/swagger-ui.html
# Console H2 : http://localhost:8081/h2-console  (JDBC: jdbc:h2:mem:paymentdb, user sa, mot de passe vide)
```

## Tests

```powershell
mvn test
```

| Classe de test | Type | Tests |
|---|---|---|
| `CompteServiceTest` | Mockito | 10 |
| `CompteControllerTest` | MockMvc | 8 |
| `CompteIntegrationTest` | Spring Boot + H2 | 1 |
| **Total** | | **19** |

## Structure

```text
src/main/java/com/demo/payment/
├── PaymentApplication.java
├── controller/CompteController.java
├── service/CompteService.java
├── repository/CompteRepository.java
├── entity/Compte.java
├── dto/CompteRequest.java
├── dto/CompteResponse.java
├── exception/  (ResourceNotFound, Duplicate, ApiError, GlobalExceptionHandler)
└── config/OpenApiConfig.java
```

## Voir aussi

- [README racine](../README.md)
- [Architecture](../docs/architecture/architecture.md)
- [Collection Postman](../postman/soa-microservices-v1.postman_collection.json)
