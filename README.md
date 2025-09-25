# Bank Service - Challenge Java 2025

Proyecto minimal funcional en Java + Spring Boot que expone un CRUD para `BankAccount`,
maneja duplicados por `iban`, y contiene un endpoint que se auto-consume (`/api/accounts/{id}/selfcall`).

## Requisitos
- Java 11 JDK
- Maven 3.6+

## Build
```bash
./mvnw -DskipTests clean package
```

## Run (local)
```bash
java -jar target/bank-service-0.0.1-SNAPSHOT.jar
```

La aplicación corre en `http://localhost:8080`.

## Endpoints principales
- `POST /api/accounts` - crear cuenta
- `GET /api/accounts` - listar cuentas
- `GET /api/accounts/{id}` - obtener por id
- `PUT /api/accounts/{id}` - actualizar
- `DELETE /api/accounts/{id}` - eliminar
- `GET /api/accounts/{id}/selfcall` - endpoint que internamente llama a `GET /api/accounts/{id}`

## H2 Console
H2 Console disponible en `/h2-console` (config en application.yml).

## Swagger / OpenAPI
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Tests & Coverage
Para ejecutar tests y generar reporte JaCoCo:
```bash
./mvnw test
# Report: target/site/jacoco/index.html
```
