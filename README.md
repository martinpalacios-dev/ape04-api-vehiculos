# API Java de vehículos (APE 04)

Servicio REST de vehículos y reservas con autenticación OAuth y JWT. Forma parte del sistema multicanal de la Guía Práctica 4: NGINX balancea dos instancias de esta API (peso 3:1), la API de ventas en FastAPI consume sus reservas y el servicio de notificaciones recibe los avisos.

## Requisitos
- Java 17 o superior.
- Maven (se incluye el wrapper `mvnw`).
- MySQL o MariaDB (XAMPP) con el esquema `venta_vehiculos` y las tablas `vehiculos`, `reservas` y `usuarios_api` ya creadas (`ddl-auto=validate`).
- NGINX para el balanceo (carpeta `nginx/`).

## Configuración
1. Copia `src/main/resources/application-local.properties.example` como `application-local.properties` y reemplaza los valores `COLOCA_...`. Ese archivo no se sube a Git.
2. `application.properties` no contiene secretos: define puerto, base de datos y URL del servicio de notificaciones.
3. `app.security.ventas-key` debe coincidir con `VENTAS_SERVICE_KEY` de la API de ventas, y `servicios.notificaciones.key` con la clave del servicio de notificaciones.

## Compilación
```bash
./mvnw clean package -DskipTests
```

## Ejecución (dos instancias)
```bash
java -jar target/venta-vehiculos-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=local --server.port=8092
java -jar target/venta-vehiculos-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=local --server.port=8093
```
Comprobación: `GET /actuator/health` en cada puerto debe devolver `UP`.

## NGINX (puerto 8090)
1. Copia `nginx/nginx.conf` a la carpeta `conf/` de NGINX.
2. Copia `nginx/auth_cliente.conf.example` como `conf/auth_cliente.conf` y reemplaza el valor del Basic.
3. Valida y arranca: `nginx -t` y luego `nginx`.

Reparte el tráfico de Java entre 8092 y 8093 (3:1), y enruta ventas a FastAPI (8000) y notificaciones a 8095.

## Puertos
| Componente | Puerto |
|---|---|
| NGINX | 8090 |
| API Java, instancia A | 8092 |
| API Java, instancia B | 8093 |
| API de ventas (FastAPI) | 8000 |
| Notificaciones | 8095 |

## Endpoints y roles
| Endpoint | Acceso |
|---|---|
| `POST /oauth/token` | Público (cliente OAuth) |
| `GET /api/identidad` | CONSULTA, OPERADOR, ADMIN |
| `GET /api/vehiculos`, `/{id}`, `/instancia` | CONSULTA, OPERADOR, ADMIN |
| `POST`, `PUT`, `PATCH /api/vehiculos` | OPERADOR, ADMIN |
| `DELETE /api/vehiculos/{id}` | ADMIN |
| `/api/reservas/**` y `/api/vehiculos/{id}/reservas` | Solo servicios, con `X-Service-Key` |
