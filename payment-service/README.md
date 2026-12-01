# payment-service

Microservice **Paiement** — gestion des comptes. Une seule table metier : `compte`.

- **Port** : 8081
- **Base** : H2 memoire `jdbc:h2:mem:paymentdb`
- **Package** : `com.demo.payment`

## Endpoints

| Methode | URL | Description | Codes |
|---|---|---|---|
| POST | `/api/comptes` | Creer un compte | 201, 400, 409 |
| GET | `/api/comptes` | Lister les comptes | 200 |
| GET | `/api/comptes/{id}` | Consulter un compte | 200, 404 |
| PUT | `/api/comptes/{id}` | Modifier un compte | 200, 400, 404, 409 |
| DELETE | `/api/comptes/{id}` | Supprimer un compte | 204, 404 |

Regles metier : `numero` obligatoire et unique ; `solde >= 0` (BigDecimal, precision 19 / scale 2).

## Exemples

### Creer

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
  "details": { "numero": "Le numero est obligatoire", "solde": "Le solde doit etre superieur ou egal a 0" }
}
```

## Lancement

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot"
mvn spring-boot:run
# Swagger : http://localhost:8081/swagger-ui.html
# H2 console : http://localhost:8081/h2-console  (JDBC: jdbc:h2:mem:paymentdb, user sa, mdp vide)
```

## Tests

```powershell
mvn test
```

- `CompteServiceTest` (Mockito, 10 tests)
- `CompteControllerTest` (MockMvc, 8 tests)
- `CompteIntegrationTest` (Spring Boot + H2, 1 test)

## Structure

```text
src/main/java/com/demo/payment/
├── PaymentApplication.java
├── controller/CompteController.java
├── service/CompteService.java
├── repository/CompteRepository.java
├── entity/Compte.java
├── dto/CompteRequest.java, CompteResponse.java
├── exception/  (ResourceNotFound, Duplicate, ApiError, GlobalExceptionHandler)
└── config/OpenApiConfig.java
```
