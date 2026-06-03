# Motor de Notificaciones y Alertas

Servicio para enviar notificaciones por email. Las notificaciones se disparan de dos formas:

- **En tiempo real**, cuando un sistema externo publica un evento en Kafka.
- **Programadas / reintentos**, mediante un proceso Batch que reprocesa lo que quedó pendiente o falló.

Cada notificación parte de una plantilla con marcadores `{{clave}}` que se rellenan con el payload.
Hay control de frecuencia por usuario (rate limiting con Redis), reintentos con backoff y traza de
cada intento.

## Arquitectura

Hexagonal, con las tres capas de siempre:

```
domain          → modelo y reglas de negocio puras (sin Spring ni JPA)
application      → casos de uso + puertos (interfaces in/out)
infrastructure   → adaptadores: REST, Kafka, Redis, JPA, Batch, email
```

La idea es que toda la logica de entrega viva en un único sitio (`NotificationDispatcher`), de esa manera el
API, el consumer del Kafka y el Batch se comportan igual y nadie cambia estados por su cuenta.
Para cambiar el Redis, el proveedor de email o la BBDD es cuestión de tocar un adapter, no el domain.

## Requisitos

- Java 17
- Maven (va incluido el wrapper `mvnw` / `mvnw.cmd`)
- Docker + Docker Compose para la infra

## Arrancar la aplicación

**Opción A — todo con Docker Compose (lo más cómodo):**

```bash
docker compose up --build
```

API en `http://localhost:8080`.

**Opción B — infra en Docker y la app en local:**

```bash
docker compose up -d postgres redis kafka
```

Kafka se publica al host por el puerto `29092`, así que hay que indicarlo al arrancar:

```bash
# Linux / macOS
KAFKA_BOOTSTRAP_SERVERS=localhost:29092 ./mvnw spring-boot:run

# Windows (PowerShell)
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:29092"; .\mvnw.cmd spring-boot:run
```

Postgre (`localhost:5432`) y Redis (`localhost:6379`) van con los puertos por defecto. La conexion
se ajusta con las variables `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`,
`REDIS_HOST`, `REDIS_PORT` y `KAFKA_BOOTSTRAP_SERVERS`.


## Arrancar Kafka y Redis (y Postgre)

```bash
docker compose up -d postgres redis kafka
```

- **Postgre**: `localhost:5432`, base `notifications`, user/pass `notifications`.
- **Redis**: `localhost:6379`.
- **Kafka** (KRaft, sin Zookeeper): `kafka:9092` dentro de la red Docker, `localhost:29092` desde el host.

El esquema y los datos iniciales (3 plantillas + 2 notificaciones) los crea el Flyway al arrancar
(`src/main/resources/db/migration`).

## Lanzar los tests

```bash
./mvnw test
```

No hace falta infra: la suite usa H2 en memoria, un rate limiter en memoria y un Kafka embebido.

## Ejecutar el Batch

El Job (`notificationsRetryJob`) recorre por chunks (10) las notificaciones elegibles e intenta enviarlas:

- `PENDING` cuya `scheduled_at` ya llego (o es nula).
- `FAILED` con `retry_count < 3` cuyo backoff ya venció.

Se lanza de dos maneras:

```bash
# manual
curl -X POST http://localhost:8080/api/batch/notifications/run
```

Devuelve `jobExecutionId` y estado; si ya hay una ejecución en marcha responde `409`. También se
lanza solo cada noche a las 02:00 (configurable con `notifications.batch.cron`).

## API y Swagger

Con la app levantada:

- Swagger UI → `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON → `http://localhost:8080/v3/api-docs`

| Método | Ruta                            | Qué hace                                       |
|--------|---------------------------------|------------------------------------------------|
| POST   | `/api/templates`                | Crear plantilla                                |
| GET    | `/api/templates`                | Listar plantillas (filtro `name`, paginación)  |
| POST   | `/api/notifications/send`       | Envío inmediato                                |
| POST   | `/api/notifications/schedule`   | Envío programado                               |
| GET    | `/api/notifications`            | Historial (filtros, orden y paginación)        |
| GET    | `/api/notifications/{id}/logs`  | Detalle + trazas de una notificación           |
| POST   | `/api/batch/notifications/run`  | Lanzar el Batch                                |

Ejemplo de envío inmediato:

```bash
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Content-Type: application/json" \
  -d '{
        "userId": 101,
        "email": "lucia@correo.com",
        "templateName": "PEDIDO_CONFIRMADO",
        "payload": { "nombreUsuario": "Lucia", "numeroPedido": "A-2031" }

      }'
```

Ojo con `/send`: procesa en el acto y la respuesta `202` devuelve el **estado resultante** (`SENT`
si todo va bien). Los errores van con su código: `400` si faltan claves del payload, `429` si se
supera el límite por hora, `404` si no existe la plantilla.

## Kafka

- Entrada: `notifications.send.requested`
- Salida: `notifications.result`

Evento de entrada:

```json
{
  "eventId": "3f9a1c7e-2b44-4d1a-9c10-8e7f0a2b5c31",
  "userId": 101,
  "email": "lucia@correo.com",
  "templateName": "PEDIDO_CONFIRMADO",
  "payload": { "nombreUsuario": "Lucia", "numeroPedido": "A-2031" },
  "scheduledAt": null

}
```

Si `scheduledAt` es nulo el envio es inmediato; si tiene valor, queda pendiente para el Batch. El
resultado (`SENT`, `FAILED` definitivo o `RATE_LIMITED`) se publica en el topic de salida.

## Reglas de negocio

- **Rate limiting** (Redis): 5 emails/usuario/hora. Clave `rate_limit:email:{userId}` con TTL 1h.
  Al pasarse → `RATE_LIMITED`, y eso no se reintenta.
- **Reintentos** con backoff: inmediato, +2 min, +8 min. Al tercer fallo → `FAILED` definitivo. El
  backoff se respeta vía `scheduled_at`, que el Batch mira para no reprocesar antes de tiempo.
- **Renderizado**: si el payload no trae todas las claves → `FAILED` sin intentar el envío.
- **Idempotencia**: un `eventId` repetido se ignora (tabla `processed_events`, el id es la PK).
- **Trazabilidad**: cada intento deja registro en `notification_logs`.

## Configuración

Los parámetros de negocio están en `NotificationProperties` (prefijo `notifications`):

```yaml
notifications:
  rate-limit:
    max-per-hour: 5
    window-seconds: 3600
  retry:
    max-attempts: 3
    base-delay-minutes: 2
    multiplier: 4
    chunk-size: 10
  email:
    failure-rate: 0.0   # >0 para simular fallos y ver el backoff en acción
```

El envio de email esta simulado (`SimulatedEmailSender`): escribe en el log en vez de hablar con un
SMTP. Como está detrás del puerto `EmailSender`, pasar a `JavaMailSender` no toca el resto.

## Tests

Hay tests unitarios para el dominio (`TemplateRendererTest`, `RetryPolicyTest`,
`NotificationDispatcherTest`) y de integración para la parte de infra: API REST con MockMvc,
consumo idempotente de Kafka (broker embebido) y la ejecución del Job Batch. Todo corre con
`./mvnw test` sin necesidad de levantar nada.
