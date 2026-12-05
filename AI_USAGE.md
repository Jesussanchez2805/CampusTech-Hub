# Registro de Auditoría y Uso de Inteligencia Artificial (`AI_USAGE.md`)

**Proyecto:** CampusTech Hub — Plataforma de Gestión de Talleres y Mentorías Técnicas  
**Stack:** Java 21, Spring Boot (Gradle), PostgreSQL, Spring Security + JWT (`iam-starter-kit`), Swagger OpenAPI, HTML5/CSS3/Vanilla JS  
**Metodología:** Flujo Git colaborativo (`main` <- `develop` <- ramas individuales)  

**Equipo:**
- **Jesus Sanchez** (`dev/jesus-sanchez`)
- **Juan Montoya** (`dev/juan-montoya`)

---

## 1. Lineamientos de Uso Responsable de IA
1. Todo código, configuración o documentación generada o asistida con IA es revisada, adaptada y validada manualmente antes de integrarse a `develop` mediante Pull Request.
2. Las reglas de negocio (cero registro público, control de acceso por roles `ADMIN`/`USER`, integridad transaccional `@Transactional` en cupos y manejo centralizado de errores HTTP) se verifican mediante compilación con Gradle, pruebas en Swagger UI y pruebas funcionales en el navegador.
3. No se incluyen credenciales reales ni secretos en prompts, commits o archivos de configuración versionados.

---

## 2. Bitácora Cronológica de Asistencia con IA

| # | Fecha | Fase | Colaborador | Modelo / Herramienta | Módulo / Archivos Intervenidos | Validación Técnica Aplicada |
|---|-------|------|-------------|----------------------|--------------------------------|-----------------------------|
| 1 | 2026-12-02 | Fase 0 - Planeación y Bootstrap | Equipo (Jesus Sanchez & Juan Montoya) | Gemini 4 Hydrogen (Antigravity) | `.gitignore`, `README.md`, `AI_USAGE.md`, carpetas base `/backend`, `/frontend`, `/database`, ramas `main`, `develop`, `dev/jesus-sanchez` | Verificación de estructura de ramas en Git/GitHub y ajuste de flujo a Gradle + PostgreSQL |
| 2 | 2026-12-02 | Fase 1 - Backend Base (Gradle + PostgreSQL + JPA) | Jesus Sanchez | Gemini 4 Hydrogen (Antigravity) | `/backend/build.gradle`, `settings.gradle`, `gradlew`, `application*.properties`, `model/*`, `repository/*`, `PasswordEncoderConfig.java`, `DataInitializer.java` | Compilación verificada con `.\gradlew.bat compileJava` (`BUILD SUCCESSFUL`) bajo target Java 21 |
| 3 | 2026-12-03 | Fase 1 - Frontend Shell & BD PostgreSQL | Juan Montoya | Integrado desde rama `dev/juan-montoya` | `/database/schema.sql`, `/frontend/index.html`, `styles.css`, `js/api.js`, `js/auth.js`, `js/app.js` | Validación sintáctica (`node --check`) y alineación de rutas/campos con API REST |
| 4 | 2026-12-02 | Fase 2 - Seguridad JWT (`iam-starter-kit`) | Jesus Sanchez | Gemini 4 Hydrogen (Antigravity) | `security/*`, `SecurityConfig.java`, `BusinessRuleException.java`, `dto/*`, `AuthService.java`, `UserService.java`, `AuthController.java`, `UserController.java`, `src/test/*` | Compilación y pruebas unitarias ejecutadas con `.\gradlew.bat test` (4/4 tests aprobados: `JwtServiceTest`, `UserServiceTest`) |
| 5 | 2026-12-03 | Fase 2 - Excepciones y Swagger OpenAPI | Juan Montoya | Integrado desde rama `dev/juan-montoya` | `ApiErrorResponse.java`, `DuplicateEnrollmentException.java`, `WorkshopFullException.java`, `GlobalExceptionHandler.java`, `OpenApiConfig.java`, `GlobalExceptionHandlerTest.java` | Validado con `.\gradlew.bat test` (`GlobalExceptionHandlerTest`: 6/6 aprobados) |
| 6 | 2026-12-03 | Fase 3 - Módulo Workshops | Jesus Sanchez | Gemini 4 Hydrogen (Antigravity) | `ResourceNotFoundException.java`, `dto/Workshop*`, `WorkshopService.java`, `WorkshopController.java`, `WorkshopServiceTest.java` | Compilación y pruebas unitarias ejecutadas con `.\gradlew.bat test` (12/12 tests aprobados: `JwtServiceTest` [2], `UserServiceTest` [2], `WorkshopServiceTest` [8]) |
| 7 | 2026-12-03 | Fase 3 - Módulo Enrollments | Juan Montoya | Integrado desde rama `dev/juan-montoya` | `EnrollmentResponse.java`, `WorkshopAttendeeResponse.java`, `EnrollmentService.java`, `EnrollmentController.java`, `EnrollmentServiceTest.java` | Validado con `.\gradlew.bat test` (`EnrollmentServiceTest`: 10/10 aprobados, bloqueo pesimista de cupos) |
| 8 | 2026-12-03 | Fase 4 - Frontend Rol USER e Integración | Jesus Sanchez | Gemini 4 Hydrogen (Antigravity) | `/frontend/js/workshops.js`, `/frontend/index.html`, `/frontend/styles.css`, `AuthController.java`, `UserController.java` | `node --check` sobre los 5 scripts JS + `.\gradlew.bat test` (28/28 tests aprobados) |
| 9 | 2026-12-03 | Fase 4 - Frontend Rol ADMIN | Juan Montoya | Integrado desde rama `dev/juan-montoya` | `/frontend/js/admin.js`, `/frontend/index.html`, `/frontend/js/app.js` | `node --check` y verificación de compatibilidad con DTOs `WorkshopResponse` y `WorkshopAttendeeResponse` |
| 10 | 2026-12-04 | Fase 5 - QA, Documentación y Release | Equipo (Jesus Sanchez & Juan Montoya) | Gemini 4 Hydrogen (Antigravity) | `database/schema.sql`, `SecurityAccessTest.java`, `GlobalExceptionHandler.java`, `EnrollmentController.java`, `README.md`, `AI_USAGE.md`, PRs -> `main` | `.\gradlew.bat clean build` (`BUILD SUCCESSFUL`, 33/33 tests aprobados), `node --check` en 5 scripts JS, manejo `400` en JSON/parámetros inválidos y descripción OpenAPI completa |
| 11 | 2026-12-04 | Mejora visual del cliente y datos de demostración | Jesus Sanchez (asistencia de Codex) | GPT-6 (Codex) | `frontend/index.html`, `frontend/styles.css`, `frontend/js/workshops.js`, `database/demo-workshops.sql`, `README.md`, `AI_USAGE.md` | Revisión estática de IDs del DOM, rutas ya consumidas por el cliente y esquema PostgreSQL; el script usa fechas relativas y evita duplicar títulos. No se ejecutó el frontend ni Gradle en esta asistencia. |
| 12 | 2026-12-04 | Guía de arquitectura y sustentación | Jesus Sanchez (asistencia de Codex) | GPT-6 (Codex) | `docs/GUIA_SUSTENTACION.md`, `README.md`, `AI_USAGE.md` | Revisión estática de rutas, roles, capas, cupos y respuestas HTTP descritas frente al código existente. |
| 13 | 2026-12-04 | Matriz de rúbrica y verificaciones pendientes | Jesus Sanchez (asistencia de Codex) | GPT-6 (Codex) | `docs/VERIFICACION_RUBRICA.md`, `README.md`, `AI_USAGE.md` | Contraste estático de los criterios con el código fuente y cálculo de puntos/porcentajes visibles; documenta límites de ejecución y seguimiento Git. |
| 14 | 2026-12-04 | Inicialización segura del administrador | Jesus Sanchez (asistencia de Codex) | GPT-6 (Codex) | `backend/src/main/java/com/campustech/hub/config/DataInitializer.java`, `docs/GUIA_SUSTENTACION.md`, `docs/VERIFICACION_RUBRICA.md`, `AI_USAGE.md` | Revisión estática: si no hay ADMIN y falta `APP_ADMIN_PASSWORD`, el inicio ahora falla explícitamente en vez de dejar la aplicación sin cuenta inicial. No se ejecutó Gradle porque este entorno no dispone de Java. |
| 15 | 2026-12-04 | Publicación de rama de cambios | Jesus Sanchez (asistencia de Codex) | GPT-6 (Codex) | `codex/frontend-rubrica`; commit `c06c748` | `git push -u origin codex/frontend-rubrica` confirmó la rama remota. PR hacia `develop` pendiente de autorización y creación. |

---

## 3. Prompts Oficiales por Fase

### Asistencia de Codex — Presentación del Frontend y Datos de Demostración (2026-12-04)
- **Solicitud:** “Ayúdame a hacer un frontend más dinámico y funcional, fácil de entender e intuitivo, sobrio pero que se vea de lujo; además toca agregar más datos a la base de datos. Analiza si el proyecto cumple con las rúbricas.”
- **Trabajo realizado:** se actualizó la presentación HTML/CSS sin cambiar los contratos REST existentes, se añadió un contador del catálogo basado en talleres PROGRAMADOS con cupos y se creó `database/demo-workshops.sql` con seis talleres técnicos. El SQL no inserta usuarios.
- **Validación aplicada:** inspección estática de los selectores utilizados por JavaScript, de la forma de respuesta `WorkshopResponse`, de la estructura `workshops` y de los pasos añadidos al README. La ejecución visual y las pruebas locales quedan pendientes para el equipo.

### Asistencia de Codex — Guía de Sustentación (2026-12-04)
- **Solicitud:** “Ayúdame a hacer lo que te pedí y lo que falta según las rúbricas.”
- **Trabajo realizado:** se añadió una guía para explicar el flujo de una inscripción, las capas del backend, las entidades, los roles, los errores HTTP, los módulos del frontend y una demostración paso a paso.
- **Validación aplicada:** contraste de cada explicación con los controladores, servicios, configuración de seguridad, DTOs y scripts del frontend del repositorio.

### Fase 0 — Planificación, División de Trabajo y Bootstrap Git
- **Responsable:** Jesus Sanchez & Juan Montoya
- **Herramienta / Modelo:** Gemini 4 Hydrogen (Antigravity)
- **Objetivo:** Definir fases de desarrollo desacopladas para 2 colaboradores, establecer estrategia de ramas sobre `develop` con commits ordenados en español y dejar inicializada la estructura base del repositorio para Gradle, PostgreSQL e `iam-starter-kit`.
- **Validación aplicada:** Commit inicial en `main`, creación de `develop`, creación de `dev/jesus-sanchez` y actualización de documentación a Gradle.

---

### Fase 1 — Cimientos Backend (Gradle + PostgreSQL + JPA) y Frontend Shell / BD

#### Prompt Fase 1 — Jesus Sanchez (Backend Gradle + PostgreSQL + JPA)
> Actúa como arquitecto Java 21 / Spring Boot. En la carpeta `/backend` del repositorio CampusTech-Hub, inicializa un proyecto Gradle (Groovy DSL: `build.gradle` y `settings.gradle` + Gradle Wrapper `gradlew`) con Spring Boot y Java 21.
> Dependencias obligatorias en `build.gradle`: `spring-boot-starter-web` / `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `org.postgresql:postgresql` (runtimeOnly), `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson` (0.12.x), `org.springdoc:springdoc-openapi-starter-webmvc-ui` y dependencias de test.
> Crea la estructura de paquetes: `config`, `controller`, `dto`, `exception`, `model`, `repository`, `security`, `service`.
> 1. Configura `src/main/resources/application.properties` para PostgreSQL usando variables de entorno (`DB_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET`, `JWT_EXPIRATION`) y crea `src/main/resources/application-example.properties` con la plantilla PostgreSQL (`jdbc:postgresql://localhost:5432/campustech_hub`).
> 2. En `model`, implementa entidades JPA con `@GeneratedValue(strategy = GenerationType.IDENTITY)` y restricciones (`nullable = false`, `unique = true`, `length`): `User`, `Workshop` y `Enrollment` (restricción única compuesta `user_id` + `workshop_id`).
> 3. En `repository`, crea interfaces `JpaRepository` con consultas derivadas y `@Query` JPQL: `findByEmail`, `existsByEmail`, `findByStatus`, `findByCategoryIgnoreCase`, `findByStatusAndCategoryIgnoreCase`, `existsByUserIdAndWorkshopId`, `countByWorkshopId`, `findByUserId`, `findByWorkshopId`, `findByUserIdAndWorkshopId`.
> 4. En `config`, crea `DataInitializer` (`CommandLineRunner`) usando inyección por constructor que verifique si existe un `ADMIN` por defecto y lo cree al iniciar usando `PasswordEncoder`.
> No uses `@Autowired` en atributos; usa solo inyección por constructor. Verifica compilación con `./gradlew compileJava`.

#### Prompt Fase 1 — Juan Montoya (Base PostgreSQL + Frontend Shell)
> Actúa como desarrollador Frontend Vanilla (HTML5, CSS3, ES6+ sin frameworks) y diseñador de bases de datos PostgreSQL.
> 1. En `/database/schema.sql`, crea el script DDL específico para PostgreSQL con tablas `users`, `workshops` y `enrollments`, usando `BIGINT GENERATED BY DEFAULT AS IDENTITY`, tipos `VARCHAR`, `TEXT`, `TIMESTAMP`, `INTEGER`, llaves foráneas con integridad referencial y restricción `UNIQUE (user_id, workshop_id)`.
> 2. En `/frontend`, crea la estructura modular: `index.html`, `styles.css`, `js/api.js`, `js/auth.js`, `js/app.js`.
> 3. En `js/api.js`, implementa un cliente `fetch` centralizado hacia `http://localhost:8080/api` enviando siempre `Content-Type: application/json` y `Authorization: Bearer <token>`, manejando `204 No Content`, limpiando sesión/alertando ante `401`/`403` y mostrando el campo `message` exacto ante `400`/`409`.
> 4. En `index.html`, `styles.css` y `js/auth.js`, diseña una interfaz académica limpia con vista de Login (`POST /api/auth/login`), almacenamiento en `localStorage`, barra superior dinámica por rol y botón "Cerrar sesión".

---

### Fase 2 — Seguridad JWT (`iam-starter-kit`), Excepciones Globales y Swagger

#### Prompt Fase 2 — Jesus Sanchez (Seguridad JWT desde `iam-starter-kit`)
> Sobre el código base en `develop` dentro de `/backend` (Gradle), implementa la seguridad Stateless con Spring Security + JWT adaptando la arquitectura del repositorio `iam-starter-kit` (https://github.com/CRISTIAN7712/iam-starter-kit) al dominio de CampusTech Hub.
> 1. En `security`: `JwtService`, `JwtAuthenticationFilter` (`OncePerRequestFilter`) y `CustomUserDetailsService` con autoridades `ROLE_ADMIN` / `ROLE_USER`.
> 2. En `config/SecurityConfig`: `@Bean BCryptPasswordEncoder`, `@Bean AuthenticationProvider`, `@Bean AuthenticationManager`, `@Bean CorsConfigurationSource` (`http://localhost:5500`, `http://127.0.0.1:5500`, `http://localhost:3000`) y `SecurityFilterChain` Stateless con acceso público únicamente a `POST /api/auth/login`, `/v3/api-docs/**`, `/swagger-ui/**` y `/swagger-ui.html`.
> 3. En `dto`, crea `record` Java 21 con Bean Validation: `LoginRequest`, `LoginResponse`, `CreateUserRequest`, `UserResponse`.
> 4. Implementa `AuthService` + `AuthController` (`POST /api/auth/login` -> `200 OK`) y `UserService` + `UserController` (`POST /api/users` -> `201 Created`, exclusivo para `ROLE_ADMIN`; cero registro público).

#### Prompt Fase 2 — Juan Montoya (Excepciones `@RestControllerAdvice` y Swagger OpenAPI)
> Sobre el código base en `develop` dentro de `/backend` (Gradle), implementa el manejo global de excepciones y la documentación Swagger OpenAPI.
> 1. En `exception`, crea `ResourceNotFoundException` (`404`), `BusinessRuleException` / `WorkshopFullException` / `DuplicateEnrollmentException` (`409`), `ApiErrorResponse` (`record` con `timestamp`, `status`, `error`, `message`, `path`) y `GlobalExceptionHandler` (`@RestControllerAdvice`) manejando `400`, `401`, `403`, `404`, `409` y `500` sin filtrar stack traces.
> 2. En `config/OpenApiConfig`, declara el `@Bean OpenAPI` con esquema de seguridad Bearer JWT para probar endpoints desde `/swagger-ui.html`.
> 3. Documenta `AuthController` y `UserController` con `@Tag`, `@Operation` y `@ApiResponses`.

---

### Fase 3 — Lógica de Negocio (`Workshops` y `Enrollments`)

#### Prompt Fase 3 — Jesus Sanchez (Módulo Workshops)
> En `/backend` (Gradle), implementa el módulo completo de Talleres (`Workshop`) usando Java 21 `record` DTOs, inyección por constructor y documentación Swagger (`@Tag`, `@Operation`, `@ApiResponses`): `WorkshopRequest`, `WorkshopStatusRequest`, `WorkshopResponse`, `WorkshopService` (estado inicial `PROGRAMADO`, filtros por `status` y/o `category`, cálculo de `occupiedSpots` y `availableSpots` en tiempo real, `@Transactional`) y `WorkshopController` (`/api/workshops`: `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `PATCH /{id}/status`).

#### Prompt Fase 3 — Juan Montoya (Módulo Enrollments)
> En `/backend` (Gradle), implementa el módulo completo de Inscripciones y Cupos (`Enrollment`) usando Java 21 `record` DTOs, inyección por constructor y documentación Swagger: `EnrollmentResponse`, `WorkshopAttendeeResponse`, `EnrollmentService` (`@Transactional` validando existencia, estado `PROGRAMADO`, cupo disponible y no duplicidad; cancelación solo si `PROGRAMADO`) y `EnrollmentController` (`POST /api/workshops/{workshopId}/enroll`, `GET /api/enrollments/my`, `DELETE /api/workshops/{workshopId}/enroll`, `GET /api/workshops/{workshopId}/enrollments`).

---

### Fase 4 — Integración Frontend Completa por Roles

#### Prompt Fase 4 — Jesus Sanchez (Frontend Rol USER)
> En `/frontend`, implementa `js/workshops.js` (conectado en `index.html`, `js/app.js` y `styles.css`) para el rol `USER`: catálogo con filtros por estado y categoría, visualización en tiempo real de cupos, botón "Inscribirme" habilitado solo si `PROGRAMADO` y hay cupos disponibles sin estar inscrito, y sección "Mis Inscripciones" con cancelación cuando el taller siga `PROGRAMADO`.

#### Prompt Fase 4 — Juan Montoya (Frontend Rol ADMIN)
> En `/frontend`, implementa `js/admin.js` (conectado en `index.html`, `js/app.js` y `styles.css`) para el rol `ADMIN`: formularios de creación/edición de talleres (`POST` / `PUT`), cambio de estado (`PATCH`), modal/vista de asistentes inscritos (`GET /api/workshops/{workshopId}/enrollments`) y módulo exclusivo "Gestión de Usuarios" (`POST /api/users`).

---

### Fase 5 — QA, Documentación Final y Release

#### Prompt Fase 5 — Jesus Sanchez (`README.md` y `/database`)
> Valida el proyecto integrado con `./gradlew clean build` y PostgreSQL, verifica la correspondencia de `/database/schema.sql` y actualiza `/README.md` con guía completa de ejecución, credenciales iniciales, Swagger UI, endpoints e integrantes con sus ramas.

#### Prompt Fase 5 — Juan Montoya (Pruebas E2E y `AI_USAGE.md`)
> Ejecuta pruebas integrales (códigos `200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`, CORS y roles) y consolida `/AI_USAGE.md` con el registro cronológico final y validaciones aplicadas antes del PR `develop` -> `main`.

---

## 4. Resumen de Validaciones Técnicas Ejecutadas

1. **Compilación y Empaquetado Backend:** `.\gradlew.bat clean build` ejecutado en `/backend` -> `BUILD SUCCESSFUL` (`bootJar` y `test` completados).
2. **Suite Automatizada (`33/33` pruebas aprobadas, `0` omitidas):**
   - `GlobalExceptionHandlerTest` (`7/7`): respuestas JSON `{ timestamp, status, error, message, path }` para `400` (campos y JSON/parámetros inválidos), `401`, `403`, `404`, `409` y `500` sin stack trace.
   - `JwtServiceTest` (`2/2`): generación y validación/expiración de tokens JWT HMAC-SHA256.
   - `SecurityAccessTest` (`4/4` con `@WebMvcTest` y `MockMvc`): aislamiento de rutas por roles `ADMIN`/`USER` (`401` sin token, `403` por rol insuficiente).
   - `UserServiceTest` (`2/2`): registro interno con `BCryptPasswordEncoder` y rechazo por correo duplicado (`409`).
   - `WorkshopServiceTest` (`8/8`): creación en `PROGRAMADO`, filtros `status`/`category`, cálculo de cupos en tiempo real y validación de capacidad mínima.
   - `EnrollmentServiceTest` (`10/10`): bloqueo pesimista `PESSIMISTIC_WRITE`, validación de cupo/duplicidad/estado y cancelación transaccional.
3. **Validación Frontend (`/frontend`):** `node --check` aprobado en `api.js`, `auth.js`, `workshops.js`, `admin.js` y `app.js`.
4. **Esquema PostgreSQL (`/database/schema.sql`):** columnas (`users.name VARCHAR(120)`, `workshops.mentor_name VARCHAR(120)`, `workshops.category VARCHAR(80)`, `workshops.created_at`) alineadas con las entidades JPA.
5. **Trazabilidad GitHub:** ramas `main`, `develop`, `dev/jesus-sanchez` y `dev/juan-montoya` activas y visibles en el repositorio remoto tras los Pull Requests.
