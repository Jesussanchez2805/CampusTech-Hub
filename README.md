# CampusTech Hub

Plataforma web integral para la administración, publicación e inscripción de talleres prácticos y mentorías técnicas dentro de un entorno académico.

---

## 1. Arquitectura y Stack Tecnológico

Aplicación **Full-Stack desacoplada** compuesta por una API RESTful sin estado y un cliente web estático:

- **Backend (`/backend`):** Java 21 (`--release 21`), Spring Boot 4.2.0, Gradle 9.9.2, Spring Web MVC, Spring Data JPA, Spring Security Stateless + JWT (`jjwt 0.12.6`, adaptando el enfoque de [iam-starter-kit](https://github.com/CRISTIAN7712/iam-starter-kit)), Bean Validation y SpringDoc OpenAPI (Swagger UI).
- **Base de Datos (`/database`):** PostgreSQL 17.
- **Frontend (`/frontend`):** HTML5, CSS3 y JavaScript ES6+ (Vanilla JS con `fetch` API).
- **Control de Versiones:** Git & GitHub bajo flujo `main` <- `develop` <- ramas individuales (`dev/jesus-sanchez`, `dev/juan-montoya`).

---

## 2. Estructura del Repositorio

```text
CampusTech-Hub/
├── backend/
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   └── src/
│       ├── main/java/com/campustech/hub/
│       │   ├── config/        # DataInitializer, OpenApiConfig, PasswordEncoderConfig, SecurityConfig
│       │   ├── controller/    # AuthController, UserController, WorkshopController, EnrollmentController
│       │   ├── dto/           # Records de entrada/salida con Bean Validation
│       │   ├── exception/     # Excepciones de negocio y GlobalExceptionHandler (@RestControllerAdvice)
│       │   ├── model/         # Entidades JPA (User, Workshop, Enrollment) y enums
│       │   ├── repository/    # Interfaces JpaRepository y consultas JPQL
│       │   ├── security/      # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
│       │   └── service/       # AuthService, UserService, WorkshopService, EnrollmentService
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── application-example.properties
│       └── test/              # Pruebas unitarias y WebMvc de seguridad
├── frontend/
│   ├── index.html
│   ├── styles.css
│   └── js/
│       ├── api.js             # Cliente fetch centralizado y manejo de JWT/errores HTTP
│       ├── auth.js            # Gestión de sesión en localStorage y navegación por rol
│       ├── workshops.js       # Catálogo, filtros, detalle, inscripción y mis inscripciones (USER)
│       ├── admin.js           # CRUD talleres, estado, inscritos y registro de usuarios (ADMIN)
│       └── app.js             # Orquestador de vistas
├── database/
│   └── schema.sql             # Script DDL PostgreSQL alineado con JPA
├── README.md
└── AI_USAGE.md                # Bitácora de trazabilidad y auditoría de uso de IA
```

---

## 3. Guía de Ejecución Paso a Paso

### 3.1. Ejecución completa con Docker
Requisitos: Docker Engine y el plugin Docker Compose.

1. Copia la plantilla de entorno y, si lo deseas, cambia las credenciales locales:
   ```bash
   cp .env.example .env
   ```
2. Desde la raíz del proyecto, construye e inicia la base de datos, la API y el frontend:
   ```bash
   docker compose up --build -d
   ```
3. Abre `http://localhost:5500`. La API está en `http://localhost:8080` y Swagger UI en `http://localhost:8080/swagger-ui.html`.

La primera inicialización de PostgreSQL crea el esquema e inserta los talleres de demostración. El backend espera a que PostgreSQL esté saludable y crea el administrador inicial con `APP_ADMIN_*`. Las credenciales predeterminadas de desarrollo son `admin@campustech.edu` / `AdminPassword2026!`; reemplázalas antes de usar datos reales o exponer el servicio.

Los datos de PostgreSQL persisten en el volumen `postgres_data`. Para detener los servicios conserva el volumen con `docker compose down`; `docker compose down -v` también elimina la base de datos. Los scripts de `database/` solo se ejecutan automáticamente cuando se inicializa un volumen vacío.

### 3.2. Base de Datos PostgreSQL
1. Inicia el servicio de PostgreSQL y crea la base de datos:
   ```sql
   CREATE DATABASE campustech_hub;
   ```
2. *(Opcional)* Ejecuta [database/schema.sql](database/schema.sql) si deseas crear tablas e índices manualmente antes del primer arranque; Hibernate (`spring.jpa.hibernate.ddl-auto=update`) también gestiona el esquema al iniciar.
3. *(Opcional, recomendado para la demostración)* Después de crear las tablas, ejecuta [database/demo-workshops.sql](database/demo-workshops.sql) desde pgAdmin, DBeaver o `psql` para cargar seis talleres técnicos con fechas futuras. El script puede repetirse sin duplicar esos títulos y no crea usuarios; las cuentas de usuarios se registran desde la plataforma con una sesión ADMIN.

### 3.3. Variables de Entorno y Backend (`/backend`)
Consulta la plantilla [backend/src/main/resources/application-example.properties](backend/src/main/resources/application-example.properties) y define las variables de entorno antes de ejecutar el servidor:

**PowerShell (Windows):**
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/campustech_hub"
$env:DB_USER="postgres"
$env:DB_PASS="TU_CLAVE_POSTGRES"
$env:JWT_SECRET="CampusTechHubSecretKeyParaFirmarTokensJWT2026Seguro!"
$env:JWT_EXPIRATION_MS="86400000"
$env:APP_ADMIN_NAME="Administrador CampusTech"
$env:APP_ADMIN_EMAIL="admin@campustech.edu"
$env:APP_ADMIN_PASSWORD="AdminPassword2026!"
$env:CORS_ALLOWED_ORIGINS="http://localhost:5500,http://127.0.0.1:5500,http://localhost:3000"

cd backend
.\gradlew.bat bootRun
```

### 3.4. Acceso Inicial de Administrador (Sin Registro Público)
No existe registro público en la plataforma. Al iniciar el backend por primera vez, `DataInitializer` crea automáticamente el usuario administrador inicial usando las variables configuradas:

- **Correo:** `admin@campustech.edu` (valor por defecto de `APP_ADMIN_EMAIL`)
- **Contraseña:** el valor definido en `APP_ADMIN_PASSWORD` (ejemplo: `AdminPassword2026!`)
- **Rol:** `ADMIN`

Con esta sesión podrás ingresar desde el panel web o Swagger UI y crear cuentas `USER` o `ADMIN` mediante `POST /api/users`.

### 3.5. Frontend (`/frontend`)
1. Abre la carpeta `/frontend` con **VS Code Live Server** (puerto `5500`: `http://127.0.0.1:5500` o `http://localhost:5500`), o sirve estáticos con Python:
   ```powershell
   cd frontend
   python -m http.server 5500
   ```
2. Abre `http://127.0.0.1:5500` en el navegador e inicia sesión.

### 3.6. Pruebas Automatizadas del Backend
```powershell
cd backend
.\gradlew.bat clean build
```

---

## 4. Documentación Interactiva (Swagger UI) y Endpoints

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- Para probar rutas protegidas en Swagger UI, ejecuta `POST /api/auth/login`, copia el `token` y haz clic en **Authorize** (`Bearer <token>`).

| Método | Ruta | Rol Requerido | Descripción | Códigos HTTP |
|---|---|---|---|---|
| `POST` | `/api/auth/login` | Público | Autentica usuario y retorna JWT Bearer | `200`, `400`, `401` |
| `POST` | `/api/users` | `ADMIN` | Registra internamente un usuario (`USER` o `ADMIN`) | `201`, `400`, `401`, `403`, `409` |
| `GET` | `/api/users` | `ADMIN` | Lista los usuarios registrados | `200`, `401`, `403` |
| `POST` | `/api/workshops` | `ADMIN` | Publica nuevo taller en estado `PROGRAMADO` | `201`, `400`, `401`, `403` |
| `GET` | `/api/workshops` | `ADMIN`, `USER` | Lista talleres con filtros opcionales `status` y `category` | `200`, `400`, `401` |
| `GET` | `/api/workshops/{id}` | `ADMIN`, `USER` | Detalle de taller y cupos disponibles en tiempo real | `200`, `401`, `404` |
| `PUT` | `/api/workshops/{id}` | `ADMIN` | Actualiza datos y capacidad de un taller | `200`, `400`, `401`, `403`, `404`, `409` |
| `PATCH` | `/api/workshops/{id}/status` | `ADMIN` | Cambia estado (`PROGRAMADO`, `EN_CURSO`, `FINALIZADO`, `CANCELADO`) | `200`, `400`, `401`, `403`, `404` |
| `POST` | `/api/workshops/{workshopId}/enroll` | `USER` | Inscribe participante validando estado, cupo y no duplicidad | `201`, `401`, `403`, `404`, `409` |
| `GET` | `/api/enrollments/my` | `USER` | Consulta historial de inscripciones del usuario | `200`, `401`, `403` |
| `DELETE` | `/api/workshops/{workshopId}/enroll` | `USER` | Cancela inscripción si el taller sigue `PROGRAMADO` | `204`, `401`, `403`, `404`, `409` |
| `GET` | `/api/workshops/{workshopId}/enrollments` | `ADMIN` | Lista los usuarios inscritos en un taller | `200`, `401`, `403`, `404` |

---

## 5. Equipo de Desarrollo y Ramas en GitHub

| Integrante | Rama en GitHub | Responsabilidades Principales |
|---|---|---|
| **Jesus Sanchez** | `dev/jesus-sanchez` | Bootstrap Gradle/PostgreSQL, entidades JPA, repositorios, `DataInitializer`, seguridad JWT (`iam-starter-kit`), módulo `Workshops`, frontend rol `USER`, pruebas de seguridad y documentación |
| **Juan Montoya** | `dev/juan-montoya` | Esquema PostgreSQL, frontend shell (`api.js`, `auth.js`, `app.js`, `styles.css`), `GlobalExceptionHandler`, `OpenApiConfig`, módulo transaccional `Enrollments`, frontend rol `ADMIN` y pruebas unitarias |
| **Jose Carvajal** | `codex/frontend-rubrica` | Rediseño visual del frontend (`index.html`, `styles.css`, contador de talleres en `workshops.js`), datos demo (`database/demo-workshops.sql`), validación de arranque en `DataInitializer` y guías en `/docs` |

