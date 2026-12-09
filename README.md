# Smart-Travel Sync — Grupo 05

Proyecto de Programación Móvil, Tarea N.º 16.

Sistema de gestión turística con arquitectura Offline-First, almacenamiento local mediante Room y sincronización remota con un WebService REST desarrollado en Spring Boot.

## Tecnologías utilizadas

**Android:** Java, XML, Material Design, Room, SQLite, LiveData, RecyclerView, Retrofit, OkHttp y Gson.

**Backend:** Java 21, Spring Boot, Spring Security, JWT, Spring Data JPA, Hibernate, Maven, MySQL y Swagger/OpenAPI.

## Funcionalidades

- Autenticación local y remota.
- Registro y edición de turistas.
- Contratación de viajes sin conexión.
- Asignación de estancias hoteleras.
- Reserva de vuelos.
- Validación local y remota de fechas y plazas.
- Sincronización PUSH de registros pendientes.
- Sincronización PULL de catálogos.
- Indicadores visuales de sincronización.
- Prevención de duplicados mediante una tabla de equivalencias.
- Recuperación ante errores de conexión.

Los módulos de mapas y bitácora multimedia se encuentran sujetos a la integración del trabajo grupal.

## Configuración del backend

1. Instalar Java 21 y MySQL.
2. Abrir `smart-travel-api` en IntelliJ IDEA.
3. Configurar la conexión MySQL en `application.yaml`.
4. Ejecutar `SmartTravelApiApplication`.
5. Comprobar que Spring Boot se encuentre disponible en el puerto 8080.

Swagger UI:

http://localhost:8080/swagger-ui.html

Base de datos:

`smart_travel_sync`

## Configuración de Android

1. Abrir `Grupo_05_Tarea_16_Ejercicio_01` en Android Studio.
2. Sincronizar las dependencias de Gradle.
3. Ejecutar la aplicación en un emulador o dispositivo físico.
4. Configurar la URL del WebService desde la pantalla de inicio de sesión.

Emulador:

`http://10.0.2.2:8080/`

Dispositivo físico:

`http://IP_DE_LA_COMPUTADORA:8080/`

Para dispositivos físicos, el servidor y el celular deben encontrarse en una red que permita la comunicación entre ambos.

## Endpoints REST

| POST | `/api/login` | Autenticación mediante JWT. |
| GET | `/api/sincronizacion` | Descarga de catálogos. |
| POST | `/api/sync-viajes` | Sincronización de registros pendientes. |
| GET | `/api/sync-viajes/equivalencia/{idLocal}` | Consulta del identificador remoto de un viaje. |

## Estrategia de sincronización

Los registros se almacenan inicialmente en Room con estado pendiente.

Al sincronizar, Android envía los datos al servidor mediante JSON junto con un identificador de instalación.

Spring Boot utiliza la tabla `SyncRegistro` para relacionar los identificadores locales y remotos, permitiendo reconocer registros existentes y evitar duplicaciones durante los reintentos.

Después de recibir las confirmaciones correspondientes, Android actualiza los estados locales y descarga los catálogos del servidor.

## Scripts de base de datos

Los scripts se encuentran en `Grupo_05_Tarea_16_Ejercicio_01/docs/`.

- `schema_remoto_mysql.sql`: esquema completo de la base de datos.
- `migracion_uuid_mysql.sql`: asignación de identificadores iniciales para bases existentes.
- `seed_equivalencias.sql`: preparación de equivalencias iniciales de una instalación autorizada.
- `migracion_claves_foraneas.sql`: incorporación de relaciones a bases existentes creadas por Hibernate.

Las migraciones deben ejecutarse únicamente cuando corresponda, previa verificación de los registros existentes.

## Proyecto académico

Grupo 05 — Programación Móvil.

Desarrollado con fines educativos.