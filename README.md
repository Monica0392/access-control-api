# Access Control API

Microservicio de validación de acceso NFC sobre la base **PostgreSQL `conjunto`** (modelo multi-conjunto).

## Stack

Java 21 · Spring Boot 3.5.16 · Gradle · Spring Web/Validation/Data JPA · Flyway · Springdoc · Actuator · JUnit 5 · Testcontainers

## Base de datos

| Parámetro | Valor por defecto |
|---|---|
| Host | `localhost:5432` |
| Database | `conjunto` |
| User | `monicamoncada` |
| Password | vacío (`DB_PASSWORD`) |

El API se alinea al esquema actual:

- `conjunto` (tenant)
- `torre` / `apartamento` / `cartera` → `estado_cartera`
- `residente` / `credencial_nfc`
- `zona` / `dispositivo` / `permiso_zona`
- `acceso` (`conjunto_id`, `credencial_id`, `dispositivo_id` NOT NULL)

Flyway usa `baseline-on-migrate` para no recrear tablas en la BD existente.

## Regla de negocio

`POST /api/v1/access/validate` con `{ "uid", "deviceId" }`:

1. Busca `credencial_nfc.uid_nfc`
2. Resuelve residente → apartamento → torre → **cartera** → estado
3. Busca `dispositivo.serial` → zona
4. `authorized=true` solo si cartera = `PAGADO` y `permiso_zona.permitido`
5. Registra en `acceso` cuando existen conjunto + credencial + dispositivo (exigido por el esquema)

## CRUD / API para el frontend (`/api/v1`)

Respuestas paginadas: `{ content, totalElements, totalPages, page, size }`.

| Recurso | Endpoints |
|---|---|
| Conjuntos | `GET/POST /conjuntos`, `GET/PUT/DELETE /conjuntos/{id}` |
| Torres | `GET/POST /torres`, `GET/PUT/DELETE /torres/{id}` |
| Apartamentos | `GET/POST /apartamentos`, `GET/PUT/DELETE /apartamentos/{id}` |
| Carteras | `GET/POST /carteras`, `GET/PUT/DELETE /carteras/{id}` |
| Residentes | `GET/POST /residentes`, `GET/PUT/DELETE /residentes/{id}` |
| Credenciales | `GET/POST /credenciales`, `GET/PUT/DELETE /credenciales/{id}`, `PATCH .../bloquear\|desbloquear` |
| Zonas | `GET/POST /zonas`, `GET/PUT/DELETE /zonas/{id}` |
| Dispositivos | `GET/POST /dispositivos`, `GET/PUT/DELETE /dispositivos/{id}` |
| Permisos zona | `GET/POST /permisos-zona`, `GET/PUT/DELETE /permisos-zona/{id}` |
| Estados cartera | `GET/POST /estados-cartera`, `GET/PUT/DELETE /estados-cartera/{id}` |
| Accesos | `GET/POST /accesos`, `GET/PUT/DELETE /accesos/{id}` |
| Historial | `GET /historial` |
| Usuarios | `GET/POST /usuarios`, `GET/PUT/DELETE /usuarios/{id}` |
| Auth | `POST /auth/login` |
| Dashboard | `GET /dashboard/stats` |
| Validación NFC | `POST /access/validate` |

Los DTOs se alinean al contrato del front (camelCase, `estado` ACTIVO/INACTIVO, cartera AL_DIA/MORA/PREJURIDICO).

## Arranque

```bash
cd ~/access-control-api
./gradlew bootRun
```

- Swagger: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

```bash
curl -s -X POST http://localhost:8080/api/v1/access/validate \
  -H 'Content-Type: application/json' \
  -d '{"uid":"04A1B2C3D4E5F6","deviceId":"GYM-001"}'
```

## Pruebas

```bash
./gradlew test
```
