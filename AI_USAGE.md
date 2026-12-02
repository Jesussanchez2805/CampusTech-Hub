# Registro de Auditoría y Uso de Inteligencia Artificial (`AI_USAGE.md`)

**Proyecto:** CampusTech Hub — Plataforma de Gestión de Talleres y Mentorías Técnicas  
**Stack:** Java 21, Spring Boot, PostgreSQL, Spring Security + JWT (`iam-starter-kit`), Swagger OpenAPI, HTML5/CSS3/Vanilla JS  
**Metodología:** Flujo Git colaborativo (`main` <- `develop` <- ramas individuales)  

**Equipo:**
- **Jesus Sanchez** (`dev/jesus-sanchez`)
- **Juan Montoya** (`dev/juan-montoya`)

---

## 1. Lineamientos de Uso Responsable de IA
1. Todo código, configuración o documentación generada o asistida con IA es revisada, adaptada y validada manualmente antes de integrarse a `develop` mediante Pull Request.
2. Las reglas de negocio (cero registro público, control de acceso por roles `ADMIN`/`USER`, integridad transaccional `@Transactional` en cupos y manejo centralizado de errores HTTP) se verifican mediante compilación, pruebas en Swagger UI y pruebas funcionales en el navegador.
3. No se incluyen credenciales reales ni secretos en prompts, commits o archivos de configuración versionados.

---

## 2. Bitácora Cronológica de Asistencia con IA

| # | Fecha | Fase | Colaborador | Modelo / Herramienta | Módulo / Archivos Intervenidos | Validación Técnica Aplicada |
|---|-------|------|-------------|----------------------|--------------------------------|-----------------------------|
| 1 | 2026-12-02 | Fase 0 - Planeación y Bootstrap | Equipo (Jesus Sanchez & Juan Montoya) | Gemini 4 Hydrogen (Antigravity) | `.gitignore`, `README.md`, `AI_USAGE.md`, carpetas base `/backend`, `/frontend`, `/database`, ramas `main`, `develop`, `dev/jesus-sanchez` | Verificación de estructura de ramas en Git/GitHub y alineación con requerimientos técnicos |
| 2 | Pendiente | Fase 1 - Backend Base (PostgreSQL + JPA) | Jesus Sanchez | [Registrar modelo] | `/backend/pom.xml`, `application*.properties`, `model/*`, `repository/*`, `DataInitializer.java` | Pendiente |
| 3 | Pendiente | Fase 1 - Frontend Shell & BD PostgreSQL | Juan Montoya | [Registrar modelo] | `/database/schema.sql`, `/frontend/index.html`, `styles.css`, `js/api.js`, `js/auth.js` | Pendiente |
| 4 | Pendiente | Fase 2 - Seguridad JWT (`iam-starter-kit`) | Jesus Sanchez | [Registrar modelo] | `security/*`, `SecurityConfig.java`, `AuthController.java`, `UserController.java` | Pendiente |
| 5 | Pendiente | Fase 2 - Excepciones y Swagger OpenAPI | Juan Montoya | [Registrar modelo] | `exception/*`, `GlobalExceptionHandler.java`, `OpenApiConfig.java` | Pendiente |
| 6 | Pendiente | Fase 3 - Módulo Workshops | Jesus Sanchez | [Registrar modelo] | `WorkshopService.java`, `WorkshopController.java`, `dto/Workshop*` | Pendiente |
| 7 | Pendiente | Fase 3 - Módulo Enrollments | Juan Montoya | [Registrar modelo] | `EnrollmentService.java`, `EnrollmentController.java`, `dto/Enrollment*` | Pendiente |
| 8 | Pendiente | Fase 4 - Frontend Rol USER | Jesus Sanchez | [Registrar modelo] | `/frontend/js/workshops.js`, `/frontend/js/app.js` | Pendiente |
| 9 | Pendiente | Fase 4 - Frontend Rol ADMIN | Juan Montoya | [Registrar modelo] | `/frontend/js/admin.js`, `/frontend/index.html` | Pendiente |
| 10 | Pendiente | Fase 5 - QA, Documentación y Release | Equipo | [Registrar modelo] | `README.md`, `AI_USAGE.md`, `/database/*`, PR `develop` -> `main` | Pendiente |

---

## 3. Registro Detallado de Prompts por Fase

### Fase 0 — Planificación, División de Trabajo y Bootstrap Git
- **Responsable:** Jesus Sanchez & Juan Montoya
- **Herramienta / Modelo:** Gemini 4 Hydrogen (Antigravity)
- **Objetivo:** Definir fases de desarrollo desacopladas para 2 colaboradores, establecer estrategia de ramas sobre `develop` y dejar inicializada la estructura base del repositorio con PostgreSQL y referencia a `iam-starter-kit`.
- **Validación aplicada:** Creación de commit inicial en `main`, publicación de `develop`, creación de rama `dev/jesus-sanchez` y verificación de carpetas `/backend`, `/frontend` y `/database`.

---

### Fase 1 — Cimientos Backend (PostgreSQL) y Frontend Shell / Esquema BD
- **Jesus Sanchez (Backend JPA y Config PostgreSQL):**
  > Prompt base planificado: Inicializar `/backend` con Maven, Java 21, Spring Boot, driver PostgreSQL, `application.properties` parametrizado con variables de entorno y `application-example.properties`. Definir entidades `User`, `Workshop`, `Enrollment`, enums (`Role`, `WorkshopStatus`), repositorios JPA y `DataInitializer` con inyección por constructor.
- **Juan Montoya (Frontend Shell y Esquema PostgreSQL):**
  > Prompt base planificado: Crear `/database/schema.sql` para PostgreSQL y maquetar `/frontend` (`index.html`, `styles.css`, `js/api.js` con cliente `fetch` centralizado y manejo de JWT/errores HTTP, `js/auth.js` con login y barra superior dinámica por rol).

### Fase 2 — Seguridad JWT (`iam-starter-kit`), Excepciones Globales y Swagger
- **Jesus Sanchez (Seguridad JWT y Registro Interno):**
  > Prompt base planificado: Adaptar `iam-starter-kit` en `security` y `SecurityConfig` con política Stateless, CORS (`http://localhost:5500`, `http://127.0.0.1:5500`, `http://localhost:3000`), `BCryptPasswordEncoder`, `POST /api/auth/login` público y `POST /api/users` exclusivo para `ROLE_ADMIN`.
- **Juan Montoya (Excepciones `@RestControllerAdvice` y OpenAPI):**
  > Prompt base planificado: Implementar `GlobalExceptionHandler` con respuestas `{ timestamp, status, error, message, path }` para códigos `400`, `401`, `403`, `404`, `409`, `500`, y configurar `OpenApiConfig` con esquema Bearer JWT en `/swagger-ui.html`.

### Fase 3 — Lógica de Negocio (`Workshops` y `Enrollments`)
- **Jesus Sanchez (Módulo Workshops):**
  > Prompt base planificado: Implementar DTOs `record`, `WorkshopService` y `WorkshopController` (`POST`, `GET` con filtros por `status`/`category`, `GET /{id}`, `PUT /{id}`, `PATCH /{id}/status`) con cálculo en tiempo real de cupos disponibles.
- **Juan Montoya (Módulo Enrollments):**
  > Prompt base planificado: Implementar DTOs `record`, `EnrollmentService` (`@Transactional`) y `EnrollmentController` (`POST /enroll`, `GET /my`, `DELETE /enroll`, `GET /enrollments`) validando estado `PROGRAMADO`, cupos disponibles y no duplicidad.

### Fase 4 — Integración Frontend Completa por Roles
- **Jesus Sanchez (Frontend USER):**
  > Prompt base planificado: Implementar `js/workshops.js` con catálogo filtrado, visualización de cupos en tiempo real, inscripción y cancelación en "Mis Inscripciones".
- **Juan Montoya (Frontend ADMIN):**
  > Prompt base planificado: Implementar `js/admin.js` con formularios de creación/edición de talleres, cambio de estado, modal de asistentes inscritos y módulo de Gestión de Usuarios (`POST /api/users`).

### Fase 5 — Pruebas Integrales, Documentación Final y Release
- **Equipo completo:**
  > Pruebas end-to-end en Swagger UI y navegador, validación de esquema PostgreSQL, actualización final de `README.md` y consolidación de este `AI_USAGE.md` previo al Pull Request `develop` -> `main`.
