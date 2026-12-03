# Programacion_Movil_2026

Se trabajara el Proyecto de Programación Móvil (**Smart-Travel Sync — Grupo 05, Tarea 16**).

## Estructura del repositorio

- `Grupo_05_Tarea_16_Ejercicio_01/` — Aplicación móvil Android (Java, Room/SQLite, Retrofit, Material 3).
- `smart-travel-api/` — WebService REST en Spring Boot 4.1.1 (Java 21, JPA, MySQL, Spring Security + JWT, Swagger UI).

## Cómo ejecutar el Backend (`smart-travel-api`)

1. Asegúrate de tener **Java 21** y **MySQL** en ejecución.
2. Ajusta `smart-travel-api/src/main/resources/application.yaml` según tu MySQL local (puerto `3306` o `3307`, usuario y contraseña). La base `smart_travel_sync`, las 8 tablas y los datos semilla se crean automáticamente al iniciar.
3. Ejecuta `smart-travel-api/iniciar_api.bat` (o corre `SmartTravelApiApplication` desde IntelliJ IDEA).
4. Swagger UI disponible en `http://localhost:8080/swagger-ui.html`.

## Cómo ejecutar la App Android (`Grupo_05_Tarea_16_Ejercicio_01`)

1. Abre `Grupo_05_Tarea_16_Ejercicio_01` en Android Studio (el archivo `local.properties` se genera automáticamente).
2. En el **emulador**, la URL por defecto `http://10.0.2.2:8080/` apunta directo al backend de tu PC. En **celular físico**, cambia la URL desde el ícono de engranaje en la pantalla de Login a `http://<IP-de-tu-PC>:8080/`.
3. **Usuarios de prueba**:
   - `agente1` / `1234` (Rol: `AGENTE`, Sucursal #1)
   - `admin` / `admin123` (Rol: `ADMIN`, Sucursal #2)
   - `turista1` / `1234` (Rol: `TURISTA`)

## Endpoints implementados

- `POST /api/login` — Autenticación y entrega de token JWT.
- `GET /api/sincronizacion` *(Bearer JWT)* — Descarga catálogos (`Hoteles`, `Sucursales`, `Vuelos`).
- `POST /api/sync-viajes` *(Bearer JWT)* — Recibe en lote `Turistas`, `Estancias`, `ViajesContratados` y `VuelosTurista` creados offline con validación remota.
