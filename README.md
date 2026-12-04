# CampusTech Hub

Plataforma web integral para la administración, publicación e inscripción de talleres prácticos y mentorías técnicas dentro de un entorno académico.

---

## Arquitectura y Stack Tecnológico

Aplicación **Full-Stack desacoplada** (API RESTful + Cliente Web Estático):

- **Backend (`/backend`):** Java 21, Spring Boot (4.x), Gradle, Spring Web, Spring Data JPA, Spring Security + JWT (adaptando la arquitectura de [iam-starter-kit](https://github.com/CRISTIAN7712/iam-starter-kit)), Bean Validation, SpringDoc OpenAPI (Swagger UI).
- **Base de Datos (`/database`):** PostgreSQL.
- **Frontend (`/frontend`):** HTML5, CSS3 y JavaScript (Vanilla ES6+ con `fetch` API).
- **Control de Versiones:** Git & GitHub bajo flujo `main` <- `develop` <- ramas individuales por desarrollador.

---

## Estructura del Repositorio

```text
CampusTech-Hub/
├── backend/       # API REST en Spring Boot con Gradle (Java 21)
├── frontend/      # Cliente web estático (HTML5, CSS3, Vanilla JS)
├── database/      # Script DDL PostgreSQL / diagrama entidad-relación
├── README.md      # Documentación técnica del proyecto
└── AI_USAGE.md    # Registro cronológico de auditoría y uso de IA
```

---

## Equipo de Desarrollo y Ramas

| Colaborador | Rol Principal | Rama Asignada |
|-------------|---------------|---------------|
| **Jesus Sanchez** | Backend Core (Gradle, JPA, Seguridad JWT/`iam-starter-kit`, Workshops) y Frontend USER | `dev/jesus-sanchez` |
| **Juan Montoya** | Excepciones, Swagger OpenAPI, Enrollments, Frontend Shell/ADMIN y BD PostgreSQL | `dev/juan-montoya` |

> **Regla de flujo Git:** Nunca se trabaja directamente sobre `main`. Todo desarrollo ocurre en las ramas individuales a partir de `develop` y se integra mediante Pull Requests. Las ramas individuales permanecen visibles en el repositorio remoto como evidencia de trazabilidad.

---

## Guía de Ejecución (Se completará al finalizar el desarrollo)

1. **Base de datos PostgreSQL:** Crear la base de datos `campustech_hub` y configurar las variables de entorno usando `backend/src/main/resources/application-example.properties`.
2. **Backend (Gradle):** Ejecutar desde `/backend` con `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`).
3. **Swagger UI:** Disponible en `http://localhost:8080/swagger-ui.html`.
4. **Frontend:** Servir `/frontend` mediante un servidor local (por ejemplo, Live Server en `http://127.0.0.1:5500` o `http://localhost:5500`).
5. **Usuario ADMIN inicial:** Generado automáticamente al iniciar el servidor mediante `DataInitializer` (cero registro público).
