# Diagramme de deploiement

## Vue physique

Chaque microservice est un **processus Java independant** (JV), embarquand un serveur **Tomcat**
et une base **H2 en memoire**. Les trois peuvent tourner sur la meme machine (ports distincts).

```mermaid
flowchart TB
    subgraph client["Poste client"]
        PM["Postman"]
        NAV["Navigateur - Swagger UI"]
    end

    subgraph host["Machine hote (developpement)"]
        subgraph jvm1["JVM - payment-service"]
            T1["Tomcat embarque :8081"] --> H2A[("H2 in-memory: paymentdb")]
        end
        subgraph jvm2["JVM - hotel-service"]
            T2["Tomcat embarque :8082"] --> H2B[("H2 in-memory: hoteldb")]
        end
        subgraph jvm3["JVM - flight-service"]
            T3["Tomcat embarque :8083"] --> H2C[("H2 in-memory: flightdb")]
        end
    end

    PM -->|"HTTP/JSON"| T1
    PM -->|"HTTP/JSON"| T2
    PM -->|"HTTP/JSON"| T3
    NAV -->|"HTTP"| T1
    NAV -->|"HTTP"| T2
    NAV -->|"HTTP"| T3
```

## Caracteristiques de deploiement

| Element | Detail |
|---|---|
| Artefact | un JAR executable par service (`target/*.jar`, Spring Boot repackage) |
| Serveur web | Tomcat embarque (grace a `spring-boot-starter-web`) |
| Processus | une JVM par service |
| Port | 8081 / 8082 / 8083 (`server.port`) |
| Base | H2 en memoire, detruite a l'arret de la JVM |
| Lancement | `mvn spring-boot:run` ou `java -jar target/<service>.jar` |

## Consequences

- Les donnees ne sont **pas persistantes** entre deux demarrages (H2 memoire) — suffisant pour la V1
  et les tests ; la persistance (PostgreSQL) est une **perspective V2**.
- L'isolation des bases est **logique** (une base par service), meme si tout tourne sur une machine :
  c'est le principe microservice applique a l'echelle d'un poste de developpement.
- En V2, chaque JVM pourrait etre deplacee dans son propre conteneur / serveur sans changer le code.
