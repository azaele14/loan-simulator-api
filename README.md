# Loan Simulator API

API REST para simulación de créditos con tablas de amortización generadas en PostgreSQL, cálculo de CAT y catálogos configurables vía endpoints.

## Stack

| Componente | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 3.3.x |
| PostgreSQL | 16 |
| Flyway | (incluido en Boot 3) |
| JWT (jjwt) | 0.12.6 |
| Swagger UI | springdoc 2.5.0 |

---

## Ejecutar el proyecto

Las credenciales de la base de datos y la clave JWT están cifradas con `{cipher}` de Spring Cloud en `application.yml`. La llave `ENCRYPT_KEY` no está en el repositorio.

**Sin la llave (perfil `dev`):** copia el archivo de ejemplo, cambia los valores y usa el perfil `dev`.

```bash
cp .env.example .env
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Con la llave:** pon en `.env` la llave y las mismas credenciales que están cifradas, y ejecuta `mvn spring-boot:run` sin perfil.

**Para cifrar un valor nuevo:**

```bash
export ENCRYPT_KEY=tu-llave
mvn -q test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java \
  -Dexec.classpathScope=test \
  -Dexec.mainClass=com.loansimulator.api.herramientas.CifrarValor \
  -Dexec.args="valor-a-cifrar"
```

PostgreSQL solo toma el usuario y la contraseña la primera vez que crea la base. Si ya tenías el contenedor, bórralo con `docker compose down -v`. Eso elimina los datos locales, y Flyway vuelve a crear las tablas.

La base `loan_simulator_db` queda en `localhost:5432`.

Flyway aplica las migraciones automáticamente al iniciar:

| Migración | Contenido |
|---|---|
| `V1__init_schema.sql` | Tablas: periodicidades, tasas_autorizadas, usuarios, simulaciones, tabla_amortizacion |
| `V2__functions_amortizacion.sql` | Función PL/pgSQL `generar_tabla_amortizacion` |
| `V3__seed_data.sql` | Datos iniciales + usuario admin |
| `V4__comision_apertura.sql` | Columna `comision_apertura` en simulaciones |

---

## Pruebas

```bash
mvn test
```

Necesitas Docker: las pruebas levantan un PostgreSQL temporal con Testcontainers.

---

## Swagger UI

```
http://localhost:8080/swagger-ui.html
```

---

## Autenticación

Todos los endpoints (excepto `/api/auth/login`) requieren token JWT en el header:

```
Authorization: Bearer <token>
```

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin123!"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin"
}
```

---

## Endpoints

### Catálogo de Periodicidades — `/api/periodicidades`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/periodicidades` | Listar activas |
| GET | `/api/periodicidades/todas` | Listar todas |
| GET | `/api/periodicidades/{id}` | Obtener por ID |
| POST | `/api/periodicidades` | Crear |
| PUT | `/api/periodicidades/{id}` | Actualizar |
| PATCH | `/api/periodicidades/{id}/desactivar` | Desactivar |
| PATCH | `/api/periodicidades/{id}/activar` | Activar |

**Periodicidades seed:**

| Código | Descripción | Períodos/año |
|---|---|---|
| DIARIA | Diaria | 365 |
| SEMANAL | Semanal | 52 |
| QUINCENAL | Quincenal | 24 |
| MENSUAL | Mensual | 12 |
| BIMESTRAL | Bimestral | 6 |
| TRIMESTRAL | Trimestral | 4 |
| SEMESTRAL | Semestral | 2 |
| ANUAL | Anual | 1 |

---

### Catálogo de Tasas — `/api/tasas`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/tasas` | Listar activas |
| GET | `/api/tasas/todas` | Listar todas |
| GET | `/api/tasas/{id}` | Obtener por ID |
| POST | `/api/tasas` | Crear (tasa como fracción decimal) |
| PUT | `/api/tasas/{id}` | Actualizar |
| PATCH | `/api/tasas/{id}/desactivar` | Desactivar |
| PATCH | `/api/tasas/{id}/activar` | Activar |

> La tasa se envía como fracción decimal. Ej: `0.0980` = 9.80% TEA.

---

### Simulador — `/api/simulaciones`

#### Crear simulación

```http
POST /api/simulaciones
Authorization: Bearer <token>
Content-Type: application/json

{
  "monto": 50000.00,
  "tasaId": 4,
  "periodicidadId": 4,
  "numPeriodos": 12,
  "metodo": "FRANCES",
  "comisionApertura": 500.00
}
```

**Campos:**

| Campo | Tipo | Descripción |
|---|---|---|
| `monto` | decimal | Monto del préstamo |
| `tasaId` | long | ID de tasa autorizada (TEA) |
| `periodicidadId` | long | ID de periodicidad |
| `numPeriodos` | int | Número de pagos (1-600) |
| `metodo` | enum | `FRANCES` o `ALEMAN` |
| `comisionApertura` | decimal | Opcional. Afecta el CAT |

**Response (resumen):**
```json
{
  "simulacionId": 1,
  "monto": 50000.00,
  "metodoCodigo": "FRANCES",
  "metodoDescripcion": "Francés - Cuota Fija",
  "tasaTea": 0.0980,
  "tasaTeaPorcentaje": 9.8000,
  "periodicidadCodigo": "MENSUAL",
  "numPeriodos": 12,
  "catPorcentaje": 10.2341,
  "totalPagado": 52754.34,
  "totalInteres": 2754.34,
  "totalCapital": 50000.00,
  "tablaAmortizacion": [
    {
      "numeroPeriodo": 1,
      "saldoInicial": 50000.000000,
      "cuota": 4396.20,
      "interes": 392.30,
      "capital": 4003.90,
      "saldoFinal": 45996.10
    },
    ...
  ]
}
```

#### Obtener simulación

```http
GET /api/simulaciones/{id}
Authorization: Bearer <token>
```

---

## Lógica de negocio

### Conversión de tasa

TEA → tasa periódica mediante la fórmula de capitalización compuesta:

```
r_periodica = (1 + TEA)^(1 / periodos_por_año) - 1
```

### Método Francés
- Cuota fija: `C = PV × r / (1 − (1+r)^−n)`
- Interés decreciente, capital creciente.

### Método Alemán
- Capital fijo: `K = PV / n`
- Cuota decreciente = capital fijo + interés sobre saldo.

### CAT (Costo Anual Total)
Calculado en Java mediante IRR (Newton-Raphson):

```
PV = Σ [Cuota_t / (1 + r)^t]  →  despejar r  →  CAT = (1 + r)^n - 1
```

Cuando hay comisión de apertura, el monto neto se reduce y el CAT resultante es mayor que la TEA.

---

## Estructura del proyecto

```
loan-simulator-api/
├── docker-compose.yml
├── pom.xml
└── src/main/
    ├── java/com/loansimulator/api/
    │   ├── config/          # SecurityConfig, OpenApiConfig
    │   ├── controller/      # Auth, Periodicidad, Tasa, Simulador
    │   ├── dto/             # request/ y response/
    │   ├── entity/          # JPA entities
    │   ├── exception/       # GlobalExceptionHandler, excepciones
    │   ├── model/           # MetodoAmortizacion (enum)
    │   ├── repository/      # Spring Data JPA repositories
    │   ├── security/        # JwtUtil, JwtAuthenticationFilter, UserDetailsService
    │   └── service/         # PeriodicidadService, TasaService, SimuladorService, CatCalculatorService
    └── resources/
        ├── application.yml
        └── db/migration/
            ├── V1__init_schema.sql
            ├── V2__functions_amortizacion.sql
            ├── V3__seed_data.sql
            └── V4__comision_apertura.sql
```
